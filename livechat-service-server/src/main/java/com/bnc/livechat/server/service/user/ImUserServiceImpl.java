package com.bnc.livechat.server.service.user;


import com.akulaku.platform.components.base.util.domain.ALResponse;
import com.akulaku.platform.components.serviceframework.client.annotations.ALClient;
import com.akulaku.platform.components.serviceframework.server.annotations.ALService;
import com.alibaba.fastjson.JSONObject;
import com.bnc.livechat.api.dto.RecognitionReq;
import com.bnc.livechat.api.dto.RecognitionResp;
import com.bnc.livechat.api.dto.UserProfileResp;
import com.bnc.livechat.api.dto.UserSearchResp;
import com.bnc.livechat.api.eum.IsDefaultNickEnum;
import com.bnc.livechat.api.exception.ErrorCode;
import com.bnc.livechat.api.service.ImService;
import com.bnc.livechat.api.service.ImUserService;
import com.bnc.livechat.api.service.OfficialAccountService;
import com.bnc.livechat.server.common.TaskThreadPoolFactory;
import com.bnc.livechat.server.common.ThreadPoolFactory;
import com.bnc.livechat.server.constant.RedisKeys;
import com.bnc.livechat.server.entity.UserExt;
import com.bnc.livechat.server.entity.UserProfile;
import com.bnc.livechat.server.manager.EsManager;
import com.bnc.livechat.server.mapper.UserExtMapper;
import com.bnc.livechat.server.mapper.UserMapper;
import com.bnc.livechat.server.mq.ImUserRegistrationMessageSender;
import com.bnc.livechat.server.mq.UpdateAvatarEventSender;
import com.bnc.livechat.server.util.*;
import com.bnc.neith.basic.utils.JsonUtil;
import com.bnc.neith.cache.redis.RedisManager;
import com.bnc.usercenter.api.service.UserService;
import com.byb.api.constant.FieldConstants;
import com.byb.api.service.transfer.TransferService;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.bnc.livechat.api.constant.FieldConstants.DEFAULT_COUNTRY_CODE;
import static com.bnc.livechat.api.constant.FieldConstants.MASK_PHONE_REGEX;
import static com.bnc.livechat.server.constant.RedisKeys.BNC_USER_EXT_UPDATE_PREFIX;

@Slf4j
@ALService
public class ImUserServiceImpl implements ImUserService {

    @ALClient(timeout = FieldConstants.RPC_TIME_OUT)
    private TransferService transferService;

    @ALClient(timeout = FieldConstants.RPC_TIME_OUT)
    private UserService usercenterService;

    @Resource
    private OfficialAccountService officialAccountService;

    @Resource
    private ImService imService;

    @Resource
    private ImUserRegistrationMessageSender imUserRegistrationMessageSender;

    @Resource
    private UpdateAvatarEventSender updateAvatarEventSender;

    @Resource
    private UserMapper userMapper;

    @Resource
    private UserExtMapper userExtMapper;

    @Resource
    private EsManager esManager;

    @Value("${user.profile.avatar}")
    private String userDefaultAvatar;

    @Value("${livechat.cache.ttl:1800}")
    private long livechatCacheTTL;

    @Value("${publish.event.update.avatar:true}")
    private boolean publishUpdateAvatarEvent;

    @Value("${sample.user.size:50}")
    private int batchSize;

    @Value("${query.user.account.from.db:false}")
    private boolean queryUserAccountFromDB;

    @Value("${user.search.content.limit:5000}")
    private Integer userSearchLimit;

    @Resource
    private RedisManager redisManager;

    @Resource
    private RedisTemplate redisTemplate;

    private final Cache<String, List<String>> SENSITIVE_WORDS_CACHE = CacheBuilder.newBuilder()
            .expireAfterWrite(30, TimeUnit.MINUTES)
            .build();


    private static final Logger LOGGER = LoggerFactory.getLogger(ImUserServiceImpl.class);

    @Override
    public ALResponse<UserProfileResp> getUserProfile(Long uid) {
        return ALResponse.success(getCachedUserProfile(uid));
    }


