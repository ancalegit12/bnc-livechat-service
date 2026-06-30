package com.bnc.livechat.server.service.im;

import com.akulaku.chat.service.api.client.*;
import com.akulaku.chat.service.api.domain.vo.conversation.ConversationDialogRequest;
import com.akulaku.chat.service.api.domain.vo.conversation.ConversationDialogResponse;
import com.akulaku.chat.service.api.domain.vo.fullpush.Condition;
import com.akulaku.chat.service.api.domain.vo.fullpush.ImPushRequest;
import com.akulaku.chat.service.api.domain.vo.fullpush.UserTagRequest;
import com.akulaku.chat.service.api.domain.vo.message.OfflinePushInfo;
import com.akulaku.chat.service.api.domain.vo.nospeaking.SetNoSpeakingRequest;
import com.akulaku.platform.components.base.util.domain.ALResponse;
import com.akulaku.platform.components.serviceframework.client.annotations.ALClient;
import com.akulaku.platform.components.serviceframework.server.annotations.ALService;
import com.alibaba.fastjson.JSONObject;
import com.bnc.livechat.api.constant.ImErrorCode;
import com.bnc.livechat.api.dto.OfficialAccountFullPushReq;
import com.bnc.livechat.api.dto.client.DialogReq;
import com.bnc.livechat.api.dto.client.DialogResp;
import com.bnc.livechat.api.dto.client.UserInfoResponse;
import com.bnc.livechat.api.dto.message.MessageSource;
import com.bnc.livechat.api.dto.message.RedPaketNoticeMessage;
import com.bnc.livechat.api.dto.official.OfficialAccountResp;
import com.bnc.livechat.api.eum.*;
import com.bnc.livechat.api.service.ImService;
import com.bnc.livechat.api.service.ImUserService;
import com.bnc.livechat.red.packet.api.dto.RedPacketBriefInfo;
import com.bnc.livechat.red.packet.api.service.RedPacketService;
import com.bnc.livechat.server.config.MessageConfig;
import com.bnc.livechat.server.config.RedPacketConfig;
import com.bnc.livechat.server.manager.EsManager;
import com.bnc.livechat.server.manager.TransferManager;
import com.bnc.livechat.server.mq.MessagePipeSender;
import com.bnc.livechat.server.util.CommonUtil;
import com.bnc.livechat.server.util.LivechatMessageUtils;
import com.bnc.livechat.server.util.PollerUtils;
import com.bnc.neith.basic.exception.BybException;
import com.bnc.neith.basic.exception.ErrorCode;
import com.bnc.neith.cache.redis.RedisManager;
import com.google.common.collect.Sets;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Resource;
import java.text.MessageFormat;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

import static com.bnc.livechat.api.constant.FieldConstants.*;
import static com.bnc.livechat.server.constant.RedisKeys.OFFICIAL_ACCOUNT_POST_RANDOM_EXPIRATION;
import static com.bnc.livechat.server.constant.RedisKeys.OFFICIAL_ACCOUNT_POST_RANDOM_KEY;
import static com.bnc.livechat.server.util.CommonUtil.escapeNickname;
import static com.bnc.livechat.server.util.CommonUtil.removeBrackets;


@ALService
public class ImServiceImpl implements ImService {

    @ALClient
    private ITxService akuLivechatService;

    @ALClient
    private IConversationService akuConversationService;

    @ALClient
    private IFullPushService fullPushService;

    @ALClient
    private IAccountService imAccountService;

    @ALClient
    private INoSpeakingService noSpeakingService;

    @ALClient
    private RedPacketService redPacketService;

    @Resource
    private MessageConfig messageConfig;

    @Resource
    private EsManager esManager;

    @Resource
    private ImUserService imUserService;

    @Resource
    private RedisManager redisManager;

    @Resource
    private RedPacketConfig redPacketConfig;

    @Resource
    private TransferManager transferManager;

    @Resource
    private MessagePipeSender messagePipeSender;

    private static final String CONVERSATION_TYPE_FOR_iOS = "conversationtype";

    private static final int ACCOUNT_TYPE_USER = 2;

