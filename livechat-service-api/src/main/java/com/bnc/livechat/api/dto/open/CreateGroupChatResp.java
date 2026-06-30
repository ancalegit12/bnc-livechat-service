package com.bnc.livechat.api.dto.open;

import java.io.Serializable;

public class CreateGroupChatResp implements Serializable {
   private String groupId;

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    @Override
    public String toString() {
        return "CreateGroupChatResp{" +
                "groupId='" + groupId + '\'' +
                '}';
    }
}
