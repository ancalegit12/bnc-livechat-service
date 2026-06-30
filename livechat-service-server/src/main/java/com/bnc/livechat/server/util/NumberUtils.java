package com.bnc.livechat.server.util;

import java.util.stream.Stream;

public class NumberUtils extends org.apache.commons.lang3.math.NumberUtils {

    private NumberUtils() {
        throw new IllegalStateException("Utility class");
    }


    
    public static <T extends Number> boolean isBetween(T min, T max, T current) {
        if (current == null) {
            return false;
        }
        if (min instanceof Integer) {
            return min.intValue() < current.intValue() && max.intValue() > current.intValue();
        }
        
        return min.longValue() < current.longValue() && max.longValue() > current.longValue();

    }


 
    public static boolean isEquals(Long a1, Long a2) {
        if (a1 == null) {
            return a2 == null;
        }
        return a1.equals(a2);
    }



    public static boolean isEquals(Integer a1, Integer a2) {
        if (a1 == null) {
            return a2 == null;
        }
        return a1.equals(a2);
    }


 
    public static <T extends Number> boolean isGreaterOrEquals(T a1, T a2) {
        if (a1 == null || a2 == null) {
            return false;
        }
        return a1.longValue() >= a2.longValue();
    }


  
    public static <T extends Number> boolean isGreaterThan(T a1, T a2) {
        if (a1 == null || a2 == null) {
            return false;
        }
        return a1.longValue() > a2.longValue();
    }



    public static <T extends Number> boolean isLessOrEquals(T a1, T a2) {
        if (a1 == null || a2 == null) {
            return false;
        }
        return a1.longValue() <= a2.longValue();
    }


    public static <T extends Number> boolean isLessThan(T a1, T a2) {
        if (a1 == null || a2 == null) {
            return false;
        }
        return a1.longValue() < a2.longValue();
    }


    public static boolean isNegtive(Number number) {
        return number != null && number.longValue() < 0L;
    }


   
    public static <T extends Number> boolean isNotBetween(T min, T max, T current) {
        return !isBetween(min, max, current);
    }


    public static boolean isNotEquals(Long a1, Long a2) {
        return !isEquals(a1, a2);
    }


    public static boolean isNotEquals(Integer a1, Integer a2) {
        return !isEquals(a1, a2);
    }


    public static boolean isNotNegtive(Number number) {
        return !isNegtive(number);
    }


   
    public static boolean isNotPositive(Number number) {
        return !isPositive(number);
    }


    public static boolean isNotPositive(Number... numbers) {
        return Stream.of(numbers).anyMatch(number -> !isPositive(number));
    }


   
    public static boolean isPositive(Number number) {
        return number != null && number.longValue() > 0;
    }


    public static boolean isPositive(Number... numbers) {
        return Stream.of(numbers).allMatch(NumberUtils::isPositive);
    }


    public static Integer toInteger(Long num) {
        if (num == null) {
            return null;
        }
        return num.intValue();
    }


    public static Integer toInteger(Short num) {
        if (num == null) {
            return null;
        }
        return num.intValue();
    }


    public static Long toLong(Integer num) {
        if (num == null) {
            return null;
        }
        return num.longValue();
    }


    /***
     *如果为0,则返回0,否则返回当前值
     */
    public static Integer trimToZero(Integer num) {
        if (num == null) {
            return 0;
        }
        return num;
    }


    public static Long trimToZero(Long num) {
        if (num == null) {
            return 0L;
        }
        return num;
    }

    public static boolean isNumber(String str) {
        return org.apache.commons.lang3.math.NumberUtils.isNumber(str);
    }
}

