package com.bnc.livechat.api.dto.group;


import java.io.Serializable;
import java.util.List;

/**
 * @description: 群组数据
 * @author: zouxy@akulaku.com
 * @date: 2021/10/29
 */
public class GroupInfo implements Serializable {

    private String id;
    private Long owner;
    private String name;
    private Byte type;
    private String topic;
    private String introduction;
    private String avatar;
    private String version;
    private Integer total;
    private Integer maxMemberNum;
    private String role;
    private  List<GroupMemberProfile> members;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Long getOwner() {
        return owner;
    }

    public void setOwner(Long owner) {
        this.owner = owner;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Byte getType() {
        return type;
    }

    public void setType(Byte type) {
        this.type = type;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public String getIntroduction() {
        return introduction;
    }

    public void setIntroduction(String introduction) {
        this.introduction = introduction;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public Integer getTotal() {
        return total;
    }

    public void setTotal(Integer total) {
        this.total = total;
    }

    public Integer getMaxMemberNum() {
        return maxMemberNum;
    }

    public void setMaxMemberNum(Integer maxMemberNum) {
        this.maxMemberNum = maxMemberNum;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public List<GroupMemberProfile> getMembers() {
        return members;
    }

    public void setMembers(List<GroupMemberProfile> members) {
        this.members = members;
    }

    @Override
    public String toString() {
        return "GroupInfo{" +
                "id='" + id + '\'' +
                ", owner=" + owner +
                ", name='" + name + '\'' +
                ", type=" + type +
                ", topic='" + topic + '\'' +
                ", introduction='" + introduction + '\'' +
                ", avatar='" + avatar + '\'' +
                ", version='" + version + '\'' +
                ", total=" + total +
                ", maxMemberNum=" + maxMemberNum +
                ", role='" + role + '\'' +
                ", members=" + members +
                '}';
    }
}
