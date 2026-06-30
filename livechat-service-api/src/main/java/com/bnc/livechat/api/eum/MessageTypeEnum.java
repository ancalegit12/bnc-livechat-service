package com.bnc.livechat.api.eum;

/**
 * description IM 消息类型
 */
public enum MessageTypeEnum {

    /*****单聊*****/

    TEXT(100),
    IMG(101),
    VIDEO(104),
    TRANSFER(1001),
    RED_PACKET(1002),
    ACTIVITY(1003),
    SYSTEM_TEXT(1004),
    BLOCK(1005),
    LINK(1006),
    OFFICIAL_ACCOUNT_POST(1007),
    SHARE(1008),
    SYSTEM_LINK(1009),

    TEMPLATE_MESSAGE(1011),
    SPLIT_BILL(1012),
    /*****单聊*****/

    /*****群聊*****/

    GROUP_CUSTOM_LINK_MESSAGE(3000),
    GROUP_RED_PACKET_MESSAGE(3001),
    GROUP_SYSTEM_NOTICE(3002);

    /*****群聊*****/

    private final Integer value;

    MessageTypeEnum(Integer value) {
        this.value = value;
    }

    public Integer getValue() {
        return value;
    }
}