    private static final int ACCOUNT_TYPE_FOR_SUBJECT = 4;

    private static final Logger LOGGER = LoggerFactory.getLogger(ImServiceImpl.class);

    @Override
    public void sendSystemTextMessage(Long fromUid, Long toUid, String content) {
        MessageSource<Map<String, Object>> source = new MessageSource<>();
        source.setFrom(fromUid);
        source.setTo(toUid.toString());
        source.setSyncMsgToSender(false);
        source.setConversationType(ConversationTypeEnum.CHAT.getValue());
        source.setMessageType(MessageTypeEnum.SYSTEM_TEXT.getValue());
        source.setPayload(new HashMap<>(1));
        source.getPayload().put("content", content);
        messagePipeSender.sendMessage(source);
    }

    @Deprecated
    @Override
    public ALResponse<?> sendSystemTextMessageWithOfflinePush(Long fromUid, Long toUid, String languageId, String content) {
        MessageSource<Map<String, Object>> source = new MessageSource<>();
        source.setFrom(fromUid);
        source.setTo(toUid.toString());
        source.setSyncMsgToSender(false);
        source.setConversationType(ConversationTypeEnum.CHAT.getValue());
        source.setMessageType(MessageTypeEnum.SYSTEM_TEXT.getValue());
        source.setPayload(new HashMap<>(1));
        source.getPayload().put("content", content);

        MessageSource.Push push = new MessageSource.Push();
        push.setTitle(LanguageIdEnum.isEn(languageId) ? messageConfig.offlinePushDefaultTitleEn : messageConfig.offlinePushDefaultTitleIn);
        push.setDesc(content);
        source.setPush(push);

        messagePipeSender.sendMessage(source);
        return ALResponse.SUCCESS;
    }

    @Override
    public void sendMessageAfterBlockingFriend(Long fromUid, Long toUid, String languageId) {
        if (!messageConfig.enableBlockFriendMessage) {
            LOGGER.info("Blocking friend message has been disabled");
            return;
        }

        MessageSource<Map<String, Object>> source = new MessageSource<>();
        source.setFrom(fromUid);
        source.setTo(toUid.toString());
        source.setSyncMsgToSender(false);
        source.setStore(true);
        source.setConversationType(ConversationTypeEnum.CHAT.getValue());
        source.setMessageType(MessageTypeEnum.BLOCK.getValue());
        source.setPayload(new HashMap<>(1));
        source.getPayload().put("content", LanguageIdEnum.isIn(languageId) ? messageConfig.blockFriendIn : messageConfig.blockFriendEn);
        source.getPayload().put("blockStatus", FriendBlockStatusEnum.BLOCKING.getValue());

        messagePipeSender.sendMessage(source);
    }

    @Override
    public void sendMessageAfterUnblockFriend(Long fromUid, Long toUid, String languageId) {
        if (!messageConfig.enableUnblockFriendMessage) {
            LOGGER.info("Unblocking friend message has been disabled");
            return;
        }

        MessageSource<Map<String, Object>> source = new MessageSource<>();
        source.setFrom(fromUid);
        source.setTo(toUid.toString());
        source.setSyncMsgToSender(false);
        source.setStore(true);
        source.setConversationType(ConversationTypeEnum.CHAT.getValue());
        source.setMessageType(MessageTypeEnum.BLOCK.getValue());
        source.setPayload(new HashMap<>(1));
        source.getPayload().put("content", LanguageIdEnum.isIn(languageId) ? messageConfig.unblockFriendIn : messageConfig.unblockFriendEn);
        source.getPayload().put("blockStatus", FriendBlockStatusEnum.UNBLOCK.getValue());

        messagePipeSender.sendMessage(source);
    }

