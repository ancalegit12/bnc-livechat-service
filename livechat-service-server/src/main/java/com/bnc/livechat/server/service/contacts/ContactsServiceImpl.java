package com.bnc.livechat.server.service.contacts;

import com.akulaku.platform.components.base.util.domain.ALResponse;
import com.akulaku.platform.components.serviceframework.client.annotations.ALClient;
import com.akulaku.platform.components.serviceframework.server.annotations.ALService;
import com.bnc.es.api.search.SearchContactsHit;
import com.bnc.es.api.search.SearchContactsNewHit;
import com.bnc.es.api.search.SearchFilter;
import com.bnc.es.api.search.SearchFriendsHit;
import com.bnc.es.api.search.SearchReq;
import com.bnc.es.api.search.SearchRsp;
import com.bnc.es.api.search.SearchUserHit;
import com.bnc.es.api.service.es.EsContactService;
import com.bnc.es.api.service.es.EsService;
import com.bnc.livechat.api.dto.Contacts;
import com.bnc.livechat.api.dto.ContactsFuzzyQueryReq;
import com.bnc.livechat.api.dto.ContactsQueryPageReq;
import com.bnc.livechat.api.dto.SearchContactsReq;
import com.bnc.livechat.api.service.ContactsService;
import com.bnc.neith.basic.page.BNCPageHelper;
import com.byb.api.constant.FieldConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * @program: livechat-service
 * @description:
 * @author: Huang Ying
 * @create: 2022-02-28 19:09
 **/
@ALService
public class ContactsServiceImpl implements ContactsService {

    private static final Logger log = LoggerFactory.getLogger(ContactsServiceImpl.class);

    private static final Byte IS_BNC = 1;
    private static final Byte ACCOUNT_TYPE = 1;
    private static final Byte ACCOUNT_TYPE_PHONE = 2;

    @ALClient(timeout = FieldConstants.RPC_TIME_OUT)
    private EsService esService;

    @ALClient(timeout = FieldConstants.RPC_TIME_OUT)
    private EsContactService esContactsService;

    /**
     * 搜索最近联系人列表
     *
     * @param request
     */
    @Override
    public ALResponse<List<Contacts>> searchContactsFuzzy(ContactsFuzzyQueryReq request) {
        Set<Contacts> contactsList = new LinkedHashSet<>();

        // 搜索好友索引
        SearchFilter.Friends friends = new SearchFilter.Friends();
        friends.setUid(request.getUid());
        friends.setOppositePhone(request.getAccount());
        SearchFilter friendsFilter = new SearchFilter();
        friendsFilter.setFriends(friends);
        SearchReq searchFriends = new SearchReq();
        searchFriends.setFilter(friendsFilter);
        SearchRsp<SearchFriendsHit> friendsResult = esService.searchFriends(searchFriends);
        if (!Objects.isNull(friendsResult) && friendsResult.getTotal() > 0 && !CollectionUtils.isEmpty(friendsResult.getHits())) {
            List<SearchFriendsHit> friendsHit = friendsResult.getHits();
            for (SearchFriendsHit hit : friendsHit) {
                Contacts contactsRst = new Contacts();
                contactsRst.setAccount(hit.getOppositePhone());
                contactsRst.setName(hit.getOppositeName());
                // 好友关系的nickname字段，为了兼容老版本，继续使用"好友备注"信息填充
                contactsRst.setNickName(hit.getOppositeNameNotes());
                contactsRst.setFriendNotes(hit.getOppositeNameNotes());

                // 好友要补充bnc账号字段
                log.info("query user detail by uid {} from friends", hit.getOppositeUid());
                SearchUserHit userInfo = esService.userDetail(hit.getOppositeUid());
                if (null != userInfo) {
                    contactsRst.setBncAccount(userInfo.getUserAccount());
                    // 头像从用户索引中获取
                    contactsRst.setAvatar(userInfo.getAvatar());
                }

                contactsRst.setReceiverBankCode("490");
                contactsRst.setReceiverBankName("Bank Neo Commerce");
                contactsRst.setAccountType(ACCOUNT_TYPE_PHONE);
                contactsRst.setIsBnc(IS_BNC);
                contactsRst.setUid(hit.getOppositeUid());
                contactsList.add(contactsRst);
            }
        }

        // 搜索最近联系人索引
        SearchFilter.FrequentContacts contacts = new SearchFilter.FrequentContacts();
        contacts.setUid(request.getUid());
        contacts.setAccount(request.getAccount());
        SearchFilter filter = new SearchFilter();
        filter.setContacts(contacts);
        SearchReq searchReq = new SearchReq();
        searchReq.setFilter(filter);
        SearchRsp<SearchContactsHit> result = esService.searchContacts(searchReq);
        if (!Objects.isNull(result) && result.getTotal() > 0 && !CollectionUtils.isEmpty(result.getHits())) {
            // 不为空时，进行数据组装
            List<SearchContactsHit> esRstList = result.getHits();
            for (SearchContactsHit each : esRstList) {
                if (!Objects.equals((byte) 1, each.getUserType()) && !Objects.equals((byte) 5, each.getUserType())) {
                    // 只取userType为1或5的记录
                    continue;
                }

                Contacts contactsRst = new Contacts();
                BeanUtils.copyProperties(each, contactsRst);

                // 最近联系人要补充昵称字段：手机号类型的才查询，账号的不查
                if (Objects.equals(ACCOUNT_TYPE_PHONE, each.getAccountType())) {
                    log.info("query user detail by phone number {}", each.getAccount());
                    SearchUserHit userInfo = esService.userDetail(each.getAccount());
                    if (null != userInfo) {
                        contactsRst.setNickName(userInfo.getNickName());
                        contactsRst.setAvatar(userInfo.getAvatar());
                        contactsRst.setBncAccount(userInfo.getUserAccount());
                    }
                }
                contactsList.add(contactsRst);
            }
        }
        return ALResponse.success(new ArrayList<>(contactsList));
    }

