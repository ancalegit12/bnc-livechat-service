package com.bnc.livechat.api.dto.group;

import java.io.Serializable;
import java.util.List;

public class FetchMembersResp implements Serializable {
    private String groupId;
    private Integer total;
    private List<GroupMemberProfile> members;

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public Integer getTotal() {
        return total;
    }

    public void setTotal(Integer total) {
        this.total = total;
    }

    public List<GroupMemberProfile> getMembers() {
        return members;
    }

    public void setMembers(List<GroupMemberProfile> members) {
        this.members = members;
    }

    @Override
    public String toString() {
        return "FetchMembersResp{" +
                "groupId='" + groupId + '\'' +
                ", total=" + total +
                ", members=" + members +
                '}';
    }
}
