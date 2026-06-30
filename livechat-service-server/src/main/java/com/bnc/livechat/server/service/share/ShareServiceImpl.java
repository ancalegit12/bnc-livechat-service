package com.bnc.livechat.server.service.share;

import com.akulaku.platform.components.base.util.domain.ALResponse;
import com.akulaku.platform.components.serviceframework.client.annotations.ALClient;
import com.akulaku.platform.components.serviceframework.server.annotations.ALService;
import com.alibaba.fastjson.JSON;
import com.bnc.livechat.api.constant.FieldConstants;
import com.bnc.livechat.api.dto.share.ShareInfoReq;
import com.bnc.livechat.api.dto.share.ShareInfoResp;
import com.bnc.livechat.api.service.share.ShareService;
import com.bnc.livechat.server.dto.share.OppositeUserInfo;
import com.bnc.livechat.server.manager.CreateUrlManager;
import com.bnc.neith.cache.redis.RedisManager;
import com.bnc.neith.dubbo.filter.RpcContextUtils;
import com.byb.api.dto.invite.CreateShortUrlReq;
import com.byb.api.dto.invite.ShareBaseInfo;
import com.byb.api.service.invite.ShareInfoService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

/**
 * @author jiangxw
 * @date 2022/7/15 15:31
 */
@Slf4j
@ALService
public class ShareServiceImpl implements ShareService {

    @ALClient(timeout = FieldConstants.RPC_TIME_OUT)
    private ShareInfoService shareInfoService;

    @Resource
    private CreateUrlManager createUrlManager;

    @Resource
    private RedisManager redisManager;

    @Value("${add.friend.external.img:#{null}}")
    public String externalImg;

    @Override
    public ALResponse<ShareInfoResp> getAddFriendShareInfoExternal(ShareInfoReq req) {
        OppositeUserInfo oppositeInfo = JSON.parseObject(req.getParams(), OppositeUserInfo.class);
        String languageId = RpcContextUtils.getLanguageId();
        Long uid = RpcContextUtils.getUid();
        //1.获取分享基础信息
        ALResponse<ShareBaseInfo> shareBaseInfoALResponse = shareInfoService.queryShareBaseInfo(req.getScene(), languageId);
        if (!shareBaseInfoALResponse.resultIsSuccess()) {
            return ALResponse.error(shareBaseInfoALResponse.getCode());
        }
        ShareBaseInfo baseInfo = shareBaseInfoALResponse.getData();
        //2.组装链接
        String url = "";
        try {
            url = createUrlManager.createAddFriendExternalUrl(baseInfo,oppositeInfo);
        } catch (Exception e) {
            log.info("分享添加好友站外链接创建链接失败：{}",JSON.toJSONString(req));
        }
        String inviteCode = "im_add_" + uid;
        String base62Code = redisManager.get(com.bnc.neith.cache.redis.RedisKey.INVITE_CODE_PREFIX, inviteCode, String.class);
        ShareInfoResp shareInfoResp = new ShareInfoResp();
        if (StringUtils.isEmpty(base62Code)) {
            CreateShortUrlReq createShortUrlReq = new CreateShortUrlReq();
            createShortUrlReq.setUid(uid);
            createShortUrlReq.setInviteCode(inviteCode);
            createShortUrlReq.setInviteTarget(new Byte("6"));
            createShortUrlReq.setUrl(url);
            createShortUrlReq.setExpireTime(0l);
            try {
                ALResponse<String> shortUrlResp = shareInfoService.createShortUrl(createShortUrlReq);
                if (!shortUrlResp.resultIsSuccess()) {
                    log.error("分享添加好友站外链接,创建短链失败：{}",JSON.toJSONString(req));
                }
                String shortUrl = shortUrlResp.getData();
                // 设置缓存，缓存有效期为2小时
                redisManager.set(com.bnc.neith.cache.redis.RedisKey.INVITE_CODE_PREFIX, inviteCode, shortUrlResp.getData(), 2L, TimeUnit.HOURS);
                shareInfoResp.setUrl(shortUrl);
            } catch (Exception e) {
                log.error("分享添加好友站外链接,创建短链失败2:{}",JSON.toJSONString(req));
            }
        } else {
            shareInfoResp.setUrl(base62Code);
        }
        shareInfoResp.setImg(externalImg);
        shareInfoResp.setIcon(baseInfo.getBottomImg());
        shareInfoResp.setContent(baseInfo.getContent());
        shareInfoResp.setBottomContent(baseInfo.getBottomContent());
        shareInfoResp.setTitle(baseInfo.getTitle());
        return ALResponse.success(shareInfoResp);
    }

    @Override
    public ALResponse<ShareInfoResp> getAddFriendShareInfoInternal(ShareInfoReq req) {
        OppositeUserInfo oppositeInfo = JSON.parseObject(req.getParams(), OppositeUserInfo.class);
        String languageId = RpcContextUtils.getLanguageId();
        //1.获取分享基础信息
        ALResponse<ShareBaseInfo> shareBaseInfoALResponse = shareInfoService.queryShareBaseInfo(req.getScene(), languageId);
        if (!shareBaseInfoALResponse.resultIsSuccess()) {
            return ALResponse.error(shareBaseInfoALResponse.getCode());
        }
        ShareBaseInfo baseInfo = shareBaseInfoALResponse.getData();
        //2.组装链接
        String url = "";
        try {
            url = createUrlManager.createAddFriendInternalUrl(baseInfo,oppositeInfo);
        } catch (Exception e) {
            log.info("分享添加好友站外链接创建链接失败：{}",JSON.toJSONString(req));
        }
        ShareInfoResp shareInfoResp = new ShareInfoResp();
        shareInfoResp.setUrl(url);
        shareInfoResp.setImg(baseInfo.getImg());
        shareInfoResp.setIcon(baseInfo.getBottomImg());
        shareInfoResp.setContent(baseInfo.getContent());
        shareInfoResp.setBottomContent(baseInfo.getBottomContent());
        shareInfoResp.setTitle(baseInfo.getTitle());
        return ALResponse.success(shareInfoResp);
    }
}
