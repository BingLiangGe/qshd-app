package com.gizwits.lease.enums;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

public enum BatchListType {
    WAREHOUSING(1, "入库"),
    OUT_OF_STOCK(2, "出库"),
    RETURN(3,"退货"),
    RETURN_TO_STORAGE(4,"返厂入库"),
    RETURN_FACTORY_STORE_WAREHOUSE(5,"返厂出库入库"),
    RECOVERY(6,"回收"),
    ;

    private Integer code;

    private String desc;

    private static Map<Integer, String> codeToDesc;

    static {
        codeToDesc = Arrays.stream(BatchListType.values()).collect(Collectors.toMap(item -> item.code, item -> item.desc));
    }

    BatchListType(Integer code, String desc) {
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
