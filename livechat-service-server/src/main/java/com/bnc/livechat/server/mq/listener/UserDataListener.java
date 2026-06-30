package com.bnc.livechat.server.mq.listener;

import com.akulaku.platform.components.mq.annotations.AlMQConsumer;
import com.akulaku.platform.components.mq.common.consumer.MQMessageResponse;
import com.akulaku.platform.components.mq.constants.MQMessageStatus;
import com.akulaku.platform.components.mq.constants.MQType;
import com.akulaku.platform.components.serviceframework.client.annotations.ALClient;
import com.bnc.es.api.dto.user.MQUserDoc;
import com.bnc.es.api.service.es.EsService;
import com.bnc.livechat.api.service.ImUserService;
import com.bnc.neith.basic.utils.JsonUtil;
import com.byb.api.constant.MqConstant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

@Component
public class UserDataListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserDataListener.class);

    @ALClient(timeout = 5000)
    private EsService esService;

    @Resource
    private ImUserService imUserService;

    /**
     * 修改用户索引
     *
     * @param response
     * @return
     */
    @AlMQConsumer(topic = MqConstant.ES_USER_UPDATE_TAG_TOPIC, consumerGroup = MqConstant.ES_USER_UPDATE_TAG_GROUP, mqType = MQType.ROCKETMQ)
    public MQMessageStatus updateUser(MQMessageResponse<MQUserDoc> response) {
        LOGGER.info("receive user update original message->{}", JsonUtil.toJson(response));
        MQUserDoc userDoc = response.getMsgs();
        try {
            TimeUnit.SECONDS.sleep(2);
            // 更新标的：ES索引、腾迅IM侧、Redis
            // 这三个更新需要保证顺序性，不能随意变更次序
            esService.updateUser(userDoc);
            imUserService.syncImUserProfile(userDoc.getUid(), userDoc.getAvatar(), userDoc.getNickName());
            imUserService.removeUserCache(userDoc.getUid());
        } catch (Exception e) {
            LOGGER.error("failed process user update original message->{}", JsonUtil.toJson(userDoc), e);
            return MQMessageStatus.FAILED;
        }
        LOGGER.info("handle user update message completed!");
        return MQMessageStatus.SUCCESS;
    }
}
