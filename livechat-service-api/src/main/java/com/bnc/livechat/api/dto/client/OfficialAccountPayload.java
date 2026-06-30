package com.bnc.livechat.api.dto.client;

import java.io.Serializable;

public class OfficialAccountPayload extends Payload implements Serializable {
    private Long officialAccountId;
    private Boolean subscribed;

    public Long getOfficialAccountId() {
        return officialAccountId;
    }

    public void setOfficialAccountId(Long officialAccountId) {
        this.officialAccountId = officialAccountId;
    }

    public Boolean getSubscribed() {
        return subscribed;
    }

    public void setSubscribed(Boolean subscribed) {
        this.subscribed = subscribed;
    }

    @Override
    public String toString() {
        return "OfficialAccountPayload{" +
                "officialAccountId=" + officialAccountId +
                ", subscribed=" + subscribed +
                "} " + super.toString();
    }
}
