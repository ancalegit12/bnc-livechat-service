package com.bnc.livechat.server.mapper;

import com.bnc.livechat.server.entity.UserExt;
import com.bnc.livechat.server.entity.UserProfile;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface UserPerformanceMapper {

    /**
     * 根据uid获取记录
     * @param uid
     * @return
     */
    UserProfile getUserProfileByUid(@Param("uid") Long uid);

    /**
     * 根据手机号获取记录
     * @param phoneNumber
     * @return
     */
    UserProfile getUserProfileByPhoneNumber(@Param("phoneNumber") String phoneNumber);

    /**
     * 根据uid集合批量获取记录
     * @param uidList
     * @return
     */
    List<UserProfile> getUserProfileByUidList(@Param("list") List<Long> uidList);

    /**
     * 模糊搜索
     * @param userAccount
     * @return
     */
    List<UserProfile> wildcardUser(@Param("userAccount") String userAccount);

}
