package com.bnc.livechat.api.eum;

/**
 * 设备类型
 */
@SuppressWarnings("AlibabaEnumConstantsMustHaveComment")
public enum DeviceTypeEnum {
    iOS("ios"),
    ANDROID("android");

    private String value;
    DeviceTypeEnum(String value) {
        this.value = value;
    }
    public String getValue() {
        return value;
    }
}
