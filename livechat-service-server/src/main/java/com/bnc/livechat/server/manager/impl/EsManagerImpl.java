package com.bnc.livechat.server.manager.impl;

import com.akulaku.platform.components.serviceframework.client.annotations.ALClient;
import com.bnc.es.api.dto.user.MQOfficialAccountSubscriptionDoc;
import com.bnc.es.api.dto.user.MQUserDoc;
import com.bnc.es.api.search.*;
import com.bnc.es.api.service.es.EsService;
import com.bnc.livechat.api.constant.FieldConstants;
import com.bnc.livechat.api.dto.FriendDetailsResp;
import com.bnc.livechat.api.dto.UserProfileResp;
import com.bnc.livechat.api.dto.UserSearchResp;
import com.bnc.livechat.api.dto.group.GroupInfo;
import com.bnc.livechat.api.dto.official.OfficialAccountDetailsResp;
import com.bnc.livechat.api.dto.official.OfficialAccountListReq;
import com.bnc.livechat.api.dto.official.OfficialAccountResp;
import com.bnc.livechat.api.eum.IsDefaultNickEnum;
import com.bnc.livechat.api.eum.SubscribeStatusEnum;
import com.bnc.livechat.server.entity.OfficialAccountPost;
import com.bnc.livechat.server.entity.UserExt;
import com.bnc.livechat.server.manager.EsManager;
import com.bnc.livechat.server.mapper.OfficialAccountPostMapper;
import com.bnc.livechat.server.util.CommonUtil;
import com.bnc.neith.cache.redis.RedisManager;
import com.bnc.neith.dubbo.filter.RpcContextUtils;
import com.github.pagehelper.PageInfo;
import com.google.common.base.Preconditions;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.bnc.livechat.api.constant.FieldConstants.DEFAULT_COUNTRY_CODE;
import static com.bnc.livechat.api.constant.FieldConstants.MASK_PHONE_REGEX;

@Service
public class EsManagerImpl implements EsManager {

    @ALClient(timeout = 5000)
    private EsService esService;

    @Value("${livechat.cache.ttl:300}")
    private long livechatCacheTTL;

    @Value("${user.profile.avatar}")
    private String userDefaultAvatar;

    @Resource
    private RedisManager redisManager;

    @Resource
    private OfficialAccountPostMapper officialAccountPostMapper;

    private final Cache<String, List<OfficialAccountResp>> DEFAULT_OFFICIAL_ACCOUNTS_CACHE = CacheBuilder.newBuilder()
            .expireAfterWrite(6, TimeUnit.HOURS)
            .build();

    private static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger(EsManagerImpl.class);

    @Override
    public FriendDetailsResp getFriendDetails(Long uid, Long friendUid) {
        Preconditions.checkArgument(uid != null && friendUid != null);
        SearchFriendsHit result = esService.friendsDetail(uid, friendUid);
        if (Objects.isNull(result)) {
            return null;
        }

        FriendDetailsResp friendDetailsResp = new FriendDetailsResp();
        friendDetailsResp.setUid(result.getOppositeUid());
        friendDetailsResp.setBlockStatus((byte) (result.getFriendStatus() ^ 1));
        friendDetailsResp.setRemark(result.getOppositeNameNotes());
        friendDetailsResp.setAvatar(result.getOppositeAvatar());
        friendDetailsResp.setPhoneNumber(result.getOppositePhone());

        return friendDetailsResp;
    }

    @Override
    public List<FriendDetailsResp> getFriendDetails(Long uid, List<Long> friendUidList) {
        if (Objects.isNull(uid) || CollectionUtils.isEmpty(friendUidList)) {
            return Collections.emptyList();
        }

        List<List<Long>> friendsGroup = Lists.partition(friendUidList, 1000);
        MultiFriendDetailsReq req = new MultiFriendDetailsReq();
        req.setUid(uid);

        return friendsGroup.stream().map(group -> {
                    req.setOppositeUidList(group);
                    return esService.friendsDetails(req).getHits();
                })
                .flatMap(Collection::stream)
                .filter(Objects::nonNull)
                .map(hit -> {
                    FriendDetailsResp friendDetailsResp = new FriendDetailsResp();
                    friendDetailsResp.setUid(hit.getOppositeUid());
                    friendDetailsResp.setBlockStatus((byte) (hit.getFriendStatus() ^ 1));
                    friendDetailsResp.setRemark(hit.getOppositeNameNotes());
                    friendDetailsResp.setAvatar(hit.getOppositeAvatar());
                    friendDetailsResp.setPhoneNumber(hit.getOppositePhone());

                    return friendDetailsResp;
                }).collect(Collectors.toList());
    }


