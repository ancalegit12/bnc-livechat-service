package com.bnc.livechat.server.service.transfer;

import com.akulaku.platform.components.base.util.domain.ALResponse;
import com.akulaku.platform.components.serviceframework.server.annotations.ALService;
import com.alibaba.fastjson.JSON;
import com.bnc.livechat.api.dto.FriendDetailsResp;
import com.bnc.livechat.api.dto.message.LivechatInnerBankTransferSuccessMessage;
import com.bnc.livechat.api.dto.message.template.TransferSuccessTemplate;
import com.bnc.livechat.api.eum.FriendBlockStatusEnum;
import com.bnc.livechat.api.eum.LanguageIdEnum;
import com.bnc.livechat.api.exception.ErrorCode;
import com.bnc.livechat.api.service.ImService;
import com.bnc.livechat.api.service.TransferMessageService;
import com.bnc.livechat.server.config.MessageConfig;
import com.bnc.livechat.api.dto.TransferBasicData;
import com.bnc.livechat.server.config.RedPacketConfig;
import com.bnc.livechat.server.manager.EsManager;
import com.bnc.livechat.server.manager.TransferManager;
import com.bnc.livechat.server.util.CommonUtil;
import com.bnc.livechat.server.util.LivechatMessageUtils;
import com.bnc.livechat.server.util.MoneyUtil;
import com.bnc.neith.basic.exception.BybException;
import com.bnc.neith.esb.dto.account.UserAccountResp;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;

import javax.annotation.Resource;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import static com.bnc.livechat.api.constant.FieldConstants.L_DEL;
import static com.bnc.livechat.api.constant.FieldConstants.R_DEL;

@ALService
public class TransferMessageServiceImpl implements TransferMessageService {

    @Resource
    private ImService imService;

    @Resource
    private EsManager esManager;

    @Resource
    private MessageConfig messageConfig;

    @Resource
    private RedPacketConfig redPacketConfig;

    @Resource
    private TransferManager transferManager;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Value("${livechat.message.transfer.timeout:1800}")
    private long transferMessageTimeoutInSeconds;

    @Value("${livechat.message.transfer.validate.block.status:false}")
    private boolean validateBlockStatus;

    @Value("${livechat.message.filter.transfer.split.bill.message:true}")
    private Boolean filterSplitBillTransferMessage;

    private static final Byte SPLIT_BILL_TRAX_ID_SOURCE = 92;

    private static final Logger LOGGER = LoggerFactory.getLogger(TransferMessageServiceImpl.class);


    @Override
    public ALResponse<Void> handleInnerBankTransferSuccessEvent(LivechatInnerBankTransferSuccessMessage innerBankTransferSuccessMessage) {
        Instant start = Instant.now();

        if (shallHandleTransferMessage(innerBankTransferSuccessMessage)) {
            try {
                TransferBasicData transferBasicData = constructInnerBankTransferBasicData(innerBankTransferSuccessMessage);
                TransferSuccessTemplate template = fulfillTemplate(transferBasicData);

                ALResponse<?> response = imService.sendTransferSuccessMessage(transferBasicData.getUid(), transferBasicData.getReceiverUid(), CommonUtil.objectToMap(template));
                if (response.resultIsSuccess()) {
                    LivechatMessageUtils.saveUniqueMessage(transferBasicData.getTraxId(), JSON.toJSONString(template), TimeUnit.HOURS.toSeconds(1L), redisTemplate);
                } else {
                    LOGGER.info("Failed to send transfer message!resp {},traxId {}", response, transferBasicData.getTraxId());
                }
            } catch (BybException e) {
                LOGGER.error("Send transfer message error", e);
            }
        }

        LOGGER.info("SendMessagesAfterTransferSuccess took {} ms", Duration.between(start, Instant.now()).toMillis());

        return ALResponse.SUCCESS;
    }

