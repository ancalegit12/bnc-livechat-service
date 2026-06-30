package com.bnc.livechat.api.dto;


import java.io.Serializable;

public class MembershipDetail implements Serializable {
    /**
     * 用户uid
     */
    private Long uid;
    /**
     * 是否为会员
     */
    private boolean member;
    /**
     * 会员图标
     */
    private String badge;

    /**
     * 会员等级图标
     */
    private String badgeLevel;

    public Long getUid() {
        return uid;
    }

    public void setUid(Long uid) {
        this.uid = uid;
    }

    public boolean isMember() {
        return member;
    }

    public void setMember(boolean member) {
        this.member = member;
    }

    public String getBadge() {
        return badge;
    }

    public void setBadge(String badge) {
        this.badge = badge;
    }

    public String getBadgeLevel() {
        return badgeLevel;
    }

    public void setBadgeLevel(String badgeLevel) {
        this.badgeLevel = badgeLevel;
    }
}
