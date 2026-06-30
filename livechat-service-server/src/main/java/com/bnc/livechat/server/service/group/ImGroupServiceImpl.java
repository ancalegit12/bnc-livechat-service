package com.bnc.livechat.server.service.group;

import com.akulaku.chat.service.api.client.IGroupService;
import com.akulaku.chat.service.api.domain.vo.group.*;
import com.akulaku.platform.components.base.util.domain.ALResponse;
import com.akulaku.platform.components.serviceframework.client.annotations.ALClient;
import com.akulaku.platform.components.serviceframework.server.annotations.ALService;
import com.alibaba.fastjson.JSON;
import com.bnc.es.api.dto.message.SyncGroupDataMsg;
import com.bnc.es.api.dto.user.MQGroupDoc;
import com.bnc.livechat.api.constant.FieldConstants;
import com.bnc.livechat.api.constant.ImErrorCode;
import com.bnc.livechat.api.dto.UserProfileResp;
import com.bnc.livechat.api.dto.group.*;
import com.bnc.livechat.api.dto.group.GroupInfo;
import com.bnc.livechat.api.dto.group.basic.*;
import com.bnc.livechat.api.dto.group.basic.GroupBaseRequest;
import com.bnc.livechat.api.eum.*;
import com.bnc.livechat.api.exception.ErrorCode;
import com.bnc.livechat.api.service.ImGroupService;
import com.bnc.livechat.api.service.ImUserService;
import com.bnc.livechat.red.packet.api.service.RedPacketService;
import com.bnc.livechat.server.annotation.GroupAccessControl;
import com.bnc.livechat.server.common.ThreadPoolFactory;
import com.bnc.livechat.server.config.GroupConfig;
import com.bnc.livechat.server.config.RedPacketConfig;
import com.bnc.livechat.server.constant.RedisKeys;
import com.bnc.livechat.server.manager.EsManager;
import com.bnc.livechat.server.manager.TransferManager;
import com.bnc.livechat.server.mq.SyncGroupMessageSender;
import com.bnc.livechat.server.util.CommonUtil;
import com.bnc.livechat.server.util.PollerUtils;
import com.bnc.livechat.server.util.ValidateUtil;
import com.bnc.neith.basic.utils.JsonUtil;
import com.bnc.neith.cache.redis.RedisManager;
import com.bnc.neith.dubbo.filter.RpcContextUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.text.MessageFormat;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

import static com.bnc.livechat.api.constant.FieldConstants.*;
import static com.bnc.livechat.api.exception.ErrorCode.FAILED_TO_FETCH_GROUP_INFO;

@ALService
public class ImGroupServiceImpl implements ImGroupService {

    @ALClient
    private IGroupService iGroupService;

    @Resource
    private ImUserService imUserService;

    @Resource
    private GroupConfig groupConfig;

    @Resource
    private EsManager esManager;

    @Resource
    private RedisManager redisManager;

    @Resource
    private SyncGroupMessageSender syncGroupMessageSender;

    private static final String NAME_DELIMITER = ",";

    private static final int MAX_GROUP_NAME_BYTE_LENGTH = 30;

    //byte length of '...' pr '{0}'
    private static final int PLACE_HOLDER_LENGTH = 3;

    private static final String DEFAULT_GROUP_NAME = "Group Chat";

    private Integer[] scoreArray = null;

    private static final Logger LOGGER = LoggerFactory.getLogger(ImGroupServiceImpl.class);

    @Override
    public ALResponse<Void> createPrivateGroup(AddPrivateGroup addPrivateGroup) {
        String id = addPrivateGroup.getGroupId();
        String name = addPrivateGroup.getName();
        GroupMemberProfile owner = addPrivateGroup.getOwner();
        List<GroupMemberProfile> members = addPrivateGroup.getMembers();

        if (StringUtils.isBlank(id) || Objects.isNull(owner) || CollectionUtils.isEmpty(members)) {
            return ALResponse.error(ErrorCode.GROUP_CREATE_ERROR, "Missing params");
        }
        boolean createDefaultGroupName = StringUtils.isBlank(name);
        name = createDefaultGroupName ? createGroupName(owner, members, RpcContextUtils.getLanguageId()) : name;

        CreateGroupRequest request = new CreateGroupRequest();
        request.setGroupId(id);
        request.setName(name);
        request.setType(GroupTypeEnum.PRIVATE.getImType());

        GroupMember groupOwner = new GroupMember();
        groupOwner.setUid(owner.getUid());
        groupOwner.setName(owner.getNickName());
        request.setOwner(groupOwner);
        request.setMaxMemberCount(groupConfig.defaultGroupMember);

        request.setMemberList(members.stream().map(x -> {
            GroupMember member = new GroupMember();
            member.setUid(x.getUid());
            member.setName(x.getNickName());
            return member;
        }).collect(Collectors.toList()));

        Instant start = Instant.now();
        ALResponse response = null;

        try {
            response = iGroupService.createGroup(request);
        } catch (Throwable t) {
            LOGGER.error("Failed to create group", t);
            return ALResponse.error(ErrorCode.GROUP_CREATE_ERROR);
        } finally {
            LOGGER.info("Create group request -> {},response -> {},takes {} ms", request, response, Duration.between(start, Instant.now()).toMillis());
        }

        if (response.resultIsSuccess() && createDefaultGroupName) {
            setDefaultGroupNameFlag(id);
        }

        return response.resultIsSuccess() ? ALResponse.SUCCESS : ALResponse.error(ErrorCode.GROUP_CREATE_ERROR);
    }

