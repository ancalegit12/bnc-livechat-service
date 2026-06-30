package com.bnc.livechat.server.validator;

import com.bnc.livechat.api.dto.open.ActivityMessageRequest;
import com.bnc.livechat.api.dto.open.LinkMessageRequest;
import com.bnc.livechat.api.dto.open.MessageRequest;
import com.bnc.neith.basic.exception.BybException;
import com.bnc.neith.basic.exception.ErrorCode;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

/**
 * @description: 校验消息
 * @date: 2021/9/23
 */
public class MessageValidator {

    public static <T extends MessageRequest> void validate(T request) throws BybException {
        validateBaseParams(request);
        validateByMessageType(request);
    }

    private static void validateBaseParams(MessageRequest request) throws BybException {
        if (Objects.isNull(request)) {
            throw BybException.getBybException(ErrorCode.MISSING_PARAM, "Missing params");
        }

        if (Objects.isNull(request.getFromUid()) || Objects.isNull(request.getToUid())) {
            throw BybException.getBybException(ErrorCode.MISSING_PARAM, "Missing fromUid or toUid");
        }

        if (Objects.equals(request.getFromUid(), request.getToUid())) {
            throw BybException.getBybException(com.bnc.livechat.api.exception.ErrorCode.INVALID_PARAMS,
                    "fromUid and toUid cannot be the same");
        }

        if (StringUtils.isBlank(request.getPrompt())) {
            throw BybException.getBybException(ErrorCode.MISSING_PARAM, "Missing message prompt");
        }

        if (request.isEnableOfflinePush()) {
            if (StringUtils.isBlank(request.getOfflinePushTitle())) {
                throw BybException.getBybException(ErrorCode.MISSING_PARAM,
                        "Missing offline push title while offline push is enabled");
            }

            if (StringUtils.isBlank(request.getOfflinePushContent())) {
                throw BybException.getBybException(ErrorCode.MISSING_PARAM,
                        "Missing offline push content while offline push is enabled");
            }
        }
    }

    private static <T extends MessageRequest> void validateByMessageType(T request) throws BybException {
        if (request instanceof ActivityMessageRequest) {
            ActivityMessageValidator.validate((ActivityMessageRequest) request);
        }else if (request instanceof LinkMessageRequest ){
            LinkMessageValidator.validate((LinkMessageRequest) request);
        }
        else {
            throw BybException.getBybException(com.bnc.livechat.api.exception.ErrorCode.INVALID_PARAMS,
                    "Invalid message type");
        }
    }

}
