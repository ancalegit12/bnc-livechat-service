package com.bnc.livechat.api.service;

import com.akulaku.platform.components.base.util.domain.ALResponse;
import com.bnc.livechat.api.dto.TransferBasicData;
import com.bnc.livechat.api.dto.message.LivechatInnerBankTransferSuccessMessage;
import com.bnc.neith.basic.exception.BybException;

/**
 * @author zouxy
 * @description 转账服务类
 **/
public interface TransferMessageService {

    /**
     * @param innerBankTransferSuccessMessage
     * @description 处理行内转账成功事件
     * @author zouxy@akulaku.com
     */
    ALResponse<Void> handleInnerBankTransferSuccessEvent(LivechatInnerBankTransferSuccessMessage innerBankTransferSuccessMessage);


    ALResponse<TransferBasicData> getRedPacketTransferBasicDataByTraxId(String traxId, Long uid, String account) throws BybException;

}