    @Override
    public ALResponse<Boolean> blockingImAccount(Long fromUid, Long toUid, boolean isBlocking) throws BybException {
        if (fromUid.equals(toUid)) {
            LOGGER.error("Abort message,fromUid and toUid Cannot be the same");
            return ALResponse.SUCCESS;
        }

        boolean updated = false;
        try {
            ALResponse<?> response = isBlocking ? akuLivechatService.addFriendBlackList(fromUid, toUid) : akuLivechatService.deleteFriendBlackList(fromUid, toUid);
            String responseCode = response.getCode();
            if (StringUtils.equals(SUCCESS_CODE, responseCode)) {
                updated = true;
            } else {
                LOGGER.error("updateOriginBlockStatus failed,isBlocking {},from {} to {},responseCode {}", isBlocking, fromUid, toUid, responseCode);
                if (!isBlocking && StringUtils.equals(responseCode, ImErrorCode.ACCOUNT_UNBLOCKED)) {
                    throw BybException.getBybException(ImErrorCode.ACCOUNT_UNBLOCKED, "Account has been unblocked,shall reset local status");
                }
            }
        } catch (BybException bybException) {
            throw bybException;
        } catch (Throwable t) {
            LOGGER.error("updateOriginBlockStatus failed,isBlocking {},from {} to {},errors:", isBlocking, fromUid, toUid, t);
            throw t;
        }

        return ALResponse.success(updated);
    }

    @Override
    public ALResponse<?> sendTransferSuccessMessage(Long fromUid, Long toUid, Map<String, Object> content) {
        MessageSource<Map<String, Object>> source = new MessageSource<>();
        source.setFrom(fromUid);
        source.setTo(toUid.toString());
        source.setSyncMsgToSender(true);
        source.setStore(true);
        source.setConversationType(ConversationTypeEnum.CHAT.getValue());
        source.setMessageType(MessageTypeEnum.TRANSFER.getValue());
        source.setPayload(content);

        // 补充PUSH推送的内容
        MessageSource.Push push = new MessageSource.Push();
        push.setDesc(String.valueOf(content.get("receiverPrompt")));
        LOGGER.info("transfer push message: {}", push);
        source.setPush(push);

        messagePipeSender.sendMessage(source);

        return ALResponse.SUCCESS;
    }

    /**
     * @param fromUid
     * @param toUid
     * @param sendBothSides 是否双方都发送
     * @description 发送时交换了from 和 to，设置消息不同步发送方
     */
    @Override
    public ALResponse<?> sendActivityMessage(Long fromUid, Long toUid, boolean sendBothSides, Map<String, Object> content) {
        MessageSource<Map<String, Object>> source = new MessageSource<>();
        source.setFrom(fromUid);
        source.setTo(toUid.toString());
        source.setSyncMsgToSender(false);
        source.setStore(true);
        source.setConversationType(ConversationTypeEnum.CHAT.getValue());
        source.setMessageType(MessageTypeEnum.ACTIVITY.getValue());
        source.setPayload(content);

        messagePipeSender.sendMessage(source);

        if (sendBothSides) {
            source.setFrom(toUid);
            source.setTo(fromUid.toString());
            messagePipeSender.sendMessage(source);
        }

        return ALResponse.SUCCESS;
    }

    @Override
    public ALResponse<?> sendActivityMessageWithOfflinePush(Long fromUid, Long toUid, boolean sendBothSides, Map<String, Object> content, String offlinePushTitle, String offlinePushContent) {
        MessageSource<Map<String, Object>> source = new MessageSource<>();
        source.setFrom(fromUid);
        source.setTo(toUid.toString());
        source.setSyncMsgToSender(false);
        source.setStore(true);
        source.setConversationType(ConversationTypeEnum.CHAT.getValue());
        source.setMessageType(MessageTypeEnum.ACTIVITY.getValue());
        source.setPayload(content);
        MessageSource.Push push = new MessageSource.Push();
        push.setTitle(offlinePushTitle);
        push.setDesc(offlinePushContent);
        source.setPush(push);

        messagePipeSender.sendMessage(source);

        if (sendBothSides) {
            source.setFrom(toUid);
            source.setTo(fromUid.toString());
            messagePipeSender.sendMessage(source);
        }

        return ALResponse.SUCCESS;
    }

