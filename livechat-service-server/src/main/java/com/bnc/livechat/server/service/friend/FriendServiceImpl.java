package com.bnc.livechat.server.service.friend;

import com.akulaku.platform.components.base.util.domain.ALResponse;
import com.akulaku.platform.components.serviceframework.client.annotations.ALClient;
import com.akulaku.platform.components.serviceframework.server.annotations.ALService;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.bnc.es.api.dto.user.MQFriendsDoc;
import com.bnc.es.api.search.SearchFriendsHit;
import com.bnc.es.api.search.SearchUserHit;
import com.bnc.es.api.service.es.EsService;
import com.bnc.livechat.api.constant.ImErrorCode;
import com.bnc.livechat.api.dto.*;
import com.bnc.livechat.api.dto.official.OfficialAccountResp;
import com.bnc.livechat.api.dto.open.BatchAddFriendsRequest;
import com.bnc.livechat.api.eum.FriendBlockStatusEnum;
import com.bnc.livechat.api.eum.FriendStatusEnum;
import com.bnc.livechat.api.exception.ErrorCode;
import com.bnc.livechat.api.service.FriendService;
import com.bnc.livechat.api.service.ImService;
import com.bnc.livechat.api.service.ImUserService;
import com.bnc.livechat.server.config.MessageConfig;
import com.bnc.livechat.server.constant.RedisKeys;
import com.bnc.livechat.server.manager.EsManager;
import com.bnc.livechat.server.mq.AddFriendEventSender;
import com.bnc.livechat.server.mq.ContactWithFriendEventSender;
import com.bnc.livechat.server.mq.UpdateAvatarEventSender;
import com.bnc.livechat.server.util.CommonUtil;
import com.bnc.livechat.server.util.DateUtils;
import com.bnc.livechat.server.util.LockUtils;
import com.bnc.neith.basic.exception.BybException;
import com.bnc.neith.basic.utils.JsonUtil;
import com.bnc.neith.cache.redis.RedisManager;
import com.bnc.neith.dubbo.filter.RpcContextUtils;
import com.byb.api.eum.LanguageIdEnum;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;

import javax.annotation.Resource;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

import static com.bnc.livechat.api.constant.FieldConstants.DEFAULT_COUNTRY_CODE;
import static com.bnc.livechat.api.constant.FieldConstants.MASK_PHONE_REGEX;
import static com.bnc.livechat.server.constant.RedisKeys.*;


/**
 * 好友联系人服务类
 *
 * @program: livechat-service
 * @description:
 * @author: Huang Ying
 * @create: 2021-07-19 16:15
 **/
@ALService
public class FriendServiceImpl implements FriendService {

    private static final Logger LOGGER = LoggerFactory.getLogger(FriendServiceImpl.class);
    /**
     * 好友联系人可用状态，默认值
     */
    private static final byte FRIEND_ENABLE = 1;

    @Value("${user.friend.phone.number.fetch.limit:1000}")
    private Integer friendPhoneNumFetchLimit;

    @Value("${user.friend.limit:1000}")
    private Integer friendLimit;

    @ALClient(timeout = 5000)
    private EsService esService;

    @Resource
    private EsManager esManager;

    @Resource
    private ImService imService;

    @Resource
    private ImUserService userService;

    @Resource
    private MessageConfig messageConfig;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Resource
    private RedisManager redisManager;

    @Resource
    private AddFriendEventSender addFriendEventSender;

    @Resource
    private ContactWithFriendEventSender contactWithFriendEventSender;

    @Resource
    private UpdateAvatarEventSender updateAvatarEventSender;

    @Value("${publish.event.add.friend:true}")
    private boolean publishAddFriendEvent;

    @Value("${batch.add.friends.max.size:100}")
    private int batchAddFriendsMaxSize;

    @Value("${friend.relation.types:#{null}}")
    private String friendRelationTypes;

