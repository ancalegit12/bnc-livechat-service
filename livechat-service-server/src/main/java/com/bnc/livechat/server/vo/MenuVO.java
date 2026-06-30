package com.bnc.livechat.server.vo;

import com.alibaba.fastjson.JSON;

import java.io.Serializable;
import java.util.List;

public class MenuVO implements Serializable{
    private List<MenuItemVO> headers;
    private List<MenuItemVO> menu;

    public List<MenuItemVO> getHeaders() {
        return headers;
    }

    public void setHeaders(List<MenuItemVO> headers) {
        this.headers = headers;
    }

    public List<MenuItemVO> getMenu() {
        return menu;
    }

    public void setMenu(List<MenuItemVO> menu) {
        this.menu = menu;
    }

    @Override
    public String toString() {
        return JSON.toJSONString(this);
    }
}
