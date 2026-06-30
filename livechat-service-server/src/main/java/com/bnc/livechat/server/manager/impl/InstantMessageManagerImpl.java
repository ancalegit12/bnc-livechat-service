package com.bnc.livechat.server.manager.impl;

import com.akulaku.chat.service.api.constant.MsgPriorityEnum;
import com.akulaku.chat.service.api.domain.vo.account.UserInfo;
import com.akulaku.chat.service.api.domain.vo.group.SendGroupCustomMsgContent;
import com.akulaku.chat.service.api.domain.vo.group.SendGroupCustomMsgRequest;
import com.akulaku.chat.service.api.domain.vo.message.OfflinePushInfo;
import com.akulaku.platform.components.base.util.domain.ALResponse;
import com.akulaku.platform.components.serviceframework.client.annotations.ALClient;
import com.alibaba.fastjson.JSONObject;
import com.bnc.livechat.api.constant.FieldConstants;
import com.bnc.livechat.api.dto.UserProfileResp;
import com.bnc.livechat.api.dto.group.GroupInfo;
import com.bnc.livechat.api.dto.group.basic.GroupBaseRequest;
import com.bnc.livechat.api.dto.message.MessageSource;
import com.bnc.livechat.api.dto.message.RedPacketGroupMsgReq;
import com.bnc.livechat.api.dto.message.RedPacketShareMsgReq;
import com.bnc.livechat.api.dto.message.RedPaketNoticeMessage;
import com.bnc.livechat.api.eum.ConversationTypeEnum;
import com.bnc.livechat.api.eum.LanguageIdEnum;
import com.bnc.livechat.api.eum.MessageTypeEnum;
import com.bnc.livechat.api.eum.RedPaketNoticeSceneEnum;
import com.bnc.livechat.api.service.ImGroupService;
import com.bnc.livechat.api.service.ImUserService;
import com.bnc.livechat.red.packet.api.core.angpao.PacketIdUtil;
import com.bnc.livechat.red.packet.api.dto.RedPacketBriefInfo;
import com.bnc.livechat.red.packet.api.service.RedPacketService;
import com.bnc.livechat.server.config.GroupConfig;
import com.bnc.livechat.server.config.RedPacketConfig;
import com.bnc.livechat.server.manager.EsManager;
import com.bnc.livechat.server.manager.InstantMessageManager;
import com.bnc.livechat.server.manager.TransferManager;
import com.bnc.livechat.server.mq.MessagePipeSender;
import com.bnc.livechat.server.util.LivechatMessageUtils;
import com.bnc.neith.basic.exception.BybException;
import com.google.common.base.Preconditions;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.MessageFormat;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static com.bnc.livechat.api.constant.FieldConstants.*;
import static com.bnc.livechat.api.constant.FieldConstants.OFFLINE_EXTRA_KEY_CONVERSATION_TYPE;
import static com.bnc.livechat.server.util.CommonUtil.escapeNickname;
import static com.bnc.livechat.server.util.CommonUtil.removeBrackets;

@Service
public class InstantMessageManagerImpl implements InstantMessageManager {

    @Resource
    private GroupConfig groupConfig;

    @Resource
    private RedPacketConfig redPacketConfig;

    @Resource
    private ImGroupService imGroupService;

    @Resource
    private ImUserService imUserService;

    @Resource
    private EsManager esManager;

    @Resource
    private MessagePipeSender messagePipeSender;
    @Resource
    private TransferManager transferManager;

    @ALClient
    private RedPacketService redPacketService;

    private static final String NAME_DELIMITER = ",";

    private static final Logger LOGGER = LoggerFactory.getLogger(InstantMessageManagerImpl.class);

    @Override
    public void sendOpenAccountGroupNotice(String id, Long requestUid, List<String> names) {
        if (!groupConfig.enableOpenAccountGroupNotice) {
            return;
        }

        if (StringUtils.isBlank(id) || Objects.isNull(requestUid) || CollectionUtils.isEmpty(names)) {
            return;
        }

        Map<String, Object> msgContent = setOpenAccountNoticeContent(names);
        if (MapUtils.isEmpty(msgContent)) {
            LOGGER.warn("Shall not send notice due to set content errors");
            return;
        }

        MessageSource<Map<String, Object>> source = new MessageSource<>();
        source.setFrom(requestUid);
        source.setTo(id);
        source.setConversationType(ConversationTypeEnum.GROUP.getValue());
        source.setMessageType(MessageTypeEnum.GROUP_CUSTOM_LINK_MESSAGE.getValue());
        source.setPayload(msgContent);
        messagePipeSender.sendMessage(source);
    }

