package com.bnc.livechat.server.service.group;

import com.akulaku.platform.components.base.util.domain.ALResponse;
import com.akulaku.platform.components.serviceframework.client.annotations.ALClient;
import com.akulaku.platform.components.serviceframework.server.annotations.ALService;
import com.bnc.es.api.search.*;
import com.bnc.es.api.service.es.EsService;
import com.bnc.livechat.api.constant.FieldConstants;
import com.bnc.livechat.api.dto.FriendDetailsResp;
import com.bnc.livechat.api.dto.UserProfileResp;
import com.bnc.livechat.api.dto.client.Payload;
import com.bnc.livechat.api.dto.client.UserInfoResponse;
import com.bnc.livechat.api.dto.group.*;
import com.bnc.livechat.api.dto.group.basic.*;
import com.bnc.livechat.api.dto.message.GroupChatCreatedEvent;
import com.bnc.livechat.api.eum.*;
import com.bnc.livechat.api.exception.ErrorCode;
import com.bnc.livechat.api.service.GroupService;
import com.bnc.livechat.api.service.ImGroupService;
import com.bnc.livechat.api.service.ImUserService;
import com.bnc.livechat.server.common.TaskThreadPoolFactory;
import com.bnc.livechat.server.config.GroupConfig;
import com.bnc.livechat.server.config.GroupTopicConfig;
import com.bnc.livechat.server.config.MessageConfig;
import com.bnc.livechat.server.constant.RedisKeys;
import com.bnc.livechat.server.manager.EsManager;
import com.bnc.livechat.server.manager.InstantMessageManager;
import com.bnc.livechat.server.manager.MenuManager;
import com.bnc.livechat.server.mapper.LivechatWhiteListMapper;
import com.bnc.livechat.server.mq.GroupChatCreatedEventSender;
import com.bnc.livechat.server.util.CommonUtil;
import com.bnc.livechat.server.vo.DialogMenuBuilder;
import com.bnc.neith.basic.utils.IdFactory;
import com.bnc.neith.basic.utils.JsonUtil;
import com.bnc.neith.cache.redis.RedisManager;
import com.bnc.neith.dubbo.filter.RpcContextUtils;
import com.google.common.math.IntMath;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;

import javax.annotation.Resource;
import java.math.RoundingMode;
import java.time.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @program: livechat-service
 * @description: 群聊接口-面向APP端
 * @author: Huang Ying
 * @create: 2021-11-02 11:22
 **/
@ALService
public class GroupServiceImpl implements GroupService {
    private static final Logger LOGGER = LoggerFactory.getLogger(GroupServiceImpl.class);

    @Resource
    private RedisManager redisManager;

    @Resource
    private ImGroupService imGroupService;

    @Resource
    private ImUserService imUserService;

    @Resource
    private MessageConfig messageConfig;

    @Resource
    private EsManager esManager;

    @Resource
    private GroupConfig groupConfig;

    @Resource
    private GroupChatCreatedEventSender groupChatCreatedEventSender;

    @ALClient(timeout = FieldConstants.RPC_TIME_OUT)
    private EsService esService;

    @Resource
    private GroupTopicConfig groupTopic;

    @Resource
    private LivechatWhiteListMapper whiteListMapper;

    @Resource
    private MenuManager menuManager;

    @Resource
    private InstantMessageManager instantMessageManager;


    /**
     * 是否为活跃群的分数界限
     */
    @Value("${group.hot.bounds:10}")
    private Integer hotBounds;

    /**
     * 是否为活跃群的分数界限
     */
    @Value("${group.icon.default}")
    private String groupIconDefault;

    private Integer[] scoreArray = null;

    @Value("${query.group.member.role.max.size:500}")
    private int queryGroupMemberRoleMaxSize;
    @Value("${query.phone.from.db:true}")
    private Boolean queryPhoneNumberFromDB;

    @Value("${only.upgrade.public.group:true}")
    private boolean onlyUpgradePublicGroup;

    @Value("${group.merchant.topic:null}")
    private String groupMerchantTopic;

    private static final String PHONE_NUMBER_KEY_PREFIX = "&ENOHP#";
    private static final String BNC_ACCOUNT_KEY_PREFIX = "&TNUOCCA#";
    private static final String NAME_DELIMITER = ",";


