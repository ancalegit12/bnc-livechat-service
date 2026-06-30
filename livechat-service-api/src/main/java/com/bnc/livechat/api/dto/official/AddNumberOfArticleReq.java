package com.bnc.livechat.api.dto.official;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @program:
 * @description:
 * @author: jiangyg
 * @create: 2022/3/1818:03
 */
public class AddNumberOfArticleReq implements Serializable {

    private static final long serialVersionUID = -3352793796666516264L;
    @NotNull
    private Long postId;

    public Long getPostId() {
        return postId;
    }

    public void setPostId(Long postId) {
        this.postId = postId;
    }
}
