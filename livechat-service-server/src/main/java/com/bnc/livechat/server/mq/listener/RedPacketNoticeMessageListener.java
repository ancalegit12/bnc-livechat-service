package com.bnc.livechat.server.mq.listener;

import com.akulaku.platform.components.base.util.domain.ALResponse;
import com.akulaku.platform.components.mq.annotations.AlMQConsumer;
import com.akulaku.platform.components.mq.common.consumer.MQMessageResponse;
import com.akulaku.platform.components.mq.constants.MQMessageStatus;
import com.akulaku.platform.components.mq.constants.MQType;
import com.akulaku.platform.components.serviceframework.client.annotations.ALClient;
import com.alibaba.fastjson.JSON;
import com.bnc.es.api.search.SearchRsp;
import com.bnc.es.api.search.SearchUserHit;
import com.bnc.es.api.service.es.EsService;
import com.bnc.livechat.api.constant.MqConstant;
import com.bnc.livechat.api.dto.group.GroupMemberProfile;
import com.bnc.livechat.api.dto.group.basic.AddMember;
import com.bnc.livechat.api.dto.group.basic.AddPrivateGroup;
import com.bnc.livechat.api.dto.message.GroupChatCreatedEvent;
import com.bnc.livechat.api.dto.message.RedPacketGroupMsgReq;
import com.bnc.livechat.api.dto.message.RedPacketShareMsgReq;
import com.bnc.livechat.api.dto.message.RedPaketNoticeMessage;
import com.bnc.livechat.api.eum.GroupChatCreatedSource;
import com.bnc.livechat.api.service.GroupService;
import com.bnc.livechat.api.service.ImGroupService;
import com.bnc.livechat.api.service.ImService;
import com.bnc.livechat.red.packet.api.biz.RedPacketCommonBiz;
import com.bnc.livechat.red.packet.api.constant.OpenPacketSourceEnum;
import com.bnc.livechat.red.packet.api.constant.RedPacketSendTargetEnum;
import com.bnc.livechat.red.packet.api.constant.RedPacketTypeEnum;
import com.bnc.livechat.red.packet.api.core.IdFactory;
import com.bnc.livechat.red.packet.api.dto.RedPacketInfoQueryReq;
import com.bnc.livechat.red.packet.api.dto.RedPacketInfoSimpleQueryResp;
import com.bnc.livechat.red.packet.api.service.RedPacketService;
import com.bnc.livechat.server.manager.InstantMessageManager;
import com.bnc.livechat.server.mq.GroupChatCreatedEventSender;
import com.bnc.neith.basic.exception.BybException;
import com.bnc.neith.cache.redis.RedisManager;
import com.bnc.neith.cache.redis.util.RedisLockUtil;
import com.byb.api.constant.FieldConstants;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.text.MessageFormat;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;


@Component
@Slf4j
public class RedPacketNoticeMessageListener {
    private static final Logger LOGGER = LoggerFactory.getLogger(RedPacketNoticeMessageListener.class);

    @Resource
    private ImGroupService imGroupService;

    @Resource
    private ImService imService;

    @ALClient(timeout = FieldConstants.RPC_TIME_OUT)
    private RedPacketService redPacketService;

    @ALClient(timeout = FieldConstants.RPC_TIME_OUT)
    private EsService esService;

    @Resource
    private RedisManager redisManager;

    @Resource
    private GroupService groupService;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Resource
    private GroupChatCreatedEventSender groupChatCreatedEventSender;

    @Resource
    private InstantMessageManager instantMessageManager;

    /**
     * 建群锁key
     */
    private static final String CREATE_GROUP_LOCK_PRE = "CREATE_GROUP_LOCK";

    /**
     * 当前群容量key
     */
    private static final String CREATE_GROUP_CUR_SIZE_PRE = "CREATE_GROUP_CUR_SIZE";

    /**
     * 当前群uid集合key
     */
    private static final String CREATE_GROUP_SET_PRE = "CREATE_GROUP_SET";

    /**
     * 红包封面ID缓存前缀
     */
    static final String RED_PACKET_COVER = "RED_PACKET_COVER_";

