import com.alibaba.fastjson.JSON;
import com.bnc.livechat.api.dto.MembershipDetail;
import com.bnc.livechat.api.dto.message.MessageResponse;
import com.bnc.neith.basic.utils.JsonUtil;

public class TestJson {

    public static void main(String[] args) {
        // 为了演示此案例，特意将正确的createTime改为CreateTime，首字母变成大写的
        String jsonStr = "{\"Create+Time\":1663225062952}";
        JsonDemo jsonDemo = JSON.parseObject(jsonStr, JsonDemo.class);
        System.out.println(jsonDemo.getCreateTime());

        MembershipDetail membershipDetail = new MembershipDetail();
        membershipDetail.setUid(1010063373L);
        membershipDetail.setMember(true);
        membershipDetail.setBadge("http://www.xxx.com");

        MessageResponse msgRes = new MessageResponse();

        msgRes.setId("112233");
        msgRes.setGroupId("68ddf004b6c24bc19bbc0250350454b6");
        msgRes.setChatUserAccount("2-1010063373");
        msgRes.setChatBncAccount("8145****213");
        msgRes.setChatName("QL***A");
        msgRes.setChatPhoneNumber("81222221140");
        msgRes.setUserIcon("https://bnc-livechat-sit.oss-ap-southeast-5.aliyuncs.com/default/vhzt5je6eWhvm5z4DTtGExVhoEG2ow3FidUFPoJkQuE.png");
        msgRes.setConversationType(1002);
        msgRes.setMsg("聊天详细内容");
        msgRes.setMembership(membershipDetail);

        System.out.println(JsonUtil.toJson(msgRes));
    }
}