    @Override
    public ALResponse<Void> createPublicGroup(AddPublicGroup req) {
        if (StringUtils.isBlank(req.getId()) || StringUtils.isBlank(req.getName())
                || Objects.isNull(req.getOwner())) {
            return ALResponse.error(ErrorCode.GROUP_CREATE_ERROR, "Missing params");
        }

        if (!ValidateUtil.checkGroupName(req.getName())) {
            return ALResponse.error(ErrorCode.GROUP_NAME_LENGTH_EXCEED);
        }

        if (StringUtils.isNotBlank(req.getIntroduction())) {
            if (!ValidateUtil.checkGroupIntroduction(req.getIntroduction())) {
                return ALResponse.error(ErrorCode.GROUP_INTRODUCTION_LENGTH_EXCEEDED);
            }
        }


        CreateGroupRequest request = new CreateGroupRequest();
        request.setGroupId(req.getId());
        request.setName(req.getName());
        request.setType(GroupTypeEnum.PUBLIC.getImType());
        request.setIntroduction(req.getIntroduction());

        GroupMember groupOwner = new GroupMember();
        groupOwner.setUid(req.getOwner().getUid());
        groupOwner.setName(req.getOwner().getNickName());
        request.setOwner(groupOwner);
        request.setMaxMemberCount(groupConfig.defaultGroupMember);

        AppDefinedItem customItem = new AppDefinedItem();
        customItem.setKey("topic");
        customItem.setValue(req.getTopic());
        request.setAppDefinedData(Collections.singletonList(customItem));

        Instant start = Instant.now();
        ALResponse response = null;

        try {
            response = iGroupService.createGroup(request);
        } catch (Throwable t) {
            LOGGER.error("Failed to create public group", t);
            return ALResponse.error(ErrorCode.GROUP_CREATE_ERROR);
        } finally {
            LOGGER.info("Create public group request -> {},response -> {},takes {} ms", request,
                    response, Duration.between(start, Instant.now()).toMillis());
        }

        //成功后发送MQ(es-common-service消费写ES)
        if (Objects.nonNull(response) && response.resultIsSuccess()) {
            saveGroupDataAsync(req, GroupTypeEnum.PUBLIC.getValue());
        }

        return response.resultIsSuccess() ? ALResponse.SUCCESS : ALResponse.error(ErrorCode.GROUP_CREATE_ERROR);
    }


    /**
     * @description: 使用群成员的昵称生成群名
     */
    private String createGroupName(GroupMemberProfile owner, List<GroupMemberProfile> members, String language) {
        try {
            String groupNameRaw = LanguageIdEnum.isEn(language) ? groupConfig.groupDefaultNameEn : groupConfig.groupDefaultNameIn;
            List<String> nicknameList = new ArrayList<>();
            nicknameList.add(owner.getNickName());
            nicknameList.addAll(members.stream().map(GroupMemberProfile::getNickName).filter(x -> !StringUtils.equals(owner.getNickName(), x)).collect(Collectors.toList()));
            LOGGER.info("nicknameList {}", nicknameList);
            String names = StringUtils.join(nicknameList, NAME_DELIMITER);
            LOGGER.info("names {}", names);
            int originLength = names.getBytes(StandardCharsets.UTF_8).length;
            LOGGER.info("originLength {}", originLength);
            int occupied = groupNameRaw.getBytes(StandardCharsets.UTF_8).length - PLACE_HOLDER_LENGTH;
            LOGGER.info("occupied {}", occupied);
            if (originLength > MAX_GROUP_NAME_BYTE_LENGTH - occupied) {
                occupied = occupied + PLACE_HOLDER_LENGTH * 2;
                names = CommonUtil.chunkStringByByteLength(names, MAX_GROUP_NAME_BYTE_LENGTH - occupied) + "...";
                LOGGER.info("chunked names {}", names);
            }

            return MessageFormat.format(groupNameRaw, names);
        } catch (Exception e) {
            LOGGER.info("Failed to create default group name", e);
            return DEFAULT_GROUP_NAME;
        }
    }

    @Deprecated
    @Override
    public ALResponse<GroupInfo> fetchGroupMetaInfo(String id, Long requestUid, boolean fetchMembers) {
        if (StringUtils.isBlank(id) || (fetchMembers && Objects.isNull(requestUid))) {
            return ALResponse.error(FAILED_TO_FETCH_GROUP_INFO, "Missing params");
        }

        ALResponse<GroupInfo> response = fetchGroupBaseInfo(id, requestUid);

        if (fetchMembers) {
            //群成员上限调整至2000，为兼容老版本该接口只返回前200个成员
            Optional.ofNullable(fetchGroupMembers(id, requestUid, 0, 200).getData())
                    .ifPresent(data -> response.getData().setMembers(data.getMembers()));
        }

        return response;
    }