    @Override
    public ALResponse<GroupAddResp> addGroup(Long uid, GroupAddReq req) {
        LOGGER.info("uid {} create group {} start...", uid, req.getGroupName());

        if (null != req.getPhoneList() && req.getPhoneList().size() > groupConfig.defaultGroupMember) {
            return ALResponse.error(ErrorCode.GROUP_MEMBER_EXCEED_LIMIT);
        }

        String groupId = IdFactory.generateId();
        try {
            // 进行幂等校验
            String groupKey = CommonUtil.generateMD5(JsonUtil.toJson(req));
            Boolean cacheExist = redisManager.isExist(uid.toString(), groupKey);
            if (cacheExist) {
                // 重复创建群组，返回错误
                LOGGER.info("uid {} create group {} duplicate", uid, req.getGroupName());
                return ALResponse.error(ErrorCode.GROUP_DUPLICATE_ERROR);
            }
            redisManager.set(uid.toString(), groupKey, uid, 60L, TimeUnit.SECONDS);

            SearchUserHit ownerHit = esService.userDetail(uid);
            if (null == ownerHit) {
                // 无操作人记录，返回错误
                LOGGER.info("uid {} not found in ES", uid);
                return ALResponse.error(ErrorCode.USER_NOT_FOUND);
            }

            // 判断用户是否开户
            if (!Objects.equals(FieldConstants.HAS_CA, ownerHit.getHasEcif())) {
                // 未开户用户不允许创建新群
                LOGGER.info("uid {} not open account yet", uid);
                return ALResponse.error(ErrorCode.USER_NOT_OPEN_ACCOUNT);
            }

            // 对用户进行分组，顺便进行耗时统计
            Long start = System.currentTimeMillis();
            List<GroupMemberProfile> availableUsers = new ArrayList<>(100);
            List<String> unavailableUsers = new ArrayList<>(100);
            List<GroupMemberInfo> phoneList = req.getPhoneList();
            GroupMemberProfile profile = null;
            int cnt = 0;
            if (null != phoneList && phoneList.size() > 0) {
                for (GroupMemberInfo member : phoneList) {
                    // 手机号要做清洗
                    String phoneNumber = CommonUtil.removeMobilePrefix(member.getPhoneNumber());
                    if (StringUtils.isBlank(phoneNumber)) {
                        continue;
                    }
                    SearchUserHit userHit = esService.userDetail(CommonUtil.removeMobilePrefix(member.getPhoneNumber()));
                    if (null != userHit) {
                        // 索引存在表示已注册，注册后用户就可以加入群聊
                        profile = new GroupMemberProfile();
                        profile.setUid(userHit.getUid());
                        profile.setNickName(userHit.getNickName());
                        availableUsers.add(profile);
                        cnt++;
                    } else {
                        unavailableUsers.add(member.getName());
                    }
                }
            }
            LOGGER.info("uid {} create group {} phone number total {}, distinguish cost {} ms", uid, req.getGroupName(), phoneList.size(), System.currentTimeMillis() - start);

            if (availableUsers.size() < 1) {
                // 开户用户必须1个以上，加上群主至少得有2个人
                LOGGER.error("uid {} create group {} {} error, available user less than one person", uid, req.getGroupName(), groupId);
                return ALResponse.error(ErrorCode.GROUP_CREATE_ERROR);
            }

            // 调用创建群组的RPC接口
            LOGGER.info("uid {} create group {}, group id is {}", uid, req.getGroupName(), groupId);

            GroupMemberProfile owner = new GroupMemberProfile();
            owner.setUid(uid);
            owner.setNickName(ownerHit.getNickName());

            ALResponse<Void> response = imGroupService.createPrivateGroup(AddPrivateGroup.Builder.getInstance()
                    .groupId(groupId).operator(owner.getUid()).name(req.getGroupName()).owner(owner).members(availableUsers).build());

            if (response.resultIsSuccess()) {
                // 创建群成功
                LOGGER.info("uid {} create group {} success, group id is {}", uid, req.getGroupName(), groupId);
                CompletableFuture.runAsync(() -> {
                    //发送未注册用户信息
                    instantMessageManager.sendOpenAccountGroupNotice(groupId, uid, unavailableUsers);
                    instantMessageManager.sendShareGroupNotice(groupId, uid, null);
                    //建群事件MQ
                    groupChatCreatedEventSender.sendMessageAsync(
                            new GroupChatCreatedEvent(groupId, owner.getUid(), GroupChatCreatedSource.MANUAL.getValue()));

                    // 上报用户建群事件MQ
                    groupChatCreatedEventSender.sendGroupCreateUserTag(uid);
                }, TaskThreadPoolFactory.getInstance().getThreadPoolExecutor());

            } else {
                LOGGER.error("uid {} create group {} error, group id is {}", uid, req.getGroupName(), groupId);
                return ALResponse.error(response.getCode(), response.getMessage());
            }
        } catch (Exception e) {
            LOGGER.error("uid {} create group {} error: {}", uid, req.getGroupName(), e);
        }

        LOGGER.info("uid {} create group {} complete", uid, req.getGroupName());
        GroupAddResp resp = new GroupAddResp();
        resp.setGroupId(groupId);
        return ALResponse.success(resp);
    }


    @Override
    public ALResponse<GroupAddResp> addPublicGroup(Long uid, PublicGroupAddReq req) {
        LOGGER.info("uid {} create public group {} start...", uid, req.getGroupName());
        SearchUserHit ownerHit = esService.userDetail(uid);
        if (null == ownerHit) {
            // 无操作人记录，返回错误
            LOGGER.info("uid {} not found in ES", uid);
            return ALResponse.error(ErrorCode.USER_NOT_FOUND);
        }

        // 判断用户是否开户
        if (!Objects.equals(FieldConstants.HAS_CA, ownerHit.getHasEcif())) {
            // 未开户用户不允许创建新群
            LOGGER.info("uid {} not open account yet", uid);
            return ALResponse.error(ErrorCode.USER_NOT_OPEN_ACCOUNT);
        }

        // 调用创建群组的RPC接口
        String groupId = IdFactory.generateId();
        LOGGER.info("uid {} create public group {}, group id is {}", uid, req.getGroupName(), groupId);

        GroupMemberProfile owner = new GroupMemberProfile();
        owner.setUid(uid);
        owner.setNickName(ownerHit.getNickName());

        AddPublicGroup request = new AddPublicGroup();
        request.setId(groupId);
        request.setName(req.getGroupName());
        request.setOwner(owner);
        request.setTopic(req.getGroupTopic());

        if (Objects.equals(request.getTopic(), groupMerchantTopic)) {
            LOGGER.warn("Create merchant group from square is disabled");
            return ALResponse.error(ErrorCode.GROUP_CREATE_ERROR);
        }

        ALResponse<Void> response = imGroupService.createPublicGroup(request);
        if (response.resultIsSuccess()) {
            GroupAddResp resp = new GroupAddResp();
            resp.setGroupId(groupId);

            // 上报用户建群事件MQ
            groupChatCreatedEventSender.sendGroupCreateUserTag(uid);
            return ALResponse.success(resp);
        } else {
            return ALResponse.error(response.getCode());
        }
    }

    @Override
    public ALResponse<GroupSimpleDetailResp> groupSimpleDetail(Long uid, GroupDetailReq req) {
        ALResponse<GroupInfo> response = imGroupService.fetchGroupInfo(new GroupBaseRequest(req.getGroupId(), uid));
        if (!response.resultIsSuccess()) {
            return ALResponse.error(response.getCode(), response.getMessage());
        }

        GroupInfo groupInfo = response.getData();
        GroupSimpleDetailResp resp = new GroupSimpleDetailResp();
        resp.setGroupId(req.getGroupId());
        resp.setGroupVersion(groupInfo.getVersion());
        resp.setGroupType(groupInfo.getType());
        resp.setOwner(groupInfo.getOwner());
        resp.setGroupName(groupInfo.getName());
        resp.setGroupTopic(groupInfo.getTopic());
        if (StringUtils.isNotBlank(groupInfo.getTopic())) {
            GroupTopicInfo topicInfo = getGroupTopicInfo(Long.valueOf(groupInfo.getTopic()), RpcContextUtils.getLanguageId());
            resp.setGroupTopicName(topicInfo.getName());
        }
        resp.setGroupIntroduction(groupInfo.getIntroduction());
        resp.setMemberTotal(groupInfo.getTotal());
        resp.setRole(groupInfo.getRole());
        resp.setMenu(menuManager.getMenu(DialogMenuBuilder.get().from(uid).to(req.getGroupId()).conversationType(ConversationTypeEnum.GROUP.getValue())
                .appVersion(req.getAppVersion()).deviceType(req.getDeviceType()).language(RpcContextUtils.getLanguageId()).build()));
        UserProfileResp userProfile = imUserService.getUserProfile(uid).getData();
        //set userInfo
        UserInfoResponse userInfo = new UserInfoResponse();
        userInfo.setUserId(uid);
        userInfo.setNickname(userProfile.getNickName());
        userInfo.setAvatar(userProfile.getAvatar());
        userInfo.setUserLastReadMsgTime(0L);
        userInfo.setUserAccount("");
        resp.setUser(userInfo);

        //set payload
        Payload payload = new Payload();
        payload.setBncAccount(userProfile.getBncAccount());
        resp.setPayload(payload);

        //返回是否是默认群名标识,只对开户用户展示
        if (userProfile.getHasEcif()) {
            resp.setDefaultName(isDefaultGroupName(req.getGroupId()));
        }

        upgradeGroupMaxMemberNum(req.getGroupId(), groupInfo.getType(), uid, groupInfo.getMaxMemberNum(), groupInfo.getTotal());

        return ALResponse.success(resp);

    }

