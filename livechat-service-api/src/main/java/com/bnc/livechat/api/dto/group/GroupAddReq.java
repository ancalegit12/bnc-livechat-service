package com.bnc.livechat.api.dto.group;


import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.List;

/**
 * @program: livechat-service
 * @description: 创建群组请求
 * @author: Huang Ying
 * @create: 2021-11-01 15:18
 **/
public class GroupAddReq implements Serializable {

	/**
	 * 群组名称，为空自动生成
	 */
	//@NotNull
	//@Length(max = 30, message = "m_8002")
	@Pattern(regexp = "^[^\\<\\>\\\\]+$", message = "m_8001")
	private String groupName;

	/**
	 * 选中联系人列表
	 * 内容为手机号+昵称
	 */
	@Size(min = 1)
	private List<GroupMemberInfo> phoneList;

	public String getGroupName() {
		return groupName;
	}

	public void setGroupName(String groupName) {
		this.groupName = groupName;
	}

	public List<GroupMemberInfo> getPhoneList() {
		return phoneList;
	}

	public void setPhoneList(List<GroupMemberInfo> phoneList) {
		this.phoneList = phoneList;
	}
}
