package com.bnc.livechat.server.manager;

import com.bnc.livechat.api.dto.TransferBasicData;
import com.bnc.livechat.red.packet.api.dto.RedPacketBriefInfo;
import com.bnc.neith.basic.exception.BybException;
import com.bnc.neith.esb.dto.account.UserAccountResp;

public interface TransferManager {

    TransferBasicData getRedPacketTransferBasicDataByTraxId(String traxId, Long uid, String account) throws BybException;

    String getTransactionSerialNo(String icoreTraxId, String accountNo);

    UserAccountResp getUserAccount(Long uid, String account) throws BybException;

    String getRedPacketRefundTransferLink(RedPacketBriefInfo redPacketInfo) throws BybException;
}
