package com.gizwits.lease.enums;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Description:
 * User: zhousy
 * Date: 2020-07-20
 */
public enum OrderBaseFromType {
    APPLET(0, "小程序"),
    QSHD_APP(1, "骑士换电APP"),
    MEITUAN(2, "美团"),
    ;
    Integer code;
    String desc;

    private static Map<Integer, String> codeToMsg;

    static {
        codeToMsg = Arrays.stream(OrderBaseFromType.values()).collect(Collectors.toMap(item -> item.code, item -> item.desc));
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

    OrderBaseFromType(Integer code, String desc) {

        this.code = code;
        this.desc = desc;
    }

    public static OrderBaseFromType get(Integer code) {
        for (OrderBaseFromType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }
    public static String getMsg(Integer code) {
        return codeToMsg.get(code);
    }
}
