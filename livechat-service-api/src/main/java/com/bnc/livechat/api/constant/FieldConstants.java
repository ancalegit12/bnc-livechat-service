package com.bnc.livechat.api.constant;

import com.bnc.livechat.api.eum.FriendBlockStatusEnum;
import com.google.common.collect.ImmutableMap;

public interface FieldConstants {

    String SUCCESS_CODE = "0";

    String UN_PRESENT_FLAG = "N";

    ImmutableMap<String, FriendBlockStatusEnum> FRIEND_BLOCK_STATUS_MAP = ImmutableMap.<String, FriendBlockStatusEnum>builder()
            .put("00", FriendBlockStatusEnum.UNBLOCK).put("01", FriendBlockStatusEnum.BLOCKED)
            .put("10", FriendBlockStatusEnum.BLOCKING).put("11", FriendBlockStatusEnum.BOTH_BLOCKING)
            .put("0N", FriendBlockStatusEnum.UNBLOCK).put("1N", FriendBlockStatusEnum.BLOCKING)
            .put("N0", FriendBlockStatusEnum.UNBLOCK).put("N1", FriendBlockStatusEnum.BLOCKED)
            .put("NN", FriendBlockStatusEnum.UNBLOCK)
            .build();


    /**
     * aku livechat constants
     */
    /**
     * 消息同步至发送方
     */
    Integer SYNC_OTHER_MACHINE = 1;
    /**
     * 消息不同步至发送方
     */
    Integer NOT_SYNC_OTHER_MACHINE = 2;

    /**
     * 离线消息推送
     */
    Integer DO_PUSH_OFFLINE = 0;

    /**
     * 不离线消息推送
     */
    Integer DO_NOT_PUSH_OFFLINE = 1;

    /**
     * 离线消息推送 客户端 ext
     */
    String OFFLINE_EXTRA_KEY_SENDER_ID = "senderId";
    String OFFLINE_EXTRA_KEY_SENDER_NAME = "senderName";
    String OFFLINE_EXTRA_KEY_GROUP_ID = "groupId";
    String OFFLINE_EXTRA_KEY_LIVECHAT_PUSH = "livechatPush";
    String OFFLINE_EXTRA_KEY_CONVERSATION_TYPE = "conversationType";

    String OFFLINE_EXTRA_KEY_BNC_TYPE = "bncType";
    Integer OFFLINE_EXTRA_VALUE_LIVECHAT_PUSH = 1;


    /**
     * Left delimiter
     */
    String L_DEL = "\\{";

    /**
     * Right delimiter
     */
    String R_DEL = "}";

    /**
     * 最大消息离线存储时间
     * 7天
     */
    Integer MAX_MSG_LEFT_TIME = 604800;

    /**
     * 转移群主最大重试次数
     */
    Integer TRANSFER_GROUP_OWNER_MAX_RETRIES = 5;

    Long TRANSFER_GROUP_OWNER_RESULT_FAILED = 0L;


    String MASK_PHONE_REGEX = "(\\d{4})\\d*(\\d{3})";

    String DEFAULT_COUNTRY_CODE = "+62";

    int RPC_TIME_OUT = 10000;

    Byte HAS_CA = 1;

    /**
     * 永久禁言
     */
    Long PERMANENT_NO_SPEAKING = 4294967295L;

    /**
     * 取消禁言
     */
    Long CANCEL_NO_SPEAKING = 0L;
}
