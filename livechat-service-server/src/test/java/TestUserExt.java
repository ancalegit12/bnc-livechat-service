import com.bnc.livechat.api.service.UserPerformanceService;
import org.junit.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@ExtendWith(SpringExtension.class)
@RunWith(SpringRunner.class)
@ActiveProfiles("hy-local")
@SpringBootTest(classes = com.bnc.livechat.server.Application.class)
public class TestUserExt {

    @Resource
    private UserPerformanceService userService;

    @Test
    public void testGetUserInfo() {
        System.out.println(userService.getUserInfo(19110L));
    }

    @Test
    public void testGetUserByPhoneNumber() {
        System.out.println(userService.getUserByPhoneNumber("811112225551"));
    }

    @Test
    public void testGetUserProfiles() {
        List<Long> uidList = new ArrayList<>();
        uidList.add(19110L);
        uidList.add(19111L);
        System.out.println(userService.getUserProfiles(uidList));
    }

    @Test
    public void testWildcardUser() {
        System.out.println(userService.wildcardUser("AUTONAME"));
    }
}
