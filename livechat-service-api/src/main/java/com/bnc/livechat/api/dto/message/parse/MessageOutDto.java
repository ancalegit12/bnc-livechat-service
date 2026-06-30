package com.bnc.livechat.api.dto.message.parse;

import java.io.Serializable;

public class MessageOutDto implements Serializable {

    private MsgContent msgContent;
    private String msgType;

    public MessageOutDto() {
    }

    public MsgContent getMsgContent() {
        return msgContent;
    }

    public void setMsgContent(MsgContent msgContent) {
        this.msgContent = msgContent;
    }

    public String getMsgType() {
        return msgType;
    }

    public void setMsgType(String msgType) {
        this.msgType = msgType;
    }
}
