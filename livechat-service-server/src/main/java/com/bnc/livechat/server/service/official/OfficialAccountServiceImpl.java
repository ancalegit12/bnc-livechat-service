package com.bnc.livechat.server.service.official;

import com.akulaku.platform.components.base.util.domain.ALResponse;
import com.akulaku.platform.components.serviceframework.server.annotations.ALService;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.bnc.livechat.api.dto.OfficialAccountFullPushReq;
import com.bnc.livechat.api.dto.UserProfileResp;
import com.bnc.livechat.api.dto.client.DialogData;
import com.bnc.livechat.api.dto.client.OfficialAccountPayload;
import com.bnc.livechat.api.dto.message.MessageSource;
import com.bnc.livechat.api.dto.message.template.PostTemplate;
import com.bnc.livechat.api.dto.official.*;
import com.bnc.livechat.api.eum.ConversationTypeEnum;
import com.bnc.livechat.api.eum.LanguageIdEnum;
import com.bnc.livechat.api.eum.MessageTypeEnum;
import com.bnc.livechat.api.eum.ShareSceneEnum;
import com.bnc.livechat.api.exception.ErrorCode;
import com.bnc.livechat.api.service.ImService;
import com.bnc.livechat.api.service.ImUserService;
import com.bnc.livechat.api.service.OfficialAccountService;
import com.bnc.livechat.server.common.TaskThreadPoolFactory;
import com.bnc.livechat.server.config.MessageConfig;
import com.bnc.livechat.server.config.OfficialSMSwitchConfig;
import com.bnc.livechat.server.constant.RedisKeys;
import com.bnc.livechat.server.entity.OfficialAccountPost;
import com.bnc.livechat.server.manager.EsManager;
import com.bnc.livechat.server.mapper.OfficialAccountPostMapper;
import com.bnc.livechat.server.mapper.UserMapper;
import com.bnc.livechat.server.mq.MessagePipeSender;
import com.bnc.livechat.server.util.*;
import com.bnc.neith.basic.exception.BybException;
import com.bnc.neith.basic.page.BNCPageHelper;
import com.bnc.neith.basic.page.BNCPageUtils;
import com.bnc.neith.cache.redis.RedisManager;
import com.bnc.neith.dubbo.filter.RpcContextUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.DefaultTypedTuple;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.LongStream;

import static com.bnc.livechat.server.constant.RedisKeys.LOCK_KEY_SUBSCRIBE_OFFICIAL_ACCOUNT;
import static com.bnc.livechat.server.constant.RedisKeys.SUBSCRIBE_OFFICIAL_ACCOUNT_LOCK_IN_SECONDS;

@ALService
@Slf4j
public class OfficialAccountServiceImpl implements OfficialAccountService {

    @Resource
    private ImService imService;

    @Resource
    private UserMapper userMapper;

    @Resource
    private ImUserService userService;

    @Resource
    private EsManager esManager;

    @Resource
    private MessageConfig messageConfig;

    @Resource
    private OfficialAccountPostMapper officialAccountPostMapper;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Resource
    private RedisUtils redisUtils;

    @Resource
    private RedisManager redisManager;

    @Resource
    private OfficialSMSwitchConfig officialSMSwitchConfig;

    @Resource
    private MessagePipeSender messagePipeSender;

    @Value("${batch.subscribe.thread:10}")
    private int batchSubscribeThread;

    @Value("${send.msg.after.subscribe.disabled:true}")
    private boolean sendMsgAfterSubscribeDisabled;

    @Value("${official.message.ids:#{null}}")
    private String officialMessageIds;

    private static final Logger LOGGER = LoggerFactory.getLogger(OfficialAccountServiceImpl.class);

    private final static long HOUR_OF_MINUTE = 60L;
    private final static long DAY_OF_MINUTE = 1440L;
    private final static long MONTH_OF_MINUTE = 44640L;

