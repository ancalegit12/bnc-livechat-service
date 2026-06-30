package com.bnc.livechat.api.dto.official;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @program:
 * @description:
 * @author: jiangyg
 * @create: 2022/3/1818:05
 */
public class GetArticleInfoReq implements Serializable {

    private static final long serialVersionUID = 1378480760093193620L;
    @NotNull
    private Long postId;

    private String languageId;

    public Long getPostId() {
        return postId;
    }

    public void setPostId(Long postId) {
        this.postId = postId;
    }

    public String getLanguageId() {
        return languageId;
    }

    public void setLanguageId(String languageId) {
        this.languageId = languageId;
    }
}
