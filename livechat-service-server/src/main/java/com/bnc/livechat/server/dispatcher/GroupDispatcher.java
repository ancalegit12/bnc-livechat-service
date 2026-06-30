package com.bnc.livechat.server.dispatcher;

import com.akulaku.chat.service.api.constant.MsgPriorityEnum;
import com.akulaku.chat.service.api.domain.vo.account.UserInfo;
import com.akulaku.chat.service.api.domain.vo.group.SendGroupCustomMsgContent;
import com.akulaku.chat.service.api.domain.vo.group.SendGroupCustomMsgRequest;
import com.akulaku.chat.service.api.domain.vo.message.OfflinePushInfo;
import com.akulaku.platform.components.base.util.domain.ALResponse;
import com.alibaba.fastjson.JSONObject;
import com.bnc.livechat.api.dto.UserProfileResp;
import com.bnc.livechat.api.dto.group.GroupInfo;
import com.bnc.livechat.api.dto.group.basic.GroupBaseRequest;
import com.bnc.livechat.api.dto.message.MessageSource;
import com.bnc.livechat.api.eum.ConversationTypeEnum;
import com.bnc.livechat.api.eum.MessageTypeEnum;
import com.bnc.livechat.api.service.ImGroupService;
import com.bnc.livechat.server.manager.EsManager;
import com.bnc.livechat.server.util.CommonUtil;
import com.bnc.livechat.server.util.LivechatMessageUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;
import java.util.Optional;

import static com.bnc.livechat.api.constant.FieldConstants.*;
import static com.bnc.livechat.api.constant.FieldConstants.OFFLINE_EXTRA_KEY_CONVERSATION_TYPE;

@Service
public class GroupDispatcher implements MessageDispatcher {

    @Resource
    private ImGroupService imGroupService;

    @Resource
    private EsManager esManager;

    @Override
    public DispatchResult dispatch(MessageSource source) {
        UserProfileResp senderProfile = esManager.getUserProfileByUid(source.getFrom());
        if (Objects.isNull(senderProfile)) {
            return DispatchResult.FAIL;
        }

        ALResponse<GroupInfo> groupResponse = imGroupService.fetchGroupInfo(new GroupBaseRequest(source.getTo(), source.getFrom()));
        if (!groupResponse.resultIsSuccess()) {
            return new DispatchResult(false, groupResponse.getCode());
        }

        GroupInfo groupInfo = groupResponse.getData();
        SendGroupCustomMsgRequest request = new SendGroupCustomMsgRequest();
        request.setGroupId(source.getTo());
        request.setFromUser(setSenderInfo(senderProfile, source.getMessageType()));
        request.setContent(buildMsgContent(source.getPayload(), source.getMessageType()));
        request.setOfflinePushInfo(buildGroupOfflinePush(senderProfile, groupInfo, source.getPush()));
        request.setMsgPriority(MsgPriorityEnum.High.getCode());
        request.setIsStore(1);
        request.setSendMsgControl(source.getSendMsgControl());

        request.setRandom(source.getRandom());
        request.setSendTime(source.getCreateTime());

        if (CollectionUtils.isNotEmpty(source.getVisibleMembers())) {
            request.setToUserIds(source.getVisibleMembers());
        }

        ALResponse<?> response = LivechatMessageUtils.sendGroupMessageWithRetries(request, 2, 500);

        return LivechatMessageUtils.wrapDispatchResult(response);
    }

    private UserInfo setSenderInfo(UserProfileResp userProfile, Integer messageType) {
        //系统提示类消息不设置发送人消息
        if (MessageTypeEnum.GROUP_CUSTOM_LINK_MESSAGE.getValue().equals(messageType)
                || MessageTypeEnum.GROUP_SYSTEM_NOTICE.getValue().equals(messageType)) {
            return null;
        }

        UserInfo userInfo = new UserInfo();
        userInfo.setNickname(userProfile.getNickName());
        userInfo.setFaceUrl(userProfile.getAvatar());
        userInfo.setUserId(userProfile.getUid());
        return userInfo;
    }

    private SendGroupCustomMsgContent buildMsgContent(Object payload, Integer messageType) {
        SendGroupCustomMsgContent content = new SendGroupCustomMsgContent();
        content.setType(messageType);
        content.setContent(CommonUtil.objectToMap(payload));
        return content;
    }

    private OfflinePushInfo buildGroupOfflinePush(UserProfileResp senderProfile, GroupInfo groupInfo, MessageSource.Push push) {
        return Optional.ofNullable(push).map(
                p -> {
                    OfflinePushInfo pushInfo = new OfflinePushInfo();
                    pushInfo.setPushFlag(DO_PUSH_OFFLINE);
                    pushInfo.setTitle(StringUtils.isNotBlank(push.getTitle()) ? push.getTitle() : groupInfo.getName());
                    pushInfo.setDesc(push.getDesc());
                    pushInfo.setExt(getGroupMessagePushExt(groupInfo.getId(), senderProfile));
                    return pushInfo;
                }
        ).orElse(LivechatMessageUtils.doNotPushOffline());
    }

    private String getGroupMessagePushExt(String groupId, UserProfileResp senderProfile) {
        JSONObject ext = new JSONObject();
        ext.put(OFFLINE_EXTRA_KEY_LIVECHAT_PUSH, OFFLINE_EXTRA_VALUE_LIVECHAT_PUSH);
        ext.put(OFFLINE_EXTRA_KEY_GROUP_ID, groupId);
        ext.put(OFFLINE_EXTRA_KEY_SENDER_ID, String.valueOf(senderProfile.getUid()));
        ext.put(OFFLINE_EXTRA_KEY_SENDER_NAME, senderProfile.getNickName());
        ext.put(OFFLINE_EXTRA_KEY_CONVERSATION_TYPE, ConversationTypeEnum.GROUP.getValue());
        return ext.toJSONString();
    }
}
