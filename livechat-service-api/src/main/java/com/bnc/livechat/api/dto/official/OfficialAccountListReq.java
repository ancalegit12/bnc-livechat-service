package com.bnc.livechat.api.dto.official;

import java.io.Serializable;

/**
 * @program:
 * @description:
 * @author: jiangyg
 * @create: 2022/4/1411:42
 */
public class OfficialAccountListReq implements Serializable {
    private static final long serialVersionUID = -6738293556734506612L;

    /**
     * 已订阅
     */
    public final static Integer SUBSCRIBED = 1;
    /**
     * 未订阅
     */
    public final static Integer NOT_SUBSCRIBE = 2;
    /**
     * 全部
     */
    public final static Integer ALL = 0;

    /**
     * 聊天页面
     */
    public final static Integer POSITION_CHAT_PAGE = 1;
    /**
     * 联系人页面
     */
    public final static Integer POSITION_CONCAT_PAGE = 2;

    private Integer currentPage = 1;

    private Integer pageSize = 10;

    private Integer subscribed = 1;

    /**
     * 接口查询的位置，  1 聊天页面  2 联系人页面
     */
    private Integer position = 1;

    private Long uid;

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

    public Integer getSubscribed() {
        return subscribed;
    }

    public void setSubscribed(Integer subscribed) {
        this.subscribed = subscribed;
    }

    public Long getUid() {
        return uid;
    }

    public void setUid(Long uid) {
        this.uid = uid;
    }

    public Integer getPosition() {
        return position;
    }

    public void setPosition(Integer position) {
        this.position = position;
    }
}