    @Override
    public ALResponse<GroupVersionResp> groupVersion(Long uid, GroupDetailReq req) {
        ALResponse<String> response = imGroupService.fetchGroupVersion(new GroupBaseRequest(req.getGroupId(), uid));
        if (response.resultIsSuccess()) {
            GroupVersionResp resp = new GroupVersionResp();
            resp.setGroupId(req.getGroupId());
            resp.setGroupVersion(response.getData());
            return ALResponse.success(resp);
        }
        return ALResponse.error(response.getCode(), response.getMessage());
    }

    @Override
    @Deprecated
    public ALResponse<GroupDetailResp> groupDetail(Long uid, GroupDetailReq req) {
        ALResponse<GroupInfo> response = imGroupService.fetchGroupMetaInfo(req.getGroupId(), uid, true);
        if (response.resultIsSuccess()) {
            GroupInfo groupInfo = response.getData();
            GroupDetailResp resp = new GroupDetailResp();
            resp.setGroupId(req.getGroupId());
            resp.setGroupType(groupInfo.getType());
            resp.setGroupName(groupInfo.getName());
            resp.setAvatar(groupInfo.getAvatar());
            resp.setGroupTopic(groupInfo.getTopic());
            if (StringUtils.isNotBlank(groupInfo.getTopic())) {
                GroupTopicInfo topicInfo = getGroupTopicInfo(Long.valueOf(groupInfo.getTopic()), RpcContextUtils.getLanguageId());
                resp.setGroupTopicName(topicInfo.getName());
            }
            resp.setGroupIntroduction(groupInfo.getIntroduction());
            resp.setGroupVersion(groupInfo.getVersion());
            resp.setMemberTotal(groupInfo.getTotal());
            // 当前操作人的角色
            resp.setRole(groupInfo.getRole());

            //群组成员补充信息
            resp.setMembers(groupInfo.getMembers());
            fillUpMemberProfile(resp.getMembers());

            return ALResponse.success(resp);
        }
        return ALResponse.error(response.getCode(), response.getMessage());
    }

    @Override
    public ALResponse<Void> addMembers(Long uid, GroupModifyReq req) {
        LOGGER.info("uid {} invite members join group {} start...", uid, req.getGroupId());

        if (null != req.getPhoneList() && req.getPhoneList().size() > groupConfig.defaultGroupMember) {
            // 先判断此次增加的人数，有异常快速结束
            LOGGER.info("group {} add new members {} exceed limit", req.getGroupId(), req.getPhoneList().size());
            return ALResponse.error(ErrorCode.GROUP_MEMBER_EXCEED_LIMIT);
        }

        String groupId = req.getGroupId();
        try {
            // 对用户进行分组，顺便进行耗时统计
            Long start = System.currentTimeMillis();
            List<GroupMemberProfile> availableUsers = new ArrayList<>(100);
            List<String> unavailableUsers = new ArrayList<>(100);
            List<GroupMemberInfo> phoneList = req.getPhoneList();
            GroupMemberProfile profile = null;
            int cnt = 0;
            if (null != phoneList && phoneList.size() > 0) {
                for (GroupMemberInfo member : phoneList) {
                    // 手机号要做清洗
                    SearchUserHit userHit = esService.userDetail(CommonUtil.removeMobilePrefix(member.getPhoneNumber()));
                    if (null != userHit) {
                        // 索引存在表示已注册，注册后用户就可以加入群聊
                        profile = new GroupMemberProfile();
                        profile.setUid(userHit.getUid());
                        if (cnt <= 5) {
                            profile.setNickName(userHit.getNickName());
                        }
                        availableUsers.add(profile);
                        cnt++;
                    } else {
                        unavailableUsers.add(member.getName());
                    }
                }
            }
            LOGGER.info("uid {} invite members join {} phone number total {}, distinguish cost {} ms", uid, groupId, phoneList.size(), System.currentTimeMillis() - start);

            if (availableUsers.size() < 1) {
                // 没有注册用户，做一下未注册用户提示即可
                instantMessageManager.sendOpenAccountGroupNotice(groupId, uid, unavailableUsers);
                return ALResponse.SUCCESS;
            }

            // 调用邀请好友加入群组的RPC接口
            LOGGER.info("uid {} invite members join {}", uid, groupId);
            SearchUserHit operator = esService.userDetail(uid);
            if (null == operator) {
                // 无操作人记录，返回错误
                LOGGER.info("uid {} not found in ES", uid);
                return ALResponse.error(ErrorCode.USER_NOT_FOUND);
            }

            // 获取群成员数量，再次判断是否超过总人数
            ALResponse<GroupInfo> infoResp = imGroupService.fetchGroupInfo(new GroupBaseRequest(req.getGroupId(), uid));
            if (!infoResp.resultIsSuccess()) {
                return ALResponse.error(infoResp.getCode(), infoResp.getMessage());
            }
            GroupInfo groupInfo = infoResp.getData();
            LOGGER.info("group {} has joined {} members now", req.getGroupId(), groupInfo.getTotal());
            if ((availableUsers.size() + groupInfo.getTotal()) > groupConfig.defaultGroupMember) {
                // 再次判断此次增加的人数和群现有人数
                LOGGER.info("group {} members exceed limit {}", req.getGroupId(), availableUsers.size() + groupInfo.getTotal());
                return ALResponse.error(ErrorCode.GROUP_MEMBER_EXCEED_LIMIT);
            }

            ALResponse<List<Long>> response = imGroupService.addMembers(AddMember.Builder.getInstance()
                    .groupId(groupId).operator(uid).operatorName(operator.getNickName()).membersToAdd(availableUsers).build());

            if (response.resultIsSuccess()) {
                // 加入群成功
                LOGGER.info("uid {} invite members join {} success, new member is {}", uid, groupId, response.getData());
                // 发送群系统消息
                instantMessageManager.sendGroupAddMemberNotice(groupId, uid, response.getData());
                // 发送未注册用户信息
                instantMessageManager.sendOpenAccountGroupNotice(groupId, uid, unavailableUsers);
                // 分享群提示
                instantMessageManager.sendShareGroupNotice(groupId, uid, response.getData());
            } else {
                LOGGER.info("uid {} invite members join {} error", uid, groupId);
                return ALResponse.error(response.getCode(), response.getMessage());
            }
        } catch (Exception e) {
            LOGGER.error("uid {} invite members join {} error: {}", uid, groupId, e);
        }

        LOGGER.info("uid {} invite members join {} complete", uid, groupId);
        return ALResponse.SUCCESS;
    }

