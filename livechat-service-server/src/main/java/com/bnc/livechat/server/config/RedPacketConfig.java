package com.bnc.livechat.server.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class RedPacketConfig {

    @Value("${red.packet.app.id:bnc00001}")
    public String redPacketAppId;

    @Value("${red.packet.detail.link:neobank://v.bnc.com/49?redPacketId={0,number,#}}")
    public String redPacketDetailLink;

    @Value("${red.packet.claimed.text.en:You has claimed {0}''s [Neo Angpao]}")
    public String redPacketClaimedTextEn;

    @Value("${red.packet.claimed.text.in:Kamu sudah mengambil [Neo Angpao] dari {0}}")
    public String redPacketClaimedTextIn;

    @Value("${red.packet.claimed.owner.text.en:{0} has claimed your [Neo Angpao]}")
    public String redPacketClaimedOwnerTextEn;

    @Value("${red.packet.claimed.owner.text.in:{0} mengambil  [Neo Angpaomu]}")
    public String redPacketClaimedOwnerTextIn;

    @Value("${red.packet.self.claimed.owner.text.en:You've claimed your own [Neo Angpao]}")
    public String redPacketSelfClaimedOwnerTextEn;

    @Value("${red.packet.self.claimed.owner.text.in:Kamu mengambil [Neo Angpaomu]}")
    public String redPacketSelfClaimedOwnerTextIn;

    @Value("${red.packet.claimed.last.one.owner.text.en:{0} has claimed your [Neo Angpao]. All Neo Angpao have been claimed.}")
    public String redPacketClaimedLastOneOwnerTextEn;

    @Value("${red.packet.claimed.last.one.owner.text.in:{0} mengambil [Neo Angpaomu]. Semua Neo Angpao habis diambil.}")
    public String redPacketClaimedLastOneOwnerTextIn;

    @Value("${red.packet.self.claimed.last.one.owner.text.en:You've claimed your [Neo Angpao]. All Neo Angpao have been claimed.}")
    public String redPacketSelfClaimedLastOneOwnerTextEn;

    @Value("${red.packet.self.claimed.last.one.owner.text.in:Kamu sudah mengambil [Neo Angpaomu]. Semua Neo Angpao habis diambil.}")
    public String redPacketSelfClaimedLastOneOwnerTextIn;

    @Value("${red.packet.expired.refund.transfer.link:neobank://v.bnc.com/21?serialNo={0}&aesAccountNo={1}&subAcctSeq={2}}")
    public String redPacketExpiredRefundTransferLink;

    @Value("${red.packet.expired.text.en:Remaining Neo Angpao that hasn't been claimed in 24 hours has been refunded to [your account]}")
    public String redPacketExpiredTextEn;

    @Value("${red.packet.expired.text.in:Sisa Neo Angpao yang belum diambil dalam 24 jam sudah dikembalikan ke [rekening] kamu}")
    public String redPacketExpiredTextIn;

    /**
     * 红包消息透出文案
     */
    @Value("${red.packet.group.message.prompt:#{null}}")
    public String redPacketGroupMessagePrompt;

    /**
     * 红包消息离线推送文案
     */
    @Value("${red.packet.group.message.push.desc:#{null}}")
    public String redPacketGroupMessagePushDesc;

    /**
     * 红包分享通用跳转链接
     */
    @Value("${red.packet.share.link:neobank://v.bnc.com/52?externalPacketId={0}&groupId={1}&groupName={2}&uid={3,number,#}}")
    public String redPacketShareLink;

    @Value("${red.packet.share.text.en:Remind your friend through Whatsapp. [Remind]}")
    public String redPacketShareTextEn;

    @Value("${red.packet.share.text.in:Ingat teman melalui Whatsapp. [Ingatkan]}")
    public String redPacketShareTextIn;


    @Value("${red.packet.best.luck.text.en:@{0} is the luckiest [Surprize Angpao] receiver}")
    public String redPacketBestLuckTextEn;

    @Value("${red.packet.best.luck.text.in:@{0} adalah penerima [Surprize Angpao] paling beruntung}")
    public String redPacketBestLuckTextIn;
}
