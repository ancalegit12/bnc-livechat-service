package com.bnc.livechat.server.entity;

import java.io.Serializable;
import lombok.Data;

/**
 * t_share_basicinfo
 * @author 
 */
@Data
public class ShareBasicinfo implements Serializable {
    /**
     * ID
     */
    private Long id;

    /**
     * 标题
     */
    private String title;

    /**
     * 内容
     */
    private String content;

    /**
     * 图片url
     */
    private String img;

    /**
     * 图标的url
     */
    private String bottomImg;

    /**
     * 底部的内容
     */
    private String bottomContent;

    /**
     * 分享url
     */
    private String url;

    /**
     * web分享的url
     */
    private String middleWebUrl;

    /**
     * 深链
     */
    private String deepLink;

    /**
     * 分享场景：1 邀请好友, 2 战队PK, 3 转账图片4-  5-会员权益 6-招财猫分享
     */
    private Byte scene;

    /**
     * 语言ID
     */
    private String languageId;

    /**
     * 创建时间
     */
    private Long createTime;

    /**
     * 修改时间
     */
    private Long updateTime;

    private static final long serialVersionUID = 1L;
}