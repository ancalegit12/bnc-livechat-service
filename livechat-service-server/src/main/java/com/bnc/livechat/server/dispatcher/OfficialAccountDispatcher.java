package com.bnc.livechat.server.dispatcher;

import com.akulaku.chat.service.api.domain.vo.message.BusinessMessageRequest;
import com.bnc.livechat.api.dto.message.MessageSource;
import com.bnc.livechat.server.util.CommonUtil;
import org.springframework.stereotype.Service;


import static com.bnc.livechat.api.constant.FieldConstants.NOT_SYNC_OTHER_MACHINE;
import static com.bnc.livechat.server.util.CommonUtil.uidToAccount;
import static com.bnc.livechat.server.util.LivechatMessageUtils.sendMessageWithRetries;
import static com.bnc.livechat.server.util.LivechatMessageUtils.wrapDispatchResult;

@Service
public class OfficialAccountDispatcher implements MessageDispatcher {

    @Override
    public DispatchResult dispatch(MessageSource source) {
        BusinessMessageRequest request = new BusinessMessageRequest();
        //消息去重
        request.setSendTime(source.getCreateTime());
        request.setSeq(source.getSeq());
        request.setRandom(source.getRandom());

        request.setSyncOtherMachine(NOT_SYNC_OTHER_MACHINE);
        request.setFromAccount(uidToAccount(source.getFrom(), false));
        request.setToAccount(uidToAccount(Long.valueOf(source.getTo()), true));
        request.setContent(CommonUtil.objectToMap(source.getPayload()));

        request.setConversationType(2);
        return wrapDispatchResult(sendMessageWithRetries(request, 2, 500));
    }
}
