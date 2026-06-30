package com.bnc.livechat.api.dto.message.template;


import java.io.Serializable;

public class ActivityTemplate implements Serializable {
    //图片
    private String image;
    //链接
    private String link;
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

    public static final class Builder {
        private String image;
        private String link;
        private String prompt;
        private String promptIcon;

        private Builder() {
        }

        public static Builder activityTemplate() {
            return new Builder();
        }

        public Builder image(String image) {
            this.image = image;
            return this;
        }

        public Builder link(String link) {
            this.link = link;
            return this;
        }

        public Builder prompt(String prompt) {
            this.prompt = prompt;
            return this;
        }

        public Builder promptIcon(String promptIcon) {
            this.promptIcon = promptIcon;
            return this;
        }


        public ActivityTemplate build() {
            ActivityTemplate activityTemplate = new ActivityTemplate();
            activityTemplate.setImage(image);
            activityTemplate.setLink(link);
            activityTemplate.setPrompt(prompt);
            activityTemplate.setPromptIcon(promptIcon);
            return activityTemplate;
        }
    }

    @Override
    public String toString() {
        return "ActivityTemplate{" +
                "image='" + image + '\'' +
                ", link='" + link + '\'' +
                ", prompt='" + prompt + '\'' +
                ", promptIcon='" + promptIcon + '\'' +
                '}';
    }
}