    @Override
    public ALResponse<Void> addFriend(Long uid, FriendReq req) {
        if (StringUtils.isBlank(req.getOppositePhone()) && StringUtils.isBlank(req.getBncAccount())) {
            return ALResponse.error(ErrorCode.INVALID_PARAMS);
        }
        String languageId = RpcContextUtils.getLanguageId();

        // 接口调用，更新用户当日查询缓存上限
        Boolean cacheExist = redisManager.isExist(RedisKeys.FRIEND_FETCH_PHONE_NUMBER_CNT_LIMIT, uid);
        if (cacheExist) {
            // 次数自增1
            Integer fetchCnt = redisManager.get(RedisKeys.FRIEND_FETCH_PHONE_NUMBER_CNT_LIMIT, uid, Integer.class);
            if (fetchCnt >= friendPhoneNumFetchLimit) {
                LOGGER.warn("Failed to acquire friend phone number, operate exceed limit, {}", uid);
                return ALResponse.error(ErrorCode.OPERATION_TOO_FREQUENT);
            }

            fetchCnt++;
            // 设置到今天23:59:59的毫秒数
            redisManager.set(RedisKeys.FRIEND_FETCH_PHONE_NUMBER_CNT_LIMIT, uid, fetchCnt, DateUtils.getTodayEndTime(), TimeUnit.MILLISECONDS);
        } else {
            // 缓存不存在时，设置初始值为1
            // 设置到今天23:59:59的毫秒数
            redisManager.set(RedisKeys.FRIEND_FETCH_PHONE_NUMBER_CNT_LIMIT, uid, 1, DateUtils.getTodayEndTime(), TimeUnit.MILLISECONDS);
        }

        // 查询手机号是否为已注册
        SearchUserHit userHit = esService.userDetail(
                StringUtils.isNotBlank(req.getOppositePhone()) ? req.getOppositePhone() : req.getBncAccount());
        if (null == userHit) {
            return ALResponse.error(ErrorCode.PHONE_EXISTS);
        }

        if (StringUtils.isNotBlank(req.getBncAccount()) && !StringUtils.equals(userHit.getUserAccount(), req.getBncAccount())) {
            return ALResponse.error(ErrorCode.INVALID_PARAMS);
        }

        // 查看是否为自己加自己为好友
        if (Objects.equals(uid, userHit.getUid())) {
            return ALResponse.error(ErrorCode.FRIENDS_CANNOT_SELF);
        }

        // 查询好友关系是否存在
        SearchFriendsHit friendsHit = esService.friendsDetail(uid, userHit.getUid());
        if (null != friendsHit) {
            return ALResponse.error(ErrorCode.FRIENDS_EXISTS);
        }

        if (!tryAcquireAddFriendsReadWriteLock(uid)) {
            LOGGER.warn("Failed to acquire add friends read write lock,uid {}", uid);
            return ALResponse.error(ErrorCode.OPERATION_TOO_FREQUENT);
        }

        // 检查好友是否超过上限
        Integer cntFriends = esService.countFriends(uid);
        if (cntFriends >= friendLimit) {
            return ALResponse.error(ErrorCode.FRIENDS_EXCEED_LIMIT);
        }

        // 新增好友
        MQFriendsDoc friendsDoc = new MQFriendsDoc();
        friendsDoc.setUid(uid);
        friendsDoc.setOppositeUid(userHit.getUid());
        friendsDoc.setOppositePhone(userHit.getPhoneNumber());
        friendsDoc.setOppositeNameNotes(req.getOppositeNameNotes());
        friendsDoc.setOppositeAvatar(userHit.getAvatar());
        friendsDoc.setFriendStatus(FRIEND_ENABLE);
        friendsDoc.setCreateTime(System.currentTimeMillis());
        friendsDoc.setUpdateTime(System.currentTimeMillis());

        boolean flag = esService.indexFriends(friendsDoc);

        if (flag) {
            // 推送好友添加事件
            publishAddFriendEvent(uid, userHit.getUid());
            if (messageConfig.enableAddFriendMessage) {
                LockUtils.tryLock(redisTemplate, LOCK_KEY_ADD_FRIEND + uid + "_" + userHit.getUid(), uid + "_" + userHit.getUid(), ADD_FRIEND_LOCK_IN_SECONDS,
                        () -> imService.sendSystemTextMessage(userHit.getUid(), uid, LanguageIdEnum.isEn(languageId) ?
                                messageConfig.addFriendEn : messageConfig.addFriendIn));
            }

            // 推送重构后联系人的好友更新事件：新增好友场景
            contactWithFriendEventSender.sendMessageAsync(JsonUtil.toJson(friendsDoc));
            return ALResponse.SUCCESS;
        } else {
            return ALResponse.ERR;
        }
    }

