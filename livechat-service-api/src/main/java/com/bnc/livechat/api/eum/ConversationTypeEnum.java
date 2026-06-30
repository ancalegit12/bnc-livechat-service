package com.bnc.livechat.api.eum;

import java.util.Objects;

/**
 * @description: 会话类型
 */
public enum ConversationTypeEnum {
    /**
     * 单聊
     */
    CHAT(1),
    /**
     * 公众号
     */
    OFFICIAL_ACCOUNT(2),
    /**
     * 群聊
     */
    GROUP(3),
    /**
     * 自定义
     */
    CUSTOM(1000);

    private Integer value;

    ConversationTypeEnum(Integer value) {
        this.value = value;
    }

    public Integer getValue() {
        return value;
    }


    public static ConversationTypeEnum of(Integer value) {
        if (Objects.isNull(value)) {
            return null;
        }

        for (ConversationTypeEnum k : ConversationTypeEnum.values()) {
            if (Objects.equals(k.value, value)) {
                return k;
            }
        }

        return null;
    }
}
