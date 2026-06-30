import com.akulaku.platform.components.base.util.domain.ALResponse;
import com.alibaba.fastjson.JSONObject;
import com.bnc.livechat.api.dto.official.*;
import com.bnc.livechat.api.service.OfficialAccountService;
import com.bnc.livechat.server.entity.OfficialAccountPost;
import com.bnc.livechat.server.manager.EsManager;
import com.bnc.livechat.server.mapper.OfficialAccountPostMapper;
import com.bnc.neith.basic.page.BNCPageHelper;
import com.github.pagehelper.PageInfo;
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

/**
 * @program:
 * @description:
 * @author: jiangyg
 * @create: 2022/3/2411:31
 */
@ExtendWith(SpringExtension.class)
@RunWith(SpringRunner.class)
@ActiveProfiles("sit")
@SpringBootTest(classes = com.bnc.livechat.server.Application.class)
public class OfficialTest {

    @Resource
    private OfficialAccountService officialAccountService;

    @Resource
    private EsManager esManager;

    @Resource
    private OfficialAccountPostMapper officialAccountPostMapper;


    @Test
    public void addToArticleTest(){
        AddNumberOfArticleReq addNumberOfArticleReq = new AddNumberOfArticleReq();
        addNumberOfArticleReq.setPostId(350L);

        officialAccountService.addToArticle(addNumberOfArticleReq);
    }

    @Test
    public void getArticleInfoTest(){
        GetArticleInfoReq getArticleInfoReq = new GetArticleInfoReq();
        getArticleInfoReq.setPostId(350L);
        getArticleInfoReq.setLanguageId("en");

        ALResponse<OfficialAccountArticleReadInfo> articleInfo = officialAccountService.getArticleInfo(getArticleInfoReq);
        System.out.println(JSONObject.toJSONString(articleInfo));

    }

    @Test
    public void getArtsPageTest(){
        OfficialArtsReq officialArtsReq = new OfficialArtsReq();
        officialArtsReq.setCurrentPage(1);
        officialArtsReq.setPageSize(10);
        ALResponse<BNCPageHelper<OfficialArtsResp>> artList = officialAccountService.getArtList(officialArtsReq);
        System.out.println(JSONObject.toJSONString(artList));
    }


    @Test
    public void getOfficialAccountList(){
        OfficialAccountListReq officialAccountListReq = new OfficialAccountListReq();
        officialAccountListReq.setUid(12706345L);
        officialAccountListReq.setCurrentPage(1);
        officialAccountListReq.setPageSize(10);
        PageInfo<OfficialAccountDetailsResp> subscribedOfficialAccountPage = esManager.getSubscribedOfficialAccountPage(officialAccountListReq);
        System.out.println(JSONObject.toJSONString(subscribedOfficialAccountPage));
    }

    @Test
    public void getOfficialAccountArtsListTest(){
        OfficialArtsReq officialArtsReq = new OfficialArtsReq();
        officialArtsReq.setPageSize(10);
        officialArtsReq.setCurrentPage(1);
        officialArtsReq.setOfficialAccountId(2L);
        ALResponse<BNCPageHelper<OfficialArtsResp>> officialAccountArtsList = officialAccountService.getOfficialAccountArtPage(officialArtsReq);
        System.out.println(JSONObject.toJSONString(officialAccountArtsList));
    }

    @Test
    public void officialAccountPostMapperTest(){
        ArrayList<Long> ids = new ArrayList<>();
        ids.add(3L);
        ids.add(2L);
        ids.add(1L);
        List<OfficialAccountPost> lastPostByOfficialAccountIds = officialAccountPostMapper.getLastPostByOfficialAccountIds(ids);
        System.out.println(JSONObject.toJSONString(lastPostByOfficialAccountIds));
    }
}
