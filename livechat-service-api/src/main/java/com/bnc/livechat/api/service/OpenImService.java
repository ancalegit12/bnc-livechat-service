package com.bnc.livechat.api.service;


import com.akulaku.platform.components.base.util.domain.ALResponse;
import com.bnc.livechat.api.dto.open.*;

/**
 * @author zouxy
 * @description 提供给其他服务(活动 、 营销)的接口
 **/
public interface OpenImService {


    /**
     * @param: message
     * @description: 邀请开户活动，被邀请人开户成功，发送系统文本消息(1004),双方都会收到提示
     * @return: com.akulaku.platform.components.base.util.domain.ALResponse<?>
     * @author: zouxy@akulaku.com
     * @date: 2021/9/23
     */
    ALResponse<?> sendNotificationAfterInviteeOpenedAccount(String message);


    /**
     * @param: request
     * @description: 发送活动消息(1003)
     * @return: com.akulaku.platform.components.base.util.domain.ALResponse<?>
     * @author: zouxy@akulaku.com
     * @date: 2021/9/23
     */
    ALResponse<?> sendActivityMessage(ActivityMessageRequest request);


    /**
     * @param: request
     * @description: 发送链接消息(1006)
     * @return: com.akulaku.platform.components.base.util.domain.ALResponse<?>
     * @author: zouxy@akulaku.com
     * @date: 2021/9/23
     */
    ALResponse<?> sendLinkMessage(LinkMessageRequest request);

    /**
     * @param: request
     * @description: 创建商户群
     * @author: zouxy@akulaku.com
     * @date: 2022/6/6
     */
    ALResponse<CreateGroupChatResp> createMerchantGroupChat(CreateGroupChatReq request);

    /**
     * 发送到消息盒子
     */
    @Deprecated
    ALResponse<Void> sendMessageBox(MessageBoxRequest request);

    /**
     * 发送服务通知消息
     */
    ALResponse<ServiceMessageResponse> sendServiceMessage(ServiceMessageRequest request);
}
