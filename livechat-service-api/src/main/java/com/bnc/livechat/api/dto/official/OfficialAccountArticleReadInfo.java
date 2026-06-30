package com.bnc.livechat.api.dto.official;

import java.io.Serializable;

/**
 * @program:
 * @description:
 * @author: jiangyg
 * @create: 2022/3/1817:45
 */
public class OfficialAccountArticleReadInfo implements Serializable {

    private static final long serialVersionUID = -262838347761044174L;

    /**
     * 阅读量
     */
    private String readNumber;

    /**
     * 文章创建时间
     */
    private String createTime;

    /**
     * 文章所属的公众号
     */
    private Long officialAccountId;

    /**
     * 文章标题（后管的标题）
     */
    private String  title;

    public String getReadNumber() {
        return readNumber;
    }

    public void setReadNumber(String readNumber) {
        this.readNumber = readNumber;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public Long getOfficialAccountId() {
        return officialAccountId;
    }

    public void setOfficialAccountId(Long officialAccountId) {
        this.officialAccountId = officialAccountId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}
