package com.gizwits.lease.utils;

import java.util.UUID;

/**
 * @Title: UUIDUtils
 * @Description: UUID随机生成字符串工具类
 * @Auther: geliangbin
 * @Version: 1.0
 * @create 2020/7/14 10:58
 */
public class UUIDUtils {

    public static String getUUID(){
        return UUID.randomUUID().toString().replace("-", "");
    }
}
