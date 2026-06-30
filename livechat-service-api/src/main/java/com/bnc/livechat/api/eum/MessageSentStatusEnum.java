package com.bnc.livechat.api.eum;


public enum MessageSentStatusEnum {

    //发送成功
    SUCCESS(1),
    //发送失败
    FAILED(2),
    //发送结果未知
    UNKNOWN(3);

    private Integer value;

    MessageSentStatusEnum(Integer value) {
        this.value = value;
    }

    public Integer getValue() {
        return value;
    }
}
