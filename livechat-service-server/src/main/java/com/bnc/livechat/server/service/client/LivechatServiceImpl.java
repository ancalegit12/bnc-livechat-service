package com.bnc.livechat.server.service.client;

import com.akulaku.platform.components.base.util.domain.ALResponse;
import com.akulaku.platform.components.serviceframework.server.annotations.ALService;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.bnc.livechat.api.dto.FriendDetailsResp;
import com.bnc.livechat.api.dto.UserProfileResp;
import com.bnc.livechat.api.dto.client.*;
import com.bnc.livechat.api.dto.official.OfficialAccountResp;
import com.bnc.livechat.api.eum.ConversationTypeEnum;
import com.bnc.livechat.api.eum.DeviceTypeEnum;
import com.bnc.livechat.api.eum.LanguageIdEnum;
import com.bnc.livechat.api.exception.ErrorCode;
import com.bnc.livechat.api.service.ImService;
import com.bnc.livechat.api.service.ImUserService;
import com.bnc.livechat.api.service.OfficialAccountService;
import com.bnc.livechat.api.service.client.LivechatService;
import com.bnc.livechat.server.common.ThreadPoolFactory;
import com.bnc.livechat.server.config.BuiltInAccountsConfig;
import com.bnc.livechat.server.config.GroupConfig;
import com.bnc.livechat.server.config.MessageConfig;
import com.bnc.livechat.server.manager.EsManager;
import com.bnc.livechat.server.manager.MenuManager;
import com.bnc.livechat.server.util.CommonUtil;
import com.bnc.livechat.server.util.ValidateUtil;
import com.bnc.livechat.server.vo.DialogMenuBuilder;
import com.bnc.neith.basic.exception.BybException;
import com.byb.api.constant.FieldConstants;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;

import javax.annotation.Resource;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.bnc.livechat.api.constant.FieldConstants.*;
import static com.bnc.neith.basic.exception.ErrorCode.MISSING_PARAM;


@ALService
public class LivechatServiceImpl implements LivechatService {

    @Resource
    private ImUserService userService;

    @Resource
    private ImService imService;

    @Resource
    private OfficialAccountService officialAccountService;

    @Resource
    private MessageConfig messageConfig;

    @Resource
    private GroupConfig groupConfig;

    @Resource
    private BuiltInAccountsConfig buildInAccounts;

    @Resource
    private EsManager esManager;

    @Resource
    private MenuManager menuManager;

    @Value("${user.profile.avatar}")
    private String userDefaultAvatar;

    @Value("${future.timeout.millis:3000}")
    private Long futureTaskTimeout;


    @Value("${split.bill.guide.url:#{null}}")
    public String splitBillGuideUrl;

    private static final Logger LOGGER = LoggerFactory.getLogger(LivechatServiceImpl.class);

    @Override
    public ALResponse<DialogData> getDialogData(Long fromUserId, Long toUserId, String language) {
        Instant start = Instant.now();
        if (Objects.isNull(fromUserId) || Objects.isNull(toUserId)) {
            LOGGER.info("Get dialog data errors,missing params from {} to {}", fromUserId, toUserId);
            return ALResponse.error(com.byb.api.exception.ErrorCode.MISSING_PARAM);
        }
        if ((!LanguageIdEnum.isEn(language) && !LanguageIdEnum.isIn(language))) {
            language = LanguageIdEnum.IN.toValue();
        }

        try {
            DialogData dialogData;
            if (esManager.isOfficialAccount(toUserId)) {
                dialogData = officialAccountService.getOfficialAccountDialogData(fromUserId, toUserId, LanguageIdEnum.findById(language.toLowerCase())).getData();
            } else {
                DialogReq req = new DialogReq();
                req.setUid(fromUserId);
                req.setToUserId(toUserId);
                req.setLanguage(language);
                dialogData = getLocalDialogData(req);
            }

            LOGGER.info("Request -> [getDialogData] takes {} ms,from {},to {},response {}",
                    Duration.between(start, Instant.now()).toMillis(), fromUserId, toUserId, dialogData);
            return ALResponse.success(dialogData);
        } catch (BybException e) {
            return ALResponse.error(e.getErrCode());
        }
    }

