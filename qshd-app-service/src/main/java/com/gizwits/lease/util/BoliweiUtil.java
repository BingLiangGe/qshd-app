package com.gizwits.lease.util;

import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.config.CommonSystemConfig;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.math.RandomUtils;

public class BoliweiUtil {

	public static String generatorCtrlNumber(String orderNo){
		int i = RandomUtils.nextInt(999) + 1;
		return orderNo + (i > 99 ? i : (i > 9 ? "0" + i : "00" + i));
	}

	public static String parseCtrlNumber(String ctrlNumber){
		return ctrlNumber.substring(0, ctrlNumber.length() - 3);
	}

	public static boolean isBlankOrNull(String str){
		return StringUtils.isBlank(str) || StringUtils.equalsIgnoreCase(str, "null");
	}

}
