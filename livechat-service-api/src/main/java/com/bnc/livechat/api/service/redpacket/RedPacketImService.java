package com.bnc.livechat.api.service.redpacket;

import com.akulaku.platform.components.base.util.domain.ALResponse;

/**
 * @author bingbing
 * @version 1.0
 * @Date 2022/4/18 20:20
 */
public interface RedPacketImService {
    ALResponse<Boolean> isNotCreateGroup(Long packetId);
}
