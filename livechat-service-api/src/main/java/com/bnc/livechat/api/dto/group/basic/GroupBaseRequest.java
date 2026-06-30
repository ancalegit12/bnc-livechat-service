package com.bnc.livechat.api.dto.group.basic;

import java.io.Serializable;

public class GroupBaseRequest implements Serializable {
    private String groupId;
    private Long operator;

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public Long getOperator() {
        return operator;
    }

    public void setOperator(Long operator) {
        this.operator = operator;
    }

    public GroupBaseRequest() {
    }

    public GroupBaseRequest(String groupId, Long operator) {
        this.groupId = groupId;
        this.operator = operator;
    }

    @Override
    public String toString() {
        return "GroupBaseRequest{" +
                "groupId='" + groupId + '\'' +
                ", operator=" + operator +
                '}';
    }
}
