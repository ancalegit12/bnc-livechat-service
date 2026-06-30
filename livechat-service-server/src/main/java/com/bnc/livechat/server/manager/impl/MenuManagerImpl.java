package com.bnc.livechat.server.manager.impl;

import com.alibaba.fastjson.JSONObject;
import com.bnc.livechat.api.dto.UserProfileResp;
import com.bnc.livechat.api.eum.ConversationTypeEnum;
import com.bnc.livechat.api.eum.DeviceTypeEnum;
import com.bnc.livechat.api.eum.LanguageIdEnum;
import com.bnc.livechat.server.config.MessageConfig;
import com.bnc.livechat.server.manager.EsManager;
import com.bnc.livechat.server.util.CommonUtil;
import com.bnc.livechat.server.vo.DialogMenuBuilder;
import com.bnc.livechat.server.manager.MenuManager;
import com.bnc.livechat.server.vo.MenuItemVO;
import com.bnc.livechat.server.vo.MenuRule;
import com.bnc.livechat.server.vo.MenuVO;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.text.MessageFormat;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;


@Service
public class MenuManagerImpl implements MenuManager {

    @Resource
    private MessageConfig config;

    @Resource
    private EsManager esManager;

    private final String TRANSFER_HEADER_ID = "1";

    private static final Logger LOGGER = LoggerFactory.getLogger(MenuManager.class);


    @Override
    public String getMenu(DialogMenuBuilder builder) {
        if (Objects.isNull(builder)) {
            return emptyMenu();
        }

        if (Objects.isNull(builder.getFrom()) || StringUtils.isBlank(builder.getTo())) {
            return emptyMenu();
        }

        ConversationTypeEnum conversationType = ConversationTypeEnum.of(builder.getConversationType());
        if (Objects.isNull(conversationType)) {
            return emptyMenu();
        }

        switch (conversationType) {
            case CHAT:
                return chatMenu(builder.getFrom(), Long.valueOf(builder.getTo()), builder.getLanguage(), Integer.valueOf(builder.getAppVersion()), builder.getDeviceType());
            case GROUP:
                return groupMenu(builder.getFrom(), builder.getTo(), builder.getLanguage(), Integer.valueOf(builder.getAppVersion()), builder.getDeviceType());
            case OFFICIAL_ACCOUNT:
            case CUSTOM:
            default:
                return emptyMenu();
        }
    }


    private String chatMenu(Long from, Long to, String language, Integer appVersion, String deviceType) {
        MenuVO menuVO = loadChatRawMenuByLanguage(language);
        if (Objects.isNull(menuVO)) {
            return emptyMenu();
        }

        List<MenuRule> rules = loadMenuRuleByConversationType(ConversationTypeEnum.CHAT.getValue());
        applyRules(menuVO, from, appVersion, deviceType, rules);
        handleLinks(menuVO, from, to);

        return menuVO.toString();
    }

    private void handleLinks(MenuVO menuVO, Long from, Long to) {
        menuVO.getHeaders().forEach(item -> {
            if (TRANSFER_HEADER_ID.equals(item.getId())) {
                item.setLink(setTransferLink(item.getLink(), from, to));
            }
        });
    }

    /**
     * @description: neobank://v.bnc.com/25?phone={0}&nickname={1}&realname={2}&image={3}
     */
    private String setTransferLink(String link, Long from, Long to) {
        try {
            String nicknameOrRemark = esManager.getFriendNickname(from, to);
            UserProfileResp userProfile = esManager.getUserProfileByUid(to);

            return MessageFormat.format(link,
                    userProfile.getPhoneNumber(), nicknameOrRemark, CommonUtil.maskAccountName(userProfile.getName()), userProfile.getAvatar());
        } catch (Exception e) {
            LOGGER.error("Failed to setTransferLink {} {}", from, to);
            return StringUtils.EMPTY;
        }
    }

    private String groupMenu(Long from, String groupId, String language, Integer appVersion, String deviceType) {
        MenuVO menuVO = loadGroupRawMenuByLanguage(language);
        if (Objects.isNull(menuVO)) {
            return emptyMenu();
        }

        List<MenuRule> rules = loadMenuRuleByConversationType(ConversationTypeEnum.GROUP.getValue());
        applyRules(menuVO, from, appVersion, deviceType, rules);

        return menuVO.toString();
    }

    private MenuVO loadGroupRawMenuByLanguage(String language) {
        String menuRaw = LanguageIdEnum.isEn(language) ? config.groupMenuEn : config.groupMenuIn;
        MenuVO menuVO = null;
        try {
            menuVO = JSONObject.parseObject(menuRaw, MenuVO.class);
        } catch (Exception e) {
            LOGGER.error("Failed to parse menu", e);
        }

        return menuVO;
    }

    private MenuVO loadChatRawMenuByLanguage(String language) {
        String menuRaw = LanguageIdEnum.isEn(language) ? config.chatMenuEn : config.chatMenuIn;
        MenuVO menuVO = null;
        try {
            menuVO = JSONObject.parseObject(menuRaw, MenuVO.class);
        } catch (Exception e) {
            LOGGER.error("Failed to parse menu", e);
        }

        return menuVO;
    }

    private String emptyMenu() {
        return StringUtils.EMPTY;
    }

    private List<MenuRule> loadMenuRuleByConversationType(Integer conversationType) {
        try {
            List<MenuRule> rules = JSONObject.parseArray(config.menuRules, MenuRule.class);
            return rules.stream().filter(r -> r.getConversationTypes().contains(conversationType))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            LOGGER.error("Failed to parse menu rules", e);
            return Collections.emptyList();
        }
    }

    private void applyRules(MenuVO menuVO, Long from, Integer appVersion, String deviceType, List<MenuRule> rules) {
        List<MenuRule> headerRules = CollectionUtils.emptyIfNull(rules).stream().filter(MenuRule::isHeader)
                .collect(Collectors.toList());
        CollectionUtils.emptyIfNull(menuVO.getHeaders()).removeIf(h -> missMatchRule(h, headerRules, from, appVersion, deviceType));

        List<MenuRule> menuRules = CollectionUtils.emptyIfNull(rules).stream().filter(menuRule -> !menuRule.isHeader())
                .collect(Collectors.toList());
        CollectionUtils.emptyIfNull(menuVO.getMenu()).removeIf(m -> missMatchRule(m, menuRules, from, appVersion, deviceType));
    }

    private boolean missMatchRule(MenuItemVO item, List<MenuRule> rules, Long uid, Integer appVersion, String deviceType) {
        if (CollectionUtils.isEmpty(rules)) {
            return false;
        }

        Supplier<Stream<MenuRule>> rulesHits = () -> rules.stream().filter(r -> StringUtils.equals(r.getId(), item.getId()));

        if (!rulesHits.get().findAny().isPresent()) {
            return false;
        }

        return rulesHits.get().noneMatch(r -> {
            Integer version = Integer.valueOf(DeviceTypeEnum.ANDROID.getValue().equals(deviceType) ?
                    r.getAndroid() : r.getIos());
            ExpressionParser parser = new SpelExpressionParser();
            String exp = appVersion + " " + StringUtils.trim(r.getEval()) + " " + version;
            Boolean result = false;

            try {
                result = parser.parseExpression(exp).getValue(Boolean.class);
            } catch (Exception e) {
                LOGGER.error("Failed to parse exp {} {}", exp, uid);
            }

            return result;
        });
    }
}
