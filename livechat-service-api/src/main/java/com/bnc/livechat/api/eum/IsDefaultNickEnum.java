package com.bnc.livechat.api.eum;

public enum IsDefaultNickEnum {

    Y(1),
    N(2);


    private Integer value;

    IsDefaultNickEnum(Integer value) {
        this.value = value;
    }

    public Integer getValue() {
        return value;
    }
}