    private void publishAddFriendEvent(Long uid, Long friendUid) {
        if (!publishAddFriendEvent) {
            return;
        }

        try {
            JSONObject message = new JSONObject();
            message.put("uid", uid);
            message.put("friendUid", friendUid);
            addFriendEventSender.sendMessageAsync(message.toJSONString());
        } catch (Throwable t) {
            LOGGER.error("Failed to publish add friend event", t);
        }
    }

    @Override
    public ALResponse<Void> updateFriend(Long uid, FriendUpdateReq req) {
        // 查询手机号是否为已注册
        SearchUserHit userHit = esService.userDetail(req.getOppositePhone());
        if (null == userHit) {
            return ALResponse.error(ErrorCode.PHONE_EXISTS);
        }

        // 查询好友关系是否存在
        SearchFriendsHit friendsHit = esService.friendsDetail(uid, userHit.getUid());
        if (null == friendsHit) {
            // 不存在时报错
            return ALResponse.error(ErrorCode.FRIENDS_NOT_EXISTS);
        }

        // 校验是否存在情侣关系
        //todo 加锁
        if (Objects.equals(req.getRelationshipType(), 1) && esService.existLovers(uid)) {
            return ALResponse.error(ErrorCode.FAILED_TO_LOVER_EXIST);
        }

        // 更新好友信息，手机号需要从user源头获取
        MQFriendsDoc friendsDoc = new MQFriendsDoc();
        friendsDoc.setUid(uid);
        friendsDoc.setOppositeUid(userHit.getUid());
        friendsDoc.setOppositePhone(userHit.getPhoneNumber());
        friendsDoc.setOppositeNameNotes(req.getOppositeNameNotes());
        friendsDoc.setOppositeAvatar(req.getAvatar());
        friendsDoc.setFriendStatus(req.getFriendStatus());
        friendsDoc.setUpdateTime(System.currentTimeMillis());
        friendsDoc.setRelationshipType(req.getRelationshipType());
        esService.updateFriends(friendsDoc);

        // 发送招财猫mq消息
        sendUpdateNotesMessageAsync(uid, userHit.getUid(), req.getOppositePhone(), req.getOppositeNameNotes());

        // 更新联系人信息，补充状态信息
        friendsDoc.setFriendStatus(friendsHit.getFriendStatus());
        contactWithFriendEventSender.sendMessageAsync(JsonUtil.toJson(friendsDoc));
        return ALResponse.SUCCESS;
    }

    /**
     * 发送招财猫mq消息
     *
     * @param uid
     * @param oppositePhone
     * @param oppositeNameNotes
     */
    private void sendUpdateNotesMessageAsync(Long uid, Long oppositeUid, String oppositePhone, String oppositeNameNotes) {
        JSONObject message = new JSONObject();
        message.put("uid", uid);
        message.put("friendUid", oppositeUid);
        updateAvatarEventSender.sendUpdateNotesMessageAsync(message.toJSONString());
    }