    @Override
    public ALResponse<TransferBasicData> getRedPacketTransferBasicDataByTraxId(String traxId, Long uid, String account) throws BybException {
        return ALResponse.success(transferManager.getRedPacketTransferBasicDataByTraxId(traxId, uid, account));
    }

    /**
     * @description: 发送消息前置校验
     * @date: 2021/11/23
     */
    private Boolean shallHandleTransferMessage(LivechatInnerBankTransferSuccessMessage message) {
        LOGGER.info("Receiving innerBankTransferSuccessMessage -> {}", message);

        if (!messageConfig.enableTransferMessage) {
            LOGGER.info("TransferMessage is disabled");
            return false;
        }

        if (LivechatMessageUtils.isDuplicateMessage(message.getTraxId(), redisTemplate)) {
            LOGGER.info("Discard duplicate message {}", message.getTraxId());
            return false;
        }

        if (message.getTraxTime() + TimeUnit.SECONDS.toMillis(transferMessageTimeoutInSeconds) < Instant.now().toEpochMilli()) {
            LOGGER.warn("Discard innerBankTransferSuccessMessage due to timeout,{}", message.getIcoreTraxId());
            return false;
        }

        if (Objects.equals(message.getUid(), message.getReceiverUid())) {
            LOGGER.warn("Discard innerBankTransferSuccessMessage,uid and receiverUid are the same");
            return false;
        }

        if (validateBlockStatus) {
            //校验封锁状态
            FriendBlockStatusEnum blockStatus = getBlockStatus(message.getUid(), message.getReceiverUid());
            if (!FriendBlockStatusEnum.UNBLOCK.equals(blockStatus)) {
                LOGGER.warn("Shall not send message due to blockStatus is {},from {} to {}", blockStatus, message.getUid(), message.getReceiverUid());
                return false;
            }
        }

        if (filterSplitBillTransferMessage && SPLIT_BILL_TRAX_ID_SOURCE.equals(message.getTraxIdSource())) {
            LOGGER.info("Split bill transfer message filtered {}", message);
            return false;
        }

        return true;
    }

    /**
     * @description: 构造转账消息数据
     * @date: 2021/11/23
     */
    private TransferBasicData constructInnerBankTransferBasicData(LivechatInnerBankTransferSuccessMessage message) throws BybException {
        TransferBasicData data = new TransferBasicData();
        data.setUid(message.getUid());
        data.setTransferAmount(message.getTransferAmount());
        data.setNotes(message.getNotes());
        data.setTraxId(message.getTraxId());
        data.setTraxTime(message.getTraxTime());
        data.setIcoreTraxId(message.getIcoreTraxId());
        data.setLanguageId(message.getLanguageId());
        data.setReceiverUid(message.getReceiverUid());
        data.setReceiverAccount(message.getReceiverAccount());

        try {
            UserAccountResp matchedBankAccount = transferManager.getUserAccount(message.getReceiverUid(), message.getReceiverAccount());

            String serialNo = transferManager.getTransactionSerialNo(data.getIcoreTraxId(), matchedBankAccount.getAccountNo());
            if (StringUtils.isBlank(serialNo)) {
                LOGGER.error("No serialNo {} {}", data.getIcoreTraxId(), data.getReceiverAccount());
                throw BybException.getBybException(ErrorCode.INVALID_PARAMS, "No serialNo");
            }

            data.setSerialNo(serialNo);
            data.setAesAccountNo(matchedBankAccount.getAesAccountNo());
            data.setSubAcctSeq(matchedBankAccount.getSubAcctSeq());
        } catch (Throwable t) {
            LOGGER.error("Fail to query transfer details,traxId {}", data.getTraxId(), t);
            throw BybException.getBybException(ErrorCode.INVALID_PARAMS, t.getMessage());
        }

        return data;
    }