    @GroupAccessControl(errorCode = FAILED_TO_FETCH_GROUP_INFO)
    @Override
    public ALResponse<GroupInfo> fetchGroupInfo(GroupBaseRequest request) {
        return this.fetchGroupBaseInfo(request.getGroupId(), request.getOperator());
    }

    @GroupAccessControl
    @Override
    public ALResponse<String> fetchGroupVersion(GroupBaseRequest request) {
        GroupIdRequest groupIdRequest = new GroupIdRequest();
        groupIdRequest.setGroupId(request.getGroupId());
        return iGroupService.getGroupInfoVersion(groupIdRequest);
    }

    private ALResponse<GroupInfo> fetchGroupBaseInfo(String id, Long requestUid) {
        GroupIdRequest request = new GroupIdRequest();
        request.setGroupId(id);

        GroupInfo groupInfo = new GroupInfo();
        ALResponse<com.akulaku.chat.service.api.domain.vo.group.GroupInfo> groupInfoResp;
        try {
            groupInfoResp = iGroupService.queryGroupDetail(request);
            LOGGER.info("Original group info -> {}", groupInfoResp);
        } catch (Throwable t) {
            LOGGER.error("Failed to invoke queryGroupDetail", t);
            return ALResponse.error(FAILED_TO_FETCH_GROUP_INFO);
        }

        if (!groupInfoResp.resultIsSuccess() || Objects.isNull(groupInfoResp.getData())) {
            LOGGER.warn("Failed to fetch group base info,request -> {},response -> {}", JsonUtil.toJson(request), groupInfoResp);
            return handleFetchGroupDetailError(groupInfoResp.getCode());
        }

        groupInfo.setId(id);
        groupInfo.setName(groupInfoResp.getData().getName());
        groupInfo.setAvatar(groupInfoResp.getData().getFaceUrl());
        groupInfo.setType(getLocalGroupType(id));
        groupInfo.setIntroduction(groupInfoResp.getData().getIntroduction());
        groupInfo.setOwner(groupInfoResp.getData().getOwnerId());
        groupInfo.setTotal(groupInfoResp.getData().getMemberNum());
        groupInfo.setMaxMemberNum(groupInfoResp.getData().getMaxMemberNum());
        groupInfo.setVersion(groupInfoResp.getData().getGroupVersion());
        groupInfo.setTopic(extractGroupTopic(groupInfoResp.getData()));

        queryGroupMemberRoles(id, Collections.singletonList(requestUid)).getData()
                .getMemberRoles().stream().filter(x -> Objects.equals(x.getUid(), requestUid))
                .findAny().ifPresent(x -> groupInfo.setRole(x.getRole()));

        return ALResponse.success(groupInfo);
    }

    private ALResponse<GroupInfo> handleFetchGroupDetailError(String errorCode) {
        if (ImErrorCode.USER_IS_NOT_GROUP_MEMBER.equals(errorCode)) {
            return ALResponse.error(ErrorCode.USER_IS_NOT_MEMBER);
        }

        if (ImErrorCode.GROUP_NOT_FOUND.equals(errorCode)) {
            return ALResponse.error(ErrorCode.GROUP_NOT_FOUND);
        }

        return ALResponse.error(FAILED_TO_FETCH_GROUP_INFO);
    }

    private Byte getLocalGroupType(String id) {
        return Optional.ofNullable(esManager.getLocalGroupInfo(id))
                .map(GroupInfo::getType).orElse(GroupTypeEnum.PRIVATE.getValue());
    }


    private String extractGroupTopic(com.akulaku.chat.service.api.domain.vo.group.GroupBaseInfo groupInfo) {
        Optional<AppDefinedItem> itemTopic = CollectionUtils.emptyIfNull(groupInfo.getAppDefinedData()).stream()
                .filter(x -> "topic".equals(x.getKey())).findFirst();
        return itemTopic.map(AppDefinedItem::getValue).orElse(null);
    }

    @GroupAccessControl(errorCode = ErrorCode.FAILED_TO_ADD_GROUP_MEMBERS)
    @Override
    public ALResponse<List<Long>> addMembers(AddMember addMember) {
        String groupId = addMember.getGroupId();
        Long operator = addMember.getOperator();
        List<GroupMemberProfile> membersToAdd = addMember.getMembersToAdd();

        if (CollectionUtils.isEmpty(membersToAdd)) {
            return ALResponse.error(ErrorCode.FAILED_TO_ADD_GROUP_MEMBERS, "Missing params");
        }

        AddGroupMemberRequest request = new AddGroupMemberRequest();
        request.setGroupId(groupId);
        request.setOperatorName(addMember.getOperatorName());
        request.setMemberList(membersToAdd.stream().map(x -> {
            GroupMember member = new GroupMember();
            member.setUid(x.getUid());
            member.setName(x.getNickName());
            return member;
        }).collect(Collectors.toList()));

        ALResponse<List<GroupMemberOperateResult>> response;
        try {
            response = iGroupService.addGroupMember(request);
        } catch (Throwable t) {
            LOGGER.error("Failed to invoke addGroupMember", t);
            return ALResponse.error(ErrorCode.FAILED_TO_ADD_GROUP_MEMBERS);
        }

        LOGGER.info("Add group members request -> {},response -> {}", request, response);

        if (!response.resultIsSuccess()) {
            LOGGER.error("addGroupMember fail,{}, error message -> {}", groupId, response.getMessage());
            return ALResponse.error(ErrorCode.FAILED_TO_ADD_GROUP_MEMBERS);
        }

        if (Objects.isNull(response.getData()) || CollectionUtils.isEmpty(response.getData())) {
            return ALResponse.success(Collections.emptyList());
        }

        List<Long> membersAdded = response.getData().stream().filter(x -> {
            //0 为失败；1 为成功；2 为已经是群成员
            return Objects.equals(x.getResult(), 1);
        }).map(x -> CommonUtil.accountToUid(x.getMemberAccount())).filter(Objects::nonNull).collect(Collectors.toList());

        //有新成员进群才发消息
        if (CollectionUtils.isNotEmpty(membersAdded)) {
            syncGroupMessageSender.syncGroupMemberCnt(groupId);
        }

        return ALResponse.success(membersAdded);
    }

