package com.bnc.livechat.api.dto.official;

import java.io.Serializable;

public class OfficialAccountResp implements Serializable {

    /**
     * 公众号ID
     */
    private Long officialAccountId;

    /**
     * 公众号Uid
     */
    private Long uid;

    /**
     * 公众号名称
     */
    private String name;

    /**
     * 公众号图标
     */
    private String icon;

    /**
     * 公众号简介英文
     */
    private String descEn;

    /**
     * 公众号简介印尼文
     */
    private String descIn;


    /**
     * 公众号类型 1 订阅号 2 服务号(消息盒子)
     */
    private Byte type;

    /**
     * 公众号标签
     */
    private String tag;

    /**
     * 是否默认关注公众号
     */
    private Boolean defaultSubscribed = false;

    public Long getOfficialAccountId() {
        return officialAccountId;
    }

    public void setOfficialAccountId(Long officialAccountId) {
        this.officialAccountId = officialAccountId;
    }

    public Long getUid() {
        return uid;
    }

    public void setUid(Long uid) {
        this.uid = uid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getDescEn() {
        return descEn;
    }

    public void setDescEn(String descEn) {
        this.descEn = descEn;
    }

    public String getDescIn() {
        return descIn;
    }

    public void setDescIn(String descIn) {
        this.descIn = descIn;
    }

    public Byte getType() {
        return type;
    }

    public void setType(Byte type) {
        this.type = type;
    }

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }

    public Boolean getDefaultSubscribed() {
        return defaultSubscribed;
    }

    public void setDefaultSubscribed(Boolean defaultSubscribed) {
        this.defaultSubscribed = defaultSubscribed;
    }
}
