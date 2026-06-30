package com.bnc.livechat.api.dto.group;

import java.io.Serializable;

/**
 * @program: livechat-service
 * @description: 创建群组请求
 * @author: Huang Ying
 * @create: 2021-11-01 15:18
 **/
public class GroupVersionResp implements Serializable {

	/**
	 * 群组ID
	 */
	private String groupId;
	/**
	 * 群组版本号
	 */
	private String groupVersion;

	public String getGroupId() {
		return groupId;
	}

	public void setGroupId(String groupId) {
		this.groupId = groupId;
	}

	public String getGroupVersion() {
		return groupVersion;
	}

	public void setGroupVersion(String groupVersion) {
		this.groupVersion = groupVersion;
	}
}
