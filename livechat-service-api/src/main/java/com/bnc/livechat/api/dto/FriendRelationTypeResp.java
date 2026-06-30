package com.bnc.livechat.api.dto;

import java.io.Serializable;

public class FriendRelationTypeResp implements Serializable {
    private Integer relationType;
    private String relationName;

    public Integer getRelationType() {
        return relationType;
    }

    public void setRelationType(Integer relationType) {
        this.relationType = relationType;
    }

    public String getRelationName() {
        return relationName;
    }

    public void setRelationName(String relationName) {
        this.relationName = relationName;
    }
}


