package com.bnc.livechat.api.dto.official;

import java.io.Serializable;

/**
 * @program:
 * @description:
 * @author: jiangyg
 * @create: 2022/3/2216:20
 */
public class ShareArticleResp implements Serializable {
    private static final long serialVersionUID = -3162524541544228363L;

    private String title;
    private String content;
    private String img;
    private String bottomImg;
    private String bottomContent;
    private String url;
    private String middleWebUrl;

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
}
