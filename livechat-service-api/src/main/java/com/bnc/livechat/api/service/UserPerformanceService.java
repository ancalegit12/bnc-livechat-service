package com.bnc.livechat.api.service;

import com.akulaku.platform.components.base.util.domain.ALResponse;
import com.bnc.livechat.api.dto.RecognitionReq;
import com.bnc.livechat.api.dto.RecognitionResp;
import com.bnc.livechat.api.dto.UserProfileResp;
import com.bnc.livechat.api.dto.UserSearchResp;

import java.util.List;


/**
 * 用户DB性能测试服务类
 * 只作性能指标测试使用，不用于生产
 **/
public interface UserPerformanceService {

    /**
     * 根据主键uid获取数据库记录
     */
    ALResponse<?> getUserInfo(Long uid);

    /**
     * 根据索引字段phoneNumber获取数据库记录
     */
    ALResponse<?> getUserByPhoneNumber(String phoneNumber);

    /**
     * 根据主键uid批量获取用户资料
     */
    ALResponse<List<?>> getUserProfiles(List<Long> uidList);

    /**
     * 模糊搜索用户名
     */
    ALResponse<?> wildcardUser(String userAccount);
}
