package com.bnc.livechat.server.manager.impl;

import com.alibaba.fastjson.JSON;
import com.bnc.livechat.server.dto.share.OppositeUserInfo;
import com.bnc.livechat.server.manager.CreateUrlManager;
import com.byb.api.dto.invite.ShareBaseInfo;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;

/**
 * @author jiangxw
 * @date 2022/7/15 15:43
 */
@Service
public class CreateUrlManagerImpl implements CreateUrlManager {



    @Override
    public String createAddFriendExternalUrl(ShareBaseInfo shareInfo, OppositeUserInfo info) throws Exception {
        String middleUrl = shareInfo.getMiddleWebUrl();
        StringBuffer extendStrBuf = new StringBuffer();
        extendStrBuf.append(middleUrl);
        extendStrBuf.append("31?");
        extendStrBuf.append("bnc_account=");
        extendStrBuf.append(info.getBncAccount());
        String result = shareInfo.getDeepLink() + URLEncoder.encode(extendStrBuf.toString(), "utf8");

        StringBuffer url = new StringBuffer();
        url.append(shareInfo.getUrl());
        url.append("?scene=");
        url.append(shareInfo.getScene());
        url.append("&j=");
        url.append(URLEncoder.encode(result, "utf8"));
        return url.toString();
    }

    @Override
    public String createAddFriendInternalUrl(ShareBaseInfo shareInfo, OppositeUserInfo info) {
        String middleUrl = shareInfo.getMiddleWebUrl();
        StringBuffer extendStrBuf = new StringBuffer();
        extendStrBuf.append(middleUrl);
        extendStrBuf.append("71?");
        extendStrBuf.append("bnc_account=");
        extendStrBuf.append(info.getBncAccount());
        extendStrBuf.append("&");
        extendStrBuf.append("nickName=");
        extendStrBuf.append(info.getNickName());
        String result = extendStrBuf.toString();
        return result;
    }
}
