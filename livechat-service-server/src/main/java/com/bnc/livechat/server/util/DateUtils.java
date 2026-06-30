package com.bnc.livechat.server.util;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalUnit;
import java.util.Calendar;
import java.util.Locale;

/**
 * @program:
 * @description:
 * @author: jiangyg
 * @create: 2022/3/2321:01
 */
public class DateUtils {

    public static boolean isToday(long mills){
        LocalDateTime localDateTime = millsToLocalDateTime(mills);

        LocalDateTime startTime = LocalDate.now().atTime(0, 0, 0);
        LocalDateTime endTime = LocalDate.now().atTime(23, 59, 59);

        return localDateTime.isAfter(startTime) && localDateTime.isBefore(endTime);
    }

    public static boolean isYesterday(long mills){
        LocalDateTime localDateTime = millsToLocalDateTime(mills);

        LocalDateTime startTime = LocalDate.now().plus(1, ChronoUnit.DAYS).atTime(0, 0, 0);
        LocalDateTime endTime = LocalDate.now().plus(1, ChronoUnit.DAYS).atTime(23, 59, 59);

        return localDateTime.isAfter(startTime) && localDateTime.isBefore(endTime);
    }

    public static String dateFormatHMS(long mills){
        return dateFormat(DateFormat.HOUR_MINUTE_SECOND, mills);
    }

    public static String dateFormatHM(long mills){
        return dateFormat(DateFormat.HOUR_MINUTE, mills);
    }

    public static String dateFormat(DateFormat dateFormat, long mills){
        LocalDateTime localDateTime = millsToLocalDateTime(mills);
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern(dateFormat.format, Locale.ENGLISH);
        return localDateTime.format(dateTimeFormatter);
    }

    public static String dateBncStandardFormatIndLocal(long mills){
        String formatEn = dateFormat(DateFormat.BNC_STANDARD_FORMAT, mills);

        return enFormatToIndFormat(formatEn);
    }

    private static String enFormatToIndFormat(String format){
        if (format.contains("May")){
            return format.replace("May", "Mei");
        }
        else if (format.contains("Aug")) {
            return format.replace("Aug", "Agu");
        }
        else if (format.contains("Oct")){
            return format.replace("Oct", "Okt");
        }
        else if (format.contains("Dec")){
            return format.replace("Dec", "Des");
        }
        return format;
    }

    private static LocalDateTime millsToLocalDateTime(long mills){
        return LocalDateTime.ofInstant(Instant.ofEpochMilli(mills), ZoneId.systemDefault());
    }

    /**
     * 查看两个时间之间的时间间隔
     * @param startTime
     * @param endTime
     * @param unit
     * @return
     */
    public static Long getTimeInterval(long startTime, long endTime, TemporalUnit unit){
        Instant startInstant = Instant.ofEpochMilli(startTime);
        Instant endInstant = Instant.ofEpochMilli(endTime);

        LocalDateTime startLocalDateTime = LocalDateTime.ofInstant(startInstant, ZoneId.systemDefault());
        LocalDateTime endLocalDateTime = LocalDateTime.ofInstant(endInstant, ZoneId.systemDefault());
        return startLocalDateTime.until(endLocalDateTime, unit);
    }

    /**
     * 获取到当天结束还有多少毫秒
     * @return
     */
    public static Long getTodayEndTime() {
        Calendar todayEnd = Calendar.getInstance();
        // Calendar.HOUR 12小时制，HOUR_OF_DAY 24小时制
        todayEnd.set(Calendar.HOUR_OF_DAY, 23);
        todayEnd.set(Calendar.MINUTE, 59);
        todayEnd.set(Calendar.SECOND, 59);
        todayEnd.set(Calendar.MILLISECOND, 999);
        return todayEnd.getTimeInMillis() - System.currentTimeMillis();
    }

    public enum DateFormat{
        /**
         * BNC标准时间格式
         */
        BNC_STANDARD_FORMAT("d MMM yyyy HH:mm:ss"),
        HOUR_MINUTE_SECOND("HH:mm:ss"),
        HOUR_MINUTE("HH:mm");

        private String format;

        DateFormat(String format) {
            this.format = format;
        }

        public String getFormat() {
            return format;
        }
    }
}
