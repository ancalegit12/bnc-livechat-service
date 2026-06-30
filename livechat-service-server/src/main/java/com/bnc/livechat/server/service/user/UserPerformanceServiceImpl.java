package com.bnc.livechat.server.service.user;


import com.akulaku.platform.components.base.util.domain.ALResponse;
import com.akulaku.platform.components.serviceframework.server.annotations.ALService;
import com.bnc.livechat.api.service.UserPerformanceService;
import com.bnc.livechat.server.entity.UserExt;
import com.bnc.livechat.server.entity.UserProfile;
import com.bnc.livechat.server.mapper.UserPerformanceMapper;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@ALService
public class UserPerformanceServiceImpl implements UserPerformanceService {

    @Resource
    private UserPerformanceMapper performanceMapper;

    @Override
    public ALResponse<?> getUserInfo(Long uid) {
        UserProfile userInfo = performanceMapper.getUserProfileByUid(uid);
        return ALResponse.success(userInfo);
    }

    @Override
    public ALResponse<?> getUserByPhoneNumber(String phoneNumber) {
        UserProfile userInfo = performanceMapper.getUserProfileByPhoneNumber(phoneNumber);
        return ALResponse.success(userInfo);
    }

    @Override
    public ALResponse<?> wildcardUser(String userAccount) {
        // 添加前后通配符
        userAccount = "%" + userAccount + "%";
        List<UserProfile> users = performanceMapper.wildcardUser(userAccount);
        return ALResponse.success(users);
    }

    @Override
    public ALResponse<List<?>> getUserProfiles(List<Long> uidList) {
        List<UserProfile> userList = performanceMapper.getUserProfileByUidList(uidList);
        return ALResponse.success(userList);
    }
}
