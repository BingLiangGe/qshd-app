package com.gizwits.lease.enums;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

public enum OutStockType {
    SEPARATE_WAREHOUSE(1, "出库分仓"),
    RETURN_FROM_STORAGE(2, "出库返厂"),
    OUTBOUND_OPERATION(3,"出库运营"),

    ;

    private Integer code;

    private String desc;

    private static Map<Integer, String> codeToDesc;

    static {
        codeToDesc = Arrays.stream(OutStockType.values()).collect(Collectors.toMap(item -> item.code, item -> item.desc));
    }

    OutStockType(Integer code, String desc) {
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