    @Override
    public void sendLinkMessage(Long fromUid, Long toUid, Map<String, Object> content) {
        MessageSource<Map<String, Object>> source = new MessageSource<>();
        source.setFrom(fromUid);
        source.setTo(toUid.toString());
        source.setSyncMsgToSender(true);
        source.setStore(true);
        source.setConversationType(ConversationTypeEnum.CHAT.getValue());
        source.setMessageType(MessageTypeEnum.LINK.getValue());
        source.setPayload(content);

        messagePipeSender.sendMessage(source);
    }

    @Override
    public void sendLinkMessageWithOfflinePush(Long fromUid, Long toUid, Map<String, Object> content, String offlinePushTitle, String offlinePushContent) {
        MessageSource<Map<String, Object>> source = new MessageSource<>();
        source.setFrom(fromUid);
        source.setTo(toUid.toString());
        source.setSyncMsgToSender(true);
        source.setStore(true);
        source.setConversationType(ConversationTypeEnum.CHAT.getValue());
        source.setMessageType(MessageTypeEnum.LINK.getValue());
        source.setPayload(content);

        MessageSource.Push push = new MessageSource.Push();
        push.setTitle(offlinePushTitle);
        push.setDesc(offlinePushContent);
        source.setPush(push);

        messagePipeSender.sendMessage(source);
    }

    @Override
    public ALResponse<List<List<Long>>> filerAccountsWithoutDialog(Long fromUid, List<String> accounts) {
        if (Objects.isNull(fromUid) || CollectionUtils.isEmpty(accounts)) {
            return ALResponse.success(Collections.emptyList());
        }

        List<Long> uidListToVerify = CommonUtil.accountsToUid(accounts);
        if (CollectionUtils.isEmpty(uidListToVerify)) {
            LOGGER.error("Request accounts {} to uid list {}", accounts, uidListToVerify);
            return ALResponse.SUCCESS;
        }


        Set<Long> uidSet;
        Set<Long> officialAccountSet = new HashSet<>();
        List<List<Long>> result = new ArrayList<>(2);

        //filter default official accounts
        List<OfficialAccountResp> defaultOfficialAccounts = esManager.getAllDefaultOfficialAccounts(true);
        if (CollectionUtils.isNotEmpty(defaultOfficialAccounts)) {
            uidListToVerify.forEach(x -> {
                if (defaultOfficialAccounts.stream().anyMatch(y -> Objects.equals(y.getUid(), x))) {
                    officialAccountSet.add(x);
                }
            });
        }

        if (CollectionUtils.isNotEmpty(officialAccountSet)) {
            uidListToVerify.removeAll(officialAccountSet);
        }

        if (accounts.size() == officialAccountSet.size()) {
            result.add(Collections.emptyList());
            result.add(new ArrayList<>(officialAccountSet));
            return ALResponse.success(result);
        }

        List<Long> usersEstablishedDialog = akuConversationService.getToUserIds(fromUid).getData();

        LOGGER.info("accounts {} from {},count {},dialog established {}", accounts, fromUid, CollectionUtils.isNotEmpty(usersEstablishedDialog) ? usersEstablishedDialog.size() : 0, usersEstablishedDialog);

        uidSet = CollectionUtils.isNotEmpty(usersEstablishedDialog) ? Sets.intersection(new HashSet<>(uidListToVerify), new HashSet<>(usersEstablishedDialog)) : Collections.emptySet();

        result.add(new ArrayList<>(uidSet));
        if (CollectionUtils.isNotEmpty(officialAccountSet)) {
            result.add(new ArrayList<>(officialAccountSet));
        }

        return ALResponse.success(result);
    }

    public Boolean dialogExists(Long fromUid, Long toUid, ALResponse<ConversationDialogResponse> dialogMetaInfo) {
        if (Objects.isNull(fromUid) || Objects.isNull(toUid)) {
            return false;
        }

        //公众号
        if (esManager.isOfficialAccount(toUid)) {
            return true;
        }

        //好友
        if (Objects.nonNull(esManager.getFriendDetails(fromUid, toUid))) {
            return true;
        }

        //im后端校验是否存在会话
        return Objects.nonNull(dialogMetaInfo) && dialogMetaInfo.resultIsSuccess();
    }