    @Override
    public ALResponse<DialogData> getDialogData(Long fromUserId, String phoneNumber, String language) {
        if (StringUtils.isBlank(phoneNumber)) {
            return ALResponse.error(MISSING_PARAM);
        }

        phoneNumber = ValidateUtil.removeMobilePrefix(phoneNumber);

        if (!ValidateUtil.checkPhoneNumberFormat(phoneNumber)) {
            return ALResponse.error(com.byb.api.exception.ErrorCode.PHONE_NUMBER_FORMAT_ERROR, FieldConstants.PHONE_NUMBER);
        }

        Long toUserId = userService.getUidByPhoneNumber(phoneNumber).getData();

        if (Objects.isNull(toUserId)) {
            return ALResponse.error(ErrorCode.USER_NOT_FOUND);
        }

        return getDialogData(fromUserId, toUserId, language);
    }

    @Override
    public ALResponse<List<FriendProfile>> getFriendsData(Long fromUserId, List<Long> uidList) {
        if (CollectionUtils.isEmpty(uidList)) {
            LOGGER.error("Request with missing params,uidList count {}", CollectionUtils.emptyIfNull(uidList).size());
            return ALResponse.success(Collections.emptyList());
        }

        Instant start = Instant.now();
        uidList = uidList.stream()
                .distinct().filter(x -> !Objects.equals(fromUserId, x)).collect(Collectors.toList());

        List<OfficialAccountResp> defaultOfficialAccounts = officialAccountService.getAllDefaultOfficialAccounts().getData();

        List<Long> officialAccountUidList = uidList.stream()
                .filter(x -> defaultOfficialAccounts.stream().anyMatch(y -> Objects.equals(y.getUid(), x)))
                .collect(Collectors.toList());

        List<FriendProfile> officialAccounts = new ArrayList<>(officialAccountUidList.size());

        if (CollectionUtils.isNotEmpty(officialAccountUidList)) {
            uidList.removeAll(officialAccountUidList);
            defaultOfficialAccounts.stream()
                    .filter(x -> officialAccountUidList.contains(x.getUid()))
                    .forEach(x -> {
                        FriendProfile profile = new FriendProfile();
                        profile.setUid(x.getUid());
                        profile.setAvatar(x.getIcon());
                        profile.setNickname(x.getName());
                        officialAccounts.add(profile);
                    });
        }

        List<FriendProfile> friendProfiles = getFriendOrUserDetailsFromEs(fromUserId, uidList);

        List<FriendProfile> combinedResult = Stream.concat(friendProfiles.stream(), officialAccounts.stream())
                .collect(Collectors.toList());
        LOGGER.info("Request -> [getFriendsData] takes {} ms,from {},hits {}",
                Duration.between(start, Instant.now()).toMillis(), fromUserId, combinedResult.size());
        return ALResponse.success(combinedResult);
    }

    @Override
    public ALResponse<DialogResp> getDialogWindow(DialogReq dialogReq) {
        Instant start = Instant.now();

        if (!checkDialog(dialogReq)) {
            LOGGER.error("Check dialog errors,{}", dialogReq);
            return ALResponse.SUCCESS;
        }

        dialogReq.setConversationType(chooseConversationType(dialogReq.getToUserId()));

        CompletableFuture<ALResponse<DialogResp>> dialogMetaInfoFuture = CompletableFuture.supplyAsync(() -> imService.getDialogMetaInfo(dialogReq),
                ThreadPoolFactory.getInstance().getThreadPoolExecutor());

        CompletableFuture<ALResponse<DialogData>> dialogDataFuture = CompletableFuture.supplyAsync(() -> getDialogDataByConversation(dialogReq),
                ThreadPoolFactory.getInstance().getThreadPoolExecutor());

        CompletableFuture<Void> combinedFutures = CompletableFuture.allOf(dialogMetaInfoFuture, dialogDataFuture);

        try {
            combinedFutures.get(futureTaskTimeout, TimeUnit.MILLISECONDS);
            ALResponse<DialogResp> dialogMetaInfo = dialogMetaInfoFuture.get();
            ALResponse<DialogData> dialogData = dialogDataFuture.get();
            if (!dialogMetaInfo.resultIsSuccess() || Objects.isNull(dialogMetaInfo.getData())) {
                LOGGER.error("Fetch dialog meta info failed,req -> {} response -> {}", dialogReq, dialogMetaInfo);
                return ALResponse.error(ErrorCode.LOAD_DIALOG_WINDOW_FAILURE);
            }

            if (!dialogData.resultIsSuccess() || Objects.isNull(dialogData.getData())) {
                LOGGER.error("Fetch dialog failed,req -> {} response -> {}", dialogReq, dialogData);
                return ALResponse.error(ErrorCode.LOAD_DIALOG_WINDOW_FAILURE);
            }

            ALResponse<DialogResp> finalResponse = aggregateDialogWindow(dialogMetaInfo.getData(), dialogData.getData());

            LOGGER.info("[getDialogWindow] takes {} ms,req {},response {}",
                    Duration.between(start, Instant.now()).toMillis(), dialogReq, finalResponse);

            return finalResponse;

        } catch (
                Throwable t) {
            LOGGER.error("Get dialog window error", t);
            return ALResponse.error(ErrorCode.LOAD_DIALOG_WINDOW_FAILURE);
        }

    }

