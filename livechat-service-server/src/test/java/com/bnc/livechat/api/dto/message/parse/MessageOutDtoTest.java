package com.bnc.livechat.api.dto.message.parse;

import com.bnc.neith.basic.utils.JsonUtil;

import java.util.List;

public class MessageOutDtoTest {

    public static void main(String[] args) {
        String str = "[{\"msgContent\":{\"text\":\"{\\\"cext\\\":null,\\\"content\\\":{\\\"text\\\":\\\"3\\\"},\\\"conversationType\\\":3,\\\"faceUrl\\\":\\\"https://test-profile-img.bankneo.co.id/default/cZ_8VhV5vf17ZvvlnYcyKR6gsiJ3JOl7FIkpP_SkmLk.jpg\\\",\\\"groupId\\\":\\\"8b5a26c283864fa3a189465f8d8f8291\\\",\\\"groupMessageInfo\\\":null,\\\"nickName\\\":\\\"BC*****V\\\",\\\"sendTime\\\":1669882269931,\\\"toUserId\\\":0,\\\"type\\\":100,\\\"userId\\\":1010063337}\"},\"msgType\":\"TIMTextElem\"}]";
//        MessageOutDto messageOutDto = JsonUtil.fromJson(str, MessageOutDto.class);
//        System.out.println(messageOutDto.getMsgContent().getText().getConversationType());
//        System.out.println(messageOutDto.getMsgContent().getText().getType());

        List<MessageOutDto> messageOutDtos = JsonUtil.fromJsonArray(str, MessageOutDto.class);
        if (messageOutDtos.size() > 0) {
            MessageOutDto messageOutDto = messageOutDtos.get(0);

            System.out.println(messageOutDto.getMsgContent().getText().getConversationType());
            System.out.println(messageOutDto.getMsgContent().getText().getType());
        }
    }
}