    @Override
    public ALResponse<?> sendPostToSubscribers(OfficialAccountPostReq req) {
        LOGGER.info("Official account post req {}", req);
        if (!messageConfig.enableFullPush) {
            return ALResponse.error(ErrorCode.OFFICIAL_ACCOUNT_POST_ERROR, "Full push has been disabled");
        }

        if (!validatePostParams(req)) {
            return ALResponse.error(ErrorCode.OFFICIAL_ACCOUNT_POST_ERROR, "Missing params");
        }

        OfficialAccountResp officialAccount = esManager.getOfficialAccount(req.getOfficialAccountId());
        if (Objects.isNull(officialAccount)) {
            return ALResponse.error(ErrorCode.OFFICIAL_ACCOUNT_NOT_EXISTS);
        }

        if (StringUtils.isBlank(officialAccount.getTag())) {
            return ALResponse.error(ErrorCode.OFFICIAL_ACCOUNT_POST_ERROR, "Missing tag,officialAccountId " + req.getOfficialAccountId());
        }

        if (!FullPushRateLimiter.tryAcquire()) {
            LOGGER.info("Acquires full push rate permit failed");
            return ALResponse.error(ErrorCode.OFFICIAL_ACCOUNT_POST_ERROR, "Acquires full push rate permit failed");
        }

        Map<String, Object> content = new HashMap<>();

        if (MessageTypeEnum.TEXT.equals(req.getType())) {
            if (StringUtils.isBlank(req.getContent())) {
                return ALResponse.error(ErrorCode.OFFICIAL_ACCOUNT_POST_ERROR, "Missing text");
            }

            content.put("text", req.getContent());
        } else if (MessageTypeEnum.IMG.equals(req.getType())) {
            if (StringUtils.isBlank(req.getImage())) {
                return ALResponse.error(ErrorCode.OFFICIAL_ACCOUNT_POST_ERROR, "Missing image");
            }

            content.put("url", req.getImage());
            if (req.getWidth() != null && req.getHeight() != null) {
                content.put("width", req.getWidth());
                content.put("height", req.getHeight());
            }

        } else if (MessageTypeEnum.OFFICIAL_ACCOUNT_POST.equals(req.getType())) {
            PostTemplate postTemplate = new PostTemplate();
            postTemplate.setContent(req.getContent());
            postTemplate.setImage(req.getImage());

            // 链接上拼接上文章ID
            String linkDecorated = this.articleLinkDecorate(req);

            postTemplate.setLink(linkDecorated);

            postTemplate.setPrompt(req.getPrompt());
            postTemplate.setPromptIcon(req.getPromptIcon());
            content = CommonUtil.objectToMap(postTemplate);
            // 新文章放入缓存中，等待首页资讯流获取
            OfficialAccountPost post = officialAccountPostMapper.query(req.getPostId());
            Boolean postAddCacheSuccess = redisUtils.zSetAdd(RedisKeys.OFFICIAL_ARTICLE_LIST, post, post.getPostTime());
            if (!postAddCacheSuccess) {
                log.error("art cache fail id={}", req.getPostId());
                return ALResponse.error(ErrorCode.OFFICIAL_ACCOUNT_POST_ERROR, "add to cache fail");
            }
        } else {
            return ALResponse.error(ErrorCode.OFFICIAL_ACCOUNT_POST_ERROR, "Unsupported message type");
        }

        OfficialAccountFullPushReq fullPushReq = new OfficialAccountFullPushReq();
        fullPushReq.setOfficialAccount(officialAccount);
        fullPushReq.setType(req.getType());
        fullPushReq.setContent(content);
        fullPushReq.setEnableOfflinePush(req.isEnableOfflinePush());
        fullPushReq.setOfflinePushTitle(req.getOfflinePushTitle());
        fullPushReq.setOfflinePushContent(req.getOfflinePushContent());
        fullPushReq.setEnv(req.getEnv());

        try {
            return imService.officialAccountFullPush(fullPushReq);
        } catch (BybException e) {
            return ALResponse.error(e.getErrCode());
        }
    }

    private boolean validatePostParams(OfficialAccountPostReq req) {
        if (Objects.isNull(req) || Objects.isNull(req.getOfficialAccountId())) {
            return false;
        }

        if (MessageTypeEnum.OFFICIAL_ACCOUNT_POST.equals(req.getType()) && StringUtils.isBlank(req.getPrompt())) {
            return false;
        }

        if (StringUtils.isBlank(req.getContent()) && StringUtils.isBlank(req.getImage()) && StringUtils.isBlank(req.getLink())) {
            return false;
        }

        return !req.isEnableOfflinePush() || (!StringUtils.isBlank(req.getOfflinePushTitle()) && !StringUtils.isBlank(req.getOfflinePushContent()));
    }

    @Override
    public ALResponse<?> subscribe(Long subscriberUid, Long officialAccountId) {
        AtomicBoolean subscribeSuccess = new AtomicBoolean(false);

        String key = subscriberUid + "_" + officialAccountId;
        if (!LockUtils.tryLock(redisTemplate, LOCK_KEY_SUBSCRIBE_OFFICIAL_ACCOUNT + key, key, SUBSCRIBE_OFFICIAL_ACCOUNT_LOCK_IN_SECONDS,
                () -> subscribeSuccess.set(doSubscribe(subscriberUid, officialAccountId)))) {
            LOGGER.error("Subscribe officialAccount errors due to previous request is locking,{}", key);
            subscribeSuccess.set(false);
        }
        if (!subscribeSuccess.get()) {
            return ALResponse.error(ErrorCode.SUBSCRIBE_OFFICIAL_ACCOUNT_FAILED);
        }

        //订阅成功，发送消息   加个开关，等待8线支持公众号单独发消息，再放开。
        if (!sendMsgAfterSubscribeDisabled) {
            esManager.getAllDefaultOfficialAccounts(true).stream()
                    .filter(x -> Objects.equals(x.getOfficialAccountId(), officialAccountId))
                    .findFirst().ifPresent(officialAccount -> {
                        String languageId = RpcContextUtils.getLanguageId();
                        AtomicReference<String> content = new AtomicReference<>();
                        if (!StringUtils.isBlank(officialMessageIds)) {
                            JSONArray jsonArray = JSONArray.parseArray(officialMessageIds);
                            jsonArray.stream().forEach(e -> {
                                JSONObject object = (JSONObject) e;
                                if (object.getInteger("id").equals(officialAccountId.intValue())) {
                                    content.set(object.getJSONObject("name").getString(languageId));
                                }
                            });
                            if (!StringUtils.isEmpty(content.get())) {
                                sendMessageAfterSubscribe(subscriberUid, officialAccount.getUid(), content.get());
                            }
                        }

                    });
        }

        return ALResponse.SUCCESS;
    }