    @Override
    public String getFriendNickname(Long uid, Long friendUid) {
        return Optional.ofNullable(this.getFriendDetails(uid, friendUid))
                .map(FriendDetailsResp::getRemark)
                .filter(StringUtils::isNotBlank)
                .orElse(this.getUserProfileByUidList(Collections.singletonList(friendUid)).stream().map(UserProfileResp::getNickName).findFirst().orElse(""));
    }

    @Override
    public List<UserProfileResp> getUserProfileByUidList(List<Long> uidList) {
        if (CollectionUtils.isEmpty(uidList)) {
            return Collections.emptyList();
        }

        List<List<Long>> uidGroups = Lists.partition(uidList, 1000);

        return uidGroups.stream().map(list -> esService.userDetails(list).getHits())
                .flatMap(Collection::stream)
                .filter(Objects::nonNull)
                .map(hit -> {
                    UserProfileResp resp = new UserProfileResp();
                    resp.setName(hit.getCustomerName());
                    resp.setUid(hit.getUid());
                    resp.setAvatar(hit.getAvatar());
                    resp.setPhoneNumber(hit.getPhoneNumber());
                    resp.setMaskPhoneNumber(Optional.ofNullable(hit.getPhoneNumber()).orElse(StringUtils.EMPTY).replaceAll(MASK_PHONE_REGEX, "$1****$2"));
                    resp.setCountryCode(DEFAULT_COUNTRY_CODE);
                    resp.setNickName(hit.getNickName());
                    resp.setBncAccount(hit.getUserAccount());
                    resp.setIsDefaultNick(Objects.nonNull(hit.getIsDefaultNick()) ?
                            Integer.valueOf(hit.getIsDefaultNick()) : IsDefaultNickEnum.Y.getValue());
                    resp.setHasEcif(FieldConstants.HAS_CA.equals(hit.getHasEcif()));

                    return resp;
                }).collect(Collectors.toList());
    }


    @Override
    public OfficialAccountResp getOfficialAccount(Long officialAccountId) {
        SearchReq req = new SearchReq();
        SearchFilter filter = new SearchFilter();
        SearchFilter.OfficialAccount officialAccount = new SearchFilter.OfficialAccount();
        officialAccount.setId(officialAccountId);
        filter.setOfficialAccount(officialAccount);
        req.setFilter(filter);
        SearchRsp<SearchOfficialAccountHit> resp = esService.searchOfficialAccount(req);
        if (Objects.isNull(resp) || CollectionUtils.isEmpty(resp.getHits())) {
            return null;
        }

        return resp.getHits().stream()
                .filter(x -> !x.getDeleted())
                .filter(x -> Objects.equals(x.getId(), officialAccountId))
                .map(x -> {
                    OfficialAccountResp officialAccountResp = new OfficialAccountResp();
                    BeanUtils.copyProperties(x, officialAccountResp);
                    officialAccountResp.setOfficialAccountId(x.getId());
                    return officialAccountResp;
                }).findFirst().orElse(null);
    }

    @Override
    public OfficialAccountResp getOfficialAccountByUid(Long officialAccountUid) {
        SearchReq req = new SearchReq();
        SearchFilter filter = new SearchFilter();
        SearchFilter.OfficialAccount officialAccount = new SearchFilter.OfficialAccount();
        officialAccount.setUid(officialAccountUid);
        filter.setOfficialAccount(officialAccount);
        req.setFilter(filter);
        SearchRsp<SearchOfficialAccountHit> resp = esService.searchOfficialAccount(req);
        if (Objects.isNull(resp) || CollectionUtils.isEmpty(resp.getHits())) {
            return null;
        }

        return resp.getHits().stream()
                .filter(x -> !x.getDeleted())
                .filter(x -> Objects.equals(x.getUid(), officialAccountUid))
                .map(x -> {
                    OfficialAccountResp officialAccountResp = new OfficialAccountResp();
                    BeanUtils.copyProperties(x, officialAccountResp);
                    officialAccountResp.setOfficialAccountId(x.getId());
                    return officialAccountResp;
                }).findFirst().orElse(null);
    }

