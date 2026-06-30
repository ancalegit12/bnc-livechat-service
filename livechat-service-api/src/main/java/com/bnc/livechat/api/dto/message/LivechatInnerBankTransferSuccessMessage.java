package com.bnc.livechat.api.dto.message;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @description: 行内转账成功消息
 * @author: zouxy@akulaku.com
 * @date: 2021/7/27
 */
public class LivechatInnerBankTransferSuccessMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long transferId;

    private Long uid;

    private String receiverName;

    private String receiverAccount;

    private String receiverBankCode;

    private String receiverBankName;

    private Byte transferType;

    private BigDecimal transferAmount;

    private BigDecimal processingFee;

    private BigDecimal transferAfterBalance;

    private String settlementAccount;

    private String settlementType;

    private String notes;

    private String traxId;

    private Byte traxStatus;

    private Byte traxIdSource;

    private Long traxTime;

    private Integer syncNum;

    private String msg;

    private String errorCode;

    private Integer firstSyncNum;

    private Integer steps;

    private Byte cancelledTransfer;

    private String chnldate;

    private String chnlsqno;

    private Long createTime;

    private Long updateTime;

    private String retrrenm;

    private String proccode;

    private String referenceNo;

    private Integer reversalNum;

    private String icoreTraxId;

    /**
     * 收款人账户类型：1-银行卡号,2-手机号
     */
    private Byte receiverAccountType;

    /**
     * 收款人手机号
     */
    private String receiverPhoneNumber;

    private Long receiverUid;

    //添加转账渠道来源
    private Byte transferSourceChannel;

    private Long transactionTime;

    private String externalTraxId;

    private String languageId;

    public Long getTransferId() {
        return transferId;
    }

    public void setTransferId(Long transferId) {
        this.transferId = transferId;
    }

    public Long getUid() {
        return uid;
    }

    public void setUid(Long uid) {
        this.uid = uid;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public void setReceiverName(String receiverName) {
        this.receiverName = receiverName;
    }

    public String getReceiverAccount() {
        return receiverAccount;
    }

    public void setReceiverAccount(String receiverAccount) {
        this.receiverAccount = receiverAccount;
    }

    public String getReceiverBankCode() {
        return receiverBankCode;
    }

    public void setReceiverBankCode(String receiverBankCode) {
        this.receiverBankCode = receiverBankCode;
    }

    public String getReceiverBankName() {
        return receiverBankName;
    }

    public void setReceiverBankName(String receiverBankName) {
        this.receiverBankName = receiverBankName;
    }

    public Byte getTransferType() {
        return transferType;
    }

    public void setTransferType(Byte transferType) {
        this.transferType = transferType;
    }

    public BigDecimal getTransferAmount() {
        return transferAmount;
    }

    public void setTransferAmount(BigDecimal transferAmount) {
        this.transferAmount = transferAmount;
    }

    public BigDecimal getProcessingFee() {
        return processingFee;
    }

    public void setProcessingFee(BigDecimal processingFee) {
        this.processingFee = processingFee;
    }

    public BigDecimal getTransferAfterBalance() {
        return transferAfterBalance;
    }

    public void setTransferAfterBalance(BigDecimal transferAfterBalance) {
        this.transferAfterBalance = transferAfterBalance;
    }

    public String getSettlementAccount() {
        return settlementAccount;
    }

    public void setSettlementAccount(String settlementAccount) {
        this.settlementAccount = settlementAccount;
    }

    public String getSettlementType() {
        return settlementType;
    }

    public void setSettlementType(String settlementType) {
        this.settlementType = settlementType;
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

    public Byte getTraxStatus() {
        return traxStatus;
    }

    public void setTraxStatus(Byte traxStatus) {
        this.traxStatus = traxStatus;
    }

    public Byte getTraxIdSource() {
        return traxIdSource;
    }

    public void setTraxIdSource(Byte traxIdSource) {
        this.traxIdSource = traxIdSource;
    }

    public Long getTraxTime() {
        return traxTime;
    }

    public void setTraxTime(Long traxTime) {
        this.traxTime = traxTime;
    }

    public Integer getSyncNum() {
        return syncNum;
    }

    public void setSyncNum(Integer syncNum) {
        this.syncNum = syncNum;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public Integer getFirstSyncNum() {
        return firstSyncNum;
    }

    public void setFirstSyncNum(Integer firstSyncNum) {
        this.firstSyncNum = firstSyncNum;
    }

    public Integer getSteps() {
        return steps;
    }

    public void setSteps(Integer steps) {
        this.steps = steps;
    }

    public Byte getCancelledTransfer() {
        return cancelledTransfer;
    }

    public void setCancelledTransfer(Byte cancelledTransfer) {
        this.cancelledTransfer = cancelledTransfer;
    }

    public String getChnldate() {
        return chnldate;
    }

    public void setChnldate(String chnldate) {
        this.chnldate = chnldate;
    }

    public String getChnlsqno() {
        return chnlsqno;
    }

    public void setChnlsqno(String chnlsqno) {
        this.chnlsqno = chnlsqno;
    }

    public Long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Long createTime) {
        this.createTime = createTime;
    }

    public Long getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Long updateTime) {
        this.updateTime = updateTime;
    }

    public String getRetrrenm() {
        return retrrenm;
    }

    public void setRetrrenm(String retrrenm) {
        this.retrrenm = retrrenm;
    }

    public String getProccode() {
        return proccode;
    }

    public void setProccode(String proccode) {
        this.proccode = proccode;
    }

    public String getReferenceNo() {
        return referenceNo;
    }

    public void setReferenceNo(String referenceNo) {
        this.referenceNo = referenceNo;
    }

    public Integer getReversalNum() {
        return reversalNum;
    }

    public void setReversalNum(Integer reversalNum) {
        this.reversalNum = reversalNum;
    }

    public String getIcoreTraxId() {
        return icoreTraxId;
    }

    public void setIcoreTraxId(String icoreTraxId) {
        this.icoreTraxId = icoreTraxId;
    }

    public Byte getReceiverAccountType() {
        return receiverAccountType;
    }

    public void setReceiverAccountType(Byte receiverAccountType) {
        this.receiverAccountType = receiverAccountType;
    }

    public String getReceiverPhoneNumber() {
        return receiverPhoneNumber;
    }

    public void setReceiverPhoneNumber(String receiverPhoneNumber) {
        this.receiverPhoneNumber = receiverPhoneNumber;
    }

    public Long getReceiverUid() {
        return receiverUid;
    }

    public void setReceiverUid(Long receiverUid) {
        this.receiverUid = receiverUid;
    }

    public Byte getTransferSourceChannel() {
        return transferSourceChannel;
    }

    public void setTransferSourceChannel(Byte transferSourceChannel) {
        this.transferSourceChannel = transferSourceChannel;
    }

    public Long getTransactionTime() {
        return transactionTime;
    }

    public void setTransactionTime(Long transactionTime) {
        this.transactionTime = transactionTime;
    }

    public String getExternalTraxId() {
        return externalTraxId;
    }

    public void setExternalTraxId(String externalTraxId) {
        this.externalTraxId = externalTraxId;
    }

    public String getLanguageId() {
        return languageId;
    }

    public void setLanguageId(String languageId) {
        this.languageId = languageId;
    }

    @Override
    public String toString() {
        return "InnerBankTransferSuccessMessage{" +
                "transferId=" + transferId +
                ", uid=" + uid +
                ", receiverName='" + receiverName + '\'' +
                ", receiverAccount='" + receiverAccount + '\'' +
                ", receiverBankCode='" + receiverBankCode + '\'' +
                ", receiverBankName='" + receiverBankName + '\'' +
                ", transferType=" + transferType +
                ", transferAmount=" + transferAmount +
                ", processingFee=" + processingFee +
                ", transferAfterBalance=" + transferAfterBalance +
                ", settlementAccount='" + settlementAccount + '\'' +
                ", settlementType='" + settlementType + '\'' +
                ", notes='" + notes + '\'' +
                ", traxId='" + traxId + '\'' +
                ", traxStatus=" + traxStatus +
                ", traxIdSource=" + traxIdSource +
                ", traxTime=" + traxTime +
                ", syncNum=" + syncNum +
                ", msg='" + msg + '\'' +
                ", errorCode='" + errorCode + '\'' +
                ", firstSyncNum=" + firstSyncNum +
                ", steps=" + steps +
                ", cancelledTransfer=" + cancelledTransfer +
                ", chnldate='" + chnldate + '\'' +
                ", chnlsqno='" + chnlsqno + '\'' +
                ", createTime=" + createTime +
                ", updateTime=" + updateTime +
                ", retrrenm='" + retrrenm + '\'' +
                ", proccode='" + proccode + '\'' +
                ", referenceNo='" + referenceNo + '\'' +
                ", reversalNum=" + reversalNum +
                ", icoreTraxId='" + icoreTraxId + '\'' +
                ", receiverAccountType=" + receiverAccountType +
                ", receiverPhoneNumber='" + receiverPhoneNumber + '\'' +
                ", receiverUid=" + receiverUid +
                ", transferSourceChannel=" + transferSourceChannel +
                ", transactionTime=" + transactionTime +
                ", externalTraxId='" + externalTraxId + '\'' +
                ", languageId='" + languageId + '\'' +
                '}';
    }
}

