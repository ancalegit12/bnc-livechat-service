package com.bnc.livechat.api.exception;

/**
 * @description: livechat 相关错误码 7开头
 * @return:
 * @author: zouxy@akulaku.com
 * @date: 2021/7/19
 */
public interface ErrorCode {


    String INVALID_PARAMS = "7001";

    /**
     * 上传文件失败
     */
    String UPLOAD_FAILED = "7003";

    /**
     * 手机号非BNC用户
     */
    String PHONE_EXISTS = "7004";

    /**
     * 好友已经存在
     */
    String FRIENDS_EXISTS = "7005";

    /**
     * 好友超过上限
     */
    String FRIENDS_EXCEED_LIMIT = "7011";

    /**
     * 好友不能为自己
     */
    String FRIENDS_CANNOT_SELF = "7013";

    /**
     * 好友不存在
     */
    String FRIENDS_NOT_EXISTS = "7008";

    /**
     * 用户未注册
     */
    String USER_NOT_FOUND = "7006";

    /**
     * 获取好友资料失败
     */
    String QUERY_FRIEND_DETAILS_FAIL = "7007";


    /**
     * 封锁好友失败
     */
    String BLOCK_FAILED = "7009";

    /**
     * 解除封锁好友失败
     */
    String UNBLOCK_FAILED = "7010";


    /**
     * 更新头像失败
     */
    String UPDATE_AVATAR_FAILED = "7012";

    /**
     * 公众号不存在
     */
    String OFFICIAL_ACCOUNT_NOT_EXISTS = "7014";

    /**
     * 订阅公众号失败
     */
    String SUBSCRIBE_OFFICIAL_ACCOUNT_FAILED = "7015";


    /**
     * 取消订阅公众号失败
     */
    String UNSUBSCRIBE_OFFICIAL_ACCOUNT_FAILED = "7016";


    /**
     * 发布公众号推文失败
     */
    String OFFICIAL_ACCOUNT_POST_ERROR = "7017";


    /**
     * 全量推送加锁失败
     */
    String FULL_PUSH_TRY_LOCK_FAILED = "7018";

    /**
     * 该账号已存在
     */
    String USER_ACCOUNT_EXISTS = "7019";


    /**
     * 发送消息失败
     */
    String SEND_MSG_FAILED = "7020";

    /**
     * 当前版本不支持
     */
    String CURRENT_VERSION_UNSUPPORTED = "7021";

    /**
     * 昵称不能是纯数字
     */
    String NICKNAME_MUST_NOT_INCLUDE_NUMBERS = "7022";


    /**
     * 加载聊天窗失败
     */
    String LOAD_DIALOG_WINDOW_FAILURE = "7023";

    /**
     * 昵称包含敏感词
     */
    String NICKNAME_CONTAINS_INVALID_WORDS = "7024";
    /**
     * 用户未开户
     */
    String USER_NOT_OPEN_ACCOUNT = "7025";

    /**
     * 操作太频繁
     */
    String OPERATION_TOO_FREQUENT = "7026";


    /**
     * 存在情侣关系
     */
    String FAILED_TO_LOVER_EXIST = "7027";


    /**
     * 群名称长度超过限制
     */
    String GROUP_NAME_LENGTH_EXCEED = "8002";

    /**
     * 群组成员超过200人
     */
    String GROUP_MEMBER_EXCEED_LIMIT = "8003";

    /**
     * 重复的群组
     */
    String GROUP_DUPLICATE_ERROR = "8004";
    /**
     * 创建群组失败
     */
    String GROUP_CREATE_ERROR = "8005";

    /**
     * 获取群组数据失败
     */
    String FAILED_TO_FETCH_GROUP_INFO = "8006";

    /**
     * 添加群成员失败
     */
    String FAILED_TO_ADD_GROUP_MEMBERS = "8007";
    /**
     * 移除群成员失败
     */
    String FAILED_TO_REMOVE_GROUP_MEMBERS = "8008";

    /**
     * 退出群组失败
     */
    String FAILED_TO_LEAVE_THE_GROUP = "8009";

    /**
     * 解散群组失败
     */
    String FAILED_TO_DELETE_THE_GROUP = "8010";
    /**
     * 非群主越权操作
     */
    String GROUP_OWNER_EXCEED_AUTHORITY = "8011";

    /**
     * 获取群成员信息失败
     */
    String FAILED_TO_FETCH_MEMBER_PROFILE = "8012";

    /**
     * 用户不是群成员
     */
    String USER_IS_NOT_MEMBER = "8013";
    /**
     * 用户不是群主
     */
    String USER_IS_NOT_OWNER = "8014";

    /**
     * 更新群名称失败
     */
    String FAILED_TO_UPDATE_GROUP_NAME = "8029";

    /**
     * 当前版本不支持，需要APP升级版本
     */
    String UPDATE_APP_VERSION = "8030";

    /**
     * 请求群成员手机号超出限制
     */
    String GROUP_MEMBER_PHONE_REQUEST_EXCEED = "8031";
    /**
     * 用户未开户，不允许修改群名
     */
    String USER_MODIFY_GROUP_NAME_ERROR = "8032";

    /**
     * 群聊分享失效
     */
    String GROUP_SHARE_EXPIRED = "8033";

    /**
     * 创建群快照失败
     */
    String FAILED_TO_CREATE_GROUP_SNAPSHOT = "8034";


    /**
     * 更新群聊信息失败
     */
    String FAILED_TO_MODIFY_GROUP_INFO = "8035";

    /**
     * 加入群聊失败
     */
    String FAILED_TO_JOIN_GROUP_MEMBERS = "8036";

    /**
     * 群简介超出限制
     */
    String GROUP_INTRODUCTION_LENGTH_EXCEEDED = "8037";

    /**
     * 群聊不存在
     */
    String GROUP_NOT_FOUND = "8038";

    /**
     * 非法访问群聊
     */
    String ILLEGAL_GROUP_ACCESS = "8403";
}
