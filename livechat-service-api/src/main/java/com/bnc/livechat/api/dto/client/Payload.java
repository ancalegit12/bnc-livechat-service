package com.bnc.livechat.api.dto.client;

import java.io.Serializable;

public class Payload implements Serializable {
    private String bncAccount;
    private String toBncAccount;
    private Integer conversationType;
    private String bncType;

    public String getBncAccount() {
        return bncAccount;
    }

    public void setBncAccount(String bncAccount) {
        this.bncAccount = bncAccount;
    }

    public String getToBncAccount() {
        return toBncAccount;
    }

    public void setToBncAccount(String toBncAccount) {
        this.toBncAccount = toBncAccount;
    }

    public Integer getConversationType() {
        return conversationType;
    }

    public void setConversationType(Integer conversationType) {
        this.conversationType = conversationType;
    }

    public String getBncType() {
        return bncType;
    }

    public void setBncType(String bncType) {
        this.bncType = bncType;
    }

    @Override
    public String toString() {
        return "Payload{" +
                "bncAccount='" + bncAccount + '\'' +
                ", toBncAccount='" + toBncAccount + '\'' +
                ", conversationType=" + conversationType +
                ", bncType='" + bncType + '\'' +
                '}';
    }
}