    @GroupAccessControl(role = GroupMemberRoleEnum.OWNER, errorCode = ErrorCode.GROUP_OWNER_EXCEED_AUTHORITY)
    @Override
    public ALResponse<Void> removeMembers(RemoveMember removeMember) {
        String groupId = removeMember.getGroupId();
        List<GroupMemberProfile> membersToRemove = removeMember.getMembersToRemove();
        RemoveGroupMemberRequest request = new RemoveGroupMemberRequest();
        request.setGroupId(groupId);
        request.setOperatorName(removeMember.getOperatorName());
        request.setRemoveGroupMemberType(1);

        request.setMemberList(membersToRemove.stream().map(x -> {
            GroupMember member = new GroupMember();
            member.setUid(x.getUid());
            member.setName(x.getNickName());
            return member;
        }).collect(Collectors.toList()));

        ALResponse response;

        try {
            response = iGroupService.removeGroupMember(request);
        } catch (Throwable t) {
            LOGGER.info("Failed to remove the members,{} {}", groupId, membersToRemove, t);
            return ALResponse.error(ErrorCode.FAILED_TO_REMOVE_GROUP_MEMBERS);
        }

        LOGGER.info("Remove group members request -> {},response -> {}", request, response);

        if (response.resultIsSuccess()) {
            syncGroupMessageSender.syncGroupMemberCnt(groupId);

            return ALResponse.SUCCESS;
        }
        return ALResponse.error(ErrorCode.FAILED_TO_REMOVE_GROUP_MEMBERS);
    }

    @Override
    public ALResponse<Void> memberLeaveTheGroup(LeaveGroup leaveGroup) {
        String groupId = leaveGroup.getGroupId();
        GroupMemberProfile member = leaveGroup.getMember();

        if (StringUtils.isBlank(groupId) || Objects.isNull(member)) {
            return ALResponse.error(ErrorCode.FAILED_TO_REMOVE_GROUP_MEMBERS, "Missing params");
        }

        RemoveGroupMemberRequest request = new RemoveGroupMemberRequest();
        request.setGroupId(groupId);
        request.setOperatorName(member.getNickName());
        request.setRemoveGroupMemberType(2);

        GroupMember groupMember = new GroupMember();
        groupMember.setUid(member.getUid());
        groupMember.setName(member.getNickName());

        request.setMemberList(Collections.singletonList(groupMember));

        ALResponse response;

        try {
            response = iGroupService.removeGroupMember(request);
        } catch (Throwable t) {
            LOGGER.info("Failed to leave the group,{} {}", groupId, member, t);
            return ALResponse.error(ErrorCode.FAILED_TO_REMOVE_GROUP_MEMBERS);
        }

        LOGGER.info("Member leave group request -> {},response -> {}", request, response);

        if (response.resultIsSuccess()) {
            syncGroupMessageSender.syncGroupMemberCnt(groupId);
            return ALResponse.SUCCESS;
        }

        return ALResponse.error(ErrorCode.FAILED_TO_REMOVE_GROUP_MEMBERS);
    }