    @Override
    public ALResponse<List<UserProfileResp>> getUserProfiles(List<Long> uidList) {
        if (CollectionUtils.isEmpty(uidList)) {
            return ALResponse.success(Collections.emptyList());
        }

        return ALResponse.success(getCachedUserProfiles(uidList));
    }

    @Override
    public ALResponse<List<UserProfileResp>> mgetUserProfilesByPhoneNumber(List<String> phoneNumberList) {
        return ALResponse.success(this.getCachedUserProfiles(CollectionUtils.emptyIfNull(userMapper.getUserProfilesByPhoneNumber(phoneNumberList))
                .stream().map(UserProfile::getUid).collect(Collectors.toList())));
    }

    @Override
    public ALResponse<List<UserProfileResp>> mgetUserProfilesByAccount(List<String> userAccounts) {
        return ALResponse.success(this.getCachedUserProfiles(CollectionUtils.emptyIfNull(userExtMapper.getUserExtByAccounts(userAccounts))
                .stream().map(UserExt::getUid).collect(Collectors.toList())));
    }

    public List<UserProfileResp> getCachedUserProfiles(List<Long> uidList) {
        if (org.apache.commons.collections.CollectionUtils.isEmpty(uidList)) {
            return Collections.emptyList();
        }

        uidList = uidList.stream().distinct().collect(Collectors.toList());

        Map<Long, UserProfileResp> cacheHits;
        try {
            cacheHits = new HashMap<>(redisManager.multiGet(RedisKeys.LIVECHAT_USER_CACHE, uidList, UserProfileResp.class));
        } catch (Throwable t) {
            LOGGER.error("Load user cache failed {}", uidList, t);
            return esManager.getUserProfileByUidList(uidList);
        }

        cacheHits.values().removeAll(Collections.singleton(null));

        if (MapUtils.size(cacheHits) == uidList.size()) {
            LOGGER.info("Get cached userProfile total {} cached {}", uidList.size(), cacheHits.size());
            return new ArrayList<>(cacheHits.values());
        }

        List<Long> cacheMisses = uidList.stream().filter(uid -> !cacheHits.containsKey(uid)).collect(Collectors.toList());

        List<UserProfileResp> userProfiles = esManager.getUserProfileByUidList(cacheMisses);

        CollectionUtils.emptyIfNull(userProfiles)
                .forEach(x -> {
                    //retrieveDataFromDbIfUserDataIsIncomplete(x);
                    if (StringUtils.isBlank(x.getAvatar())) {
                        x.setAvatar(userDefaultAvatar);
                    }
                });

        LOGGER.info("Get cached userProfile total {} cached {}", uidList.size(), cacheHits.size());

        cacheUserProfiles(userProfiles);

        return Stream.concat(cacheHits.values().stream(), userProfiles.stream()).collect(Collectors.toList());
    }

    @Override
    public ALResponse<UserProfileResp> getUserProfile(String phoneNumber) {
        Long uid = esManager.getUidByPhoneNumber(phoneNumber);
        if (uid == null) {
            return ALResponse.SUCCESS;
        }

        return ALResponse.success(getCachedUserProfile(uid));
    }

    @Override
    public ALResponse<List<UserSearchResp>> searchUser(Long uid, String searchContent) {
        // 接口调用，更新用户当日查询缓存上限
        Boolean cacheExist = redisManager.isExist(RedisKeys.USER_SEARCH_PHONE_NUMBER_CNT_LIMIT, uid);
        if (cacheExist) {
            // 次数自增1
            Integer fetchCnt = redisManager.get(RedisKeys.USER_SEARCH_PHONE_NUMBER_CNT_LIMIT, uid, Integer.class);
            if (fetchCnt >= userSearchLimit) {
                LOGGER.warn("Failed to acquire user phone number, operate exceed limit, {}", uid);
                return ALResponse.error(ErrorCode.OPERATION_TOO_FREQUENT);
            }

            fetchCnt++;
            // 设置到今天23:59:59的毫秒数
            redisManager.set(RedisKeys.USER_SEARCH_PHONE_NUMBER_CNT_LIMIT, uid, fetchCnt, DateUtils.getTodayEndTime(), TimeUnit.MILLISECONDS);
        } else {
            // 缓存不存在时，设置初始值为1
            // 设置到今天23:59:59的毫秒数
            redisManager.set(RedisKeys.USER_SEARCH_PHONE_NUMBER_CNT_LIMIT, uid, 1, DateUtils.getTodayEndTime(), TimeUnit.MILLISECONDS);
        }

        return ALResponse.success(esManager.searchUser(uid, searchContent));
    }

