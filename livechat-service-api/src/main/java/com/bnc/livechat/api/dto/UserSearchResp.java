package com.bnc.livechat.api.dto;

import java.io.Serializable;

public class UserSearchResp implements Serializable {
    /**
     * 用户IM账户，用于下一接口的精准查询条件
     */
    private String bncAccount;
    /**
     * 用户昵称
     */
    private String nickName;
    /**
     * 用户真实姓名的脱敏处理
     */
    private String maskedAccountName;
    /**
     * 用户手机号的脱敏处理
     */
    private String maskPhoneNumber;
    /**
     * 头像
     */
    private String avatar;
    /**
     * 是否为当前操作人
     */
    private Boolean currentUser;

    public String getBncAccount() {
        return bncAccount;
    }

    public void setBncAccount(String bncAccount) {
        this.bncAccount = bncAccount;
    }

    public String getNickName() {
        return nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }

    public String getMaskedAccountName() {
        return maskedAccountName;
    }

    public void setMaskedAccountName(String maskedAccountName) {
        this.maskedAccountName = maskedAccountName;
    }

    public String getMaskPhoneNumber() {
        return maskPhoneNumber;
    }

    public void setMaskPhoneNumber(String maskPhoneNumber) {
        this.maskPhoneNumber = maskPhoneNumber;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public Boolean getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(Boolean currentUser) {
        this.currentUser = currentUser;
    }

    @Override
    public String toString() {
        return "UserSearchResp{" +
                "bncAccount='" + bncAccount + '\'' +
                ", nickName='" + nickName + '\'' +
                ", maskedAccountName='" + maskedAccountName + '\'' +
                ", maskPhoneNumber='" + maskPhoneNumber + '\'' +
                ", avatar='" + avatar + '\'' +
                ", currentUser=" + currentUser +
                '}';
    }
}
