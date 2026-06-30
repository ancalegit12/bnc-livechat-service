package com.bnc.livechat.api.dto.open;

import java.io.Serializable;

public class MessageRequest implements Serializable {
    private String origin = "";

    private Long fromUid;

    private Long toUid;

    private String prompt;

    private String promptIcon;

    private boolean enableOfflinePush = false;

    private String offlinePushTitle;

    private String offlinePushContent;

    public String getOrigin() {
        return origin;
    }

    public void setOrigin(String origin) {
        this.origin = origin;
    }

    public Long getFromUid() {
        return fromUid;
    }

    public void setFromUid(Long fromUid) {
        this.fromUid = fromUid;
    }

    public Long getToUid() {
        return toUid;
    }

    public void setToUid(Long toUid) {
        this.toUid = toUid;
    }

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }

    public String getPromptIcon() {
        return promptIcon;
    }

    public void setPromptIcon(String promptIcon) {
        this.promptIcon = promptIcon;
    }

    public boolean isEnableOfflinePush() {
        return enableOfflinePush;
    }

    public void setEnableOfflinePush(boolean enableOfflinePush) {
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

    @Override
    public String toString() {
        return "MessageRequest{" +
                "origin='" + origin + '\'' +
                ", fromUid=" + fromUid +
                ", toUid=" + toUid +
                ", prompt='" + prompt + '\'' +
                ", promptIcon='" + promptIcon + '\'' +
                ", enableOfflinePush=" + enableOfflinePush +
                ", offlinePushTitle='" + offlinePushTitle + '\'' +
                ", offlinePushContent='" + offlinePushContent + '\'' +
                '}';
    }
}
