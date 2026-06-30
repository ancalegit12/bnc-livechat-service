package com.bnc.livechat.server.aop;

import com.akulaku.platform.components.base.util.domain.ALResponse;
import com.bnc.livechat.api.dto.group.GroupMemberRoleResp;
import com.bnc.livechat.api.dto.group.basic.GroupBaseRequest;
import com.bnc.livechat.api.eum.GroupMemberRoleEnum;
import com.bnc.livechat.api.service.ImGroupService;
import com.bnc.livechat.server.annotation.GroupAccessControl;
import com.bnc.livechat.server.common.ThreadPoolFactory;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import static com.bnc.livechat.api.exception.ErrorCode.ILLEGAL_GROUP_ACCESS;

/**
 * @description: 群组访问权限校验
 * @author: zouxy@akulaku.com
 */
@Aspect
@Component
public class GroupAccessAspect {

    @Resource
    private ImGroupService imGroupService;

    private static final Logger LOGGER = LoggerFactory.getLogger(GroupAccessAspect.class);

    @Around("@annotation(com.bnc.livechat.server.annotation.GroupAccessControl)")
    public ALResponse<?> accessControl(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        GroupAccessControl accessControlRequire = method.getAnnotation(GroupAccessControl.class);

        GroupBaseRequest request = extractRequest(joinPoint.getArgs());
        //request为空，可能是用错了注解，继续执行方法
        if (Objects.isNull(request)) {
            LOGGER.warn("Missing necessary params,skip invoke checking -> {}", method.getName());
            return (ALResponse<?>) joinPoint.proceed(joinPoint.getArgs());
        }

        //request参数不全禁止访问
        if (missingParams(request)) {
            LOGGER.warn("Group access denied,request {} method {}", request, method.getName());
            return accessDeny(accessControlRequire.errorCode());
        }


        return groupAccessCheck(request, accessControlRequire, joinPoint);
    }

    private boolean missingParams(GroupBaseRequest request) {
        return Objects.nonNull(request) && (StringUtils.isBlank(request.getGroupId()) || Objects.isNull(request.getOperator()));
    }

    /**
     * @description: 提取方法参数
     */
    private GroupBaseRequest extractRequest(Object[] args) {
        return Arrays.stream(args)
                .filter(arg -> Objects.nonNull(arg) && arg instanceof GroupBaseRequest)
                .map(arg -> (GroupBaseRequest) arg)
                .findAny().orElse(null);
    }


    private ALResponse<?> accessDeny(String errorCode) {
        return ALResponse.error(StringUtils.isBlank(errorCode) ? ILLEGAL_GROUP_ACCESS : errorCode);
    }

    private ALResponse<?> groupAccessCheck(GroupBaseRequest request, GroupAccessControl accessControlRequire, ProceedingJoinPoint joinPoint) throws Throwable {
        if (!accessControlRequire.asyncFlag()) {
            if (isIllegalAccess(request, accessControlRequire.role())) {
                LOGGER.warn("Group access denied,request {} method {}", request, ((MethodSignature) joinPoint.getSignature()).getMethod());
                return accessDeny(accessControlRequire.errorCode());
            }

            return (ALResponse<?>) joinPoint.proceed(joinPoint.getArgs());
        } else {
            CompletableFuture<ALResponse<?>> proceedFuture = CompletableFuture.supplyAsync(() -> {
                try {
                    return (ALResponse<?>) joinPoint.proceed(joinPoint.getArgs());
                } catch (Throwable e) {
                    throw new RuntimeException(e);
                }
            }, ThreadPoolFactory.getInstance().getThreadPoolExecutor());
            CompletableFuture<Boolean> isIllegalAccessFuture = CompletableFuture.supplyAsync(() -> isIllegalAccess(request, accessControlRequire.role()), ThreadPoolFactory.getInstance().getThreadPoolExecutor());
            CompletableFuture<Void> combinedFutures = CompletableFuture.allOf(proceedFuture, isIllegalAccessFuture);

            try {
                combinedFutures.get(3000, TimeUnit.MILLISECONDS);
                return isIllegalAccessFuture.get() ? accessDeny(accessControlRequire.errorCode()) : proceedFuture.get();
            } catch (Throwable t) {
                return accessDeny(accessControlRequire.errorCode());
            }
        }
    }

    private boolean isIllegalAccess(GroupBaseRequest request, GroupMemberRoleEnum requireRole) {
        try {
            ALResponse<GroupMemberRoleResp> response = imGroupService.queryGroupMemberRoles(request.getGroupId(), Collections.singletonList(request.getOperator()));
            if (Objects.isNull(response) || Objects.isNull(response.getData())) {
                return false;
            }

            String currentRole = CollectionUtils.emptyIfNull(response.getData().getMemberRoles())
                    .stream().filter(x -> Objects.equals(x.getUid(), request.getOperator()))
                    .findFirst().map(GroupMemberRoleResp.MemberRole::getRole)
                    .orElse(GroupMemberRoleEnum.NOTMEMBER.getValue());

            if (requireRole.getValue().equals(currentRole) || isOwnerOrAdmin(requireRole.getValue(), currentRole)) {
                return false;
            } else {
                LOGGER.warn("Illegal group request from {},require {} current {}", request, requireRole.getValue(), currentRole);
                return true;
            }
        } catch (Throwable t) {
            LOGGER.error("Group access check errors {}", request, t);
            return false;
        }
    }

    private boolean isOwnerOrAdmin(String requireRole, String currentRole) {
        if (GroupMemberRoleEnum.OWNER.getValue().equals(currentRole) && GroupMemberRoleEnum.MEMBER.getValue().equals(requireRole)) {
            return true;
        } else {
            return GroupMemberRoleEnum.ADMIN.getValue().equals(currentRole) && GroupMemberRoleEnum.MEMBER.getValue().equals(requireRole);
        }
    }


}
