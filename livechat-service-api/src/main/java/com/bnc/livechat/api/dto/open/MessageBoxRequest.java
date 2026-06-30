package com.bnc.livechat.api.dto.open;

import com.bnc.livechat.api.dto.message.TemplateMessage;

import java.io.Serializable;

@Deprecated
public class MessageBoxRequest implements Serializable {

    private Long toUid;
    private String offlinePushTitle;
    private String offlinePushContent;
    private TemplateMessage msg;

    public Long getToUid() {
        return toUid;
    }

    public void setToUid(Long toUid) {
        this.toUid = toUid;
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

    public TemplateMessage getMsg() {
        return msg;
    }

    public void setMsg(TemplateMessage msg) {
        this.msg = msg;
    }
}