    @Override
    public ALResponse<Void> removeMembers(Long uid, GroupRemoveReq req) {
        LOGGER.info("uid {} remove members join group {} start...", uid, req.getGroupId());

        String groupId = req.getGroupId();
        try {
            // 对用户进行分组，顺便进行耗时统计
            Long start = System.currentTimeMillis();
            List<GroupMemberProfile> availableUsers = new ArrayList<>(100);
            List<Long> uidList = req.getUidList();
            GroupMemberProfile profile = null;
            int cnt = 0;
            if (null != uidList && uidList.size() > 0) {
                for (Long memberUid : uidList) {
                    // 手机号要做清洗
                    SearchUserHit userHit = esService.userDetail(memberUid);
                    if (null != userHit) {
                        profile = new GroupMemberProfile();
                        profile.setUid(userHit.getUid());
                        if (cnt <= 5) {
                            profile.setNickName(userHit.getNickName());
                        }
                        availableUsers.add(profile);
                        cnt++;
                    } else {
                        LOGGER.info("uid {} not found in ES", uid);
                        continue;
                    }
                }
            }
            LOGGER.info("uid {} remove members from group {}, uid total {}, distinguish cost {} ms", uid, groupId, uidList.size(), System.currentTimeMillis() - start);


            LOGGER.info("uid {} remove members from group {}", uid, groupId);
            SearchUserHit operator = esService.userDetail(uid);
            if (null == operator) {
                LOGGER.info("uid {} not found in ES", uid);
                return ALResponse.error(ErrorCode.USER_NOT_FOUND);
            }

            // 发送群组系统消息，要在踢人动作之前发送消息，但可能会出现消息已发，但人没踢走的情况
            instantMessageManager.sendGroupRemoveMemberNotice(groupId, uid, uidList);

            // 防止群系统消息先发后至，踢人出群操作延迟1秒执行
            Thread.sleep(1000L);

            ALResponse<Void> operateResp = imGroupService.removeMembers(RemoveMember.Builder.getInstance()
                    .groupId(groupId).operator(uid).operatorName(operator.getNickName()).membersToRemove(availableUsers).build());

            if (operateResp.resultIsSuccess()) {
                LOGGER.info("uid {} remove members from group {} success", uid, groupId);
            } else {
                LOGGER.info("uid {} remove members from group {} error", uid, groupId);
                return ALResponse.error(operateResp.getCode(), operateResp.getMessage());
            }
        } catch (Exception e) {
            LOGGER.error("uid {} remove members from group {} error: {}", uid, groupId, e);
        }

        LOGGER.info("uid {} remove members from group {} complete", uid, groupId);
        return ALResponse.SUCCESS;
    }

    @Override
    public ALResponse<Void> groupQuit(Long uid, GroupDetailReq req) {
        LOGGER.info("uid {} quit group {} start...", uid, req.getGroupId());

        String groupId = req.getGroupId();
        try {
            // 判断操作人是否为群主
            Boolean isGroupOwner = imGroupService.isGroupOwner(req.getGroupId(), uid).getData();
            if (isGroupOwner) {
                // 退群人为群主
                LOGGER.info("uid {} is this group {} owner", uid, req.getGroupId());
                ALResponse<Long> quitResp = imGroupService.ownerLeaveTheGroup(req.getGroupId(), uid);
                if (quitResp.resultIsSuccess()) {
                    LOGGER.info("owner uid {} quit group {} success, next owner is {}", uid, groupId, quitResp.getData());
                    return ALResponse.SUCCESS;
                } else {
                    LOGGER.info("owner uid {} quit group {} error", uid, groupId);
                    return ALResponse.error(quitResp.getCode(), quitResp.getMessage());
                }
            } else {
                // 退群人为普通用户
                LOGGER.info("uid {} is this group {} member", uid, groupId);
                SearchUserHit operator = esService.userDetail(uid);
                if (null == operator) {
                    // 无操作人记录，返回错误
                    LOGGER.info("uid {} not found in ES", uid);
                    return ALResponse.error(ErrorCode.USER_NOT_FOUND);
                }

                // 先查出相应的群主uid
                GroupBaseRequest baseRequest = new GroupBaseRequest();
                baseRequest.setGroupId(groupId);
                baseRequest.setOperator(uid);
                ALResponse<GroupInfo> groupInfoRes = imGroupService.fetchGroupInfo(baseRequest);
                if(!groupInfoRes.resultIsSuccess()) {
                    LOGGER.info("group {} base info fetch error", groupId);
                    return ALResponse.error(ErrorCode.FAILED_TO_FETCH_GROUP_INFO);
                }
                Long ownerUid = groupInfoRes.getData().getOwner();

                GroupMemberProfile profile = new GroupMemberProfile();
                profile.setUid(uid);
                profile.setNickName(operator.getNickName());

                ALResponse<Void> operateResp = imGroupService.
                        memberLeaveTheGroup(LeaveGroup.Builder.getInstance().groupId(groupId).member(profile).build());

                if (operateResp.resultIsSuccess()) {
                    // 退群成功
                    LOGGER.info("uid {} quit group {} success", uid, groupId);
                    // 发送退群的群通知消息只需要给群主，当前人前端群组会话已删除
                    if(Objects.nonNull(ownerUid)) {
                        instantMessageManager.sendGroupQuitNotice(groupId, ownerUid, operator.getNickName());
                    }
                } else {
                    LOGGER.info("uid {} quit group {} error", uid, groupId);
                    return ALResponse.error(operateResp.getCode(), operateResp.getMessage());
                }
            }
        } catch (Exception e) {
            LOGGER.error("uid {} quit group {} error: {}", uid, groupId, e);
        }

        LOGGER.info("uid {} quit group {} complete", uid, groupId);
        return ALResponse.SUCCESS;
    }

