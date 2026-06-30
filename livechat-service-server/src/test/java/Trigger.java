import com.bnc.livechat.api.dto.group.basic.GroupBaseRequest;
import com.bnc.livechat.api.service.ImGroupService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Slf4j
@Component
public class Trigger {
    @Resource
    ImGroupService imGroupService;

    public void fetch(String groupId, Long uid) {
        log.info("Test group access {}", imGroupService.fetchGroupInfo(new GroupBaseRequest(groupId, uid)));
    }
}
