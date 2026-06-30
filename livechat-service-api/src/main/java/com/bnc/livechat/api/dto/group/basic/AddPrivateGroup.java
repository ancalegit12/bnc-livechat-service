package com.bnc.livechat.api.dto.group.basic;

import com.bnc.livechat.api.dto.group.GroupMemberProfile;

import java.io.Serializable;
import java.util.List;

/**
 * @param: id 群id
 * @param: name 群名称
 * @param: owner 群主uid
 * @param: members 群成员uid
 * @description: 创建群组,数据不落地
 * @author: zouxy@akulaku.com
 * @date: 2021/10/28
 */
public class AddPrivateGroup extends GroupBaseRequest implements Serializable {
    private GroupMemberProfile owner;
    private List<GroupMemberProfile> members;

    private String name;

    public GroupMemberProfile getOwner() {
        return owner;
    }

    public void setOwner(GroupMemberProfile owner) {
        this.owner = owner;
    }

    public List<GroupMemberProfile> getMembers() {
        return members;
    }

    public void setMembers(List<GroupMemberProfile> members) {
        this.members = members;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }


    public static final class Builder {
        private String groupId;
        private Long operator;
        private GroupMemberProfile owner;
        private List<GroupMemberProfile> members;
        private String name;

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

        public Builder owner(GroupMemberProfile owner) {
            this.owner = owner;
            return this;
        }

        public Builder members(List<GroupMemberProfile> members) {
            this.members = members;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public AddPrivateGroup build() {
            AddPrivateGroup addPrivateGroup = new AddPrivateGroup();
            addPrivateGroup.setGroupId(groupId);
            addPrivateGroup.setOperator(operator);
            addPrivateGroup.setOwner(owner);
            addPrivateGroup.setMembers(members);
            addPrivateGroup.setName(name);
            return addPrivateGroup;
        }
    }
}
