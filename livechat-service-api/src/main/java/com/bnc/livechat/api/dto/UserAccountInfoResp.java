package com.bnc.livechat.api.dto;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.io.Serializable;


/**
 * 批量查询用户信息
 * @author huangying1
 */
public class UserAccountInfoResp implements Serializable {

	private static final long serialVersionUID = -7494389702997348248L;

	private String phoneNumber;
	/**
	 * 是否开户
	 */
	private Boolean hasBncAccount;
	/**
	 * 是否注册
	 */
	private Boolean isRegistered;
	/**
	 * 是否为好友
	 */
	private Boolean isFriends;

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public Boolean getHasBncAccount() {
		return hasBncAccount;
	}

	public void setHasBncAccount(Boolean hasBncAccount) {
		this.hasBncAccount = hasBncAccount;
	}

	public Boolean getRegistered() {
		return isRegistered;
	}

	public void setRegistered(Boolean registered) {
		isRegistered = registered;
	}

	public Boolean getFriends() {
		return isFriends;
	}

	public void setFriends(Boolean friends) {
		isFriends = friends;
	}

	@Override
	public String toString() {
		return ToStringBuilder.reflectionToString(this, ToStringStyle.SHORT_PREFIX_STYLE);
	}
}
