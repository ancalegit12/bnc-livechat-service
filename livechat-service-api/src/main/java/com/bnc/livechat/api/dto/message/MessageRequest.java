package com.bnc.livechat.api.dto.message;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import java.io.Serializable;

public class MessageRequest implements Serializable {

    private static final long serialVersionUID = 211278344808619463L;

    /**
     * 1 转账消息场景，2 红包消息场景 3 AA收款消息场景 4 最近群消息场景
     */
    @Min(value = 1)
    @Max(value = 4)
    private Integer msgType;

    /**
     * 消息序号，用于分页查询，首次不用设置
     */
    private Long msgSeq;

    /**
     * 消息页大小，默认100
     */
    private Integer pageSize = 100;

    public Integer getMsgType() {
        return msgType;
    }

    public void setMsgType(Integer msgType) {
        this.msgType = msgType;
    }

    public Long getMsgSeq() {
        return msgSeq;
    }

    public void setMsgSeq(Long msgSeq) {
        this.msgSeq = msgSeq;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    @Override
    public String toString() {
        return "MessageRequest{" +
                "msgType=" + msgType +
                ", msgSeq=" + msgSeq +
                ", pageSize=" + pageSize +
                '}';
    }
}