    private void sendMessageAfterSubscribe(Long uid, Long officialUid, String content) {
        MessageSource<Map<String, Object>> source = new MessageSource<>();
        source.setFrom(officialUid);
        source.setTo(uid.toString());
        source.setConversationType(ConversationTypeEnum.OFFICIAL_ACCOUNT.getValue());
        source.setMessageType(MessageTypeEnum.TEXT.getValue());

        Map<String, Object> contentMap = new HashMap<>();
        contentMap.put("text", content);
        source.setPayload(contentMap);

        messagePipeSender.sendMessage(source);
    }

    private Boolean doSubscribe(Long subscriberUid, Long officialAccountId) {
        if (esManager.isSubscribedOfficialAccount(subscriberUid, officialAccountId)) {
            LOGGER.info("User is already subscribed this officialAccount,{} {}", subscriberUid, officialAccountId);
            return true;
        }

        OfficialAccountResp officialAccount = esManager.getOfficialAccount(officialAccountId);
        if (Objects.isNull(officialAccount)) {
            LOGGER.error("officialAccount not exists,{} {}", subscriberUid, officialAccountId);
            return false;
        }

        if (messageConfig.updateUserTag) {
            //add tag
            ALResponse<Boolean> added = imService.addTags(subscriberUid, Collections.singletonList(officialAccount.getTag()));
            if (!added.resultIsSuccess() || !added.getData()) {
                return false;
            }
        }
        return esManager.subscribeOfficialAccount(subscriberUid, officialAccountId, officialAccount.getDefaultSubscribed());
    }


    @Override
    public ALResponse<?> unsubscribe(Long subscriberUid, Long officialAccountId) {

        AtomicBoolean unsubscribeSuccess = new AtomicBoolean(false);

        String key = subscriberUid + "_" + officialAccountId;
        if (!LockUtils.tryLock(redisTemplate, LOCK_KEY_SUBSCRIBE_OFFICIAL_ACCOUNT + key, key, SUBSCRIBE_OFFICIAL_ACCOUNT_LOCK_IN_SECONDS,
                () -> unsubscribeSuccess.set(doUnsubscribe(subscriberUid, officialAccountId)))) {
            LOGGER.error("Unsubscribe officialAccount errors due to previous request is locking,{}", key);
            unsubscribeSuccess.set(false);
        }

        if (!unsubscribeSuccess.get()) {
            return ALResponse.error(ErrorCode.UNSUBSCRIBE_OFFICIAL_ACCOUNT_FAILED);
        }

        return ALResponse.SUCCESS;
    }

    private boolean doUnsubscribe(Long subscriberUid, Long officialAccountId) {

        if (!esManager.isSubscribedOfficialAccount(subscriberUid, officialAccountId)) {
            LOGGER.error("User is already unsubscribed this officialAccount,{} {}", subscriberUid, officialAccountId);
            return false;
        }

        OfficialAccountResp officialAccount = esManager.getOfficialAccount(officialAccountId);
        if (Objects.isNull(officialAccount)) {
            LOGGER.error("officialAccount not exists,{} {}", subscriberUid, officialAccountId);
            return false;
        }

        //remove tag
        if (messageConfig.updateUserTag) {
            ALResponse<Boolean> removed = imService.removeTags(subscriberUid, Collections.singletonList(officialAccount.getTag()));

            if (!removed.resultIsSuccess() || !removed.getData()) {
                return false;
            }
        }

        return esManager.unsubscribeOfficialAccount(subscriberUid, officialAccountId, officialAccount.getDefaultSubscribed());
    }

    @Override
    public ALResponse<OfficialAccountDetailsResp> getOfficialAccountDetails(Long subscriberUid, Long officialAccountId, String languageId) {
        OfficialAccountDetailsResp detailsResp = new OfficialAccountDetailsResp();
        Optional.ofNullable(esManager.getOfficialAccount(officialAccountId)).ifPresent(x -> {
            detailsResp.setOfficialAccountId(x.getOfficialAccountId());
            detailsResp.setOfficialAccountUid(x.getUid());
            detailsResp.setName(x.getName());
            detailsResp.setIcon(x.getIcon());
            detailsResp.setDesc(LanguageIdEnum.isEn(languageId) ? x.getDescEn() : x.getDescIn());
            detailsResp.setSubscribed(esManager.isSubscribedOfficialAccount(subscriberUid, officialAccountId));
        });

        return ALResponse.success(detailsResp);
    }

    @Override
    public ALResponse<List<OfficialAccountResp>> getAllDefaultOfficialAccounts() {
        List<OfficialAccountResp> allDefaultOfficialAccounts = esManager.getAllDefaultOfficialAccounts(true);

        if (CollectionUtils.isEmpty(allDefaultOfficialAccounts)) {
            LOGGER.error("No default official account available");
            return ALResponse.success(Collections.emptyList());
        }

        return ALResponse.success(allDefaultOfficialAccounts);
    }

