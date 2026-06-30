package com.bnc.livechat.api.dto;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @program: livechat-service
 * @description: 好友联系人请求类
 * @author: Huang Ying
 * @create: 2021-07-19 14:46
 **/
public class FriendUpdateReq implements Serializable {

	/**
	 * 对方手机号
	 */
	@NotNull
	private String oppositePhone;
	/**
	 * 对方姓名备注
	 */
	private String oppositeNameNotes;
	/**
	 * 对方头像
	 */
	private String avatar;
	/**
	 * 可用状态：0不可用，1可用
	 */
	private Byte friendStatus;

	/**
	 * 好友关系 0-无关系 1-情侣，2-家人，3-基友，4-闺蜜，5-同事
	 */
	private Integer relationshipType;

	public String getOppositePhone() {
		return oppositePhone;
	}

	public void setOppositePhone(String oppositePhone) {
		this.oppositePhone = oppositePhone;
	}

	public String getOppositeNameNotes() {
		return oppositeNameNotes;
	}

	public void setOppositeNameNotes(String oppositeNameNotes) {
		this.oppositeNameNotes = oppositeNameNotes;
	}

	public String getAvatar() {
		return avatar;
	}

	public void setAvatar(String avatar) {
		this.avatar = avatar;
	}

	public Byte getFriendStatus() {
		return friendStatus;
	}

	public void setFriendStatus(Byte friendStatus) {
		this.friendStatus = friendStatus;
	}

	public Integer getRelationshipType() {
		return relationshipType;
	}

	public void setRelationshipType(Integer relationshipType) {
		this.relationshipType = relationshipType;
	}
}
