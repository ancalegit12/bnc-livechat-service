package com.bnc.livechat.server.entity;

import lombok.Getter;
import lombok.Setter;

/**
 * 公众号推文
 */
@Setter
@Getter
public class OfficialAccountPost {
    public static Byte STATUS_STANDBY = Byte.valueOf((byte) 0);
    public static Byte STATUS_POST = Byte.valueOf((byte) 1);
    public static Byte STATUS_DISABLE = Byte.valueOf((byte) 2);
    public static Byte STATUS_POST_FAILED = Byte.valueOf((byte) 3);
    public static Byte STATUS_DELETE = Byte.valueOf((byte) 4);

    public static Byte TYPE_LINK = Byte.valueOf((byte) 1);
    public static Byte TYPE_IMAGE = Byte.valueOf((byte) 2);
    public static Byte TYPE_TEXT = Byte.valueOf((byte) 3);
    /**
     * 主键id,自增
     */
    private Long id;
    /**
     * 推文状态 <br/>
     * 0-待发布<br/>
     * 1-已发布<br/>
     * 2-已下架<br/>
     * 3-已删除<br/>
     */
    private Byte status;
    /**
     * 文章类型
     * 1-链接消息；2-图片消息；3-纯文本消息
     */
    private Byte type;
    /**
     * 发布时间
     */
    private Long postTime;
    /**
     * 资讯封面
     */
    private String cover;
    /**
     * 跳转链接
     */
    private String link;
    /**
     * 英文标题
     */
    private String titleEn;
    /**
     * 印尼标题
     */
    private String titleIdn;
    /**
     * 英文副标题
     */
    private String subTitleEn;
    /**
     * 印尼副标题
     */
    private String subTitleIdn;
    /**
     * 公众号id
     */
    private Long officialAccountId;
    /**
     * 更新人
     */
    private Long updator;
    /**
     * 创建人
     */
    private Long creator;
    /**
     * 发布者
     */
    private Long publisher;
    /**
     * 备注
     */
    private Long remark;
    /**
     * 创建时间
     */
    private Long createTime;
    /**
     * 更新时间
     */
    private Long updateTime;
    /**
     * 预览标志
     */
    private Boolean preview;

    /**
     * 阅读量
     */
    private Long readingVolume;
}
