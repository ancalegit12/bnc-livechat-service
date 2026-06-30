package com.bnc.livechat.api.eum;

import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;

/**
 * @description: 群组类型枚举
 * imType对应腾讯群类型
 * value对应ES群类型
 * @author: zouxy@akulaku.com
 * @date: 2022/5/25
 */
public enum GroupTypeEnum {

    PRIVATE("Public", (byte) 1),
    PUBLIC("Public", (byte) 2);

    private final String imType;
    private final Byte value;

    GroupTypeEnum(String imType, Byte value) {
        this.imType = imType;
        this.value = value;
    }

    public Byte getValue() {
        return value;
    }

    public String getImType() {
        return imType;
    }


    public static Byte getValueByImType(String imType) {
        if (StringUtils.isBlank(imType)) {
            return null;
        }

        return Arrays.stream(GroupTypeEnum.values()).filter(e -> e.getImType().equalsIgnoreCase(imType))
                .findAny().map(GroupTypeEnum::getValue).orElse(null);
    }


    public static void main(String[] args) {
        System.out.println(getValueByImType("Private"));
    }
}
