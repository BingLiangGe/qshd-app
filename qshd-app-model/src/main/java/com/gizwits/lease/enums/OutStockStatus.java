package com.gizwits.lease.enums;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

public enum OutStockStatus {
    TO_BE_CONFIRMED(1, "待确认"),
    CONFIRMED(2, "已确认"),
    ;

    private Integer code;

    private String desc;

    private static Map<Integer, String> codeToDesc;

    static {
        codeToDesc = Arrays.stream(OutStockStatus.values()).collect(Collectors.toMap(item -> item.code, item -> item.desc));
    }

    OutStockStatus(Integer code, String desc) {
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
