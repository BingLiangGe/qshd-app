package com.gizwits.lease.utils;

import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.Period;
import java.util.Calendar;
import java.util.Date;

import lombok.Builder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TimeUtils {
    private static Logger LOGGER = LoggerFactory.getLogger(TimeUtils.class);
    private static SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
    private static ThreadLocal<Long> currentTimeMillis = new ThreadLocal<Long>() {
        protected Long initialValue() {
            return 0L;
        }
    };

    public static void mark(String key) {
        long temp = System.currentTimeMillis();
        if (currentTimeMillis.get() > 0) {
            long sub = temp - currentTimeMillis.get();
            LOGGER.info("time : {} {} {}", Thread.currentThread().getId(), key, format.format(new Date()));
            LOGGER.info("time : {} {} cost : {} milliseconds", Thread.currentThread().getId(), key, sub);
        }
        currentTimeMillis.set(temp);
    }

    public static int dayDiff(Date before, Date current) {
        SimpleDateFormat simpleFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        /*天数差*/
        long from1 = before.getTime();
        long to1 = current.getTime();
        int days = (int) ((to1 - from1) / (1000 * 60 * 60 * 24));
//        days = days + 1;
        return days;
    }

    /**
     * 返回double的分钟数
     *
     * @param before
     * @param current
     * @return
     */
    public static String getMinuteAndHour(Date before, Date current) {
        SimpleDateFormat simpleFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        /*天数差*/
        long from1 = before.getTime();
        long to1 = current.getTime();
        long mss = to1 - from1;

//        long days = mss / (1000 * 60 * 60 * 24); //天
        long hours = (mss % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60); //时
        long minutes = (mss % (1000 * 60 * 60)) / (1000 * 60); //分
//        long seconds = (mss % (1000 * 60)) / 1000;
        if (hours < 0) {
            hours = 0;
        }
        if (minutes < 0) {
            minutes = 0;
        }
        return hours + "小时" + minutes + "分钟";
    }

    /**
     * 返回xx天xx小时xx分钟xx秒
     *
     * @param mss
     * @return
     */
    public static String getDayAndMinuteAndHour(long mss) {

        long days = mss / (1000 * 60 * 60 * 24); //天
        long hours = (mss % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60); //时
        long minutes = (mss % (1000 * 60 * 60)) / (1000 * 60); //分
        long seconds = (mss % (1000 * 60)) / 1000;
        if (hours < 0) {
            hours = 0;
        }
        if (minutes < 0) {
            minutes = 0;
        }
        String ret = "" ;
        if(days == 0 && hours == 0 && minutes == 0 ){
            ret = seconds + "秒";
        } else if(days == 0 && hours == 0){
            ret = minutes + "分钟" + seconds + "秒";
        } else if (days == 0){
            ret = hours + "小时" + minutes + "分钟" + seconds + "秒";
        } else {
            ret = days + "天" + hours + "小时" + minutes + "分钟" + seconds + "秒";
        }
        return ret;
    }

    /**
     * 取日期时间相减，得间隔日期
     */
    public static double dayDiffX(Date before, Date current) {
        /*天数差*/
       /* Calendar stat = Calendar.getInstance();
        stat.setTime(before);
        int start = stat.get(Calendar.DATE);
        stat.setTime(current);
        int end = stat.get(Calendar.DATE);
        int days = end - start;*/
        double days = ((current.getTime() - before.getTime()) / (1000 * 3600 * 24));
        return days;
    }

    /**
     * 时间 加 day 天
     *
     * @param before
     * @param day
     * @return
     */
    public static Date addDay(Date before, int day) {
        /*天数差*/
        Calendar stat = Calendar.getInstance();
        stat.setTime(before);
        stat.add(Calendar.DATE, day);
        return stat.getTime();
    }


    public static int getDay(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        return calendar.get(Calendar.DATE);
    }

    /**
     * 返回日期的月份，1-12,即yyyy-MM-dd中的MM
     *
     * @param date
     * @return
     */
    public static int getMonth(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        return calendar.get(Calendar.MONTH) + 1;
    }

    /**
     * 返回日期的年,即yyyy-MM-dd中的yyyy
     *
     * @param date Date
     * @return int
     */
    public static int getYear(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        return calendar.get(Calendar.YEAR);
    }

    public static int getDaysOfMonth(int year, int month) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(year, month - 1, 1);
        return calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
    }


    public static int calDiffMonth(Date start, Date end) {
        int result = 0;
//            SimpleDateFormat sfd=new SimpleDateFormat("yyyy-MM-dd");
//            Date start = sfd.parse(startDate);
//            Date end = sfd.parse(endDate);
        int startYear = getYear(start);
        int startMonth = getMonth(start);
        int startDay = getDay(start);
        int endYear = getYear(end);
        int endMonth = getMonth(end);
        int endDay = getDay(end);
        if (startDay > endDay) { //1月17  大于 2月28
            if (endDay == getDaysOfMonth(getYear(new Date()), 2)) {   //也满足一月
                result = (endYear - startYear) * 12 + endMonth - startMonth;
            } else {
                result = (endYear - startYear) * 12 + endMonth - startMonth - 1;
            }
        } else {
            result = (endYear - startYear) * 12 + endMonth - startMonth;
        }

        return result;
    }

    /**
     * 当前时间追加指定的天数之后的时间
     * @
     * @author:micheal.chen
     * @param date
     * @param day
     * @return
     */
    public static Date addDate(Date date,long day) {
        long time = date.getTime();
        day = day*24*60*60*1000;
        time+=day;
        Calendar c = Calendar.getInstance();
        c.setTime(new Date(time));
//        c.add(Calendar.DATE, day);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTime();
    }

    public static int dayDiff2(Date before, Date current) {
        SimpleDateFormat simpleFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        /*天数差*/
        long from1 = before.getTime();
        long to1 = current.getTime();
        int days = (int) ((to1 - from1) / (1000 * 60 * 60 * 24));

        if(((to1 - from1) % (1000 * 60 * 60 * 24)) > 0){
            days ++;
        }
        return days;
    }

    /**
     * 计算2个时间相差累计年份，向下取整，不足1年，返回0
     * @param before
     * @param toDate
     * @return
     */
    public static int getDiffYear(Date before, Date toDate) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(before);
        cal.add(Calendar.YEAR, 1); //年份加1
        //得到年份与当前时间对比是否超过1年
        Date endTime = cal.getTime();
        //失效
        if (toDate.getTime() > endTime.getTime()) {
            return 1;
        }
        return 0;
    }

}
