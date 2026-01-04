package com.gizwits.lease.enums;

import java.util.HashMap;
import java.util.Map;

public enum CabinetStatus {

    NORMAL(0, "正常"),
    ERR(1, "故障"),
    FAULT(1, "故障"),
    DISABLE(2, "停用"),
    BUSY(3, "繁忙"),
    OUTAGE(4, "断电"),
    ;

    private final int code;
    private final String message;

    CabinetStatus(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    private static Map map = new HashMap<>();
    static {
        for (CabinetStatus status : CabinetStatus.values()) {
            map.put(status.code, status);
        }
    }

    public static CabinetStatus valueOf(int code) {
        return (CabinetStatus) map.get(code);
    }


}
