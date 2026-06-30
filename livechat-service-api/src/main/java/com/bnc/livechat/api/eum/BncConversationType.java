package com.bnc.livechat.api.eum;

import java.util.Objects;

/**
 * @description: 自定义的会话类型(ConversationType=1000)
 */
public enum BncConversationType {

    /**
     * 消息盒子
     */
    MESSAGE_BOX("1");

    private String value;

    BncConversationType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }


    public static BncConversationType of(String value) {
        if (Objects.isNull(value)) {
            return null;
        }

        for (BncConversationType k : BncConversationType.values()) {
            if (Objects.equals(k.value, value)) {
                return k;
            }
        }

        return null;
    }
}
