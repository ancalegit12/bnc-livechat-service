package com.bnc.livechat.api.dto.group;


import java.io.Serializable;

/**
 * @program: livechat-service
 * @description: 创建群组请求
 * @author: Huang Ying
 * @create: 2021-11-01 15:18
 **/
public class GroupSearchReq implements Serializable {

    /**
     * 群名称、简介的搜索内容
     *
     * @TODO 一期不实现搜索功能，但接口先定义
     */
    private String searchContent;

    /**
     * 群类型ID
     */
    private Integer groupTopic;

    /**
     * 分页偏移量
     */
    private Integer offset = 0;
    /**
     * 分页大小
     */
    private Integer count = 20;

    public String getSearchContent() {
        return searchContent;
    }

    public void setSearchContent(String searchContent) {
        this.searchContent = searchContent;
    }

    public Integer getGroupTopic() {
        return groupTopic;
    }

    public void setGroupTopic(Integer groupTopic) {
        this.groupTopic = groupTopic;
    }

    public Integer getOffset() {
        return offset;
    }

    public void setOffset(Integer offset) {
        this.offset = offset;
    }

    public Integer getCount() {
        return count;
    }

    public void setCount(Integer count) {
        this.count = count;
    }
}
