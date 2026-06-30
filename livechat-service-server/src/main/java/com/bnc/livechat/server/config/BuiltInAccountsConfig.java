package com.bnc.livechat.server.config;

import com.bnc.livechat.api.eum.BncConversationType;
import com.bnc.livechat.api.eum.ConversationTypeEnum;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * @description: 内置账号配置：1.消息盒子账号
 * @author: zouxy@akulaku.com
 * @date: 2022/7/20
 */
@Component
public class BuiltInAccountsConfig {


    /**
     * k为uid,v为一个拼接的字符串 会话类型+bnc会话类型
     * k,v -> 123456,1000-1
     */
    @Value("#{${built.in.account:null}}")
    private Map<String, String> accountMapping;

    /**
     * k为服务消息类型type,v为对应uid
     * k,v -> 1,123456
     */
    @Value("#{${service.message.subject.mapping:null}}")
    private Map<String, String> subjectMapping;

    /**
     * 置顶的消息盒子列表
     */
    @Value("${message.box.top.accounts:#{null}}")
    public List<String> toUserAccounts;

    public boolean isBuiltInAccount(Long uid) {
        if (MapUtils.isEmpty(accountMapping)) {
            return false;
        }

        return CollectionUtils.emptyIfNull(accountMapping.keySet())
                .stream().anyMatch(x -> Objects.equals(x, uid.toString()));
    }

    public ConversationTypeEnum getConversationType(Long uid) {
        if (MapUtils.isEmpty(accountMapping)) {
            return null;
        }

        String value = MapUtils.getString(accountMapping, uid.toString(), "");

        if (StringUtils.isBlank(value)) {
            return ConversationTypeEnum.CHAT;
        }

        return ConversationTypeEnum.of(Integer.valueOf(value.split("-")[0]));
    }

    public String getBncConversationType(Long uid) {
        if (MapUtils.isEmpty(accountMapping)) {
            return null;
        }

        String value = MapUtils.getString(accountMapping, uid.toString(), "");
        return BncConversationType.of(value.split("-")[1]).getValue();
    }

    public Long selectServiceMessageSubjectAccount(Integer type) {
        if (MapUtils.isEmpty(subjectMapping)) {
            return null;
        }

        return MapUtils.getLong(subjectMapping, type.toString());
    }

    public List<String> getToUserAccounts() {
        return toUserAccounts;
    }

    public void setToUserAccounts(List<String> toUserAccounts) {
        this.toUserAccounts = toUserAccounts;
    }
}
