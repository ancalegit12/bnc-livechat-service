package com.bnc.livechat.api.dto.group;


import java.io.Serializable;


public class PublicGroupJoinReq implements Serializable {
	private Long uid;
	private String groupId;

	public Long getUid() {
		return uid;
	}

	public void setUid(Long uid) {
		this.uid = uid;
	}

	public String getGroupId() {
		return groupId;
	}

	public void setGroupId(String groupId) {
		this.groupId = groupId;
	}

	@Override
	public String toString() {
		return "PublicGroupJoinReq{" +
				"uid=" + uid +
				", groupId='" + groupId + '\'' +
				'}';
	}
}
