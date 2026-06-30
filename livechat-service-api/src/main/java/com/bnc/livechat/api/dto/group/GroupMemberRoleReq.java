package com.bnc.livechat.api.dto.group;

import java.io.Serializable;
import java.util.List;

public class GroupMemberRoleReq implements Serializable {
    private String groupId;
    private List<Long> uidList;
    private List<String> phoneNumberList;
    private List<String> bncAccountList;

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public List<Long> getUidList() {
        return uidList;
    }

    public void setUidList(List<Long> uidList) {
        this.uidList = uidList;
    }

    public List<String> getPhoneNumberList() {
        return phoneNumberList;
    }

    public void setPhoneNumberList(List<String> phoneNumberList) {
        this.phoneNumberList = phoneNumberList;
    }
    public List<String> getBncAccountList() {
        return bncAccountList;
    }

    public void setBncAccountList(List<String> bncAccountList) {
        this.bncAccountList = bncAccountList;
    }

    @Override
    public String toString() {
        return "GroupMemberRoleReq{" +
                "groupId='" + groupId + '\'' +
                ", uidList=" + uidList +
                ", phoneNumberList=" + phoneNumberList +
                ", bncAccountList=" + bncAccountList +
                '}';
    }
}


