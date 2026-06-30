package com.bnc.livechat.server.entity;

import lombok.Data;

import java.io.Serializable;

@Data
public class UserProfile implements Serializable {

    private Long uid;
    private String name;
    private String phoneNumber;
    private String avatar;
    private String ecifId;

}
