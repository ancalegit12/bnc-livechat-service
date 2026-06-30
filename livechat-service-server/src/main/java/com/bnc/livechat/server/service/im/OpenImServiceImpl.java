package com.bnc.livechat.server.service.im;

import com.akulaku.platform.components.base.util.domain.ALResponse;
import com.akulaku.platform.components.serviceframework.client.annotations.ALClient;
import com.akulaku.platform.components.serviceframework.server.annotations.ALService;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import com.bnc.es.api.search.SearchUserHit;
import com.bnc.es.api.service.es.EsService;
import com.bnc.livechat.api.constant.FieldConstants;
import com.bnc.livechat.api.dto.group.AddPublicGroup;
import com.bnc.livechat.api.dto.group.GroupMemberProfile;
import com.bnc.livechat.api.dto.message.MessageSource;
import com.bnc.livechat.api.dto.message.TemplateMessage;
import com.bnc.livechat.api.dto.message.template.ActivityTemplate;
import com.bnc.livechat.api.dto.message.template.LinkMessageTemplate;
import com.bnc.livechat.api.dto.open.*;
import com.bnc.livechat.api.eum.BncConversationType;
import com.bnc.livechat.api.eum.ConversationTypeEnum;
import com.bnc.livechat.api.eum.LanguageIdEnum;
import com.bnc.livechat.api.eum.MessageTypeEnum;
import com.bnc.livechat.api.exception.ErrorCode;
import com.bnc.livechat.api.service.ImGroupService;
import com.bnc.livechat.api.service.ImService;
import com.bnc.livechat.api.service.OpenImService;
import com.bnc.livechat.server.common.TaskThreadPoolFactory;
import com.bnc.livechat.server.config.BuiltInAccountsConfig;
import com.bnc.livechat.server.config.MessageConfig;
import com.bnc.livechat.server.constant.ServiceMessageSubjectEnum;
import com.bnc.livechat.server.mq.GroupChatCreatedEventSender;
import com.bnc.livechat.server.mq.MessagePipeSender;
import com.bnc.livechat.server.util.CommonUtil;
import com.bnc.livechat.server.util.LivechatMessageUtils;
import com.bnc.livechat.server.validator.MessageValidator;
import com.bnc.neith.basic.exception.BybException;
import com.bnc.neith.basic.utils.IdFactory;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;

import javax.annotation.Resource;
import javax.validation.ConstraintViolation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import static javax.validation.Validation.buildDefaultValidatorFactory;


@ALService
public class OpenImServiceImpl implements OpenImService {

    private static final Logger LOGGER = LoggerFactory.getLogger(OpenImService.class);

    @Resource
    private ImService imService;

    @Resource
    private ImGroupService imGroupService;

    @ALClient(timeout = FieldConstants.RPC_TIME_OUT)
    private EsService esService;

    @Resource
    private GroupChatCreatedEventSender groupChatCreatedEventSender;

    @Resource
    private MessageConfig messageConfig;

    @Resource
    private BuiltInAccountsConfig builtInAccounts;

    @Resource
    private MessagePipeSender messagePipeSender;

    @Value("${group.merchant.topic.enable:true}")
    private Boolean enableGroupMerchantTopic;

    @Value("${group.merchant.topic:null}")
    private String groupMerchantTopic;

    @Value("${message.box.uid:0}")
    private Long messageBoxUid;

    @Value("${service.message.disabled:false}")
    private Boolean sendServiceMessageDisabled;

    @Value("${send.to.box.via.service.message:true}")
    private Boolean sendToBoxViaServiceMessage;


    @Override
    public ALResponse<?> sendNotificationAfterInviteeOpenedAccount(String message) {
        if (!messageConfig.enableInvitingOpenAccountMessage) {
            return ALResponse.SUCCESS;
        }

        if (StringUtils.isBlank(message)) {
            LOGGER.error("Received empty message!");
            return ALResponse.SUCCESS;
        }

        LOGGER.info("Received message {}", message);

        try {
            JSONObject object = JSONObject.parseObject(message);
            Long inviter = object.getLong("inviter");
            Long invitee = object.getLong("invitee");
            String languageId = MapUtils.getString(object, "languageId", LanguageIdEnum.IN.toValue());

            if (Objects.isNull(inviter) || Objects.isNull(invitee) || invitee.equals(inviter)) {
                LOGGER.error("Wrong params!");
                return ALResponse.SUCCESS;
            }

            Instant start = Instant.now();
            sendNotificationAfterInviteeOpenedAccount(inviter, invitee, languageId);
            LOGGER.info("sendNotificationAfterInviteeOpenedAccount takes {} ms", Duration.between(start, Instant.now()).toMillis());

            return ALResponse.SUCCESS;
        } catch (JSONException e) {
            LOGGER.error("Parsing message errors,{}", message, e);
            return ALResponse.SUCCESS;
        }
    }

