package com.bnc.livechat.api.dto;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 常用联系人信息
 *
 * @author huangying
 */
public class ContactsQueryPageReq implements Serializable {

	private static final long serialVersionUID = 1L;

	@NotNull(message = "uid can not be null")
	private Long uid;
	/**
	 * 联系人业务类型：1 历史转账 2 记账好友 3 上级用户 4 邀请用户(下级用户) 5 红包领取关系(群聊红包和斋月红包，不包含AA收款)
	 */
	private Integer userType;

	private Integer currentPage = 1;
	private Integer pageSize = 20;

	public Long getUid() {
		return uid;
	}

	public void setUid(Long uid) {
		this.uid = uid;
	}

	public Integer getUserType() {
		return userType;
	}

	public void setUserType(Integer userType) {
		this.userType = userType;
	}

	public Integer getCurrentPage() {
		return currentPage;
	}

	public void setCurrentPage(Integer currentPage) {
		this.currentPage = currentPage;
	}

	public Integer getPageSize() {
		return pageSize;
	}

	public void setPageSize(Integer pageSize) {
		this.pageSize = pageSize;
	}
}