    @Override
    public ALResponse<Boolean> checkUidWhite(Long uid, byte bizType) {
        Long cnt = whiteListMapper.uidExists(uid, bizType);
        if (null == cnt) {
            return ALResponse.success(false);
        }
        return ALResponse.success(true);
    }

    @Override
    public ALResponse<Void> groupModify(Long uid, GroupInfoModifyReq req) {
        LOGGER.info("uid {} modify group {} start...", uid, req.getGroupId());

        String groupId = req.getGroupId();
        try {
            SearchUserHit operator = esService.userDetail(uid);
            if (null == operator) {
                // 无操作人记录，返回错误
                LOGGER.info("uid {} not found in ES", uid);
                return ALResponse.error(ErrorCode.USER_NOT_FOUND);
            }
            // 判断用户是否开户
            if (!Objects.equals(FieldConstants.HAS_CA, operator.getHasEcif())) {
                // 未开户用户不允许修改群名
                LOGGER.info("uid {} not open account yet, can not modify group {} name", uid, groupId);
                return ALResponse.error(ErrorCode.USER_MODIFY_GROUP_NAME_ERROR);
            }

            if (isNotOwnerOfPublicGroup(uid, groupId)) {
                return ALResponse.error(ErrorCode.USER_IS_NOT_OWNER);
            }

            ALResponse<String> response = imGroupService.updateGroupName(UpdateName.Builder.getInstance()
                    .groupId(req.getGroupId()).operator(uid).operatorName(operator.getNickName()).groupName(req.getGroupName()).build());

            if (!response.resultIsSuccess()) {
                LOGGER.error("uid {} modify group {} error", uid, groupId);
                return ALResponse.error(response.getCode(), response.getMessage());
            }
        } catch (Exception e) {
            LOGGER.error("uid {} modify group {} error: {}", uid, groupId, e);
        }

        LOGGER.info("uid {} modify group {} complete", uid, groupId);
        return ALResponse.SUCCESS;
    }

    /**
     * @description: 判断用户是否为开放群的群主
     * @author: zouxy@akulaku.com
     * @date: 2022/6/10
     */
    private boolean isNotOwnerOfPublicGroup(Long uid, String groupId) {
        GroupInfo groupInfo = esManager.getLocalGroupInfo(groupId);
        if (Objects.isNull(groupInfo) || GroupTypeEnum.PRIVATE.getValue().equals(groupInfo.getType())) {
            return false;
        }

        return !groupInfo.getOwner().equals(uid);
    }

    @Override
    public ALResponse<?> getGroupMemberPhoneNum(Long uid, GroupMemberProfileReq request) {
        if (!groupConfig.isGroupMemberPhoneAvailable) {
            return ALResponse.error(ErrorCode.UPDATE_APP_VERSION);
        }

        ALResponse<UserProfileResp> userProfile = imUserService.getUserProfileByAccount(request.getBncAccount());
        if (!userProfile.resultIsSuccess() || Objects.isNull(userProfile.getData())) {
            return ALResponse.error(ErrorCode.UPDATE_APP_VERSION);
        }

        //check group and member
        GroupMemberRoleResp memberRoleResp =
                imGroupService.queryGroupMemberRoles(request.getGroupId(), Arrays.asList(uid, userProfile.getData().getUid())).getData();

        if (CollectionUtils.isEmpty(memberRoleResp.getMemberRoles()) ||
                (memberRoleResp.getMemberRoles()).stream().anyMatch(GroupMemberRoleResp.MemberRole::isNotMember)) {
            LOGGER.warn("Not in group {} {} {}", request.getGroupId(), uid, userProfile.getData().getUid());
            return ALResponse.error(ErrorCode.UPDATE_APP_VERSION);
        }

        if (requestExceed(uid, userProfile.getData().getUid())) {
            LOGGER.error("Group member phone request exceed, uid {}", uid);
            return ALResponse.error(ErrorCode.GROUP_MEMBER_PHONE_REQUEST_EXCEED);
        }

        HashMap<String, String> resultMap = new HashMap(1);
        resultMap.put("phoneNumber", userProfile.getData().getPhoneNumber());

        return ALResponse.success(resultMap);
    }

    @Override
    public GroupTopicInfo getGroupTopicInfo(Long id, String language) {
        if (StringUtils.isBlank(language)) {
            language = "in";
        }
        Map<String, List<GroupTopicInfo>> infos = groupTopic.getMap();
        if (null != infos && !infos.isEmpty()) {
            List<GroupTopicInfo> topicList = infos.get(language);
            if (null != topicList && !topicList.isEmpty()) {
                for (GroupTopicInfo info : topicList) {
                    if (info.getId().equals(id)) {
                        return info;
                    }
                }
            }
        }
        // 返回默认空值
        return new GroupTopicInfo();
    }


    @Override
    public ALResponse<List<GroupSearchResp>> groupSearch(Long id, String language, GroupSearchReq request) {
        // 搜索最近联系人索引
        SearchFilter.Group group = new SearchFilter.Group();
        if (Objects.nonNull(request.getGroupTopic())) {
            group.setGroupTopic(request.getGroupTopic());
        }

        SearchFilter filter = new SearchFilter();
        filter.setGroup(group);
        SearchReq searchReq = new SearchReq();
        searchReq.setFilter(filter);
        searchReq.setOffset(request.getOffset());
        searchReq.setCount(request.getCount());

        SearchRsp<SearchGroupHit> result = esService.searchGroup(searchReq);

        List<GroupSearchResp> groups = new ArrayList<>();
        if (!Objects.isNull(result) && result.getTotal() > 0 && !org.springframework.util.CollectionUtils.isEmpty(result.getHits())) {
            // 有查询数据
            GroupSearchResp resp = null;
            for (SearchGroupHit hit : result.getHits()) {
                if (null == hit) {
                    continue;
                }
                resp = new GroupSearchResp();
                BeanUtils.copyProperties(hit, resp);

                // 设置一个默认值
                resp.setGroupIcon(groupIconDefault);
                resp.setMemberTotal(hit.getTotalMember());
                resp.setIntroduction(hit.getGroupIntroduction());
                resp.setMember(imGroupService.isGroupMember(hit.getGroupId(), id).getData());

                List<String> groupTag = new ArrayList<>();
                if (hit.getActivityScore() > hotBounds) {
                    GroupTopicInfo hotTopic = getGroupTopicInfo(1L, language);
                    groupTag.add(hotTopic.getName());
                }
                if (Objects.nonNull(hit.getGroupTopic())) {
                    GroupTopicInfo topic = getGroupTopicInfo(hit.getGroupTopic().longValue(), language);
                    groupTag.add(topic.getName());
                }
                resp.setGroupTag(groupTag);
                if (Objects.equals(hit.getTotalMember(), groupConfig.defaultGroupMember)) {
                    resp.setFull(true);
                } else {
                    resp.setFull(false);
                }
                groups.add(resp);
            }
        }
        return ALResponse.success(groups);
    }