    @Override
    public ALResponse<Boolean> addTags(Long uid, List<String> tags) {
        if (Objects.isNull(uid) || CollectionUtils.isEmpty(tags)) {
            return ALResponse.error(ErrorCode.MISSING_PARAM);
        }

        UserTagRequest userTagRequest = new UserTagRequest();
        userTagRequest.setUserId(uid);
        userTagRequest.setTags(tags.stream().distinct().collect(Collectors.toList()));
        try {
            LOGGER.info("Add tags req {}", userTagRequest);
            ALResponse response = fullPushService.createUserTag(userTagRequest);
            if (!response.resultIsSuccess()) {
                LOGGER.error("Adding tags failed,response {}", response);
                return ALResponse.success(false);
            }

            LOGGER.info("Added tags for user {},[{}]", uid, tags);
            return ALResponse.success(true);
        } catch (Throwable t) {
            LOGGER.error("Adding tags failed,errors", t);
            return ALResponse.success(false);
        }

    }

    @Override
    public ALResponse<Boolean> removeTags(Long uid, List<String> tags) {
        if (Objects.isNull(uid) || CollectionUtils.isEmpty(tags)) {
            return ALResponse.error(ErrorCode.MISSING_PARAM);
        }

        UserTagRequest userTagRequest = new UserTagRequest();
        userTagRequest.setUserId(uid);
        userTagRequest.setTags(tags.stream().distinct().collect(Collectors.toList()));
        try {
            LOGGER.info("Remove tags req {}", userTagRequest);
            ALResponse response = fullPushService.removeUserTag(userTagRequest);
            if (!response.resultIsSuccess()) {
                LOGGER.error("Removing tags failed,response {}", response);
                return ALResponse.success(false);
            }

            LOGGER.info("Removed tags for user {},[{}]", uid, tags);
            return ALResponse.success(true);
        } catch (Throwable t) {
            LOGGER.error("Removing tags failed,errors", t);
            return ALResponse.success(false);
        }
    }

    @Override
    public ALResponse<?> officialAccountFullPush(OfficialAccountFullPushReq req) throws BybException {
        ImPushRequest request = new ImPushRequest();
        request.setConversationType(ConversationTypeEnum.OFFICIAL_ACCOUNT.getValue());
        request.setType(req.getType().getValue());
        request.setFromUserId(req.getOfficialAccount().getUid());
        request.setMsgLifeTime(MAX_MSG_LEFT_TIME);
        request.setContent(req.getContent());

        if (req.getEnableOfflinePush()) {
            request.setOfflinePushInfo(setOfflinePushInfo(req.getOfficialAccount(), req.getOfflinePushTitle(), req.getOfflinePushContent()));
        } else {
            request.setOfflinePushInfo(LivechatMessageUtils.doNotPushOffline());
        }

        request.setMsgRandom(genRequestRandomNum());

        request.setCondition(setPushCondition(req.getOfficialAccount(), req.getEnv()));

        return LivechatMessageUtils.fullPushMessageWithRetries(request, 3, 1500);
    }

