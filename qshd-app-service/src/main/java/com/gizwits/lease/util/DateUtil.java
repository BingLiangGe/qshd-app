package com.gizwits.lease.util;

import com.gizwits.boot.utils.DateKit;
import io.swagger.models.auth.In;
import org.apache.commons.lang.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Time;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * Created by Mahone Wu on 2015/9/6.
 */
public class DateUtil {

    private static Calendar forGetField = Calendar.getInstance();

    public static final int STRIP_LEADING_ZERO_FIELD_STYLE = 0x01;

    public static final int STRIP_TAILING_ZERO_FIELD_STYLE = 0x02;

    public static final int RECURSIVE_STRIP_FLAG = 0x04;

    public static final int RECURSIVE_STRIP_LEADING_ZERO_FIELD_STYLE = STRIP_LEADING_ZERO_FIELD_STYLE | RECURSIVE_STRIP_FLAG; // 0x01 | 0x04

    public static final int DEFAULT_STYLE = 0x00;

    /**
     * 获取某一天的开始时间
     * @param startTime
     * @return
     */
    public static Date getDayStartTime(Date startTime){
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(startTime);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        Date start = calendar.getTime();
        return start;

    }

    /**
     * 获取某一天的开始时间
     */
    public static Calendar getDayStartTime(Calendar calendar){
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar;

    }

    /**
     * 获取的时间为：当前时间的字段加上diff，diff可以是正数和负数，如果diff为0，表示获取当前时间。
     * getDate(Calendar.MINUTE, -10)表示获取十分钟前的时间
     * @param field
     * @param diff
     * @return
     */
    public static Date getDate(int field, int diff) {
        Calendar calendar = Calendar.getInstance();
        calendar.add(field, diff);
        return calendar.getTime();
    }

    public static int getField(Date time, int field) {
        forGetField.setTime(time);
        return forGetField.get(field);
    }

    public static Date setField(Date time, int field, int val) {
        Calendar forRet = Calendar.getInstance();
        forRet.setTime(time);
        forRet.set(field, val);
        return forRet.getTime();
    }

    /**
     *  获取某一天的结束时间
     * @param endTime
     * @return
     */
    public static Date getDayEndTime(Date endTime){
        Calendar calendar = Calendar.getInstance();
        if(null==endTime){
            endTime = new Date();
        }
        calendar.setTime(endTime);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);

        Date start = calendar.getTime();

        calendar.add(Calendar.DAY_OF_MONTH, 1);
        calendar.add(Calendar.SECOND, -1);