    @Override
    public ALResponse<Void> subscribeAllDefaultOfficialAccounts(Long subscriberUid) {

        if (!messageConfig.updateUserTag) {
            return ALResponse.SUCCESS;
        }

        List<OfficialAccountResp> allDefaultOfficialAccounts = esManager.getAllDefaultOfficialAccounts(false);
        if (CollectionUtils.isEmpty(allDefaultOfficialAccounts)) {
            LOGGER.error("No default official account available");
            return ALResponse.SUCCESS;
        }

        List<String> tags = allDefaultOfficialAccounts.stream().map(OfficialAccountResp::getTag).collect(Collectors.toList());

        if (CollectionUtils.isEmpty(tags)) {
            LOGGER.error("Official account tag is absent");
            return ALResponse.SUCCESS;
        }

        LOGGER.info("Subscribe default official accounts for user {}", subscriberUid);

        PollerUtils.poll(5, 200, () -> {
            ALResponse<Boolean> response = imService.addTags(subscriberUid, tags);
            return response.resultIsSuccess() && response.getData();
        });

        return ALResponse.SUCCESS;
    }

    @Override
    public ALResponse<DialogData> getOfficialAccountDialogData(Long fromUserId, Long officialAccountUid, LanguageIdEnum languageId) throws BybException {
        UserProfileResp userProfile = userService.getUserProfile(fromUserId).getData();

        if (Objects.isNull(userProfile)) {
            throw BybException.getBybException(ErrorCode.USER_NOT_FOUND, "User " + fromUserId + " Not Found");
        }

        OfficialAccountResp officialAccount = Optional.ofNullable(esManager.getOfficialAccountByUid(officialAccountUid))
                .orElseThrow(() ->
                        BybException.getBybException(ErrorCode.OFFICIAL_ACCOUNT_NOT_EXISTS, "officialAccount " + officialAccountUid + " Not Found"));

        DialogData dialogData = new DialogData();
        OfficialAccountPayload payload = new OfficialAccountPayload();
        dialogData.setPayload(payload);
        dialogData.setFromUserId(fromUserId);
        dialogData.setFromUserAvatar(userProfile.getAvatar());
        dialogData.setFromUserNickname(userProfile.getNickName());

        dialogData.setToUserId(officialAccountUid);
        dialogData.setToUserAvatar(officialAccount.getIcon());
        dialogData.setToUserNickname(officialAccount.getName());
        dialogData.setMenu("");

        boolean subscribed = esManager.isSubscribedOfficialAccount(fromUserId, officialAccount.getOfficialAccountId());

        dialogData.setTransparent(setupTransparentDataForOfficialAccount(fromUserId, officialAccount, subscribed));

        payload.setOfficialAccountId(officialAccount.getOfficialAccountId());
        payload.setSubscribed(subscribed);
        payload.setBncAccount(userProfile.getBncAccount());
        payload.setOfficialAccountId(officialAccount.getOfficialAccountId());
        payload.setToBncAccount("");

        return ALResponse.success(dialogData);
    }

    @Override
    public ALResponse<Void> addTagsForPreviewAccounts() {
        if (StringUtils.isBlank(messageConfig.officialAccountEnvPreTag)) {
            LOGGER.error("No official account Env PRE tag set");
            return ALResponse.SUCCESS;
        }

        if (CollectionUtils.isEmpty(messageConfig.previewAccounts)) {
            LOGGER.error("No preview accounts set");
            return ALResponse.SUCCESS;
        }

        messageConfig.previewAccounts.forEach(phoneNumber -> {
            try {
                LOGGER.info("Set up preview account for {} ", phoneNumber);

                Long uid = esManager.getUidByPhoneNumber(phoneNumber);
                if (Objects.isNull(uid)) {
                    LOGGER.info("Failed to Set up preview account for {},user not found", phoneNumber);
                    return;
                }

                ALResponse<Boolean> setTagResponse = imService.addTags(uid, Collections.singletonList(messageConfig.officialAccountEnvPreTag));

                if (!setTagResponse.resultIsSuccess() || !setTagResponse.getData()) {
                    LOGGER.info("Failed to Set up preview account for {} {},adding tags failed", phoneNumber, uid);
                }
            } catch (Throwable t) {
                LOGGER.error("Failed to add tags for preview account {}", phoneNumber);
            }
        });

        return ALResponse.SUCCESS;
    }

    private String setupTransparentDataForOfficialAccount(Long fromUserId, OfficialAccountResp officialAccount, boolean subscribed) {
        JSONObject data = new JSONObject();
        data.put("subscribed", subscribed);
        data.put("officialAccountId", officialAccount.getOfficialAccountId());
        data.put("toUserPhoneNumber", "");

        return data.toJSONString();
    }

    @Override
    public ALResponse<Void> addToArticle(AddNumberOfArticleReq addNumberOfArticleReq) {
        //  先获取一个key
        Long readNum = redisManager.get(RedisKeys.OFFICIAL_ARTICLE_READ_NUM, addNumberOfArticleReq.getPostId(), Long.class);
        if (Objects.nonNull(readNum)) {
            // 阅读量 + 1
            redisManager.increment(RedisKeys.OFFICIAL_ARTICLE_READ_NUM, addNumberOfArticleReq.getPostId(), 1);

            // 重置阅读量的过期时间
            redisManager.setKeyExpireTime(RedisKeys.OFFICIAL_ARTICLE_READ_NUM, addNumberOfArticleReq.getPostId(), 30L, TimeUnit.DAYS);
            return ALResponse.SUCCESS;
        }

        // 如果没有缓存，则从1w - 2w 之间获取一个随机数
        long randomReadNum = 10000 + 1;
        log.info("addToArticle cache expired postId={}, randomNum={}", addNumberOfArticleReq.getPostId(), randomReadNum);
        redisManager.set(RedisKeys.OFFICIAL_ARTICLE_READ_NUM, addNumberOfArticleReq.getPostId(), randomReadNum, 30L, TimeUnit.DAYS);

        return ALResponse.SUCCESS;
    }


