package com.bnc.livechat.api.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.io.Serializable;

/**
 * @description: 用户个人资料
 * @author: zouxy@akulaku.com
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserProfileResp implements Serializable {
    private Long uid;
    private String name;
    private String avatar;
    private String phoneNumber;
    private String maskPhoneNumber;
    private String bncAccount;
    private String nickName;
    private Integer isDefaultNick;
    private String countryCode;
    private String remark;
    private MembershipDetail membership;
    private Boolean hasEcif = true;
    private Integer isDefaultAvatar;

    private String timAccount;

    public Long getUid() {
        return uid;
    }

    public void setUid(Long uid) {
        this.uid = uid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getMaskPhoneNumber() {
        return maskPhoneNumber;
    }

    public void setMaskPhoneNumber(String maskPhoneNumber) {
        this.maskPhoneNumber = maskPhoneNumber;
    }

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

    public Integer getIsDefaultNick() {
        return isDefaultNick;
    }

    public void setIsDefaultNick(Integer isDefaultNick) {
        this.isDefaultNick = isDefaultNick;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public void setCountryCode(String countryCode) {
        this.countryCode = countryCode;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public MembershipDetail getMembership() {
        return membership;
    }

    public void setMembership(MembershipDetail membership) {
        this.membership = membership;
    }

    public Boolean getHasEcif() {
        return hasEcif;
    }

    public void setHasEcif(Boolean hasEcif) {
        this.hasEcif = hasEcif;
    }

    public Integer getIsDefaultAvatar() {
        return isDefaultAvatar;
    }

    public void setIsDefaultAvatar(Integer isDefaultAvatar) {
        this.isDefaultAvatar = isDefaultAvatar;
    }

    public String getTimAccount() {
        return timAccount;
    }

    public void setTimAccount(String timAccount) {
        this.timAccount = timAccount;
    }

    @Override
    public String toString() {
        return "UserProfileResp{" +
                "uid=" + uid +
                ", name='" + name + '\'' +
                ", avatar='" + avatar + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", maskPhoneNumber='" + maskPhoneNumber + '\'' +
                ", bncAccount='" + bncAccount + '\'' +
                ", nickName='" + nickName + '\'' +
                ", isDefaultNick=" + isDefaultNick +
                ", countryCode='" + countryCode + '\'' +
                ", remark='" + remark + '\'' +
                ", membership=" + membership +
                ", hasEcif=" + hasEcif +
                ", isDefaultAvatar=" + isDefaultAvatar +
                ", timAccount='" + timAccount + '\'' +
                '}';
    }
}
