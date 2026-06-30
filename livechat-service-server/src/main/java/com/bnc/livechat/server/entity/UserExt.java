package com.bnc.livechat.server.entity;

import lombok.Data;

import java.io.Serializable;

@Data
public class UserExt implements Serializable {
    private Long id;
    private Long uid;
    private String userAccount;
    private String nickName;
    private Integer isDefaultNick;

}
