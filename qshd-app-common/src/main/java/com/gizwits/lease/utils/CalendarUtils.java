package com.gizwits.lease.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class CalendarUtils {

	public static Calendar getZeroHourOfToday() {
		Calendar c = Calendar.getInstance();
		c.set(Calendar.HOUR_OF_DAY, 0);
		c.set(Calendar.MINUTE, 0);
		c.set(Calendar.SECOND, 0);
		c.set(Calendar.MILLISECOND, 0);
		return c;
	}

	public static Calendar getZeroHourOfYesterday() {
		Calendar c = getZeroHourOfToday();
		c.add(Calendar.DAY_OF_YEAR, -1);
		return c;
	}

	public static Calendar getZeroHourBeforeYesterday() {
		Calendar c = getZeroHourOfToday();
		c.add(Calendar.DAY_OF_YEAR, -2);
		return c;
	}

	public static Calendar getFirstDayOfThisMonth() {
		Calendar c = getZeroHourOfToday();
		c.set(Calendar.DAY_OF_MONTH, 1);
		return c;
	}

	/**
	 * 给时间加上几秒
	 * @param date 当前时间   Date
	 * @param second 需要加的时间 秒
	 * @return
	 */
	public static Date addDateSecond(Date date, int second){
//		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		if (date == null)
			return null;
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);
		cal.add(Calendar.SECOND, second);// 24小时制
		date = cal.getTime();
		return date;
	}

	/**
	 * 给时间加上几小时
	 * @param date 当前时间   Date
	 * @param day 需要加的时间 天
	 * @return
	 */
	public static Date addDateDay(Date date, int day){
//		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		if (date == null)
			return null;
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);
		cal.add(Calendar.DAY_OF_MONTH, day);// 24小时制
		date = cal.getTime();
		return date;
	}

	/**
	 * 获取两个日期中间的所有日期 （只取年、月、日）
	 * @param startTime
	 * @param endTime
	 * @return
	 */
	public static List<String> getPerDay(Date startTime, Date endTime ){
		//给前端传过来的数据加一天，前端传的是前一天
		/**定时任务统计已经变更，现为每天0点前执行当天统计*/
//		Calendar cal = Calendar.getInstance();
//		cal.setTime(startTime);
//		cal.add(Calendar.DATE, 1);
//		startTime = cal.getTime();
//		cal.setTime(endTime);
//		cal.add(Calendar.DATE, 1);
//		endTime = cal.getTime();

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		//定义一个接受时间的集合
		List<String> lDate = new ArrayList<String>();
		lDate.add(sdf.format(startTime));
		Calendar calBegin = Calendar.getInstance();
		// 使用给定的 Date 设置此 Calendar 的时间
		calBegin.setTime(startTime);
		// 测试此日期是否在指定日期之后
		while (endTime.after(calBegin.getTime()))  {
			// 根据日历的规则，为给定的日历字段添加或减去指定的时间量
			calBegin.add(Calendar.DAY_OF_MONTH , 1);
			if(calBegin.getTime().after(endTime))
				continue;
			lDate.add(sdf.format(calBegin.getTime()));
		}
		return lDate;
	}


	/**
	 * dateStr加 n/减(-n) 天
	 * @param dateStr
	 * @return
	 */
	public static String getBeforeDay(String dateStr,int n){
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		Calendar cal = Calendar.getInstance();

		try {
			Date parse = sdf.parse(dateStr);
			cal.setTime(parse);
			cal.add(Calendar.DATE, n);
			parse = cal.getTime();
			dateStr = sdf.format(parse);
			return dateStr;
		} catch (ParseException e) {
			e.printStackTrace();
		}


		return null;
	}

	/**
	 * date 增加 amount 月
	 * @param date
	 * @param amount
	 * @return
	 */
	public static Date getNextMonth(Date date,Integer amount){
		Calendar calBegin = Calendar.getInstance();
		calBegin.setTime(date);
		calBegin.add(Calendar.MONTH,amount);
		Date time = calBegin.getTime();
		return time;
	}

}
