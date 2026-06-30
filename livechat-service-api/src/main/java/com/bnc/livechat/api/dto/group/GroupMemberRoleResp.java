package com.bnc.livechat.api.dto.group;

import java.io.Serializable;
import java.util.List;

public class GroupMemberRoleResp implements Serializable {
    private String groupId;
    private List<MemberRole> memberRoles;

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public List<MemberRole> getMemberRoles() {
        return memberRoles;
    }

    public void setMemberRoles(List<MemberRole> memberRoles) {
        this.memberRoles = memberRoles;
    }

    public static class MemberRole  implements Serializable{
       private Long uid;
       private String phoneNumber;
       private String bncAccount;
       private String role;
       private boolean notMember;

        public Long getUid() {
            return uid;
        }

        public void setUid(Long uid) {
            this.uid = uid;
        }

        public String getPhoneNumber() {
            return phoneNumber;
        }

        public void setPhoneNumber(String phoneNumber) {
            this.phoneNumber = phoneNumber;
        }

        public String getBncAccount() {
            return bncAccount;
        }

        public void setBncAccount(String bncAccount) {
            this.bncAccount = bncAccount;
        }

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }

        public boolean isNotMember() {
            return notMember;
        }

        public void setNotMember(boolean notMember) {
            this.notMember = notMember;
        }

        @Override
        public String toString() {
            return "MemberRole{" +
                    "uid=" + uid +
                    ", phoneNumber='" + phoneNumber + '\'' +
                    ", bncAccount='" + bncAccount + '\'' +
                    ", role='" + role + '\'' +
                    ", notMember=" + notMember +
                    '}';
        }
    }

    @Override
    public String toString() {
        return "GroupMemberRoleResp{" +
                "groupId='" + groupId + '\'' +
                ", memberRoles=" + memberRoles +
                '}';
    }
}


