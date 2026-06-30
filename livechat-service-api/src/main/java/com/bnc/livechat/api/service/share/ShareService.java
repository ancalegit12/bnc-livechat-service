package com.bnc.livechat.api.service.share;

import com.akulaku.platform.components.base.util.domain.ALResponse;
import com.bnc.livechat.api.dto.share.ShareInfoReq;
import com.bnc.livechat.api.dto.share.ShareInfoResp;

/**
 * @author jiangxw
 * @date 2022/7/15 15:14
 */
public interface ShareService {

    /**
     * 1.添加好友站外分享信息
     */
    ALResponse<ShareInfoResp> getAddFriendShareInfoExternal(ShareInfoReq req);

    /**
     * 2.添加好友站内分享
     */
    ALResponse<ShareInfoResp> getAddFriendShareInfoInternal(ShareInfoReq req);
}