    @Override
    public ALResponse<OfficialAccountArticleReadInfo> getArticleInfo(GetArticleInfoReq getArticleInfoReq) {
        OfficialAccountPost officialAccountPost = officialAccountPostMapper.query(getArticleInfoReq.getPostId());

        // 从redis中获取文章的阅读数量
        long readNum = this.officialArticleNumFormCache(getArticleInfoReq.getPostId());

        // 获取创建时间
        Long postTime = redisManager.get(RedisKeys.OFFICIAL_ARTICLE_POST_TIME, getArticleInfoReq.getPostId(), Long.class);
        if (Objects.isNull(postTime)) {

            if (Objects.isNull(officialAccountPost)) {
                log.error("getArticleInfo article not found postId={}", getArticleInfoReq.getPostId());
                return ALResponse.ERR;
            }

            redisManager.set(RedisKeys.OFFICIAL_ARTICLE_POST_TIME, getArticleInfoReq.getPostId(), officialAccountPost.getPostTime(), 30L, TimeUnit.DAYS);

            postTime = officialAccountPost.getPostTime();
        }

        // 日期格式化
        String postTimeFormat = articleTimeFormat(postTime, getArticleInfoReq.getLanguageId());

        // 阅读量格式处理
        String language = RpcContextUtils.getLanguageId();
        String readNumFormat = CommonUtil.numberFormatToK(readNum);
        OfficialAccountArticleReadInfo readInfo = new OfficialAccountArticleReadInfo();
        readInfo.setCreateTime(postTimeFormat);
        readInfo.setReadNumber(readNumFormat);
        readInfo.setOfficialAccountId(officialAccountPost.getOfficialAccountId());

        if ("en".equals(language)) {
            readInfo.setTitle(officialAccountPost.getTitleEn());
        } else {
            readInfo.setTitle(officialAccountPost.getTitleIdn());
        }

        log.info("getArticleInfo postId={}, postTime={}, readNum={}", getArticleInfoReq.getPostId(), postTimeFormat, readNum);

        return ALResponse.success(readInfo);
    }

    @Override
    public ALResponse<BNCPageHelper<OfficialArtsResp>> getArtList(OfficialArtsReq officialArtsReq) {
        String languageId = RpcContextUtils.getLanguageId();

//        // 文章缓存
//        if (getThisPageExistArts(officialArtsReq)) {
//            return getArtListWithCache(officialArtsReq);
//        }

        // 分页查询
        OfficialAccountPost officialAccountPost = new OfficialAccountPost();
        officialAccountPost.setStatus(OfficialAccountPost.STATUS_POST);
        officialAccountPost.setType(OfficialAccountPost.TYPE_LINK);
        Optional.ofNullable(officialArtsReq.getOfficialAccountId())
                .ifPresent(id -> officialAccountPost.setOfficialAccountId(officialArtsReq.getOfficialAccountId()));

        PageInfo<OfficialAccountPost> officialAccountPostPage = PageHelper.startPage(officialArtsReq.getCurrentPage(), officialArtsReq.getPageSize())
                .doSelectPageInfo(() -> officialAccountPostMapper.selectListBySelectiveOrderByPostTime(officialAccountPost));
        PageInfo<OfficialArtsResp> officialArtsRespPage = new PageInfo<>();
        BeanUtils.copyProperties(officialAccountPostPage, officialArtsRespPage);

        // 格式转换
        List<OfficialArtsResp> officialArtsRespList = new ArrayList<>();
        officialAccountPostPage.getList().forEach(post -> {
            OfficialArtsResp officialArtsResp;
            try {
                officialArtsResp = new OfficialArtsResp();
                officialArtsResp.setIcon(post.getCover());
                // 阅读量处理
                officialArtsResp.setReadNum(CommonUtil.numberFormatToK(this.officialArticleNumFormCache(post.getId()), languageId));
                // 获取公众号名称 判空
                officialArtsResp.setTarget(esManager.getOfficialAccount(post.getOfficialAccountId()).getTag());
                // 文章的发布日期间隔格式处理
                officialArtsResp.setPostTime(getTimeIntervalFromNow(post.getPostTime(), languageId));
                officialArtsResp.setUrl(post.getLink());
                officialArtsResp.setTitle(post.getTitleIdn());
                officialArtsResp.setPostTimestamp(post.getPostTime());
                if ("en".equals(languageId)) {
                    officialArtsResp.setTitle(post.getTitleEn());
                }
            } catch (Exception e) {
                log.error("getArtList arts transfer error skipped Id={} , message", post.getId(), e);
                return;
            }
            officialArtsRespList.add(officialArtsResp);
        });

        // 文章排序
        officialArtsRespList.sort(Comparator.comparingLong(OfficialArtsResp::getPostTimestamp).reversed());
        officialArtsRespPage.setList(officialArtsRespList);

        // 文章缓存设置
        List<OfficialAccountPost> list = officialAccountPostPage.getList();
        Set<ZSetOperations.TypedTuple<Object>> cacheList = list.stream()
                .map(post -> new DefaultTypedTuple<>((Object) post, post.getPostTime().doubleValue()))
                .collect(Collectors.toSet());
        redisUtils.zSetAdd(RedisKeys.OFFICIAL_ARTICLE_LIST, cacheList);
        redisUtils.setKeyExpireTime(RedisKeys.OFFICIAL_ARTICLE_LIST, "", 7L, TimeUnit.DAYS);

        return ALResponse.success(BNCPageUtils.warpBNCPageHelper(officialArtsRespPage));
    }

