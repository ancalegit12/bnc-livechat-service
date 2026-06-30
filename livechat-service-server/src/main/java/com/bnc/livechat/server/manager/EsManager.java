package com.bnc.livechat.server.manager;

import com.bnc.es.api.search.SearchFilter;
import com.bnc.livechat.api.dto.FriendDetailsResp;
import com.bnc.livechat.api.dto.UserProfileResp;
import com.bnc.livechat.api.dto.UserSearchResp;
import com.bnc.livechat.api.dto.group.GroupInfo;
import com.bnc.livechat.api.dto.official.OfficialAccountDetailsResp;
import com.bnc.livechat.api.dto.official.OfficialAccountListReq;
import com.bnc.livechat.api.dto.official.OfficialAccountResp;
import com.bnc.livechat.server.entity.UserExt;
import com.github.pagehelper.PageInfo;

import java.util.List;

public interface EsManager {


    /**
     * @param: uid 用户id
     * @param: friendUid 好友id
     * @description: 获取好友详情
     * @author: zouxy@akulaku.com
     * @date: 2021/7/20
     */
    FriendDetailsResp getFriendDetails(Long uid, Long friendUid);

    /**
     * @param: uid 用户id
     * @param: friendUid 好友id
     * @description: 批量获取好友详情
     */
    List<FriendDetailsResp> getFriendDetails(Long uid, List<Long> friendUidList);

    /**
     * @param: uid 用户id
     * @param: friendUid 好友id
     * @description: 获取好友名称  备注 > 昵称
     */
    String getFriendNickname(Long uid, Long friendUid);

    /**
     * @description: 批量获取用户信息
     * @author: zouxy@akulaku.com
     * @date: 2021/7/20
     */
    List<UserProfileResp> getUserProfileByUidList(List<Long> uidList);

    /**
     * @param: officialAccountId
     * @description: 获取公众号信息
     * @author: zouxy@akulaku.com
     * @date: 2021/10/9
     */
    OfficialAccountResp getOfficialAccount(Long officialAccountId);

    /**
     * @param: officialAccountId
     * @description: 获取公众号信息
     * @author: zouxy@akulaku.com
     * @date: 2021/10/9
     */
    OfficialAccountResp getOfficialAccountByUid(Long officialAccountUid);

    /**
     * @param: officialAccountId
     * @description: 获取所有默认订阅的公众号
     * @author: zouxy@akulaku.com
     * @date: 2021/10/9
     */
    List<OfficialAccountResp> getAllDefaultOfficialAccounts(Boolean cached);

    /**
     * @param: subscriberUid
     * @param: officialAccountId
     * @description: 是否关注公众号
     * @return: boolean
     * @author: zouxy@akulaku.com
     * @date: 2021/10/9
     */
    Boolean isSubscribedOfficialAccount(Long subscriberUid, Long officialAccountId);

    /**
     * @description: 关注公众号
     * @return: java.lang.Boolean
     * @author: zouxy@akulaku.com
     * @date: 2021/10/9
     */
    Boolean subscribeOfficialAccount(Long subscriberUid, Long officialAccountId, Boolean isDefaultSubscribed);

    /**
     * @description: 取消关注公众号
     * @return: java.lang.Boolean
     * @author: zouxy@akulaku.com
     * @date: 2021/10/9
     */
    Boolean unsubscribeOfficialAccount(Long subscriberUid, Long officialAccountId, Boolean isDefaultSubscribed);

    /**
     * @description: 是否为公众号
     * @author: zouxy@akulaku.com
     * @date: 2021/10/12
     */
    Boolean isOfficialAccount(Long uid);

    /**
     * @param: userExt
     * @description: 更新user
     * @author: zouxy@akulaku.com
     * @date: 2021/11/22
     */
    Boolean updateUserExt(UserExt userExt);


    /**
     * @description: 更新头像
     * @author: zouxy@akulaku.com
     * @date: 2021/11/22
     */
    Boolean updateUserAvatar(Long uid, String url);


    Long getUidByPhoneNumber(String phoneNumber);

    UserProfileResp getUserProfileByUid(Long uid);

    List<UserSearchResp> searchUser(Long uid, String searchContent);

    Long getUidByUserAccount(String userAccount);

    /**
     * 获取指定的公众号
     * @param officialAccount
     * @return
     */
    List<OfficialAccountResp> getOfficialAccountsBySelective(SearchFilter.OfficialAccount officialAccount);

    /**
     * 获取用户未订阅的公众号
     *
     * @param officialAccountListReq@return
     */
    PageInfo<OfficialAccountDetailsResp> getUnSubscribeOfficialAccountPage(OfficialAccountListReq officialAccountListReq);

    /**
     * 获取用户已订阅的公众号
     *
     * @param officialAccountListReq@return
     */
    PageInfo<OfficialAccountDetailsResp> getSubscribedOfficialAccountPage(OfficialAccountListReq officialAccountListReq);

    /**
     * 获取所有的公众号
     * @param currentPage
     * @param pageSize
     * @return
     */
    PageInfo<OfficialAccountDetailsResp> getAllOfficialAccountPage(Integer currentPage, Integer pageSize);

    /**
     * @description: 查询群信息 from ES
     * @author: zouxy@akulaku.com
     * @date: 2022/5/23
     */
    GroupInfo getLocalGroupInfo(String groupId);

}
