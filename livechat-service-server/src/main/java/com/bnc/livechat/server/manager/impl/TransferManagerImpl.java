package com.bnc.livechat.server.manager.impl;

import com.akulaku.platform.components.base.util.domain.ALResponse;
import com.akulaku.platform.components.serviceframework.client.annotations.ALClient;
import com.alibaba.fastjson.JSON;
import com.bnc.livechat.api.constant.FieldConstants;
import com.bnc.livechat.api.dto.TransferBasicData;
import com.bnc.livechat.api.exception.ErrorCode;
import com.bnc.livechat.red.packet.api.dto.RedPacketBriefInfo;
import com.bnc.livechat.server.config.RedPacketConfig;
import com.bnc.livechat.server.manager.TransferManager;
import com.bnc.neith.basic.exception.BybException;
import com.bnc.neith.esb.dto.account.UserAccountResp;
import com.bnc.transaction.api.dto.transfer.OpenTransferQuery;
import com.bnc.transaction.api.dto.transfer.OpenTransferResp;
import com.bnc.transaction.api.service.transfer.OpenTransferService;
import com.byb.api.dto.BillSeqDetailReq;
import com.byb.api.dto.BillSeqDetailResp;
import com.byb.api.service.bank.BankAccountService;
import com.byb.api.service.transfer.TransferService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.text.MessageFormat;
import java.util.List;
import java.util.Objects;

@Service
public class TransferManagerImpl implements TransferManager {

    @ALClient(timeout = FieldConstants.RPC_TIME_OUT)
    private BankAccountService bankAccountService;

    @ALClient(timeout = FieldConstants.RPC_TIME_OUT)
    private TransferService transferService;

    @ALClient(timeout = FieldConstants.RPC_TIME_OUT)
    private OpenTransferService openTransferService;

    @Resource
    private RedPacketConfig redPacketConfig;

    private static final Logger LOGGER = LoggerFactory.getLogger(TransferManagerImpl.class);

    @Override
    public TransferBasicData getRedPacketTransferBasicDataByTraxId(String traxId, Long uid, String account) throws BybException {
        OpenTransferQuery req = new OpenTransferQuery();
        req.setTraxId(traxId);
        req.setAppId(redPacketConfig.redPacketAppId);
        req.setUid(uid);

        LOGGER.info("Query transfer request {}", req);
        ALResponse<OpenTransferResp> response = openTransferService.queryByTraxId(req);
        LOGGER.info("Query transfer response {}", response);

        if (Objects.isNull(response) || Objects.isNull(response.getData())) {
            throw BybException.getBybException(ErrorCode.INVALID_PARAMS, "Unable to get Transfer details");
        }

        String icoreTraxId = response.getData().getIcoreTraxId();
        TransferBasicData data = new TransferBasicData();
        try {
            ALResponse<List<UserAccountResp>> bankAccountsResponse = bankAccountService.icoreAccountListByUid(uid);
            List<UserAccountResp> userBankAccounts = bankAccountsResponse.getData();
            UserAccountResp matchedBankAccount = CollectionUtils.emptyIfNull(userBankAccounts).stream()
                    .filter(e -> StringUtils.equals(e.getAccountNo(), account))
                    .findFirst().orElse(null);

            if (Objects.isNull(matchedBankAccount)) {
                LOGGER.error("Unable to get matched account,target {} all {},response {}", account, JSON.toJSONString(userBankAccounts), JSON.toJSONString(bankAccountsResponse));
                throw BybException.getBybException(ErrorCode.INVALID_PARAMS, "Unable to get matched account");
            }

            String serialNo = getTransactionSerialNo(icoreTraxId, matchedBankAccount.getAccountNo());
            if (StringUtils.isBlank(serialNo)) {
                LOGGER.error("No serialNo {} {}", icoreTraxId, account);
                throw BybException.getBybException(ErrorCode.INVALID_PARAMS, "No serialNo");
            }

            data.setSerialNo(serialNo);
            data.setAesAccountNo(matchedBankAccount.getAesAccountNo());
            data.setSubAcctSeq(matchedBankAccount.getSubAcctSeq());
        } catch (Throwable t) {
            LOGGER.error("Fail to query transfer details,traxId {}", traxId, t);
            throw BybException.getBybException(ErrorCode.INVALID_PARAMS, t.getMessage());
        }

        return data;
    }

    @Override
    public String getTransactionSerialNo(String icoreTraxId, String accountNo) {
        BillSeqDetailReq req = new BillSeqDetailReq();
        req.setAcctNo(accountNo);
        req.setBusiSeq(icoreTraxId);

        BillSeqDetailResp billSeqDetailResp = transferService.getBillSeqDetail(req).getData();

        if (Objects.isNull(billSeqDetailResp)) {
            LOGGER.error("BillSeqDetail not found,{} {}", icoreTraxId, accountNo);
            return "";
        }

        return billSeqDetailResp.getSerialNo().toPlainString();
    }

    @Override
    public UserAccountResp getUserAccount(Long uid, String account) throws BybException {
        ALResponse<List<UserAccountResp>> bankAccountsResponse = bankAccountService.icoreAccountListByUid(uid);
        List<UserAccountResp> userBankAccounts = bankAccountsResponse.getData();
        UserAccountResp matchedBankAccount = CollectionUtils.emptyIfNull(userBankAccounts).stream()
                .filter(e -> StringUtils.equals(e.getAccountNo(), account))
                .findFirst().orElse(null);

        if (Objects.isNull(matchedBankAccount)) {
            LOGGER.error("Unable to get matched account,all {} {},response {}", uid, JSON.toJSONString(userBankAccounts), bankAccountsResponse);
            throw BybException.getBybException(ErrorCode.INVALID_PARAMS, "Unable to get matched account");
        }

        return matchedBankAccount;
    }


    /**
     * @description: 填充跳转链接参数
     * 跳转到流水详情页
     */
    @Override
    public String getRedPacketRefundTransferLink(RedPacketBriefInfo redPacketInfo) throws BybException {

       TransferBasicData transferBasicDataResp = this.getRedPacketTransferBasicDataByTraxId(redPacketInfo.getRefundTraxId(), redPacketInfo.getOwnerUid(), redPacketInfo.getAwardAccount());
        if (Objects.nonNull(transferBasicDataResp) && Objects.nonNull(transferBasicDataResp)
                && StringUtils.isNotBlank(transferBasicDataResp.getAesAccountNo())
                && StringUtils.isNotBlank(transferBasicDataResp.getSerialNo())
                && StringUtils.isNotBlank(transferBasicDataResp.getSubAcctSeq())) {

            return MessageFormat.format(redPacketConfig.redPacketExpiredRefundTransferLink, transferBasicDataResp.getSerialNo(),
                    transferBasicDataResp.getAesAccountNo(), transferBasicDataResp.getSubAcctSeq());
        }

        return "";
    }
}
