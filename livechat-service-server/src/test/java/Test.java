import com.akulaku.platform.components.mq.annotations.AlMQProducer;
import com.akulaku.platform.components.mq.common.consumer.MQMessageResponse;
import com.akulaku.platform.components.mq.common.consumer.MQMetadataContext;
import com.akulaku.platform.components.mq.common.producer.AlMessageProducer;
import com.akulaku.platform.components.mq.common.producer.MQSMessage;
import com.akulaku.platform.components.mq.constants.MQType;
import com.bnc.livechat.api.dto.message.RedPaketNoticeMessage;
import com.bnc.livechat.api.service.ImUserService;
import com.bnc.livechat.server.mq.listener.RedPacketNoticeMessageListener;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;

@ExtendWith(SpringExtension.class)
@RunWith(SpringRunner.class)
@ActiveProfiles("test")
@SpringBootTest(classes = com.bnc.livechat.server.Application.class)
public class Test {
    @Resource
    private ImUserService imUserService;
    @Resource
    RedPacketNoticeMessageListener listener;
    @AlMQProducer(producerGroup = "RED_PACKET_NOTICE_", mqType = MQType.ROCKETMQ)
    private AlMessageProducer redPacketTransferProducer;
    @org.junit.Test
    public void join() {
        RedPaketNoticeMessage message = new RedPaketNoticeMessage();
        message.setContactType(1);
        message.setPacketId(33160404770377751L);
        message.setUid(1010062958L);
        message.setSource(2);
        MQMessageResponse<RedPaketNoticeMessage> request = new MQMessageResponse<RedPaketNoticeMessage>(message,new MQMetadataContext("RED_PACKET_NOTICE_TOPIC",1,1));
        listener.handleOutSideAcceptedRedPacketMessage(request);
    }
    @org.junit.Test
    public void create() {
        RedPaketNoticeMessage message = new RedPaketNoticeMessage();
        message.setContactType(1);
        message.setPacketId(32889526509785106L);
        message.setUid(1010062131L);
        message.setSource(2);
        MQMessageResponse<RedPaketNoticeMessage> request = new MQMessageResponse<RedPaketNoticeMessage>(message,new MQMetadataContext("RED_PACKET_NOTICE_TOPIC",1,1));
        listener.handleOutSideAcceptedRedPacketMessage(request);
    }

    @org.junit.Test
    public void sendMessage(){
        RedPaketNoticeMessage message = new RedPaketNoticeMessage();
        message.setContactType(2);
        message.setPacketId(33151379198595152L);
        message.setUid(1010062958L);
        message.setSource(2);
        redPacketTransferProducer.sendMessage(new MQSMessage("RED_PACKET_NOTICE_TOPIC123", message));
    }

}