    @Override
    public ALResponse<UserProfileResp> getUserProfileByAccount(String userAccount) {
        if (queryUserAccountFromDB) {
            UserExt userExt = userExtMapper.getUserExtByAccount(userAccount);
            if (Objects.isNull(userExt)) {
                return ALResponse.ERR;
            }
            return ALResponse.success(getCachedUserProfile(userExt.getUid()));
        }

        Long uid = esManager.getUidByUserAccount(userAccount);
        if (Objects.isNull(uid)) {
            return ALResponse.ERR;
        }
        return ALResponse.success(getCachedUserProfile(uid));
    }

    @Override
    public ALResponse<Void> updateUserAvatar(Long uid, String avatar) {
        userMapper.updateAvatarByUid(uid, avatar);

        esManager.updateUserAvatar(uid, avatar);

        this.cleanUserCache(uid);

        //同步用户信息到腾讯im
        this.syncImUserProfile(uid, avatar, null);

        //发送头像更新事件消息
        publishUpdateAvatarEvent(uid, avatar);

        return ALResponse.SUCCESS;
    }

    private void publishUpdateAvatarEvent(Long uid, String avatar) {
        if (!publishUpdateAvatarEvent) {
            return;
        }

        try {
            JSONObject message = new JSONObject();
            message.put("uid", uid);
            message.put("avatar", avatar);
            updateAvatarEventSender.sendMessageAsync(message.toJSONString());
        } catch (Throwable t) {
            LOGGER.error("Failed to publish update avatar event", t);
        }
    }

    @Override
    public ALResponse<UserProfileResp> updateUserNickName(Long uid, String nickName) {
        if (StringUtils.isBlank(nickName)) {
            log.warn("updateUserNickName param is invalid! uid:{} | nickName:{}", uid, nickName);
            return ALResponse.error(ErrorCode.INVALID_PARAMS);
        }

        nickName = nickName.trim();

        if (NumberUtils.isNumber(nickName)) {
            return ALResponse.error(ErrorCode.NICKNAME_MUST_NOT_INCLUDE_NUMBERS);
        }

        if (CommonUtil.hasHTMLTags(nickName)) {
            return ALResponse.error(ErrorCode.INVALID_PARAMS);
        }

        Boolean tryLock = redisManager.setIfAbsent(BNC_USER_EXT_UPDATE_PREFIX, nickName, nickName, 3L, TimeUnit.SECONDS);
        if (!tryLock) {
            return ALResponse.error(ErrorCode.USER_ACCOUNT_EXISTS);
        }
        Integer extNickRes = userExtMapper.countUserExtByUserAccount(nickName);
        if (NumberUtils.isPositive(extNickRes)) {
            return ALResponse.error(ErrorCode.USER_ACCOUNT_EXISTS);
        }
        Integer extShortNickRes = userExtMapper.countUserExtByShortNickName(nickName);
        if (NumberUtils.isPositive(extShortNickRes)) {
            return ALResponse.error(ErrorCode.USER_ACCOUNT_EXISTS);
        }

        UserExt userExt = new UserExt();
        userExt.setUid(uid);
        userExt.setNickName(nickName);
        userExt.setIsDefaultNick(IsDefaultNickEnum.N.getValue());

        //非第一次更新昵称，不更新userAccount字段
        UserExt currentUserExt = userExtMapper.getUserExtByUid(uid);
        if (Objects.equals(IsDefaultNickEnum.Y.getValue(), currentUserExt.getIsDefaultNick())) {
            userExt.setUserAccount(nickName);
        } else {
            userExt.setUserAccount(null);
        }

        userExtMapper.updateAccountAndNameByUid(userExt);

        esManager.updateUserExt(userExt);

        this.cleanUserCache(uid);

        //同步用户信息到腾讯im
        this.syncImUserProfile(uid, null, userExt.getNickName());

        return ALResponse.success(BeanConvertUtils.baseConvert(userExt, UserProfileResp.class));
    }

