package com.bnc.livechat.api.dto;

import java.io.Serializable;
import java.math.BigDecimal;

public class TransferBasicData implements Serializable {
    /**
     * 转账方uid
     */
    private Long uid;
    /**
     * 转账金额
     */
    private BigDecimal transferAmount;
    /**
     * 转账备注
     */
    private String notes;
    /**
     * 流水号
     */
    private String traxId;
    /**
     * 交易时间
     */
    private Long traxTime;
    /**
     * 核心流水号
     */
    private String icoreTraxId;
    /**
     * 转账方语言
     */
    private String languageId;
    /**
     * 收款方uid
     */
    private Long receiverUid;
    /**
     * 收款方银行账号
     */
    private String receiverAccount;
    /**
     * 交易序列号
     */
    private String serialNo;
    /**
     * 收款方加密银行账号
     */
    private String aesAccountNo;
    /**
     * 收款方子账号序列号
     */
    private String subAcctSeq;

    public Long getUid() {
        return uid;
    }

    public void setUid(Long uid) {
        this.uid = uid;
    }

    public BigDecimal getTransferAmount() {
        return transferAmount;
    }

    public void setTransferAmount(BigDecimal transferAmount) {
        this.transferAmount = transferAmount;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getTraxId() {
        return traxId;
    }

    public void setTraxId(String traxId) {
        this.traxId = traxId;
    }

    public Long getTraxTime() {
        return traxTime;
    }

    public void setTraxTime(Long traxTime) {
        this.traxTime = traxTime;
    }

    public String getIcoreTraxId() {
        return icoreTraxId;
    }

    public void setIcoreTraxId(String icoreTraxId) {
        this.icoreTraxId = icoreTraxId;
    }

    public String getLanguageId() {
        return languageId;
    }

    public void setLanguageId(String languageId) {
        this.languageId = languageId;
    }

    public Long getReceiverUid() {
        return receiverUid;
    }

    public void setReceiverUid(Long receiverUid) {
        this.receiverUid = receiverUid;
    }

    public String getReceiverAccount() {
        return receiverAccount;
    }

    public void setReceiverAccount(String receiverAccount) {
        this.receiverAccount = receiverAccount;
    }

    public String getSerialNo() {
        return serialNo;
    }

    public void setSerialNo(String serialNo) {
        this.serialNo = serialNo;
    }

    public String getAesAccountNo() {
        return aesAccountNo;
    }

    public void setAesAccountNo(String aesAccountNo) {
        this.aesAccountNo = aesAccountNo;
    }

    public String getSubAcctSeq() {
        return subAcctSeq;
    }

    public void setSubAcctSeq(String subAcctSeq) {
        this.subAcctSeq = subAcctSeq;
    }

    @Override
    public String toString() {
        return "TransferBasicData{" +
                "uid=" + uid +
                ", transferAmount=" + transferAmount +
                ", notes='" + notes + '\'' +
                ", traxId='" + traxId + '\'' +
                ", traxTime='" + traxTime + '\'' +
                ", icoreTraxId='" + icoreTraxId + '\'' +
                ", languageId='" + languageId + '\'' +
                ", receiverUid=" + receiverUid +
                ", receiverAccount='" + receiverAccount + '\'' +
                ", serialNo='" + serialNo + '\'' +
                ", aesAccountNo='" + aesAccountNo + '\'' +
                ", subAcctSeq='" + subAcctSeq + '\'' +
                '}';
    }
}