    private ConversationTypeEnum chooseConversationType(Long toUserId) {
        if (esManager.isOfficialAccount(toUserId)) {
            return ConversationTypeEnum.OFFICIAL_ACCOUNT;
        }

        return buildInAccounts.isBuiltInAccount(toUserId) ?
                Optional.of(buildInAccounts.getConversationType(toUserId)).orElse(ConversationTypeEnum.CHAT)
                : ConversationTypeEnum.CHAT;
    }

    @Override
    public ALResponse<?> getConfig() {
        Map<String, Object> configMap = new HashMap<>(10);
        configMap.put("defaultGroupMember", groupConfig.defaultGroupMember);
        configMap.put("defaultGroupMemberPageSize", groupConfig.defaultGroupMemberPageSize);
        configMap.put("ownerDefaultGroupMemberPageSize", groupConfig.ownerDefaultGroupMemberPageSize);
        configMap.put("illegalTextMatcher", groupConfig.illegalTextMatcher);
        configMap.put("passableTextMatcher", groupConfig.passableTextMatcher);
        configMap.put("splitBillGuideUrl", splitBillGuideUrl);
        configMap.put("toUserAccounts", buildInAccounts.getToUserAccounts());
        return ALResponse.success(configMap);
    }

    /**
     * @description: 聚合聊天窗数据
     */
    private ALResponse<DialogResp> aggregateDialogWindow(DialogResp metaInfo, DialogData dialogData) {

        metaInfo.setMenu(dialogData.getMenu());
        metaInfo.setPayload(dialogData.getPayload());

        metaInfo.getUser().setAvatar(dialogData.getFromUserAvatar());
        metaInfo.getUser().setNickname(dialogData.getFromUserNickname());
        metaInfo.getUser().setUserId(dialogData.getFromUserId());
        metaInfo.getToUser().setAvatar(dialogData.getToUserAvatar());
        metaInfo.getToUser().setNickname(dialogData.getToUserNickname());
        metaInfo.getToUser().setUserId(dialogData.getToUserId());

        return ALResponse.success(metaInfo);
    }

    /**
     * @description: 校验会话并设置toUid
     */
    private boolean checkDialog(DialogReq dialogReq) {
        if (StringUtils.isBlank(dialogReq.getToPhoneNum()) && Objects.isNull(dialogReq.getBncAccount()) && Objects.isNull(dialogReq.getToUserId())) {
            return false;
        }

        if (StringUtils.isNotBlank(dialogReq.getToPhoneNum()) && Objects.nonNull(dialogReq.getToUserId())) {
            dialogReq.setToUserId(null);
        }

        //请求参数为uid需要校验会话是否存在,如果是内置账号则不用校验
        if (Objects.nonNull(dialogReq.getToUserId())) {
            dialogReq.setCreateConversation(buildInAccounts.isBuiltInAccount(dialogReq.getToUserId()));
            return true;
        }

        //请求参数为account或手机号则查询用户
        UserProfileResp toUserProfile = null;
        if (StringUtils.isNotBlank(dialogReq.getToPhoneNum())) {
            toUserProfile = userService.getUserProfile(dialogReq.getToPhoneNum()).getData();
        } else if (StringUtils.isNotBlank(dialogReq.getBncAccount())) {
            toUserProfile = userService.getUserProfileByAccount(dialogReq.getBncAccount()).getData();
        }

        if (Objects.isNull(toUserProfile)) {
            return false;
        }

        dialogReq.setToUserId(toUserProfile.getUid());
        dialogReq.setCreateConversation(true);

        return true;
    }