        Date end = calendar.getTime();
        return end;
    }

    public static Date String2Date(String time, String pattern) {
        if (time == null) return null;
        SimpleDateFormat sf=new SimpleDateFormat(pattern);
        Date times = null;
        try {
            times = sf.parse(time);
        } catch (ParseException e) {

        }
        return times;
    }

    /**
     * 计算c1与c2相差多少天
     * @param c1
     * @param c2
     * @return 同一天返回0，隔天返回1，以此类推
     */
    public static int dayDiff(Calendar c1, Calendar c2) {
        Date d1 = getDayStartTime(c1.getTime());
        Date d2 = getDayStartTime(c2.getTime());
        return dayDiff(d1, d2);
    }

    public static int dayDiff(Date d1, Date d2) {
        long sum;
        long dt1 = d1.getTime();
        long dt2 = d2.getTime();
        long diff = Math.abs(dt2 - dt1);
        sum = diff / (1000 * 24 * 60 * 60);
        return (int)sum;
    }


    /**
     *
     * 描述:获取上个月的最后一天.
     *
     * @return
     */
    public static Date getLastMaxMonthDate() {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        calendar.add(Calendar.MONTH, -1);
        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH));
        return calendar.getTime();
    }

    /**
     * 判断当前时间是否在[startTime, endTime]区间，注意时间格式要一致
     *
     * @param nowTime 当前时间
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return
     * @author jqlin
     */
    public static boolean isEffectiveDate(Date nowTime, Date startTime, Date endTime) {
        if (nowTime.getTime() == startTime.getTime()
                || nowTime.getTime() == endTime.getTime()) {
            return true;
        }

        Calendar date = Calendar.getInstance();
        date.setTime(nowTime);

        Calendar begin = Calendar.getInstance();
        begin.setTime(startTime);

        Calendar end = Calendar.getInstance();
        end.setTime(endTime);

        if (date.after(begin) && date.before(end)) {
            return true;
        } else {
            return false;
        }
    }
        /**
         * 获取当前月
         * @return
         */
    public static String getMonth(){
        Calendar c = Calendar.getInstance();
        int month = c.get(Calendar.MONTH)+1;
        String place ;
        if (month < 10) {
            place = 0 + Integer.valueOf(month).toString();
        }else{
            place = Integer.valueOf(month).toString();
        }
        return place;//月份从0开始，目前是2月，直接输出为1,所以需要+1
    }

    /**
     * 获取当前日
     * @return
     */
    public static String getDay(){
        Calendar c = Calendar.getInstance();
        int day = c.get(Calendar.DATE);
        String place = "";
        if (day < 10) {
            place = 0 + Integer.valueOf(day).toString();
        }else{
            place = Integer.valueOf(day).toString();
        }
        return place;
    }

    /**
     * 获取到年份
     * @return
     */
    public static Integer getYer(){
        Calendar c = Calendar.getInstance();
        return c.get(Calendar.YEAR);
    }

    public static Date String2DateByDateTimePattern(String time) {
        return String2Date(time, "yyyy-MM-dd HH:mm:ss");
    }

    //将字符串转化为时间
    public static boolean StringToDate(String time, Date startTime){
        DateFormat df1= DateFormat.getDateInstance(2, Locale.CHINESE);
        SimpleDateFormat sf=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        System.out.println(df1.format(startTime));
        String st=df1.format(startTime)+" "+time.toString();
        Date times=null;
        try {
            times=sf.parse(st);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        if(times.equals(startTime)){
            return true;
        }else{
            return times.before(startTime);
        }
    }

    //由于在开始时间哪里如果时间相等需要返回的是true,但是在结束时间这里如果时间相等要返回false,所以这里就分开写了
    //将字符串转化为时间
    public static boolean StringToDate2(String time, Date orderStartTime){
        Date compareTime=null;
        if("00:00:00".equals(time)){
            Calendar cal= Calendar.getInstance();
            cal.setTime(orderStartTime);
            cal.add(Calendar.DAY_OF_YEAR, 1);
            compareTime=cal.getTime();
        }else{
            compareTime=orderStartTime;
        }
        DateFormat df1= DateFormat.getDateInstance(2, Locale.CHINESE);
        SimpleDateFormat sf=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        System.out.println(df1.format(orderStartTime));
        String st=df1.format(compareTime)+" "+time.toString();
        Date times=null;
        try {
            times=sf.parse(st);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        if(times.equals(orderStartTime)){
            System.out.println("有没有进入："+times.equals(orderStartTime));
            return false;
        }else{
            return times.before(orderStartTime);
        }
    }

    public static String getTimestampString(Date date) {
        String str = "";
        if (null == date) {
            str = "";
        } else {
            str = (new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")).format(date);
        }
        return str;
    }

    public static String getTimestamp(Date date, int i) {
        String s = "";
        if(1 == i){
            s = (new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")).format(date);
        }else if(2 == i){
            s = (new SimpleDateFormat("MM/dd")).format(date);
        }else if(3 == i){
            s = (new SimpleDateFormat("yyyyMMddHHmmss")).format(date);
        }
        return s;
    }

    public static String getTimestampStringMintue(Date date) {
        String s = (new SimpleDateFormat("yyyy-MM-dd HH:mm")).format(date);
        return s;
    }

    /**
     * 增加天数
     * @param date
     * @param day
     * @return
     */
    public static Date addDay(Date date, int day){
        Calendar cal= Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.DAY_OF_YEAR,day);
        return cal.getTime();
    }
    public static Date addMonth(Date date, int day){
        Calendar cal= Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.MONTH,day);
        return cal.getTime();
    }


    /**
     * @descroption:这里进行把Time转换为Date
     * @param time
     * @param day
     * @param startTime 传入的起始时间
     * @return
     */
    public static Date TimeToDate(Time time, int day, Date startTime){
        DateFormat df1= DateFormat.getDateInstance(2, Locale.CHINESE);
        SimpleDateFormat sf=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Calendar cal= Calendar.getInstance();//要看看传入的值是否是从今天算起
        cal.setTime(startTime);
        cal.add(Calendar.DAY_OF_MONTH, day);

        String date=df1.format(cal.getTime())+" "+time.toString();
        Date times=null;
        try {
            times=sf.parse(date);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return times;
    }

    /**
     * @description：这里是日期的加减（月·）
     * @param day
     * @return
     */
    public static Map<Object,Object> DateWeek(int day, Date date){
        Calendar cal= Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.DAY_OF_MONTH, day);
        int week=cal.get(Calendar.DAY_OF_WEEK);
        SimpleDateFormat sf=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date weekDay=cal.getTime();
        Map<Object,Object> map=new HashMap<Object,Object>();
        map.put("week", week);
        map.put("weekDay", weekDay);
        return map;
    }

    /**
     * @description:这里是把时间加减（加分钟）
     * @param date
     * @param minute
     * @return
     */
    public static Date DateMinuteModified(Date date, int minute){
        Calendar cal= Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.MINUTE, minute);
        return cal.getTime();
    }

    /**
     * @description:这里是把时间加减（加秒）
     * @param date
     * @param second
     * @return
     */
    public static Date DateSecondModified(Date date, int second){
        Calendar cal= Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.SECOND, second);
        return cal.getTime();
    }

    /**
     * 加小时
     * @param date
     * @param hour
     * @return
     */
    public static Date DateHoursModified(Date date, int hour){
        Calendar cal= Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.HOUR, hour);
        return cal.getTime();
    }

    /**
     * 加tian
     * @param date
     * @param day
     * @return
     */
    public static Date DateDayModified(Date date, int day) {
        int hour = day * 24;
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.HOUR, hour);
        return cal.getTime();
    }

    public static Date getHalfTime(Date d){
        String d1=getTimestampString(d);
        DateFormat df1= DateFormat.getDateInstance(2, Locale.CHINESE);
        String date=df1.format(d)+" "+"00:00:00";
        Date returnDate=null;
        try {

            Date startTime=getSdf("yyyy-MM-dd HH:mm:ss").parse(date);
            Date endTime=DateMinuteModified(startTime, 30);

            while(!(CompareDate(d, startTime)&&CompareEndDate(d, endTime))){
                if(CompareDate(startTime,d)&&CompareEndDate(endTime, d)) {
                    returnDate=endTime;
                    break;
                }
//					System.out.println(DateUtils.CompareDate(startTime,d));
//					System.out.println(DateUtils.CompareEndDate(endTime,d));
                startTime=endTime;
                endTime=DateMinuteModified(startTime, 30);
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return returnDate;
    }


    /**
     * @desription：时间的比较；
     * @param time
     * @param startTime
     * @return
     */
    public static boolean CompareDate(Date time, Date startTime){
        if(time.equals(startTime)){
            return true;
        }else{
            return time.before(startTime);
        }
    }

    /**
     * @param time
     * @param startTime
     * @return
     */
    public static boolean CompareEndDate(Date time, Date startTime){
        if(time.equals(startTime)){
            return true;
        }else{
            return time.after(startTime);
        }
    }

    private static ThreadLocal<Map<String, DateFormat>> threadDateFormat = new ThreadLocal() {
        @Override
        protected Object initialValue() {
            return new HashMap<>();
        }
    };

    /**
     * 获取与线程绑定的DateFormat来解决SimpleDateFormat不是线程安全
     * @param pattern
     * @return
     */
    public static DateFormat getDateFormat(String pattern) {
        Map<String, DateFormat> dateFormatMap = threadDateFormat.get();
        DateFormat df = dateFormatMap.get(pattern);
        if (df != null) return df;
        df = new SimpleDateFormat(pattern);
        dateFormatMap.put(pattern, df);

        return df;
    }


    // 下面的方式不行
    /** 锁对象 */
    private static final Object lockObj = new Object();
    /** 存放不同的日期模板格式的sdf的Map */
    private static Map<String, ThreadLocal<SimpleDateFormat>> sdfMap = new HashMap<String, ThreadLocal<SimpleDateFormat>>();
    /**
     * 返回一个ThreadLocal的sdf,每个线程只会new一次sdf
     *
     * @param pattern
     * @return
     */
    private static SimpleDateFormat getSdf(final String pattern) {
        ThreadLocal<SimpleDateFormat> tl = sdfMap.get(pattern);

        // 此处的双重判断和同步是为了防止sdfMap这个单例被多次put重复的sdf
        if (tl == null) {
            synchronized (lockObj) {
                tl = sdfMap.get(pattern);
                if (tl == null) {
                    // 只有Map中还没有这个pattern的sdf才会生成新的sdf并放入map
                    //System.out.println("put new sdf of pattern " + pattern + " to map");

                    // 这里是关键,使用ThreadLocal<SimpleDateFormat>替代原来直接new SimpleDateFormat
                    tl = new ThreadLocal<SimpleDateFormat>() {

                        @Override
                        protected SimpleDateFormat initialValue() {

                            return new SimpleDateFormat(pattern);
                        }
                    };
                    sdfMap.put(pattern, tl);
                }
            }
        }

        return tl.get();
    }


    /**
     *
     * @param time
     * @param day
     * @param kaishiTime
     * @return
     */
    public static Date StringTimeToDate(String time, int day, Date kaishiTime){
        DateFormat df1= DateFormat.getDateInstance(2, Locale.CHINESE);
        SimpleDateFormat sf=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Calendar cal= Calendar.getInstance();//要看看传入的值是否是从今天算起
        cal.setTime(kaishiTime);
        cal.add(Calendar.DAY_OF_MONTH, day);

        String date=df1.format(cal.getTime())+" "+time.toString();
        Date times=null;
        try {
            times=sf.parse(date);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return times;
    }

    /**
     *
     * @param time
     * @param changeTime
     * @return
     */
    public static Date dateTodate(Date time, Date changeTime){
        DateFormat df1= DateFormat.getDateInstance(2, Locale.CHINESE);
        SimpleDateFormat sf=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Calendar cal= Calendar.getInstance();//要看看传入的值是否是从今天算起
        cal.setTime(time);
        Date times=null;
        try {
            String date=df1.format(cal.getTime())+" "+sf.format(changeTime).substring(11, 19);
            times=sf.parse(date);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return times;
    }

    /**
     * @description:计算两个时间的时间差，转换为小数，比如2.5小时
     * @param startTime
     * @param endTime
     * @return
     */
    public static double DateSubtraction(Date startTime, Date endTime){
        double result=(endTime.getTime()-startTime.getTime())/(60000*60.0);
        return result;
    }


    /**
     * 计算分钟
     * @param startTime
     * @param endTime
     * @return
     */
    public static double calcuteMin(Date startTime, Date endTime){
        if(null ==startTime ||null == endTime ) {
            return 0;
        }
        long st=startTime.getTime();
        long end=endTime.getTime();
        double min=(end-st)/(1000*60.0);
        System.out.println(min);
        return min;
    }

    /**
     * 具体时间的分钟加减
     * @param date
     * @param minute
     * @return
     */
    public static Date HourModified(Date date, int minute){
        Calendar cal= Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.MINUTE, minute);
        return cal.getTime();
    }


    /**
     * 格式花时间
     * @param time
     * @param pattern
     * @return
     */
    public static Date parse(String time, String pattern) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(pattern, Locale.getDefault());
            return sdf.parse(time);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static String date2HumanText(Date date, String pattern) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(pattern, Locale.getDefault());
            return sdf.format(date);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static Date date3HumanText(Date date, String pattern) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(pattern, Locale.getDefault());
            return sdf.parse(sdf.format(date));
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 这个纯属测试用的时候拼凑时间用的
     * @param dateString
     * @param type
     * @return
     */
    public static Date yeatMonthDay(String dateString, Integer type ){
        DateFormat df1= DateFormat.getDateInstance(2, Locale.CHINESE);
        SimpleDateFormat sf=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String st = "2015-01-01 00:00:00";
        if(1 == type){
            st = dateString + " " + "00:00:00";
        }else if(2 == type){
            st = dateString + " " + "23:59:59";
        }
        Date date=null;
        try {
            date=sf.parse(st);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return date;
    }

    /**
     * 返回两个时间的范围
     * @param start
     * @param end
     * @return
     */
    public static String dateRange(Date start,Date end){
        SimpleDateFormat sf=new SimpleDateFormat("yyyy-MM-dd");
        return sf.format(start) +"-"+sf.format(end);
    }


    public static long diffTimeToLong(Date startTime, Date endTime) {
        if(null == startTime || null == endTime) {
            return 0;
        }
        long diff = endTime.getTime() - startTime.getTime();
        return diff;
    }


    public static String diffLongString(long diff) {
        String time = "";
        if(0 == diff) {
            return "00:00:00";
        }
        int hours = (int) diff / (1000 * 60 * 60);
        int min = (int) (diff - hours * 60 * 60 * 1000) / (1000 * 60);
        int seconds = (int) (diff - hours * 60 * 60 * 1000) % (1000 * 60) / 1000;

        if (0 == min) {
            time = "00:"+"00:" + addZero(seconds, 2, "before");
        } else if(hours == 0){
            time = "00:" + addZero(min, 2, "before")+":"+addZero(seconds, 2, "before");
        } else{
            time = hours + ":" + addZero(min, 2, "before")+":"+addZero(seconds, 2, "before");
        }
        return time;
    }

    public static String addZero(Object str, int length, String ba) {
        String result = "";
        if("before".equals(ba)){//字符串前面补0
            if (str.toString().length() < length) {
                for(int i = 0 ;i<=(length - str.toString().length()) ;i++) {
                    str = "0" + str;
                }
            }else {
                return str.toString();
            }
        }else{//字符串后面补0

            if (str.toString().length() <= length) {
                for(int i = 0 ;i<=(length - str.toString().length()) ;i++){
                    str = str + "0";
                }
            }else{
                return str.toString();
            }
        }
        return str.toString();
    }

    /**
     *
     * @param startTime
     * @param endTime
     * @return
     */
    public static int getDayByTwoDate(Date startTime, Date endTime) {
        if(null == startTime || null == endTime) {
            return 0;
        }
        long start = startTime.getTime();
        long end = endTime.getTime();
        long diff = end - start;
        long longDay = diff / (60 * 60 * 24 * 1000);
        int day = Integer.parseInt((longDay+""))+1;
        return day;
    }

    public static Date min(Date d1, Date d2) {
        long compare = d1.getTime() - d2.getTime();
        if (compare > 0) return d2;
        return d1;
    }

    public static Date max(Date d1, Date d2) {
        long compare = d1.getTime() - d2.getTime();
        if (compare > 0) return d1;
        return d2;
    }

    /**
     * 将秒转换为人类可读的时间，比如
     * 183秒转换后是"3分3秒"。
     * 可以使用%02s这样的格式，%可作为%的转义符号
     * @param second 需要转换的秒数
     * @param format 类型与String.format，支持的占位符有%s（秒），%m（分），%h（小时）
     * @param style
     * @return
     */
    public static String second2Human(int second, String format, int style) {
        int s = 0,m = 0,h = 0, tmp = 0;

        tmp = second;
        s = tmp % 60;

        tmp /= 60;
        m = tmp % 60;

        tmp /= 60;
        h = tmp;

        StringBuilder content = new StringBuilder();
        StringBuilder buffer = new StringBuilder();
        boolean flag = false;
        int value = -1;
        char pre = '\0';

        List<String> partitionContent = new LinkedList<>();
        List<Integer> partitionValue = new LinkedList<>();

        for (int i = 0; i <= format.length(); i++) {
            if (i == format.length()) {
                // 已经结束
                content.append(buffer);
                addNewPartition(partitionContent, partitionValue, content.toString(), value);
                break;
            }
            char c = format.charAt(i);
            buffer.append(c);
            if (c == '%') {
                if (flag) {
                    if (pre == c) {
                        content.append(c);
                        flag = false;
                        buffer.setLength(0);
                        pre = c;
                        continue;
                    } else {
                        // %xxx%
                        buffer.setLength(buffer.length() - 1);
                        content.append(buffer);
                        buffer.setLength(0);
                        buffer.append(c);
                        flag = true;
                        pre = c;
                        continue;
                    }
                } else {
                    flag = true;
                    if (buffer.length() > 0) {
                        content.append(buffer.substring(0, buffer.length() - 1));
                        buffer.setLength(0);
                        buffer.append(c);
                    }
                    pre = c;
                    continue;
                }
            }
            if (flag && (c == 's' || c == 'm' || c == 'h')) {
                addNewPartition(partitionContent, partitionValue, content.toString(), value);
                value = -1;
                content.setLength(0);
            }
            if (c == 's' && flag) {
                value = parseSecond2HumanField(c, s, m, h, content, buffer);
                buffer.setLength(0);
                flag = !flag;
            } else if (c == 'm' && flag) {
                value = parseSecond2HumanField(c, s, m, h, content, buffer);
                buffer.setLength(0);
                flag = !flag;
            } else if (c == 'h' && flag) {
                value = parseSecond2HumanField(c, s, m, h, content, buffer);
                buffer.setLength(0);
                flag = !flag;
            }
            pre = c;
        }

        return applyStyleForSecond2Human(partitionContent, partitionValue, style);
    }

    private static void addNewPartition(List<String> partitionContent, List<Integer> partitionValue, String content, int value) {
        if (content.length() == 0 && value == -1) return;
        partitionContent.add(content);
        partitionValue.add(value);
    }

    private static String applyStyleForSecond2Human(List<String> partitionContent, List<Integer> partitionValue, int style) {
        StringBuilder text = new StringBuilder();
        int size = Math.max(partitionContent.size(), partitionValue.size());
        String contents[] = new String[size];
        Integer values[] = new Integer[size];

        // 复制
        partitionContent.toArray(contents);
        partitionValue.toArray(values);

        // 不够填充
        for (int i = partitionContent.size(); i < size; i++) {
            contents[i] = "";
        }

        for (int i = partitionValue.size(); i < size; i++) {
            values[i] = -1;
        }

        int leadingZeroIndex = -1;
        int tailingZeroIndex = -1;

        for (int i = 0; i < size; i++) {
            if (style == DEFAULT_STYLE) {
                text.append(contents[i]);
                continue;
            }
            boolean ignore = false;

            if (values[i].intValue() > 0)
                leadingZeroIndex = -2;
            else if (leadingZeroIndex > -2 && values[i].intValue() == 0)
                leadingZeroIndex++;

            for (int j = size - 1; j >= i; j--) {
                if (values[j].intValue() > 0)
                    tailingZeroIndex = -1;
                else if (values[j].intValue() == 0)
                    tailingZeroIndex++;
            }

            if ((style & STRIP_LEADING_ZERO_FIELD_STYLE) > 0
                    && (
                    leadingZeroIndex == 0
                            || (leadingZeroIndex > 0 && (style & RECURSIVE_STRIP_FLAG) > 0)
            ))
                ignore = true;
            if ((style & STRIP_TAILING_ZERO_FIELD_STYLE) > 0
                    && (
                    tailingZeroIndex == 0
                            || (tailingZeroIndex > 0 && (style & RECURSIVE_STRIP_FLAG) > 0)
            ))
                ignore = true;

            if (!ignore) {
                text.append(contents[i]);
            }
        }

        if (text.length() == 0) {
            // 没有发现任何有效数据
            for (int i = size - 1; i >= 0; i--) {
                if (values[i] >= 0) {
                    text.append(contents[i]);
                    break;
                }
            }
        }

        return text.toString();
    }

    private static int parseSecond2HumanField(char field, int s, int m, int h, StringBuilder appender, StringBuilder format) {
        String ft = format.substring(1, format.length() - 1);
        String pattern = "%" + ft + "d";
        int v = -1;
        switch(field) {
            case 's':
                if (ft.equals("") || StringUtils.isNumeric(ft)) {
                    v = s;
                }
                break;
            case 'm':
                if (ft.equals("") || StringUtils.isNumeric(ft)) {
                    v = m;
                }
                break;
            case 'h':
                if (ft.equals("") || StringUtils.isNumeric(ft)) {
                    v = h;
                }
                break;
        }
        if (v != -1)
            appender.append(String.format(pattern, v));
        else
            appender.append(format.toString());

        return v;
    }

    public static List<Date> getDateSequence(Date from, Date to) {
        if (from.after(to)) {
            throw new IllegalArgumentException("[from] can't be after [to]");
        }
        int dis = dayDiff(DateKit.getDayStartTime(from), DateKit.getDayEndTime(to));
        List<Date> dates = new ArrayList<>(dis + 1);
        for (int i = 0; i <= dis; i++) {
            if (i == 0) {
                dates.add(from);
            } else {
                dates.add(DateUtil.addDay(from, i));
            }
        }
        return dates;
    }

    public static int monthDiff(Date from, Date to) {
        if (from.after(to)) {
            Date swap = from;
            from = to;
            to = swap;
        }
        Calendar cal = Calendar.getInstance();
        cal.setTime(from);

        int fy = cal.get(Calendar.YEAR); // year
        int fm = cal.get(Calendar.MONTH); // month

        cal.setTime(to);

        int ty = cal.get(Calendar.YEAR); // year
        int tm = cal.get(Calendar.MONTH); // month

        // 2016 12
        // 2017 01
        if (tm < fm) { // fm > tm 表示结束时间的月份小于开始时间，需要向结束时间的年份借一个年
            tm += 12; // 借一年就是12个月
            ty --; // 年份被借一个月后年份减一
        }
        int dm = tm - fm;
        int dy = ty - fy;
        return dy * 12 + dm;
    }

    public static List<Date> getMonthSequence(Date from, Date to) {
        int dis = monthDiff(from, to);
        List<Date> dates = new ArrayList<>(dis + 1);
        for (int i = 0; i <= dis; i++) {
            if (i == 0) {
                dates.add(from);
            } else {
                dates.add(DateUtil.addMonth(from, i));
            }
        }
        return dates;
    }


    /**
     * 获取精确到秒的时间戳
     * @param date
     * @return
     */
    public static String getSecondTimestampTwo(Date date){
        if (null == date) {
            return "";
        }
        String timestamp = String.valueOf(date.getTime()/1000);
        return timestamp;
    }

    //获取当天的结束时间
    public static java.util.Date getDayEnd() {
        Calendar cal = new GregorianCalendar();
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        return cal.getTime();
    }

    //获取昨天结束时间
    public static Date getEndDayOfYesterDay() {
        Calendar cal = new GregorianCalendar();
        cal.setTime(getDayEnd());
        cal.add(Calendar.DAY_OF_MONTH, -1);
        return cal.getTime();
    }

    /**
     * 获取 2 个时间的自然年历的时间间隔
     *
     * @param endDate     后面的时间，需要大于 startDate
     * @param startDate 前面的时间
     * @return [年, 月, 日, 小时, 分钟, 秒]的数组
     */
    public static int[] getTimeIntervalArray(Date startDate,Date endDate) {
        Calendar nextDate = Calendar.getInstance();
        nextDate.setTime(startDate);
        Calendar previousDate = Calendar.getInstance();
        previousDate.setTime(endDate);
        int year = nextDate.get(Calendar.YEAR) - previousDate.get(Calendar.YEAR);
        int month = nextDate.get(Calendar.MONTH) - previousDate.get(Calendar.MONTH);
        int day = nextDate.get(Calendar.DAY_OF_MONTH) - previousDate.get(Calendar.DAY_OF_MONTH);
        int hour = nextDate.get(Calendar.HOUR_OF_DAY) - previousDate.get(Calendar.HOUR_OF_DAY);// 24小时制
        int min = nextDate.get(Calendar.MINUTE) - previousDate.get(Calendar.MINUTE);
        int second = nextDate.get(Calendar.SECOND) - previousDate.get(Calendar.SECOND);

        boolean hasBorrowDay = false;// "时"是否向"天"借过一位

        if (second < 0) {
            second += 60;
            min--;
        }

        if (min < 0) {
            min += 60;
            hour--;
        }

        if (hour < 0) {
            hour += 24;
            day--;

            hasBorrowDay = true;
        }

        if (day < 0) {
            // 计算截止日期的上一个月有多少天，补上去
            Calendar tempDate = (Calendar) nextDate.clone();
            tempDate.add(Calendar.MONTH, -1);// 获取截止日期的上一个月
            day += tempDate.getActualMaximum(Calendar.DAY_OF_MONTH);

            // nextDate是月底最后一天，且day=这个月的天数，即是刚好一整个月，比如20160131~20160229，day=29，实则为1个月
            if (!hasBorrowDay
                    && nextDate.get(Calendar.DAY_OF_MONTH) == nextDate.getActualMaximum(Calendar.DAY_OF_MONTH)// 日期为月底最后一天
                    && day >= nextDate.getActualMaximum(Calendar.DAY_OF_MONTH)) {// day刚好是nextDate一个月的天数，或大于nextDate月的天数（比如2月可能只有28天）
                day = 0;// 因为这样判断是相当于刚好是整月了，那么不用向 month 借位，只需将 day 置 0
            } else {// 向month借一位
                month--;
            }
        }

        if (month < 0) {
            month += 12;
            year--;
        }

        return new int[]{year, month, day, hour, min, second};
    }


    /**
     * 得到两个时间相差小时
     * @param date1
     * @param date2
     * @return
     */
    public static long differentDaysByMillisecond(Date date1,Date date2)
    {
        int days = (int) ((date1.getTime() - date2.getTime()) / (1000*3600));
        return days;
    }


    public static Date beforeDate(Date date,int i){
        Calendar cal = new GregorianCalendar();
        cal.setTime(date);
        cal.add(Calendar.DATE, i);
        return cal.getTime();

    }

    public static Date modifyMonth(Date date,int i){
        Calendar cal = new GregorianCalendar();
        cal.setTime(date);
        cal.add(Calendar.MONTH, i);

        return cal.getTime();
    }

    /**
     * date2比date1多的天数
     * @param date1
     * @param date2
     * @return
     */
    public static int differentDays(Date date1,Date date2)
    {
        Calendar cal1 = Calendar.getInstance();
        cal1.setTime(date1);

        Calendar cal2 = Calendar.getInstance();
        cal2.setTime(date2);
        int day1= cal1.get(Calendar.DAY_OF_YEAR);
        int day2 = cal2.get(Calendar.DAY_OF_YEAR);

        int year1 = cal1.get(Calendar.YEAR);
        int year2 = cal2.get(Calendar.YEAR);
        if(year1 != year2)   //不同年
        {
            int timeDistance = 0 ;
            for(int i = year1 ; i < year2 ; i ++)
            {
                if(i%4==0 && i%100!=0 || i%400==0)    //闰年
                {
                    timeDistance += 366;
                }
                else    //不是闰年
                {
                    timeDistance += 365;
                }
            }

            return timeDistance + (day2-day1) ;
        }
        else    //同年
        {
            System.out.println("判断day2 - day1 : " + (day2-day1));
            return day2-day1;
        }
    }

    public static void main(String args[]) throws ParseException {
//        String a = "2019-06-04 14:40:23";
//        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//        Date b = sdf.parse(a);
//        int[] days = getTimeIntervalArray(new Date(),b);
//        int day = days[2];
//        long hour = days[3];
//        if(day > 0){
//            hour = day * 24 + hour;
//        }
//        System.out.println(hour);
//        System.out.println(getYer()+"-"+getMonth()+DateUtil.getDay());
//        182.9
        BigDecimal b = new BigDecimal(182.9);
        BigDecimal d = new BigDecimal(31);
        BigDecimal divide = b.divide(d, 1000, RoundingMode.HALF_UP);
        System.out.println(divide.setScale(20, BigDecimal.ROUND_UP).doubleValue());
        System.out.println(divide.setScale(20, BigDecimal.ROUND_UP).multiply(d));
        System.out.println(divide.setScale(20, BigDecimal.ROUND_UP).multiply(d).doubleValue());
//        System.out.println(differentDays(b,new Date())) ;

    }

}
