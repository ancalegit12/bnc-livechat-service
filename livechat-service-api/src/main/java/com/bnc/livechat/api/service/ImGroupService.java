package com.bnc.livechat.api.service;

import com.akulaku.platform.components.base.util.domain.ALResponse;
import com.bnc.livechat.api.dto.group.*;
import com.bnc.livechat.api.dto.group.basic.*;
import com.bnc.livechat.api.dto.message.RedPaketNoticeMessage;
import com.bnc.livechat.api.eum.GroupMemberRoleEnum;
import com.bnc.neith.basic.exception.BybException;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

public interface ImGroupService {


    ALResponse<Void> createPrivateGroup(AddPrivateGroup addPrivateGroup);


    /**
     * @param: request
     * @description: 创建开放群
     * @author: zouxy@akulaku.com
     * @date: 2022/5/18
     */
    ALResponse<Void> createPublicGroup(AddPublicGroup addPublicGroup);


    /**
     * @param: id 群id
     * @param: requestUid 请求者uid
     * @param: fetchMembers 是否返回群成员信息
     * @description: 获取群组元数据
     * @author: zouxy@akulaku.com
     * @date: 2021/10/29
     */
    @Deprecated
    ALResponse<GroupInfo> fetchGroupMetaInfo(String id, Long requestUid, boolean fetchMembers);


    ALResponse<GroupInfo> fetchGroupInfo(GroupBaseRequest request);

    ALResponse<String> fetchGroupVersion(GroupBaseRequest request);

    /**
     * @description: 添加群成员，返回添加成功的成员uid
     * @author: zouxy@akulaku.com
     * @date: 2021/10/29
     */
    ALResponse<List<Long>> addMembers(AddMember addMember);

    /**
     * @description: 加入群聊
     * @author: zouxy@akulaku.com
     * @date: 2021/10/29
     */
    ALResponse<Void> joinGroup(JoinGroup joinGroup);

    /**
     * @description: 移除群成员
     * @author: zouxy@akulaku.com
     * @date: 2021/10/29
     */
    ALResponse<Void> removeMembers(RemoveMember removeMember);

    /**
     * @description: 成员退群
     * @author: zouxy@akulaku.com
     * @date: 2021/10/29
     */
    ALResponse<Void> memberLeaveTheGroup(LeaveGroup leaveGroup);

    /**
     * @param: id 群id
     * @param: owner 群主uid
     * @description: 群主退群并把下一个人设为新群主，只有如果只剩群主一个人，则解散群聊
     * @author: zouxy@akulaku.com
     * @date: 2021/11/1
     */
    ALResponse<Long> ownerLeaveTheGroup(String id, Long owner);

    /**
     * @description: 群主解散群聊
     * @author: zouxy@akulaku.com
     * @date: 2021/11/1
     */
    ALResponse<Void> deleteTheGroup(GroupBaseRequest request);

    /**
     * @description: 修改群名
     * @author: zouxy@akulaku.com
     * @date: 2021/10/29
     */
    ALResponse<String> updateGroupName(UpdateName updateName);

    ALResponse<Void> modifyGroupInfo(GroupInfoModifyReq request);

    /**
     * @description: 查询指定uid对应群组的成员身份
     * @author: zouxy@akulaku.com
     * @date: 2022/6/2
     */
    ALResponse<GroupMemberRoleResp> queryGroupMemberRoles(String id, List<Long> uidList);

    /**
     * @description: 查询指定uid是否是群成员
     * @author: zouxy@akulaku.com
     * @date: 2022/6/17
     */
    default ALResponse<Boolean> isGroupMember(String id, Long uid) {
        return ALResponse.success(queryGroupMemberRoles(id, Collections.singletonList(uid)).getData()
                .getMemberRoles().stream().filter(x -> Objects.equals(x.getUid(), uid)).findAny()
                .map(x -> !x.isNotMember()).orElse(false));
    }

    /**
     * @description: 查询指定uid是否是群主
     * @author: zouxy@akulaku.com
     * @date: 2022/6/17
     */
    default ALResponse<Boolean> isGroupOwner(String id, Long uid) {
        return ALResponse.success(queryGroupMemberRoles(id, Collections.singletonList(uid)).getData()
                .getMemberRoles().stream().filter(x -> Objects.equals(x.getUid(), uid)).findAny()
                .map(x -> !x.isNotMember() && GroupMemberRoleEnum.OWNER.getValue().equals(x.getRole())).orElse(false));
    }

    /**
     * @description: 拉取群成员信息
     * @author: zouxy@akulaku.com
     * @date: 2022/6/7
     */
    ALResponse<FetchMembersResp> fetchGroupMembers(String id, Long requestUid, int offset, int limit);

    ALResponse<Void> updateGroupMaxNumber(String groupId, Long uid, Integer maxNumber);
}
