package com.bnc.livechat.api.eum;


import java.util.Objects;

public enum RedPaketNoticeSceneEnum {

    //领取红包
    CLAIMED(1),
    //领取最后一个红包
    CLAIMED_LAST_PACKET(2),
    //红包过期
    EXPIRED(3),
    //手气最佳
    BEST_LUCK(4);

    private Integer value;

    RedPaketNoticeSceneEnum(Integer value) {
        this.value = value;
    }

    public Integer getValue() {
        return value;
    }

    public static RedPaketNoticeSceneEnum valueOf(Integer value) {
        for (RedPaketNoticeSceneEnum v : RedPaketNoticeSceneEnum.values()) {
            if (Objects.equals(v.value, value)) {
                return v;
            }
        }

        return null;
    }
}