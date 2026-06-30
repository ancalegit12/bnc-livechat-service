package com.bnc.livechat.api.dto.message;


import com.bnc.livechat.api.eum.ConversationTypeEnum;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.io.Serializable;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;


@JsonIgnoreProperties(ignoreUnknown = true)
public class MessageSource<T> implements Serializable {
    /**
     * 消息发送者
     */
    private Long from;
    /**
     * 消息接受者(用户或群聊)
     */
    private String to;
    /**
     * 会话类型
     */
    private Integer conversationType;
    /**
     * bnc自定义的会话类型
     */
    private String bncType;
    /**
     * 消息类型
     */
    private Integer messageType;

    /**
     * 消息是否存储
     */
    private Boolean store = true;
    /**
     * 离线推送
     */
    private Push push;
    /**
     * 消息体
     */
    private T payload;

    /**
     * 消息是否同步到发送者，默认为true
     */
    private Boolean syncMsgToSender = true;

    private List<Long> visibleMembers;

    private String[] sendMsgControl;

    private Long createTime = Instant.now().toEpochMilli();

    private Long seq;

    private Long random;

    private String messageId;

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public static class Push implements Serializable {
        private String title;
        private String desc;

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getDesc() {
            return desc;
        }

        public void setDesc(String desc) {
            this.desc = desc;
        }

        @Override
        public String toString() {
            return "Push{" +
                    "title='" + title + '\'' +
                    ", desc='" + desc + '\'' +
                    '}';
        }
    }

    public Long getFrom() {
        return from;
    }

    public void setFrom(Long from) {
        this.from = from;
    }

    public String getTo() {
        return to;
    }

    public void setTo(String to) {
        this.to = to;
    }

    public Integer getConversationType() {
        return conversationType;
    }

    public void setConversationType(Integer conversationType) {
        this.conversationType = conversationType;
    }

    public String getBncType() {
        return bncType;
    }

    public void setBncType(String bncType) {
        this.bncType = bncType;
    }

    public Integer getMessageType() {
        return messageType;
    }

    public void setMessageType(Integer messageType) {
        this.messageType = messageType;
    }

    public Boolean getStore() {
        return store;
    }

    public void setStore(Boolean store) {
        this.store = store;
    }

    public Push getPush() {
        return push;
    }

    public void setPush(Push push) {
        this.push = push;
    }

    public T getPayload() {
        return payload;
    }

    public void setPayload(T payload) {
        this.payload = payload;
    }

    public Boolean getSyncMsgToSender() {
        return syncMsgToSender;
    }

    public void setSyncMsgToSender(Boolean syncMsgToSender) {
        this.syncMsgToSender = syncMsgToSender;
    }

    public Long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Long createTime) {
        this.createTime = createTime;
    }

    public Long getSeq() {
        return seq;
    }

    public void setSeq(Long seq) {
        this.seq = seq;
    }

    public Long getRandom() {
        return random;
    }

    public void setRandom(Long random) {
        this.random = random;
    }

    public List<Long> getVisibleMembers() {
        return visibleMembers;
    }

    public void setVisibleMembers(List<Long> visibleMembers) {
        this.visibleMembers = visibleMembers;
    }

    public String[] getSendMsgControl() {
        return sendMsgControl;
    }

    public void setSendMsgControl(String[] sendMsgControl) {
        this.sendMsgControl = sendMsgControl;
    }

    public void applyMessageIdempotence() {
        if (ConversationTypeEnum.GROUP.getValue().equals(this.conversationType)) {
            this.random = ThreadLocalRandom.current().nextLong(0, (long) (4294967295L * 0.25));
            this.random += Instant.now().getEpochSecond();
        } else {
            this.seq = Instant.now().getEpochSecond();
            this.random = ThreadLocalRandom.current().nextLong(0, 4294967295L);
        }
    }

    @Override
    public String toString() {
        return "MessageSource{" +
                "from=" + from +
                ", to='" + to + '\'' +
                ", conversationType=" + conversationType +
                ", bncType='" + bncType + '\'' +
                ", messageType=" + messageType +
                ", store=" + store +
                ", push=" + push +
                ", payload=" + payload +
                ", syncMsgToSender=" + syncMsgToSender +
                ", visibleMembers=" + visibleMembers +
                ", sendMsgControl=" + Arrays.toString(sendMsgControl) +
                ", createTime=" + createTime +
                ", seq=" + seq +
                ", random=" + random +
                ", messageId='" + messageId + '\'' +
                '}';
    }
}
