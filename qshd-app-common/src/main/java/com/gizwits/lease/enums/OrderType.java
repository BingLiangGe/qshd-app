package com.gizwits.lease.enums;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Description:
 * User: fuzball
 * Date: 2018-12-15 21:49:57
 */
public enum OrderType {
    SWEEP_CODE(0, "扫码换电"),
    PIN_ONLINE(1, "PIN码在线换电"),
    PIN_OFFLINE(2, "PIN码离线换电"),
    SWEEP_CODE_BORROW(3,"扫码借电"),
    QRCODE_ONLINE(4, "二维码在线换电"),
    QRCODE_OFFLINE(5, "二维码离线换电"),
    ADD_BORROW(6, "手动借电"),
    ;
    Integer code;
    String desc;

    private static Map<Integer, String> codeToMsg;

    static {
        codeToMsg = Arrays.stream(OrderType.values()).collect(Collectors.toMap(item -> item.code, item -> item.desc));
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

    OrderType(Integer code, String desc) {

        this.code = code;
        this.desc = desc;
    }

    public static OrderType get(Integer code) {
        for (OrderType type : values()) {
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