    @Override
    public ALResponse<Long> ownerLeaveTheGroup(String id, Long owner) {
        //only fetch 200 members
        ALResponse<GroupInfo> groupInfoResponse = this.fetchGroupMetaInfo(id, owner, true);

        if (!groupInfoResponse.resultIsSuccess() || Objects.isNull(groupInfoResponse.getData()) || CollectionUtils.isEmpty(groupInfoResponse.getData().getMembers())) {
            LOGGER.error("Owner failed to leave the group,fetch group info errors, response -> {}", groupInfoResponse);
            return ALResponse.error(ErrorCode.FAILED_TO_LEAVE_THE_GROUP);
        }

        GroupInfo groupInfo = groupInfoResponse.getData();

        //群主退群，只剩群主一人，解散群聊
        if (ownerIsTheLastOneInTheGroup(owner, groupInfo)) {
            //double check
            if (ownerIsTheLastOneInTheGroup(owner, this.fetchGroupMetaInfo(id, owner, true).getData())) {
                LOGGER.info("Owner is the last one in the group, group {} owner {},group will be deleted", id, owner);
                return this.deleteTheGroup(new GroupBaseRequest(id, owner)).resultIsSuccess() ?
                        ALResponse.SUCCESS : ALResponse.error(ErrorCode.FAILED_TO_LEAVE_THE_GROUP);
            }
        }

        //群主退群，设置新群主
        AtomicLong transferResult = new AtomicLong(TRANSFER_GROUP_OWNER_RESULT_FAILED);
        PollerUtils.poll(FieldConstants.TRANSFER_GROUP_OWNER_MAX_RETRIES, 200, () -> {
            Long newOwner = selectTheNewGroupOwner(owner, groupInfo.getMembers());
            LOGGER.info("Group {} owner {} new owner {}", id, owner, newOwner);
            if (Objects.isNull(newOwner)) {
                LOGGER.error("Owner failed to leave the group,can not find the new group owner, response -> {}", JSON.toJSONString(groupInfoResponse));
                transferResult.set(TRANSFER_GROUP_OWNER_RESULT_FAILED);
                return true;
            }

            transferResult.set(transferGroupOwner(id, owner, newOwner));
            return !Objects.equals(transferResult.get(), owner);
        });

        if (Objects.equals(transferResult.get(), TRANSFER_GROUP_OWNER_RESULT_FAILED)) {
            if (ownerIsTheLastOneInTheGroup(owner, this.fetchGroupMetaInfo(id, owner, true).getData())) {
                //只剩群主一人，解散群聊
                LOGGER.info("Owner is the last one in the group, group {} owner {},group will be deleted", id, owner);
                return this.deleteTheGroup(new GroupBaseRequest(id, owner)).resultIsSuccess() ?
                        ALResponse.success(0L) : ALResponse.error(ErrorCode.FAILED_TO_LEAVE_THE_GROUP);
            } else {
                return ALResponse.error(ErrorCode.FAILED_TO_LEAVE_THE_GROUP);
            }
        } else if (!Objects.equals(transferResult.get(), owner) && !Objects.equals(transferResult.get(), TRANSFER_GROUP_OWNER_RESULT_FAILED)) {
            //转移群主成功
            LOGGER.info("Transfer group owner success,group {},previous owner {},current owner {}", id, owner, transferResult.get());
            saveGroupDataForOwnerUpdated(id, transferResult.get());
            return ALResponse.success(transferResult.get());
        } else {
            return ALResponse.error(ErrorCode.FAILED_TO_LEAVE_THE_GROUP);
        }
    }

    /**
     * @description: 转移群主
     * @return: 返回newGroupOwner表示请求成功
     * 返回currentOwner表示请求失败，需要重试
     * 返回其他值(0)请求失败且不进行重试
     * @author: zouxy@akulaku.com
     * @date: 2021/11/1
     */
    private Long transferGroupOwner(String id, Long currentOwner, Long newGroupOwner) {
        UserProfileResp currentOwnerProfile = imUserService.getUserProfile(currentOwner).getData();
        UserProfileResp newGroupOwnerProfile = imUserService.getUserProfile(newGroupOwner).getData();

        if (Objects.isNull(currentOwnerProfile) || Objects.isNull(newGroupOwnerProfile)) {
            LOGGER.error("Fail to get group owner {} {}", currentOwnerProfile, newGroupOwnerProfile);
            return 0L;
        }

        if (!isGroupOwner(id, currentOwner).getData()) {
            LOGGER.error("Transfer group {} owner,but {} is not owner", id, currentOwner);
            return 0L;
        }

        OwnerExitGroupRequest request = new OwnerExitGroupRequest();
        request.setGroupId(id);

        GroupMember newOwner = new GroupMember();
        newOwner.setUid(newGroupOwner);
        newOwner.setName(newGroupOwnerProfile.getNickName());
        request.setNewOwner(newOwner);

        GroupMember owner = new GroupMember();
        owner.setUid(currentOwner);
        owner.setName(currentOwnerProfile.getNickName());
        request.setOwner(owner);
        ALResponse response;

        try {
            response = iGroupService.ownerExitGroup(request);
        } catch (Throwable t) {
            LOGGER.error("Invoke iGroupService.ownerExitGroup errors,request -> {}", request);
            return 0L;
        }

        LOGGER.info("Transfer group owner,request -> {},response -> {}", request, response);

        if (response.resultIsSuccess()) {
            return newGroupOwner;
        }

        if (theNewOwnerHasLeftTheGroup(response)) {
            LOGGER.info("The new group owner has left the group,group {} current {} new {}", id, currentOwner, newGroupOwner);
            return currentOwner;
        } else if (thePreviousOwnerFailedToLeaveTheGroup(response)) {
            LOGGER.info("The previous group owner failed  to leave the group,group {} current {}", id, currentOwner);
            return 0L;
        } else {
            return 0L;
        }
    }

    private boolean thePreviousOwnerFailedToLeaveTheGroup(ALResponse leaveGroupResponse) {
        return ImErrorCode.PREVIOUS_OWNER_FAILED_TO_LEAVE_THE_GROUP.equals(leaveGroupResponse.getCode());
    }

    private boolean theNewOwnerHasLeftTheGroup(ALResponse leaveGroupResponse) {
        return ImErrorCode.NEW_GROUP_OWNER_LEFT.equals(leaveGroupResponse.getCode());
    }