    @Override
    public ALResponse<?> sendActivityMessage(ActivityMessageRequest request) {
        LOGGER.info("ActivityMessageRequest {}", request);

        if (!messageConfig.enableActivityMessage) {
            return ALResponse.error(ErrorCode.SEND_MSG_FAILED, "Failed to send message,activity message has been disabled");
        }

        try {
            MessageValidator.validate(request);
        } catch (BybException e) {
            LOGGER.warn("Validate send message request failed", e);
            return ALResponse.error(e.getErrCode(), e.getMessage());
        }

        ActivityTemplate template = ActivityTemplate.Builder.activityTemplate()
                .image(request.getImage())
                .link(request.getLink())
                .prompt(request.getPrompt())
                .promptIcon(request.getPromptIcon()).build();

        LOGGER.info("ActivityTemplate {}", template);

        Map<String, Object> content = CommonUtil.objectToMap(template);

        if (MapUtils.isEmpty(content)) {
            LOGGER.error("Convert template errors");
            return ALResponse.ERR;
        }

        if (request.isEnableOfflinePush()) {
            imService.sendActivityMessageWithOfflinePush(request.getFromUid(), request.getToUid(), request.isSendBothSides(),
                    content, request.getOfflinePushTitle(), request.getOfflinePushContent());
        } else {
            imService.sendActivityMessage(request.getFromUid(), request.getToUid(), request.isSendBothSides(), content);
        }

        return ALResponse.SUCCESS;
    }

    @Override
    public ALResponse<?> sendLinkMessage(LinkMessageRequest request) {
        LOGGER.info("LinkMessageRequest {}", request);

        if (!messageConfig.enableLinkMessage) {
            return ALResponse.error(ErrorCode.SEND_MSG_FAILED, "Failed to send message,Link message has been disabled");
        }

        try {
            MessageValidator.validate(request);
        } catch (BybException e) {
            LOGGER.warn("Validate send message request failed", e);
            return ALResponse.error(e.getErrCode(), e.getMessage());
        }

        LinkMessageTemplate template = LinkMessageTemplate.LinkMessageTemplateBuilder.linkMessageTemplate()
                .image(request.getImage())
                .link(request.getLink())
                .receiverLink(request.getReceiverLink())
                .content(request.getContent())
                .prompt(request.getPrompt())
                .promptIcon(request.getPromptIcon()).build();

        Map<String, Object> content = CommonUtil.objectToMap(template);

        if (MapUtils.isEmpty(content)) {
            LOGGER.error("Convert template errors");
            return ALResponse.ERR;
        }

        if (request.isEnableOfflinePush()) {
            imService.sendLinkMessageWithOfflinePush(request.getFromUid(), request.getToUid(),
                    content, request.getOfflinePushTitle(), request.getOfflinePushContent());
        } else {
            imService.sendLinkMessage(request.getFromUid(), request.getToUid(), content);
        }

        return ALResponse.SUCCESS;
    }

    @Override
    public ALResponse<CreateGroupChatResp> createMerchantGroupChat(CreateGroupChatReq request) {
        LOGGER.info("Create merchant group chat request -> {}", request);
        SearchUserHit ownerHit = esService.userDetail(request.getOwner());
        if (Objects.isNull(ownerHit)) {
            LOGGER.info("uid {} not found in ES", request.getOwner());
            return ALResponse.error(ErrorCode.USER_NOT_FOUND);
        }

        // 判断用户是否开户
        if (!Objects.equals(FieldConstants.HAS_CA, ownerHit.getHasEcif())) {
            // 未开户用户不允许创建新群
            LOGGER.info("uid {} not open account yet", request.getOwner());
            return ALResponse.error(ErrorCode.USER_NOT_OPEN_ACCOUNT);
        }

        // 调用创建群组的RPC接口
        String groupId = IdFactory.generateId();

        AddPublicGroup groupCreateRequest = new AddPublicGroup();
        groupCreateRequest.setId(groupId);
        groupCreateRequest.setName(request.getName());
        groupCreateRequest.setIntroduction(request.getIntroduction());
        groupCreateRequest.setScore(request.getSquareDisabled() ? 0 : null);

        GroupMemberProfile owner = new GroupMemberProfile();
        owner.setUid(request.getOwner());
        owner.setNickName(ownerHit.getNickName());

        groupCreateRequest.setOwner(owner);
        if (enableGroupMerchantTopic) {
            if (StringUtils.isBlank(groupMerchantTopic)) {
                return ALResponse.error(ErrorCode.GROUP_CREATE_ERROR, "Group merchant topic config not found");
            }
            groupCreateRequest.setTopic(groupMerchantTopic);
        }

        ALResponse<Void> createResponse = imGroupService.createPublicGroup(groupCreateRequest);

        if (createResponse.resultIsSuccess()) {
            CreateGroupChatResp resp = new CreateGroupChatResp();
            resp.setGroupId(groupId);

            // 上报用户建群事件MQ
            groupChatCreatedEventSender.sendGroupCreateUserTag(ownerHit.getUid());
            return ALResponse.success(resp);
        } else {
            return ALResponse.error(createResponse.getCode());
        }
    }

