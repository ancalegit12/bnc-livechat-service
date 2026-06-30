package com.bnc.livechat.api.dto.group;



import com.bnc.livechat.api.dto.group.basic.GroupBaseRequest;

import javax.validation.constraints.Pattern;
import java.io.Serializable;

/**
 * @program: livechat-service
 * @description: 群组信息修改请求
 * @author: Huang Ying
 * @create: 2021-11-01 15:18
 **/
public class GroupInfoModifyReq extends GroupBaseRequest implements Serializable {
	private Long uid;
	/**
	 * 群组名称
	 */
	@Pattern(regexp = "^[^\\<\\>\\\\]+$", message = "m_8001")
	private String groupName;

	private String groupTopic;

	private String groupIntroduction;

	public Long getUid() {
		return uid;
	}

	public void setUid(Long uid) {
		this.uid = uid;
	}
	public String getGroupName() {
		return groupName;
	}

	public void setGroupName(String groupName) {
		this.groupName = groupName;
	}

	public String getGroupTopic() {
		return groupTopic;
	}

	public void setGroupTopic(String groupTopic) {
		this.groupTopic = groupTopic;
	}

	public String getGroupIntroduction() {
		return groupIntroduction;
	}

	public void setGroupIntroduction(String groupIntroduction) {
		this.groupIntroduction = groupIntroduction;
	}
}
