package com.gizwits.lease.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 正则工具类
 * @author zsy
 * @date 2019-07-30
 */
public class RegularUtil {

    private static final Logger logger = LoggerFactory.getLogger(RegularUtil.class);

    /**
     *  校验身份证格式，校验通过返回true，否则返回false
     * @param idCard
     * @return
     */
    public static boolean isIDCard(String idCard) {
        String REGEX_ID_CARD = "(^[1-9]\\d{5}(18|19|([23]\\d))\\d{2}((0[1-9])|(10|11|12))(([0-2][1-9])|10|20|30|31)\\d{3}[0-9Xx]$)";
        return Pattern.matches(REGEX_ID_CARD, idCard);
    }

    /**
<<<<<<< HEAD
     * 格式化身份证号，显示前5 ，后4 ，中间 ***
=======
     * 格式化身份证号，显示后4 ，中间 ***
>>>>>>> 2f1039db2199c5fc97a0d9a409203ef26d5d2882
     * @param cardOn  身份证号
     * @return
     */
    public static String CardNoRegular(String cardOn){

        String regex = "(.*)(\\w{4})";
        Matcher m = Pattern.compile(regex).matcher(cardOn);
        if (m.find()) {
            String rep = m.group(1);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < rep.length(); i++) {
                sb.append("*");
            }
            return cardOn.replaceAll(rep, sb.toString());
        }
        return null;
    }

}
