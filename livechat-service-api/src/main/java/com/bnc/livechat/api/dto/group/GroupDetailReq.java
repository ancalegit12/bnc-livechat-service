package com.bnc.livechat.api.dto.group;


import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @program: livechat-service
 * @description: 查询群组请求
 * @author: Huang Ying
 * @create: 2021-11-01 15:18
 **/
public class GroupDetailReq implements Serializable {

    /**
     * 群组ID
     */
    @NotNull
    private String groupId;

    /**
     * 设备类型 ios or android
     */
    private String deviceType;

    /**
     * 版本号
     */
    private String appVersion;


    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public String getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(String deviceType) {
        this.deviceType = deviceType;
    }

    public String getAppVersion() {
        return appVersion;
    }

    public void setAppVersion(String appVersion) {
        this.appVersion = appVersion;
    }
}
