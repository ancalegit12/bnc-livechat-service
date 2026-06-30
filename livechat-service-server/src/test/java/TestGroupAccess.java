import com.bnc.livechat.api.service.ImGroupService;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.junit4.SpringRunner;


@ExtendWith(SpringExtension.class)
@RunWith(SpringRunner.class)
@ActiveProfiles("hy-local")
@SpringBootTest(classes = com.bnc.livechat.server.Application.class)
public class TestGroupAccess {

    @Autowired
    private ImGroupService imGroupService;

    @org.junit.Test
    public void test() {
        imGroupService.fetchGroupMetaInfo("b9d5b4355b30432dabd9c903bcd58053", 1010063376L, false);
    }
}
