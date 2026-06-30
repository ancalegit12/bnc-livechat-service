package com.bnc.livechat.api.dto.client;

import com.bnc.livechat.api.dto.MembershipDetail;

import java.io.Serializable;

public class UserInfoResponse implements Serializable {
    private Long userId;
    private String userAccount;
    private String avatar;
    private String nickname;
    private Long userLastReadMsgTime;
    private MembershipDetail membership;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUserAccount() {
        return userAccount;
    }

    public void setUserAccount(String userAccount) {
        this.userAccount = userAccount;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public Long getUserLastReadMsgTime() {
        return userLastReadMsgTime;
    }

    public void setUserLastReadMsgTime(Long userLastReadMsgTime) {
        this.userLastReadMsgTime = userLastReadMsgTime;
    }

    public MembershipDetail getMembership() {
        return membership;
    }

    public void setMembership(MembershipDetail membership) {
        this.membership = membership;
    }
}