    private Long selectTheNewGroupOwner(Long currentOwner, List<GroupMemberProfile> members) {
        return members.stream().map(GroupMemberProfile::getUid).filter(uid -> !Objects.equals(currentOwner, uid)).findFirst().orElse(null);
    }

    @GroupAccessControl(role = GroupMemberRoleEnum.OWNER, errorCode = ErrorCode.FAILED_TO_DELETE_THE_GROUP)
    @Override
    public ALResponse<Void> deleteTheGroup(GroupBaseRequest request) {
        String groupId = request.getGroupId();
        Long owner = request.getOperator();
        DestroyGroupRequest destroyGroupRequest = new DestroyGroupRequest();
        destroyGroupRequest.setGroupId(groupId);
        ALResponse response;

        try {
            response = iGroupService.destroyGroup(destroyGroupRequest);
        } catch (Throwable t) {
            LOGGER.info("Failed to delete the group,{} {}", groupId, owner, t);
            return ALResponse.error(ErrorCode.FAILED_TO_DELETE_THE_GROUP);
        }

        LOGGER.info("Delete group request -> {},response -> {}", destroyGroupRequest, response);

        if (response.resultIsSuccess()) {
            SyncGroupDataMsg msg = new SyncGroupDataMsg();
            msg.setEvent(3);
            MQGroupDoc doc = new MQGroupDoc();
            doc.setGroupId(groupId);
            msg.setGroupDoc(doc);
            syncGroupMessageSender.syncGroupData(msg);
            removeDefaultGroupNameFlag(groupId);
        }

        return response.resultIsSuccess() ? ALResponse.SUCCESS : ALResponse.error(ErrorCode.FAILED_TO_DELETE_THE_GROUP);
    }

    @GroupAccessControl(errorCode = ErrorCode.FAILED_TO_UPDATE_GROUP_NAME)
    @Override
    public ALResponse<String> updateGroupName(UpdateName updateName) {
        String groupId = updateName.getGroupId();
        String name = updateName.getGroupName();
        String operatorName = updateName.getOperatorName();

        if (StringUtils.isBlank(groupId) || StringUtils.isBlank(name) || StringUtils.isBlank(operatorName)) {
            return ALResponse.error(ErrorCode.FAILED_TO_UPDATE_GROUP_NAME);
        }

        ModifyGroupInfoRequest request = new ModifyGroupInfoRequest();
        request.setGroupId(groupId);
        request.setName(name);
        request.setOperatorName(operatorName);

        ALResponse response;
        try {
            response = iGroupService.modifyGroupInfo(request);
        } catch (Throwable t) {
            LOGGER.info("Failed to update the group name,{} {}", groupId, name, t);
            return ALResponse.error(ErrorCode.FAILED_TO_UPDATE_GROUP_NAME);
        }

        if (response.resultIsSuccess()) {
            SyncGroupDataMsg msg = new SyncGroupDataMsg();
            msg.setEvent(2);
            MQGroupDoc doc = new MQGroupDoc();
            doc.setGroupId(groupId);
            doc.setGroupName(name);
            msg.setGroupDoc(doc);
            syncGroupMessageSender.syncGroupData(msg);
            removeDefaultGroupNameFlag(groupId);
        }

        return response.resultIsSuccess() ? ALResponse.success(name) : ALResponse.error(ErrorCode.FAILED_TO_UPDATE_GROUP_NAME);
    }


    @GroupAccessControl(role = GroupMemberRoleEnum.OWNER, errorCode = ErrorCode.FAILED_TO_MODIFY_GROUP_INFO)
    @Override
    public ALResponse<Void> modifyGroupInfo(GroupInfoModifyReq request) {
        ModifyGroupInfoRequest modifyGroupInfoRequest = new ModifyGroupInfoRequest();
        modifyGroupInfoRequest.setGroupId(request.getGroupId());
        modifyGroupInfoRequest.setOperatorName(imUserService.getUserProfile(request.getUid()).getData().getNickName());

        if (Objects.nonNull(request.getGroupIntroduction())) {
            modifyGroupInfoRequest.setIntroduction(request.getGroupIntroduction());
        }

        if (Objects.nonNull(request.getGroupTopic())) {
            AppDefinedItem itemTopic = new AppDefinedItem();
            itemTopic.setKey("topic");
            itemTopic.setValue(request.getGroupTopic());
            modifyGroupInfoRequest.setAppDefinedData(Collections.singletonList(itemTopic));
        }

        ALResponse modifyGroupInfoResponse;
        try {
            modifyGroupInfoResponse = iGroupService.modifyGroupInfo(modifyGroupInfoRequest);
        } catch (Exception e) {
            LOGGER.error("Failed to modify group info request -> {}", modifyGroupInfoRequest, e);
            return ALResponse.error(ErrorCode.FAILED_TO_MODIFY_GROUP_INFO);
        }

        LOGGER.info("Modify group info request -> {},response -> {}", modifyGroupInfoRequest, modifyGroupInfoResponse);

        if (Objects.nonNull(modifyGroupInfoResponse) && modifyGroupInfoResponse.resultIsSuccess()) {
            SyncGroupDataMsg msg = new SyncGroupDataMsg();
            msg.setEvent(2);
            MQGroupDoc doc = new MQGroupDoc();
            doc.setGroupId(request.getGroupId());
            if (Objects.nonNull(request.getGroupTopic())) {
                doc.setGroupTopic(Integer.valueOf(request.getGroupTopic()));
            }
            if (Objects.nonNull(request.getGroupIntroduction())) {
                doc.setGroupIntroduction(request.getGroupIntroduction());
            }

            msg.setGroupDoc(doc);
            syncGroupMessageSender.syncGroupData(msg);
        }

        return ALResponse.SUCCESS;
    }

