package com.bnc.livechat.api.dto.group;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @description: 群成员信息查询
 * @author: Huang Ying
 **/
public class GroupMemberProfileReq implements Serializable {
    @NotNull
    private String groupId;

    private String bncAccount;

    private Long toUserId;

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public String getBncAccount() {
        return bncAccount;
    }

    public void setBncAccount(String bncAccount) {
        this.bncAccount = bncAccount;
    }

    public Long getToUserId() {
        return toUserId;
    }

    public void setToUserId(Long toUserId) {
        this.toUserId = toUserId;
    }
}
