package com.bnc.livechat.api.eum;

public enum GroupChatCreatedSource {

    MANUAL(1),
    GROUP_RED_PACKET(2);

    private Integer value;
    GroupChatCreatedSource(Integer value) {
        this.value = value;
    }
    public Integer getValue() {
        return value;
    }
}