    @Override
    public ALResponse<Boolean> blockFriend(Long uid, Long friendUid) {
        if (esManager.isOfficialAccount(friendUid)) {
            LOGGER.warn("Try to block official account {} {}", uid, friendUid);
            ALResponse.success(false);
        }

        AtomicBoolean blockSuccess = new AtomicBoolean(false);

        String key = uid + "_" + friendUid;
        if (!LockUtils.tryLock(redisTemplate, LOCK_KEY_BLOCK_FRIEND + key, key, BLOCK_FRIEND_LOCK_IN_SECONDS,
                () -> blockSuccess.set(doBlock(uid, friendUid)))) {
            LOGGER.error("Block friend errors due to previous request is locking,{}", key);
            blockSuccess.set(false);
        }

        return ALResponse.success(blockSuccess.get());
    }

    private Boolean doBlock(Long uid, Long friendUid) {
        FriendDetailsResp friendDetails = esManager.getFriendDetails(uid, friendUid);

        //A添加了B,A已封锁B,非法操作
        if (Objects.nonNull(friendDetails)) {
            if (FriendBlockStatusEnum.BLOCKING.equals(CommonUtil.getBlockStatus(friendDetails, null))) {
                return false;
            }
        }

        boolean updateOriginSuccess = false;
        try {
            updateOriginSuccess = imService.blockingImAccount(uid, friendUid, true).getData();
        } catch (BybException ignored) {
        }

        if (!updateOriginSuccess) {
            return false;
        }

        return upsertFriend(uid, friendUid, friendDetails, FriendStatusEnum.DISABLE);
    }

    @Override
    public ALResponse<Boolean> unblockFriend(Long uid, Long friendUid) {
        if (esManager.isOfficialAccount(friendUid)) {
            LOGGER.error("Try to unblock official account {} {}", uid, friendUid);
            ALResponse.success(false);
        }

        AtomicBoolean doUnblockSuccess = new AtomicBoolean(false);

        String key = uid + "_" + friendUid;
        if (!LockUtils.tryLock(redisTemplate, LOCK_KEY_BLOCK_FRIEND + key, key, BLOCK_FRIEND_LOCK_IN_SECONDS,
                () -> doUnblockSuccess.set(doUnBlock(uid, friendUid)))) {
            LOGGER.error("Unblock friend errors due to previous request is locking,{}", key);
            doUnblockSuccess.set(false);
        }

        return ALResponse.success(doUnblockSuccess.get());
    }

    @Override
    public ALResponse<List<FriendProfileResp>> getFriendProfileInDialog(FriendsInDialogProfileReq req) {
        Instant start = Instant.now();
        List<List<Long>> combinedResult = imService.filerAccountsWithoutDialog(req.getUid(), req.getAccounts()).getData();

        List<Long> uidList = CollectionUtils.isNotEmpty(combinedResult) ? combinedResult.get(0) : Collections.emptyList();
        List<Long> officialAccountUidList = combinedResult.size() > 1 ? combinedResult.get(1) : Collections.emptyList();

        List<UserProfileResp> userProfiles = userService.getUserProfiles(uidList).getData();
        LOGGER.info("Query users {} took {}", uidList.size(), Duration.between(start, Instant.now()).toMillis());

        List<FriendDetailsResp> friendDetails = esManager.getFriendDetails(req.getUid(), uidList);
        LOGGER.info("Query friends {} took {}", uidList.size(), Duration.between(start, Instant.now()).toMillis());

        List<OfficialAccountResp> officialAccounts = esManager.getAllDefaultOfficialAccounts(true).stream()
                .filter(x -> officialAccountUidList.contains(x.getUid())).collect(Collectors.toList());

        List<FriendProfileResp> response = new ArrayList<>();

        if (CollectionUtils.isNotEmpty(userProfiles)) {
            response.addAll(overrideFieldsWithFriendDetails(userProfiles, friendDetails)
                    .stream().map(e -> {
                        FriendProfileResp resp = new FriendProfileResp();
                        resp.setFriendUid(e.getUid());
                        resp.setName(e.getName());
                        resp.setRemark(e.getRemark());
                        resp.setNickName(e.getNickName());
                        resp.setAvatar(e.getAvatar());
                        resp.setPhoneNumber(e.getPhoneNumber());
                        resp.setMaskPhoneNumber(Optional.ofNullable(e.getPhoneNumber()).orElse(StringUtils.EMPTY).replaceAll(MASK_PHONE_REGEX, "$1****$2"));
                        resp.setCountryCode(DEFAULT_COUNTRY_CODE);
                        return resp;
                    }).collect(Collectors.toList()));
        }

        if (CollectionUtils.isNotEmpty(officialAccounts)) {
            response.addAll(officialAccounts.stream().map(x -> {
                FriendProfileResp resp = new FriendProfileResp();
                resp.setFriendUid(x.getUid());
                resp.setName(x.getName());
                resp.setAvatar(x.getIcon());
                resp.setCountryCode(DEFAULT_COUNTRY_CODE);
                return resp;
            }).collect(Collectors.toList()));
        }

        LOGGER.info("Get friend profile in dialog,accounts count {},took {}", req.getAccounts().size(), Duration.between(start, Instant.now()).toMillis());

        return ALResponse.success(response);
    }

