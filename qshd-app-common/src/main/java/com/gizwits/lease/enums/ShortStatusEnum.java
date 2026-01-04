package com.gizwits.lease.enums;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

public enum ShortStatusEnum {

    FALSE(0, " 否"),
    SMS(1, "发送了短信"),
    MAIL(2,"发送了邮件")
    ;

    private Integer code;
    private String desc;
    private static Map<Integer, String> map;

    static {
        map = Arrays.stream(ShortStatusEnum.values()).collect(Collectors.toMap(item -> item.code, item -> item.desc));
    }

    ShortStatusEnum(Integer code, String desc) {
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
        return map.get(code);
    }
}
