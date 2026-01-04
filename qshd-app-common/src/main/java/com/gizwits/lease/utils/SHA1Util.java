package com.gizwits.lease.utils;

//import com.qshd.meituan.model.user.dto.LeaveNotifyDto;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.config.CommonSystemConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;

import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

/**
 * Copyright (C), 2018-2019, 骑士换电
 * FileName: SHA1Util
 * Author:   fuzball
 * Date:     2019/10/18 14:46
 * Description: 美团-加密算法
 * History:
 * <author>          <time>          <version>          <desc>
 * 作者姓名           修改时间        版本号          描述
 */
public class SHA1Util {
    private static final Logger LOGGER = LoggerFactory.getLogger(SHA1Util.class);

    /*private static String APP_SECRET = "12345";
    private static String APP_ID = "battery_exchange_qishi";
    private static String APP_KEY = "test_app_key";
    private static String VERSION = "1.0";*/

    /**
     * SHA1 加密
     *
     * @param s 待加密的字符串
     *          2019/10/12
     *          电池柜对接协议
     *          https://km.sankuai.com/page/201932852 5/15
     * @return
     */
    public final static String Sha1(String s) {
        char hexDigits[] = {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f'};
        try {
            byte[] btInput = s.getBytes();
            // 获得MD5摘要算法的 MessageDigest 对象
            MessageDigest mdInst = MessageDigest.getInstance("sha-1");
            // 使⽤指定的字节更新摘要
            mdInst.update(btInput);
            // 获得密⽂
            byte[] md = mdInst.digest();
            // 把密⽂转换成⼗六进制的字符串形式
            int j = md.length;
            char str[] = new char[j * 2];
            int k = 0;
            for (int i = 0; i < j; i++) {
                byte byte0 = md[i];
                str[k++] = hexDigits[byte0 >>> 4 & 0xf];
                str[k++] = hexDigits[byte0 & 0xf];
            }
            return new String(str);
        } catch (Exception e) {
            LOGGER.error("Sha1 error", e);
            return null;
        }
    }

    public static  Map<String, String> getSign(Map<String, String> paramMap){
       String APP_ID = SysConfigUtils.get(CommonSystemConfig.class).getMtAppId();
        String APP_KEY = SysConfigUtils.get(CommonSystemConfig.class).getMtAppKey();
        String APP_SECRET = SysConfigUtils.get(CommonSystemConfig.class).getMtAppSecret();
        String VERSION = SysConfigUtils.get(CommonSystemConfig.class).getMtVersion();

        // 添加公共参数
        paramMap.put("appId", APP_ID);
        paramMap.put("appKey", APP_KEY);
        paramMap.put("timestamp", String.valueOf(getSecondTimestamp(new Date())));
        paramMap.put("version", VERSION);
        //System.out.println(paramMap.toString());
        // 所有参数按参数名排序
        Set<String> keySet = paramMap.keySet();
        List<String> keyList = new ArrayList<>(keySet);
        Collections.sort(keyList);
        // 加密前字符串拼接
        StringBuilder signStr = new StringBuilder();
        for (String key : keyList) {
            if (key.equals( "sign" )) {
                continue ;
            }
            Object value = paramMap.get(key);
            if (value == null || (value.getClass().isArray() && byte.class.isAssignableFrom(value.getClass().getComponentType()))) {
                continue ;
            }
            String valueString = value.toString();
            if (StringUtils.isEmpty(valueString)) {
                continue ;
            }
            signStr.append(key).append(value);
        }
        System.out.println( APP_SECRET + signStr.toString());
        String sign =  Sha1( APP_SECRET + signStr.toString()).toLowerCase();
        System.out.println(sign);
        paramMap.put("sign", sign);
        return paramMap;
    }
    /**
     * @Author fuzball
     * @Description 校验签名
     * @Date 2020/1/16 13:47
     * @Param sign 要校验的签名
     * @param paramMap 要校验的参数
     * @return
     **/
    public static boolean verifySign(String sign,Map<String, String> paramMap){
        String APP_ID = SysConfigUtils.get(CommonSystemConfig.class).getMtAppId();
        String APP_KEY = SysConfigUtils.get(CommonSystemConfig.class).getMtAppKey();
        String APP_SECRET = SysConfigUtils.get(CommonSystemConfig.class).getMtAppSecret();
        String VERSION = SysConfigUtils.get(CommonSystemConfig.class).getMtVersion();

        // 添加公共参数
        paramMap.put("appId", APP_ID);
        paramMap.put("appKey", APP_KEY);
        //paramMap.put("timestamp", String.valueOf(getSecondTimestamp(new Date())));
        paramMap.put("version", VERSION);
        // 所有参数按参数名排序
        Set<String> keySet = paramMap.keySet();
        List<String> keyList = new ArrayList<>(keySet);
        Collections.sort(keyList);
        // 加密前字符串拼接
        StringBuilder signStr = new StringBuilder();
        for (String key : keyList) {
            if (key.equals( "sign" )) {
                continue ;
            }
            Object value = paramMap.get(key);
            if (value == null || (value.getClass().isArray() && byte.class.isAssignableFrom(value.getClass().getComponentType()))) {
                continue ;
            }
            String valueString = value.toString();
            if (StringUtils.isEmpty(valueString)) {
                continue ;
            }
            signStr.append(key).append(value);
        }
        String verifysign =  Sha1( APP_SECRET + signStr.toString()).toLowerCase();
        System.out.println("要校验的sign="+verifysign);

        if(verifysign.equals(sign)){
            return true;
        }
        return false;
    }

    /**
     * 获取精确到秒的时间戳
     * @return
     */
    public static int getSecondTimestamp(Date date){
        if (null == date) {
            return 0;
        }
        String timestamp = String.valueOf(date.getTime());
        int length = timestamp.length();
        if (length > 3) {
            return Integer.valueOf(timestamp.substring(0,length-3));
        } else {
            return 0;
        }
    }

    public static String getMd5(String data){
        // 生成一个MD5加密计算摘要
        String ret=null;
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            md.update(data.getBytes());
            byte b[] = md.digest();
            int i;
            StringBuffer buf = new StringBuffer("");
            for (int offset = 0; offset < b.length; offset++) {
                i = b[offset];
                if (i < 0) {
                    i += 256;
                }
                if (i < 16) {
                    buf.append("0");
                }
                buf.append(Integer.toHexString(i));
            }
            //32位加密
            return buf.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
        return ret;
    }

//    public static void main(String[] args) {
//        Map<String, String> paramMap = new HashMap<String, String>();
//        paramMap.put("phone", "18512342234");
//        paramMap.put("mtDriverId", "meituan");
//        paramMap.put("realNameCertification", 1+"");
//        List<LeaveNotifyDto> leaveNotifyDtos = new ArrayList<LeaveNotifyDto>();
//        LeaveNotifyDto leaveNotifyDto1 = new LeaveNotifyDto();
//        leaveNotifyDto1.setMtDriverId("meituan1");
//        leaveNotifyDto1.setLeaveTime(123456l);
//        leaveNotifyDto1.setTid("1");
//        LeaveNotifyDto leaveNotifyDto2 = new LeaveNotifyDto();
//        leaveNotifyDto2.setMtDriverId("meituan2");
//        leaveNotifyDto2.setLeaveTime(1234567l);
//        leaveNotifyDto2.setTid("2");
//        leaveNotifyDtos.add(leaveNotifyDto1);
//        leaveNotifyDtos.add(leaveNotifyDto2);
//        paramMap.put("paymentNotifyResultList", leaveNotifyDtos.toString());
//        System.out.println( getSign(paramMap).toString());
//    }

}