    @Override
    public ALResponse<List<FriendRelationTypeResp>> getAllFriendRelationTypes(FriendRelationTypeReq request) {
        if (StringUtils.isBlank(friendRelationTypes)) {
            return ALResponse.success(Collections.emptyList());
        }

        JSONArray jsonArray = JSONArray.parseArray(friendRelationTypes);

        List<FriendRelationTypeResp> relationTypes = jsonArray.stream().map(x -> {
            JSONObject object = (JSONObject) x;
            FriendRelationTypeResp resp = new FriendRelationTypeResp();
            resp.setRelationType(object.getInteger("type"));
            resp.setRelationName(object.getJSONObject("name").getString(request.getLanguageId()));
            return resp;
        }).collect(Collectors.toList());

        return ALResponse.success(relationTypes);
    }


    @Override
    public ALResponse<?> asyncAddFriends(BatchAddFriendsRequest req) {
        LOGGER.info("BatchAddFriendsRequest uid {} size {}", req.getUid(),
                CollectionUtils.isEmpty(req.getFriends()) ? 0 : req.getFriends().size());
        try {
            validateBatchAddFriendsRequest(req);
        } catch (BybException e) {
            LOGGER.warn("Batch add friends request validate failed", e);
            return ALResponse.error(e.getErrCode());
        }

        //请求幂等处理
        if (lockAddFriendsRequest(req)) {
            setLanguageId(req);
            addFriendEventSender.sendBatchAddFriendsInternalMessage(req);
        }

        return ALResponse.SUCCESS;
    }

