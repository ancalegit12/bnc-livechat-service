package com.bnc.livechat.api.dto.group.basic;

import com.bnc.livechat.api.dto.group.GroupMemberProfile;

import java.io.Serializable;

public class LeaveGroup extends GroupBaseRequest implements Serializable {
    private GroupMemberProfile member;

    public GroupMemberProfile getMember() {
        return member;
    }

    public void setMember(GroupMemberProfile member) {
        this.member = member;
    }


    public static final class Builder {
        private String groupId;
        private Long operator;
        private GroupMemberProfile member;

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

        public Builder member(GroupMemberProfile member) {
            this.member = member;
            return this;
        }

        public LeaveGroup build() {
            LeaveGroup leaveGroup = new LeaveGroup();
            leaveGroup.setGroupId(groupId);
            leaveGroup.setOperator(operator);
            leaveGroup.setMember(member);
            return leaveGroup;
        }
    }
}
