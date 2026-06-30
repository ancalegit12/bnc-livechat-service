package com.bnc.livechat.api.service;

import com.akulaku.platform.components.base.util.domain.ALResponse;
import com.bnc.livechat.api.dto.OfficialAccountFullPushReq;
import com.bnc.livechat.api.dto.client.DialogReq;
import com.bnc.livechat.api.dto.client.DialogResp;
import com.bnc.livechat.api.dto.message.RedPaketNoticeMessage;
import com.bnc.neith.basic.exception.BybException;

import java.util.List;
import java.util.Map;

/**
 * @author zouxy
 * @description IM消息服务类, 封装8线livechat的服务
 **/
public interface ImService {

    /**
     * 发送聊天窗系统文本消息
     */
    void sendSystemTextMessage(Long fromUid, Long toUid, String content);

    /**
     * 发送聊天窗系统文本消息,带离线推送
     */
    @Deprecated
    ALResponse<?> sendSystemTextMessageWithOfflinePush(Long fromUid, Long toUid, String languageId, String content);

    /**
     * 发送封锁提示消息
     */
    void sendMessageAfterBlockingFriend(Long fromUid, Long toUid, String languageId);

    /**
     * 发送解除封锁提示消息
     */
    void sendMessageAfterUnblockFriend(Long fromUid, Long toUid, String languageId);

    /**
     * im封锁/解除封锁
     */
    ALResponse<Boolean> blockingImAccount(Long fromUid, Long toUid, boolean isBlocking) throws BybException;

    /**
     * 发送转账成功消息
     */
    ALResponse<?> sendTransferSuccessMessage(Long fromUid, Long toUid, Map<String, Object> content);

    /**
     * 发送活动消息
     */
    ALResponse<?> sendActivityMessage(Long fromUid, Long toUid, boolean sendBothSides, Map<String, Object> content);

    /**
     * 发送活动消息,带离线推送
     */
    ALResponse<?> sendActivityMessageWithOfflinePush(Long fromUid, Long toUid, boolean sendBothSides, Map<String, Object> content, String offlinePushTitle, String offlinePushContent);


    /**
     * 发送链接消息
     */
    void sendLinkMessage(Long fromUid, Long toUid, Map<String, Object> content);

    /**
     * 发送链接消息,带离线推送
     */
    void sendLinkMessageWithOfflinePush(Long fromUid, Long toUid, Map<String, Object> content, String offlinePushTitle, String offlinePushContent);

    /**
     * 过滤没有和用户建立会话的account
     * 并返回命中的uid
     * list[0]=用户uid
     * list[1]=公众号uid
     */
    ALResponse<List<List<Long>>> filerAccountsWithoutDialog(Long uid, List<String> accounts);

    /**
     * IM用户添加标签
     */
    ALResponse<Boolean> addTags(Long uid, List<String> tags);

    /**
     * IM用户删除标签
     */
    ALResponse<Boolean> removeTags(Long uid, List<String> tags);

    /**
     * 根据标签全量推送消息
     */
    ALResponse<?> officialAccountFullPush(OfficialAccountFullPushReq req) throws BybException;

    /**
     * 获取对话元数据
     */
    ALResponse<DialogResp> getDialogMetaInfo(DialogReq req);

    /**
     * 注册聊天账号
     */
    ALResponse<Void> registerImAccount(Long uid, String nickname, String avatar);

    /**
     * 设置全局禁言
     */
    ALResponse<Void> setGlobalNoSpeaking(Long uid);

    /**
     * 解除全局禁言
     */
    ALResponse<Void> cancelGlobalNoSpeaking(Long uid);

    /**
     * 发送一对一红包提示消息
     */
    void sendRedPaketNoticeMessage(RedPaketNoticeMessage message) throws BybException;
}