    @Override
    public ALResponse<Void> handleAppUserRegistrationEvent(String appUserData) {
        try {
            LOGGER.info("Handle user registration");
            JSONObject data = JSONObject.parseObject(appUserData);
            Long uid = MapUtils.getLong(data, "uid");
            //注册账号
            ALResponse<Void> registerResp = registerImAccount(uid);
            LOGGER.info("Register im account uid {} {}", uid, registerResp);
            //设置禁言
            ALResponse<Void> noSpeakingResp = imService.setGlobalNoSpeaking(uid);
            LOGGER.info("Set user no speaking uid {} {}", uid, registerResp);
            //订阅默认公众号
            ALResponse<Void> subscribeResp = officialAccountService.subscribeAllDefaultOfficialAccounts(uid);
            LOGGER.info("Subscribe official accounts uid {} {}", uid, registerResp);
        } catch (Throwable t) {
            LOGGER.error("Handle app user registration event errors,raw message {}", appUserData, t);
            return ALResponse.ERR;
        }

        return ALResponse.SUCCESS;
    }

    @Override
    public ALResponse<Void> handleUserOpenCaEvent(Long uid) {
        //删除用户缓存
        this.removeUserCache(uid);
        //兜底注册im账号
        this.registerImAccount(uid);
        //兜底订阅所有默认公众号
        officialAccountService.subscribeAllDefaultOfficialAccounts(uid);
        //解除禁言
        imService.cancelGlobalNoSpeaking(uid);

        return ALResponse.SUCCESS;
    }

    @Override
    public ALResponse<Void> registerImAccount(Long uid) {
        ALResponse<UserProfileResp> userProfileResp = getUserProfile(uid);

        if (Objects.isNull(uid) && Objects.isNull(userProfileResp.getData())) {
            return ALResponse.ERR;
        }

        if (!imService.registerImAccount(uid, userProfileResp.getData().getNickName(), userProfileResp.getData().getAvatar()).resultIsSuccess()) {
            //调接口注册失败，发消息
            sendImUserRegisterMessage(uid, userProfileResp.getData().getNickName(), userProfileResp.getData().getAvatar());
        }

        return ALResponse.SUCCESS;
    }

    @Override
    public ALResponse<Void> syncImUserProfile(Long uid, String avatar, String nickname) {
        try {
            JSONObject message = new JSONObject();
            message.put("userId", uid);
            message.put("nickname", nickname);
            message.put("avatar", avatar);
            imUserRegistrationMessageSender.sendMessageAsync(message.toJSONString());
        } catch (Throwable e) {
            LOGGER.info("updateImUserProfile errors", e);
        }

        return ALResponse.SUCCESS;
    }

    @Override
    public ALResponse<Long> getUidByAccount(String account) {
        UserExt userExt = userExtMapper.getUserExtByAccount(account);
        if (Objects.isNull(userExt)) {
            return ALResponse.SUCCESS;
        } else {
            return ALResponse.success(userExt.getUid());
        }
    }

    @Override
    public ALResponse<Long> getUidByPhoneNumber(String phoneNumber) {
        return ALResponse.success(esManager.getUidByPhoneNumber(phoneNumber));
    }

    @Override
    public ALResponse<RecognitionResp> recognition(RecognitionReq req) {
        ALResponse<UserProfileResp> userProfile = this.getUserProfileByAccount(req.getBncAccount());
        if (!userProfile.resultIsSuccess() || Objects.isNull(userProfile.getData())) {
            LOGGER.error("Failed to get userProfile by bncAccount {}", req.getBncAccount());
            return ALResponse.ERR;
        }

        com.byb.api.dto.RecognitionReq recognitionReq = new com.byb.api.dto.RecognitionReq();
        recognitionReq.setAcctNo(userProfile.getData().getPhoneNumber());
        ALResponse<com.byb.api.dto.RecognitionResp> recognitionResponse = transferService.recognition(recognitionReq);

        if (!recognitionResponse.resultIsSuccess() || Objects.isNull(recognitionResponse.getData())) {
            LOGGER.error("Invoke TransferService.recognition errors,{}", userProfile.getData().getPhoneNumber());
            return ALResponse.ERR;
        }

        RecognitionResp wrappedResp = new RecognitionResp();
        BeanUtils.copyProperties(recognitionResponse.getData(), wrappedResp);
        return null;
    }

