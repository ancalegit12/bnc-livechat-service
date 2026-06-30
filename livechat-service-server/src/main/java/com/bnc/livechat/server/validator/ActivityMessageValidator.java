package com.bnc.livechat.server.validator;

import com.bnc.livechat.api.dto.open.ActivityMessageRequest;
import com.bnc.neith.basic.exception.BybException;
import com.bnc.neith.basic.exception.ErrorCode;
import org.apache.commons.lang3.StringUtils;

public class ActivityMessageValidator {

    protected static void validate(ActivityMessageRequest request) throws BybException {

        if (StringUtils.isBlank(request.getImage())){
            throw BybException.getBybException(ErrorCode.MISSING_PARAM, "Missing image");
        }

        if (StringUtils.isBlank(request.getLink())){
            throw BybException.getBybException(ErrorCode.MISSING_PARAM, "Missing link");
        }
    }
}
