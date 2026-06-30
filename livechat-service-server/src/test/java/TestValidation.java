import com.bnc.livechat.api.dto.message.TemplateMessage;
import com.bnc.livechat.api.dto.open.ServiceMessageRequest;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.junit4.SpringRunner;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Set;

//@ExtendWith(SpringExtension.class)
//@RunWith(SpringRunner.class)
//@ActiveProfiles("hy-local")
//@SpringBootTest(classes = com.bnc.livechat.server.Application.class)
public class TestValidation {

    @org.junit.Test
    public void validateReq() {
        ServiceMessageRequest request = new ServiceMessageRequest();
        request.setToUid(123L);
        request.setSubject(1);

        TemplateMessage t = new TemplateMessage();
        request.setMsg(t);

        t.setAppIcon("icon");
        t.setEn(new TemplateMessage.Custom());
        t.getEn().setAppName("test");
        t.getEn().setTitle("title");

        TemplateMessage.Pair p1 = new TemplateMessage.Pair();
        p1.setKey("k1");
        p1.setValue("v1");
        TemplateMessage.Pair p2 = new TemplateMessage.Pair();
        p2.setKey("k2");
        p2.setValue("v2");
        TemplateMessage.Pair p3 = new TemplateMessage.Pair();
        p3.setKey("k3");
        p3.setValue("v3");
        t.getEn().setData(new ArrayList<>());
        t.getEn().getData().add(p1);
        t.getEn().getData().add(p2);
        t.getEn().getData().add(p3);
        t.getEn().getData().add(p3);


        t.setIn(new TemplateMessage.Custom());
        t.getIn().setAppName("test");
        t.getIn().setTitle("title");

        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();
        Set<ConstraintViolation<ServiceMessageRequest>> violations = validator.validate(request);
        for (ConstraintViolation<ServiceMessageRequest> violation : violations) {
            System.out.println(violation.getPropertyPath() + " " + violation.getMessage());
        }
    }


    public static void main(String[] args) {
        Locale.setDefault(Locale.ENGLISH);
        new TestValidation().validateReq();
    }


}
