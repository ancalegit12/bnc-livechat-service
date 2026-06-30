package com.bnc.livechat.api.dto.message;

import java.io.Serializable;

public class RedPaketNoticeMessage implements Serializable {
    /**
     * 红包id
     */
    private Long packetId;

    /**
     * 消息接受对象
     */
    private Long uid;

    /**
     * 红包发送人
     */
    private Long owner;

    /**
     * 场景 1 领取红包 2 领取最后一个红包 3 红包过期退回
     */
    private Integer scene;

    /**
     * 红包类型：1单聊红包 2群聊红包
     */
    private Integer packetType = 2;

    /**
     * 红包类型：1 whatsapp 2 群聊 3 多人
     */
    private Integer contactType = 2;

    /**
     * 红包领取来源：1 站内 2 站外
     */
    private Integer source = 1;

    public Long getPacketId() {
        return packetId;
    }

    public void setPacketId(Long packetId) {
        this.packetId = packetId;
    }

    public Long getUid() {
        return uid;
    }

    public void setUid(Long uid) {
        this.uid = uid;
    }

    public Long getOwner() {
        return owner;
    }

    public void setOwner(Long owner) {
        this.owner = owner;
    }

    public Integer getScene() {
        return scene;
    }

    public void setScene(Integer scene) {
        this.scene = scene;
    }

    public Integer getPacketType() {
        return packetType;
    }

    public void setPacketType(Integer packetType) {
        this.packetType = packetType;
    }

    public Integer getContactType() {
        return contactType;
    }

    public void setContactType(Integer contactType) {
        this.contactType = contactType;
    }

    public Integer getSource() {
        return source;
    }

    public void setSource(Integer source) {
        this.source = source;
    }

    @Override
    public String toString() {
        return "RedPaketNoticeMessage{" +
                "packetId=" + packetId +
                ", uid=" + uid +
                ", owner=" + owner +
                ", scene=" + scene +
                ", packetType=" + packetType +
                ", contactType=" + contactType +
                ", source=" + source +
                '}';
    }
}
