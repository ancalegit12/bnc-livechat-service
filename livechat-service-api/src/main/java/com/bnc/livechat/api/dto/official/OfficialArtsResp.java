package com.bnc.livechat.api.dto.official;

import java.io.Serializable;

/**
 * @program:
 * @description:
 * @author: jiangyg
 * @create: 2022/4/1310:25
 */
public class OfficialArtsResp implements Serializable {
    private static final long serialVersionUID = -4162217195449620953L;

    private String title;
    private String url;
    private String icon;
    private String readNum;
    private String postTime;
    private String target;
    private Long postTimestamp;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getReadNum() {
        return readNum;
    }

    public void setReadNum(String readNum) {
        this.readNum = readNum;
    }

    public String getPostTime() {
        return postTime;
    }

    public void setPostTime(String postTime) {
        this.postTime = postTime;
    }

    public String getTarget() {
        return target;
    }

    public void setTarget(String target) {
        this.target = target;
    }

    public Long getPostTimestamp() {
        return postTimestamp;
    }

    public void setPostTimestamp(Long postTimestamp) {
        this.postTimestamp = postTimestamp;
    }
}
