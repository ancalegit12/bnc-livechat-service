package com.bnc.livechat.api.eum;

/**
 * @description: 公众号订阅状态枚举
 * @author: zouxy@akulaku.com
 * @date: 2021/10/9
 */
public enum SubscribeStatusEnum {

    SUBSCRIBED((byte) 1),
    UNSUBSCRIBED((byte) 0);


    private Byte value;

    SubscribeStatusEnum(Byte value) {
        this.value = value;
    }

    public Byte getValue() {
        return value;
    }
}
