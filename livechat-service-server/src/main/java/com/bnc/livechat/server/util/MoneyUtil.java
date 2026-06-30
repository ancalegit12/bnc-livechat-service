package com.bnc.livechat.server.util;


import java.math.BigDecimal;
import java.text.DecimalFormat;


/**
 * @decription 金额格式化
 * @data 2020/5/13
 **/
public class MoneyUtil {

    /**
     * @description 金额转换为String 含有两位小数，添加千分位
     * @param amount
     * @return java.lang.String
     * @author jiyuhang
     * @date 2020/5/22 14:34
     */
    public static String moneyFormatTwoDecimal(BigDecimal amount) {
        if(amount == null) {
            return "0";
        }
        String res = new DecimalFormat("###,##0.00").format(amount);
        return res;
    }
}
