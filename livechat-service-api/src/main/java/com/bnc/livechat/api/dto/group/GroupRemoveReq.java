package com.bnc.livechat.api.dto.group;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.List;

/**
 * @program: livechat-service
 * @description: 群组移除成员请求
 * @author: Huang Ying
 * @create: 2021-11-01 15:18
 **/
public class GroupRemoveReq implements Serializable {

	/**
	 * 群组ID
	 */
	@NotNull
	private String groupId;

	/**
	 * 选中联系人列表
	 */
	@Size(min = 1)
	private List<Long> uidList;

	public String getGroupId() {
		return groupId;
	}

	public void setGroupId(String groupId) {
		this.groupId = groupId;
	}

	public List<Long> getUidList() {
		return uidList;
	}

	public void setUidList(List<Long> uidList) {
		this.uidList = uidList;
	}
}
