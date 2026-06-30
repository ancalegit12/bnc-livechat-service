package com.bnc.livechat.api.dto.open;

import com.google.common.base.Objects;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Set;

public class BatchAddFriendsRequest implements Serializable {
    @NotNull
    private Long uid;
    @NotNull
    private Set<Friend> friends;
    private String languageId;

    public Long getUid() {
        return uid;
    }

    public void setUid(Long uid) {
        this.uid = uid;
    }

    public Set<Friend> getFriends() {
        return friends;
    }

    public void setFriends(Set<Friend> friends) {
        this.friends = friends;
    }

    public String getLanguageId() {
        return languageId;
    }

    public void setLanguageId(String languageId) {
        this.languageId = languageId;
    }

    public  static class Friend implements Serializable {
        private Long uid;
        private String remark;

        public Long getUid() {
            return uid;
        }

        public void setUid(Long uid) {
            this.uid = uid;
        }

        public String getRemark() {
            return remark;
        }

        public void setRemark(String remark) {
            this.remark = remark;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }
            Friend friend = (Friend) o;
            return Objects.equal(uid, friend.uid);
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(uid);
        }

        @Override
        public String toString() {
            return "Friend{" +
                    "uid=" + uid +
                    ", remark='" + remark + '\'' +
                    '}';
        }
    }

    @Override
    public String toString() {
        return "BatchAddFriendsRequest{" +
                "uid=" + uid +
                ", friends=" + friends +
                ", languageId='" + languageId + '\'' +
                '}';
    }
}
