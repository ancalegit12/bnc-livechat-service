package com.bnc.livechat.api.dto.group;

import com.bnc.livechat.api.dto.client.Payload;
import com.bnc.livechat.api.dto.client.UserInfoResponse;

import java.io.Serializable;

/**
 * @program: livechat-service
 * @description: 创建群组请求
 * @author: Huang Ying
 * @create: 2021-11-01 15:18
 **/
public class GroupSimpleDetailResp implements Serializable {

	/**
	 * 群组ID
	 */
	private String groupId;
	/**
	 * 群组类型
	 */
	private Byte groupType;
	/**
	 * 群组版本号
	 */
	private String groupVersion;
	/**
	 * 群主uid
	 */
	private Long owner;
	/**
	 * 群组名称
	 */
	private String groupName;
	/**
	 * 群组分类
	 */
	private String groupTopic;

	/**
	 * 群组分类
	 */
	private String groupTopicName;

	/**
	 * 群组简介
	 */
	private String groupIntroduction;

	/**
	 * 是否是默认群名
	 */
	private boolean defaultName = false;
	/**
	 * 群组人数
	 */
	private Integer memberTotal;
	/**
	 * 当前操作人员在群组的身份：Owner(群主)，Admin(群管理员)，Member(普通群成员），NotMember(非群成员)
	 */
	private String role;
	/**
	 * 群聊菜单
	 */
	private String menu;

	/**
	 * 用户信息
	 */
	private UserInfoResponse user;

	private Payload payload;

	public String getGroupId() {
		return groupId;
	}

	public void setGroupId(String groupId) {
		this.groupId = groupId;
	}

	public Byte getGroupType() {
		return groupType;
	}

	public void setGroupType(Byte groupType) {
		this.groupType = groupType;
	}

	public String getGroupVersion() {
		return groupVersion;
	}

	public void setGroupVersion(String groupVersion) {
		this.groupVersion = groupVersion;
	}

	public Long getOwner() {
		return owner;
	}

	public void setOwner(Long owner) {
		this.owner = owner;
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

	public String getGroupTopicName() {
		return groupTopicName;
	}

	public void setGroupTopicName(String groupTopicName) {
		this.groupTopicName = groupTopicName;
	}

	public String getGroupIntroduction() {
		return groupIntroduction;
	}

	public void setGroupIntroduction(String groupIntroduction) {
		this.groupIntroduction = groupIntroduction;
	}

	public boolean isDefaultName() {
		return defaultName;
	}

	public void setDefaultName(boolean defaultName) {
		this.defaultName = defaultName;
	}

	public Integer getMemberTotal() {
		return memberTotal;
	}

	public void setMemberTotal(Integer memberTotal) {
		this.memberTotal = memberTotal;
	}

	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
	}

	public String getMenu() {
		return menu;
	}

	public void setMenu(String menu) {
		this.menu = menu;
	}

	public UserInfoResponse getUser() {
		return user;
	}

	public void setUser(UserInfoResponse user) {
		this.user = user;
	}

	public Payload getPayload() {
		return payload;
	}

	public void setPayload(Payload payload) {
		this.payload = payload;
	}
}
