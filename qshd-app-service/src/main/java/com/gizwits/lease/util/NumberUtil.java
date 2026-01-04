package com.gizwits.lease.util;

public class NumberUtil {

    /**
     * 生成3位数字符串 如001 - 999
     * @param num
     * @return
     */
    public static String threeNumber(Integer num){
        num++;
        if (num < 10) {
            System.out.println("00" + num);
            return "00"+num;
        } else if (num >= 100) {
            System.out.println(num);
            return num.toString();
        } else{
            System.out.println("0" + num);
            return "0"+num;
        }
    }
}
