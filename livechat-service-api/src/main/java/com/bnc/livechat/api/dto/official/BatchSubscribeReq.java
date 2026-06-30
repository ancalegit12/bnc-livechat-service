package com.bnc.livechat.api.dto.official;

import java.io.Serializable;
import java.util.List;

public class BatchSubscribeReq implements Serializable {

    private List<Long> officialIdList;
    /**
     * @description: 开始uid,inclusive
     */
    private Long startUid;
    /**
     * @description: 结束uid,exclusive
     */
    private Long endUid;

    public List<Long> getOfficialIdList() {
        return officialIdList;
    }

    public void setOfficialIdList(List<Long> officialIdList) {
        this.officialIdList = officialIdList;
    }

    public Long getStartUid() {
        return startUid;
    }

    public void setStartUid(Long startUid) {
        this.startUid = startUid;
    }

    public Long getEndUid() {
        return endUid;
    }

    public void setEndUid(Long endUid) {
        this.endUid = endUid;
    }
}
