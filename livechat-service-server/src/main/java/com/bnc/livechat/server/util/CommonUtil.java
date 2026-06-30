package com.bnc.livechat.server.util;

import com.akulaku.chat.service.api.util.AccountUtil;
import com.bnc.livechat.api.dto.FriendDetailsResp;
import com.bnc.livechat.api.eum.FriendBlockStatusEnum;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.cache.Cache;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.bnc.livechat.api.constant.FieldConstants.FRIEND_BLOCK_STATUS_MAP;
import static com.bnc.livechat.api.constant.FieldConstants.UN_PRESENT_FLAG;
import static com.bnc.transaction.api.constant.FieldConstants.SECRITY;


/**
 * 通用工具方法类
 *
 * @author lixg
 */
public final class CommonUtil {

    private static final String ASTERISK = "*";

    private static final String DOUBLE_ASTERISK = "**";

    private static final char[] hexCode = "0123456789abcdef".toCharArray();

    private static final String HTML_PATTERN = "<(\"[^\"]*\"|'[^']*'|[^'\">])*>";

    /**
     * 去掉手机号前缀：+62、62或者0开头
     *
     * @param phoneNumber
     * @return
     */
    public static String removeMobilePrefix(String phoneNumber) {
        if (StringUtils.isEmpty(phoneNumber)) {
            return StringUtils.EMPTY;
        }
        return phoneNumber.replaceAll("^(\\+62|62|0)", StringUtils.EMPTY);
    }

    /**
     * 账户名掩码，每个单词都需要处理：
     * 1、小于或等于3位显示首位
     * 2、4位展示首2位
     * 3、5位或者超过5位展示首2位和末尾1位
     *
     * @param accountName
     * @return
     */
    public static String maskAccountName(String accountName) {
        if (StringUtils.isBlank(accountName)) {
            return StringUtils.EMPTY;
        }

        return Arrays.stream(accountName.split(StringUtils.SPACE)).map(word -> {
            int length = word.length();
            if (length <= 1) {
                return word;
            }
            if (length <= 3) {
                return StringUtils.overlay(word, DOUBLE_ASTERISK, 1, length);
            }
            if (length <= 4) {
                return StringUtils.overlay(word, DOUBLE_ASTERISK, 2, length);
            }

            StringBuilder asteriskStr = new StringBuilder();
            for (int index = 0; index < length - 3; index++) {
                asteriskStr.append(ASTERISK);
            }
            return StringUtils.overlay(word, asteriskStr.toString(), 2, length - 1);
        }).collect(Collectors.joining(StringUtils.SPACE));
    }

    /**
     * 手机号 掩码处理
     */
    public static String maskMobile(String mobile) {
        return StringUtils.overlay(mobile, SECRITY, 3, mobile.length() - 2);
    }

    public static <T> Predicate<T> distinctByKey(Function<? super T, ?> keyExtractor) {
        Map<Object, Boolean> seen = new ConcurrentHashMap<>();
        return t -> seen.putIfAbsent(keyExtractor.apply(t), Boolean.TRUE) == null;
    }

    public static <K, V> V getCacheOrDefault(Cache<K, V> cache, K key, Supplier<V> supplier) {
        V value = cache.getIfPresent(key);

        if (Objects.isNull(value)) {
            value = supplier.get();
            cache.put(key, value);
        }

        return value;
    }

