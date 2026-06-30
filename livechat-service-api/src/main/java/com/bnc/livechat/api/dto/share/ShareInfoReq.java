package com.bnc.livechat.api.dto.share;

import java.io.Serializable;

/**
 * @author jiangxw
 * @date 2022/7/15 15:17
 */

public class ShareInfoReq implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer scene;
    private String params;

    public Integer getScene() {
        return scene;
    }

    public void setScene(Integer scene) {
        this.scene = scene;
    }

    public String getParams() {
        return params;
    }

    public void setParams(String params) {
        this.params = params;
    }
}
