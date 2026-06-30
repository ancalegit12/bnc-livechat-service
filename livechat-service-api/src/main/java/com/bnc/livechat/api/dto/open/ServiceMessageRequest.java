package com.bnc.livechat.api.dto.open;

import com.bnc.livechat.api.dto.message.TemplateMessage;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

public class ServiceMessageRequest implements Serializable {
    /**
     * 消息接收用户
     */
    @NotNull
    private Long toUid;
    /**
     * 消息发送主体 1 营销(消息盒子) 2 交易 3 理财 4 小B
     */
    @NotNull
    private Integer subject;
    /**
     * 消息离线推送title
     */
    private String offlinePushTitle;
    /**
     * 消息离线推送内容
     */
    private String offlinePushContent;
    /**
     * 消息体
     */
    @NotNull
    @Valid
    private TemplateMessage msg;

    public Long getToUid() {
        return toUid;
    }

    public void setToUid(Long toUid) {
        this.toUid = toUid;
    }

    public Integer getSubject() {
        return subject;
    }

    public void setSubject(Integer subject) {
        this.subject = subject;
    }

    public String getOfflinePushTitle() {
        return offlinePushTitle;
    }

    public void setOfflinePushTitle(String offlinePushTitle) {
        this.offlinePushTitle = offlinePushTitle;
    }

    public String getOfflinePushContent() {
        return offlinePushContent;
    }

    public void setOfflinePushContent(String offlinePushContent) {
        this.offlinePushContent = offlinePushContent;
    }

    public TemplateMessage getMsg() {
        return msg;
    }

    public void setMsg(TemplateMessage msg) {
        this.msg = msg;
    }



    @Override
    public String toString() {
        return "ServiceMessageRequest{" +
                "toUid=" + toUid +
                ", subject=" + subject +
                ", offlinePushTitle='" + offlinePushTitle + '\'' +
                ", offlinePushContent='" + offlinePushContent + '\'' +
                ", msg=" + msg +
                '}';
    }

    public static final class ServiceMessageRequestBuilder {
        private Long toUid;
        private Integer subject;
        private String offlinePushTitle;
        private String offlinePushContent;
        private TemplateMessage msg;

        private ServiceMessageRequestBuilder() {
        }

        public static ServiceMessageRequestBuilder getInstance() {
            return new ServiceMessageRequestBuilder();
        }

        public ServiceMessageRequestBuilder toUid(Long toUid) {
            this.toUid = toUid;
            return this;
        }

        public ServiceMessageRequestBuilder subject(Integer subject) {
            this.subject = subject;
            return this;
        }

        public ServiceMessageRequestBuilder offlinePushTitle(String offlinePushTitle) {
            this.offlinePushTitle = offlinePushTitle;
            return this;
        }

        public ServiceMessageRequestBuilder offlinePushContent(String offlinePushContent) {
            this.offlinePushContent = offlinePushContent;
            return this;
        }

        public ServiceMessageRequestBuilder msg(TemplateMessage msg) {
            this.msg = msg;
            return this;
        }

        public ServiceMessageRequest build() {
            ServiceMessageRequest serviceMessageRequest = new ServiceMessageRequest();
            serviceMessageRequest.setToUid(toUid);
            serviceMessageRequest.setSubject(subject);
            serviceMessageRequest.setOfflinePushTitle(offlinePushTitle);
            serviceMessageRequest.setOfflinePushContent(offlinePushContent);
            serviceMessageRequest.setMsg(msg);
            return serviceMessageRequest;
        }
    }
}
