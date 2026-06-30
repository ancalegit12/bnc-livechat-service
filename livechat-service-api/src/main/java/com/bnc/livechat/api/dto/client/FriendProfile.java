package com.bnc.livechat.api.dto.client;

import java.io.Serializable;

/**
 * @description: 好友个人资料
 * @author: zouxy@akulaku.com
 */
public class FriendProfile implements Serializable {
    /**
     * 好友uid
     */
    private Long uid;
    /**
     * 好友名称
     */
    private String nickname;
    /**
     * 好友头像
     */
    private String avatar;

    /**
     * 好友备注
     */
    private String remark;

    public Long getUid() {
        return uid;
    }

    public void setUid(Long uid) {
        this.uid = uid;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    @Override
    public String toString() {
        return "FriendProfile{" +
                "uid=" + uid +
                ", nickname='" + nickname + '\'' +
                ", avatar='" + avatar + '\'' +
                ", remark='" + remark + '\'' +
                '}';
    }
}