    public static Map<String, Object> objectToMap(Object obj) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.convertValue(obj, Map.class);
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyMap();
        }
    }

    public static String fulfillLinkParams(String link, Map<String, String> paramsToFulfill) {
        return paramsToFulfill.keySet().stream()
                .map(toReplace -> (Function<String, String>) s -> s.replaceAll(toReplace, paramsToFulfill.get(toReplace)))
                .reduce(Function.identity(), Function::andThen)
                .apply(link);
    }

    public static Long accountToUid(String account) {
        if (StringUtils.isBlank(account)) {
            return null;
        }
        try {
            return AccountUtil.getIdByAccount(account);
        } catch (Exception e) {
            return null;
        }
    }

    public static String uidToAccount(Long uid, Boolean accountForUser) {
        if (Objects.isNull(uid)) {
            return null;
        }
        try {
            return accountForUser ? AccountUtil.getUserAccount(uid) : AccountUtil.getSubjectAccount(uid);
        } catch (Exception e) {
            return null;
        }
    }

    public static List<Long> accountsToUid(List<String> accounts) {
        return accounts.stream()
                .map(CommonUtil::accountToUid)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }




    /**
     * 生成MD5摘要串
     *
     * @param param
     * @return
     * @throws Exception
     */
    public static String generateMD5(String param) throws Exception {
        try {
            MessageDigest algorithm = MessageDigest.getInstance("MD5");
            algorithm.reset();
            algorithm.update(param.getBytes());
            byte[] messageDigest = algorithm.digest();
            return toHexString(messageDigest);
        } catch (Exception e) {
            throw e;
        }
    }

    public static String toHexString(byte[] data) {
        if (data == null) {
            return null;
        }
        StringBuilder r = new StringBuilder(data.length * 2);
        for (byte b : data) {
            r.append(hexCode[(b >> 4) & 0xF]);
            r.append(hexCode[(b & 0xF)]);
        }
        return r.toString();
    }

    /**
     * 匹配封锁状态
     */
    public static FriendBlockStatusEnum getBlockStatus(FriendDetailsResp friendDetailsResp, FriendDetailsResp reversedFriendDetailsResp) {
        Optional<FriendDetailsResp> friendDetails = Optional.ofNullable(friendDetailsResp);
        Optional<FriendDetailsResp> reversedFriendDetails = Optional.ofNullable(reversedFriendDetailsResp);
        String key = friendDetails.map(x -> String.valueOf(x.getBlockStatus())).orElse(UN_PRESENT_FLAG);
        String reversedKey = reversedFriendDetails.map(x -> String.valueOf(x.getBlockStatus())).orElse(UN_PRESENT_FLAG);
        return FRIEND_BLOCK_STATUS_MAP.get(key + reversedKey);
    }

    /**
     * 按字节数截取字符串，输入字符串的编码必须为UTF-8
     */
    public static String chunkStringByByteLength(String input, int byteLength) {
        byte[] originArray = input.getBytes(StandardCharsets.UTF_8);

        if (originArray.length <= byteLength) {
            return input;
        }

        byte[] desArray = new byte[byteLength];
        System.arraycopy(originArray, 0, desArray, 0, byteLength);
        String output = new String(desArray, StandardCharsets.UTF_8);

        if (input.substring(0, output.length()).getBytes(StandardCharsets.UTF_8).length > byteLength) {
            output = input.substring(0, output.length() - 1);
        }

        return output;
    }

    public static String numberFormatToK(Long number){
        BigDecimal kDig;
        if (number >= 10000L){
            float k = number / 1000f;
            kDig = new BigDecimal(String.valueOf(k)).setScale(0, BigDecimal.ROUND_UP);
        }
        else {
            return String.valueOf(number);
        }

        if (kDig.longValue() > 100L){
            return "100K+";
        }else {
            return kDig.toString() + "K";
        }
    }


    /**
     * @description: 昵称含有[和]需要转义
     */
    public static String escapeNickname(String nickname) {
        return nickname.replaceAll("\\[", Matcher.quoteReplacement("$[")).replaceAll("\\]", Matcher.quoteReplacement("$]"));
    }

    public static String removeBrackets(String text) {
        return text.replaceAll("\\[", "").replaceAll("\\]", "");
    }

    public static String numberFormatToK(long number, String languageId) {
        String numberStr = numberFormatToK(number);
        String wordsEnFormat = "Read %s times";
        String wordsInFormat = "Dibaca %s kali";

        if ("en".equals(languageId)){
            return String.format(wordsEnFormat, numberStr);
        }else {
            return String.format(wordsInFormat, numberStr.replace("K", "rb"));
        }
    }


    /**
     * @param: groupFactor >= 实际分组大小
     * @description: list分组
     * @author: zouxy@akulaku.com
     * @date: 2021/6/8
     */
    public static <T> List<List<T>> group(int groupFactor, List<T> listToGroup) {
        if (CollectionUtils.isEmpty(listToGroup)) {
            return Collections.emptyList();
        }

        //分组大小
        int groupSize = (listToGroup.size() + groupFactor - 1) / groupFactor;

        return Lists.partition(listToGroup, groupSize);
    }


    public static boolean hasHTMLTags(String text) {
        try {
            Matcher matcher = Pattern.compile(HTML_PATTERN).matcher(text);
            return matcher.find();
        } catch (Exception e) {
            return false;
        }
    }

    public static void main(String[] args) {
        String format = numberFormatToK(9999L, "in");
        System.out.println(format);
    }
}
