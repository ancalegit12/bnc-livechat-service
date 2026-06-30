package com.bnc.livechat.server.config;

import com.bnc.livechat.api.dto.group.GroupTopicInfo;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@RefreshScope
@Configuration
@Component
@ConfigurationProperties(prefix = "group.topic")
public class GroupTopicConfig {
    private Map<String, List<GroupTopicInfo>> map;

    public Map<String, List<GroupTopicInfo>> getMap() {
        return map;
    }

    public void setMap(Map<String, List<GroupTopicInfo>> map) {
        this.map = map;
    }
}
