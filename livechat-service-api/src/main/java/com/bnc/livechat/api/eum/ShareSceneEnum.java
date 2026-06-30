package com.bnc.livechat.api.eum;

public enum ShareSceneEnum {

    MERCHANT_SHOP_SHARE(7,  "merchant shop share"),
    YEAR_REPORT_SCENE(8, "BNC user year report"),
    MERCHANT_RECEIPT_SHARE(9, "merchant receipt share"),
    CAT_PURCHASE_DECORATE_SHARE(10, "fortune cat decorate share"),
    CAT_DECORATE_SHARE(11, "fortune cat decorate share"),
    OFFICIAL_ARTICLE_SHARE(12, "official article share"),
    ;
    private Integer sceneCode;
    private String desc;

    ShareSceneEnum(Integer sceneCode, String desc){
        this.sceneCode = sceneCode;
        this.desc = desc;
    }

    public Integer getSceneCode() {
        return sceneCode;
    }
}
