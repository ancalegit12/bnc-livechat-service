package com.bnc.livechat.server.mapper;

import com.bnc.livechat.server.entity.OfficialAccountPost;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 公众号推文DAO层
 */
public interface OfficialAccountPostMapper {

    /**
     * 查询
     */
    OfficialAccountPost query(@Param("id") Long id);

    /**
     * 查询List
     * @param officialAccountPost
     * @return
     */
    List<OfficialAccountPost> selectListBySelective(OfficialAccountPost officialAccountPost);

    /**
     * 根据发布时间排序
     * @param officialAccountPost
     * @return
     */
    List<OfficialAccountPost> selectListBySelectiveOrderByPostTime(OfficialAccountPost officialAccountPost);

    /**
     * 查询文章总数
     * @return
     */
    long selectCount();

    /**
     * 获取公众号最新一篇推文
     * @param officialAccountIds
     * @return
     */
    List<OfficialAccountPost> getLastPostByOfficialAccountIds(@Param("officialAccountIds") List<Long> officialAccountIds);
}
