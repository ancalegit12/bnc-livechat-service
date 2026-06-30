package com.bnc.livechat.api.dto;

import java.io.Serializable;

/**
 * @program: livechat-service
 * @description: 好友联系人请求类
 * @author: Huang Ying
 * @create: 2021-07-19 14:46
 **/
public class FriendReq implements Serializable {

    /**
     * 对方手机号
     */
    private String oppositePhone = "";
    /**
     * 对方bncAccount
     */
    private String bncAccount = "";
    /**
     * 对方姓名备注
     */
    private String oppositeNameNotes;

    public String getOppositePhone() {
        return oppositePhone;
    }

    public void setOppositePhone(String oppositePhone) {
        this.oppositePhone = oppositePhone;
    }

    public String getOppositeNameNotes() {
        return oppositeNameNotes;
    }

    public void setOppositeNameNotes(String oppositeNameNotes) {
        this.oppositeNameNotes = oppositeNameNotes;
    }

    public String getBncAccount() {
        return bncAccount;
    }

    public void setBncAccount(String bncAccount) {
        this.bncAccount = bncAccount;
    }

    @Override
    public String toString() {
        return "FriendReq{" +
                "oppositePhone='" + oppositePhone + '\'' +
                ", bncAccount='" + bncAccount + '\'' +
                ", oppositeNameNotes='" + oppositeNameNotes + '\'' +
                '}';
    }
}