    @Override
    public List<OfficialAccountResp> getAllDefaultOfficialAccounts(Boolean cached) {
        if (cached) {
            return CommonUtil.getCacheOrDefault(DEFAULT_OFFICIAL_ACCOUNTS_CACHE, "*",
                    this::getAllDefaultOfficialAccounts);
        } else {
            return getAllDefaultOfficialAccounts();
        }
    }

    private List<OfficialAccountResp> getAllDefaultOfficialAccounts() {
        SearchReq searchReq = new SearchReq();
        SearchFilter filter = new SearchFilter();
        SearchFilter.OfficialAccount officialAccount = new SearchFilter.OfficialAccount();
        officialAccount.setDefaultSubscribed((byte) 1);
        filter.setOfficialAccount(officialAccount);
        searchReq.setFilter(filter);
        SearchRsp<SearchOfficialAccountHit> searchResult = esService.searchOfficialAccount(searchReq);
        return searchResult.getHits().stream()
                .filter(SearchOfficialAccountHit::getDefaultSubscribed)
                .map(x -> {
                    OfficialAccountResp officialAccountResp = new OfficialAccountResp();
                    BeanUtils.copyProperties(x, officialAccountResp);
                    officialAccountResp.setOfficialAccountId(x.getId());
                    return officialAccountResp;
                }).collect(Collectors.toList());
    }

    @Override
    public Boolean isSubscribedOfficialAccount(Long subscriberUid, Long officialAccountId) {
        SearchOfficialAccountSubscriptionHit hit = esService.getUserOfficialAccountSubscription(subscriberUid, officialAccountId);
        if (Objects.isNull(hit)) {
            OfficialAccountResp officialAccount = getOfficialAccount(officialAccountId);
            return Objects.nonNull(officialAccount) && officialAccount.getDefaultSubscribed();
        } else {
            return SubscribeStatusEnum.SUBSCRIBED.getValue().equals(hit.getStatus());
        }
    }

    @Override
    public Boolean subscribeOfficialAccount(Long subscriberUid, Long officialAccountId, Boolean isDefaultSubscribed) {
        SearchOfficialAccountSubscriptionHit hit = esService.getUserOfficialAccountSubscription(subscriberUid, officialAccountId);
        if (isDefaultSubscribed) {
            if (Objects.isNull(hit)) {
                LOGGER.info("User is already subscribed default officialAccount,{} {}", subscriberUid, officialAccountId);
                return true;
            }
            if (SubscribeStatusEnum.SUBSCRIBED.getValue().equals(hit.getStatus())) {
                LOGGER.info("User is already subscribed default officialAccount,{} {}", subscriberUid, officialAccountId);
                return true;
            }
            if (SubscribeStatusEnum.UNSUBSCRIBED.getValue().equals(hit.getStatus())) {
                //update doc
                MQOfficialAccountSubscriptionDoc doc = new MQOfficialAccountSubscriptionDoc();
                doc.setOfficialAccountId(officialAccountId);
                doc.setUid(subscriberUid);
                doc.setStatus(SubscribeStatusEnum.SUBSCRIBED.getValue());
                doc.setUpdateTime(Instant.now().toEpochMilli());
                return esService.updateOfficialAccountSubscription(doc);
            }
        } else {
            if (Objects.isNull(hit)) {
                //index doc
                MQOfficialAccountSubscriptionDoc doc = new MQOfficialAccountSubscriptionDoc();
                doc.setOfficialAccountId(officialAccountId);
                doc.setUid(subscriberUid);
                doc.setStatus(SubscribeStatusEnum.SUBSCRIBED.getValue());
                doc.setCreateTime(Instant.now().toEpochMilli());
                doc.setUpdateTime(Instant.now().toEpochMilli());
                return esService.indexOfficialAccountSubscription(doc);
            }
            if (SubscribeStatusEnum.SUBSCRIBED.getValue().equals(hit.getStatus())) {
                LOGGER.info("User is already subscribed this officialAccount,{} {}", subscriberUid, officialAccountId);
                return true;
            }
            if (SubscribeStatusEnum.UNSUBSCRIBED.getValue().equals(hit.getStatus())) {
                //update doc
                MQOfficialAccountSubscriptionDoc doc = new MQOfficialAccountSubscriptionDoc();
                doc.setOfficialAccountId(officialAccountId);
                doc.setUid(subscriberUid);
                doc.setStatus(SubscribeStatusEnum.SUBSCRIBED.getValue());
                doc.setUpdateTime(Instant.now().toEpochMilli());
                return esService.updateOfficialAccountSubscription(doc);
            }
        }

        return true;
    }

