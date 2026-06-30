package com.bnc.livechat.server.manager;

import com.bnc.livechat.api.dto.message.RedPacketGroupMsgReq;
import com.bnc.livechat.api.dto.message.RedPacketShareMsgReq;
import com.bnc.livechat.api.dto.message.RedPaketNoticeMessage;
import com.bnc.neith.basic.exception.BybException;

import java.util.List;

public interface InstantMessageManager {

   void sendOpenAccountGroupNotice(String id, Long requestUid, List<String> names);

   void sendShareGroupNotice(String id, Long requestUid, List<Long> targets);

   /**
    * 发送群系统消息
    * 场景：群内成员邀请好友进群
    * @param id 群组ID
    * @param requestUid 操作人uid
    * @param targets 群组新成员的uid列表
    */
   void sendGroupAddMemberNotice(String id, Long requestUid, List<Long> targets);

   /**
    * 发送群系统消息
    * 场景：加入开放群组
    * @param id 群组ID
    * @param memberUid 新成员uid
    * @param nickName 新成员昵称
    */
   void sendGroupJoinNotice(String id, Long memberUid, String nickName);

   /**
    * 发送群系统消息
    * 场景：群内踢除成员出群
    * @param id 群组ID
    * @param requestUid 操作人uid
    * @param targets 群组新成员的uid列表
    */
   void sendGroupRemoveMemberNotice(String id, Long requestUid, List<Long> targets);

   /**
    * 发送群系统消息
    * 场景：单人退出群组
    * @param id 群组ID
    * @param ownerUid 群主uid
    * @param nickName 退群成员昵称
    */
   void sendGroupQuitNotice(String id, Long ownerUid, String nickName);

   void sendGroupRedPacketMessage(RedPacketGroupMsgReq req);

   void sendGroupRedPaketShareMessage(RedPacketShareMsgReq req);

   void sendRedPaketNoticeMessage(RedPaketNoticeMessage message) throws BybException;
}
