package com.bnc.livechat.server.dispatcher;

import com.akulaku.chat.service.api.domain.vo.message.BusinessMessageRequest;
import com.akulaku.chat.service.api.domain.vo.message.OfflinePushInfo;
import com.alibaba.fastjson.JSONObject;
import com.bnc.livechat.api.constant.FieldConstants;
import com.bnc.livechat.api.dto.message.MessageSource;
import com.bnc.livechat.api.eum.ConversationTypeEnum;
import com.bnc.livechat.api.eum.MessageTypeEnum;
import com.bnc.livechat.server.config.BuiltInAccountsConfig;
import com.bnc.livechat.server.manager.EsManager;
import com.bnc.livechat.server.util.CommonUtil;
import com.bnc.livechat.server.util.LivechatMessageUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.zookeeper.Op;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import static com.bnc.livechat.api.constant.FieldConstants.*;
import static com.bnc.livechat.server.util.LivechatMessageUtils.sendMessageWithRetries;
import static com.bnc.livechat.server.util.LivechatMessageUtils.wrapDispatchResult;


@Service
public class CustomDispatcher implements MessageDispatcher {

    @Resource
    private EsManager esManager;

    private static final Logger LOGGER = LoggerFactory.getLogger(CustomDispatcher.class);


    @Override
    public DispatchResult dispatch(MessageSource source) {
        BusinessMessageRequest request = new BusinessMessageRequest();
        request.setSyncOtherMachine(FieldConstants.NOT_SYNC_OTHER_MACHINE);
        request.setConversationType(ConversationTypeEnum.CUSTOM.getValue());
        //消息去重
        request.setSendTime(source.getCreateTime());
        request.setSeq(source.getSeq());
        request.setRandom(source.getRandom());

        //syncOtherMachine=2,消息不同步到发送方
        request.setFromAccount(CommonUtil.uidToAccount(source.getFrom(), false));
        request.setToAccount(CommonUtil.uidToAccount(Long.valueOf(source.getTo()), true));
        request.setType(source.getMessageType());

        request.setIsStore(1);
        Map<String, Object> contentMap = CommonUtil.objectToMap(source.getPayload());
        messagePostProcess(contentMap, source.getMessageType());
        request.setContent(contentMap);
        request.setOfflinePushInfo(setupOfflinePushInfo(source.getFrom(), source.getPush(), source.getBncType()));

        //自定义会话扩展字段
        request.setCext(setupConversationExt(source.getBncType()));

        return wrapDispatchResult(sendMessageWithRetries(request, 2, 500));
    }

    /**
     * @description: 兼容客户端问题，修改消息体
     * @author: zouxy@akulaku.com
     * @date: 2022/10/10
     */
    private void messagePostProcess(Map body, Integer type) {
        if (!MessageTypeEnum.TEMPLATE_MESSAGE.getValue().equals(type) || MapUtils.isEmpty(body)) {
            return;
        }

        try {

            Optional.ofNullable(MapUtils.getMap(body, "in")).
                    ifPresent(custom -> Optional.ofNullable(custom.get("data"))
                            .ifPresent(data -> {
                                custom.put("dataList", data);
                                custom.remove("data");
                            }));

            Optional.ofNullable(MapUtils.getMap(body, "en")).
                    ifPresent(custom -> Optional.ofNullable(custom.get("data"))
                            .ifPresent(data -> {
                                custom.put("dataList", data);
                                custom.remove("data");
                            }));

        } catch (Exception e) {
            LOGGER.warn("Message post process error", e);
        }
    }

    private String setupConversationExt(String bncType) {
        JSONObject object = new JSONObject();
        object.put("bncType", bncType);
        return object.toJSONString();
    }

    private OfflinePushInfo setupOfflinePushInfo(Long from, MessageSource.Push push, String bncType) {
        return Optional.ofNullable(push).map(x -> {
            String fromNickname = esManager.getUserProfileByUid(from).getNickName();
            OfflinePushInfo offlinePushInfo = new OfflinePushInfo();
            offlinePushInfo.setPushFlag(DO_PUSH_OFFLINE);
            offlinePushInfo.setTitle(fromNickname);
            offlinePushInfo.setDesc(push.getTitle() + ":" + push.getDesc());
            offlinePushInfo.setExt(customPushExt(from, fromNickname, bncType));
            return offlinePushInfo;
        }).orElse(LivechatMessageUtils.doNotPushOffline());
    }


    private String customPushExt(Long fromUid, String fromUsername, String bncType) {
        JSONObject ext = new JSONObject();
        ext.put(OFFLINE_EXTRA_KEY_LIVECHAT_PUSH, OFFLINE_EXTRA_VALUE_LIVECHAT_PUSH);
        ext.put(OFFLINE_EXTRA_KEY_SENDER_ID, String.valueOf(fromUid));
        ext.put(OFFLINE_EXTRA_KEY_SENDER_NAME, fromUsername);
        ext.put(OFFLINE_EXTRA_KEY_CONVERSATION_TYPE, ConversationTypeEnum.CUSTOM.getValue());
        ext.put(OFFLINE_EXTRA_KEY_BNC_TYPE, bncType);

        return ext.toJSONString();
    }
}
