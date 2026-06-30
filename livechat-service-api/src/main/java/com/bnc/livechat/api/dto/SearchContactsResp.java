package com.bnc.livechat.api.dto;

import java.io.Serializable;

/**
 * @author 刘亚楼
 * @date 2021/6/14
 */
public class SearchContactsResp implements Serializable {

	private static final long serialVersionUID = 6589889018767974294L;

	/**
	 * 收款账户
	 */
	private String receiverAccount;

	/**
	 * 收款账户类型：1-银行卡号，2-手机号
	 */
	private Byte receiverAccountType;
	/**
	 * 收款账户名称
	 */
	private String receiverAccountName;
	/**
	 * 好友昵称，不作加敏处理   
	 */
	private String receiverNickName;
	/**
	 * 好友备注，不作加敏处理
	 */
	private String receiverNotes;
	/**
	 * 好友头像
	 */
	private String receiverAvatar;
	/**
	 * 手机号国际前缀
	 */
	private String countryCode;

	/**
	 * bnc的用户账号
	 */
	private String bncAccount;
	/**
	 * 会员标识
	 */
	private MembershipDetail membership;

	public String getReceiverAccount() {
		return receiverAccount;
	}

	public void setReceiverAccount(String receiverAccount) {
		this.receiverAccount = receiverAccount;
	}

	public Byte getReceiverAccountType() {
		return receiverAccountType;
	}

	public void setReceiverAccountType(Byte receiverAccountType) {
		this.receiverAccountType = receiverAccountType;
	}

	public String getReceiverAccountName() {
		return receiverAccountName;
	}

	public void setReceiverAccountName(String receiverAccountName) {
		this.receiverAccountName = receiverAccountName;
	}

	public String getReceiverNickName() {
		return receiverNickName;
	}

	public void setReceiverNickName(String receiverNickName) {
		this.receiverNickName = receiverNickName;
	}

	public String getReceiverAvatar() {
		return receiverAvatar;
	}

	public void setReceiverAvatar(String receiverAvatar) {
		this.receiverAvatar = receiverAvatar;
	}

	public String getCountryCode() {
		return countryCode;
	}

	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}

	public String getReceiverNotes() {
		return receiverNotes;
	}

	public void setReceiverNotes(String receiverNotes) {
		this.receiverNotes = receiverNotes;
	}

	public String getBncAccount() {
		return bncAccount;
	}

	public void setBncAccount(String bncAccount) {
		this.bncAccount = bncAccount;
	}

	public MembershipDetail getMembership() {
		return membership;
	}

	public void setMembership(MembershipDetail membership) {
		this.membership = membership;
	}

	@Override
	public String toString() {
		return "SearchContactsResp{" +
				"receiverAccount='" + receiverAccount + '\'' +
				", receiverAccountType=" + receiverAccountType +
				", receiverAccountName='" + receiverAccountName + '\'' +
				", receiverNickName='" + receiverNickName + '\'' +
				", bncAccount='" + bncAccount + '\'' +
				'}';
	}
}
