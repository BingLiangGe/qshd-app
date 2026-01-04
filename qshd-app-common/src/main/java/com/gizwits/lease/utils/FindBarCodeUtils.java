package com.gizwits.lease.utils;

import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.config.CommonSystemConfig;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

//TODO 查询电池条码匹配
public class FindBarCodeUtils {
	/**
	 * 查询匹配城市
	 * @param city
	 * @return
	 */
	public static boolean findBarcodeTocity(String city) {
		String barCodeCity = SysConfigUtils.get(CommonSystemConfig.class).getProhibitBarCodecity();//城市
		boolean prohibitBarCodecity = false;
		String[] barCodeCityList = null;
		if (barCodeCity.endsWith(",")) {//判断最后一位是不是逗号
			barCodeCityList = barCodeCity.substring(0, barCodeCity.length() - 1).split(",");
		} else {
			barCodeCityList = barCodeCity.split(",");
		}
		if (barCodeCityList.length > 0) {
			//判断数组长度
			for (String code : barCodeCityList) {
				if (code.length()>0 && code.equals(city)) {
					prohibitBarCodecity = true;
					break;
				}
			}
		}
		return prohibitBarCodecity;
	}

	/**
	 * 查询匹配城市下级区域
	 * @param area
	 * @return
	 */
	public static boolean findBarcodeTocityarea(String area) {
		String barCodeCityarea = SysConfigUtils.get(CommonSystemConfig.class).getProhibitBarCodecityarea();//区域
		String[] barCodeCityareaList = null;
		boolean prohibitBarCodecityarea = false;
		if (barCodeCityarea.endsWith(",")) {//判断最后一位是不是逗号
			barCodeCityareaList = barCodeCityarea.substring(0, barCodeCityarea.length() - 1).split(",");
		} else {
			barCodeCityareaList = barCodeCityarea.split(",");
		}
		if (barCodeCityareaList.length > 0) {
			//判断数组长度
			for (String code : barCodeCityareaList) {
				if (code.length()>0 && code.equals(area)) {
					prohibitBarCodecityarea = true;
					break;
				}
			}
		}
		return prohibitBarCodecityarea;
	}

	/**
	 * @function 指定条码匹配禁仓,区分大小写
	 * @param sn
	 * @return
	 */
	public static String findBarcode(String sn) {
		String barCodeList = SysConfigUtils.get(CommonSystemConfig.class).getProhibitBarCode();
		String prohibitBarCode = null;
		String[] prohibitBarCodeList = null;
		if (barCodeList.endsWith(",")) {//判断最后一位是不是逗号
			prohibitBarCodeList = barCodeList.substring(0, barCodeList.length() - 1).split(",");
		} else {
			prohibitBarCodeList = barCodeList.split(",");
		}

		if(prohibitBarCodeList.length>0){
			//判断数组长度
			for (String code:prohibitBarCodeList){
				if(code.length()>0 && code.equals(sn)){
					prohibitBarCode=sn;
					break;
				}
			}
		}

		return prohibitBarCode;
	}
	/**
	 * @function 模糊匹配条码，任意位置,区分大小写
	 * @param sn
	 * @return
	 */
	public static String containsBarcode(String sn) {
		String containsBarCodeList = SysConfigUtils.get(CommonSystemConfig.class).getProhibitContainsBarCode();
		String prohibitBarCode = null;
		String[] prohibitBarCodeList = null;
		if (containsBarCodeList.endsWith(",")) {//判断最后一位是不是逗号
			prohibitBarCodeList = containsBarCodeList.substring(0, containsBarCodeList.length() - 1).split(",");
		} else {
			prohibitBarCodeList = containsBarCodeList.split(",");
		}

		if(prohibitBarCodeList.length>0){
			//判断数组长度
			for (String code:prohibitBarCodeList){
				if(code.length()>0 && sn.contains(code)){
					//条码包含模糊规则字母或数字
					prohibitBarCode=sn;
					break;
				}
			}
		}

		return prohibitBarCode;
	}
	/**
	 * @function 模糊匹配条码开头,区分大小写
	 * @param sn
	 * @return
	 */
	public static String startsWithBarcode(String sn) {
		String startsBarCodeList = SysConfigUtils.get(CommonSystemConfig.class).getProhibitStartsWithBarCode();
		String prohibitBarCode = null;
		String[] prohibitBarCodeList = null;
		if (startsBarCodeList.endsWith(",")) {//判断最后一位是不是逗号
			prohibitBarCodeList = startsBarCodeList.substring(0, startsBarCodeList.length() - 1).split(",");
		} else {
			prohibitBarCodeList = startsBarCodeList.split(",");
		}

		if(prohibitBarCodeList.length>0){
			//判断数组长度
			for (String code:prohibitBarCodeList){
				if(code.length()>0 && sn.startsWith(code)){
					//条码包含模糊规则字母或数字
					prohibitBarCode=sn;
					break;
				}
			}
		}
		return prohibitBarCode;
	}
	/**
	 * @function 模糊匹配条码结尾,区分大小写
	 * @param sn
	 * @return
	 */
	public static String endsWithBarcode(String sn) {
		String endsBarCodeList = SysConfigUtils.get(CommonSystemConfig.class).getProhibitEndsWithBarCode();
		String prohibitBarCode = null;
		String[] prohibitBarCodeList = null;
		if (endsBarCodeList.endsWith(",")) {//判断最后一位是不是逗号
			prohibitBarCodeList = endsBarCodeList.substring(0, endsBarCodeList.length() - 1).split(",");
		} else {
			prohibitBarCodeList = endsBarCodeList.split(",");
		}

		if(prohibitBarCodeList.length>0){
			//判断数组长度
			for (String code:prohibitBarCodeList){
				if(code.length()>0 && sn.endsWith(code)){
					//条码包含模糊规则字母或数字
					prohibitBarCode=sn;
					break;
				}
			}
		}
		return prohibitBarCode;
	}

}