    @Override
    public ALResponse<Void> modifyGroupTopic(GroupInfoModifyReq request) {
        request.setGroupName(null);
        request.setGroupIntroduction(null);
        request.setOperator(request.getUid());

        String topicId = request.getGroupTopic();
        GroupTopicInfo topicInfo = this.getGroupTopicInfo(Long.valueOf(topicId), null);
        if (Objects.isNull(topicInfo) || Objects.isNull(topicInfo.getId())) {
            LOGGER.warn("topicId {} is not exist", topicId);
            return ALResponse.error(ErrorCode.FAILED_TO_MODIFY_GROUP_INFO);
        }

        if (Objects.equals(request.getGroupTopic(), groupMerchantTopic)) {
            LOGGER.warn("Modify group topic to merchant is disabled");
            return ALResponse.error(ErrorCode.FAILED_TO_MODIFY_GROUP_INFO);
        }

        return imGroupService.modifyGroupInfo(request);
    }

    @Override
    public ALResponse<Void> modifyGroupIntroduction(GroupInfoModifyReq request) {
        request.setGroupName(null);
        request.setGroupTopic(null);
        request.setOperator(request.getUid());
        return imGroupService.modifyGroupInfo(request);
    }

    @Override
    public ALResponse<Void> joinPublicGroup(PublicGroupJoinReq request) {
        GroupInfo groupInfo = esManager.getLocalGroupInfo(request.getGroupId());

        if (Objects.isNull(groupInfo)) {
            return ALResponse.error(ErrorCode.FAILED_TO_ADD_GROUP_MEMBERS);
        }

        //校验群类型
        if (!Objects.equals(GroupTypeEnum.PUBLIC.getValue(), groupInfo.getType())) {
            return ALResponse.error(ErrorCode.FAILED_TO_ADD_GROUP_MEMBERS);
        }

        //校验群人数
        if (Objects.nonNull(groupInfo.getTotal()) && groupInfo.getTotal() >= groupConfig.defaultGroupMember) {
            return ALResponse.error(ErrorCode.GROUP_MEMBER_EXCEED_LIMIT);
        }
        //加群
        GroupMemberProfile member = new GroupMemberProfile();
        UserProfileResp userProfile = esManager.getUserProfileByUid(request.getUid());
        member.setUid(request.getUid());
        member.setNickName(userProfile.getNickName());
        ALResponse<Void> response = imGroupService.joinGroup(JoinGroup.Builder.getInstance()
                .groupId(request.getGroupId()).member(member).build());
        if (response.resultIsSuccess()) {
            // 发送群系统消息，只仅群主和当前操作人看见
            instantMessageManager.sendGroupJoinNotice(request.getGroupId(), request.getUid(), userProfile.getNickName());
        }
        return response;
    }

    @Override
    public ALResponse<GroupMemberRoleResp> getGroupMemberRole(GroupMemberRoleReq request) {
        LOGGER.info("Get Group Member Role request -> {}", request);
        Instant start = Instant.now();
        if (StringUtils.isBlank(request.getGroupId())
                || (CollectionUtils.isEmpty(request.getPhoneNumberList()) && CollectionUtils.isEmpty(request.getUidList()) &&
                CollectionUtils.isEmpty(request.getBncAccountList()))) {
            return ALResponse.error(ErrorCode.INVALID_PARAMS);
        }

        if ((CollectionUtils.emptyIfNull(request.getPhoneNumberList()).size()
                + CollectionUtils.emptyIfNull(request.getUidList()).size()) > queryGroupMemberRoleMaxSize) {
            return ALResponse.error(ErrorCode.INVALID_PARAMS);
        }

        GroupMemberRoleResp resp = new GroupMemberRoleResp();
        resp.setGroupId(request.getGroupId());
        resp.setMemberRoles(new ArrayList<>());

        Map<String, Long> uidMap = new HashMap<>(CollectionUtils.emptyIfNull(request.getPhoneNumberList()).size()
                + CollectionUtils.emptyIfNull(request.getUidList()).size());

        CollectionUtils.emptyIfNull(request.getUidList()).forEach(x -> uidMap.put(x.toString(), x));

        if (CollectionUtils.isNotEmpty(request.getPhoneNumberList())) {
            Map<String, Long> phoneNumberExist = queryByPhoneNumberList(request.getPhoneNumberList());

            request.getPhoneNumberList().stream()
                    .filter(x -> !phoneNumberExist.containsKey(x))
                    .map(x -> {
                        GroupMemberRoleResp.MemberRole notBncUser = new GroupMemberRoleResp.MemberRole();
                        notBncUser.setPhoneNumber(x);
                        notBncUser.setNotMember(true);
                        notBncUser.setRole(GroupMemberRoleEnum.NOTMEMBER.getValue());
                        return notBncUser;
                    }).forEach(resp.getMemberRoles()::add);

            phoneNumberExist.forEach((phoneNumber, uid) -> uidMap.put(PHONE_NUMBER_KEY_PREFIX + phoneNumber, uid));
        }

        if (CollectionUtils.isNotEmpty(request.getBncAccountList())) {
            Map<String, Long> bncAccountsExist = queryByBncAccountList(request.getBncAccountList());

            request.getBncAccountList().stream()
                    .filter(x -> !bncAccountsExist.containsKey(x))
                    .map(x -> {
                        GroupMemberRoleResp.MemberRole notBncUser = new GroupMemberRoleResp.MemberRole();
                        notBncUser.setBncAccount(x);
                        notBncUser.setNotMember(true);
                        notBncUser.setRole(GroupMemberRoleEnum.NOTMEMBER.getValue());
                        return notBncUser;
                    }).forEach(resp.getMemberRoles()::add);

            bncAccountsExist.forEach((bncAccount, uid) -> uidMap.put(BNC_ACCOUNT_KEY_PREFIX + bncAccount, uid));
        }

        LOGGER.info("Collect uid from phoneNumber,bncAccount took {}", Duration.between(start, Instant.now()).toMillis());

        if (MapUtils.isEmpty(uidMap)) {
            return ALResponse.success(resp);
        }

        List<Long> uidList = new ArrayList<>(uidMap.values());
        List<GroupMemberRoleResp.MemberRole> queryResult = imGroupService.queryGroupMemberRoles(request.getGroupId(), uidList).getData().getMemberRoles();

        uidMap.entrySet().stream().map(entry -> {
            String key = entry.getKey();
            Long uid = entry.getValue();

            GroupMemberRoleResp.MemberRole memberRole = new GroupMemberRoleResp.MemberRole();
            memberRole.setNotMember(true);

            if (key.startsWith(PHONE_NUMBER_KEY_PREFIX)) {
                memberRole.setPhoneNumber(key.substring(PHONE_NUMBER_KEY_PREFIX.length()));
            } else if (key.startsWith(BNC_ACCOUNT_KEY_PREFIX)) {
                memberRole.setBncAccount(key.substring(BNC_ACCOUNT_KEY_PREFIX.length()));
            } else {
                memberRole.setUid(uid);
            }

            queryResult.stream().filter(x -> Objects.equals(uid, x.getUid()))
                    .findAny().ifPresent(x -> {
                memberRole.setRole(x.getRole());
                memberRole.setNotMember(GroupMemberRoleEnum.NOTMEMBER.getValue().equals(x.getRole()));
            });

            return memberRole;
        }).forEach(resp.getMemberRoles()::add);

        LOGGER.info("Query roles took {}", Duration.between(start, Instant.now()).toMillis());

        return ALResponse.success(resp);
    }

