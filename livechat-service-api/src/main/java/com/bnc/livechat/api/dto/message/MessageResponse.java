package com.bnc.livechat.api.dto.message;

import com.bnc.livechat.api.dto.MembershipDetail;

import java.io.Serializable;

public class MessageResponse implements Serializable {

    private static final long serialVersionUID = 211278344808619613L;

    /**
     * 消息唯一ID
     */
    private String id;

    /**
     * 群聊是群id(groupId)
     */
    private String groupId;

    /**
     * 群聊是群名称
     */
    private String groupName;

    /**
     * 消息发送方账号(对应fromAccount)
     */
    private String chatUserAccount;

    /**
     * 消息发送方的bncAccount
     */
    private String chatBncAccount;

    /**
     * 消息发送方用户名称
     */
    private String chatName;
    /**
     * 消息发送方的好友备注
     * 如双方为好友，则取好友备注；
     * 如双方非好友，此值为空；
     */
    private String chatRemark;
    /**
     * 消息发送方手机号
     */
    private String chatPhoneNumber;

    /**
     * 消息接收人的IM Account账号
     * 即当前操作人
     */
    private String toUserAccount;

    /**
     * 消息发送方用户头像
     */
    private String userIcon;

    /**
     * 会话类型 type 参数传入
     */
    private Integer conversationType;

    /**
     * 消息类型 type 参数传入
     */
    private Integer bncType;

    /**
     * 消息内容(包括mstType)
     */
    private String msg;

    /**
     * 会员信息，以消息发送方为维度查询
     */
    private MembershipDetail membership;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public String getChatUserAccount() {
        return chatUserAccount;
    }

    public void setChatUserAccount(String chatUserAccount) {
        this.chatUserAccount = chatUserAccount;
    }

    public String getChatBncAccount() {
        return chatBncAccount;
    }

    public void setChatBncAccount(String chatBncAccount) {
        this.chatBncAccount = chatBncAccount;
    }

    public String getChatName() {
        return chatName;
    }

    public void setChatName(String chatName) {
        this.chatName = chatName;
    }

    public String getChatPhoneNumber() {
        return chatPhoneNumber;
    }

    public void setChatPhoneNumber(String chatPhoneNumber) {
        this.chatPhoneNumber = chatPhoneNumber;
    }

    public String getUserIcon() {
        return userIcon;
    }

    public void setUserIcon(String userIcon) {
        this.userIcon = userIcon;
    }

    public Integer getConversationType() {
        return conversationType;
    }

    public void setConversationType(Integer conversationType) {
        this.conversationType = conversationType;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public MembershipDetail getMembership() {
        return membership;
    }

    public void setMembership(MembershipDetail membership) {
        this.membership = membership;
    }

    public String getChatRemark() {
        return chatRemark;
    }

    public void setChatRemark(String chatRemark) {
        this.chatRemark = chatRemark;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public Integer getBncType() {
        return bncType;
    }

    public void setBncType(Integer bncType) {
        this.bncType = bncType;
    }

    public String getToUserAccount() {
        return toUserAccount;
    }

    public void setToUserAccount(String toUserAccount) {
        this.toUserAccount = toUserAccount;
    }

    @Override
    public String toString() {
        return "MessageResponse{" +
                "id='" + id + '\'' +
                ", groupId='" + groupId + '\'' +
                ", groupName='" + groupName + '\'' +
                ", chatUserAccount='" + chatUserAccount + '\'' +
                ", chatBncAccount='" + chatBncAccount + '\'' +
                ", chatName='" + chatName + '\'' +
                ", chatRemark='" + chatRemark + '\'' +
                ", chatPhoneNumber='" + chatPhoneNumber + '\'' +
                ", toUserAccount='" + toUserAccount + '\'' +
                ", userIcon='" + userIcon + '\'' +
                ", conversationType=" + conversationType +
                ", bncType=" + bncType +
                ", msg='" + msg + '\'' +
                ", membership=" + membership +
                '}';
    }
}