    private Boolean getThisPageExistArts(OfficialArtsReq officialArtsReq) {
        // 缓存分页查询
        long start = (officialArtsReq.getCurrentPage() - 1) * officialArtsReq.getPageSize();
        Set<Object> list = redisUtils.zSetReverseRange(RedisKeys.OFFICIAL_ARTICLE_LIST, start, start + (officialArtsReq.getPageSize() - 1));
        return CollectionUtils.isNotEmpty(list);
    }

    private ALResponse<BNCPageHelper<OfficialArtsResp>> getArtListWithCache(OfficialArtsReq officialArtsReq) {
        String languageId = RpcContextUtils.getLanguageId();

        // 缓存分页查询
        long start = (officialArtsReq.getCurrentPage() - 1) * officialArtsReq.getPageSize();
        Set<Object> arts = redisUtils.zSetReverseRange(RedisKeys.OFFICIAL_ARTICLE_LIST, start, start + (officialArtsReq.getPageSize() - 1));

        // 格式转换
        List<OfficialArtsResp> officialArtsRespList = new ArrayList<>();
        arts.forEach(obj -> {
            OfficialAccountPost post = (OfficialAccountPost) obj;
            OfficialArtsResp officialArtsResp;
            try {
                officialArtsResp = new OfficialArtsResp();
                officialArtsResp.setIcon(post.getCover());
                // 阅读量处理
                officialArtsResp.setReadNum(CommonUtil.numberFormatToK(this.officialArticleNumFormCache(post.getId()), languageId));
                // 获取公众号名称 判空
                officialArtsResp.setTarget(esManager.getOfficialAccount(post.getOfficialAccountId()).getTag());
                // 文章的发布日期间隔格式处理
                officialArtsResp.setPostTime(getTimeIntervalFromNow(post.getPostTime(), languageId));
                officialArtsResp.setUrl(post.getLink());
                officialArtsResp.setTitle(post.getTitleIdn());
                officialArtsResp.setPostTimestamp(post.getPostTime());
                if ("en".equals(languageId)) {
                    officialArtsResp.setTitle(post.getTitleEn());
                }
            } catch (Exception e) {
                log.error("getArtListWithCache arts transfer error skipped Id={} , message", post.getId(), e);
                return;
            }
            officialArtsRespList.add(officialArtsResp);
        });
        // 总数获取, 文章翻页肯可能会跳页，查数据总数更稳妥
        long total = officialAccountPostMapper.selectCount();
        // 总页数获取
        BigDecimal pageSizeDe = new BigDecimal(String.valueOf(officialArtsReq.getPageSize()));
        BigDecimal totalDe = new BigDecimal(String.valueOf(total));
        BigDecimal pages = totalDe.divide(pageSizeDe, 0, BigDecimal.ROUND_UP);


        // 分页参数构造
        PageInfo<OfficialArtsResp> officialArtsRespPage = new PageInfo<>();
        officialArtsRespPage.setPageSize(officialArtsReq.getPageSize());
        officialArtsRespPage.setPageNum(officialArtsReq.getCurrentPage());
        officialArtsRespPage.setPages(pages.intValue());
        officialArtsRespPage.setTotal(total);

        officialArtsRespPage.setList(officialArtsRespList);

        return ALResponse.success(BNCPageUtils.warpBNCPageHelper(officialArtsRespPage));
    }

    @Override
    public ALResponse<BNCPageHelper<OfficialArtsResp>> getOfficialAccountArtPage(OfficialArtsReq officialArtsReq) {
        String languageId = RpcContextUtils.getLanguageId();
        if (Objects.isNull(officialArtsReq.getOfficialAccountId()) || 0 == officialArtsReq.getOfficialAccountId()) {
            log.error("getOfficialAccountArtPage OfficialAccountId is empty uid={}", RpcContextUtils.getUid());
            return ALResponse.success(new BNCPageHelper<>());
        }

        // 分页查询
        OfficialAccountPost officialAccountPost = new OfficialAccountPost();
        officialAccountPost.setStatus(OfficialAccountPost.STATUS_POST);
        officialAccountPost.setType(OfficialAccountPost.TYPE_LINK);
        officialAccountPost.setOfficialAccountId(officialArtsReq.getOfficialAccountId());

        PageInfo<OfficialAccountPost> officialAccountPostPage = PageHelper.startPage(officialArtsReq.getCurrentPage(), officialArtsReq.getPageSize())
                .doSelectPageInfo(() -> officialAccountPostMapper.selectListBySelective(officialAccountPost));
        PageInfo<OfficialArtsResp> officialArtsRespPage = new PageInfo<>();
        BeanUtils.copyProperties(officialAccountPostPage, officialArtsRespPage);

        List<OfficialArtsResp> officialArtsRespList = new ArrayList<>();
        // 格式转换
        officialAccountPostPage.getList().forEach(post -> {
            OfficialArtsResp officialArtsResp;
            try {
                officialArtsResp = getOfficialArtsResp(languageId, post);
            } catch (Exception e) {
                log.error("getOfficialAccountArtPage arts transfer error skipped Id={} , message", post.getId(), e);
                return;
            }
            officialArtsRespList.add(officialArtsResp);
        });

        officialArtsRespList.sort(Comparator.comparingLong(OfficialArtsResp::getPostTimestamp).reversed());

        officialArtsRespPage.setList(officialArtsRespList);

        return ALResponse.success(BNCPageUtils.warpBNCPageHelper(officialArtsRespPage));
    }

