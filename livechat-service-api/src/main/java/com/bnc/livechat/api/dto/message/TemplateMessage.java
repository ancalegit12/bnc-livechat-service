package com.bnc.livechat.api.dto.message;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.List;

/**
 * @description: 消息盒子消息体
 * @author: zouxy@akulaku.com
 * @date: 2022/7/14
 */
public class TemplateMessage implements Serializable {
    /**
     * 应用图标
     */
    @NotBlank
    private String appIcon;
    /**
     * 发送时间
     */
    private Long sendTime;
    /**
     * 点击跳转链接
     */
    private String link;
    /**
     * 自定义内容印尼语
     */
    @NotNull
    @Valid
    private Custom in;
    /**
     * 自定义内容英语
     */
    @NotNull
    @Valid
    private Custom en;

    public static class Custom implements Serializable{
        /**
         * 应用名称
         */
        @NotBlank
        private String appName;
        /**
         * 透出内容
         */
        private String prompt;
        /**
         * 图片
         */
        private String img;
        /**
         * 标题
         */
        @NotBlank
        private String title;
        /**
         * 副标题
         */
        private String subtitle;
        /**
         * 自定义k-v,json字符串
         */
        @Size(max = 3)
        @Valid
        private List<Pair> data;
        /**
         * 自定义按钮
         */
        @Size(max = 2)
        @Valid
        private List<Item> buttons;
        /**
         * 文本链接
         */
        private Item hyperlink;

        public String getAppName() {
            return appName;
        }

        public void setAppName(String appName) {
            this.appName = appName;
        }

        public String getPrompt() {
            return prompt;
        }

        public void setPrompt(String prompt) {
            this.prompt = prompt;
        }

        public String getImg() {
            return img;
        }

        public void setImg(String img) {
            this.img = img;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getSubtitle() {
            return subtitle;
        }

        public void setSubtitle(String subtitle) {
            this.subtitle = subtitle;
        }

        public List<Pair> getData() {
            return data;
        }

        public void setData(List<Pair> data) {
            this.data = data;
        }

        public List<Item> getButtons() {
            return buttons;
        }

        public void setButtons(List<Item> buttons) {
            this.buttons = buttons;
        }

        public Item getHyperlink() {
            return hyperlink;
        }

        public void setHyperlink(Item hyperlink) {
            this.hyperlink = hyperlink;
        }

        @Override
        public String toString() {
            return "Custom{" +
                    "appName='" + appName + '\'' +
                    ", prompt='" + prompt + '\'' +
                    ", img='" + img + '\'' +
                    ", title='" + title + '\'' +
                    ", subtitle='" + subtitle + '\'' +
                    ", data=" + data +
                    ", buttons=" + buttons +
                    ", hyperlink=" + hyperlink +
                    '}';
        }
    }

    public static class Item implements Serializable{
        /**
         * 文本
         */
        @NotBlank
        private String text;
        /**
         * 链接
         */
        @NotBlank
        private String link;


        private boolean highlight = false;

        public Item() {
        }

        public Item(String text, String link) {
            this.text = text;
            this.link = link;
        }

        public String getText() {
            return text;
        }

        public void setText(String text) {
            this.text = text;
        }

        public String getLink() {
            return link;
        }

        public void setLink(String link) {
            this.link = link;
        }

        public boolean isHighlight() {
            return highlight;
        }

        public void setHighlight(boolean highlight) {
            this.highlight = highlight;
        }

        @Override
        public String toString() {
            return "Item{" +
                    "text='" + text + '\'' +
                    ", link='" + link + '\'' +
                    ", highlight=" + highlight +
                    '}';
        }
    }


    public static final class Builder {
        private String appIcon;
        private Long sendTime;
        private String link;
        private Custom in;
        private Custom en;

        private Builder() {
        }

        public static Builder getInstance() {
            return new Builder();
        }

        public Builder appIcon(String appIcon) {
            this.appIcon = appIcon;
            return this;
        }

        public Builder sendTime(Long sendTime) {
            this.sendTime = sendTime;
            return this;
        }

        public Builder link(String link) {
            this.link = link;
            return this;
        }

        public Builder in(Custom in) {
            this.in = in;
            return this;
        }

        public Builder en(Custom en) {
            this.en = en;
            return this;
        }


        public TemplateMessage build() {
            TemplateMessage templateMessage = new TemplateMessage();
            templateMessage.setAppIcon(appIcon);
            templateMessage.setSendTime(sendTime);
            templateMessage.setLink(link);
            templateMessage.setIn(in);
            templateMessage.setEn(en);
            return templateMessage;
        }

    }

    public String getAppIcon() {
        return appIcon;
    }

    public void setAppIcon(String appIcon) {
        this.appIcon = appIcon;
    }

    public Long getSendTime() {
        return sendTime;
    }

    public void setSendTime(Long sendTime) {
        this.sendTime = sendTime;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public Custom getIn() {
        return in;
    }

    public void setIn(Custom in) {
        this.in = in;
    }

    public Custom getEn() {
        return en;
    }

    public void setEn(Custom en) {
        this.en = en;
    }

    public static class Pair implements Serializable{
        @NotBlank
        private String key;
        @NotBlank
        private String value;

        public Pair() {
        }

        public Pair(String key, String value) {
            this.key = key;
            this.value = value;
        }

        public String getKey() {
            return key;
        }

        public void setKey(String key) {
            this.key = key;
        }

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return "Pair{" +
                    "key='" + key + '\'' +
                    ", value='" + value + '\'' +
                    '}';
        }
    }


    @Override
    public String toString() {
        return "TemplateMessage{" +
                "appIcon='" + appIcon + '\'' +
                ", sendTime=" + sendTime +
                ", link='" + link + '\'' +
                ", in=" + in +
                ", en=" + en +
                '}';
    }
}
