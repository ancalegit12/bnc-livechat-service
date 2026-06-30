package com.bnc.livechat.server.mq;

import com.akulaku.platform.components.mq.annotations.AlMQProducer;
import com.akulaku.platform.components.mq.common.producer.AlMessageProducer;
import com.akulaku.platform.components.mq.common.producer.MQSMessage;
import com.akulaku.platform.components.mq.common.producer.MessageSendResult;
import com.akulaku.platform.components.mq.constants.MQType;
import com.alibaba.fastjson.JSONObject;
import com.bnc.es.api.constant.MqConstant;
import com.bnc.es.api.dto.message.SyncGroupDataMsg;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Objects;

import static com.bnc.livechat.api.constant.MqConstant.SYNC_GROUP_MEMBER_CNT_TOPIC;

/**
 * @description: 同步群数据消息Producer
 * @author: zouxy@akulaku.com
 * @date: 2022/5/23
 */

@Component
@Slf4j
public class SyncGroupMessageSender {

    @AlMQProducer(mqType = MQType.ROCKETMQ)
    private AlMessageProducer producer;

    public void syncGroupData(SyncGroupDataMsg msg){
        if (Objects.isNull(msg)||Objects.isNull(msg.getEvent())||Objects.isNull(msg.getGroupDoc())){
            return;
        }

        if (msg.getEvent().equals(1)){
            msg.getGroupDoc().setGroupVersion("0");
            msg.getGroupDoc().setCreateTime(Instant.now().toEpochMilli());
            msg.getGroupDoc().setUpdateTime(Instant.now().toEpochMilli());
        }else {
            msg.getGroupDoc().setCreateTime(null);
            msg.getGroupDoc().setUpdateTime(Instant.now().toEpochMilli());
        }

        MessageSendResult result = producer.sendMessage(new MQSMessage(MqConstant.SYNC_GROUP_DATA_TOPIC, msg));
        log.info("send message to topic {} completed, result:{}, err:{}",
                MqConstant.SYNC_GROUP_DATA_TOPIC, result.getMessageStatus(), result.getE());
    }

    public void syncGroupMemberCnt(String groupId) {
        if (StringUtils.isBlank(groupId)) {
            return;
        }

        JSONObject msg = new JSONObject();
        msg.put("groupId", groupId);

        MessageSendResult result = producer.sendMessage(new MQSMessage(SYNC_GROUP_MEMBER_CNT_TOPIC, msg.toJSONString()));
        log.info("send message to topic {} completed, result:{}, err:{}",
                SYNC_GROUP_MEMBER_CNT_TOPIC, result.getMessageStatus(), result.getE());
    }
}