    @Override
    public Boolean unsubscribeOfficialAccount(Long subscriberUid, Long officialAccountId, Boolean isDefaultSubscribed) {
        SearchOfficialAccountSubscriptionHit hit = esService.getUserOfficialAccountSubscription(subscriberUid, officialAccountId);

        if (isDefaultSubscribed) {
            if (Objects.isNull(hit)) {
                MQOfficialAccountSubscriptionDoc doc = new MQOfficialAccountSubscriptionDoc();
                doc.setOfficialAccountId(officialAccountId);
                doc.setUid(subscriberUid);
                doc.setStatus(SubscribeStatusEnum.UNSUBSCRIBED.getValue());
                doc.setCreateTime(Instant.now().toEpochMilli());
                doc.setUpdateTime(Instant.now().toEpochMilli());
                return esService.indexOfficialAccountSubscription(doc);
            }
            if (SubscribeStatusEnum.SUBSCRIBED.getValue().equals(hit.getStatus())) {
                //update doc
                MQOfficialAccountSubscriptionDoc doc = new MQOfficialAccountSubscriptionDoc();
                doc.setOfficialAccountId(officialAccountId);
                doc.setUid(subscriberUid);
                doc.setStatus(SubscribeStatusEnum.UNSUBSCRIBED.getValue());
                doc.setUpdateTime(Instant.now().toEpochMilli());
                return esService.updateOfficialAccountSubscription(doc);
            }
            if (SubscribeStatusEnum.UNSUBSCRIBED.getValue().equals(hit.getStatus())) {
                LOGGER.info("User is already unsubscribed default officialAccount,{} {}", subscriberUid, officialAccountId);
                return true;
            }
        } else {
            if (Objects.isNull(hit)) {
                LOGGER.info("User doesn't subscribed this officialAccount,{} {}", subscriberUid, officialAccountId);
                return true;
            }
            if (SubscribeStatusEnum.SUBSCRIBED.getValue().equals(hit.getStatus())) {
                //update doc
                MQOfficialAccountSubscriptionDoc doc = new MQOfficialAccountSubscriptionDoc();
                doc.setOfficialAccountId(officialAccountId);
                doc.setUid(subscriberUid);
                doc.setStatus(SubscribeStatusEnum.UNSUBSCRIBED.getValue());
                doc.setUpdateTime(Instant.now().toEpochMilli());
                return esService.updateOfficialAccountSubscription(doc);
            }
            if (SubscribeStatusEnum.UNSUBSCRIBED.getValue().equals(hit.getStatus())) {
                LOGGER.info("User is already unsubscribed this officialAccount,{} {}", subscriberUid, officialAccountId);
                return true;
            }
        }

        return true;
    }

    @Override
    public Boolean isOfficialAccount(Long uid) {
        boolean isDefaultOfficialAccount = org.apache.commons.collections4.CollectionUtils.emptyIfNull(getAllDefaultOfficialAccounts(true))
                .stream().anyMatch(x -> Objects.equals(uid, x.getUid()));
        //  兼容写法，后续可以直接写为getOfficialAccountByUid ES 使用 /_doc/officialAccountUid
        if (!isDefaultOfficialAccount) {
            OfficialAccountResp officialAccountByUid = this.getOfficialAccountByUid(uid);
            return Objects.nonNull(officialAccountByUid);
        }
        return isDefaultOfficialAccount;
    }