    // 红包间隔时间 25h
    @Value("${red.packet.expired.interval}")
    private Long RED_PACKET_EXPIRED_INTERVAL = 90000000L;

    // 等待建群完成时间 2s
    @Value("${red.packet.wait.create.interval}")
    private Long WAIT_4_CREATE_GROUP_INTERVAL = 2000L;

    // 最低建群容量
    @Value("${red.packet.min.create.capacity:2}")
    private Long CREATE_GROUP_MIN_CAPACITY = 2L;

    /**
     * 处理红包群提示消息
     *
     * @param request
     * @return
     */
    @AlMQConsumer(topic = MqConstant.RED_PACKET_NOTICE_TOPIC, consumerGroup = MqConstant.RED_PACKET_NOTICE_GROUP, mqType = MQType.ROCKETMQ)
    public MQMessageStatus handleMessage(MQMessageResponse<RedPaketNoticeMessage> request) {

        if (Objects.isNull(request) || Objects.isNull(request.getMsgs())) {
            LOGGER.warn("Message body is null, can not do anything!");
            return MQMessageStatus.SUCCESS;
        }
        LOGGER.info("Receiving RedPaketNoticeMessage:{}", request.getMsgs());

        RedPaketNoticeMessage message = request.getMsgs();

        if (message.getUid() == null || message.getPacketId() == null
                || Objects.isNull(message.getScene()) || Objects.isNull(message.getPacketType())) {
            LOGGER.warn("Message missing params!");
            return MQMessageStatus.SUCCESS;
        }

        RedPaketNoticeMessage msgs = request.getMsgs();
        Long packetId = msgs.getPacketId();
        Integer contactType = msgs.getContactType();
        Integer source = msgs.getSource();

        // 过期不再处理
        if (isRedPacketExpire(IdFactory.retrieveTimestampFromId(packetId))) {
            LOGGER.error("red packet message expire,not handle message, request = {}", request);
            return MQMessageStatus.SUCCESS;
        }

        // 分享红包领取消息处理
        if (shallHandleSharedRedPacket(contactType, source)) {
            return handleOutSideAcceptedRedPacketMessage(request);
        }

        try {
            switch (Objects.requireNonNull(RedPacketTypeEnum.of(message.getPacketType()))) {
                case GROUP:
                case RAMADAN_ANGPAO: {
                    instantMessageManager.sendRedPaketNoticeMessage(message);
                    break;
                }
                case SINGLE: {
                    imService.sendRedPaketNoticeMessage(message);
                    break;
                }
                default:
                    break;
            }
        } catch (Exception e) {
            LOGGER.error(String.format("Failed to process Red Paket Notice Message original message->%s", request), e);
            return MQMessageStatus.FAILED;
        }

        return MQMessageStatus.SUCCESS;
    }

