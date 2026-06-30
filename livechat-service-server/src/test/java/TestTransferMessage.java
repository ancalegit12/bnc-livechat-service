import com.bnc.livechat.api.dto.message.LivechatInnerBankTransferSuccessMessage;
import com.bnc.livechat.api.service.TransferMessageService;
import com.bnc.neith.basic.utils.IdFactory;
import com.bnc.neith.basic.utils.JsonUtil;
import org.junit.Test;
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
public class TestTransferMessage {

    @Resource
    private TransferMessageService transferMessageService;

    @Test
    public void test() {
        /**
         * 示例数据，在MQ控制台INNER_BANK_TRANSFER_SUCCESS_EVENT_TOPIC上拷贝得到
         * {
         * 	"createTime": 1663225062952,
         * 	"externalTraxId": "43edcaaf64ac4e8c9224a99de3999c25",
         * 	"icoreTraxId": "4cad9a48d32142bf94421fdaea6b48c2",
         * 	"languageId": "en",
         * 	"notes": "",
         * 	"processingFee": 0.0,
         * 	"receiverAccount": "5859459100078186",
         * 	"receiverAccountType": 2,
         * 	"receiverBankCode": "490",
         * 	"receiverBankName": "BANK NEO COMMERCE",
         * 	"receiverName": "KKAIHWFO",
         * 	"receiverPhoneNumber": "819000240",
         * 	"receiverUid": 1010063336,
         * 	"settlementAccount": "5859459100078277",
         * 	"settlementType": "ICORE",
         * 	"transactionTime": 1663225065426,
         * 	"transferAmount": 12,
         * 	"transferId": 12468,
         * 	"transferSourceChannel": 1,
         * 	"traxId": "43edcaaf64ac4e8c9224a99de3999c25",
         * 	"traxStatus": 1,
         * 	"traxTime": 1663225062952,
         * 	"uid": 1010063345,
         * 	"updateTime": 1663225062952
         * }
         */
        String jsonStr = "{\"createTime\":1663225062952,\"externalTraxId\":\"43edcaaf64ac4e8c9224a99de3999c25\",\"icoreTraxId\":\"4cad9a48d32142bf94421fdaea6b48c2\",\"languageId\":\"en\",\"notes\":\"\",\"processingFee\":0.0,\"receiverAccount\":\"5859459100078186\",\"receiverAccountType\":2,\"receiverBankCode\":\"490\",\"receiverBankName\":\"BANK NEO COMMERCE\",\"receiverName\":\"KKAIHWFO\",\"receiverPhoneNumber\":\"819000240\",\"receiverUid\":1010063336,\"settlementAccount\":\"5859459100078277\",\"settlementType\":\"ICORE\",\"transactionTime\":1663225065426,\"transferAmount\":12,\"transferId\":12468,\"transferSourceChannel\":1,\"traxId\":\"43edcaaf64ac4e8c9224a99de3999c25\",\"traxStatus\":1,\"traxTime\":1663225062952,\"uid\":1010063345,\"updateTime\":1663225062952}";
        LivechatInnerBankTransferSuccessMessage message = JsonUtil.fromJson(jsonStr, LivechatInnerBankTransferSuccessMessage.class);

        // 测试时这个需要每次都更换
        message.setTraxId(IdFactory.generateId());
        transferMessageService.handleInnerBankTransferSuccessEvent(message);
    }

}
