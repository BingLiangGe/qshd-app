package com.gizwits.boot.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * @Classname PhoneNumberUtil
 * @Description 电话号码判断
 * @Date 2020/6/1 12:00
 * @Created by geliangbin
 */
public class PhoneNumberUtil {

    public static boolean isPhone(String str)throws PatternSyntaxException {
        return isChinaPhoneLegal(str);
    }


    public static boolean isChinaPhoneLegal(String str) throws PatternSyntaxException {
        String regExp = "^((13[0-9])|(15[^4])|(18[0,2,3,5-9])|(17[0-8])|(147))\\d{8}$";
        Pattern p = Pattern.compile(regExp);
        Matcher m = p.matcher(str);
        return m.matches();
    }

}