    @NotNull
    private OfficialArtsResp getOfficialArtsResp(String languageId, OfficialAccountPost post) {
        OfficialArtsResp officialArtsResp;
        officialArtsResp = new OfficialArtsResp();
        officialArtsResp.setIcon(post.getCover());
        // 阅读量处理
        officialArtsResp.setReadNum(CommonUtil.numberFormatToK(this.officialArticleNumFormCache(post.getId()), languageId));
        // 获取公众号名称 判空
        officialArtsResp.setTarget(esManager.getOfficialAccount(post.getOfficialAccountId()).getTag());
        // 文章的发布日期间隔格式处理
        officialArtsResp.setPostTime(getTimeIntervalFromNow(post.getPostTime(), languageId));
        officialArtsResp.setUrl(post.getLink());
        officialArtsResp.setTitle(post.getTitleIdn());
        officialArtsResp.setPostTimestamp(post.getPostTime());
        if ("en".equals(languageId)) {
            officialArtsResp.setTitle(post.getTitleEn());
        }
        return officialArtsResp;
    }

    @Override
    public ALResponse<BNCPageHelper<OfficialAccountDetailsResp>> getOfficialAccountPage(OfficialAccountListReq officialAccountListReq) {
        if (OfficialAccountListReq.NOT_SUBSCRIBE.equals(officialAccountListReq.getSubscribed())) {
            return this.getUnSubscriptionOfficialAccountPage(officialAccountListReq);
        }

        if (OfficialAccountListReq.SUBSCRIBED.equals(officialAccountListReq.getSubscribed())) {
            return this.getSubscribedOfficialAccountListPage(officialAccountListReq);
        }

        return this.getAllOfficialAccountPage(officialAccountListReq);
    }

    @Override
    public ALResponse<BNCPageHelper<OfficialAccountDetailsResp>> getUnSubscriptionOfficialAccountPage(OfficialAccountListReq officialAccountListReq) {
        try {
            PageInfo<OfficialAccountDetailsResp> pageInfo = esManager.getUnSubscribeOfficialAccountPage(officialAccountListReq);
            return ALResponse.success(BNCPageUtils.warpBNCPageHelper(pageInfo));
        } catch (Exception e) {
            log.error("getUnSubscriptionOfficialAccountPage error uid={}", RpcContextUtils.getUid(), e);
            return ALResponse.success(new BNCPageHelper<>(new ArrayList<>()));
        }

    }

    @Override
    public ALResponse<BNCPageHelper<OfficialAccountDetailsResp>> getSubscribedOfficialAccountListPage(OfficialAccountListReq officialAccountListReq) {
        try {
            PageInfo<OfficialAccountDetailsResp> pageInfo = esManager.getSubscribedOfficialAccountPage(officialAccountListReq);
            return ALResponse.success(BNCPageUtils.warpBNCPageHelper(pageInfo));
        } catch (Exception e) {
            log.error("getSubscribedOfficialAccountListPage error uid={}", RpcContextUtils.getUid(), e);
            return ALResponse.success(new BNCPageHelper<>(new ArrayList<>()));
        }
    }

    @Override
    public ALResponse<BNCPageHelper<OfficialAccountDetailsResp>> getAllOfficialAccountPage(OfficialAccountListReq officialAccountListReq) {
        try {
            PageInfo<OfficialAccountDetailsResp> pageInfo = esManager.getAllOfficialAccountPage(officialAccountListReq.getCurrentPage(), officialAccountListReq.getPageSize());
            return ALResponse.success(BNCPageUtils.warpBNCPageHelper(pageInfo));
        } catch (Exception e) {
            log.error("getAllOfficialAccountPage error uid={}", RpcContextUtils.getUid(), e);
            return ALResponse.success(new BNCPageHelper<>(new ArrayList<>()));
        }
    }