    /**
     * @param: uid
     * @param: traxId -> app traxId
     * @param: accountNo
     * @description: 设置转账人跳转链接
     * @return: 参数填充完的app跳转链接，neobank://v.bnc.com/6?traxId={traxId}
     */
    private String setupTransactionDetailLink(Long uid, String traxId) {
        try {
            Map<String, String> params = new HashMap<>(1);
            params.put(L_DEL + "traxId" + R_DEL, traxId);
            return CommonUtil.fulfillLinkParams(messageConfig.transferMessageLink, params);
        } catch (Throwable t) {
            LOGGER.error("Errors occurred while setting up transaction detail link,{} {}", uid, traxId, t);
            return "";
        }
    }

    /**
     * @description: 设置收款人跳转链接
     * @return: 参数填充完的app跳转链接，neobank://v.bnc.com/21?serialNo={serialNo}&aesAccountNo={aesAccountNo}&subAcctSeq={subAcctSeq}
     */
    private String setupTransactionDetailReceiverLink(String serialNo, String aesAccountNo, String subAcctSeq) {
        try {

            Map<String, String> params = new HashMap<>(3);
            params.put(L_DEL + "serialNo" + R_DEL, serialNo);
            params.put(L_DEL + "aesAccountNo" + R_DEL, aesAccountNo);
            params.put(L_DEL + "subAcctSeq" + R_DEL, subAcctSeq);

            return CommonUtil.fulfillLinkParams(messageConfig.transferMessageReceiverLink, params);
        } catch (Throwable t) {
            LOGGER.error("Errors occurred while setting up receiver transaction detail link", t);
            return "";
        }
    }

    /**
     * @description: 填充模版
     * @date: 2021/11/23
     */
    private TransferSuccessTemplate fulfillTemplate(TransferBasicData data) {
        TransferSuccessTemplate template = TransferSuccessTemplate.Builder.transferSuccessTemplate()
                .icon(messageConfig.transferMessageIcon)
                .amount(data.getTransferAmount())
                .traxId(data.getTraxId())
                .prompt((LanguageIdEnum.isIn(data.getLanguageId()) ?
                        messageConfig.transferMessagePromptIn : messageConfig.transferMessagePromptEn) + MoneyUtil.moneyFormatTwoDecimal(data.getTransferAmount()))
                .promptV2((LanguageIdEnum.isIn(data.getLanguageId()) ?
                        messageConfig.transferHighLightPromptIn : messageConfig.transferHighLightPromptEn).replace("{}", MoneyUtil.moneyFormatTwoDecimal(data.getTransferAmount())))
                .receiverPrompt((LanguageIdEnum.isIn(data.getLanguageId()) ?
                        messageConfig.transferMessageReceiverPromptIn : messageConfig.transferMessageReceiverPromptEn) + MoneyUtil.moneyFormatTwoDecimal(data.getTransferAmount()))
                .receiverPromptV2((LanguageIdEnum.isIn(data.getLanguageId()) ?
                        messageConfig.transferHighLightReceiverPromptIn : messageConfig.transferHighLightReceiverPromptEn).replace("{}", MoneyUtil.moneyFormatTwoDecimal(data.getTransferAmount())))
                .text(LanguageIdEnum.isIn(data.getLanguageId()) ?
                        messageConfig.transferMessageTextIn : messageConfig.transferMessageTextEn)
                .receiverText(LanguageIdEnum.isIn(data.getLanguageId()) ?
                        messageConfig.transferMessageReceiverTextIn : messageConfig.transferMessageReceiverTextEn)
                .notes(data.getNotes())
                .link(setupTransactionDetailLink(data.getUid(), data.getTraxId()))
                .receiverLink(setupTransactionDetailReceiverLink(data.getSerialNo(), data.getAesAccountNo(), data.getSubAcctSeq()))
                .build();

        return template;
    }

    private FriendBlockStatusEnum getBlockStatus(Long fromUid, Long toUid) {
        FriendDetailsResp friendDetails = esManager.getFriendDetails(fromUid, toUid);
        FriendDetailsResp reversedFriendDetails = esManager.getFriendDetails(toUid, fromUid);
        return CommonUtil.getBlockStatus(friendDetails, reversedFriendDetails);
    }

}