    /**
     * 处理红包群提示消息
     *
     * @param request
     * @return
     */
    public MQMessageStatus handleOutSideAcceptedRedPacketMessage(MQMessageResponse<RedPaketNoticeMessage> request) {
        LOGGER.info("create group accept message, message = {}", request);
        RedPaketNoticeMessage msgs = request.getMsgs();
        Long packetId = msgs.getPacketId();
        Long uid = msgs.getUid();
        Long ownerUid = msgs.getOwner();
        Integer contactType = msgs.getContactType();
        if (Objects.equals(uid, ownerUid)) {
            LOGGER.info("createGroup refuse, accepted is sender, request = {}", request);
            return MQMessageStatus.SUCCESS;
        }

        // 建群
        if (needCreateGroup(contactType)) {
            boolean noCreatedGroup = noCreatedGroup(packetId);
            if (noCreatedGroup) {
                redisTemplate.opsForSet().add(getCreateGroupCurSetKey(packetId), JSON.toJSONString(msgs));
                Long incAfterCapacity = redisTemplate.opsForSet().size(getCreateGroupCurSetKey(packetId));
                if(Objects.equals(incAfterCapacity, 1L)) {
                    redisTemplate.expire(getCreateGroupCurSetKey(packetId), 24, TimeUnit.HOURS);
                }
                if (incAfterCapacity < CREATE_GROUP_MIN_CAPACITY) {
                    LOGGER.info("[handleOutSideAcceptedRedPacketMessage] add to redis list, uid = {}, incAfterCapacity = {}, CREATE_GROUP_MIN_CAPACITY = {}",
                            uid, incAfterCapacity, CREATE_GROUP_MIN_CAPACITY);
                    return MQMessageStatus.SUCCESS;

                    // 建群
                } else if (Objects.equals(CREATE_GROUP_MIN_CAPACITY, incAfterCapacity)) {
                    RedisLockUtil.tryLock(redisTemplate, getCreateGroupLockKey(packetId), packetId.toString(), 8);
                    if (!createGroup(request)) {
                        RedisLockUtil.releaseLock(redisTemplate, getCreateGroupLockKey(packetId), packetId.toString());
                        return MQMessageStatus.FAILED;
                    } else {
                        RedisLockUtil.releaseLock(redisTemplate, getCreateGroupLockKey(packetId), packetId.toString());
                        return MQMessageStatus.SUCCESS;
                    }

                    // 等待建群
                } else {
                    int retryTimes = 0;
                    while (retryTimes < 3 && noCreatedGroup) {

                        // 如果拿到锁但是又没建好群，可能是上次失败
                        if (RedisLockUtil.tryLock(redisTemplate, getCreateGroupLockKey(packetId), packetId.toString(), 8) && noCreatedGroup) {
                            if (!createGroup(request)) {
                                RedisLockUtil.releaseLock(redisTemplate, getCreateGroupLockKey(packetId), packetId.toString());
                                return MQMessageStatus.FAILED;
                            } else {
                                RedisLockUtil.releaseLock(redisTemplate, getCreateGroupLockKey(packetId), packetId.toString());
                                return MQMessageStatus.SUCCESS;
                            }

                        }
                        sleep(WAIT_4_CREATE_GROUP_INTERVAL);
                        retryTimes++;
                        noCreatedGroup = noCreatedGroup(packetId);
                    }
                    if (noCreatedGroup) {
                        LOGGER.error("wait to create group too long, retryTimes = {}, request = {}", retryTimes, request);
                        return MQMessageStatus.FAILED;
                    }
                }
            }
        }

        // 进群
        if (!joinGroup(request)) {
            return MQMessageStatus.FAILED;
        }
        return MQMessageStatus.SUCCESS;
    }

    /**
     * 没建好群
     *
     * @param packetId
     * @return
     */
    private boolean noCreatedGroup(Long packetId) {
        return Objects.isNull(redisTemplate.opsForValue().get(RedPacketCommonBiz.getCreateGroupKey(packetId)));
    }

    /**
     * 需要建群
     *
     * @param contactType
     * @return
     */
    private boolean needCreateGroup(Integer contactType) {
        return Objects.equals(contactType, RedPacketSendTargetEnum.WHATSAPP.getValue());
    }

