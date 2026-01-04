package com.gizwits.lease.enums;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 激活/审核状态
 * User: zsy
 * Date: 2019-05-24
 */
public enum UserActivateStatus {
    UNAUDITED(0,"待审核"),
    ADOPT(1,"通过"),
    REFUSE(2,"拒绝"),
    LOGIN(3,"跳转登录页面"),  // 返回给前端调登录页面
    ;
    Integer code;
    String desc;

    static Map<Integer,String> map;

    static {
        map = Arrays.stream(UserActivateStatus.values()).collect(Collectors.toMap(item->item.code, item->item.desc));
    }

    public static String getName(Integer code){
        return map.get(code);
    }

    UserActivateStatus(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
}