    private List<FriendProfile> getFriendOrUserDetailsFromEs(Long uid, List<Long> uidList) {
        List<FriendDetailsResp> friendDetails = esManager.getFriendDetails(uid, uidList);
        List<UserProfileResp> userProfiles = userService.getUserProfiles(uidList).getData();

        return userProfiles.stream().map(u -> {
            FriendProfile profile = new FriendProfile();
            profile.setAvatar(StringUtils.isNotBlank(u.getAvatar()) ? u.getAvatar() : userDefaultAvatar);
            profile.setNickname(u.getNickName());
            profile.setUid(u.getUid());

            friendDetails.stream().filter(f -> Objects.equals(f.getUid(), u.getUid()))
                    .findAny().ifPresent(f -> profile.setRemark(f.getRemark()));

            return profile;
        }).collect(Collectors.toList());
    }


    private ALResponse<DialogData> getDialogDataByConversation(DialogReq dialogReq) {
        try {
            switch (dialogReq.getConversationType()) {
                case CHAT:
                    return ALResponse.success(getLocalDialogData(dialogReq));
                case OFFICIAL_ACCOUNT:
                    return officialAccountService.getOfficialAccountDialogData(dialogReq.getUid(), dialogReq.getToUserId(),
                            LanguageIdEnum.findById(dialogReq.getLanguage().toLowerCase()));
                case CUSTOM:
                    return ALResponse.success(getCustomDialogData(dialogReq.getUid(), dialogReq.getToUserId()));
                default:
                    return ALResponse.ERR;
            }
        } catch (BybException e) {
            return ALResponse.error(e.getErrCode());
        }
    }

    private DialogData getLocalDialogData(DialogReq dialogReq) throws BybException {
        DialogData dialogData = new DialogData();
        try {

            UserProfileResp fromUserProfile = userService.getUserProfile(dialogReq.getUid()).getData();
            if (Objects.isNull(fromUserProfile)) {
                throw BybException.getBybException(ErrorCode.USER_NOT_FOUND, "User " + dialogReq.getUid() + " Not Found");
            }

            UserProfileResp toUserProfile = userService.getUserProfile(dialogReq.getToUserId()).getData();
            if (Objects.isNull(toUserProfile)) {
                throw BybException.getBybException(ErrorCode.USER_NOT_FOUND, "User " + dialogReq.getToUserId() + " Not Found");
            }

            FriendDetailsResp friendDetails = esManager.getFriendDetails(dialogReq.getUid(), dialogReq.getToUserId());
            FriendDetailsResp reversedFriendDetails = esManager.getFriendDetails(dialogReq.getToUserId(), dialogReq.getUid());

            dialogData.setFromUserId(dialogReq.getUid());
            dialogData.setFromUserAvatar(fromUserProfile.getAvatar());
            dialogData.setFromUserNickname(fromUserProfile.getNickName());
            dialogData.setToUserId(dialogReq.getToUserId());
            dialogData.setToUserAvatar(toUserProfile.getAvatar());
            dialogData.setToUserNickname(retrieveFriendName(toUserProfile, friendDetails));
            dialogData.setMenu(menuManager.getMenu(DialogMenuBuilder.get()
                    .from(dialogReq.getUid())
                    .to(String.valueOf(dialogReq.getToUserId()))
                    .language(dialogReq.getLanguage())
                    .appVersion(dialogReq.getAppVersion())
                    .deviceType(dialogReq.getDeviceType())
                    .conversationType(ConversationTypeEnum.CHAT.getValue()).build()));

            dialogData.setTransparent(setupTransparentData(toUserProfile, friendDetails, reversedFriendDetails));

            ChatPayload chatPayload = new ChatPayload();
            dialogData.setPayload(chatPayload);
            chatPayload.setBncAccount(fromUserProfile.getBncAccount());
            chatPayload.setToBncAccount(toUserProfile.getBncAccount());
            chatPayload.setToUserPhoneNumber(toUserProfile.getPhoneNumber());
            chatPayload.setToUserHasBncAccount(toUserProfile.getHasEcif());
            chatPayload.setToUserMaskedAccountName(CommonUtil.maskAccountName(toUserProfile.getName()));
            chatPayload.setAddedFriend(Objects.nonNull(friendDetails));
            chatPayload.setBlockStatus(CommonUtil.getBlockStatus(friendDetails, reversedFriendDetails).getValue());

            return dialogData;
        } catch (BybException e) {
            LOGGER.error("Get dialog data errors,from {} to {}", dialogReq.getUid(), dialogReq.getToUserId(), e);
            throw e;
        } catch (Throwable t) {
            LOGGER.error("Get dialog data errors,from {} to {}", dialogReq.getUid(), dialogReq.getToUserId(), t);
        }

        return dialogData;
    }

