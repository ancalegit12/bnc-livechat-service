package com.bnc.livechat.api.dto;

import java.io.Serializable;
import java.util.Objects;

public class Contacts implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 业务ID，如果是历史转账联系人则是t_frequent_contacts表中的主键ID
     */
    private Long bizId;
    /**
     * 账号
     */
    private String account;
    /**
     * 账户名称
     */
    private String name;
    /**
     * 账户昵称
     */
    private String nickName;
    /**
     * 好友备注
     */
    private String friendNotes;
    /**
     * 账户头像
     */
    private String avatar;
    /**
     * 收款银行名称
     */
    private String receiverBankName;
    /**
     * 收款银行编号
     */
    private String receiverBankCode;
    /**
     * 是否是BNC用户：0-否，1-是
     */
    private Byte isBnc;
    /**
     * 账户类型：1-银行卡号,2-手机号
     */
    private Byte accountType;
    /**
     * uid
     */
    private Long uid;
    /**
     * bnc的用户账号
     */
    private String bncAccount;

    public Long getUid() {
        return uid;
    }

    public void setUid(Long uid) {
        this.uid = uid;
    }

    /**
     * 手机号国际前缀
     */
    private String countryCode = "+62";

    public Long getBizId() {
        return bizId;
    }

    public void setBizId(Long bizId) {
        this.bizId = bizId;
    }

    public String getAccount() {
        return account;
    }

    public void setAccount(String account) {
        this.account = account;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getReceiverBankName() {
        return receiverBankName;
    }

    public void setReceiverBankName(String receiverBankName) {
        this.receiverBankName = receiverBankName;
    }

    public String getReceiverBankCode() {
        return receiverBankCode;
    }

    public void setReceiverBankCode(String receiverBankCode) {
        this.receiverBankCode = receiverBankCode;
    }

    public Byte getIsBnc() {
        return isBnc;
    }

    public void setIsBnc(Byte isBnc) {
        this.isBnc = isBnc;
    }

    public Byte getAccountType() {
        return accountType;
    }

    public void setAccountType(Byte accountType) {
        this.accountType = accountType;
    }

    public String getNickName() {
        return nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public void setCountryCode(String countryCode) {
        this.countryCode = countryCode;
    }

    public String getFriendNotes() {
        return friendNotes;
    }

    public void setFriendNotes(String friendNotes) {
        this.friendNotes = friendNotes;
    }

    public String getBncAccount() {
        return bncAccount;
    }

    public void setBncAccount(String bncAccount) {
        this.bncAccount = bncAccount;
    }

    @Override
    public String toString() {
        return "Contacts{" +
                "account='" + account + '\'' +
                ", name='" + name + '\'' +
                ", receiverBankName='" + receiverBankName + '\'' +
                ", receiverBankCode='" + receiverBankCode + '\'' +
                ", isBnc=" + isBnc +
                ", accountType='" + accountType + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Contacts contacts = (Contacts) o;
        return account.equals(contacts.account) && accountType.equals(contacts.accountType);
    }

    @Override
    public int hashCode() {
        return Objects.hash(account, accountType);
    }
}
