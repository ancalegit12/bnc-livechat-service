package com.bnc.livechat.api.dto.share;

import java.io.Serializable;

/**
 * @author jiangxw
 * @date 2022/7/15 15:20
 */
public class ShareInfoResp implements Serializable {

    private static final long serialVersionUID = 1L;

    private String title;
    private String content;
    private String img;
    private String icon;
    private String url;
    private String middleWebUrl;
    private String bottomImg;
    private String bottomContent;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getImg() {
        return img;
    }

    public void setImg(String img) {
        this.img = img;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getMiddleWebUrl() {
        return middleWebUrl;
    }

    public void setMiddleWebUrl(String middleWebUrl) {
        this.middleWebUrl = middleWebUrl;
    }

    public String getBottomImg() {
        return bottomImg;
    }

    public void setBottomImg(String bottomImg) {
        this.bottomImg = bottomImg;
    }

    public String getBottomContent() {
        return bottomContent;
    }

    public void setBottomContent(String bottomContent) {
        this.bottomContent = bottomContent;
    }
}
