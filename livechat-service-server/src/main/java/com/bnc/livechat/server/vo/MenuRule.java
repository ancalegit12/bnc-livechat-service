package com.bnc.livechat.server.vo;

import java.io.Serializable;
import java.util.List;

/**
 * [{
 * "id": "1",
 * "eval": "eq",
 * "android": "100",
 * "ios": "200",
 * "conversationTypes": [1]
 * }, {
 * "id": "2",
 * "eval": "gt",
 * "android": "55",
 * "ios": "66",
 * "conversationTypes": [3]
 * }]
 *
 * @author: zouxy@akulaku.com
 * @date: 2022/8/2
 */
public class MenuRule implements Serializable {
    private String id;
    private String eval;
    private String android;
    private String ios;
    private List<Integer> conversationTypes;

    private boolean header = false;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getEval() {
        return eval;
    }

    public void setEval(String eval) {
        this.eval = eval;
    }

    public String getAndroid() {
        return android;
    }

    public void setAndroid(String android) {
        this.android = android;
    }

    public String getIos() {
        return ios;
    }

    public void setIos(String ios) {
        this.ios = ios;
    }

    public List<Integer> getConversationTypes() {
        return conversationTypes;
    }

    public void setConversationTypes(List<Integer> conversationTypes) {
        this.conversationTypes = conversationTypes;
    }

    public boolean isHeader() {
        return header;
    }

    public void setHeader(boolean header) {
        this.header = header;
    }

    @Override
    public String toString() {
        return "MenuRule{" +
                "id='" + id + '\'' +
                ", eval='" + eval + '\'' +
                ", android='" + android + '\'' +
                ", ios='" + ios + '\'' +
                ", conversationTypes=" + conversationTypes +
                ", header=" + header +
                '}';
    }
}
