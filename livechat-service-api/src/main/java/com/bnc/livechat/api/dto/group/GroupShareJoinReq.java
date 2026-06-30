package com.bnc.livechat.api.dto.group;


import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @description: 加入群聊请求
 **/
public class GroupShareJoinReq implements Serializable {
    /**
     * 群组ID
     */
    @NotNull
    private String groupId;
    /**
     * 分享人uid
     */
    @NotNull
    private Long shareUid;

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public Long getShareUid() {
        return shareUid;
    }

    public void setShareUid(Long shareUid) {
        this.shareUid = shareUid;
    }

    @Override
    public String toString() {
        return "GroupShareJoinReq{" +
                "groupId='" + groupId + '\'' +
                ", shareUid=" + shareUid +
                '}';
    }
}
