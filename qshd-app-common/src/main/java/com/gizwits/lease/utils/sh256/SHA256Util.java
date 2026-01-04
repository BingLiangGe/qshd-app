package com.gizwits.lease.utils.sh256;

import com.gizwits.lease.utils.DateUtil;
import com.gizwits.lease.utils.UUIDUtils;

import java.io.UnsupportedEncodingException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Date;

/**
 * @Title: SHA256Util
 * @Description: sh256加密工具类
 * @Auther: geliangbin
 * @Version: 1.0
 * @create 2020/7/14 10:45
 */
public class SHA256Util {
    //邮箱
    String email ="qshd@qishihuandian.com";
    //open_api
    String open_api_token ="254f19d3-76c6-499e-991c-f74001ef9c6c";
    //时间戳
    String timestamp = DateUtil.getTimeStamp();
    //随机字符串
    String nonce = UUIDUtils.getUUID();
    //签名版本
    String sign_version = "v2";

    String sign =getSHA256String(email+"&"+open_api_token+"&"+timestamp+"&"+nonce+"&"+sign_version);


    /**
     * @param str 加密前的报文
     * @return
     */
    public static String getSHA256String(String str) {
        String encodeStr = "";
        try {
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            messageDigest.update(str.getBytes("UTF-8"));
            encodeStr = byte2Hex(messageDigest.digest());
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        return encodeStr;
    }

    /**
     * byte[]转为16进制
     *
     * @param bytes
     * @return
     */
    private static String byte2Hex(byte[] bytes) {
        StringBuffer stringBuffer = new StringBuffer();
        for (int i = 0; i < bytes.length; i++) {
            String temp = Integer.toHexString(bytes[i] & 0xFF);
            if (temp.length() == 1) {
                stringBuffer.append("0");
            }
            stringBuffer.append(temp);
        }
        return stringBuffer.toString();
    }


}
