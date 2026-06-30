package com.bnc.livechat.server.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class GroupConfig {
    @Value("${livechat.group.default.member:200}")
    public int defaultGroupMember;

    @Value("${livechat.group.previous.default.member:200}")
    public int previousDefaultGroupMember;

    @Value("${livechat.group.max.member.upgrade.threshold:180}")
    public int groupMaxMemberUpgradeThreshold;

    @Value("#{${livechat.group.default.score.weights:{30:20,40:20,50:20,60:20,70:20}}}")
    public Map<Integer, Integer> scoreWeights;

    @Value("${livechat.group.member.phone.available:true}")
    public Boolean isGroupMemberPhoneAvailable;

    @Value("${livechat.group.member.phone.request.limit:10}")
    public Integer groupMemberPhoneRequestLimit;

    @Value("${livechat.group.notice.open.account.enable:true}")
    public Boolean enableOpenAccountGroupNotice;

    @Value("${livechat.group.notice.open.account.short.limit:5}")
    public int openAccountGroupNoticeShortTextLimit;

    @Value("${livechat.group.notice.open.account.head.short.en:#{null}}")
    public String openAccountGroupNoticeShortHeadEn;

    @Value("${livechat.group.notice.open.account.head.short.in:#{null}}")
    public String openAccountGroupNoticeShortHeadIn;

    @Value("${livechat.group.notice.open.account.head.long.en:#{null}}")
    public String openAccountGroupNoticeLongHeadEn;

    @Value("${livechat.group.notice.open.account.head.long.in:#{null}}")
    public String openAccountGroupNoticeLongHeadIn;

    @Value("${livechat.group.notice.open.account.tail.en:#{null}}")
    public String openAccountGroupNoticeTailEn;

    @Value("${livechat.group.notice.open.account.tail.in:#{null}}")
    public String openAccountGroupNoticeTailIn;

    @Value("${livechat.group.notice.link:#{null}}")
    public String groupNoticeLink;

    @Value("${livechat.group.share.notice:true}")
    public Boolean enableShareGroupNotice;

    @Value("${livechat.group.notice:true}")
    public Boolean enableGroupNotice;

    @Value("${livechat.group.share.notice.head.en:#{null}}")
    public String shareGroupNoticeHeadEn;

    @Value("${livechat.group.share.notice.head.in:#{null}}")
    public String shareGroupNoticeHeadIn;

    @Value("${livechat.group.share.notice.tail.en:#{null}}")
    public String shareGroupNoticeTailEn;

    @Value("${livechat.group.share.notice.tail.in:#{null}}")
    public String shareGroupNoticeTailIn;

    @Value("${livechat.group.share.notice.link:#{null}}")
    public String shareGroupNoticeLink;

    @Value("${livechat.group.add.one.member.notice.en:%s invited %s to join the group}")
    public String groupAddOneMemberNoticeEn;

    @Value("${livechat.group.add.one.member.notice.in:%s mengundang %s untuk bergabung dengan grup}")
    public String groupAddOneMemberNoticeIn;

    @Value("${livechat.group.add.multi.member.notice.en:%s invited %s and %s others to join the grup chat.}")
    public String groupAddMultiMemberNoticeEn;

    @Value("${livechat.group.add.multi.member.notice.in:%s mengundang %s dan %s anggota lainnya untuk masuk ke grup chat.}")
    public String groupAddMultiMemberNoticeIn;

    @Value("${livechat.group.join.one.member.notice.en:%s has joined the group chat}")
    public String groupJoinMemberNoticeEn;

    @Value("${livechat.group.join.one.member.notice.in:%s telah bergabung ke grup chat}")
    public String groupJoinMemberNoticeIn;

    @Value("${livechat.group.remove.one.member.notice.en:%s removed %s from the group chat}")
    public String groupRemoveOneMemberNoticeEn;

    @Value("${livechat.group.remove.one.member.notice.in:%s menghapus %s dari grup obrolan}")
    public String groupRemoveOneMemberNoticeIn;

    @Value("${livechat.group.remove.multi.member.notice.en:%s has removed %s, and %s others from the group chat.}")
    public String groupRemoveMultiMemberNoticeEn;

    @Value("${livechat.group.remove.multi.member.notice.in:%s telah menghapus %s, dan %s anggota lainnya dari grup obrolan.}")
    public String groupRemoveMultiMemberNoticeIn;

    @Value("${livechat.group.quit.one.member.notice.en:%s left the group chat}")
    public String groupQuitMemberNoticeEn;

    @Value("${livechat.group.quit.one.member.notice.in:%s keluar dari grup}")
    public String groupQuitMemberNoticeIn;

    @Value("${group.window.menu.in:#{null}}")
    public String groupWindowMenuIn;

    @Value("${group.window.menu.en:#{null}}")
    public String groupWindowMenuEn;

    @Value("${livechat.group.default.name.in:#{null}}")
    public String groupDefaultNameIn;

    @Value("${livechat.group.default.name.en:#{null}}")
    public String groupDefaultNameEn;

    @Value("${livechat.group.default.name.expired.days:14}")
    public long defaultGroupNameFlagExpiredAtDays;

    @Value("${livechat.group.red.packet.ios.version:50}")
    public int groupRedPacketIosVersion;

    @Value("${livechat.group.red.packet.android.version:50}")
    public int groupRedPacketAndroidVersion;

    @Value("${group.window.menu.red.packet.in:#{null}}")
    public String groupWindowRedPacketMenuIn;

    @Value("${group.window.menu.red.packet.en:#{null}}")
    public String groupWindowRedPacketMenuEn;

    @Value("${livechat.group.snapshot.hour:25}")
    public int groupSnapshotTtlInHours;

    @Value("${group.window.menu.request.red.packet.in:#{null}}")
    public String groupWindowRequestRedPacketMenuIn;

    @Value("${group.window.menu.request.red.packet.en:#{null}}")
    public String groupWindowRequestRedPacketMenuEn;

    @Value("${default.group.member.page.size:20}")
    public Integer defaultGroupMemberPageSize;
    @Value("${owner.default.group.member.page.size:100}")
    public Integer ownerDefaultGroupMemberPageSize;

    /**
     * 群聊黑名单内容
     */
    @Value("${group.message.illegal.text.matcher:http,www}")
    public List<String> illegalTextMatcher;

    /**
     * 群聊白名单内容
     */
    @Value("${group.message.passable.text.matcher:test-m.bankneo.co.id,sit-m.bankneo.co.id,pre-m.bankneo.co.id,m.bankneo.co.id}")
    public List<String> passableTextMatcher;
}
