package com.bnc.livechat.server.mq.listener;


import com.akulaku.platform.components.base.util.domain.ALResponse;
import com.akulaku.platform.components.mq.annotations.AlMQConsumer;
import com.akulaku.platform.components.mq.common.consumer.MQMessageResponse;
import com.akulaku.platform.components.mq.constants.MQMessageStatus;
import com.akulaku.platform.components.mq.constants.MQType;
import com.akulaku.platform.components.serviceframework.client.annotations.ALClient;
import com.alibaba.fastjson.JSONObject;
import com.bnc.livechat.api.service.ImUserService;
import com.byb.api.dto.activity.UserGiveOutRewardsResp;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * 用户开cif场景监听
 */
@Component
public class UserOpenCifEventListenerForLivechat {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(UserOpenCifEventListenerForLivechat.class);

    /**
     * 新调整的topic名称，只供ES单独使用
     */
    private static final String USER_OPEN_CIF_TO_ES_EVENT_TOPIC = "USER_OPEN_CIF_TO_ES_EVENT_TOPIC";

    /**
     * group常量类平移
     */
    public static final String USER_OPEN_CIF_EVENT_LIVECHAT_GROUP = "USER_OPEN_CIF_EVENT_LIVECHAT_GROUP";

    @ALClient
    private ImUserService imUserService;

    /**
     * @description: 用户开户后，解除禁言，删除缓存，兜底注册im账号、订阅所有默认公众号
     * @date: 2021/10/12
     */
    @AlMQConsumer(topic = USER_OPEN_CIF_TO_ES_EVENT_TOPIC, consumerGroup = USER_OPEN_CIF_EVENT_LIVECHAT_GROUP, mqType = MQType.ROCKETMQ)
    public MQMessageStatus handleMessageByLivechat(MQMessageResponse<UserGiveOutRewardsResp> request) {
        log.info("get UserOpenCifEvent message is {}", JSONObject.toJSONString(request));
        try {
            UserGiveOutRewardsResp req = request.getMsgs();
            if (req.getType() == 1) {
                TimeUnit.SECONDS.sleep(2);
                log.info("UserOpenCifEvent,handled by livechat {}", JSONObject.toJSONString(req));
                ALResponse<Void> response = imUserService.handleUserOpenCaEvent(req.getUid());
                return response.resultIsSuccess() ? MQMessageStatus.SUCCESS : MQMessageStatus.FAILED;
            }
        } catch (Exception e) {
            log.error("Handle UserOpenCifEvent Message errors by livechat {}", JSONObject.toJSONString(request), e);
            return MQMessageStatus.FAILED;
        }

        return MQMessageStatus.SUCCESS;
    }
}
