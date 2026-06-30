package com.bnc.livechat.server.mq.listener;

import com.akulaku.platform.components.base.util.domain.ALResponse;
import com.akulaku.platform.components.mq.annotations.AlMQConsumer;
import com.akulaku.platform.components.mq.common.consumer.MQMessageResponse;
import com.akulaku.platform.components.mq.constants.MQMessageStatus;
import com.akulaku.platform.components.mq.constants.MQType;
import com.akulaku.platform.components.serviceframework.client.annotations.ALClient;
import com.alibaba.fastjson.JSONObject;
import com.bnc.es.api.dto.user.MQGroupDoc;
import com.bnc.es.api.service.es.EsService;
import com.bnc.livechat.api.constant.MqConstant;
import com.bnc.livechat.api.dto.group.GroupInfo;
import com.bnc.livechat.api.dto.group.basic.GroupBaseRequest;
import com.bnc.livechat.api.service.ImGroupService;
import com.bnc.livechat.server.constant.RedisKeys;
import com.bnc.livechat.server.manager.EsManager;
import com.bnc.livechat.server.util.LockUtils;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.Instant;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;


/**
 * @description: 同步群成员数量监听器
 * @author: zouxy@akulaku.com
 * @date: 2022/5/24
 */
@Component

public class SyncGroupMemberCntListner {

    @Resource
    private ImGroupService imGroupService;

    @Resource
    private EsManager esManager;

    @ALClient(timeout = 5000)
    private EsService esService;

    @Resource
    private RedisTemplate<String, Object> redis;


    private static final Logger LOGGER = LoggerFactory.getLogger(SyncGroupMemberCntListner.class);


    @AlMQConsumer(topic = MqConstant.SYNC_GROUP_MEMBER_CNT_TOPIC, consumerGroup = MqConstant.SYNC_GROUP_MEMBER_CNT_GROUP, mqType = MQType.ROCKETMQ)
    public MQMessageStatus handleMessage(MQMessageResponse<String> request) {
        LOGGER.info("Receiving Sync group member count message:{}", request.getMsgs());
        String groupId = MapUtils.getString(JSONObject.parseObject(request.getMsgs()), "groupId");
        GroupInfo localGroupInfo = esManager.getLocalGroupInfo(groupId);

        //过滤非开放群
        if (Objects.isNull(localGroupInfo)) {
            LOGGER.warn("Group {} not found ", groupId);
            return MQMessageStatus.SUCCESS;
        }

        AtomicBoolean updated = new AtomicBoolean(false);
        String key = RedisKeys.UPDATE_GROUP_MEMBER_CNT_LOCK + groupId;

        if (!LockUtils.tryLock(redis, key, groupId, 3,
                () -> updated.set(updateGroupMemberCnt(localGroupInfo)))) {
            LOGGER.warn("Update group member cnt try lock failed ,key {}", key);
        }

        LOGGER.info("Update group member count result:{}", updated);

        return updated.get() ? MQMessageStatus.SUCCESS : MQMessageStatus.FAILED;
    }

    private boolean updateGroupMemberCnt(GroupInfo localGroupInfo) {
        GroupInfo originGroupInfo = getOriginGroupInfo(localGroupInfo.getId(), localGroupInfo.getOwner());

        if (Objects.isNull(originGroupInfo)) {
            return false;
        }

        return updateLocalGroupMemberCnt(localGroupInfo.getId(), originGroupInfo.getTotal(), originGroupInfo.getVersion());
    }

    private GroupInfo getOriginGroupInfo(String groupId, Long owner) {
        try {
            ALResponse<GroupInfo> originGroupInfoResp = imGroupService.fetchGroupInfo(new GroupBaseRequest(groupId, owner));
            LOGGER.info("Fetch origin group info group -> {} response -> {}", groupId, originGroupInfoResp);

            return originGroupInfoResp.getData();
        } catch (Exception e) {
            LOGGER.error("Get origin group info {} error", groupId, e);
            return null;
        }
    }


    private boolean updateLocalGroupMemberCnt(String groupId, Integer total, String version) {
        MQGroupDoc mqGroupDoc = new MQGroupDoc();
        mqGroupDoc.setGroupId(groupId);
        mqGroupDoc.setTotalMember(total);
        mqGroupDoc.setGroupVersion(version);
        mqGroupDoc.setUpdateTime(Instant.now().toEpochMilli());
        try {
            LOGGER.info("Update local group member count groupId -> {} total -> {}", groupId, total);
            return esService.updateGroup(mqGroupDoc);
        } catch (Exception e) {
            LOGGER.error("Update local group member count error", e);
            return false;
        }
    }

}