    private Map<String, Object> setOpenAccountNoticeContent(List<String> names) {
        String namesString = buildNamesString(names);

        String headEn;
        String headIn;

        if (names.size() <= groupConfig.openAccountGroupNoticeShortTextLimit) {
            headEn = groupConfig.openAccountGroupNoticeShortHeadEn.replace("NAME_PLACEHOLDER", namesString);
            headIn = groupConfig.openAccountGroupNoticeShortHeadIn.replace("NAME_PLACEHOLDER", namesString);
        } else {
            headEn = groupConfig.openAccountGroupNoticeLongHeadEn.replace("NAME_PLACEHOLDER", namesString).replace("TOTAL_PLACEHOLDER", String.valueOf(names.size()));
            headIn = groupConfig.openAccountGroupNoticeLongHeadIn.replace("NAME_PLACEHOLDER", namesString).replace("TOTAL_PLACEHOLDER", String.valueOf(names.size()));
        }

        Map<String, Object> enContent = new HashMap<>(4);
        enContent.put("head", headEn);
        enContent.put("tail", groupConfig.openAccountGroupNoticeTailEn);
        enContent.put("link", groupConfig.groupNoticeLink);
        enContent.put("prompt", headEn + groupConfig.openAccountGroupNoticeTailEn);

        Map<String, Object> inContent = new HashMap<>(4);
        inContent.put("head", headIn);
        inContent.put("tail", groupConfig.openAccountGroupNoticeTailIn);
        inContent.put("link", groupConfig.groupNoticeLink);
        inContent.put("prompt", headIn + groupConfig.openAccountGroupNoticeTailIn);

        Map<String, Object> msgContent = new HashMap<>(2);
        msgContent.put(LanguageIdEnum.EN.toValue(), enContent);
        msgContent.put(LanguageIdEnum.IN.toValue(), inContent);

        return msgContent;
    }

    private String buildNamesString(List<String> names) {
        List<String> nameList = names.stream().limit(groupConfig.openAccountGroupNoticeShortTextLimit).collect(Collectors.toList());
        return StringUtils.join(nameList, NAME_DELIMITER);
    }


    /**
     * @param: id 群id
     * @param: requestUid 请求者uid
     * @description: 发送分享群提示消息
     * @author: zouxy@akulaku.com
     * @date: 2021/12/15
     */
    @Override
    public void sendShareGroupNotice(String id, Long requestUid, List<Long> targets) {
        if (!groupConfig.enableShareGroupNotice) {
            return;
        }

        try {
            ALResponse<GroupInfo> groupInfoResponse = imGroupService.fetchGroupInfo(new GroupBaseRequest(id, requestUid));

            if (!groupInfoResponse.resultIsSuccess()) {
                return;
            }

            Map<String, Object> msgContent = getShareGroupNoticeContent(id, groupInfoResponse.getData().getName());
            if (MapUtils.isEmpty(msgContent)) {
                LOGGER.warn("Shall not send notice due to set content errors");
                return;
            }

            if (CollectionUtils.isNotEmpty(targets)) {
                targets.add(requestUid);
            }

            MessageSource<Map<String, Object>> source = new MessageSource<>();
            source.setFrom(requestUid);
            source.setTo(id);
            source.setConversationType(ConversationTypeEnum.GROUP.getValue());
            source.setMessageType(MessageTypeEnum.GROUP_CUSTOM_LINK_MESSAGE.getValue());
            source.setPayload(msgContent);
            source.setSendMsgControl(new String[]{"NoUnread", "NoLastMsg"});
            source.setVisibleMembers(targets);

            messagePipeSender.sendMessage(source);
        } catch (Throwable t) {
            LOGGER.error("Failed to send ShareGroupNotice {} {} ", id, requestUid, t);
        }
    }

    @Override
    public void sendGroupAddMemberNotice(String id, Long requestUid, List<Long> targets) {
        if (!groupConfig.enableGroupNotice) {
            return;
        }

        try {
            ALResponse<GroupInfo> groupInfoResponse = imGroupService.fetchGroupInfo(new GroupBaseRequest(id, requestUid));

            if (!groupInfoResponse.resultIsSuccess()) {
                return;
            }

            Map<String, Object> msgContent = getGroupNoticeContent(requestUid, targets);
            if (MapUtils.isEmpty(msgContent)) {
                LOGGER.warn("Shall not send group notice due to set content errors");
                return;
            }

            if (CollectionUtils.isNotEmpty(targets)) {
                targets.add(requestUid);
            }

            MessageSource<Map<String, Object>> source = new MessageSource<>();
            source.setFrom(requestUid);
            source.setTo(id);
            source.setConversationType(ConversationTypeEnum.GROUP.getValue());
            source.setMessageType(MessageTypeEnum.GROUP_SYSTEM_NOTICE.getValue());
            source.setPayload(msgContent);
            source.setSendMsgControl(new String[]{"NoUnread", "NoLastMsg"});
            source.setVisibleMembers(targets);

            messagePipeSender.sendMessage(source);
        } catch (Throwable t) {
            LOGGER.error("Failed to send GroupNotice {} {} ", id, requestUid, t);
        }
    }

