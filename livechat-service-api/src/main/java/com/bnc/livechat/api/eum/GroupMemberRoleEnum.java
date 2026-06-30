package com.bnc.livechat.api.eum;

public enum GroupMemberRoleEnum {
    OWNER("owner"),
    ADMIN("admin"),
    MEMBER("member"),
    NOTMEMBER("notMember");

    GroupMemberRoleEnum(String value) {
        this.value = value;
    }
    private final String value;

    public String getValue() {
        return value;
    }
}
