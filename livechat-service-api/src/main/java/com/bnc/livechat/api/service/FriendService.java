package com.bnc.livechat.api.service;

import com.akulaku.platform.components.base.util.domain.ALResponse;
import com.bnc.livechat.api.dto.*;
import com.bnc.livechat.api.dto.open.BatchAddFriendsRequest;

import java.util.List;

/**
 * @program: livechat-service
 * @description: 好友联系人服务类
 * @author: Huang Ying
 * @create: 2021-07-19 14:40
 **/
public interface FriendService {


    /**
     * 新增联系人
     *
     * @param uid 当前操作人UID
     * @param req
     * @return
     */
    ALResponse<Void> addFriend(Long uid, FriendReq req);

    /**
     * @param: req
     * @description: 异步批量添加好友
     * @author: zouxy@akulaku.com
     * @date: 2022/5/7
     */
    ALResponse<?> asyncAddFriends(BatchAddFriendsRequest req);


    /**
     * @param: req
     * @description: 批量添加好友
     * @author: zouxy@akulaku.com
     * @date: 2022/5/7
     */
    ALResponse<?> addFriends(BatchAddFriendsRequest req);

    /**
     * 更新联系人
     *
     * @param uid 当前操作人UID
     * @param req
     * @return
     */
    ALResponse<Void> updateFriend(Long uid, FriendUpdateReq req);

    /**
     * 封锁联系人
     *
     * @param uid 当前操作人UID
     */
    ALResponse<Boolean> blockFriend(Long uid, Long friendUid);

    /**
     * 解除封锁联系人
     *
     * @param uid 当前操作人UID
     */
    ALResponse<Boolean> unblockFriend(Long uid, Long friendUid);

    /**
     * @description: 获取已建立会话联系人资料
     * @author: zouxy@akulaku.com
     */
    ALResponse<List<FriendProfileResp>> getFriendProfileInDialog(FriendsInDialogProfileReq req);


     ALResponse<List<FriendRelationTypeResp>> getAllFriendRelationTypes(FriendRelationTypeReq request);
}
