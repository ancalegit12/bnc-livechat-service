package com.bnc.livechat.api.dto;

import java.io.Serializable;

public class FriendRelationTypeReq implements Serializable {
    private Long uid;
    private String languageId;

    public Long getUid() {
        return uid;
    }

    public void setUid(Long uid) {
        this.uid = uid;
    }

    public String getLanguageId() {
        return languageId;
    }

    public void setLanguageId(String languageId) {
        this.languageId = languageId;
    }
}
