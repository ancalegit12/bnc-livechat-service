package com.bnc.livechat.api.dto;

import java.io.Serializable;

public class FriendBlockStatusResp implements Serializable {
    private Byte blockStatus;

    public Byte getBlockStatus() {
        return blockStatus;
    }

    public void setBlockStatus(Byte blockStatus) {
        this.blockStatus = blockStatus;
    }
}
