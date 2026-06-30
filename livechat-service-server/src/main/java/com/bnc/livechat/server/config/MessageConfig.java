package com.bnc.livechat.server.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Component
public class MessageConfig {

    @Value("${dialog.window.menu.in:#{null}}")
    public String dialogWindowMenuIn;

    @Value("${dialog.window.menu.en:#{null}}")
    public String dialogWindowMenuEn;

    @Value("${dialog.window.menu.red.packet.in:#{null}}")
    public String dialogWindowRedPacketMenuIn;

    @Value("${dialog.window.menu.red.packet.en:#{null}}")
    public String dialogWindowRedPacketMenuEn;

    @Value("${dialog.window.menu.request.red.packet.in:#{null}}")
    public String dialogWindowRequestRedPacketMenuIn;

    @Value("${dialog.window.menu.request.red.packet.en:#{null}}")
    public String dialogWindowRequestRedPacketMenuEn;

    @Value("${dialog.window.menu.linksToHandle}")
    public List<String> linksToHandle = new ArrayList<>();

    @Value("${livechat.message.transfer.enable:true}")
    public Boolean enableTransferMessage;

    @Value("${livechat.message.transfer.icon:#{null}}")
    public String transferMessageIcon;

    @Value("${livechat.message.transfer.prompt.in:#{null}}")
    public String transferMessagePromptIn;

    @Value("${livechat.message.transfer.high.light.prompt.in:#{null}}")
    public String transferHighLightPromptIn;

    @Value("${livechat.message.transfer.text.in:#{null}}")
    public String transferMessageTextIn;

    @Value("${livechat.message.transfer.text.en:#{null}}")
    public String transferMessageTextEn;

    @Value("${livechat.message.transfer.receiverText.in:#{null}}")
    public String transferMessageReceiverTextIn;

    @Value("${livechat.message.transfer.receiverText.en:#{null}}")
    public String transferMessageReceiverTextEn;

    @Value("${livechat.message.transfer.prompt.en:#{null}}")
    public String transferMessagePromptEn;

    @Value("${livechat.message.transfer.high.light.prompt.en:#{null}}")
    public String transferHighLightPromptEn;

    @Value("${livechat.message.transfer.receiverPrompt.in:#{null}}")
    public String transferMessageReceiverPromptIn;

    @Value("${livechat.message.transfer.receiverPrompt.en:#{null}}")
    public String transferMessageReceiverPromptEn;

    @Value("${livechat.message.transfer.high.light.receiverPrompt.in:#{null}}")
    public String transferHighLightReceiverPromptIn;

    @Value("${livechat.message.transfer.high.light.receiverPrompt.en:#{null}}")
    public String transferHighLightReceiverPromptEn;

    @Value("${livechat.message.transfer.link:#{null}}")
    public String transferMessageLink;

    @Value("${livechat.message.transfer.receiver.link:#{null}}")
    public String transferMessageReceiverLink;

    @Value("${livechat.message.activity.enable:false}")
    public Boolean enableActivityMessage;

    @Value("${livechat.message.activity.image:#{null}}")
    public String activityImage;

    @Value("${livechat.message.activity.link:#{null}}")
    public String activityLink;

    @Value("${livechat.message.activity.prompt.in:#{null}}")
    public String activityPromptIn;

    @Value("${livechat.message.activity.prompt.en:#{null}}")
    public String activityPromptEn;

    @Value("${livechat.message.activity.promptIcon:#{null}}")
    public String promptIcon;

    @Value("${livechat.message.blockFriend.enable:true}")
    public boolean enableBlockFriendMessage;

    @Value("${livechat.message.blockFriend.in:#{null}}")
    public String blockFriendIn;

    @Value("${livechat.message.blockFriend.en:#{null}}")
    public String blockFriendEn;

    @Value("${livechat.message.unblockFriend.enable:true}")
    public boolean enableUnblockFriendMessage;

    @Value("${livechat.message.unblockFriend.in:#{null}}")
    public String unblockFriendIn;

    @Value("${livechat.message.unblockFriend.en:#{null}}")
    public String unblockFriendEn;

    @Value("${livechat.message.addFriend.enable:true}")
    public boolean enableAddFriendMessage;

    @Value("${livechat.message.addFriend.in:#{null}}")
    public String addFriendIn;

    @Value("${livechat.message.addFriend.en:#{null}}")
    public String addFriendEn;

    @Value("${livechat.message.invitingOpenAccount.enable:true}")
    public boolean enableInvitingOpenAccountMessage;

    @Value("${livechat.message.invitingOpenAccount.en:#{null}}")
    public String invitingOpenAccountEn;

    @Value("${livechat.message.invitingOpenAccount.in:#{null}}")
    public String invitingOpenAccountIn;

    @Value("${livechat.message.offlinePushDefaultTitle.in:#{null}}")
    public String offlinePushDefaultTitleIn;

    @Value("${livechat.message.offlinePushDefaultTitle.en:#{null}}")
    public String offlinePushDefaultTitleEn;

    @Value("${livechat.full.push.enable:true}")
    public boolean enableFullPush;

    @Value("${livechat.official.account.update.user.tag:false}")
    public boolean updateUserTag;

    @Value("${livechat.official.account.env.pre.tag:#{null}}")
    public String officialAccountEnvPreTag;

    @Value("${livechat.official.account.preview.accounts}")
    public List<String> previewAccounts = new ArrayList<>();

    @Value("${livechat.message.link.enable:true}")
    public Boolean enableLinkMessage;

    @Value("${livechat.single.red.packet.android.version:50}")
    public int singleRedPacketAndroidVersion;

    @Value("${livechat.single.red.packet.ios.version:50}")
    public int singleRedPacketIosVersion;

    @Value("${livechat.request.red.packet.android.version:70}")
    public int requestRedPacketAndroidVersion;

    @Value("${livechat.request.red.packet.ios.version:70}")
    public int requestRedPacketIosVersion;

    @Value("${livechat.menu.chat.en:#{null}}")
    public String chatMenuEn;

    @Value("${livechat.menu.chat.in:#{null}}")
    public String chatMenuIn;

    @Value("${livechat.menu.group.en:#{null}}")
    public String groupMenuEn;

    @Value("${livechat.menu.group.in:#{null}}")
    public String groupMenuIn;

    @Value("${livechat.menu.rules:#{null}}")
    public String menuRules;
}
