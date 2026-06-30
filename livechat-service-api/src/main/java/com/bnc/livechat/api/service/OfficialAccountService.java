package com.bnc.livechat.api.service;

import com.akulaku.platform.components.base.util.domain.ALResponse;
import com.bnc.livechat.api.dto.client.DialogData;
import com.bnc.livechat.api.dto.official.*;
import com.bnc.livechat.api.eum.LanguageIdEnum;
import com.bnc.neith.basic.exception.BybException;
import com.bnc.neith.basic.page.BNCPageHelper;

import java.util.List;

public interface OfficialAccountService {

    /**
     * @description: 发送公众号推文
     * @author: zouxy@akulaku.com
     * @date: 2021/10/8
     */
    ALResponse<?> sendPostToSubscribers(OfficialAccountPostReq req);

    /**
     * @description: 订阅公众号
     * @author: zouxy@akulaku.com
     * @date: 2021/10/8
     */
    ALResponse<?> subscribe(Long subscriberUid, Long officialAccountId);

    /**
     * @description: 取消订阅公众号
     * @author: zouxy@akulaku.com
     * @date: 2021/10/8
     */
    ALResponse<?> unsubscribe(Long subscriberUid, Long officialAccountId);


    /**
     * @description: 公众号详情
     * @author: zouxy@akulaku.com
     * @date: 2021/10/8
     */
    ALResponse<OfficialAccountDetailsResp> getOfficialAccountDetails(Long subscriberUid, Long officialAccountId, String languageId);

    /**
     * @return
     * @description: 获取所有默认订阅的公众号
     * @author: zouxy@akulaku.com
     * @date: 2021/10/8
     */
    ALResponse<List<OfficialAccountResp>> getAllDefaultOfficialAccounts();

    /**
     * @description: 默认订阅公众号
     * @author: zouxy@akulaku.com
     * @date: 2021/10/11
     */
    ALResponse<Void> subscribeAllDefaultOfficialAccounts(Long subscriberUid);

    /**
     * @description: 获取公众号对话窗信息
     * @author: zouxy@akulaku.com
     * @date: 2021/10/12
     */
    ALResponse<DialogData> getOfficialAccountDialogData(Long fromUserId, Long officialAccountUid, LanguageIdEnum languageId) throws BybException;

    /**
     * @description: 预发布账号打标签
     * @author: zouxy@akulaku.com
     * @date: 2021/10/21
     */
    ALResponse<Void> addTagsForPreviewAccounts();

    /**
     * 增加阅读量
     *
     * @param addNumberOfArticleReq@return
     */
    ALResponse<Void> addToArticle(AddNumberOfArticleReq addNumberOfArticleReq);

    /**
     * 获取阅读信息
     * @param getArticleInfoReq
     * @return
     */
    ALResponse<OfficialAccountArticleReadInfo> getArticleInfo(GetArticleInfoReq getArticleInfoReq);

    /**
     * 获取公众号文章列表
     * @return
     */
    ALResponse<BNCPageHelper<OfficialArtsResp>> getArtList(OfficialArtsReq officialArtsReq);

    /**
     * 获取公众号文章列表
     * @return
     */
    ALResponse<BNCPageHelper<OfficialArtsResp>> getOfficialAccountArtPage(OfficialArtsReq officialArtsReq);


    /**
     * 获取未订阅的公众号列表
     * @param officialAccountListReq
     * @return
     */
    ALResponse<BNCPageHelper<OfficialAccountDetailsResp>> getOfficialAccountPage(OfficialAccountListReq officialAccountListReq);

    /**
     * 获取未订阅的公众号列表
     * @param officialAccountListReq
     * @return
     */
    ALResponse<BNCPageHelper<OfficialAccountDetailsResp>> getUnSubscriptionOfficialAccountPage(OfficialAccountListReq officialAccountListReq);

    /**
     * 获取已订阅的公众号列表
     * @param officialAccountListReq
     * @return
     */
    ALResponse<BNCPageHelper<OfficialAccountDetailsResp>> getSubscribedOfficialAccountListPage(OfficialAccountListReq officialAccountListReq);

    /**
     * 获取所有的公众号
     * @param officialAccountListReq
     * @return
     */
    ALResponse<BNCPageHelper<OfficialAccountDetailsResp>> getAllOfficialAccountPage(OfficialAccountListReq officialAccountListReq);

    /**
     * @description: 批量订阅公众号
     * @author: zouxy@akulaku.com
     * @date: 2022/5/16
     */
    ALResponse<Integer> batchSubscribeOfficialAccount(BatchSubscribeReq req);
}
