package com.bnc.livechat.api.dto.message.template;

public class PostTemplate {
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

    public PostTemplate() {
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

    @Override
    public String toString() {
        return "PostTemplate{" +
                "prompt='" + prompt + '\'' +
                ", promptIcon='" + promptIcon + '\'' +
                ", image='" + image + '\'' +
                ", width=" + width +
                ", height=" + height +
                ", link='" + link + '\'' +
                ", content='" + content + '\'' +
                '}';
    }
}
