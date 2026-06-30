package com.bnc.livechat.api.dto;

import java.io.Serializable;
import java.util.List;

public class FriendsInDialogProfileReq implements Serializable {
    private Long uid;
    private List<String> accounts;

    public Long getUid() {
        return uid;
    }

    public void setUid(Long uid) {
        this.uid = uid;
    }

    public List<String> getAccounts() {
        return accounts;
    }

    public void setAccounts(List<String> accounts) {
        this.accounts = accounts;
    }

    @Override
    public String toString() {
        return "FriendsInDialogProfileReq{" +
                "uid=" + uid +
                ", accounts=" + accounts +
                '}';
    }
}
