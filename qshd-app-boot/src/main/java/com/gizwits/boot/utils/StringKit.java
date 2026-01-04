package com.gizwits.boot.utils;

import java.util.UUID;

/**
 * @author : doctor.yang
 * @describe :
 * @date : 2020-05-21 23:34:45
 */
public final class StringKit {

    /**
     * 判断字符串是否为空
     */
    public static boolean isEmpty(String str) {

        return (str == null || "".equals(str.trim()));

    }

    public static boolean isNotEmpty(String str) {

        return (str != null && !"".equals(str.trim()));

    }

    public static String getTid() {

        return UUID.randomUUID().toString().replace("-", "");

    }

}
