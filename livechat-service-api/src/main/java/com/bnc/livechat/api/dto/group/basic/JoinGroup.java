package com.bnc.livechat.api.dto.group.basic;

import com.bnc.livechat.api.dto.group.GroupMemberProfile;

import java.io.Serializable;

public class JoinGroup extends GroupBaseRequest implements Serializable {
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

        public JoinGroup build() {
            JoinGroup joinGroup = new JoinGroup();
            joinGroup.setGroupId(groupId);
            joinGroup.setOperator(operator);
            joinGroup.setMember(member);
            return joinGroup;
        }
    }
}
