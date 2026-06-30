package com.bnc.livechat.api.dto;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

public class UserSearchReq implements Serializable {
    /**
     * 可以填写手机号、昵称、bncAccount，作精准匹配，
     * 注意这里的填写手机号不会清洗+62/62/0
     */
    @NotNull
    private String searchContent;

    public String getSearchContent() {
        return searchContent;
    }

    public void setSearchContent(String searchContent) {
        this.searchContent = searchContent;
    }
}
