package com.bnc.livechat.api.service;

import com.bnc.livechat.api.dto.Contacts;
import com.bnc.livechat.api.dto.ContactsFuzzyQueryReq;
import com.bnc.livechat.api.dto.ContactsQueryPageReq;
import com.bnc.livechat.api.dto.SearchContactsReq;
import com.bnc.neith.basic.page.BNCPageHelper;

import com.akulaku.platform.components.base.util.domain.ALResponse;

import java.util.List;

/**
 * @program: livechat-service
 * @description:
 * @author: Huang Ying
 * @create: 2022-02-28 19:05
 **/
public interface ContactsService {

    /**
     * 搜索最近联系人列表
     * 组合好友索引
     */
    @Deprecated
    ALResponse<List<Contacts>> searchContactsFuzzy(ContactsFuzzyQueryReq request);

    /**
     * 搜索联系人索引
     * 针对重构后的联系人
     */
    ALResponse<List<Contacts>> searchContactsV2(ContactsFuzzyQueryReq request);

    /**
     * 最近联系人列表-page
     */
    @Deprecated
    ALResponse<BNCPageHelper<Contacts>> getContactsPage(ContactsQueryPageReq request);

    /**
     * 分页搜索联系人索引
     * 针对重构后的联系人
     */
    ALResponse<BNCPageHelper<Contacts>> searchContactsPageV2(Long uid, SearchContactsReq request);
}
