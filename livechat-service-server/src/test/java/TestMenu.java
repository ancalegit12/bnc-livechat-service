import com.bnc.livechat.api.eum.ConversationTypeEnum;
import com.bnc.livechat.server.manager.MenuManager;
import com.bnc.livechat.server.vo.DialogMenuBuilder;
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
@ActiveProfiles("hy-local")
@SpringBootTest(classes = com.bnc.livechat.server.Application.class)
public class TestMenu {

    @Resource
    private MenuManager menuManager;

    @Test
    public void test() {
        System.out.println(menuManager.getMenu(DialogMenuBuilder.get()
                .from(1010063376L)
                .to(String.valueOf(1010063396L))
                .appVersion("80")
                .deviceType("ios")
                .conversationType(ConversationTypeEnum.CHAT.getValue()).build()));
    }

}
