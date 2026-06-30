package com.bnc.livechat.api.dto.group.basic;

import com.bnc.livechat.api.dto.group.GroupMemberProfile;

import java.io.Serializable;
import java.util.List;

public class RemoveMember extends GroupBaseRequest implements Serializable {
    private String operatorName;
    private List<GroupMemberProfile> membersToRemove;

    public String getOperatorName() {
        return operatorName;
    }

    public void setOperatorName(String operatorName) {
        this.operatorName = operatorName;
    }

    public List<GroupMemberProfile> getMembersToRemove() {
        return membersToRemove;
    }

    public void setMembersToRemove(List<GroupMemberProfile> membersToRemove) {
        this.membersToRemove = membersToRemove;
    }


    public static final class Builder {
        private String groupId;
        private Long operator;
        private String operatorName;
        private List<GroupMemberProfile> membersToRemove;

        private Builder() {
        }

        public static Builder getInstance() {
            return new Builder();
        }

        public Builder groupId(String groupId) {
            this.groupId = groupId;
            return this;
        }

        public Builder operator(Long operator) {
            this.operator = operator;
            return this;
        }

        public Builder operatorName(String operatorName) {
            this.operatorName = operatorName;
            return this;
        }

        public Builder membersToRemove(List<GroupMemberProfile> membersToRemove) {
            this.membersToRemove = membersToRemove;
            return this;
        }

        public RemoveMember build() {
            RemoveMember removeMember = new RemoveMember();
            removeMember.setGroupId(groupId);
            removeMember.setOperator(operator);
            removeMember.setOperatorName(operatorName);
            removeMember.setMembersToRemove(membersToRemove);
            return removeMember;
        }
    }
}
