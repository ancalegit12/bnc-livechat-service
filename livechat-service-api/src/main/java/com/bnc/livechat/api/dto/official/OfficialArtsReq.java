package com.bnc.livechat.api.dto.official;

import java.io.Serializable;

/**
 * @program:
 * @description:
 * @author: jiangyg
 * @create: 2022/4/1310:23
 */
public class OfficialArtsReq implements Serializable {
    private static final long serialVersionUID = 2551346360106752975L;

    private Integer currentPage = 1;

    private Integer pageSize = 10;

    /**
     * 1 首页资讯流  2 定存信息
     */
    private Integer type = 1;

    private Long officialAccountId;

    public Integer getCurrentPage() {
        return currentPage;
    }

    public void setCurrentPage(Integer currentPage) {
        this.currentPage = currentPage;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    public Long getOfficialAccountId() {
        return officialAccountId;
    }

    public void setOfficialAccountId(Long officialAccountId) {
        this.officialAccountId = officialAccountId;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }
}