    @Override
    public ALResponse<Void> sendMessageBox(MessageBoxRequest request) {
        if (sendToBoxViaServiceMessage) {
            ServiceMessageRequest serviceMessageRequest = new ServiceMessageRequest();
            serviceMessageRequest.setSubject(ServiceMessageSubjectEnum.Pesan.getType());
            serviceMessageRequest.setToUid(request.getToUid());
            serviceMessageRequest.setMsg(request.getMsg());
            serviceMessageRequest.setOfflinePushTitle(request.getOfflinePushTitle());
            serviceMessageRequest.setOfflinePushContent(request.getOfflinePushContent());
            ALResponse<ServiceMessageResponse> response = sendServiceMessage(serviceMessageRequest);
            ALResponse finalResp = new ALResponse();
            BeanUtils.copyProperties(response, finalResp);
            return finalResp;
        }

        Long toUid = request.getToUid();
        TemplateMessage msg = request.getMsg();

        // 参数校验
        if (null == toUid) {
            LOGGER.error("toUid is null");
            return ALResponse.error(com.bnc.neith.basic.exception.ErrorCode.MISSING_PARAM);
        }

        if (null == msg) {
            LOGGER.error("toUid is null");
            return ALResponse.error(com.bnc.neith.basic.exception.ErrorCode.MISSING_PARAM);
        }

        if (StringUtils.isBlank(msg.getAppIcon())) {
            LOGGER.error("appIcon or appName is null");
            return ALResponse.error(com.bnc.neith.basic.exception.ErrorCode.MISSING_PARAM);
        }

        if (null == msg.getEn() || StringUtils.isBlank(msg.getEn().getTitle()) || null == msg.getIn() || StringUtils.isBlank(msg.getIn().getTitle())) {
            LOGGER.error("custom info is null");
            return ALResponse.error(com.bnc.neith.basic.exception.ErrorCode.MISSING_PARAM);
        }

        if (null != msg.getEn() && null != msg.getEn().getButtons() && msg.getEn().getButtons().size() > 0) {
            boolean isItemDefect = msg.getEn().getButtons().stream().anyMatch(item -> StringUtils.isBlank(item.getText()) || StringUtils.isBlank(item.getLink()));
            if (isItemDefect) {
                LOGGER.error("item info is defect");
                return ALResponse.error(com.bnc.neith.basic.exception.ErrorCode.MISSING_PARAM);
            }

        }

        if (null != msg.getIn() && null != msg.getIn().getButtons() && msg.getIn().getButtons().size() > 0) {
            boolean isItemDefect = msg.getIn().getButtons().stream().anyMatch(item -> StringUtils.isBlank(item.getText()) || StringUtils.isBlank(item.getLink()));
            if (isItemDefect) {
                LOGGER.error("item info is defect");
                return ALResponse.error(com.bnc.neith.basic.exception.ErrorCode.MISSING_PARAM);
            }

        }

        setMessagePrompt(msg);

        // 封装消息对象
        MessageSource<TemplateMessage> messageSource = new MessageSource<>();
        messageSource.setFrom(messageBoxUid);
        messageSource.setTo(String.valueOf(toUid));
        messageSource.setStore(true);
        messageSource.setMessageType(MessageTypeEnum.TEMPLATE_MESSAGE.getValue());
        messageSource.setConversationType(ConversationTypeEnum.CUSTOM.getValue());
        messageSource.setBncType(BncConversationType.MESSAGE_BOX.getValue());
        messageSource.setPayload(msg);

        if (StringUtils.isNotBlank(request.getOfflinePushTitle()) && StringUtils.isNotBlank(request.getOfflinePushContent())) {
            MessageSource.Push push = new MessageSource.Push();
            push.setTitle(request.getOfflinePushTitle());
            push.setDesc(request.getOfflinePushContent());
            messageSource.setPush(push);
        }

        messagePipeSender.sendMessage(messageSource);

        return ALResponse.SUCCESS;
    }

