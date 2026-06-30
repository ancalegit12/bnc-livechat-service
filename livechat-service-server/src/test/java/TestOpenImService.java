import com.bnc.livechat.api.dto.open.ServiceMessageRequest;
import com.bnc.livechat.api.service.OpenImService;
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
public class TestOpenImService {

    @Resource
    private OpenImService openImService;

    @Test
    public void test() {
        String jsonStr = "{\"msg\":{\"appIcon\":\"https://bnc-common-sit.oss-ap-southeast-5.aliyuncs.com/activity/merchant/neo_business_message_icon.png\",\"en\":{\"appName\":\"NeoBusiness\",\"buttons\":[{\"highlight\":false,\"link\":\"neobank://v.bnc.com/16\",\"text\":\"Ambil\"}],\"data\":[{\"key\":\"Tugas Berhadiah\",\"value\":\"Pakai fitur Link Tagihan untuk pertama kali tugas sudah selesai\"},{\"key\":\"Catatan\",\"value\":\"Ambil hadiah tunaimu sebelum kedaluwarsa!\"}],\"img\":\"https://bnc-common-sit.oss-ap-southeast-5.aliyuncs.com/activity/merchant/award_content.png\",\"prompt\":\"1000 cashback belum diambil\",\"subtitle\":\"You have unclaimed cashback\",\"title\":\"Cashback Rp 1000\"},\"link\":\"neobank://v.bnc.com/16\",\"sendTime\":1666334857910},\"offlinePushContent\":\"\",\"offlinePushTitle\":\"\",\"subject\":4,\"toUid\":25856107}";
        ServiceMessageRequest message = JsonUtil.fromJson(jsonStr, ServiceMessageRequest.class);

        // 测试时这个需要每次都更换
        openImService.sendServiceMessage(message);
    }

}
