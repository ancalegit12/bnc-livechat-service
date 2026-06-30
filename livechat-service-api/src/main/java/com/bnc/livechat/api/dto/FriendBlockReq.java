package com.bnc.livechat.api.dto;

import java.io.Serializable;

public class FriendBlockReq implements Serializable {
    private Long uid;
    private Long friendUid;

    public Long getUid() {
        return uid;
    }

    public void setUid(Long uid) {
        this.uid = uid;
    }

    public Long getFriendUid() {
        return friendUid;
    }

    public void setFriendUid(Long friendUid) {
        this.friendUid = friendUid;
    }
}
