package com.bnc.livechat.api.dto.client;


import java.io.Serializable;

public class ChatPayload extends Payload implements Serializable {
    /**
     * 对方姓名掩码
     */
    private String toUserMaskedAccountName;
    /**
     * 对方是否是联系人
     */
    private Boolean addedFriend;
    /**
     * 封锁状态
     */
    private Byte blockStatus;
    /**
     * 对方是否开户
     */
    private Boolean toUserHasBncAccount;
    /**
     * 对方手机号
     */
    private String toUserPhoneNumber;

    public String getToUserMaskedAccountName() {
        return toUserMaskedAccountName;
    }

    public void setToUserMaskedAccountName(String toUserMaskedAccountName) {
        this.toUserMaskedAccountName = toUserMaskedAccountName;
    }

    public Boolean getAddedFriend() {
        return addedFriend;
    }

    public void setAddedFriend(Boolean addedFriend) {
        this.addedFriend = addedFriend;
    }

    public Byte getBlockStatus() {
        return blockStatus;
    }

    public void setBlockStatus(Byte blockStatus) {
        this.blockStatus = blockStatus;
    }

    public Boolean getToUserHasBncAccount() {
        return toUserHasBncAccount;
    }

    public void setToUserHasBncAccount(Boolean toUserHasBncAccount) {
        this.toUserHasBncAccount = toUserHasBncAccount;
    }

    public String getToUserPhoneNumber() {
        return toUserPhoneNumber;
    }

    public void setToUserPhoneNumber(String toUserPhoneNumber) {
        this.toUserPhoneNumber = toUserPhoneNumber;
    }

    @Override
    public String toString() {
        return "ChatPayload{" +
                "toUserMaskedAccountName='" + toUserMaskedAccountName + '\'' +
                ", addedFriend=" + addedFriend +
                ", blockStatus=" + blockStatus +
                ", toUserHasBncAccount=" + toUserHasBncAccount +
                ", toUserPhoneNumber='" + toUserPhoneNumber + '\'' +
                "} " + super.toString();
    }
}