    @Override
    public ALResponse<?> addFriends(BatchAddFriendsRequest req) {

        if (Objects.isNull(req) || CollectionUtils.isEmpty(req.getFriends())) {
            return ALResponse.SUCCESS;
        }

        if (!tryAcquireAddFriendsReadWriteLock(req.getUid())) {
            LOGGER.warn("Failed to acquire add friends read write lock,uid {}", req.getUid());
            return ALResponse.ERR;
        }

        try {
            if (exceedFriendsLimit(req)) {
                LOGGER.info("Friends limit exceeded,uid:{}", req.getUid());
                return ALResponse.SUCCESS;
            }

            List<UserProfileResp> userProfiles = esManager.getUserProfileByUidList(req.getFriends().stream()
                    .map(BatchAddFriendsRequest.Friend::getUid).collect(Collectors.toList()));

            List<MQFriendsDoc> mqFriendsDocs = req.getFriends().stream().map(x -> {
                UserProfileResp matchedUser = userProfiles.stream()
                        .filter(y -> Objects.equals(y.getUid(), x.getUid())).findFirst().orElse(null);

                if (Objects.isNull(matchedUser)) {
                    return null;
                } else {
                    MQFriendsDoc friendsDoc = new MQFriendsDoc();
                    friendsDoc.setUid(req.getUid());
                    friendsDoc.setOppositeUid(x.getUid());
                    friendsDoc.setOppositeNameNotes(x.getRemark());
                    friendsDoc.setOppositePhone(matchedUser.getPhoneNumber());
                    friendsDoc.setFriendStatus(FRIEND_ENABLE);
                    friendsDoc.setCreateTime(Instant.now().toEpochMilli());
                    friendsDoc.setUpdateTime(Instant.now().toEpochMilli());
                    return friendsDoc;
                }
            }).filter(Objects::nonNull).collect(Collectors.toList());

            LOGGER.info("Batch index friends for {} size {}", req.getUid(), mqFriendsDocs.size());
            esService.indexFriends(mqFriendsDocs);

            // 批量更新联系人信息，批量增加好友
            mqFriendsDocs.forEach(friendsDoc -> {
                contactWithFriendEventSender.sendMessageAsync(JsonUtil.toJson(friendsDoc));
            });
        } catch (Exception e) {
            LOGGER.error("batch index friends fail", e);
            unlockAddFriendsRequest(req);
            return ALResponse.ERR;
        }

        req.getFriends().forEach(x -> imService.sendSystemTextMessage(x.getUid(), req.getUid(),
                LanguageIdEnum.isEn(req.getLanguageId()) ? messageConfig.addFriendEn : messageConfig.addFriendIn));

        try {
            JSONObject message = new JSONObject();
            message.put("uid", req.getUid());
            message.put("friendUidList", req.getFriends().stream().map(BatchAddFriendsRequest.Friend::getUid).collect(Collectors.toList()));
            addFriendEventSender.sendBatchAddFriendsMessageAsync(message.toJSONString());
        } catch (Exception e) {
            LOGGER.error("Failed to publish batch add friends events", e);
        }

        unlockAddFriendsRequest(req);
        return ALResponse.SUCCESS;
    }

    private boolean exceedFriendsLimit(BatchAddFriendsRequest req) {
        Integer count = esService.countFriends(req.getUid());

        if (count >= friendLimit) {
            return true;
        }

        //截取未超过限制的好友
        req.setFriends(req.getFriends().stream().limit(friendLimit - count).collect(Collectors.toSet()));

        if (CollectionUtils.isEmpty(req.getFriends())) {
            return true;
        }

        return false;
    }

    /**
     * @description: 用户维度的添加好友读写锁，解决因ES写入延迟导致的添加好友数量超出限制问题
     * 对于某个用户的添加好友请求，加锁->获取好友数量->判断是否超出限制->添加好友->es index生效->锁释放，加锁时间需要大于等于ES写入延迟时间
     * @return: boolean
     * @author: zouxy@akulaku.com
     * @date: 2022/6/1
     */
    private boolean tryAcquireAddFriendsReadWriteLock(Long uid) {
        String lockKey = RedisKeys.ADD_FRIEND_READ_WRITE_LOCK + uid;
        return Boolean.TRUE.equals(redisTemplate.opsForValue().setIfAbsent(lockKey, uid, 1500, TimeUnit.MILLISECONDS));
    }

    private boolean lockAddFriendsRequest(BatchAddFriendsRequest req) {
        List<Long> friendUidList = req.getFriends().stream().map(BatchAddFriendsRequest.Friend::getUid)
                .sorted(Comparator.comparing(Long::longValue))
                .collect(Collectors.toList());

        try {
            String digest = CommonUtil.generateMD5(req.getUid() + friendUidList.stream().map(String::valueOf)
                    .collect(Collectors.joining("", "", "")));

            return redisManager.setIfAbsent(RedisKeys.ADD_FRIENDS_REQUEST_LOCK, digest, req.getUid().toString(), 12L, TimeUnit.HOURS);
        } catch (Exception e) {
            return true;
        }
    }