    /**
     * 建群
     *
     * @param request
     * @return
     */
    private boolean createGroup(MQMessageResponse<RedPaketNoticeMessage> request) {
        Instant start = Instant.now();
        RedPaketNoticeMessage msgs = request.getMsgs();
        Long packetId = msgs.getPacketId();
        RedPacketInfoSimpleQueryResp simpleRedPacketInfo = null;
        List<RedPaketNoticeMessage> messages = null;

        // 建群
        try {
            RedPacketInfoQueryReq queryReq = new RedPacketInfoQueryReq();
            queryReq.setPacketId(packetId);
            simpleRedPacketInfo = redPacketService.getRedPacketSimpleInfoByPacketId(queryReq).getData();
            Long senderUid = simpleRedPacketInfo.getUid();
            messages = redisTemplate.opsForSet().members(getCreateGroupCurSetKey(packetId)).stream()
                    .map(m->JSON.parseObject(m.toString(), RedPaketNoticeMessage.class))
                    .collect(Collectors.toList());
            List<Long> uids = messages.stream().map(RedPaketNoticeMessage::getUid).collect(Collectors.toList());

            uids.add(senderUid);
            SearchRsp<SearchUserHit> userInfo = retryGetUserDetail4Untimely(uids);
            if (Objects.isNull(userInfo)) {
                return false;
            }
            Map<Long, String> nickNameMap = userInfo.getHits().stream()
                    .collect(Collectors.toMap(SearchUserHit::getUid, SearchUserHit::getNickName));
            GroupMemberProfile owner = new GroupMemberProfile();
            owner.setUid(senderUid);
            owner.setNickName(nickNameMap.get(senderUid));
            List<GroupMemberProfile> members = uids.stream()
                    .filter(u -> !Objects.equals(u, senderUid))
                    .map(u1 -> {
                        GroupMemberProfile member = new GroupMemberProfile();
                        member.setUid(u1);
                        member.setNickName(nickNameMap.get(u1));
                        return member;
                    }).collect(Collectors.toList());

            // 延迟 2s进行创建群，避免IM账号同步不及时
            sleep(WAIT_4_CREATE_GROUP_INTERVAL);
            ALResponse<Void> createResp = imGroupService.createPrivateGroup(AddPrivateGroup.Builder.getInstance()
                    .groupId(simpleRedPacketInfo.getAcceptScope()).operator(owner.getUid()).name("").owner(owner).members(members).build());
            if (!createResp.resultIsSuccess()) {
                LOGGER.error("call createGroup fail, request = {}, error message = {}", request, createResp.getMessage());
                return false;
            }

            redisTemplate.opsForValue().set(RedPacketCommonBiz.getCreateGroupKey(packetId), 1);
            redisTemplate.expire(RedPacketCommonBiz.getCreateGroupKey(packetId), 40, TimeUnit.DAYS);
            //建群事件MQ
            groupChatCreatedEventSender.sendMessageAsync(
                    new GroupChatCreatedEvent(simpleRedPacketInfo.getAcceptScope(), owner.getUid(), GroupChatCreatedSource.GROUP_RED_PACKET.getValue()));
        } catch (Exception e) {
            LOGGER.error("createGroup fail, request = {}, e = {}", request, e.getMessage());
            return false;
        }

        // 发送红包消息
        RedPacketGroupMsgReq redPacketreq = new RedPacketGroupMsgReq();
        BeanUtils.copyProperties(simpleRedPacketInfo, redPacketreq);
        redPacketreq.setGroupId(simpleRedPacketInfo.getAcceptScope());
        Object coverId = redisTemplate.opsForValue().get(RED_PACKET_COVER + packetId);
        redPacketreq.setCoverId(Objects.isNull(coverId) ? "" : coverId.toString());
        redPacketreq.setExpiredTime(simpleRedPacketInfo.getPacketExpiredTime());
        redPacketreq.setBlessing(simpleRedPacketInfo.getBlessingWords());
        instantMessageManager.sendGroupRedPacketMessage(redPacketreq);

        // 发分享提醒消息
        RedPacketShareMsgReq sharReq = new RedPacketShareMsgReq();
        sharReq.setGroupId(simpleRedPacketInfo.getAcceptScope());
        sharReq.setPacketId(packetId);
        sharReq.setUid(msgs.getUid());
        instantMessageManager.sendGroupRedPaketShareMessage(sharReq);

        // 发领取红包消息
        messages.forEach(m -> {
            try {
                instantMessageManager.sendRedPaketNoticeMessage(m);
            } catch (BybException e) {
                LOGGER.error("sendRedPaketNoticeMessage fail, msgs = {}", m);
            }
        });
        LOGGER.info("[createGroup] success, request -> {},takes {} ms", request, Duration.between(start, Instant.now()).toMillis());
        return true;
    }

    private SearchRsp<SearchUserHit> retryGetUserDetail4Untimely(Long uid) {
        return retryGetUserDetail4Untimely(Collections.singletonList(uid), 0);
    }

    private SearchRsp<SearchUserHit> retryGetUserDetail4Untimely(List<Long> uids) {
        return retryGetUserDetail4Untimely(uids, 0);
    }

