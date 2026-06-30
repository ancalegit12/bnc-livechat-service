package com.bnc.livechat.api.dto.group;

import java.io.Serializable;
import java.util.List;

public class AddPublicGroup implements Serializable {
    /**
     * 群id
     */
    private String id;
    /**
     * 群名称
     */
    private String name;
    /**
     * 群分类
     */
    private String topic;
    /**
     * 群头像
     */
    private String faceUrl;
    /**
     * 群简介
     */
    private String introduction;
    /**
     * 群主
     */
    private GroupMemberProfile owner;
    /**
     * 初始分数
     */
    private Integer score;
    /**
     * 群成员
     */
    private List<GroupMemberProfile> members;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public String getFaceUrl() {
        return faceUrl;
    }

    public void setFaceUrl(String faceUrl) {
        this.faceUrl = faceUrl;
    }

    public String getIntroduction() {
        return introduction;
    }

    public void setIntroduction(String introduction) {
        this.introduction = introduction;
    }

    public GroupMemberProfile getOwner() {
        return owner;
    }

    public void setOwner(GroupMemberProfile owner) {
        this.owner = owner;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public List<GroupMemberProfile> getMembers() {
        return members;
    }

    public void setMembers(List<GroupMemberProfile> members) {
        this.members = members;
    }

}
