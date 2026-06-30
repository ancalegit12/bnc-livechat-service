package com.bnc.livechat.api.dto.message;

import java.io.Serializable;

/**
 * @author jiangxw
 * @date 2022/8/4 11:46
 */
public class SendRedPacketMessage implements Serializable {

    /**
     * 发红包uid
     */
    private Long uid;
    /**
     * 红包业务类型 1 普通红包 2 群聊红包 3 斋月红包
     */
    private Integer packetType;

    public Long getUid() {
        return uid;
    }

    public void setUid(Long uid) {
        this.uid = uid;
    }

    public Integer getPacketType() {
        return packetType;
    }

    public void setPacketType(Integer packetType) {
        this.packetType = packetType;
    }
}
