package com.bnc.livechat.api.dto.group;


import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.io.Serializable;

/**
 * @description: 开放创建群组请求
 **/
public class PublicGroupAddReq implements Serializable {

	/**
	 * 群组名称，为空自动生成
	 */
	@NotNull
	@Pattern(regexp = "^[^\\<\\>\\\\]+$", message = "m_8001")
	private String groupName;

	@NotNull
	private String groupTopic;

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

	@Override
	public String toString() {
		return "PublicGroupAddReq{" +
				"groupName='" + groupName + '\'' +
				", groupTopic='" + groupTopic + '\'' +
				'}';
	}
}
