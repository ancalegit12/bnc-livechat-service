package com.bnc.livechat.api.dto;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.io.Serializable;

/**
 * @author huangying
 * @date 2021/6/14
 */
public class SearchContactsReq implements Serializable {

    private static final long serialVersionUID = -4340529138912484634L;
    /**
     * 搜索内容，可能是手机号，可能是用户姓名
     */
    private String searchContent;
    /**
     * 默认当前页数
     */
    private Integer currentPage = 1;
    /**
     * 默认页数大小
     */
    private Integer pageSize = 20;

    /**
     * 收款账户类型：1-银行卡号，2-手机号
     * 已废弃不用
     */
    @Deprecated
    private Byte receiverAccountType;

    public String getSearchContent() {
        return searchContent;
    }

    public void setSearchContent(String searchContent) {
        this.searchContent = searchContent;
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

    public Byte getReceiverAccountType() {
        return receiverAccountType;
    }

    public void setReceiverAccountType(Byte receiverAccountType) {
        this.receiverAccountType = receiverAccountType;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this, ToStringStyle.SHORT_PREFIX_STYLE);
    }
}