    private DialogData getCustomDialogData(Long fromUid, Long toUid) {
        UserProfileResp userProfile = userService.getUserProfile(fromUid).getData();
        UserProfileResp toUserProfile = userService.getUserProfile(toUid).getData();

        DialogData dialogData = new DialogData();
        Payload payload = new Payload();
        dialogData.setPayload(payload);
        dialogData.setFromUserId(fromUid);
        dialogData.setFromUserAvatar(userProfile.getAvatar());
        dialogData.setFromUserNickname(userProfile.getNickName());

        dialogData.setToUserId(toUid);
        dialogData.setToUserAvatar(toUserProfile.getAvatar());
        dialogData.setToUserNickname(toUserProfile.getNickName());
        dialogData.setMenu("");

        payload.setBncAccount(userProfile.getBncAccount());
        payload.setToBncAccount(toUserProfile.getBncAccount());
        payload.setConversationType(ConversationTypeEnum.CUSTOM.getValue());
        payload.setBncType(getBncTypeByUid(toUid));

        return dialogData;
    }

    private String getBncTypeByUid(Long uid) {
        if (buildInAccounts.isBuiltInAccount(uid)) {
            return buildInAccounts.getBncConversationType(uid);
        }

        return null;
    }


    /**
     * 透传给BNC前端的业务数据
     */
    private String setupTransparentData(UserProfileResp toUserProfile, FriendDetailsResp friendDetails, FriendDetailsResp reversedFriendDetails) {
        JSONObject data = new JSONObject();
        data.put("toUserPhoneNumber", toUserProfile.getPhoneNumber());
        data.put("toUserMaskedAccountName", CommonUtil.maskAccountName(toUserProfile.getName()));
        data.put("addedFriend", Objects.nonNull(friendDetails));
        data.put("blockStatus", CommonUtil.getBlockStatus(friendDetails, reversedFriendDetails).getValue());
        return data.toJSONString();
    }

    /**
     * @param: language
     * @description: 根据客户端语言获取对话窗口菜单配置
     */
    @Deprecated
    private String getDialogMenu(LanguageIdEnum language, String deviceType, String appVersion) {
        if (disableRequestRedPacket(deviceType, appVersion)) {
            return LanguageIdEnum.EN.equals(language) ? messageConfig.dialogWindowRedPacketMenuEn :
                    messageConfig.dialogWindowRedPacketMenuIn;
        } else if (disableRedPacket(deviceType, appVersion)) {
            return LanguageIdEnum.EN.equals(language) ? messageConfig.dialogWindowMenuEn :
                    messageConfig.dialogWindowMenuIn;
        } else {
            //menu for latest version
            return LanguageIdEnum.EN.equals(language) ? messageConfig.dialogWindowRequestRedPacketMenuEn :
                    messageConfig.dialogWindowRequestRedPacketMenuIn;
        }
    }


    /**
     * 备注>昵称＞手机号
     */
    private String retrieveFriendName(UserProfileResp friendProfile, FriendDetailsResp friendDetails) {
        return Optional.ofNullable(friendDetails).map(FriendDetailsResp::getRemark).filter(StringUtils::isNotBlank)
                .orElse(friendProfile.getNickName());
    }

