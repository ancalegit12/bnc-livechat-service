package com.bnc.livechat.api.dto;

import com.bnc.livechat.api.dto.official.OfficialAccountResp;
import com.bnc.livechat.api.eum.MessageTypeEnum;
import com.bnc.livechat.api.eum.OfficialAccountPostEnv;

import java.io.Serializable;
import java.util.Map;

public class OfficialAccountFullPushReq implements Serializable {
    private OfficialAccountResp officialAccount;
    private MessageTypeEnum type;
    private Map<String, Object> content;
    private Boolean enableOfflinePush;
    private String offlinePushTitle;
    private String offlinePushContent;
    private OfficialAccountPostEnv env = OfficialAccountPostEnv.PROD;

    public OfficialAccountResp getOfficialAccount() {
        return officialAccount;
    }

    public void setOfficialAccount(OfficialAccountResp officialAccount) {
        this.officialAccount = officialAccount;
    }

    public MessageTypeEnum getType() {
        return type;
    }

    public void setType(MessageTypeEnum type) {
        this.type = type;
    }

    public Map<String, Object> getContent() {
        return content;
    }

    public void setContent(Map<String, Object> content) {
        this.content = content;
    }

    public Boolean getEnableOfflinePush() {
        return enableOfflinePush;
    }

    public void setEnableOfflinePush(Boolean enableOfflinePush) {
        this.enableOfflinePush = enableOfflinePush;
    }

    public String getOfflinePushTitle() {
        return offlinePushTitle;
    }

    public void setOfflinePushTitle(String offlinePushTitle) {
        this.offlinePushTitle = offlinePushTitle;
    }

    public String getOfflinePushContent() {
        return offlinePushContent;
    }

    public void setOfflinePushContent(String offlinePushContent) {
        this.offlinePushContent = offlinePushContent;
    }

    public OfficialAccountPostEnv getEnv() {
        return env;
    }

    public void setEnv(OfficialAccountPostEnv env) {
        this.env = env;
    }

    @Override
    public String toString() {
        return "OfficialAccountFullPushReq{" +
                "officialAccount=" + officialAccount +
                ", type=" + type +
                ", content=" + content +
                ", enableOfflinePush=" + enableOfflinePush +
                ", offlinePushTitle='" + offlinePushTitle + '\'' +
                ", offlinePushContent='" + offlinePushContent + '\'' +
                ", env=" + env +
                '}';
    }
}
