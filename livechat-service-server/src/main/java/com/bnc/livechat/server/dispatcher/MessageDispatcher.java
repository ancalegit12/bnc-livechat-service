package com.bnc.livechat.server.dispatcher;

import com.bnc.livechat.api.dto.message.MessageSource;
import com.bnc.livechat.api.eum.ConversationTypeEnum;
import com.bnc.livechat.server.common.ApplicationContextProvider;

import java.util.Optional;


public interface MessageDispatcher {

    /**
     * @description: 根据不同会话类型发送消息
     * @author: zouxy@akulaku.com
     * @date: 2022/8/15
     */
    static DispatchResult selectAndDispatch(MessageSource source) {
        return Optional.ofNullable(ConversationTypeEnum.of(source.getConversationType()))
                .map(conversationType -> {
                    switch (conversationType) {
                        case CHAT:
                            return ApplicationContextProvider.getBean(ChatDispatcher.class).dispatch(source);
                        case OFFICIAL_ACCOUNT:
                            return ApplicationContextProvider.getBean(OfficialAccountDispatcher.class).dispatch(source);
                        case GROUP:
                            return ApplicationContextProvider.getBean(GroupDispatcher.class).dispatch(source);
                        case CUSTOM:
                            return ApplicationContextProvider.getBean(CustomDispatcher.class).dispatch(source);
                        default:
                            return DispatchResult.SUCCESS;
                    }
                }).orElse(DispatchResult.SUCCESS);
    }

    DispatchResult dispatch(MessageSource messageSource);
}
