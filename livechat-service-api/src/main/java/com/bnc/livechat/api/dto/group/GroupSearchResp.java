package com.bnc.livechat.api.dto.group;

import java.io.Serializable;
import java.util.List;

/**
 * @program: livechat-service
 * @description: 群组查询
 * @author: Huang Ying
 **/
public class GroupSearchResp implements Serializable {

    /**
     * 群头像地址
     */
    private String groupIcon;
    /**
     * 群组ID
     */
    private String groupId;
    /**
     * 群聊名称
     */
    private String groupName;
    /**
     * 群当前总人数，更新允许延迟
     */
    private Integer memberTotal;
    /**
     * 群聊主题，返回给前端时会还原成文本，是否为活跃群，0否，1是，后台根据活跃度计算生成boolean值
     */
    private List<String> groupTag;
    /**
     * 群组简介
     */
    private String introduction;
    /**
     * 是否为群成员，0否，1是
     */
    private Boolean isMember;
    /**
     * 是否满员，0否，1是
     */
    private Boolean isFull;

    public String getGroupIcon() {
        return groupIcon;
    }

    public void setGroupIcon(String groupIcon) {
        this.groupIcon = groupIcon;
    }

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public Integer getMemberTotal() {
        return memberTotal;
    }

    public void setMemberTotal(Integer memberTotal) {
        this.memberTotal = memberTotal;
    }

    public List<String> getGroupTag() {
        return groupTag;
    }

    public void setGroupTag(List<String> groupTag) {
        this.groupTag = groupTag;
    }

    public String getIntroduction() {
        return introduction;
    }

    public void setIntroduction(String introduction) {
        this.introduction = introduction;
    }

    public Boolean getMember() {
        return isMember;
    }

    public void setMember(Boolean member) {
        isMember = member;
    }

    public Boolean getFull() {
        return isFull;
    }

    public void setFull(Boolean full) {
        isFull = full;
    }
}