    @Override
    public void sendGroupJoinNotice(String id, Long memberUid, String nickName) {
        if (!groupConfig.enableGroupNotice) {
            return;
        }

        try {
            ALResponse<GroupInfo> groupInfoResponse = imGroupService.fetchGroupInfo(new GroupBaseRequest(id, memberUid));

            if (!groupInfoResponse.resultIsSuccess()) {
                return;
            }

            Map<String, Object> msgContent = getGroupJoinNoticeContent(nickName);
            if (MapUtils.isEmpty(msgContent)) {
                LOGGER.warn("Shall not send group notice due to set content errors");
                return;
            }

            List<Long> targets = new ArrayList<>(2);
            targets.add(memberUid);
            targets.add(groupInfoResponse.getData().getOwner());

            MessageSource<Map<String, Object>> source = new MessageSource<>();
            source.setFrom(memberUid);
            source.setTo(id);
            source.setConversationType(ConversationTypeEnum.GROUP.getValue());
            source.setMessageType(MessageTypeEnum.GROUP_SYSTEM_NOTICE.getValue());
            source.setPayload(msgContent);
            source.setSendMsgControl(new String[]{"NoUnread", "NoLastMsg"});
            source.setVisibleMembers(targets);

            messagePipeSender.sendMessage(source);
        } catch (Throwable t) {
            LOGGER.error("Failed to send GroupNotice {} {} ", id, memberUid, t);
        }
    }

    @Override
    public void sendGroupRemoveMemberNotice(String id, Long requestUid, List<Long> targets) {
        if (!groupConfig.enableGroupNotice) {
            return;
        }

        try {
            ALResponse<GroupInfo> groupInfoResponse = imGroupService.fetchGroupInfo(new GroupBaseRequest(id, requestUid));

            if (!groupInfoResponse.resultIsSuccess()) {
                return;
            }

            Map<String, Object> msgContent = getGroupRemoveNoticeContent(requestUid, targets);
            if (MapUtils.isEmpty(msgContent)) {
                LOGGER.warn("Shall not send group notice due to set content errors");
                return;
            }

            if (CollectionUtils.isNotEmpty(targets)) {
                targets.add(requestUid);
            }

            MessageSource<Map<String, Object>> source = new MessageSource<>();
            source.setFrom(requestUid);
            source.setTo(id);
            source.setConversationType(ConversationTypeEnum.GROUP.getValue());
            source.setMessageType(MessageTypeEnum.GROUP_SYSTEM_NOTICE.getValue());
            source.setPayload(msgContent);
            source.setSendMsgControl(new String[]{"NoUnread", "NoLastMsg"});
            source.setVisibleMembers(targets);

            messagePipeSender.sendMessageAsync(source);
        } catch (Throwable t) {
            LOGGER.error("Failed to send GroupNotice {} {} ", id, requestUid, t);
        }
    }

    @Override
    public void sendGroupQuitNotice(String id, Long ownerUid, String nickName) {
        if (!groupConfig.enableGroupNotice) {
            return;
        }

        try {
            ALResponse<GroupInfo> groupInfoResponse = imGroupService.fetchGroupInfo(new GroupBaseRequest(id, ownerUid));

            if (!groupInfoResponse.resultIsSuccess()) {
                return;
            }

            Map<String, Object> msgContent = getGroupQuitNoticeContent(nickName);
            if (MapUtils.isEmpty(msgContent)) {
                LOGGER.warn("Shall not send group notice due to set content errors");
                return;
            }

            List<Long> targets = new ArrayList<>(2);
            targets.add(ownerUid);

            MessageSource<Map<String, Object>> source = new MessageSource<>();
            source.setFrom(ownerUid);
            source.setTo(id);
            source.setConversationType(ConversationTypeEnum.GROUP.getValue());
            source.setMessageType(MessageTypeEnum.GROUP_SYSTEM_NOTICE.getValue());
            source.setPayload(msgContent);
            source.setSendMsgControl(new String[]{"NoUnread", "NoLastMsg"});
            source.setVisibleMembers(targets);

            messagePipeSender.sendMessage(source);
        } catch (Throwable t) {
            LOGGER.error("Failed to send GroupNotice {} {} ", id, ownerUid, t);
        }
    }

