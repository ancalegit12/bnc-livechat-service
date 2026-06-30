package com.bnc.livechat.api.eum;

public enum FriendBlockStatusEnum {

    UNBLOCK((byte) 0),
    BLOCKING((byte) 1),
    BLOCKED((byte) 2),
    BOTH_BLOCKING((byte) 3);


    private Byte value;

    FriendBlockStatusEnum(Byte value) {
        this.value = value;
    }

    public Byte getValue() {
        return value;
    }
}
