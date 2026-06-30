package com.bnc.livechat.api.dto.open;

import java.io.Serializable;

public class ServiceMessageResponse implements Serializable {
    private String messageId;

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    @Override
    public String toString() {
        return "ServiceMessageResponse{" +
                "messageId='" + messageId + '\'' +
                '}';
    }
}
