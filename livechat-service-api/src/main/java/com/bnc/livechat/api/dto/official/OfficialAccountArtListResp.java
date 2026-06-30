package com.bnc.livechat.api.dto.official;

import java.io.Serializable;

/**
 * @program:
 * @description:
 * @author: jiangyg
 * @create: 2022/4/1411:28
 */
public class OfficialAccountArtListResp implements Serializable {

    private static final long serialVersionUID = 224156395811650174L;
    /**
     * title
     */
    private String title;
    /**
     * url
     */
    private String url;
    /**
     * icon
     */
    private String icon;
    /**
     * readNum
     */
    private String readNum;
    /**
     * postTime
     */
    private String postTime;
    /**
     * target
     */
    private String target;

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
}
