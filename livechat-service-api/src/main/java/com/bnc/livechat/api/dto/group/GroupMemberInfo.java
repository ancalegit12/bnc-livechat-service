package com.bnc.livechat.api.dto.group;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @program: livechat-service
 * @description: 创建群组时成员参数
 * @author: Huang Ying
 * @create: 2021-11-01 15:20
 **/
public class GroupMemberInfo implements Serializable {

	/**
	 * 选中联系人手机号
	 */
	@NotNull
	private String phoneNumber;
	/**
	 * 联系人名称
	 */
	@NotNull
	private String name;

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	@Override
	public String toString() {
		return "GroupMemberInfo{" +
				"phoneNumber='" + phoneNumber + '\'' +
				", name='" + name + '\'' +
				'}';
	}
}
