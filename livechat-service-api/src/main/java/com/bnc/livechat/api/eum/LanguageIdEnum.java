package com.bnc.livechat.api.eum;

import org.apache.commons.lang3.StringUtils;


public enum LanguageIdEnum {

    EN("en", "1"),
    CN("cn", "2"),
    IN("in", "3"),
    ;

    LanguageIdEnum(String languageId, String code) {
        this.languageId = languageId;
        this.code = code;
    }

    private String languageId;

    private String code;

    public String toValue() {
        return this.languageId;
    }

    public String toCode() {
        return this.code;
    }

    public static LanguageIdEnum findById(String languageId) {
        if (StringUtils.isBlank(languageId)) {
            return null;
        }
        for (LanguageIdEnum item : values()) {
            if (item.toValue().equalsIgnoreCase(languageId)) {
                return item;
            }
        }
        return null;
    }

    public static boolean isEn(String languageId) {
        return LanguageIdEnum.EN.toValue().equalsIgnoreCase(languageId);
    }

    public static boolean isIn(String languageId) {
        return LanguageIdEnum.IN.toValue().equalsIgnoreCase(languageId);
    }

}
