package com.bnc.livechat.api.dto;

import java.io.Serializable;

public class FriendProfileReq implements Serializable {
    private Long uid;
    private String phoneNumber;
    private String bncAccount;
    /**
     * 可以填写手机号、昵称、bncAccount，作精准匹配，
     * 注意这里的填写手机号不会清洗+62/62/0
     */
    private String searchContent;

    public Long getUid() {
        return uid;
    }

    public void setUid(Long uid) {
        this.uid = uid;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getBncAccount() {
        return bncAccount;
    }

    public void setBncAccount(String bncAccount) {
        this.bncAccount = bncAccount;
    }

    public String getSearchContent() {
        return searchContent;
    }

    public void setSearchContent(String searchContent) {
        this.searchContent = searchContent;
    }

    @Override
    public String toString() {
        return "FriendProfileReq{" +
                "uid=" + uid +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", bncAccount='" + bncAccount + '\'' +
                ", searchContent='" + searchContent + '\'' +
                '}';
    }
}
