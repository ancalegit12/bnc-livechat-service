package com.bnc.livechat.api.dto.client;

import com.bnc.livechat.api.eum.ConversationTypeEnum;

import java.io.Serializable;

public class DialogReq implements Serializable {
    private Long uid;
    private Long toUserId;
    private String bncAccount;
    private String toPhoneNum;
    private String language;
    private Boolean createConversation;
    private ConversationTypeEnum conversationType;

    private String deviceType;
    private String appVersion;

    public Long getUid() {
        return uid;
    }

    public void setUid(Long uid) {
        this.uid = uid;
    }

    public Long getToUserId() {
        return toUserId;
    }

    public void setToUserId(Long toUserId) {
        this.toUserId = toUserId;
    }

    public String getBncAccount() {
        return bncAccount;
    }

    public void setBncAccount(String bncAccount) {
        this.bncAccount = bncAccount;
    }

    public String getToPhoneNum() {
        return toPhoneNum;
    }

    public void setToPhoneNum(String toPhoneNum) {
        this.toPhoneNum = toPhoneNum;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public Boolean getCreateConversation() {
        return createConversation;
    }

    public void setCreateConversation(Boolean createConversation) {
        this.createConversation = createConversation;
    }

    public ConversationTypeEnum getConversationType() {
        return conversationType;
    }

    public void setConversationType(ConversationTypeEnum conversationType) {
        this.conversationType = conversationType;
    }

    public String getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(String deviceType) {
        this.deviceType = deviceType;
    }

    public String getAppVersion() {
        return appVersion;
    }

    public void setAppVersion(String appVersion) {
        this.appVersion = appVersion;
    }

    @Override
    public String toString() {
        return "DialogReq{" +
                "uid=" + uid +
                ", toUserId=" + toUserId +
                ", bncAccount='" + bncAccount + '\'' +
                ", toPhoneNum='" + toPhoneNum + '\'' +
                ", language='" + language + '\'' +
                ", createConversation=" + createConversation +
                ", conversationType=" + conversationType +
                ", deviceType='" + deviceType + '\'' +
                ", appVersion='" + appVersion + '\'' +
                '}';
    }
}
