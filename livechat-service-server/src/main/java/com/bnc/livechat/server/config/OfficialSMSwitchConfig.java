package com.bnc.livechat.server.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

/**
 * @author jiangxw
 * @date 2022/6/8 15:34
 */
@RefreshScope
@Configuration
@Component
@ConfigurationProperties(prefix = "official.message")
public class OfficialSMSwitchConfig {

    private Boolean sendMessageSwitch;

    public Boolean getSendMessageSwitch() {
        return sendMessageSwitch;
    }

    public void setSendMessageSwitch(Boolean sendMessageSwitch) {
        this.sendMessageSwitch = sendMessageSwitch;
    }
}
