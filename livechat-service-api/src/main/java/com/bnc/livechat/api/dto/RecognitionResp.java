package com.bnc.livechat.api.dto;

import java.io.Serializable;

public class RecognitionResp implements Serializable {
    private String acctNo;
    private Byte type;
    private String acctName;
    private String acctNameMask;
    private String bankCode;
    private String bankName;

    public String getAcctNo() {
        return acctNo;
    }

    public void setAcctNo(String acctNo) {
        this.acctNo = acctNo;
    }

    public Byte getType() {
        return type;
    }

    public void setType(Byte type) {
        this.type = type;
    }

    public String getAcctName() {
        return acctName;
    }

    public void setAcctName(String acctName) {
        this.acctName = acctName;
    }

    public String getAcctNameMask() {
        return acctNameMask;
    }

    public void setAcctNameMask(String acctNameMask) {
        this.acctNameMask = acctNameMask;
    }

    public String getBankCode() {
        return bankCode;
    }

    public void setBankCode(String bankCode) {
        this.bankCode = bankCode;
    }

    public String getBankName() {
        return bankName;
    }

    public void setBankName(String bankName) {
        this.bankName = bankName;
    }
}
