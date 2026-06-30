package com.bnc.livechat.api.dto.group;

import com.bnc.livechat.api.dto.MembershipDetail;

import java.io.Serializable;

import static com.bnc.livechat.api.constant.FieldConstants.DEFAULT_COUNTRY_CODE;

/**
 * @author huangying1
 */
public class GroupMemberProfile implements Serializable {
    private Long uid;
    private Long friendUid;
    private String role;
    private String avatar;
    private String bncAccount;
    private String nickName;
    private String remark;
    private String name;
    private String maskedAccountName;
    private String maskPhoneNumber;
    private String countryCode = DEFAULT_COUNTRY_CODE;
    private Byte blockStatus;
    private Boolean bncUser;
    private Boolean addedFriend;
    private MembershipDetail membership;

    private String timAccount;
    public Long getUid() {
        return uid;
    }

    public void setUid(Long uid) {
        this.uid = uid;
    }

    public Long getFriendUid() {
        return friendUid;
    }

    public void setFriendUid(Long friendUid) {
        this.friendUid = friendUid;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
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

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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
        return "GroupMemberProfile{" +
                "uid=" + uid +
                ", role='" + role + '\'' +
                ", avatar='" + avatar + '\'' +
                ", bncAccount='" + bncAccount + '\'' +
                ", nickName='" + nickName + '\'' +
                ", remark='" + remark + '\'' +
                ", name='" + name + '\'' +
                ", maskedAccountName='" + maskedAccountName + '\'' +
                ", blockStatus=" + blockStatus +
                ", bncUser=" + bncUser +
                ", addedFriend=" + addedFriend +
                '}';
    }
}
