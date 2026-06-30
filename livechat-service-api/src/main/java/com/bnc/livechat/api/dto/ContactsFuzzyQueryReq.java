package com.bnc.livechat.api.dto;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 模糊匹配联系人信息
 *
 * @author huangying
 */
public class ContactsFuzzyQueryReq implements Serializable {

    private static final long serialVersionUID = 1L;
    @NotNull(message = "uid can not be null")
    private Long uid;

    /**
     * 用户手机号或银行卡号
     */
    private String account;
    /**
     * 用户姓名
     */
    @Deprecated
    private String name;
    /**
     * 是否BNC银行
     */
    @Deprecated
    private Boolean isBnc;
    /**
     * 联系人业务类型：1 历史转账 2 记账好友 3 上级用户 4 邀请用户(下级用户) 5 红包领取关系(群聊红包和斋月红包，不包含AA收款)
     */
    @Deprecated
    private String userType;

    public Long getUid() {
        return uid;
    }

    public void setUid(Long uid) {
        this.uid = uid;
    }

    public String getAccount() {
        return account;
    }

    public void setAccount(String account) {
        this.account = account;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Boolean getBnc() {
        return isBnc;
    }

    public void setBnc(Boolean bnc) {
        isBnc = bnc;
    }

    public String getUserType() {
        return userType;
    }

    public void setUserType(String userType) {
        this.userType = userType;
    }
}