    @Override
    public Boolean updateUserExt(UserExt userExt) {
        //update es
        MQUserDoc userDoc = new MQUserDoc();
        userDoc.setUid(userExt.getUid());
        userDoc.setUserAccount(userExt.getUserAccount());
        userDoc.setNickName(userExt.getNickName());
        userDoc.setIsDefaultNick(userExt.getIsDefaultNick());
        userDoc.setUpdateTime(Instant.now().toEpochMilli());
        return esService.updateUser(userDoc);
    }

    @Override
    public Boolean updateUserAvatar(Long uid, String url) {
        MQUserDoc userDoc = new MQUserDoc();
        userDoc.setUid(uid);
        userDoc.setAvatar(url);
        userDoc.setUpdateTime(Instant.now().toEpochMilli());
        return esService.updateUser(userDoc);
    }

    @Override
    public Long getUidByPhoneNumber(String phoneNumber) {
        return Optional.ofNullable(esService.userDetail(phoneNumber)).map(SearchUserHit::getUid).orElse(null);
    }

    @Override
    public UserProfileResp getUserProfileByUid(Long uid) {
        return Optional.ofNullable(esService.userDetail(uid)).map(x -> {
            UserProfileResp userProfile = new UserProfileResp();
            userProfile.setUid(x.getUid());
            userProfile.setTimAccount(CommonUtil.uidToAccount(x.getUid(), true));
            userProfile.setName(x.getCustomerName());
            userProfile.setAvatar(x.getAvatar());
            userProfile.setPhoneNumber(x.getPhoneNumber());
            userProfile.setHasEcif(FieldConstants.HAS_CA.equals(x.getHasEcif()));

            userProfile.setAvatar(StringUtils.isBlank(userProfile.getAvatar()) ? userDefaultAvatar : userProfile.getAvatar());
            userProfile.setCountryCode(Optional.ofNullable(userProfile.getCountryCode()).orElse(DEFAULT_COUNTRY_CODE));

            userProfile.setMaskPhoneNumber(Optional.ofNullable(x.getPhoneNumber()).orElse(StringUtils.EMPTY).replaceAll(MASK_PHONE_REGEX, "$1****$2"));
            userProfile.setBncAccount(x.getUserAccount());
            userProfile.setNickName(x.getNickName());
            userProfile.setIsDefaultNick(Objects.nonNull(x.getIsDefaultNick()) ? x.getIsDefaultNick() : IsDefaultNickEnum.Y.getValue());

            return userProfile;
        }).orElse(null);
    }

    @Override
    public List<UserSearchResp> searchUser(Long uid, String searchContent) {
        SearchFilter.User userFilter = new SearchFilter.User();
        userFilter.setPhoneNumber(searchContent);

        SearchReq searchReq = new SearchReq();
        SearchFilter searchFilter = new SearchFilter();
        searchFilter.setUser(userFilter);
        // 默认取100条
        searchReq.setFilter(searchFilter);
        searchReq.setCount(100);

        SearchRsp<SearchUserHit> userHit = esService.searchUser(searchReq);
        return userHit.getHits().stream().map(user -> {
            UserSearchResp resp = new UserSearchResp();
            resp.setAvatar(StringUtils.isBlank(user.getAvatar()) ? userDefaultAvatar : user.getAvatar());
            resp.setBncAccount(user.getUserAccount());
            resp.setNickName(user.getNickName());
            resp.setMaskedAccountName(CommonUtil.maskAccountName(user.getCustomerName()));
            resp.setMaskPhoneNumber(Optional.ofNullable(user.getPhoneNumber()).orElse(StringUtils.EMPTY).replaceAll(MASK_PHONE_REGEX, "$1****$2"));
            // 搜索结果识别是否为自己
            if(Objects.equals(user.getUid(), uid)) {
                resp.setCurrentUser(true);
            } else {
                resp.setCurrentUser(false);
            }
            return resp;
        }).collect(Collectors.toList());
    }

