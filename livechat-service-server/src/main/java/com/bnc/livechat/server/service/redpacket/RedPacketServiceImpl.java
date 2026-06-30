package com.bnc.livechat.server.service.redpacket;

import com.akulaku.platform.components.base.util.domain.ALResponse;
import com.akulaku.platform.components.serviceframework.server.annotations.ALService;
import com.bnc.livechat.api.service.redpacket.RedPacketImService;
import com.bnc.livechat.red.packet.api.biz.RedPacketCommonBiz;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * @author bingbing
 * @version 1.0
 * @Date 2022/4/18 20:21
 */
@Slf4j
@ALService
public class RedPacketServiceImpl implements RedPacketImService {
    @Resource
    private RedisTemplate<String, Object> redisTemplate;
    @Override
    public ALResponse<Boolean> isNotCreateGroup(Long packetId) {
        return ALResponse.success(Objects.isNull(redisTemplate.opsForValue().get(RedPacketCommonBiz.getCreateGroupKey(packetId))));
    }
}
