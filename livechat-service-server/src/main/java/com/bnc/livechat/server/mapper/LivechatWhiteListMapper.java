package com.bnc.livechat.server.mapper;


import org.apache.ibatis.annotations.Param;

public interface LivechatWhiteListMapper {

    Long uidExists(@Param("uid") Long uid, @Param("bizType") Byte bizType);
}
