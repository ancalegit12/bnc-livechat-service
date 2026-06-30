package com.bnc.livechat.server.constant;

import java.util.stream.Stream;

/**
 * @description: 消息盒子通知类型枚举
 */
public enum ServiceMessageSubjectEnum {
    Pesan(1),
    Transaction(2),
    Wealth(3),
    Business(4);

    private final Integer type;

    ServiceMessageSubjectEnum(Integer type) {
        this.type = type;
    }

    public Integer getType() {
        return type;
    }

    public static ServiceMessageSubjectEnum findByType(Integer type) {
        return Stream.of(values()).filter(v -> v.getType().equals(type)).findFirst().orElse(null);
    }

}