    @Override
    public ALResponse<Boolean> memberOverflow(String groupId) {
        GroupInfo groupInfo = esManager.getLocalGroupInfo(groupId);

        if (Objects.isNull(groupInfo)) {
            return ALResponse.error(ErrorCode.GROUP_NOT_FOUND);
        }

        return ALResponse.success(groupInfo.getTotal() >= groupConfig.defaultGroupMember);
    }

    @Override
    public ALResponse<GroupMemberListResp> getGroupMembers(GroupMemberListReq request) {
        GroupMemberListResp listResp = new GroupMemberListResp();

        int offset = pageToOffset(request.getCurrentPage(), request.getPageSize());
        ALResponse<FetchMembersResp> response = imGroupService.fetchGroupMembers(request.getGroupId(), request.getUid(), offset, request.getPageSize());

        if (!response.resultIsSuccess()) {
            return ALResponse.error(response.getCode());
        }

        listResp.setCurrentPage(request.getCurrentPage());
        listResp.setPageSize(request.getPageSize());
        listResp.setTotal(response.getData().getTotal().longValue());
        listResp.setList(response.getData().getMembers());
        int pages = IntMath.divide(listResp.getTotal().intValue(), listResp.getPageSize(), RoundingMode.CEILING);
        listResp.setHasMore(request.getCurrentPage() < pages);
        fillUpMemberProfile(listResp.getList());

        return ALResponse.success(listResp);
    }

    @Override
    public ALResponse<GroupMemberProfile> getGroupMemberProfile(Long uid, GroupMemberProfileReq request) {
        if (Objects.isNull(uid) || Objects.isNull(request)) {
            return ALResponse.error(ErrorCode.FAILED_TO_FETCH_MEMBER_PROFILE);
        }

        ALResponse<GroupMemberRoleResp> currentUserRole = imGroupService.queryGroupMemberRoles(request.getGroupId(), Collections.singletonList(uid));
        if (!currentUserRole.resultIsSuccess() ||
                currentUserRole.getData().getMemberRoles().stream().findAny().map(GroupMemberRoleResp.MemberRole::isNotMember).orElse(false)) {
            LOGGER.warn("User is not group member response {}", currentUserRole);
            return ALResponse.error(ErrorCode.USER_IS_NOT_MEMBER);
        }

        ALResponse<UserProfileResp> memberProfile = StringUtils.isNotBlank(request.getBncAccount()) ?
                imUserService.getUserProfileByAccount(request.getBncAccount())
                : imUserService.getUserProfile(request.getToUserId());

        if (!memberProfile.resultIsSuccess() || Objects.isNull(memberProfile.getData())) {
            LOGGER.error("Failed to get member profile,req {} {}", JsonUtil.toJson(request), JsonUtil.toJson(memberProfile));
            return ALResponse.error(ErrorCode.FAILED_TO_FETCH_MEMBER_PROFILE);
        }

        GroupMemberProfile response = new GroupMemberProfile();
        response.setUid(memberProfile.getData().getUid());
        response.setFriendUid(memberProfile.getData().getUid());
        response.setBncAccount(memberProfile.getData().getBncAccount());
        response.setAvatar(memberProfile.getData().getAvatar());
        response.setMaskedAccountName(CommonUtil.maskAccountName(memberProfile.getData().getName()));
        response.setMaskPhoneNumber(memberProfile.getData().getMaskPhoneNumber());
        response.setNickName(memberProfile.getData().getNickName());
        response.setBncUser(memberProfile.getData().getHasEcif());

        //是否添加联系人,备注,封锁状态
        FriendDetailsResp friendDetails = esManager.getFriendDetails(uid, memberProfile.getData().getUid());
        FriendDetailsResp reversedFriendDetails = esManager.getFriendDetails(memberProfile.getData().getUid(), uid);

        response.setAddedFriend(Objects.nonNull(friendDetails));
        response.setBlockStatus(CommonUtil.getBlockStatus(friendDetails, reversedFriendDetails).getValue());
        response.setRemark(Optional.ofNullable(friendDetails).map(FriendDetailsResp::getRemark).orElse(""));

        return ALResponse.success(response);
    }

    private boolean requestExceed(Long uid, Long toUserId) {
        Long requestCount = redisManager.getHashSize(RedisKeys.GROUP_MEMBER_PROFILE_RATE_LIMITER, uid);

        if (requestCount >= groupConfig.groupMemberPhoneRequestLimit) {
            return !redisManager.isHashExist(RedisKeys.GROUP_MEMBER_PROFILE_RATE_LIMITER, uid, toUserId);
        } else {
            if (requestCount == 0) {
                redisManager.hashSet(RedisKeys.GROUP_MEMBER_PROFILE_RATE_LIMITER, uid, toUserId, Instant.now().toEpochMilli());
                long endOfDay = LocalDate.now().plusDays(1).atStartOfDay().toEpochSecond(OffsetDateTime.now(ZoneId.systemDefault()).getOffset());
                long ttl = endOfDay - Instant.now().getEpochSecond();
                redisManager.setKeyExpireTime(RedisKeys.GROUP_MEMBER_PROFILE_RATE_LIMITER, uid, ttl, TimeUnit.SECONDS);
            } else {
                if (!redisManager.isHashExist(RedisKeys.GROUP_MEMBER_PROFILE_RATE_LIMITER, uid, toUserId)) {
                    redisManager.hashSet(RedisKeys.GROUP_MEMBER_PROFILE_RATE_LIMITER, uid, toUserId, Instant.now().toEpochMilli());
                }
            }
        }

        return false;
    }

