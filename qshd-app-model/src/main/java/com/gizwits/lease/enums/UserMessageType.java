package com.gizwits.lease.enums;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

public enum UserMessageType {
    COUPON(1, "优惠卷提醒"),
    LOW_POWER_ALERT(2,"低电量提醒"),
    INTEGRAL_VARIATION(3,"积分变动提醒"),
    UPGRADE(4,"升级"),

    ;

    private Integer code;
    private String desc;

    private static Map<Integer, String> codeToDesc;

    static {
        codeToDesc = Arrays.stream(UserMessageType.values()).collect(Collectors.toMap(item -> item.code, item -> item.desc));
    }

    UserMessageType(Integer code, String desc) {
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

    public static String getDesc(Integer code) {
        return codeToDesc.get(code);
    }
}