    private Map<String, Object> getShareGroupNoticeContent(String id, String groupName) {

        String link = StringUtils.isNotBlank(groupConfig.shareGroupNoticeLink) ? MessageFormat.format(groupConfig.shareGroupNoticeLink, id, groupName) : "";

        Map<String, Object> enContent = new HashMap<>(4);
        enContent.put("head", groupConfig.shareGroupNoticeHeadEn);
        enContent.put("tail", groupConfig.shareGroupNoticeTailEn);
        enContent.put("link", link);
        enContent.put("prompt", groupConfig.shareGroupNoticeHeadEn + groupConfig.shareGroupNoticeTailEn);

        Map<String, Object> inContent = new HashMap<>(4);
        inContent.put("head", groupConfig.shareGroupNoticeHeadIn);
        inContent.put("tail", groupConfig.shareGroupNoticeTailIn);
        inContent.put("link", link);
        inContent.put("prompt", groupConfig.shareGroupNoticeHeadIn + groupConfig.shareGroupNoticeTailIn);

        Map<String, Object> msgContent = new HashMap<>(2);
        msgContent.put(LanguageIdEnum.EN.toValue(), enContent);
        msgContent.put(LanguageIdEnum.IN.toValue(), inContent);

        return msgContent;
    }

    private Map<String, Object> getGroupNoticeContent(Long requestUid, List<Long> targets) {
        Map<String, Object> msgBody = new HashMap<>(2);
        Map<String, Object> enContent = new HashMap<>();
        Map<String, Object> inContent = new HashMap<>();
        msgBody.put(LanguageIdEnum.EN.toValue(), enContent);
        msgBody.put(LanguageIdEnum.IN.toValue(), inContent);
        enContent.put("scrollBottom", true);
        inContent.put("scrollBottom", true);

        // 获取操作人的昵称
        ALResponse<UserProfileResp> oprUserProfile = imUserService.getUserProfile(requestUid);
        if (oprUserProfile.resultIsSuccess() && Objects.nonNull(oprUserProfile.getData())) {
            String oprNickName = oprUserProfile.getData().getNickName();

            if (!targets.isEmpty() && targets.size() == 1) {
                // 邀请单人进群
                Long uid = targets.get(0);
                ALResponse<UserProfileResp> userProfile = imUserService.getUserProfile(uid);
                if (userProfile.resultIsSuccess() && Objects.nonNull(userProfile.getData())) {
                    enContent.put("text", String.format(groupConfig.groupAddOneMemberNoticeEn, oprNickName, userProfile.getData().getNickName()));
                    enContent.put("prompt", String.format(groupConfig.groupAddOneMemberNoticeEn, oprNickName, userProfile.getData().getNickName()));
                    inContent.put("text", String.format(groupConfig.groupAddOneMemberNoticeIn, oprNickName, userProfile.getData().getNickName()));
                    inContent.put("prompt", String.format(groupConfig.groupAddOneMemberNoticeIn, oprNickName, userProfile.getData().getNickName()));
                }
            }

            if (!targets.isEmpty() && targets.size() >= 2) {
                // 邀请多人进群
                List<UserProfileResp> userProfileList = esManager.getUserProfileByUidList(targets);
                UserProfileResp firstUser = userProfileList.get(0);
                UserProfileResp secondUser = userProfileList.get(1);
                enContent.put("text", String.format(groupConfig.groupAddMultiMemberNoticeEn, oprNickName, firstUser.getNickName(), secondUser.getNickName()));
                enContent.put("prompt", String.format(groupConfig.groupAddMultiMemberNoticeEn, oprNickName, firstUser.getNickName(), secondUser.getNickName()));
                inContent.put("text", String.format(groupConfig.groupAddMultiMemberNoticeIn, oprNickName, firstUser.getNickName(), secondUser.getNickName()));
                inContent.put("prompt", String.format(groupConfig.groupAddMultiMemberNoticeIn, oprNickName, firstUser.getNickName(), secondUser.getNickName()));
            }
        }

        return msgBody;
    }

