package com.bnc.livechat.api.dto.open;




public class ActivityMessageRequest extends MessageRequest {
    private boolean sendBothSides = true;

    private String image;

    private String link;

    public boolean isSendBothSides() {
        return sendBothSides;
    }

    public void setSendBothSides(boolean sendBothSides) {
        this.sendBothSides = sendBothSides;
    }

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

    @Override
    public String toString() {
        return "ActivityMessageRequest{" +
                "sendBothSides=" + sendBothSides +
                ", image='" + image + '\'' +
                ", link='" + link + '\'' +
                "} " + super.toString();
    }
}