    @Override
    public ALResponse<Void> removeUserCache(Long uid) {
        this.cleanUserCache(uid);
        return ALResponse.SUCCESS;
    }

    @Override
    public ALResponse<List<Long>> sampleUsersWithoutAccount(Long offset) {
        if (Objects.isNull(offset) || offset < 0) {
            offset = 1L;
        }

        List<Long> result = userMapper.getUsersWithoutAccount(offset, batchSize);

        return ALResponse.success(CollectionUtils.isEmpty(result) ? Collections.emptyList() : result);
    }

    @Override
    public ALResponse<Long> setUsersNoSpeaking(List<Long> uidList) {
        if (CollectionUtils.isEmpty(uidList)) {
            return ALResponse.success(0L);
        }

        CompletableFuture[] allFutures = new CompletableFuture[uidList.size()];
        for (int i = 0; i < uidList.size(); i++) {
            int index = i;
            CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                        long uid = uidList.get(index);
                        imService.setGlobalNoSpeaking(uid);
                        officialAccountService.subscribeAllDefaultOfficialAccounts(uid);
                    },
                    TaskThreadPoolFactory.getInstance().getThreadPoolExecutor());
            allFutures[i] = future;
        }

        try {
            CompletableFuture.allOf(allFutures).get();
        } catch (Throwable t) {
            LOGGER.error("Get task future errors", t);
            ALResponse.success(0L);
        }

        return ALResponse.success(uidList.get(uidList.size() - 1) + 1);
    }

    private UserProfileResp getCachedUserProfile(Long uid) {
        UserProfileResp userProfile = null;
        try {
            userProfile = redisManager.get(RedisKeys.LIVECHAT_USER_CACHE, uid, UserProfileResp.class);
        } catch (Throwable t) {
            LOGGER.error("Load user cache failed {}", uid, t);
        }

        if (Objects.nonNull(userProfile)) {
            LOGGER.info("Load user cache,uid {}", uid);
        } else {
            //userProfile = queryUserProfile(uid);
            userProfile = getUserProfileFromEs(uid);
            if (Objects.nonNull(userProfile)) {
                cacheUserProfiles(Collections.singletonList(userProfile));
            }
        }

        Optional.ofNullable(userProfile).ifPresent(x -> {
            if (StringUtils.isBlank(x.getTimAccount())) {
                x.setTimAccount(CommonUtil.uidToAccount(x.getUid(), true));
            }
        });

        return userProfile;
    }

    @Deprecated
    private UserProfileResp queryUserProfile(Long uid) {
        UserProfile userProfile = userMapper.getUserProfileByUid(uid);
        if (Objects.isNull(userProfile)) {
            return null;
        }

        UserProfileResp userProfileResp = new UserProfileResp();
        BeanUtils.copyProperties(userProfile, userProfileResp);

        userProfileResp.setAvatar(StringUtils.isBlank(userProfileResp.getAvatar()) ? userDefaultAvatar : userProfileResp.getAvatar());
        userProfileResp.setCountryCode(Optional.ofNullable(userProfileResp.getCountryCode()).orElse(DEFAULT_COUNTRY_CODE));
        userProfileResp.setHasEcif(StringUtils.isNotBlank(userProfile.getEcifId()));

        fullExtInfo(userProfileResp);
        return userProfileResp;
    }

    private UserProfileResp getUserProfileFromEs(Long uid) {
        AtomicReference<UserProfileResp> userProfileResp = new AtomicReference<>();

        PollerUtils.poll(3, 1000, () -> {
            try {
                userProfileResp.set(esManager.getUserProfileByUid(uid));
            } catch (Throwable t) {
                LOGGER.error("Get user profile from es failed,uid {}", uid, t);
                return false;
            }

            return Objects.nonNull(userProfileResp.get());
        });

        return userProfileResp.get();
    }

    private String removeWhitespaces(String word) {
        return word.replaceAll("\\s", "");
    }

    private void sendImUserRegisterMessage(Long uid, String name, String avatar) {
        JSONObject message = new JSONObject();
        message.put("userId", uid);
        message.put("nickname", name);
        message.put("avatar", avatar);

        imUserRegistrationMessageSender.sendMessageAsync(message.toJSONString());
    }

    private void fullExtInfo(UserProfileResp userProfileResp) {
        userProfileResp.setMaskPhoneNumber(Optional.ofNullable(userProfileResp.getPhoneNumber()).orElse(StringUtils.EMPTY).replaceAll(MASK_PHONE_REGEX, "$1****$2"));

        UserExt userExt = userExtMapper.getUserExtByUid(userProfileResp.getUid());
        if (Objects.isNull(userExt)) {
            return;
        }

        userProfileResp.setBncAccount(userExt.getUserAccount());
        userProfileResp.setNickName(userExt.getNickName());
        userProfileResp.setIsDefaultNick(Objects.nonNull(userExt.getIsDefaultNick()) ? userExt.getIsDefaultNick() : IsDefaultNickEnum.Y.getValue());
    }

    /**
     * @description: 删除user缓存
     */
    private void cleanUserCache(Long uid) {
        try {
            redisManager.delete(RedisKeys.LIVECHAT_USER_CACHE, uid);
        } catch (Throwable t) {
            LOGGER.error("Failed to clean user cache,key {}", RedisKeys.LIVECHAT_USER_CACHE + uid, t);
        }
    }

    /**
     * @description: 缓存用户数据
     */
    private void cacheUserProfiles(List<UserProfileResp> userProfiles) {
        CompletableFuture.runAsync(() -> {
            try {
                redisManager.multiSet(RedisKeys.LIVECHAT_USER_CACHE,
                        userProfiles.stream().collect(Collectors.toMap(UserProfileResp::getUid, Function.identity())));

                multiExpireKeys(RedisKeys.LIVECHAT_USER_CACHE,
                        userProfiles.stream().map(x -> x.getUid().toString()).collect(Collectors.toList()),
                        livechatCacheTTL);
            } catch (Throwable t) {
                LOGGER.error("Failed to cache userProfile", t);
            }
        }, ThreadPoolFactory.getInstance().getThreadPoolExecutor());
    }

    /**
     * @description: 批量设置key过期时间
     */
    private void multiExpireKeys(String keyPrefix, List<String> keys, Long seconds) {
        if (keys.size() <= 1) {
            keys.forEach(x -> {
                try {
                    redisManager.setKeyExpireTime(keyPrefix, x, seconds, TimeUnit.SECONDS);
                } catch (Throwable t) {
                    LOGGER.error("Failed to set key ttl,{}", RedisKeys.LIVECHAT_USER_CACHE + x, t);
                }
            });
        } else {
            //expire keys with pipeline
            List<Object> executionResult = redisTemplate.executePipelined((RedisCallback<Object>) connection -> {
                keys.forEach(key -> connection.expire((keyPrefix + key).getBytes(), seconds));
                return null;
            });

            LOGGER.info("Expire keys with pipeline {},ttl {}", executionResult, seconds);
        }
    }

    /**
     * @description: 从es获取的用户不完整，重新从DB查询
     */
    @Deprecated
    private void retrieveDataFromDbIfUserDataIsIncomplete(UserProfileResp x) {
        if (Objects.isNull(x) || Objects.isNull(x.getUid())) {
            return;
        }

        if (StringUtils.isBlank(x.getPhoneNumber()) || StringUtils.isBlank(x.getName()) || StringUtils.isBlank(x.getNickName())) {
            LOGGER.info("Retrieve data from DB while user data is incomplete {}", JsonUtil.toJson(x));
            UserProfileResp data = queryUserProfile(x.getUid());
            if (data != null) {
                BeanUtils.copyProperties(data, x);
            }
        }
    }

}
