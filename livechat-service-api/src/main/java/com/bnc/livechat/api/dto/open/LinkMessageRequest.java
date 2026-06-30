package com.bnc.livechat.api.dto.open;

public class LinkMessageRequest extends MessageRequest {
    private String image;

    private String link;

    private String receiverLink;

    private String content;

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

    public String getReceiverLink() {
        return receiverLink;
    }

    public void setReceiverLink(String receiverLink) {
        this.receiverLink = receiverLink;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    @Override
    public String toString() {
        return "LinkMessageRequest{" +
                "image='" + image + '\'' +
                ", link='" + link + '\'' +
                ", receiverLink='" + receiverLink + '\'' +
                ", content='" + content + '\'' +
                "} " + super.toString();
    }
}
