package com.gizwits.boot.utils;

import java.util.Random;

/**
 * @Classname ValidateCodeUtil
 * @Description 验证码生成工具类
 * @Date 2020/6/1 11:55
 * @Created by gelaingbin
 */
public class ValidateCodeUtil {


    private static final Random random = new Random();

    /**
     * 生成min-max之间的随机数，包括min，包括max。可以是负数
     * @param min 最小值
     * @param max 最大值
     * @return
     */
    public static int getRandomNumber(int min,int max){

        if(min > max){
            throw new RuntimeException("最小值不能大于最大值!min="+min+",max="+max);
        }

        int nextInt = random.nextInt(max-min+1);
        nextInt = min + nextInt;
        return nextInt;
    }

}
