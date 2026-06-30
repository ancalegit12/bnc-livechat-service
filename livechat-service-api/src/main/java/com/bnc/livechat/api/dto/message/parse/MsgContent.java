package com.bnc.livechat.api.dto.message.parse;

import java.io.Serializable;

public class MsgContent implements Serializable {

    private MessageInnerDto text;

    public MsgContent() {
    }

    public MessageInnerDto getText() {
        return text;
    }

    public void setText(MessageInnerDto text) {
        this.text = text;
    }
}
