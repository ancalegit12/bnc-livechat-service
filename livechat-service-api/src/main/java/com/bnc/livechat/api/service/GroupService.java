package com.bnc.livechat.api.service;

import com.akulaku.platform.components.base.util.domain.ALResponse;
import com.bnc.livechat.api.dto.group.*;

import java.util.List;

/**
 * 群聊接口
 *
 * @author huangying1
 */
public interface GroupService {

	/**
	 * 创建群组
	 *
	 * @param uid 当前操作人UID
	 * @param req
	 * @return
	 */
	ALResponse<GroupAddResp> addGroup(Long uid, GroupAddReq req);

	ALResponse<GroupAddResp> addPublicGroup(Long uid, PublicGroupAddReq req);
	/**
	 * 群组简要信息查询
	 *
	 * @param uid 当前操作人UID
	 * @param req
	 * @return
	 */
	ALResponse<GroupSimpleDetailResp> groupSimpleDetail(Long uid, GroupDetailReq req);

	/**
	 * 群组版本号信息查询
	 *
	 * @param uid 当前操作人UID
	 * @param req
	 * @return
	 */
	ALResponse<GroupVersionResp> groupVersion(Long uid, GroupDetailReq req);

	/**
	 * 群组信息查询
	 *
	 * @param uid 当前操作人UID
	 * @param req
	 * @return
	 */
	@Deprecated
	ALResponse<GroupDetailResp> groupDetail(Long uid, GroupDetailReq req);

	/**
	 * 群组添加成员
	 *
	 * @param uid 当前操作人UID
	 * @param req
	 * @return
	 */
	ALResponse<Void> addMembers(Long uid, GroupModifyReq req);

	/**
	 * 群组移除成员
	 *
	 * @param uid 当前操作人UID
	 * @param req
	 * @return
	 */
	ALResponse<Void> removeMembers(Long uid, GroupRemoveReq req);

	/**
	 * 群成员信息
	 * @return
	 */
	ALResponse<GroupMemberProfile> getGroupMemberProfile(Long uid, GroupMemberProfileReq request);

	/**
	 * 退群操作
	 *
	 * @param uid 当前操作人UID
	 * @param req
	 * @return
	 */
	ALResponse<Void> groupQuit(Long uid, GroupDetailReq req);

	/**
	 * 退群操作
	 *
	 * @param uid 当前操作人UID
	 * @return
	 */
	ALResponse<Boolean> checkUidWhite(Long uid, byte bizType);

	/**
	 * 修改群名操作
	 *
	 * @param uid 当前操作人UID
	 * @param req
	 * @return
	 */
	ALResponse<Void> groupModify(Long uid, GroupInfoModifyReq req);


	/**
	 *  群成员手机号
	 *  临时方案接口，限制每个uid请求的请求次数
	 * @param uid 当前操作人UID
	 * @return
	 */
	ALResponse<?> getGroupMemberPhoneNum(Long uid, GroupMemberProfileReq request);

	/**
	 * 根据群分类id，获取分类信息，支持国际化
	 */
	GroupTopicInfo getGroupTopicInfo(Long id, String language);

	/**
	 * 获取群组
	 */
	ALResponse<List<GroupSearchResp>> groupSearch(Long id, String language, GroupSearchReq request);

	/**
	 * 修改群组分类
	 */
	ALResponse<Void> modifyGroupTopic(GroupInfoModifyReq request);

	/**
	 * 修改群组简介
	 */
	ALResponse<Void> modifyGroupIntroduction(GroupInfoModifyReq request);

	/**
	 * 加入开放群
	 */
	ALResponse<Void> joinPublicGroup(PublicGroupJoinReq request);

	/**
	 * 查询群成员身份
	 */
	ALResponse<GroupMemberRoleResp> getGroupMemberRole(GroupMemberRoleReq request);

	/**
	 * 查询群组是否已满，目前只能查询开放群，查询私密群报错
	 */
	ALResponse<Boolean> memberOverflow(String groupId);

	/**
	 * 分页查询群组成员信息
	 */
	ALResponse<GroupMemberListResp> getGroupMembers(GroupMemberListReq request);
}
