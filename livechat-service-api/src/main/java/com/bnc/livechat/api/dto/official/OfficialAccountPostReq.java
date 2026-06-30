package com.bnc.livechat.api.dto.official;

import com.bnc.livechat.api.eum.MessageTypeEnum;
import com.bnc.livechat.api.eum.OfficialAccountPostEnv;

import java.io.Serializable;

public class OfficialAccountPostReq implements Serializable {

    /**
     * 公众号id
     */
    private Long officialAccountId;

    /**
     * 透出文案
     */
    private String prompt;

    /**
     * 透出图标
     */
    private String promptIcon;

    /**
     * 消息图片
     */
    private String image;

    /**
     * 图片宽度
     */
    private Long  width;

    /**
     * 图片高度
     */
    private Long  height;

    /**
     * 链接
     */
    private String link;

    /**
     * 消息文本
     */
    private String content;

    /**
     * 消息类型
     */
    private MessageTypeEnum type;

    /**
     * 是否离线推送
     */
    private boolean enableOfflinePush = false;

    /**
     * 离线推送标题
     */
    private String offlinePushTitle;

    /**
     * 离线推送内容
     */
    private String offlinePushContent;

    /**
     * 推文ID
     */
    private Long postId;

    /**
     * 发布环境，预发布 PRE 正式 PROD
     */
    private OfficialAccountPostEnv env = OfficialAccountPostEnv.PROD;

    public Long getOfficialAccountId() {
        return officialAccountId;
    }

    public void setOfficialAccountId(Long officialAccountId) {
        this.officialAccountId = officialAccountId;
    }

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }

    public String getPromptIcon() {
        return promptIcon;
    }

    public void setPromptIcon(String promptIcon) {
        this.promptIcon = promptIcon;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public Long getWidth() {
        return width;
    }

    public void setWidth(Long width) {
        this.width = width;
    }

    public Long getHeight() {
        return height;
    }

    public void setHeight(Long height) {
        this.height = height;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public MessageTypeEnum getType() {
        return type;
    }

    public void setType(MessageTypeEnum type) {
        this.type = type;
    }

    public boolean isEnableOfflinePush() {
        return enableOfflinePush;
    }

    public void setEnableOfflinePush(boolean enableOfflinePush) {
        this.enableOfflinePush = enableOfflinePush;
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

    public OfficialAccountPostEnv getEnv() {
        return env;
    }

    public void setEnv(OfficialAccountPostEnv env) {
        this.env = env;
    }

    public Long getPostId() {
        return postId;
    }

    public void setPostId(Long postId) {
        this.postId = postId;
    }

    @Override
    public String toString() {
        return "OfficialAccountPostReq{" +
                "officialAccountId=" + officialAccountId +
                ", prompt='" + prompt + '\'' +
                ", promptIcon='" + promptIcon + '\'' +
                ", image='" + image + '\'' +
                ", width=" + width +
                ", height=" + height +
                ", link='" + link + '\'' +
                ", content='" + content + '\'' +
                ", type=" + type +
                ", enableOfflinePush=" + enableOfflinePush +
                ", offlinePushTitle='" + offlinePushTitle + '\'' +
                ", offlinePushContent='" + offlinePushContent + '\'' +
                ", env=" + env +
                '}';
    }
}