    @Override
    public ALResponse<DialogResp> getDialogMetaInfo(DialogReq req) {
        ConversationDialogRequest conversationDialogRequest = new ConversationDialogRequest();
        conversationDialogRequest.setUserId(req.getUid());
        conversationDialogRequest.setToUserId(req.getToUserId());
        conversationDialogRequest.setExistConversion(!req.getCreateConversation());

        if (ConversationTypeEnum.CHAT.equals(req.getConversationType())) {
            conversationDialogRequest.setToUserType(ACCOUNT_TYPE_USER);
        }

        if (ConversationTypeEnum.OFFICIAL_ACCOUNT.equals(req.getConversationType())) {
            conversationDialogRequest.setToUserType(ACCOUNT_TYPE_FOR_SUBJECT);
        }

        if (ConversationTypeEnum.CUSTOM.equals(req.getConversationType())) {
            conversationDialogRequest.setToUserType(ACCOUNT_TYPE_FOR_SUBJECT);
        }

        ALResponse<ConversationDialogResponse> response;
        try {
            response = akuConversationService.getConversationDialog(conversationDialogRequest);
            LOGGER.info("get conversation dialog req {} {}  response {}", req, conversationDialogRequest, response);

            if (!dialogExists(req.getUid(), req.getToUserId(), response)) {
                return ALResponse.error(com.bnc.livechat.api.exception.ErrorCode.LOAD_DIALOG_WINDOW_FAILURE);
            }

            DialogResp dialogMetaInfo = new DialogResp();
            dialogMetaInfo.setUser(new UserInfoResponse());
            dialogMetaInfo.setToUser(new UserInfoResponse());

            dialogMetaInfo.setConversationId(response.getData().getConversationId());
            dialogMetaInfo.getUser().setUserAccount(response.getData().getUser().getUserAccount());
            dialogMetaInfo.getUser().setUserLastReadMsgTime(response.getData().getUser().getUserLastReadMsgTime());
            dialogMetaInfo.getToUser().setUserAccount(response.getData().getToUser().getUserAccount());
            dialogMetaInfo.getToUser().setUserLastReadMsgTime(response.getData().getToUser().getUserLastReadMsgTime());
            dialogMetaInfo.setConversationType(Objects.nonNull(req.getConversationType()) ? req.getConversationType().getValue() : ConversationTypeEnum.CHAT.getValue());

            return ALResponse.success(dialogMetaInfo);
        } catch (Throwable t) {
            LOGGER.error("Get Conversation Dialog errors,req -> {}", conversationDialogRequest);
            return ALResponse.ERR;
        }
    }

    @Override
    public ALResponse<Void> registerImAccount(Long uid, String nickname, String avatar) {
        if (Objects.isNull(uid) || StringUtils.isBlank(nickname) || StringUtils.isBlank(avatar)) {
            return ALResponse.error(ErrorCode.MISSING_PARAM);
        }

        AtomicBoolean success = new AtomicBoolean(false);

        PollerUtils.poll(5, 500, () -> {
            try {
                ALResponse response = imAccountService.importAccount(uid, nickname, avatar);
                LOGGER.info("Register ImAccount req {} response {}", uid, response);
                success.set(response.resultIsSuccess());
            } catch (Throwable t) {
                LOGGER.error("Failed to import im account uid {}", uid, t);
                success.set(false);
            }
            return success.get();
        });

        return success.get() ? ALResponse.SUCCESS : ALResponse.ERR;
    }

    @Override
    public ALResponse<Void> setGlobalNoSpeaking(Long uid) {
        if (Objects.isNull(uid)) {
            return ALResponse.error(ErrorCode.MISSING_PARAM);
        }

        AtomicBoolean success = new AtomicBoolean(false);
        SetNoSpeakingRequest request = new SetNoSpeakingRequest();
        request.setUserId(uid);
        request.setC2CmsgNospeakingTime(PERMANENT_NO_SPEAKING);
        request.setGroupmsgNospeakingTime(PERMANENT_NO_SPEAKING);

        PollerUtils.poll(5, 500, () -> {
            try {
                ALResponse response = noSpeakingService.setNoSpeaking(request);
                LOGGER.info("Set no speaking req {} response {}", uid, response);

                success.set(response.resultIsSuccess());

                if (ImErrorCode.INVALID_IM_ACCOUNT.equals(response.getCode())) {
                    success.set(true);
                }

            } catch (Throwable t) {
                LOGGER.error("Failed to set no speaking uid {}", uid, t);
                success.set(false);
            }

            return success.get();
        });

        return success.get() ? ALResponse.SUCCESS : ALResponse.ERR;
    }

