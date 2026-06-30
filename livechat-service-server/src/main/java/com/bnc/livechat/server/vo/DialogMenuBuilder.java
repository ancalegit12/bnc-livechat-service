package com.bnc.livechat.server.vo;

import com.bnc.livechat.api.eum.LanguageIdEnum;

public final class DialogMenuBuilder {
    private Long from;
    private String to;
    private String language = LanguageIdEnum.IN.toValue();
    private Integer conversationType;
    private String appVersion = "1";
    private String deviceType = "";

    private DialogMenuBuilder() {
    }

    public static DialogMenuBuilder get() {
        return new DialogMenuBuilder();
    }

    public DialogMenuBuilder from(Long from) {
        this.from = from;
        return this;
    }

    public DialogMenuBuilder to(String to) {
        this.to = to;
        return this;
    }

    public DialogMenuBuilder language(String language) {
        this.language = language;
        return this;
    }

    public DialogMenuBuilder conversationType(Integer conversationType) {
        this.conversationType = conversationType;
        return this;
    }

    public DialogMenuBuilder appVersion(String appVersion) {
        this.appVersion = appVersion;
        return this;
    }

    public DialogMenuBuilder deviceType(String deviceType) {
        this.deviceType = deviceType;
        return this;
    }

    public DialogMenuBuilder build() {
        return this;
    }

    public Long getFrom() {
        return from;
    }

    public void setFrom(Long from) {
        this.from = from;
    }

    public String getTo() {
        return to;
    }

    public void setTo(String to) {
        this.to = to;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public Integer getConversationType() {
        return conversationType;
    }

    public void setConversationType(Integer conversationType) {
        this.conversationType = conversationType;
    }

    public String getAppVersion() {
        return appVersion;
    }

    public void setAppVersion(String appVersion) {
        this.appVersion = appVersion;
    }

    public String getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(String deviceType) {
        this.deviceType = deviceType;
    }

    @Override
    public String toString() {
        return "DialogMenuBuilder{" +
                "from=" + from +
                ", to='" + to + '\'' +
                ", language='" + language + '\'' +
                ", conversationType=" + conversationType +
                ", appVersion='" + appVersion + '\'' +
                ", deviceType='" + deviceType + '\'' +
                '}';
    }
}
