package com.bnc.livechat.api.dto.official;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * @program:
 * @description:
 * @author: jiangyg
 * @create: 2022/4/1411:27
 */
public class OfficialAccountArtListReq implements Serializable {
    private static final long serialVersionUID = 8663403642517819315L;

    private Integer currentPage;

    private Integer pageSize;

    @NotBlank(message = "officialId can't not blank")
    private String officialId;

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

    public String getOfficialId() {
        return officialId;
    }

    public void setOfficialId(String officialId) {
        this.officialId = officialId;
    }
}