    private Map<String, Object> getGroupRemoveNoticeContent(Long requestUid, List<Long> targets) {
        Map<String, Object> msgBody = new HashMap<>(2);
        Map<String, Object> enContent = new HashMap<>();
        Map<String, Object> inContent = new HashMap<>();
        msgBody.put(LanguageIdEnum.EN.toValue(), enContent);
        msgBody.put(LanguageIdEnum.IN.toValue(), inContent);
        enContent.put("scrollBottom", true);
        inContent.put("scrollBottom", true);

        // 获取操作人的昵称
        ALResponse<UserProfileResp> oprUserProfile = imUserService.getUserProfile(requestUid);
        if (oprUserProfile.resultIsSuccess() && Objects.nonNull(oprUserProfile.getData())) {
            String oprNickName = oprUserProfile.getData().getNickName();

            if (!targets.isEmpty() && targets.size() == 1) {
                // 踢一个人出群
                Long uid = targets.get(0);
                ALResponse<UserProfileResp> userProfile = imUserService.getUserProfile(uid);
                if (userProfile.resultIsSuccess() && Objects.nonNull(userProfile.getData())) {
                    enContent.put("text", String.format(groupConfig.groupRemoveOneMemberNoticeEn, oprNickName, userProfile.getData().getNickName()));
                    enContent.put("prompt", String.format(groupConfig.groupRemoveOneMemberNoticeEn, oprNickName, userProfile.getData().getNickName()));
                    inContent.put("text", String.format(groupConfig.groupRemoveOneMemberNoticeIn, oprNickName, userProfile.getData().getNickName()));
                    inContent.put("prompt", String.format(groupConfig.groupRemoveOneMemberNoticeIn, oprNickName, userProfile.getData().getNickName()));
                }
            }

            if (!targets.isEmpty() && targets.size() >= 2) {
                // 踢多个人出群
                List<UserProfileResp> userProfileList = esManager.getUserProfileByUidList(targets);
                UserProfileResp firstUser = userProfileList.get(0);
                UserProfileResp secondUser = userProfileList.get(1);
                enContent.put("text", String.format(groupConfig.groupRemoveMultiMemberNoticeEn, oprNickName, firstUser.getNickName(), secondUser.getNickName()));
                enContent.put("prompt", String.format(groupConfig.groupRemoveMultiMemberNoticeEn, oprNickName, firstUser.getNickName(), secondUser.getNickName()));
                inContent.put("text", String.format(groupConfig.groupRemoveMultiMemberNoticeIn, oprNickName, firstUser.getNickName(), secondUser.getNickName()));
                inContent.put("prompt", String.format(groupConfig.groupRemoveMultiMemberNoticeIn, oprNickName, firstUser.getNickName(), secondUser.getNickName()));
            }
        }

        return msgBody;
    }

    private Map<String, Object> getGroupJoinNoticeContent(String nickName) {
        Map<String, Object> msgBody = new HashMap<>(2);
        Map<String, Object> enContent = new HashMap<>();
        Map<String, Object> inContent = new HashMap<>();
        msgBody.put(LanguageIdEnum.EN.toValue(), enContent);
        msgBody.put(LanguageIdEnum.IN.toValue(), inContent);
        enContent.put("scrollBottom", true);
        inContent.put("scrollBottom", true);

        enContent.put("text", String.format(groupConfig.groupJoinMemberNoticeEn, nickName));
        enContent.put("prompt", String.format(groupConfig.groupJoinMemberNoticeEn, nickName));
        inContent.put("text", String.format(groupConfig.groupJoinMemberNoticeIn, nickName));
        inContent.put("prompt", String.format(groupConfig.groupJoinMemberNoticeIn, nickName));


        return msgBody;
    }

    private Map<String, Object> getGroupQuitNoticeContent(String nickName) {
        Map<String, Object> msgBody = new HashMap<>(2);
        Map<String, Object> enContent = new HashMap<>();
        Map<String, Object> inContent = new HashMap<>();
        msgBody.put(LanguageIdEnum.EN.toValue(), enContent);
        msgBody.put(LanguageIdEnum.IN.toValue(), inContent);
        enContent.put("scrollBottom", true);
        inContent.put("scrollBottom", true);

        enContent.put("text", String.format(groupConfig.groupQuitMemberNoticeEn, nickName));
        enContent.put("prompt", String.format(groupConfig.groupQuitMemberNoticeEn, nickName));
        inContent.put("text", String.format(groupConfig.groupQuitMemberNoticeIn, nickName));
        inContent.put("prompt", String.format(groupConfig.groupQuitMemberNoticeIn, nickName));


        return msgBody;
    }
    /**
     * @return
     * @param: packetId
     * @description: 发送群红包消息，该方法包含重试逻辑，外部无需重复调用
     * @author: zouxy@akulaku.com
     * @date: 2022/1/6
     */
    @Override
    public void sendGroupRedPacketMessage(RedPacketGroupMsgReq req) {
        SendGroupCustomMsgRequest request = new SendGroupCustomMsgRequest();
        UserProfileResp userProfile;
        try {
            ALResponse<UserProfileResp> response = imUserService.getUserProfile(req.getUid());
            Preconditions.checkArgument(Objects.nonNull(response.getData()));
            userProfile = response.getData();
        } catch (Exception e) {
            LOGGER.error("Failed to fetch user profile while sending red packet message uid {}", req.getUid(), e);
            return;
        }

        request.setGroupId(req.getGroupId());
        request.setIsStore(1);
        request.setFromUser(setSenderInfo(userProfile));
        request.setContent(buildRedPacketGroupMsgContent(req));
        request.setOfflinePushInfo(buildRedPacketGroupGroupOfflinePush(req, userProfile));
        request.setMsgPriority(MsgPriorityEnum.High.getCode());

        LivechatMessageUtils.sendGroupMessageWithRetries(request, 3, 500);
    }

    private UserInfo setSenderInfo(UserProfileResp userProfile) {
        UserInfo userInfo = new UserInfo();
        userInfo.setUserId(userProfile.getUid());
        userInfo.setFaceUrl(userProfile.getAvatar());
        userInfo.setNickname(userProfile.getNickName());
        return userInfo;
    }

