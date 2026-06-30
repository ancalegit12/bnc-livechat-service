package com.bnc.livechat.api.dto.message;

import java.io.Serializable;

public class GroupChatCreatedEvent implements Serializable {
    private String groupId;
    private Long owner;
    /**
     * 群聊创建来源: 1 用户手动创建 2 领红包自动创建
     */
    private Integer source;

    public GroupChatCreatedEvent() {
    }

    public GroupChatCreatedEvent(String groupId, Long owner, Integer source) {
        this.groupId = groupId;
        this.owner = owner;
        this.source = source;
    }

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public Long getOwner() {
        return owner;
    }

    public void setOwner(Long owner) {
        this.owner = owner;
    }

    public Integer getSource() {
        return source;
    }

    public void setSource(Integer source) {
        this.source = source;
    }

    @Override
    public String toString() {
        return "GroupChatCreatedEvent{" +
                "groupId='" + groupId + '\'' +
                ", ownerUid=" + owner +
                ", source=" + source +
                '}';
    }
}
