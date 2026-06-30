package com.bnc.livechat.api.dto;


import javax.validation.constraints.NotNull;
import java.io.Serializable;

public class RecognitionReq implements Serializable {

    @NotNull
    private String bncAccount;

    public String getBncAccount() {
        return bncAccount;
    }

    public void setBncAccount(String bncAccount) {
        this.bncAccount = bncAccount;
    }
}