    /**
     * @param req
     * @description: 构造群红包消息内容
     * @date: 2022/1/6
     */
    private SendGroupCustomMsgContent buildRedPacketGroupMsgContent(RedPacketGroupMsgReq req) {

        SendGroupCustomMsgContent sendGroupCustomMsgContent = new SendGroupCustomMsgContent();
        sendGroupCustomMsgContent.setType(MessageTypeEnum.GROUP_RED_PACKET_MESSAGE.getValue());
        Map<String, Object> content = new HashMap<>(6);
        content.put("id", req.getPacketId());
        content.put("uid", req.getUid());
        content.put("blessing", req.getBlessing());
        content.put("expiration", req.getExpiredTime().toInstant(OffsetDateTime.now().getOffset()).toEpochMilli());
        content.put("type", req.getPacketAllocateType());
        content.put("prompt", MessageFormat.format(redPacketConfig.redPacketGroupMessagePrompt, req.getBlessing()));
        Optional.ofNullable(req.getCoverId()).ifPresent(x -> content.put("coverId", x));

        sendGroupCustomMsgContent.setContent(content);
        return sendGroupCustomMsgContent;
    }

    /**
     * @param req
     * @param userProfile
     * @description: 构造群红包消息离线推送内容
     * @date: 2022/1/6
     */
    private OfflinePushInfo buildRedPacketGroupGroupOfflinePush(RedPacketGroupMsgReq req, UserProfileResp userProfile) {
        String groupId = req.getGroupId();
        String groupName = imGroupService.fetchGroupInfo(new GroupBaseRequest(groupId, req.getUid())).getData().getName();

        OfflinePushInfo pushInfo = new OfflinePushInfo();
        pushInfo.setPushFlag(FieldConstants.DO_PUSH_OFFLINE);
        pushInfo.setTitle(groupName);
        pushInfo.setDesc(MessageFormat.format(redPacketConfig.redPacketGroupMessagePushDesc, userProfile.getNickName(), req.getBlessing()));
        pushInfo.setExt(getGroupMessagePushExt(groupId, userProfile.getNickName(), req.getUid()));

        return pushInfo;
    }

    private String getGroupMessagePushExt(String groupId, String nickname, Long uid) {
        JSONObject ext = new JSONObject();
        ext.put(OFFLINE_EXTRA_KEY_LIVECHAT_PUSH, OFFLINE_EXTRA_VALUE_LIVECHAT_PUSH);
        ext.put(OFFLINE_EXTRA_KEY_SENDER_ID, String.valueOf(uid));
        ext.put(OFFLINE_EXTRA_KEY_SENDER_NAME, nickname);
        ext.put(OFFLINE_EXTRA_KEY_GROUP_ID, groupId);
        ext.put(OFFLINE_EXTRA_KEY_CONVERSATION_TYPE, ConversationTypeEnum.GROUP.getValue());

        return ext.toJSONString();
    }


    @Override
    public void sendGroupRedPaketShareMessage(RedPacketShareMsgReq req) {
        ALResponse<GroupInfo> groupInfo;
        try {
            groupInfo = imGroupService.fetchGroupInfo(new GroupBaseRequest(req.getGroupId(), req.getUid()));
        } catch (Exception e) {
            LOGGER.error("Failed to fetch group info {}", req.getGroupId(), e);
            return;
        }

        if (!groupInfo.resultIsSuccess()) {
            return;
        }

        MessageSource<Map<String, Object>> source = new MessageSource<>();
        source.setFrom(req.getUid());
        source.setTo(req.getGroupId());
        source.setSendMsgControl(new String[]{"NoUnread", "NoLastMsg"});
        //only visible to owner
        source.setVisibleMembers(Collections.singletonList(req.getUid()));
        source.setConversationType(ConversationTypeEnum.GROUP.getValue());
        source.setMessageType(MessageTypeEnum.GROUP_SYSTEM_NOTICE.getValue());
        source.setPayload(getGroupRedPaketShareContent(req.getUid(), req.getPacketId(), groupInfo.getData()));
        messagePipeSender.sendMessage(source);
    }

    private Map<String, Object> getGroupRedPaketShareContent(Long uid, Long packetId, GroupInfo groupInfo) {
        String groupId = groupInfo.getId();
        String groupName = "Group Chat";
        try {
            groupName = URLEncoder.encode(groupInfo.getName(), StandardCharsets.UTF_8.toString());
        } catch (UnsupportedEncodingException ignored) {
        }

        Map<String, Object> msgBody = new HashMap<>(2);
        Map<String, Object> enContent = new HashMap<>();
        Map<String, Object> inContent = new HashMap<>();
        msgBody.put(LanguageIdEnum.EN.toValue(), enContent);
        msgBody.put(LanguageIdEnum.IN.toValue(), inContent);
        enContent.put("scrollBottom", true);
        inContent.put("scrollBottom", true);

        String link = MessageFormat.format(redPacketConfig.redPacketShareLink, PacketIdUtil.encryptPacketId(packetId), groupId, groupName, uid);
        enContent.put("link", link);
        inContent.put("link", link);
        enContent.put("text", redPacketConfig.redPacketShareTextEn);
        inContent.put("text", redPacketConfig.redPacketShareTextIn);
        enContent.put("prompt", removeBrackets(redPacketConfig.redPacketShareTextEn));
        inContent.put("prompt", removeBrackets(redPacketConfig.redPacketShareTextIn));

        return msgBody;
    }