    @Override
    public ALResponse<GroupMemberRoleResp> queryGroupMemberRoles(String id, List<Long> uidList) {
        GroupMemberRoleResp resp = new GroupMemberRoleResp();
        resp.setGroupId(id);

        if (StringUtils.isBlank(id) || CollectionUtils.isEmpty(uidList)) {
            resp.setMemberRoles(Collections.emptyList());
            return ALResponse.success(resp);
        }

        GetRoleInGroupRequest request = new GetRoleInGroupRequest();
        request.setGroupId(id);
        request.setUserAccount(uidList.stream().map(x -> CommonUtil.uidToAccount(x, true)).collect(Collectors.toList()));
        ALResponse<GetRoleInGroupResponse> response = null;

        try {
            response = iGroupService.getRoleInGroup(request);
        } catch (Exception e) {
            LOGGER.error("Failed to query group member roles, request -> {}", request, e);
            resp.setMemberRoles(Collections.emptyList());
        }

        LOGGER.info("GetRoleInGroup request -> {} response -> {}", request, response);

        if (Objects.nonNull(response) && Objects.nonNull(response.getData())) {
            resp.setMemberRoles(CollectionUtils.emptyIfNull(response.getData().getUserIdList()).stream()
                    .map(x -> {
                        GroupMemberRoleResp.MemberRole memberRole = new GroupMemberRoleResp.MemberRole();
                        memberRole.setUid(CommonUtil.accountToUid(x.getMemberAccount()));
                        memberRole.setRole(GroupMemberRoleEnum.valueOf(x.getRole().toUpperCase()).getValue());
                        memberRole.setNotMember(GroupMemberRoleEnum.NOTMEMBER.getValue().equals(memberRole.getRole()));
                        return memberRole;
                    }).collect(Collectors.toList()));
        } else {
            resp.setMemberRoles(Collections.emptyList());
        }

        return ALResponse.success(resp);
    }

    @Override
    public ALResponse<FetchMembersResp> fetchGroupMembers(String id, Long requestUid, int offset, int limit) {
        CompletableFuture<GetGroupMemberInforResponse> membersOriginRespFuture = CompletableFuture.supplyAsync(() -> fetchGroupMembers(id, offset, limit),
                ThreadPoolFactory.getInstance().getThreadPoolExecutor());
        CompletableFuture<Boolean> isMemberFuture = CompletableFuture.supplyAsync(() -> isGroupMember(id, requestUid).getData(),
                ThreadPoolFactory.getInstance().getThreadPoolExecutor());
        CompletableFuture<Void> combinedFutures = CompletableFuture.allOf(membersOriginRespFuture, isMemberFuture);

        GetGroupMemberInforResponse membersOriginResp;
        Boolean isMember;

        try {
            combinedFutures.get(5, TimeUnit.SECONDS);
            membersOriginResp = membersOriginRespFuture.get();
            isMember = isMemberFuture.get();
        } catch (Throwable t) {
            LOGGER.error("Get Group combinedFutures {} errors", id, t);
            return ALResponse.error(FAILED_TO_FETCH_GROUP_INFO);
        }

        if (Objects.isNull(membersOriginResp) || !isMember) {
            LOGGER.error("Failed to fetch group members group -> {}", id);
            return ALResponse.error(FAILED_TO_FETCH_GROUP_INFO);
        }

        FetchMembersResp resp = new FetchMembersResp();
        resp.setGroupId(id);
        resp.setTotal(membersOriginResp.getMemberNum());
        resp.setMembers(CollectionUtils.emptyIfNull(membersOriginResp.getMemberList()).stream().map(x -> {
            GroupMemberProfile member = new GroupMemberProfile();
            member.setUid(CommonUtil.accountToUid(x.getMemberAccount()));
            member.setRole(GroupMemberRoleEnum.valueOf(x.getRole().toUpperCase()).getValue());
            member.setTimAccount(x.getMemberAccount());
            return member;
        }).collect(Collectors.toList()));

        return ALResponse.success(resp);
    }


    private GetGroupMemberInforResponse fetchGroupMembers(String id, int offset, int limit) {
        GetGroupMemberInfoRequest request = new GetGroupMemberInfoRequest();
        request.setGroupId(id);
        request.setOffset(offset);
        request.setLimit(Math.min(limit, 100));
        ALResponse<GetGroupMemberInforResponse> originResponse;

        try {
            originResponse = iGroupService.getGroupMemberInfo(request);
        } catch (Exception e) {
            LOGGER.error("Failed to fetch group members, request -> {}", request, e);
            return null;
        }

        if (Objects.isNull(originResponse) || Objects.isNull(originResponse.getData())) {
            LOGGER.error("Failed to fetch group members, request -> {} response -> {}", request, originResponse);
            return null;
        }

        return originResponse.getData();
    }


