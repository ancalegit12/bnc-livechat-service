package com.bnc.livechat.api.dto.official;

import java.io.Serializable;

/**
 * @program:
 * @description:
 * @author: jiangyg
 * @create: 2022/3/2216:38
 */
public class ShareArticleInfoReq implements Serializable {
    private static final long serialVersionUID = 4277128374625928014L;
    private Long postId;

    private String language;

    public Long getPostId() {
        return postId;
    }

    public void setPostId(Long postId) {
        this.postId = postId;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }
}
