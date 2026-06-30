package com.bnc.livechat.api.eum;

import java.util.Objects;

/**
 * IM 消息类型查询请求分类
 * 1 转账消息场景，2 红包消息场景 3 AA收款消息场景 4 最近群消息场景
 */
public enum MsgRequestTypeEnum {

    TRANSFER(1),
    RED_PACKET_MESSAGE(2),
    SPLIT_BILL(3),
    GROUP_MESSAGE(4);

    private final Integer value;

    MsgRequestTypeEnum(Integer value) {
        this.value = value;
    }

    public Integer getValue() {
        return value;
    }

    public static MsgRequestTypeEnum of(Integer value) {
        if (Objects.isNull(value)) {
            return null;
        }

        for (MsgRequestTypeEnum k : MsgRequestTypeEnum.values()) {
            if (Objects.equals(k.value, value)) {
                return k;
            }
        }

        return null;
    }
}
