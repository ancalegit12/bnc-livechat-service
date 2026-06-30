package com.bnc.livechat.api.dto.group.basic;

import com.bnc.livechat.api.dto.group.GroupMemberProfile;

import java.io.Serializable;
import java.util.List;

public class AddMember extends GroupBaseRequest implements Serializable {
    private String operatorName;
    private List<GroupMemberProfile> membersToAdd;

    public String getOperatorName() {
        return operatorName;
    }

    public void setOperatorName(String operatorName) {
        this.operatorName = operatorName;
    }

    public List<GroupMemberProfile> getMembersToAdd() {
        return membersToAdd;
    }

    public void setMembersToAdd(List<GroupMemberProfile> membersToAdd) {
        this.membersToAdd = membersToAdd;
    }


    public static final class Builder {
        private String operatorName;
        private List<GroupMemberProfile> membersToAdd;
        private String groupId;
        private Long operator;

        private Builder() {
        }

        public static Builder getInstance() {
            return new Builder();
        }

        public Builder operatorName(String operatorName) {
            this.operatorName = operatorName;
            return this;
        }

        public Builder membersToAdd(List<GroupMemberProfile> membersToAdd) {
            this.membersToAdd = membersToAdd;
            return this;
        }

        public Builder groupId(String groupId) {
            this.groupId = groupId;
            return this;
        }

        public Builder operator(Long operator) {
            this.operator = operator;
            return this;
        }

        public AddMember build() {
            AddMember addMember = new AddMember();
            addMember.setOperatorName(operatorName);
            addMember.setMembersToAdd(membersToAdd);
            addMember.setGroupId(groupId);
            addMember.setOperator(operator);
            return addMember;
        }
    }
}
