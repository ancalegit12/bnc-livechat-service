package com.bnc.livechat.api.dto.message.template;


import java.io.Serializable;

public class LinkMessageTemplate implements Serializable {
    //图片
    private String image;
    //链接
    private String link;
    //接收方链接
    private String receiverLink;
    //文本内容
    private String content;
    //透出提示
    private String prompt;
    //透出提示图标
    private String promptIcon;

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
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

    public String getReceiverLink() {
        return receiverLink;
    }

    public void setReceiverLink(String receiverLink) {
        this.receiverLink = receiverLink;
    }


    public static final class LinkMessageTemplateBuilder {
        //图片
        private String image;
        //链接
        private String link;
        //接收方链接
        private String receiverLink;
        //文本内容
        private String content;
        //透出提示
        private String prompt;
        //透出提示图标
        private String promptIcon;

        private LinkMessageTemplateBuilder() {
        }

        public static LinkMessageTemplateBuilder linkMessageTemplate() {
            return new LinkMessageTemplateBuilder();
        }

        public LinkMessageTemplateBuilder image(String image) {
            this.image = image;
            return this;
        }

        public LinkMessageTemplateBuilder link(String link) {
            this.link = link;
            return this;
        }

        public LinkMessageTemplateBuilder receiverLink(String receiverLink) {
            this.receiverLink = receiverLink;
            return this;
        }

        public LinkMessageTemplateBuilder content(String content) {
            this.content = content;
            return this;
        }

        public LinkMessageTemplateBuilder prompt(String prompt) {
            this.prompt = prompt;
            return this;
        }

        public LinkMessageTemplateBuilder promptIcon(String promptIcon) {
            this.promptIcon = promptIcon;
            return this;
        }

        public LinkMessageTemplate build() {
            LinkMessageTemplate linkMessageTemplate = new LinkMessageTemplate();
            linkMessageTemplate.setImage(image);
            linkMessageTemplate.setLink(link);
            linkMessageTemplate.setReceiverLink(receiverLink);
            linkMessageTemplate.setContent(content);
            linkMessageTemplate.setPrompt(prompt);
            linkMessageTemplate.setPromptIcon(promptIcon);
            return linkMessageTemplate;
        }
    }
}
