package com.bnc.livechat.api.dto.message;

import java.io.Serializable;

public class RedPacketShareMsgReq implements Serializable {
    /**
     * 红包id
     */
    private Long packetId;
    /**
     * 群id
     */
    private String groupId;

    /**
     * 分享人uid
     */
    private Long uid;

    public Long getPacketId() {
        return packetId;
    }

    public void setPacketId(Long packetId) {
        this.packetId = packetId;
    }

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public Long getUid() {
        return uid;
    }

    public void setUid(Long uid) {
        this.uid = uid;
    }

    @Override
    public String toString() {
        return "RedPacketShareMsgReq{" +
                "packetId=" + packetId +
                ", groupId='" + groupId + '\'' +
                ", uid=" + uid +
                '}';
    }
}