    @Override
    public ALResponse<Integer> batchSubscribeOfficialAccount(BatchSubscribeReq req) {
        if (CollectionUtils.isEmpty(req.getOfficialIdList())) {
            return ALResponse.ERR;
        }

        List<OfficialAccountResp> officialAccountList = req.getOfficialIdList().stream()
                .map(officialId -> esManager.getOfficialAccount(officialId)).collect(Collectors.toList());
        List<String> officialAccountTags = officialAccountList.stream().map(OfficialAccountResp::getTag).collect(Collectors.toList());


        if (CollectionUtils.isEmpty(officialAccountList)) {
            LOGGER.info("Official account not found by given officialIdList={}", req.getOfficialIdList());
            return ALResponse.ERR;
        }


        List<Long> uidList = LongStream.range(req.getStartUid(), req.getEndUid()).boxed().collect(Collectors.toList());
        List<List<Long>> uidGroups = CommonUtil.group(batchSubscribeThread, uidList);

        AtomicInteger successCnt = new AtomicInteger(0);
        CompletableFuture[] allFutures = new CompletableFuture[uidGroups.size()];

        IntStream.range(0, uidGroups.size()).forEach(groupIndex -> {
            CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                List<Long> uidGroup = uidGroups.get(groupIndex);
                uidGroup.forEach(uid -> {
                    if (Objects.nonNull(esManager.getUserProfileByUid(uid))) {
                        if (addOfficialAccountTagsWithRetries(uid, officialAccountTags)) {
                            LOGGER.info("batchSubscribeOfficialAccount add tags success uid={} tags {}", uid, officialAccountTags);
                            officialAccountList.forEach(account -> {
                                esManager.subscribeOfficialAccount(uid, account.getOfficialAccountId(), account.getDefaultSubscribed());
                                LOGGER.info("batchSubscribeOfficialAccount subscribe success uid={} id {}", uid, account.getOfficialAccountId());
                                successCnt.incrementAndGet();
                            });
                        }
                    }
                });
            }, TaskThreadPoolFactory.getInstance().getThreadPoolExecutor());
            allFutures[groupIndex] = future;
        });

        try {
            CompletableFuture.allOf(allFutures).get();
        } catch (Throwable t) {
            LOGGER.error("Get task future errors", t);
            ALResponse.success(successCnt.get());
        }

        return ALResponse.success(successCnt.get());
    }


    private String articleTimeFormat(Long postTime, String language) {
        String postFormat;
        // 标准的BNC时间格式, 需要区分印尼和英语
        postFormat = DateUtils.dateFormat(DateUtils.DateFormat.BNC_STANDARD_FORMAT, postTime);
        if ("in".equals(language)) {
            postFormat = DateUtils.dateBncStandardFormatIndLocal(postTime);
        }

        // 今天格式  12:11
        if (DateUtils.isToday(postTime)) {
            postFormat = DateUtils.dateFormatHM(postTime);
        }

        // 昨天格式   昨天 12:11
        if (DateUtils.isYesterday(postTime)) {
            if ("in".equals(language)) {
                postFormat = "kemarin " + DateUtils.dateFormatHMS(postTime);
            } else {
                postFormat = "yesterday " + DateUtils.dateFormatHMS(postTime);
            }
        }
        return postFormat;
    }

    private static String getTimeIntervalFromNow(Long postTime, String language) {
        long timeMinuteInterval = DateUtils.getTimeInterval(postTime, Instant.now().toEpochMilli(), ChronoUnit.MINUTES);

        long timeUnit;
        String enWord;
        if (timeMinuteInterval <= 0L) {
            timeMinuteInterval = 1L;
        }

        if (timeMinuteInterval < HOUR_OF_MINUTE) {
            timeUnit = timeMinuteInterval;
            enWord = timeUnit > 1 ? " mins ago" : " min ago";
            return timeUnit + ("en".equals(language) ? enWord : " menit lalu");
        }

        if (timeMinuteInterval < DAY_OF_MINUTE) {
            timeUnit = (timeMinuteInterval / HOUR_OF_MINUTE);
            enWord = timeUnit > 1 ? " hours ago" : " hour ago";
            return timeUnit + ("en".equals(language) ? enWord : " jam lalu");
        }

        if (timeMinuteInterval < MONTH_OF_MINUTE) {
            timeUnit = (timeMinuteInterval / DAY_OF_MINUTE);
            enWord = timeUnit > 1 ? " days ago" : " day ago";
            return timeUnit + ("en".equals(language) ? enWord : " hari lalu");
        }

        timeUnit = (timeMinuteInterval / MONTH_OF_MINUTE);
        enWord = timeUnit > 1 ? " months ago" : " month ago";
        return timeUnit + ("en".equals(language) ? enWord : " bulan lalu");
    }


    private long officialArticleNumFormCache(Long postId) {
        //  先获取一个key
        Long readNumCache = redisManager.get(RedisKeys.OFFICIAL_ARTICLE_READ_NUM, postId, Long.class);
        if (Objects.nonNull(readNumCache)) {
            return readNumCache;
        }

        long randomReadNum = 10000 + 1;
        redisManager.set(RedisKeys.OFFICIAL_ARTICLE_READ_NUM, postId, randomReadNum, 30L, TimeUnit.DAYS);
        return randomReadNum;
    }

    /**
     * 给短链附加一些标识参数
     * https://pre-m.bankneo.co.id/notice?id=2  => https://pre-m.bankneo.co.id/notice?id=2&postId=123&scene=12
     *
     * @param req
     */
    private String articleLinkDecorate(OfficialAccountPostReq req) {
        // 已经装饰过的链接不再装饰
        if (req.getLink().contains("postId") || req.getLink().contains("scene")) {
            return req.getLink();

        }

        HashMap<String, String> params = new HashMap<>(2);
        params.put("postId", req.getPostId().toString());
        params.put("scene", ShareSceneEnum.OFFICIAL_ARTICLE_SHARE.getSceneCode().toString());

        return LinkUtils.urlAddParams(req.getLink(), params);
    }

    private boolean addOfficialAccountTagsWithRetries(Long uid, List<String> tags) {
        AtomicBoolean result = new AtomicBoolean(false);
        PollerUtils.poll(3, 1000, () -> {

            try {
                result.set(imService.addTags(uid, tags).getData());
            } catch (Exception e) {
                LOGGER.error("Failed to add tags for user {}", uid, e);
            }

            return result.get();
        });

        return result.get();
    }

}
