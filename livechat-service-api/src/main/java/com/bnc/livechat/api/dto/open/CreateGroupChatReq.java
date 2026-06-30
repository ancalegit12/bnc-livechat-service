package com.bnc.livechat.api.dto.open;

import java.io.Serializable;

public class CreateGroupChatReq implements Serializable {
    private Long owner;
    private String name;
    private String introduction;
    private Boolean squareDisabled = true;

    public Long getOwner() {
        return owner;
    }

    public void setOwner(Long owner) {
        this.owner = owner;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getIntroduction() {
        return introduction;
    }

    public void setIntroduction(String introduction) {
        this.introduction = introduction;
    }

    public Boolean getSquareDisabled() {
        return squareDisabled;
    }

    public void setSquareDisabled(Boolean squareDisabled) {
        this.squareDisabled = squareDisabled;
    }

    @Override
    public String toString() {
        return "CreateGroupChatReq{" +
                "owner=" + owner +
                ", name='" + name + '\'' +
                ", introduction='" + introduction + '\'' +
                ", squareDisabled=" + squareDisabled +
                '}';
    }
}