    @Override
    public ALResponse<Void> updateGroupMaxNumber(String groupId, Long uid, Integer maxNumber) {
        ModifyGroupInfoRequest modifyGroupInfoRequest = new ModifyGroupInfoRequest();
        modifyGroupInfoRequest.setGroupId(groupId);
        modifyGroupInfoRequest.setOperatorName(imUserService.getUserProfile(uid).getData().getNickName());
        modifyGroupInfoRequest.setMaxMemberNum(maxNumber);

        ALResponse modifyGroupInfoResponse;
        try {
            modifyGroupInfoResponse = iGroupService.modifyGroupInfo(modifyGroupInfoRequest);
        } catch (Exception e) {
            LOGGER.error("Failed to update group max number request -> {}", modifyGroupInfoRequest, e);
            return ALResponse.error(ErrorCode.FAILED_TO_MODIFY_GROUP_INFO);
        }

        LOGGER.info("Modify group member max number request -> {},response -> {}", modifyGroupInfoRequest, modifyGroupInfoResponse);

        return ALResponse.SUCCESS;
    }

    @Override
    public ALResponse<Void> joinGroup(JoinGroup joinGroup) {
        JoinGroupRequest request = new JoinGroupRequest();
        request.setGroupId(joinGroup.getGroupId());
        GroupMember member = new GroupMember();
        request.setMember(member);

        member.setUid(joinGroup.getMember().getUid());
        member.setName(joinGroup.getMember().getNickName());
        member.setRole(GroupMemberRoleEnum.MEMBER.getValue());

        ALResponse<GroupMemberOperateResult> response;
        try {
            response = iGroupService.joinGroup(request);
        } catch (Exception e) {
            LOGGER.error("Failed to join group request {} ", request, e);
            return ALResponse.error(ErrorCode.FAILED_TO_JOIN_GROUP_MEMBERS);
        }

        LOGGER.info("Join group request {} response {}", request, response);

        if (Objects.nonNull(response) && response.resultIsSuccess()) {
            syncGroupMessageSender.syncGroupMemberCnt(joinGroup.getGroupId());
            return ALResponse.SUCCESS;
        } else {
            return ALResponse.error(ErrorCode.FAILED_TO_JOIN_GROUP_MEMBERS);
        }
    }


    private boolean ownerIsTheLastOneInTheGroup(Long owner, GroupInfo groupInfo) {
        return groupInfo.getMembers().size() == 1 && Objects.equals(groupInfo.getOwner(), owner) && groupInfo.getMembers().stream().allMatch(x -> Objects.equals(x.getUid(), owner));
    }

    private void setDefaultGroupNameFlag(String id) {
        redisManager.set(RedisKeys.GROUP_DEFAULT_NAME_FLAG, id, id, groupConfig.defaultGroupNameFlagExpiredAtDays, TimeUnit.DAYS);
    }

    private void removeDefaultGroupNameFlag(String id) {
        redisManager.delete(RedisKeys.GROUP_DEFAULT_NAME_FLAG, id);
    }


    private void saveGroupDataForOwnerUpdated(String id, long owner) {
        SyncGroupDataMsg msg = new SyncGroupDataMsg();
        msg.setEvent(2);
        MQGroupDoc doc = new MQGroupDoc();
        doc.setGroupId(id);
        doc.setOwner(owner);
        msg.setGroupDoc(doc);
        syncGroupMessageSender.syncGroupData(msg);
        syncGroupMessageSender.syncGroupMemberCnt(id);
    }

    private void saveGroupDataAsync(AddPublicGroup req, Byte groupType) {
        SyncGroupDataMsg msg = new SyncGroupDataMsg();
        msg.setEvent(1);
        MQGroupDoc doc = new MQGroupDoc();
        doc.setGroupId(req.getId());
        doc.setGroupName(req.getName());
        doc.setOwner(req.getOwner().getUid());
        doc.setTotalMember(1);
        doc.setGroupType(groupType);
        doc.setGroupTopic(Integer.valueOf(req.getTopic()));
        doc.setGroupIntroduction(req.getIntroduction());
        doc.setActivityScore(Objects.nonNull(req.getScore()) ? req.getScore() : getRandomScore());
        msg.setGroupDoc(doc);
        syncGroupMessageSender.syncGroupData(msg);
    }

    private Integer getRandomScore() {
        if (null == scoreArray) {
            // 初始化权重数组，按权重加入数组
            LOGGER.info("init score weights array");
            scoreArray = new Integer[100];
            Iterator<Map.Entry<Integer, Integer>> ite = groupConfig.scoreWeights.entrySet().iterator();
            int index = 0;
            while (ite.hasNext()) {
                Map.Entry<Integer, Integer> entry = ite.next();
                for (int i = 0; i < entry.getValue(); i++) {
                    scoreArray[index] = entry.getKey();
                    index++;
                }
            }
        }

        // 随机取值0-100(不包含100)
        return scoreArray[new SecureRandom().nextInt(100)];
    }
}
