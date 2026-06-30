package com.bnc.livechat.api.constant;

public interface ImErrorCode {
    //对方账户已经被解除封锁了
    String ACCOUNT_UNBLOCKED = "30001";

    //请求超频
    String REQUEST_LIMIT_EXCEEDED = "22006";

    //新群主已经退群
    String NEW_GROUP_OWNER_LEFT = "10004";

    //旧群主退群失败
    String PREVIOUS_OWNER_FAILED_TO_LEAVE_THE_GROUP = "20210210000407";

    //用户非群成员
    String USER_IS_NOT_GROUP_MEMBER = "20210210000406";

    //无效的im账号
    String INVALID_IM_ACCOUNT = "130005";

    //群聊不存在
    String GROUP_NOT_FOUND = "10010";
}
