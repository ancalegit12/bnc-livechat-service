package com.bnc.livechat.server.dispatcher;

import com.bnc.livechat.api.dto.message.MessageSource;
import com.bnc.livechat.server.manager.EsManager;
import org.junit.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;

import static org.junit.Assert.*;

@ExtendWith(SpringExtension.class)
@RunWith(SpringRunner.class)
@ActiveProfiles("test")
@SpringBootTest(classes = com.bnc.livechat.server.Application.class)
public class CustomDispatcherTest {

    @Resource
    private CustomDispatcher dispatcher;

    @Test
    public void dispatch() {
        MessageSource source = new MessageSource();
        source.setFrom(1010063248L);
        source.setTo("1010063249");
        source.setBncType("1");
        dispatcher.dispatch(source);
    }
}