    @Override
    public Long getUidByUserAccount(String userAccount) {
        return Optional.ofNullable(esService.getUserDetailByUserAccount(userAccount)).map(SearchUserHit::getUid).orElse(null);
    }

    @Override
    public List<OfficialAccountResp> getOfficialAccountsBySelective(SearchFilter.OfficialAccount officialAccount) {
        if (Objects.isNull(officialAccount)) {
            return new ArrayList<>();
        }

        SearchReq searchReq = new SearchReq();
        SearchFilter searchFilter = new SearchFilter();
        searchFilter.setOfficialAccount(officialAccount);
        // 获取所有
        searchReq.setFilter(searchFilter);
        searchReq.setCount(10000);
        SearchRsp<SearchOfficialAccountHit> searchRsp = esService.searchOfficialAccount(searchReq);
        return searchRsp.getHits().stream().map(account -> {
            OfficialAccountResp officialAccountResp = new OfficialAccountResp();
            BeanUtils.copyProperties(account, officialAccountResp);
            officialAccountResp.setOfficialAccountId(account.getId());
            return officialAccountResp;
        }).collect(Collectors.toList());
    }

    @Override
    public PageInfo<OfficialAccountDetailsResp> getUnSubscribeOfficialAccountPage(OfficialAccountListReq officialAccountListReq) {

        long uid = officialAccountListReq.getUid();
        int currentPage = officialAccountListReq.getCurrentPage();
        int pageSize = officialAccountListReq.getPageSize();

        // 获取已订阅的公众号ID
        TreeSet<Long> subSubscribedIds = this.getSubscribedOfficialAccountIds(uid);
        LOGGER.info("getUnSubscribeOfficialAccountPage uid={}, subSubscribedIds={}", uid, subSubscribedIds);

        // 分页查询条件
        SearchFilter.OfficialAccount officialAccount = new SearchFilter.OfficialAccount();
        officialAccount.setExcludeOfficialAccounts(new ArrayList<>(subSubscribedIds));
        officialAccount.setDeleted((byte) 0);
        officialAccount.setDefaultSubscribed(null);

        // 公众号搜索请求并组装参数
        List<OfficialAccountDetailsResp> respList = this.requestOfficialAccountSearchToDetail(((currentPage - 1) * pageSize), pageSize, false, officialAccount);

        PageInfo<OfficialAccountDetailsResp> pageInfo = new PageInfo<>();

        // 排序规则, 根据公众号最新发出的文章
        List<Long> officialAccountIds = respList.stream().map(OfficialAccountDetailsResp::getOfficialAccountId).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(officialAccountIds)) {
            List<OfficialAccountPost> lastPostByOfficialAccountPosts = officialAccountPostMapper.getLastPostByOfficialAccountIds(officialAccountIds);
            Map<Long, Long> lastPostMap = lastPostByOfficialAccountPosts.stream().collect(Collectors.toMap(OfficialAccountPost::getOfficialAccountId, OfficialAccountPost::getPostTime));
            respList = respList.stream()
                    .peek(resp -> resp.setLastPostTime(lastPostMap.getOrDefault(resp.getOfficialAccountId(), 0L)))
                    .sorted(Comparator.comparingLong(OfficialAccountDetailsResp::getLastPostTime).reversed())
                    .collect(Collectors.toList());
        }

        // 页码组装
        long subscribedTotal = esService.getOfficialAccountDocCount() - subSubscribedIds.size();
        BigDecimal totalDe = new BigDecimal(String.valueOf(subscribedTotal));
        BigDecimal pageSizeDe = new BigDecimal(String.valueOf(pageSize));
        int pages = totalDe.divide(pageSizeDe, 0, BigDecimal.ROUND_UP).intValue();

        pageInfo.setTotal(subscribedTotal);
        pageInfo.setPages(pages);
        pageInfo.setPageSize(pageSize);
        pageInfo.setPageNum(currentPage);
        pageInfo.setList(respList);