    /**
     * @param: language
     * @description: 获取群聊天窗菜单
     * @date: 2021/11/8
     */
    @Deprecated
    private String getGroupWindowMenu(String language, String deviceType, String appVersion) {
        //根据设备类型和版本号判断是否展示红包入口
        if (disableRequestRedPacket(deviceType, appVersion)) {
            return LanguageIdEnum.isEn(language) ? groupConfig.groupWindowRedPacketMenuEn :
                    groupConfig.groupWindowRedPacketMenuIn;
        } else if (disableRedPacket(deviceType, appVersion)) {
            return LanguageIdEnum.isEn(language) ? groupConfig.groupWindowMenuEn :
                    groupConfig.groupWindowMenuIn;
        } else {
            return LanguageIdEnum.isEn(language) ? groupConfig.groupWindowRequestRedPacketMenuEn :
                    groupConfig.groupWindowRequestRedPacketMenuIn;
        }
    }

    @Deprecated
    private boolean disableRequestRedPacket(String deviceType, String appVersion) {
        if (StringUtils.isBlank(deviceType) || StringUtils.isBlank(appVersion)) {
            return true;
        }

        int version;
        try {
            version = Integer.parseInt(appVersion);
        } catch (Exception e) {
            LOGGER.warn("Errors occurred while parsing app version {}", appVersion, e);
            return true;
        }
        if (DeviceTypeEnum.ANDROID.getValue().equals(deviceType)
                && version < messageConfig.requestRedPacketAndroidVersion) {
            return true;
        }
        if (DeviceTypeEnum.iOS.getValue().equals(deviceType)
                && version < messageConfig.requestRedPacketIosVersion) {
            return true;
        }

        return false;
    }

    @Deprecated
    private boolean disableRedPacket(String deviceType, String appVersion) {
        if (StringUtils.isBlank(deviceType) || StringUtils.isBlank(appVersion)) {
            return true;
        }

        int version;
        try {
            version = Integer.parseInt(appVersion);
        } catch (Exception e) {
            LOGGER.warn("Errors occurred while parsing app version {}", appVersion, e);
            return true;
        }
        if (DeviceTypeEnum.ANDROID.getValue().equals(deviceType)
                && version < groupConfig.groupRedPacketAndroidVersion) {
            return true;
        }
        if (DeviceTypeEnum.iOS.getValue().equals(deviceType)
                && version < groupConfig.groupRedPacketIosVersion) {
            return true;
        }

        return false;
    }

    private boolean isDefaultGroupName(String groupId) {
        return redisManager.isExist(RedisKeys.GROUP_DEFAULT_NAME_FLAG, groupId);
    }

    private void fillUpMemberProfile(List<GroupMemberProfile> rawList) {
        List<Long> memberUidList = rawList.stream().map(GroupMemberProfile::getUid).collect(Collectors.toList());

        SearchRsp<SearchUserHit> hits = esService.userDetails(memberUidList);
        if (Objects.nonNull(hits) && CollectionUtils.isNotEmpty(hits.getHits())) {
            hits.getHits().forEach(h ->
                    rawList.stream().filter(m -> m.getUid().equals(h.getUid())).findFirst().ifPresent(x -> {
                        x.setNickName(h.getNickName());
                        x.setAvatar(h.getAvatar());
                        x.setBncAccount(h.getUserAccount());
                        if (StringUtils.isNotBlank(h.getPhoneNumber())) {
                            x.setMaskPhoneNumber(CommonUtil.maskMobile(h.getPhoneNumber()));
                        }
                    }));
        }
    }

    private int pageToOffset(Integer currentPage, Integer pageSize) {
        //每一页的 Offset 值应当为：（页码数 – 1）×每页展示的群成员数量
        return (currentPage - 1) * pageSize;
    }

    /**
     * @description: 更新群组成员上限
     * @author: zouxy@akulaku.com
     * @date: 2022/6/9
     */
    private void upgradeGroupMaxMemberNum(String groupId, Byte groupType, Long uid, Integer currentMaxMemberNum, Integer total) {
        if (currentMaxMemberNum > groupConfig.previousDefaultGroupMember
                || total < groupConfig.groupMaxMemberUpgradeThreshold) {
            return;
        }

        if (onlyUpgradePublicGroup && !GroupTypeEnum.PUBLIC.getValue().equals(groupType)) {
            return;
        }

        CompletableFuture.runAsync(() -> {
            LOGGER.info("Group {} reached upgrade threshold,max member will be upgrade to {}", groupId, groupConfig.defaultGroupMember);
            ALResponse<Void> response = imGroupService.updateGroupMaxNumber(groupId, uid, groupConfig.defaultGroupMember);
            LOGGER.info("Group {} member upgrade result {}", groupId, response);
        }, TaskThreadPoolFactory.getInstance().getThreadPoolExecutor());
    }

    private Map<String, Long> queryByBncAccountList(List<String> bncAccountList) {
        Map<String, Long> bncAccountsExist = new HashMap<>();
        CollectionUtils.emptyIfNull(imUserService.mgetUserProfilesByAccount(bncAccountList).getData())
                .forEach(x -> bncAccountsExist.put(x.getBncAccount(), x.getUid()));
        return bncAccountsExist;
    }

    private Map<String, Long> queryByPhoneNumberList(List<String> phoneNumberList) {
        Map<String, Long> phoneNumberExist = new HashMap<>();

        if (queryPhoneNumberFromDB) {
            LOGGER.info("Query phone number from DB");
            CollectionUtils.emptyIfNull(imUserService.mgetUserProfilesByPhoneNumber(phoneNumberList).getData())
                    .forEach(x -> phoneNumberExist.put(x.getPhoneNumber(), x.getUid()));
        } else {
            CollectionUtils.emptyIfNull(esService.userDetailList(phoneNumberList).getHits())
                    .stream().filter(Objects::nonNull).forEach(x -> phoneNumberExist.put(x.getPhoneNumber(), x.getUid()));
        }

        return phoneNumberExist;
    }

}
