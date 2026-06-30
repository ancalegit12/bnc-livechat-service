package com.bnc.livechat.api.service.client;

import com.akulaku.platform.components.base.util.domain.ALResponse;
import com.bnc.livechat.api.dto.client.DialogData;
import com.bnc.livechat.api.dto.client.DialogReq;
import com.bnc.livechat.api.dto.client.DialogResp;
import com.bnc.livechat.api.dto.client.FriendProfile;

import java.util.List;

/**
 * @description: livechat的接口
 * @author: zouxy@akulaku.com
 * @date: 2021/7/21
 */
public interface LivechatService {

    /**
     * @param: fromUserId 用户ID
     * @param: toUserId 好友ID
     * @param: language  用户语言
     * @description: 获取对话窗口数据
     * @author: zouxy@akulaku.com
     * @date: 2021/7/21
     */
    ALResponse<DialogData> getDialogData(Long fromUserId, Long toUserId, String language);

    /**
     * @param: fromUserId 用户ID
     * @param: String 好友手机号
     * @param: language  用户语言
     * @description: 获取对话窗口数据
     * @author: zouxy@akulaku.com
     */
    ALResponse<DialogData> getDialogData(Long fromUserId, String phoneNumber, String language);

    /**
     * @param: fromUserId 用户ID
     * @param: uidList 好友ID列表
     * @description: 批量获取好友资料
     * @author: zouxy@akulaku.com
     * @date: 2021/7/21
     */
    ALResponse<List<FriendProfile>> getFriendsData(Long fromUserId, List<Long> uidList);


    /**
     * @param: dialogReq
     * @description: 获取对话窗口数据，聚合IM元数据
     * @author: zouxy@akulaku.com
     * @date: 2021/11/4
     */
    ALResponse<DialogResp> getDialogWindow(DialogReq dialogReq);

    /**
     * @description: 获取服务端配置
     * @author: zouxy@akulaku.com
     * @date: 2021/11/4
     */
    ALResponse<?> getConfig();
}