        return pageInfo;
    }

    private TreeSet<Long> getSubscribedOfficialAccountIds(Long uid) {
        // 获取公众号订阅关系
        Pair<Set<Long>, Set<Long>> subscriptionRelatePair = this.getSubscriptionLeftUnSubscribedRight(uid);

        // 获取默认的公众号
        Set<Long> defaultOfficialAccountIds = this.getAllDefaultOfficialAccounts()
                .stream()
                .map(OfficialAccountResp::getOfficialAccountId)
                .collect(Collectors.toSet());

        // 获取所有已订阅的公众号
        Set<Long> subScriptOfficialAccountIds = subscriptionRelatePair.getLeft();
        Set<Long> unSubScribedOfficialAccountIds = subscriptionRelatePair.getRight();

        TreeSet<Long> subScribedOfficialAccountIds = new TreeSet<>(defaultOfficialAccountIds);
        subScribedOfficialAccountIds.addAll(subScriptOfficialAccountIds);
        subScribedOfficialAccountIds.addAll(defaultOfficialAccountIds);
        subScribedOfficialAccountIds.removeAll(unSubScribedOfficialAccountIds);

        return subScribedOfficialAccountIds;
    }

    @Override
    public PageInfo<OfficialAccountDetailsResp> getSubscribedOfficialAccountPage(OfficialAccountListReq officialAccountListReq) {

        long uid = officialAccountListReq.getUid();
        int currentPage = officialAccountListReq.getCurrentPage();
        int pageSize = officialAccountListReq.getPageSize();

        // 获取已订阅的公众号ID
        TreeSet<Long> subSubscribedIds = this.getSubscribedOfficialAccountIds(uid);
        LOGGER.info("getSubscribedOfficialAccountPage uid={}, subSubscribedIds={}", uid, subSubscribedIds);

        // 分页查询条件
        SearchFilter.OfficialAccount officialAccount = new SearchFilter.OfficialAccount();
        officialAccount.setIncludeOfficialAccounts(new ArrayList<>(subSubscribedIds));
        officialAccount.setDeleted((byte) 0);
        officialAccount.setDefaultSubscribed(null);

        List<OfficialAccountDetailsResp> respList = this.requestOfficialAccountSearchToDetail(((currentPage - 1) * pageSize), pageSize, true, officialAccount);

        // 页码组装
        long total = subSubscribedIds.size();
        BigDecimal totalDe = new BigDecimal(String.valueOf(total));
        BigDecimal pageSizeDe = new BigDecimal(String.valueOf(pageSize));
        int pages = totalDe.divide(pageSizeDe, 0, BigDecimal.ROUND_UP).intValue();

        PageInfo<OfficialAccountDetailsResp> pageInfo = new PageInfo<>();
        pageInfo.setTotal(total);
        pageInfo.setPages(pages);
        pageInfo.setPageSize(pageSize);
        pageInfo.setPageNum(currentPage);
        pageInfo.setList(respList);

        return pageInfo;
    }

    @Override
    public PageInfo<OfficialAccountDetailsResp> getAllOfficialAccountPage(Integer currentPage, Integer pageSize) {
        LOGGER.info("getAllOfficialAccountPage get all");
        // 公众号分页查询
        SearchFilter.OfficialAccount officialAccount = new SearchFilter.OfficialAccount();
        officialAccount.setDeleted((byte) 0);
        officialAccount.setDefaultSubscribed(null);

        List<OfficialAccountDetailsResp> respList = this.requestOfficialAccountSearchToDetail(((currentPage - 1) * pageSize), pageSize, false, officialAccount);

        // 页码组装
        long total = esService.getOfficialAccountDocCount();
        BigDecimal totalDe = new BigDecimal(String.valueOf(total));
        BigDecimal pageSizeDe = new BigDecimal(String.valueOf(pageSize));
        int pages = totalDe.divide(pageSizeDe, 0, BigDecimal.ROUND_UP).intValue();

        PageInfo<OfficialAccountDetailsResp> pageInfo = new PageInfo<>();
        pageInfo.setTotal(total);
        pageInfo.setPages(pages);
        pageInfo.setPageSize(pageSize);
        pageInfo.setPageNum(currentPage);
        pageInfo.setList(respList);

        return pageInfo;
    }

    @Override
    public GroupInfo getLocalGroupInfo(String groupId) {
        SearchGroupHit hit = null;
        try {
            hit = esService.groupDetail(groupId);
        } catch (Exception e) {
            LOGGER.error("Failed to get local group info {}", groupId);
        }

        if (Objects.isNull(hit)) {
            return null;
        }

        GroupInfo groupInfo = new GroupInfo();
        groupInfo.setId(groupId);
        groupInfo.setOwner(hit.getOwner());
        groupInfo.setName(hit.getGroupName());
        groupInfo.setAvatar(null);
        groupInfo.setType(hit.getGroupType());
        groupInfo.setIntroduction(hit.getGroupIntroduction());
        groupInfo.setOwner(hit.getOwner());
        groupInfo.setTotal(hit.getTotalMember());
        groupInfo.setVersion(hit.getGroupVersion());
        groupInfo.setTopic(Optional.ofNullable(hit.getGroupTopic()).map(Object::toString).orElse(""));
        groupInfo.setType(hit.getGroupType());
        return groupInfo;
    }

    private List<OfficialAccountDetailsResp> requestOfficialAccountSearchToDetail(int offSet, int pageSize, boolean isSubscribed, SearchFilter.OfficialAccount officialAccount) {

        SearchReq searchReq = new SearchReq();
        SearchFilter searchFilter = new SearchFilter();
        searchFilter.setOfficialAccount(officialAccount);
        searchReq.setOffset(offSet);
        searchReq.setCount(pageSize);
        searchReq.setFilter(searchFilter);
        SearchRsp<SearchOfficialAccountHit> searchRsp = esService.searchOfficialAccount(searchReq);

        // 结果集组装
        String languageId = RpcContextUtils.getLanguageId();
        List<OfficialAccountDetailsResp> respList = searchRsp.getHits().stream().map(hit -> {
            OfficialAccountDetailsResp officialAccountResp = new OfficialAccountDetailsResp();
            officialAccountResp.setOfficialAccountId(hit.getId());
            if ("en".equals(languageId)) {
                officialAccountResp.setDesc(hit.getDescEn());
            } else {
                officialAccountResp.setDesc(hit.getDescIn());
            }
            officialAccountResp.setIcon(hit.getIcon());
            officialAccountResp.setOfficialAccountUid(hit.getUid());
            officialAccountResp.setName(hit.getName());
            officialAccountResp.setSubscribed(isSubscribed);
            return officialAccountResp;
        }).collect(Collectors.toList());

        return respList;
    }

    /**
     * 获取订阅关系
     * 左：已订阅的
     * 右：未订阅的
     *
     * @param uid
     * @return
     */
    private Pair<Set<Long>, Set<Long>> getSubscriptionLeftUnSubscribedRight(Long uid) {
        // 查询用户所有的订阅关系
        SearchFilter.OfficialAccountSubscription officialAccountSubscription = new SearchFilter.OfficialAccountSubscription();
        officialAccountSubscription.setUid(uid);
        SearchReq searchReq = new SearchReq();
        SearchFilter searchFilter = new SearchFilter();
        searchFilter.setOfficialAccountSubscription(officialAccountSubscription);
        searchReq.setFilter(searchFilter);
        searchReq.setCount(10000);

        List<SearchOfficialAccountSubscriptionHit> allSubScriptRelations = esService.searchOfficialAccountSubscription(searchReq).getHits();

        // 获取用户已关注的公众号
        Set<Long> subScriptOfficialAccountIds = allSubScriptRelations
                .stream()
                .filter(hit -> (byte) 1 == hit.getStatus())
                .map(SearchOfficialAccountSubscriptionHit::getOfficialAccountId)
                .collect(Collectors.toSet());
        // 获取用户取消关注的公众号
        Set<Long> unSubScriptOfficialAccountIds = allSubScriptRelations
                .stream()
                .filter(hit -> (byte) 0 == hit.getStatus())
                .map(SearchOfficialAccountSubscriptionHit::getOfficialAccountId)
                .collect(Collectors.toSet());

        return Pair.of(subScriptOfficialAccountIds, unSubScriptOfficialAccountIds);
    }

}
