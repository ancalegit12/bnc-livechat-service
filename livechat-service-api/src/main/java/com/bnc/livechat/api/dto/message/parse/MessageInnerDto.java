package com.bnc.livechat.api.dto.message.parse;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.Serializable;

/**
 * 消息查询内部结构
 * 目前只取两个属性
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class MessageInnerDto implements Serializable {

    private Integer conversationType;

    private Integer type;

    public MessageInnerDto() {
    }

    /**
     * 注意：电商侧返回的Json内容，并不是标准的Json格式，此部分需要单独用String处理一下
     *
     * @param json
     * @throws IOException
     */
    public MessageInnerDto(String json) throws IOException {
        MessageInnerDto innerDto = new ObjectMapper().readValue(json, MessageInnerDto.class);
        this.conversationType = innerDto.getConversationType();
        this.type = innerDto.getType();
    }

    public Integer getConversationType() {
        return conversationType;
    }

    public void setConversationType(Integer conversationType) {
        this.conversationType = conversationType;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }
}
