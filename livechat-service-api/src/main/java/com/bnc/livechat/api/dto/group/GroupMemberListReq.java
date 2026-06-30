package com.bnc.livechat.api.dto.group;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

public class GroupMemberListReq implements Serializable {
    @NotNull
    private String groupId;
    private Long uid;
    private Integer currentPage = 1;
    private Integer pageSize = 20;

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public Long getUid() {
        return uid;
    }

    public void setUid(Long uid) {
        this.uid = uid;
    }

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
}