    private void unlockAddFriendsRequest(BatchAddFriendsRequest req) {
        List<Long> friendUidList = req.getFriends().stream().map(BatchAddFriendsRequest.Friend::getUid)
                .sorted(Comparator.comparing(Long::longValue))
                .collect(Collectors.toList());

        try {
            String digest = CommonUtil.generateMD5(req.getUid() + friendUidList.stream().map(String::valueOf)
                    .collect(Collectors.joining("", "", "")));

            redisManager.setKeyExpireTime(RedisKeys.ADD_FRIENDS_REQUEST_LOCK, digest, 1L, TimeUnit.SECONDS);
        } catch (Exception e) {
            LOGGER.error("Fail to unlock add friends request", e);
        }
    }

    private void validateBatchAddFriendsRequest(BatchAddFriendsRequest req) throws BybException {

        if (req.getFriends().size() > batchAddFriendsMaxSize) {
            throw BybException.getBybException(ErrorCode.INVALID_PARAMS, "Request too many friends");
        }

        ALResponse<UserProfileResp> userProfileResp = userService.getUserProfile(req.getUid());

        if (!userProfileResp.resultIsSuccess() || Objects.isNull(userProfileResp.getData())) {
            throw BybException.getBybException(ErrorCode.USER_NOT_FOUND, "User not found");
        }

        List<Long> friendsAdded = getFriendsAdded(req.getUid(),
                req.getFriends().stream().map(BatchAddFriendsRequest.Friend::getUid).collect(Collectors.toList()));

        //过滤自己和已存在的好友
        req.getFriends().removeIf(x -> Objects.isNull(x) ||
                Objects.equals(x.getUid(), req.getUid()) || friendsAdded.contains(x.getUid()));

        if (CollectionUtils.isEmpty(req.getFriends())) {
            throw BybException.getBybException(ErrorCode.INVALID_PARAMS, "Friends is empty");
        }

        //去除掉好友到达上限
        Integer friendsCnt = esService.countFriends(req.getUid());
        req.setFriends(req.getFriends().stream().limit(friendLimit - friendsCnt).collect(Collectors.toSet()));

        if (friendsCnt >= friendLimit || CollectionUtils.isEmpty(req.getFriends())) {
            throw BybException.getBybException(ErrorCode.FRIENDS_EXCEED_LIMIT, "Friends exceed");
        }
    }

    private List<Long> getFriendsAdded(Long uid, List<Long> friendsToAdd) {
        List<FriendDetailsResp> friendDetails = esManager.getFriendDetails(uid, friendsToAdd);

        if (CollectionUtils.isEmpty(friendDetails)) {
            return Collections.emptyList();
        }

        return friendDetails.stream().map(FriendDetailsResp::getUid).collect(Collectors.toList());
    }

    private void setLanguageId(BatchAddFriendsRequest req) {
        if (StringUtils.isBlank(req.getLanguageId())) {
            req.setLanguageId(RpcContextUtils.getLanguageId());
        }

        if (StringUtils.isBlank(req.getLanguageId())) {
            req.setLanguageId(com.bnc.livechat.api.eum.LanguageIdEnum.IN.toValue());
        }
    }

    private List<UserProfileResp> overrideFieldsWithFriendDetails(List<UserProfileResp> userProfileResp,
                                                                  List<FriendDetailsResp> friendDetailsResp) {
        userProfileResp.forEach(u -> {
            friendDetailsResp.stream()
                    .filter(f -> f.getUid().equals(u.getUid()))
                    .findAny()
                    .ifPresent(f -> u.setRemark(f.getRemark()));

            u.setName(CommonUtil.maskAccountName(u.getName()));
        });

        return userProfileResp;
    }


