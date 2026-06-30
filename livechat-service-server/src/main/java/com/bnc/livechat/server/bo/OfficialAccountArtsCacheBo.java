package com.bnc.livechat.server.bo;

import com.bnc.livechat.server.entity.OfficialAccountPost;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: jiangyg
 * @create: 2022/4/1817:52
 */
@Data
public class OfficialAccountArtsCacheBo {

    private Long id;

    private Long postTime;

    private String titleEn;

    private String titleInd;

    private Long officialAccountId;

    private String link;

    private String cover;

    public static OfficialAccountArtsCacheBo initWithRecord(OfficialAccountPost officialAccountPost){
        OfficialAccountArtsCacheBo officialAccountArtsCacheBo = new OfficialAccountArtsCacheBo();
        officialAccountArtsCacheBo.setId(officialAccountPost.getId());
        officialAccountArtsCacheBo.setPostTime(officialAccountPost.getPostTime());
        officialAccountArtsCacheBo.setTitleEn(officialAccountPost.getTitleEn());
        officialAccountArtsCacheBo.setTitleInd(officialAccountPost.getSubTitleIdn());
        officialAccountArtsCacheBo.setLink(officialAccountPost.getLink());
        officialAccountArtsCacheBo.setCover(officialAccountPost.getCover());
        return officialAccountArtsCacheBo;
    }
}
