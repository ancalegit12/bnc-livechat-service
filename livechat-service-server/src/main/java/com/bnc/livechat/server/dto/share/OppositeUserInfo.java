package com.bnc.livechat.server.dto.share;

import java.io.Serializable;

/**
 * @author jiangxw
 * @date 2022/7/15 15:34
 */
public class OppositeUserInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    private String bncAccount;

    private String nickName;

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
}