    @Override
    public ALResponse<Void> cancelGlobalNoSpeaking(Long uid) {
        if (Objects.isNull(uid)) {
            return ALResponse.error(ErrorCode.MISSING_PARAM);
        }

        AtomicBoolean success = new AtomicBoolean(false);
        SetNoSpeakingRequest request = new SetNoSpeakingRequest();
        request.setUserId(uid);
        request.setC2CmsgNospeakingTime(CANCEL_NO_SPEAKING);
        request.setGroupmsgNospeakingTime(CANCEL_NO_SPEAKING);

        PollerUtils.poll(5, 500, () -> {
            try {
                ALResponse response = noSpeakingService.setNoSpeaking(request);
                LOGGER.info("Cancel no speaking req {} response {}", uid, response);
                success.set(response.resultIsSuccess());
            } catch (Throwable t) {
                LOGGER.error("Failed to cancel no speaking  uid {}", uid, t);
                success.set(false);
            }
            return success.get();
        });

        return success.get() ? ALResponse.SUCCESS : ALResponse.ERR;
    }

    @Override
    public void sendRedPaketNoticeMessage(RedPaketNoticeMessage message) throws BybException {
        ALResponse<RedPacketBriefInfo> redPacketInfo = redPacketService.getRedPacketBriefInfo(message.getPacketId());
        if (!redPacketInfo.resultIsSuccess() || Objects.isNull(redPacketInfo.getData())) {
            LOGGER.error("Failed to get red packet info {}", message.getPacketId());
            return;
        }

        Long packetId = redPacketInfo.getData().getPacketId();
        Long owner = redPacketInfo.getData().getOwnerUid();
        Long targetUser = Long.valueOf(redPacketInfo.getData().getAcceptScope());

        MessageSource<Map<String, Object>> source = new MessageSource<>();
        source.setConversationType(ConversationTypeEnum.CHAT.getValue());
        source.setSyncMsgToSender(false);
        source.setMessageType(MessageTypeEnum.SYSTEM_LINK.getValue());

        Map<String, Object> content = new HashMap<>(2);
        source.setPayload(content);
        Map<String, Object> enContent = new HashMap<>(3);
        Map<String, Object> inContent = new HashMap<>(3);
        content.put(LanguageIdEnum.EN.toValue(), enContent);
        content.put(LanguageIdEnum.IN.toValue(), inContent);

        enContent.put("scrollBottom", false);
        inContent.put("scrollBottom", false);

        //红包被领取
        if (RedPaketNoticeSceneEnum.CLAIMED.getValue().equals(message.getScene())
                || RedPaketNoticeSceneEnum.CLAIMED_LAST_PACKET.getValue().equals(message.getScene())) {
            //通知发送人
            source.setFrom(targetUser);
            source.setTo(owner.toString());

            String link = MessageFormat.format(redPacketConfig.redPacketDetailLink, packetId);
            enContent.put("link", link);
            inContent.put("link", link);

            String name = esManager.getFriendNickname(owner, targetUser);
            enContent.put("text", MessageFormat.format(redPacketConfig.redPacketClaimedOwnerTextEn, escapeNickname(name)));
            inContent.put("text", MessageFormat.format(redPacketConfig.redPacketClaimedOwnerTextIn, escapeNickname(name)));
            enContent.put("prompt", MessageFormat.format(removeBrackets(redPacketConfig.redPacketClaimedOwnerTextEn), name));
            inContent.put("prompt", MessageFormat.format(removeBrackets(redPacketConfig.redPacketClaimedOwnerTextIn), name));
            messagePipeSender.sendMessage(source);

            enContent.clear();
            inContent.clear();

            //通知领取人
            enContent.put("link", link);
            inContent.put("link", link);
            source.setFrom(owner);
            source.setTo(targetUser.toString());
            name = esManager.getFriendNickname(targetUser, owner);
            enContent.put("text", MessageFormat.format(redPacketConfig.redPacketClaimedTextEn, escapeNickname(name)));
            inContent.put("text", MessageFormat.format(redPacketConfig.redPacketClaimedTextIn, escapeNickname(name)));
            enContent.put("prompt", MessageFormat.format(removeBrackets(redPacketConfig.redPacketClaimedTextEn), name));
            inContent.put("prompt", MessageFormat.format(removeBrackets(redPacketConfig.redPacketClaimedTextIn), name));
            messagePipeSender.sendMessage(source);

            return;
        }

        //红包过期
        if (RedPaketNoticeSceneEnum.EXPIRED.getValue().equals(message.getScene())) {
            //通知发送人
            source.setFrom(targetUser);
            source.setTo(owner.toString());

            String link = transferManager.getRedPacketRefundTransferLink(redPacketInfo.getData());
            enContent.put("link", link);
            inContent.put("link", link);

            enContent.put("text", redPacketConfig.redPacketExpiredTextEn);
            inContent.put("text", redPacketConfig.redPacketExpiredTextIn);
            enContent.put("prompt", removeBrackets(redPacketConfig.redPacketExpiredTextEn));
            inContent.put("prompt", removeBrackets(redPacketConfig.redPacketExpiredTextIn));
            messagePipeSender.sendMessage(source);

            return;
        }

    }

