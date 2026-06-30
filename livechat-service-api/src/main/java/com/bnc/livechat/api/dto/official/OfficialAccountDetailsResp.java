package com.bnc.livechat.api.dto.official;

import java.io.Serializable;

public class OfficialAccountDetailsResp implements Serializable {
    private Long officialAccountId;
    private Long officialAccountUid;
    private String name;
    private String icon;
    private String desc;
    private boolean subscribed = false;
    private Long lastPostTime ;

    public Long getOfficialAccountId() {
        return officialAccountId;
    }

    public void setOfficialAccountId(Long officialAccountId) {
        this.officialAccountId = officialAccountId;
    }

    public Long getOfficialAccountUid() {
        return officialAccountUid;
    }

    public void setOfficialAccountUid(Long officialAccountUid) {
        this.officialAccountUid = officialAccountUid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public boolean isSubscribed() {
        return subscribed;
    }

    public void setSubscribed(boolean subscribed) {
        this.subscribed = subscribed;
    }

    public Long getLastPostTime() {
        return lastPostTime;
    }

    public void setLastPostTime(Long lastPostTime) {
        this.lastPostTime = lastPostTime;
    }
}
