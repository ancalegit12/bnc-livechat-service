package com.bnc.livechat.server.mapper;

import com.bnc.livechat.server.entity.UserProfile;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface UserMapper {

    @Deprecated
    UserProfile getUserProfileByUid(@Param("uid") Long uid);

    @Deprecated
    UserProfile getUserProfileByPhoneNumber(@Param("phoneNumber") String phoneNumber);

    void updateAvatarByUid(@Param("uid") Long uid, @Param("avatar") String avatar);

    @Deprecated
    List<UserProfile> getUserProfileByUidList(@Param("list") List<Long> uidList);

    @Deprecated
    List<Long> getUsersWithoutAccount(@Param("offset") Long offset, @Param("size") Integer size);

    List<UserProfile> getUserProfilesByPhoneNumber(@Param("list") List<String> phoneNumberList);
}
