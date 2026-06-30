package com.bnc.livechat.server.annotation;

import com.bnc.livechat.api.eum.GroupMemberRoleEnum;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static com.bnc.livechat.api.exception.ErrorCode.ILLEGAL_GROUP_ACCESS;

/**
 * @description: 群组访问控制注解
 * @author: zouxy@akulaku.com
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface GroupAccessControl {
    /**
     * @description: 权限要求
     */
    GroupMemberRoleEnum role() default GroupMemberRoleEnum.MEMBER;

    /**
     * @description: 非法访问错误码
     */
    String errorCode() default ILLEGAL_GROUP_ACCESS;

    boolean asyncFlag() default false;
}
