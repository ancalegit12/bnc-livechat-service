package com.bnc.livechat.api.dto.client;


import java.io.Serializable;

public class DialogResp implements Serializable {
    private String conversationId;
    private UserInfoResponse user;
    private UserInfoResponse toUser;
    private String menu;
    private Integer conversationType;
    private Payload payload;

    public String getConversationId() {
        return conversationId;
    }

    public void setConversationId(String conversationId) {
        this.conversationId = conversationId;
    }

    public UserInfoResponse getUser() {
        return user;
    }

    public void setUser(UserInfoResponse user) {
        this.user = user;
    }

    public UserInfoResponse getToUser() {
        return toUser;
    }

    public void setToUser(UserInfoResponse toUser) {
        this.toUser = toUser;
    }

    public String getMenu() {
        return menu;
    }

    public void setMenu(String menu) {
        this.menu = menu;
    }

    public Integer getConversationType() {
        return conversationType;
    }

    public void setConversationType(Integer conversationType) {
        this.conversationType = conversationType;
    }

    public Payload getPayload() {
        return payload;
    }

    public void setPayload(Payload payload) {
        this.payload = payload;
    }

    @Override
    public String toString() {
        return "DialogResp{" +
                "conversationId='" + conversationId + '\'' +
                ", user=" + user +
                ", toUser=" + toUser +
                ", menu='" + menu + '\'' +
                ", conversationType=" + conversationType +
                ", payload=" + payload +
                '}';
    }
}
