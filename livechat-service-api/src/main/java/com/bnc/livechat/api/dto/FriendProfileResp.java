package com.bnc.livechat.api.dto;

import java.io.Serializable;

public class FriendProfileResp implements Serializable {
    private Long friendUid;
    private String name;
    private String nickName;
    private String bncAccount;
    private String maskedAccountName;
    private String avatar;
    private String phoneNumber;
    private String maskPhoneNumber;
    private String countryCode;
    private Byte blockStatus;
    private Boolean bncUser;
    private Boolean addedFriend;
    private String remark;
    private Integer relationshipType;
    private MembershipDetail membership;
    private String timAccount;

    public Long getFriendUid() {
        return friendUid;
    }

    public void setFriendUid(Long friendUid) {
        this.friendUid = friendUid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getNickName() {
        return nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }

    public String getBncAccount() {
        return bncAccount;
    }

    public void setBncAccount(String bncAccount) {
        this.bncAccount = bncAccount;
    }

    public String getMaskedAccountName() {
        return maskedAccountName;
    }

    public void setMaskedAccountName(String maskedAccountName) {
        this.maskedAccountName = maskedAccountName;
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

    public String getCountryCode() {
        return countryCode;
    }

    public void setCountryCode(String countryCode) {
        this.countryCode = countryCode;
    }

    public Byte getBlockStatus() {
        return blockStatus;
    }

    public void setBlockStatus(Byte blockStatus) {
        this.blockStatus = blockStatus;
    }

    public Boolean getBncUser() {
        return bncUser;
    }

    public void setBncUser(Boolean bncUser) {
        this.bncUser = bncUser;
    }

    public Boolean getAddedFriend() {
        return addedFriend;
    }

    public void setAddedFriend(Boolean addedFriend) {
        this.addedFriend = addedFriend;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Integer getRelationshipType() {
        return relationshipType;
    }

    public void setRelationshipType(Integer relationshipType) {
        this.relationshipType = relationshipType;
    }

    public MembershipDetail getMembership() {
        return membership;
    }

    public void setMembership(MembershipDetail membership) {
        this.membership = membership;
    }

    public String getTimAccount() {
        return timAccount;
    }

    public void setTimAccount(String timAccount) {
        this.timAccount = timAccount;
    }

    @Override
    public String toString() {
        return "FriendProfileResp{" +
                "friendUid=" + friendUid +
                ", name='" + name + '\'' +
                ", nickName='" + nickName + '\'' +
                ", maskedAccountName='" + maskedAccountName + '\'' +
                ", avatar='" + avatar + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", maskPhoneNumber='" + maskPhoneNumber + '\'' +
                ", countryCode='" + countryCode + '\'' +
                ", blockStatus=" + blockStatus +
                ", bncUser=" + bncUser +
                ", addedFriend=" + addedFriend +
                ", remark='" + remark + '\'' +
                ", relationshipType=" + relationshipType +
                ", membership=" + membership +
                ", timAccount='" + timAccount + '\'' +
                '}';
    }
}