    @Override
    public ALResponse<ServiceMessageResponse> sendServiceMessage(ServiceMessageRequest request) {
        if (sendServiceMessageDisabled) {
            return ALResponse.SUCCESS;
        }

        //1.params validate
        try {
            validateServiceMessageRequest(request);
        } catch (BybException e) {
            LOGGER.error("validate service message request error: ", e);
            return ALResponse.error(e.getErrCode(), e.getMessage());
        }

        //2.choose subject
        Long fromSubjectUid = builtInAccounts.selectServiceMessageSubjectAccount(request.getSubject());
        //3.填充默认消息参数
        overrideDefaultServiceMessageParams(request.getMsg());
        //4.send message
        //封装消息对象
        MessageSource<TemplateMessage> messageSource = new MessageSource<>();
        messageSource.setMessageId(LivechatMessageUtils.genMessageId());
        messageSource.setFrom(fromSubjectUid);
        messageSource.setTo(String.valueOf(request.getToUid()));
        messageSource.setStore(true);
        messageSource.setMessageType(MessageTypeEnum.TEMPLATE_MESSAGE.getValue());
        messageSource.setConversationType(ConversationTypeEnum.CUSTOM.getValue());
        messageSource.setBncType(BncConversationType.MESSAGE_BOX.getValue());
        messageSource.setPayload(request.getMsg());

        if (StringUtils.isNotBlank(request.getOfflinePushTitle()) && StringUtils.isNotBlank(request.getOfflinePushContent())) {
            MessageSource.Push push = new MessageSource.Push();
            push.setTitle(request.getOfflinePushTitle());
            push.setDesc(request.getOfflinePushContent());
            messageSource.setPush(push);
        }

        messagePipeSender.sendMessage(messageSource);

        ServiceMessageResponse response = new ServiceMessageResponse();
        response.setMessageId(messageSource.getMessageId());

        return ALResponse.success(response);
    }

    private void validateServiceMessageRequest(ServiceMessageRequest request) throws BybException {
        ValidatorFactory factory = buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();
        Set<ConstraintViolation<ServiceMessageRequest>> violations = validator.validate(request);

        ConstraintViolation violation = CollectionUtils.emptyIfNull(violations).stream().findFirst().orElse(null);

        if (Objects.nonNull(violation)) {
            String message = violation.getPropertyPath().toString() + " " + violation.getMessage();
            throw BybException.getBybException(ErrorCode.INVALID_PARAMS, message);
        }

        if (Objects.isNull(ServiceMessageSubjectEnum.findByType(request.getSubject()))) {
            throw BybException.getBybException(ErrorCode.INVALID_PARAMS, "Invalid subject");
        }
    }

    private void overrideDefaultServiceMessageParams(TemplateMessage msg) {
        msg.setSendTime(Instant.now().toEpochMilli());

        if (StringUtils.isBlank(msg.getEn().getPrompt())) {
            msg.getEn().setPrompt(msg.getEn().getTitle());
        }
        if (StringUtils.isBlank(msg.getIn().getPrompt())) {
            msg.getIn().setPrompt(msg.getIn().getTitle());
        }

        setMessagePrompt(msg);
    }

    /**
     * @description: 设置消息透出内容
     * @author: zouxy@akulaku.com
     * @date: 2022/7/26
     */
    private void setMessagePrompt(TemplateMessage msg) {
        Optional.ofNullable(msg.getEn()).ifPresent(x -> x.setPrompt(x.getAppName() + ":" + x.getPrompt()));
        Optional.ofNullable(msg.getIn()).ifPresent(x -> x.setPrompt(x.getAppName() + ":" + x.getPrompt()));
    }

    private void sendNotificationAfterInviteeOpenedAccount(Long inviter, Long invitee, String languageId) {
        String content = LanguageIdEnum.isEn(languageId) ? messageConfig.invitingOpenAccountEn : messageConfig.invitingOpenAccountIn;

        CompletableFuture<Void> sendToInvitee = CompletableFuture.runAsync(() ->
                        imService.sendSystemTextMessageWithOfflinePush(inviter, invitee, languageId, content),
                TaskThreadPoolFactory.getInstance().getThreadPoolExecutor());

        CompletableFuture<Void> sendToInvitor = CompletableFuture.runAsync(() ->
                        imService.sendSystemTextMessageWithOfflinePush(invitee, inviter, languageId, content),
                TaskThreadPoolFactory.getInstance().getThreadPoolExecutor());

        try {
            CompletableFuture.allOf(sendToInvitee, sendToInvitor).get();
        } catch (Throwable t) {
            LOGGER.error("sendNotificationAfterInviteeOpenedAccount execution errors", t);
        }
    }
}
