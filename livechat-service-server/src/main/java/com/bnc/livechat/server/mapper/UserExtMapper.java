package com.bnc.livechat.server.mapper;

import com.bnc.livechat.server.entity.UserExt;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface UserExtMapper {

    UserExt getUserExtByUid(@Param("uid") Long uid);

    UserExt getUserExtByAccount(@Param("userAccount") String userAccount);

    Integer countUserExtByUserAccount(@Param("userAccount") String userAccount);

    Integer countUserExtByShortNickName(@Param("shortNickName") String shortNickName);

    void updateAccountAndNameByUid(UserExt userProfile);

    List<UserExt> getUserExtByUidList(@Param("list") List<Long> uidList);

    List<UserExt> wildcardUser(@Param("userAccount") String userAccount);

    List<UserExt> getUserExtByAccounts(@Param("list")List<String> userAccounts);
}
