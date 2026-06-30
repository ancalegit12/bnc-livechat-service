package com.bnc.livechat.api.dto.client;

import java.io.Serializable;

public class DialogData implements Serializable {
    /**
     * 用户uid
     */
    private Long fromUserId;
    /**
     * 好友uid
     */
    private Long toUserId;
    /**
     * 用户名称
     */
    private String fromUserNickname;
    /**
     * 用户头像
     */
    private String fromUserAvatar;
    /**
     * 好友名称
     */
    private String toUserNickname;
    /**
     * 好友头像
     */
    private String toUserAvatar;

    /**
     * 加号菜单
     * JSON 字符串透传给客户端
     */
    private String menu;

    /**
     * 透传业务数据
     */
    @Deprecated
    private String transparent;

    /**
     * 由于接口迁移，transparent的数据放到payload中
     * 便于业务扩展
     * @since livechat v2.0
     */
    private Payload payload;

    public Long getFromUserId() {
        return fromUserId;
    }

    public void setFromUserId(Long fromUserId) {
        this.fromUserId = fromUserId;
    }

    public Long getToUserId() {
        return toUserId;
    }

    public void setToUserId(Long toUserId) {
        this.toUserId = toUserId;
    }

    public String getFromUserNickname() {
        return fromUserNickname;
    }

    public void setFromUserNickname(String fromUserNickname) {
        this.fromUserNickname = fromUserNickname;
    }

    public String getFromUserAvatar() {
        return fromUserAvatar;
    }

    public void setFromUserAvatar(String fromUserAvatar) {
        this.fromUserAvatar = fromUserAvatar;
    }

    public String getToUserNickname() {
        return toUserNickname;
    }

    public void setToUserNickname(String toUserNickname) {
        this.toUserNickname = toUserNickname;
    }

    public String getToUserAvatar() {
        return toUserAvatar;
    }

    public void setToUserAvatar(String toUserAvatar) {
        this.toUserAvatar = toUserAvatar;
    }

    public String getMenu() {
        return menu;
    }

    public void setMenu(String menu) {
        this.menu = menu;
    }

    public String getTransparent() {
        return transparent;
    }

    public void setTransparent(String transparent) {
        this.transparent = transparent;
    }

    public Payload getPayload() {
        return payload;
    }

    public void setPayload(Payload payload) {
        this.payload = payload;
    }

    @Override
    public String toString() {
        return "DialogData{" +
                "fromUserId=" + fromUserId +
                ", toUserId=" + toUserId +
                ", fromUserNickname='" + fromUserNickname + '\'' +
                ", fromUserAvatar='" + fromUserAvatar + '\'' +
                ", toUserNickname='" + toUserNickname + '\'' +
                ", toUserAvatar='" + toUserAvatar + '\'' +
                ", menu='" + menu + '\'' +
                ", transparent='" + transparent + '\'' +
                '}';
    }
}