    /**
     * 填充通用链接参数
     */
    @Deprecated
    private String fulfillLinkParams(String dialogMenuRaw, UserProfileResp toUserProfile, FriendDetailsResp friendDetails) {
        try {
            if (CollectionUtils.isEmpty(messageConfig.linksToHandle)) {
                return dialogMenuRaw;
            }
            JSONObject config = JSONObject.parseObject(dialogMenuRaw);
            JSONArray headers = config.getJSONArray("headers");

            if (CollectionUtils.isEmpty(headers)) {
                return dialogMenuRaw;
            }

            Map<String, String> paramsToFulfill = prepareLinkParams(toUserProfile, Optional.ofNullable(friendDetails).map(FriendDetailsResp::getRemark).orElse(""));

            for (int i = 0; i < headers.size(); i++) {
                JSONObject header = headers.getJSONObject(i);
                String link = header.getString("link");
                if (messageConfig.linksToHandle.contains(link)) {
                    try {
                        header.put("link", CommonUtil.fulfillLinkParams(link, paramsToFulfill));
                    } catch (Exception e) {
                        LOGGER.info("Errors occurred while fulfilling link params,remove header -> {},params -> {}", header.toJSONString(), paramsToFulfill, e);
                        headers.remove(i);
                    }
                }
            }

            return config.toJSONString();
        } catch (Throwable t) {
            LOGGER.error("Errors occurred while fulfilling link params", t.getCause());
            return dialogMenuRaw;
        }
    }

    @Deprecated
    private Map<String, String> prepareLinkParams(UserProfileResp toUserProfile, String remark) {
        Map<String, String> params = new HashMap<>(4);
        params.put(L_DEL + "toUserPhoneNumber" + R_DEL, toUserProfile.getPhoneNumber());
        params.put(L_DEL + "toUserName" + R_DEL, CommonUtil.maskAccountName(toUserProfile.getName()));
        params.put(L_DEL + "toUserAvatar" + R_DEL, StringUtils.isNotBlank(toUserProfile.getAvatar()) ?
                toUserProfile.getAvatar() : userDefaultAvatar);

        String name = StringUtils.isNotBlank(remark) ? remark : toUserProfile.getNickName();
        params.put(L_DEL + "toUserNickname" + R_DEL, name.contains("$") ? CommonUtil.maskAccountName(toUserProfile.getName()) : name);

        return params;
    }

    /**
     * 屏蔽讨红包入口
     */
    @Deprecated
    private boolean disableRequestRedPacket(String deviceType, String appVersion) {
        if (StringUtils.isBlank(deviceType) || StringUtils.isBlank(appVersion)) {
            return true;
        }

        int version;
        try {
            version = Integer.parseInt(appVersion);
        } catch (Exception e) {
            LOGGER.warn("Errors occurred while parsing app version {}", appVersion, e);
            return true;
        }
        if (DeviceTypeEnum.ANDROID.getValue().equals(deviceType)
                && version < messageConfig.requestRedPacketAndroidVersion) {
            return true;
        }
        if (DeviceTypeEnum.iOS.getValue().equals(deviceType)
                && version < messageConfig.requestRedPacketIosVersion) {
            return true;
        }

        return false;
    }

    /**
     * 屏蔽发红包入口
     */
    @Deprecated
    private boolean disableRedPacket(String deviceType, String appVersion) {
        if (StringUtils.isBlank(deviceType) || StringUtils.isBlank(appVersion)) {
            return true;
        }

        int version;
        try {
            version = Integer.parseInt(appVersion);
        } catch (Exception e) {
            LOGGER.warn("Errors occurred while parsing app version {}", appVersion, e);
            return true;
        }
        if (DeviceTypeEnum.ANDROID.getValue().equals(deviceType)
                && version < messageConfig.singleRedPacketAndroidVersion) {
            return true;
        }
        if (DeviceTypeEnum.iOS.getValue().equals(deviceType)
                && version < messageConfig.singleRedPacketIosVersion) {
            return true;
        }

        return false;
    }
}