    /**
     * @description: 发送红包相关群提示
     * @author: zouxy@akulaku.com
     * @date: 2022/1/19
     */
    @Override
    public void sendRedPaketNoticeMessage(RedPaketNoticeMessage message) throws BybException {
        ALResponse<RedPacketBriefInfo> redPacketInfo = redPacketService.getRedPacketBriefInfo(message.getPacketId());
        if (!redPacketInfo.resultIsSuccess() || Objects.isNull(redPacketInfo.getData())) {
            LOGGER.error("Failed to get red packet info {}", message.getPacketId());
            return;
        }
        Long packetId = message.getPacketId();
        String groupId = redPacketInfo.getData().getAcceptScope();
        Long owner = redPacketInfo.getData().getOwnerUid();
        Long targetUser = message.getUid();

        SendGroupCustomMsgRequest request = new SendGroupCustomMsgRequest();
        request.setGroupId(groupId);
        SendGroupCustomMsgContent content = new SendGroupCustomMsgContent();
        content.setType(MessageTypeEnum.GROUP_SYSTEM_NOTICE.getValue());
        Map<String, Object> msgBody = new HashMap<>(2);
        content.setContent(msgBody);
        Map<String, Object> enContent = new HashMap<>();
        Map<String, Object> inContent = new HashMap<>();
        msgBody.put(LanguageIdEnum.EN.toValue(), enContent);
        msgBody.put(LanguageIdEnum.IN.toValue(), inContent);
        enContent.put("scrollBottom", false);
        inContent.put("scrollBottom", false);

        request.setContent(content);
        //不计入未读数
        request.setSendMsgControl(new String[]{"NoUnread", "NoLastMsg"});

        if (claimedByOthers(message, owner, targetUser)) {
            enContent.put("link", MessageFormat.format(redPacketConfig.redPacketDetailLink, packetId));
            inContent.put("link", MessageFormat.format(redPacketConfig.redPacketDetailLink, packetId));

            //1.A用户领取B红包，给A发送提示
            UserProfileResp userProfile = imUserService.getUserProfile(owner).getData();
            enContent.put("text", MessageFormat.format(redPacketConfig.redPacketClaimedTextEn, escapeNickname(userProfile.getNickName())));
            inContent.put("text", MessageFormat.format(redPacketConfig.redPacketClaimedTextIn, escapeNickname(userProfile.getNickName())));
            enContent.put("prompt", MessageFormat.format(removeBrackets(redPacketConfig.redPacketClaimedTextEn), userProfile.getNickName()));
            inContent.put("prompt", MessageFormat.format(removeBrackets(redPacketConfig.redPacketClaimedTextIn), userProfile.getNickName()));

            request.setToUserIds(Collections.singletonList(targetUser));
            LivechatMessageUtils.sendGroupMessageWithRetries(request, 3, 1000);

            //2.A用户领取B用户红包，给B发送提示
            userProfile = imUserService.getUserProfile(targetUser).getData();
            enContent.put("text", RedPaketNoticeSceneEnum.CLAIMED_LAST_PACKET.getValue().equals(message.getScene()) ?
                    MessageFormat.format(redPacketConfig.redPacketClaimedLastOneOwnerTextEn, escapeNickname(userProfile.getNickName()))
                    : MessageFormat.format(redPacketConfig.redPacketClaimedOwnerTextEn, escapeNickname(userProfile.getNickName())));

            inContent.put("text", RedPaketNoticeSceneEnum.CLAIMED_LAST_PACKET.getValue().equals(message.getScene()) ?
                    MessageFormat.format(redPacketConfig.redPacketClaimedLastOneOwnerTextIn, escapeNickname(userProfile.getNickName()))
                    : MessageFormat.format(redPacketConfig.redPacketClaimedOwnerTextIn, escapeNickname(userProfile.getNickName())));

            enContent.put("prompt", RedPaketNoticeSceneEnum.CLAIMED_LAST_PACKET.getValue().equals(message.getScene()) ?
                    MessageFormat.format(removeBrackets(redPacketConfig.redPacketClaimedLastOneOwnerTextEn), userProfile.getNickName())
                    : MessageFormat.format(removeBrackets(redPacketConfig.redPacketClaimedOwnerTextEn), userProfile.getNickName()));

            inContent.put("prompt", RedPaketNoticeSceneEnum.CLAIMED_LAST_PACKET.getValue().equals(message.getScene()) ?
                    MessageFormat.format(removeBrackets(redPacketConfig.redPacketClaimedLastOneOwnerTextIn), userProfile.getNickName())
                    : MessageFormat.format(removeBrackets(redPacketConfig.redPacketClaimedOwnerTextIn), userProfile.getNickName()));

            request.setToUserIds(Collections.singletonList(owner));
            LivechatMessageUtils.sendGroupMessageWithRetries(request, 3, 1000);

        } else if (claimedByOwner(message, owner, targetUser)) {
            //A用户领取A用户红包，给A发送提示,文案区别
            enContent.put("link", MessageFormat.format(redPacketConfig.redPacketDetailLink, packetId));
            inContent.put("link", MessageFormat.format(redPacketConfig.redPacketDetailLink, packetId));

            enContent.put("text", RedPaketNoticeSceneEnum.CLAIMED_LAST_PACKET.getValue().equals(message.getScene()) ?
                    redPacketConfig.redPacketSelfClaimedLastOneOwnerTextEn : redPacketConfig.redPacketSelfClaimedOwnerTextEn);
            inContent.put("text", RedPaketNoticeSceneEnum.CLAIMED_LAST_PACKET.getValue().equals(message.getScene()) ?
                    redPacketConfig.redPacketSelfClaimedLastOneOwnerTextIn : redPacketConfig.redPacketSelfClaimedOwnerTextIn);
            enContent.put("prompt", removeBrackets(MapUtils.getString(enContent, "text")));
            inContent.put("prompt", removeBrackets(MapUtils.getString(inContent, "text")));

            request.setToUserIds(Collections.singletonList(owner));
            LivechatMessageUtils.sendGroupMessageWithRetries(request, 3, 1000);
        } else if (packetExpired(message)) {
            //红包过期退款提示消息
            String link = transferManager.getRedPacketRefundTransferLink(redPacketInfo.getData());
            enContent.put("link", link);
            inContent.put("link", link);
            enContent.put("text", redPacketConfig.redPacketExpiredTextEn);
            inContent.put("text", redPacketConfig.redPacketExpiredTextIn);
            enContent.put("prompt", removeBrackets(redPacketConfig.redPacketExpiredTextEn));
            inContent.put("prompt", removeBrackets(redPacketConfig.redPacketExpiredTextIn));

            request.setToUserIds(Collections.singletonList(owner));
            LivechatMessageUtils.sendGroupMessageWithRetries(request, 3, 1000);
        } else if (bestLuck(message)) {
            //手气最佳提示消息
            UserProfileResp userProfile = imUserService.getUserProfile(targetUser).getData();
            enContent.put("link", MessageFormat.format(redPacketConfig.redPacketDetailLink, packetId));
            inContent.put("link", MessageFormat.format(redPacketConfig.redPacketDetailLink, packetId));
            enContent.put("text", MessageFormat.format(redPacketConfig.redPacketBestLuckTextEn, escapeNickname(userProfile.getNickName())));
            inContent.put("text", MessageFormat.format(redPacketConfig.redPacketBestLuckTextIn, escapeNickname(userProfile.getNickName())));
            enContent.put("prompt", MessageFormat.format(removeBrackets(redPacketConfig.redPacketBestLuckTextEn), userProfile.getNickName()));
            inContent.put("prompt", MessageFormat.format(removeBrackets(redPacketConfig.redPacketBestLuckTextIn), userProfile.getNickName()));

            LivechatMessageUtils.sendGroupMessageWithRetries(request, 3, 1000);
        }

    }

    private boolean packetExpired(RedPaketNoticeMessage message) {
        return RedPaketNoticeSceneEnum.EXPIRED.getValue().equals(message.getScene());
    }

    private boolean claimedByOwner(RedPaketNoticeMessage message, Long owner, Long targetUser) {
        return Objects.equals(owner, targetUser) && (RedPaketNoticeSceneEnum.CLAIMED.getValue().equals(message.getScene())
                || RedPaketNoticeSceneEnum.CLAIMED_LAST_PACKET.getValue().equals(message.getScene()));
    }

    private boolean claimedByOthers(RedPaketNoticeMessage message, Long owner, Long targetUser) {
        return !Objects.equals(owner, targetUser) && (RedPaketNoticeSceneEnum.CLAIMED.getValue().equals(message.getScene())
                || RedPaketNoticeSceneEnum.CLAIMED_LAST_PACKET.getValue().equals(message.getScene()));
    }

    private boolean bestLuck(RedPaketNoticeMessage message) {
        return RedPaketNoticeSceneEnum.BEST_LUCK.getValue().equals(message.getScene());
    }

}
