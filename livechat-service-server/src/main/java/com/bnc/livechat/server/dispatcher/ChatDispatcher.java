package com.bnc.livechat.server.dispatcher;

import com.akulaku.chat.service.api.domain.vo.message.BusinessMessageRequest;
import com.akulaku.chat.service.api.domain.vo.message.OfflinePushInfo;
import com.alibaba.fastjson.JSONObject;
import com.bnc.livechat.api.dto.message.MessageSource;
import com.bnc.livechat.api.eum.ConversationTypeEnum;
import com.bnc.livechat.server.manager.EsManager;
import com.bnc.livechat.server.util.CommonUtil;
import com.bnc.livechat.server.util.LivechatMessageUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

import java.util.Optional;

import static com.bnc.livechat.api.constant.FieldConstants.*;
import static com.bnc.livechat.server.util.LivechatMessageUtils.sendMessageWithRetries;
import static com.bnc.livechat.server.util.LivechatMessageUtils.wrapDispatchResult;

@Service
public class ChatDispatcher implements MessageDispatcher {

    @Resource
    private EsManager esManager;

    private static final Logger LOGGER = LoggerFactory.getLogger(ChatDispatcher.class);


    @Override
    public DispatchResult dispatch(MessageSource source) {
        BusinessMessageRequest request = new BusinessMessageRequest();
        request.setSyncOtherMachine(source.getSyncMsgToSender() ? SYNC_OTHER_MACHINE : NOT_SYNC_OTHER_MACHINE);
        request.setConversationType(ConversationTypeEnum.CHAT.getValue());
        //消息去重
        request.setSendTime(source.getCreateTime());
        request.setSeq(source.getSeq());
        request.setRandom(source.getRandom());

        request.setFromAccount(CommonUtil.uidToAccount(source.getFrom(), true));
        request.setToAccount(CommonUtil.uidToAccount(Long.valueOf(source.getTo()), true));
        request.setType(source.getMessageType());

        request.setIsStore(source.getStore() ? 1 : 0);
        request.setContent(CommonUtil.objectToMap(source.getPayload()));
        request.setOfflinePushInfo(setupOfflinePushInfo(source.getFrom(), Long.valueOf(source.getTo()), source.getPush()));

        return wrapDispatchResult(sendMessageWithRetries(request, 2, 500));
    }


    private OfflinePushInfo setupOfflinePushInfo(Long fromUid, Long toUid, MessageSource.Push push) {
        return Optional.ofNullable(push).map(x -> {
            OfflinePushInfo pushInfo = new OfflinePushInfo();
            try {
                String nickname = esManager.getFriendNickname(toUid, fromUid);
                pushInfo.setPushFlag(DO_PUSH_OFFLINE);
                if (StringUtils.isBlank(x.getTitle())){
                    pushInfo.setTitle(nickname);
                } else {
                    pushInfo.setTitle(x.getTitle());
                }
                pushInfo.setDesc(x.getDesc());
                pushInfo.setExt(setupPushExt(fromUid, nickname));
            } catch (Throwable t) {
                LOGGER.error("setOfflinePushInfo errors,set flag to DO_NOT_PUSH_OFFLINE", t);
                pushInfo.setPushFlag(DO_NOT_PUSH_OFFLINE);
            }

            return pushInfo;
        }).orElse(LivechatMessageUtils.doNotPushOffline());
    }


    private String setupPushExt(Long fromUid, String fromUsername) {
        JSONObject ext = new JSONObject();
        ext.put(OFFLINE_EXTRA_KEY_LIVECHAT_PUSH, OFFLINE_EXTRA_VALUE_LIVECHAT_PUSH);
        ext.put(OFFLINE_EXTRA_KEY_SENDER_ID, String.valueOf(fromUid));
        ext.put(OFFLINE_EXTRA_KEY_SENDER_NAME, fromUsername);
        ext.put(OFFLINE_EXTRA_KEY_CONVERSATION_TYPE, ConversationTypeEnum.CHAT.getValue());
        return ext.toJSONString();
    }

}
