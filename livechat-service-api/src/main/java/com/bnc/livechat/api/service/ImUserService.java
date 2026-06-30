package com.bnc.livechat.api.service;

import com.akulaku.platform.components.base.util.domain.ALResponse;
import com.bnc.livechat.api.dto.RecognitionReq;
import com.bnc.livechat.api.dto.RecognitionResp;
import com.bnc.livechat.api.dto.UserProfileResp;
import com.bnc.livechat.api.dto.UserSearchResp;

import java.util.List;


/**
 * @author zouxy
 * @description 用户服务类
 **/
public interface ImUserService {

    /**
     * @description 获取用户资料
     * @author zouxy@akulaku.com
     */
    ALResponse<UserProfileResp> getUserProfile(Long uid);

    /**
     * @description 获取用户资料 by 手机号
     * @author zouxy@akulaku.com
     */
    ALResponse<UserProfileResp> getUserProfile(String phoneNumber);

    /**
     * @description 搜索用户信息
     */
    ALResponse<List<UserSearchResp>> searchUser(Long uid, String searchContent);
    /**
     * @description 获取用户资料 by account
     * @author zouxy@akulaku.com
     */
    ALResponse<UserProfileResp> getUserProfileByAccount(String userAccount);

    /**
     * @description 批量获取用户资料
     * @author zouxy@akulaku.com
     */
    ALResponse<List<UserProfileResp>> getUserProfiles(List<Long> uidList);

    ALResponse<List<UserProfileResp>> mgetUserProfilesByPhoneNumber(List<String> phoneNumberList);

    ALResponse<List<UserProfileResp>> mgetUserProfilesByAccount(List<String> userAccounts);


    /**
     * @description 更新用户头像
     * @author zouxy@akulaku.com
     */
    ALResponse<Void> updateUserAvatar(Long uid, String avatar);


    /**
     * @description 更新用户昵称
     * @author zouxy@akulaku.com
     */
    ALResponse<UserProfileResp> updateUserNickName(Long uid, String nickName);

    /**
     * @param appUserData json格式化的user数据
     * @description 处理App用户注册事件
     * @author zouxy@akulaku.com
     */
    ALResponse<Void> handleAppUserRegistrationEvent(String appUserData);

    /**
     * @description 处理用户开户事件
     * @author zouxy@akulaku.com
     */
    ALResponse<Void> handleUserOpenCaEvent(Long uid);

    /**
     * @description 注册im账号
     * @author zouxy@akulaku.com
     */
    ALResponse<Void> registerImAccount(Long uid);

    /**
     * @description 同步IM用户数据
     * @author zouxy@akulaku.com
     */
    ALResponse<Void> syncImUserProfile(Long uid, String avatar, String nickname);

    /**
     * @description 获取用户uid by account
     * @author zouxy@akulaku.com
     */
    ALResponse<Long> getUidByAccount(String account);

    /**
     * @description 获取用户uid by phoneNumber
     * @author zouxy@akulaku.com
     */
    ALResponse<Long> getUidByPhoneNumber(String phoneNumber);

    /**
     * @description: 查询账户信息
     * @author: zouxy@akulaku.com
     * @date: 2021/11/10
     */
    ALResponse<RecognitionResp> recognition(RecognitionReq req);

    /**
     * @description: 删除用户缓存
     * @author: zouxy@akulaku.com
     * @date: 2021/12/7
     */
    ALResponse<Void> removeUserCache(Long uid);

    /**
     * @param: offset
     * @description: 获取未开户的uid
     * @author: zouxy@akulaku.com
     * @date: 2021/12/8
     */
    ALResponse<List<Long>> sampleUsersWithoutAccount(Long offset);

    /**
     * @param: 批量设置禁言并返回最新offset
     * @description: 获取未开户的uid
     * @author: zouxy@akulaku.com
     * @date: 2021/12/8
     */
    ALResponse<Long> setUsersNoSpeaking(List<Long> uidList);
}