    @Override
    public ALResponse<List<Contacts>> searchContactsV2(ContactsFuzzyQueryReq request) {
        List<Contacts> contactsList = new ArrayList<>();

        // 搜索联系人索引，只查一页
        SearchFilter.Contacts contacts = new SearchFilter.Contacts();
        contacts.setUid(request.getUid());
        contacts.setContent(request.getAccount());
        SearchFilter filter = new SearchFilter();
        filter.setNewContacts(contacts);
        SearchReq searchReq = new SearchReq();
        searchReq.setFilter(filter);

        SearchRsp<SearchContactsNewHit> result = esContactsService.searchContacts(searchReq);
        if (!Objects.isNull(result) && result.getTotal() > 0 && !CollectionUtils.isEmpty(result.getHits())) {
            // 不为空时，进行数据组装
            List<SearchContactsNewHit> esRstList = result.getHits();
            for (SearchContactsNewHit each : esRstList) {
                Contacts contactsRst = new Contacts();
                contactsRst.setAccountType(ACCOUNT_TYPE_PHONE);
                contactsRst.setUid(each.getContactUid());
                contactsRst.setName(each.getContactName());
                contactsRst.setNickName(each.getContactNickName());
                contactsRst.setFriendNotes(each.getContactNameNotes());
                contactsRst.setBncAccount(each.getContactBncAccount());
                contactsRst.setAccount(each.getContactPhone());

                SearchUserHit userInfo = esService.userDetail(each.getContactBncAccount());
                if (null != userInfo) {
                    // 头像信息是否需要直接冗余？与搜索无关的字段，不建议冗余，会增加大量的数据同步触发点
                    contactsRst.setAvatar(userInfo.getAvatar());
                }
                contactsList.add(contactsRst);
            }
        }
        return ALResponse.success(contactsList);
    }

