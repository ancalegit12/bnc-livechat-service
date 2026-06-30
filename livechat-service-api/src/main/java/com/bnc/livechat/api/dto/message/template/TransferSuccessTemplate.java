package com.bnc.livechat.api.dto.message.template;

import java.io.Serializable;
import java.math.BigDecimal;

public class TransferSuccessTemplate implements Serializable {
    /**
     * 图标
     */
    private String icon;
    /**
     * 转账金额
     */
    private BigDecimal amount;
    /**
     * 转账交易id
     */
    private String traxId;
    /**
     * 提示语
     */
    private String prompt;
    /**
     * 收款人提示语
     */
    private String receiverPrompt;
    /**
     * 提示语-高亮版
     */
    private String promptV2;
    /**
     * 收款人提示语-高亮版
     */
    private String receiverPromptV2;
    /**
     * 文案
     */
    private String text;
    /**
     * 收款人文案
     */
    private String receiverText;
    /**
     * 备注
     */
    private String notes;
    /**
     * 链接
     */
    private String link;

    /**
     * 链接
     */
    private String receiverLink;

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }

    public String getReceiverPrompt() {
        return receiverPrompt;
    }

    public void setReceiverPrompt(String receiverPrompt) {
        this.receiverPrompt = receiverPrompt;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getReceiverText() {
        return receiverText;
    }

    public void setReceiverText(String receiverText) {
        this.receiverText = receiverText;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public String getReceiverLink() {
        return receiverLink;
    }

    public void setReceiverLink(String receiverLink) {
        this.receiverLink = receiverLink;
    }

    public String getPromptV2() {
        return promptV2;
    }

    public void setPromptV2(String promptV2) {
        this.promptV2 = promptV2;
    }

    public String getReceiverPromptV2() {
        return receiverPromptV2;
    }

    public void setReceiverPromptV2(String receiverPromptV2) {
        this.receiverPromptV2 = receiverPromptV2;
    }

    public String getTraxId() {
        return traxId;
    }

    public void setTraxId(String traxId) {
        this.traxId = traxId;
    }

    public static final class Builder {
        private String icon;
        private BigDecimal amount;
        private String traxId;
        private String prompt;
        private String promptV2;
        private String receiverPrompt;
        private String receiverPromptV2;
        private String text;
        private String receiverText;
        private String notes;
        private String link;
        private String receiverLink;

        private Builder() {
        }

        public static Builder transferSuccessTemplate() {
            return new Builder();
        }

        public Builder icon(String icon) {
            this.icon = icon;
            return this;
        }

        public Builder amount(BigDecimal amount) {
            this.amount = amount;
            return this;
        }

        public Builder traxId(String traxId) {
            this.traxId = traxId;
            return this;
        }

        public Builder prompt(String prompt) {
            this.prompt = prompt;
            return this;
        }

        public Builder promptV2(String promptV2) {
            this.promptV2 = promptV2;
            return this;
        }

        public Builder receiverPrompt(String receiverPrompt) {
            this.receiverPrompt = receiverPrompt;
            return this;
        }

        public Builder receiverPromptV2(String receiverPromptV2) {
            this.receiverPromptV2 = receiverPromptV2;
            return this;
        }

        public Builder text(String text) {
            this.text = text;
            return this;
        }

        public Builder receiverText(String receiverText) {
            this.receiverText = receiverText;
            return this;
        }

        public Builder notes(String notes) {
            this.notes = notes;
            return this;
        }

        public Builder link(String link) {
            this.link = link;
            return this;
        }

        public Builder receiverLink(String receiverLink) {
            this.receiverLink = receiverLink;
            return this;
        }


        public TransferSuccessTemplate build() {
            TransferSuccessTemplate transferSuccessTemplate = new TransferSuccessTemplate();
            transferSuccessTemplate.setIcon(icon);
            transferSuccessTemplate.setAmount(amount);
            transferSuccessTemplate.setTraxId(traxId);
            transferSuccessTemplate.setPrompt(prompt);
            transferSuccessTemplate.setPromptV2(promptV2);
            transferSuccessTemplate.setReceiverPrompt(receiverPrompt);
            transferSuccessTemplate.setReceiverPromptV2(receiverPromptV2);
            transferSuccessTemplate.setText(text);
            transferSuccessTemplate.setReceiverText(receiverText);
            transferSuccessTemplate.setNotes(notes);
            transferSuccessTemplate.setLink(link);
            transferSuccessTemplate.setReceiverLink(receiverLink);
            return transferSuccessTemplate;
        }
    }
}
