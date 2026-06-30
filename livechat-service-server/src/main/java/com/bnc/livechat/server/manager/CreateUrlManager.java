package com.bnc.livechat.server.manager;

import com.bnc.livechat.server.dto.share.OppositeUserInfo;
import com.byb.api.dto.invite.ShareBaseInfo;

/**
 * @author jiangxw
 * @date 2022/7/15 15:41
 */
public interface CreateUrlManager {

    /**
     * @param: OppositeUserInfo info
     * @description: 创建添加好友站外url
     * @author: jxw
     * @date: 2022/7/15
     */
    public String createAddFriendExternalUrl(ShareBaseInfo shareInfo, OppositeUserInfo info) throws Exception ;

    /**
     * @param: OppositeUserInfo info
     * @description: 创建添加好友站内url
     * @author: jxw
     * @date: 2022/7/15
     */
    public String createAddFriendInternalUrl(ShareBaseInfo shareInfo, OppositeUserInfo info);
}