    /**
     * 历史转账联系人列表-page
     *
     * @param request
     */
    @Override
    public ALResponse<BNCPageHelper<Contacts>> getContactsPage(ContactsQueryPageReq request) {
        List<Contacts> contactsList = new ArrayList<>();
        SearchFilter.FrequentContacts contacts = new SearchFilter.FrequentContacts();
        BNCPageHelper<Contacts> respPageHelper = new BNCPageHelper<>();
        contacts.setUid(request.getUid());
        SearchFilter filter = new SearchFilter();
        filter.setContacts(contacts);
        SearchReq searchReq = new SearchReq();
        searchReq.setFilter(filter);
        searchReq.setCount(request.getPageSize());
        searchReq.setOffset((request.getCurrentPage() - 1) * request.getPageSize());
        SearchRsp<SearchContactsHit> result = esService.searchContacts(searchReq);
        if (Objects.isNull(result) || result.getTotal() <= 0 || CollectionUtils.isEmpty(result.getHits())) {
            return ALResponse.success(respPageHelper);
        }
        List<SearchContactsHit> esRstList = result.getHits();
        for (SearchContactsHit each : esRstList) {
            if (!Objects.equals((byte) 1, each.getUserType())) {
                // 只取userType为1的记录
                continue;
            }
            Contacts contactsRst = new Contacts();
            BeanUtils.copyProperties(each, contactsRst);
            contactsList.add(contactsRst);
        }
        respPageHelper.setList(contactsList);
        respPageHelper.setCurrentPage(request.getCurrentPage());
        respPageHelper.setPageSize(request.getPageSize());
        respPageHelper.setTotal((int) result.getTotal());
        int pageNum = ((int) result.getTotal()) % request.getPageSize() == 0 ? (int) result.getTotal() / request.getPageSize() : (int) result.getTotal() / request.getPageSize() + 1;
        respPageHelper.setHasMore(request.getCurrentPage() < pageNum);

        Set<Contacts> contactsHashSet = new HashSet<>(contactsList);

        BeanUtils.copyProperties(contactsHashSet, respPageHelper);
        return ALResponse.success(respPageHelper);
    }

    @Override
    public ALResponse<BNCPageHelper<Contacts>> searchContactsPageV2(Long uid, SearchContactsReq request) {
        BNCPageHelper<Contacts> respPageHelper = new BNCPageHelper<>();
        List<Contacts> contactsList = new ArrayList<>();

        Integer offset = (request.getCurrentPage() - 1) * request.getPageSize();
        // 搜索联系人索引，支持分页查询
        SearchFilter.Contacts contacts = new SearchFilter.Contacts();
        contacts.setUid(uid);
        contacts.setContent(request.getSearchContent());
        SearchFilter filter = new SearchFilter();
        filter.setNewContacts(contacts);
        SearchReq searchReq = new SearchReq();
        searchReq.setFilter(filter);
        searchReq.setCount(request.getPageSize());
        searchReq.setOffset(offset);

        SearchRsp<SearchContactsNewHit> result = esContactsService.searchContacts(searchReq);
        if (!Objects.isNull(result) && result.getTotal() > 0 && !CollectionUtils.isEmpty(result.getHits())) {
            // 不为空时，进行数据组装
            List<SearchContactsNewHit> esRstList = result.getHits();
            for (SearchContactsNewHit each : esRstList) {
                Contacts contactsRst = new Contacts();
                contactsRst.setAccountType(ACCOUNT_TYPE_PHONE);
                contactsRst.setUid(each.getContactUid());
                contactsRst.setName(each.getContactName());
                contactsRst.setNickName(each.getContactNickName());
                contactsRst.setFriendNotes(each.getContactNameNotes());
                contactsRst.setBncAccount(each.getContactBncAccount());
                contactsRst.setAccount(each.getContactPhone());

                SearchUserHit userInfo = esService.userDetail(each.getContactBncAccount());
                if (null != userInfo) {
                    // 头像信息是否需要直接冗余？与搜索无关的字段，不建议冗余，会增加大量的数据同步触发点
                    contactsRst.setAvatar(userInfo.getAvatar());
                }
                contactsList.add(contactsRst);
            }
        }

        respPageHelper.setList(contactsList);
        respPageHelper.setCurrentPage(request.getCurrentPage());
        respPageHelper.setPageSize(request.getPageSize());
        respPageHelper.setTotal((int) result.getTotal());
        respPageHelper.setHasMore(result.getTotal() > offset + request.getPageSize());

        return ALResponse.success(respPageHelper);
    }
}