    private Boolean doUnBlock(Long uid, Long friendUid) {
        FriendDetailsResp friendDetails = esManager.getFriendDetails(uid, friendUid);

        //A未添加B,非法操作
        if (Objects.isNull(friendDetails)) {
            return false;
        }

        //A添加了B,A没有封锁B,非法操作
        if (FriendBlockStatusEnum.UNBLOCK.equals(CommonUtil.getBlockStatus(friendDetails, null))) {
            return false;
        }

        boolean updateOriginSuccess = false;
        try {
            updateOriginSuccess = imService.blockingImAccount(uid, friendUid, false).getData();
        } catch (BybException e) {
            LOGGER.info("update origin status errors", e);
            String code = e.getErrCode();
            //腾讯IM的状态为未封锁，与本地好友状态不一致，以腾讯IM的状态为准
            if (StringUtils.equals(code, ImErrorCode.ACCOUNT_UNBLOCKED)) {
                updateOriginSuccess = true;
            }
        }

        if (!updateOriginSuccess) {
            return false;
        }

        try {
            boolean isDel = esService.delFriend(uid, friendUid);
            if (isDel) {
                // 删除好友成功后，更新联系人信息（移除好友场景）
                MQFriendsDoc friendsDoc = new MQFriendsDoc();
                friendsDoc.setUid(uid);
                friendsDoc.setOppositeUid(friendUid);
                friendsDoc.setFriendStatus(FriendStatusEnum.DISABLE.getValue());
                contactWithFriendEventSender.sendMessageAsync(JsonUtil.toJson(friendsDoc));
            }
            return isDel;
        } catch (Throwable t) {
            LOGGER.error("Failed to remove friend {} {}", uid, friendUid, t);
            return false;
        }
    }


    private boolean upsertFriend(Long uid, Long friendUid, FriendDetailsResp friendDetails, FriendStatusEnum friendStatus) {
        if (Objects.nonNull(friendDetails)) {
            LOGGER.info("Update friendStatus[{}] from {} to {}", friendStatus.getValue(), uid, friendUid);
            MQFriendsDoc friendsDoc = new MQFriendsDoc();
            friendsDoc.setUid(uid);
            friendsDoc.setOppositeUid(friendUid);
            friendsDoc.setFriendStatus(friendStatus.getValue());
            friendsDoc.setUpdateTime(Instant.now().toEpochMilli());

            try {
                return esService.updateFriends(friendsDoc);
                // 这里是对一个不存在好友关系的人设置封锁状态，不需要更新重构的联系人索引
            } catch (Throwable t) {
                LOGGER.error("updateFriendStatus on ES errors", t);
                return false;
            }
        } else {
            LOGGER.info("Add friend with status[{}] from {} to {}", friendStatus, uid, friendUid);
            UserProfileResp friendProfile = userService.getUserProfile(friendUid).getData();
            // 新增好友
            MQFriendsDoc friendsDoc = new MQFriendsDoc();
            friendsDoc.setUid(uid);
            friendsDoc.setOppositeUid(friendProfile.getUid());
            friendsDoc.setOppositePhone(friendProfile.getPhoneNumber());
            friendsDoc.setOppositeNameNotes(friendProfile.getNickName());
            friendsDoc.setOppositeAvatar(friendProfile.getAvatar());
            //设置为封锁状态
            friendsDoc.setFriendStatus(FriendStatusEnum.DISABLE.getValue());
            friendsDoc.setCreateTime(Instant.now().toEpochMilli());
            friendsDoc.setUpdateTime(Instant.now().toEpochMilli());

            try {
                boolean isIndex = esService.indexFriends(friendsDoc);
                if (isIndex) {
                    // 拉黑好友（封锁好友操作），推送重构联系人好友更新：移除好友场景
                    contactWithFriendEventSender.sendMessageAsync(JsonUtil.toJson(friendsDoc));
                }
                return isIndex;
            } catch (Throwable t) {
                LOGGER.error("addAndBlockingFriend on ES errors", t);
                return false;
            }
        }
    }

}