    /**
     * 重试获取es消息
     *
     * @param uids
     * @param retryTimes
     * @return
     */
    private SearchRsp<SearchUserHit> retryGetUserDetail4Untimely(List<Long> uids, int retryTimes) {
        if (retryTimes > 3) {
            LOGGER.error("retryGetUserDetail4Untimely beyond 3 times, uids = {}, retryTimes = {}", uids, retryTimes);
            return null;
        }
        if (retryTimes > 0) {
            sleep(1000);
        }
        SearchRsp<SearchUserHit> resp = esService.userDetails(uids);
        if (Objects.isNull(resp) || resp.getHits().size() != uids.size()) {
            return retryGetUserDetail4Untimely(uids, retryTimes + 1);
        }
        return resp;
    }

    /**
     * 加群
     *
     * @param request
     * @return
     */
    private boolean joinGroup(MQMessageResponse<RedPaketNoticeMessage> request) {
        Instant start = Instant.now();
        RedPaketNoticeMessage msgs = request.getMsgs();
        Long packetId = msgs.getPacketId();
        try {

            // 获取建群需要的信息
            RedPacketInfoQueryReq queryReq = new RedPacketInfoQueryReq();
            queryReq.setPacketId(packetId);
            ALResponse<RedPacketInfoSimpleQueryResp> queryResp = redPacketService.getRedPacketSimpleInfoByPacketId(queryReq);
            Long senderUid = queryResp.getData().getUid();
            Long acceptedUid = msgs.getUid();
            if (senderUid.equals(acceptedUid)) {
                LOGGER.info("joinGroup refuse, accepted is sender, request = {}", request);
                return true;
            }
            List<Long> uids = new ArrayList<>(2);
            uids.add(senderUid);
            uids.add(acceptedUid);
            SearchRsp<SearchUserHit> userInfo = retryGetUserDetail4Untimely(uids);
            if (Objects.isNull(userInfo)) {
                return false;
            }
            Map<Long, String> nickNameMap = userInfo.getHits().stream()
                    .collect(Collectors.toMap(SearchUserHit::getUid, SearchUserHit::getNickName));
            GroupMemberProfile profile = new GroupMemberProfile();
            profile.setNickName(nickNameMap.get(acceptedUid));
            profile.setUid(acceptedUid);

            // 延迟 2s进群，避免IM账号同步不及时
            sleep(WAIT_4_CREATE_GROUP_INTERVAL);
            ALResponse<List<Long>> addResp = imGroupService.addMembers(AddMember.Builder.getInstance()
                    .groupId(queryResp.getData().getAcceptScope()).operator(senderUid)
                    .operatorName(nickNameMap.get(senderUid)).membersToAdd(Collections.singletonList(profile)).build());

            if (!addResp.resultIsSuccess()) {
                LOGGER.error("addMembers fail, request = {}", request);
                return false;
            }

            instantMessageManager.sendShareGroupNotice(queryResp.getData().getAcceptScope(), senderUid, addResp.getData());

        } catch (Exception e) {
            LOGGER.error("joinGroup fail, request = {}", request);
            return false;
        }

        // 发领取红包消息
        try {
            instantMessageManager.sendRedPaketNoticeMessage(msgs);
        } catch (BybException e) {
            LOGGER.error("sendRedPaketNoticeMessage fail, msgs = {}", msgs);
        }

        LOGGER.info("[joinGroup] success, request -> {},takes {} ms", request, Duration.between(start, Instant.now()).toMillis());
        return true;
    }

    private String getCreateGroupLockKey(Long packetId) {
        return MessageFormat.format("{0}_{1}", CREATE_GROUP_LOCK_PRE, String.valueOf(packetId));
    }

    private String getCreateGroupCurSetKey(Long packetId) {
        return MessageFormat.format("{0}_{1}", CREATE_GROUP_SET_PRE, String.valueOf(packetId));
    }
    private void sleep(long time) {
        try {
            Thread.sleep(time);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    private boolean isRedPacketExpire(long createTime) {
        return System.currentTimeMillis() - createTime >= RED_PACKET_EXPIRED_INTERVAL;
    }

    private boolean shallHandleSharedRedPacket(Integer contactType, Integer source) {
        return !Objects.isNull(contactType) && Objects.equals(contactType, RedPacketSendTargetEnum.WHATSAPP.getValue())
                || !Objects.isNull(source) && Objects.equals(source, OpenPacketSourceEnum.EXTERNAL.getValue());
    }

}