    private OfflinePushInfo setOfflinePushInfo(OfficialAccountResp officialAccount, String title, String content) {
        OfflinePushInfo pushInfo = new OfflinePushInfo();
        try {
            pushInfo.setPushFlag(DO_PUSH_OFFLINE);
            pushInfo.setTitle(StringUtils.isNotBlank(title) ? title : messageConfig.offlinePushDefaultTitleIn);
            pushInfo.setDesc(content);
            pushInfo.setExt(setupPushExt(officialAccount.getUid(), officialAccount.getName(), ConversationTypeEnum.OFFICIAL_ACCOUNT));
        } catch (Throwable t) {
            LOGGER.error("setOfflinePushInfo errors,set flag to DO_NOT_PUSH_OFFLINE", t);
            pushInfo.setPushFlag(DO_NOT_PUSH_OFFLINE);
        }

        return pushInfo;
    }


    /**
     * @description: 填充离线消息推送透传字段 ext
     * 用于控制从离线推送消息跳转到聊天框
     * @date: 2021/9/16
     */
    private String setupPushExt(Long fromUid, String fromUsername, ConversationTypeEnum conversationType) {
        JSONObject ext = new JSONObject();
        ext.put(OFFLINE_EXTRA_KEY_LIVECHAT_PUSH, OFFLINE_EXTRA_VALUE_LIVECHAT_PUSH);
        ext.put(OFFLINE_EXTRA_KEY_SENDER_ID, String.valueOf(fromUid));
        ext.put(OFFLINE_EXTRA_KEY_SENDER_NAME, fromUsername);
        ext.put(OFFLINE_EXTRA_KEY_CONVERSATION_TYPE, conversationType.getValue());

        if (ConversationTypeEnum.OFFICIAL_ACCOUNT.equals(conversationType)) {
            ext.put(CONVERSATION_TYPE_FOR_iOS, conversationType.getValue());
        }

        return ext.toJSONString();
    }

    private Condition setPushCondition(OfficialAccountResp officialAccount, OfficialAccountPostEnv env) throws BybException {
        Condition condition = new Condition();
        List<String> tagsAnd = new ArrayList<>();
        if (env == OfficialAccountPostEnv.PROD) {
            tagsAnd.add(officialAccount.getTag());
        } else if (env == OfficialAccountPostEnv.PRE) {
            tagsAnd.add(officialAccount.getTag());
            String envPreTag = messageConfig.officialAccountEnvPreTag;
            if (StringUtils.isBlank(envPreTag)) {
                throw BybException.getBybException(com.bnc.livechat.api.exception.ErrorCode.OFFICIAL_ACCOUNT_POST_ERROR, "No tag set for post env PRE");
            }
            tagsAnd.add(envPreTag);
        }

        condition.setTagsAnd(tagsAnd);
        return condition;
    }

    private Integer genRequestRandomNum() throws BybException {
        Integer random = ThreadLocalRandom.current().nextInt(0, Integer.MAX_VALUE);

        if (!redisManager.setIfAbsent(OFFICIAL_ACCOUNT_POST_RANDOM_KEY, random, random, OFFICIAL_ACCOUNT_POST_RANDOM_EXPIRATION, TimeUnit.DAYS)) {
            LOGGER.error("Failed to set random number {}", random);
            throw BybException.getBybException(com.bnc.livechat.api.exception.ErrorCode.OFFICIAL_ACCOUNT_POST_ERROR, "Failed to set random number " + random);
        }

        return random;
    }

}
