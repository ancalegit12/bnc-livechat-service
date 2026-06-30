package com.bnc.livechat.api.dto.group;

import java.io.Serializable;
import java.util.List;

/**
 * @program: livechat-service
 * @description: 创建群组请求
 * @author: Huang Ying
 * @create: 2021-11-01 15:18
 **/
public class GroupDetailResp implements Serializable {

	/**
	 * 群组ID
	 */
	private String groupId;
	/**
	 * 群组类型
	 */
	private Byte groupType;
	/**
	 * 群组名称
	 */
	private String groupName;
	/**
	 * 群组头像
	 */
	private String avatar;
	/**
	 * 群组版本号
	 */
	private String groupVersion;
	/**
	 * 当前操作人员在群组的身份：Owner(群主)，Admin(群管理员)，Member(普通群成员），NotMember(非群成员)
	 */
	private String role;
	/**
	 * 群组分类id
	 */
	private String groupTopic;

	/**
	 * 群组分类名称
	 */
	private String groupTopicName;

	/**
	 * 群组简介
	 */
	private String groupIntroduction;
	/**
	 * 群组人数
	 */
	private Integer memberTotal;
	/**
	 * 群组成员列表
	 */
	private List<GroupMemberProfile> members;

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

	public String getGroupName() {
		return groupName;
	}

	public void setGroupName(String groupName) {
		this.groupName = groupName;
	}

	public String getAvatar() {
		return avatar;
	}

	public void setAvatar(String avatar) {
		this.avatar = avatar;
	}

	public String getGroupVersion() {
		return groupVersion;
	}

	public void setGroupVersion(String groupVersion) {
		this.groupVersion = groupVersion;
	}

	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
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

	public Integer getMemberTotal() {
		return memberTotal;
	}

	public void setMemberTotal(Integer memberTotal) {
		this.memberTotal = memberTotal;
	}

	public List<GroupMemberProfile> getMembers() {
		return members;
	}

	public void setMembers(List<GroupMemberProfile> members) {
		this.members = members;
	}

	@Override
	public String toString() {
		return "GroupDetailResp{" +
				"groupId='" + groupId + '\'' +
				", groupName='" + groupName + '\'' +
				", avatar='" + avatar + '\'' +
				", groupVersion='" + groupVersion + '\'' +
				", role='" + role + '\'' +
				", groupTopic='" + groupTopic + '\'' +
				", groupTopicName='" + groupTopicName + '\'' +
				", groupIntroduction='" + groupIntroduction + '\'' +
				", memberTotal=" + memberTotal +
				", members=" + members +
				'}';
	}
}
