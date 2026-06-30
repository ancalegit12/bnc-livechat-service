package com.bnc.livechat.api.dto.group;

import java.io.Serializable;
import java.util.List;

public class GroupMemberListResp implements Serializable {
    private Integer currentPage;
    private Integer pageSize;
    private Long total;
    private boolean hasMore;
    private List<GroupMemberProfile> list;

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

    public Long getTotal() {
        return total;
    }

    public void setTotal(Long total) {
        this.total = total;
    }

    public boolean isHasMore() {
        return hasMore;
    }

    public void setHasMore(boolean hasMore) {
        this.hasMore = hasMore;
    }

    public List<GroupMemberProfile> getList() {
        return list;
    }

    public void setList(List<GroupMemberProfile> list) {
        this.list = list;
    }
}
