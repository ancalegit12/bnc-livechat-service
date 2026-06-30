package com.bnc.livechat.api.eum;

public enum FriendStatusEnum {

    ENABLE((byte) 1),
    DISABLE((byte) 0);


    private Byte value;

    FriendStatusEnum(Byte value) {
        this.value = value;
    }

    public Byte getValue() {
        return value;
    }
}
