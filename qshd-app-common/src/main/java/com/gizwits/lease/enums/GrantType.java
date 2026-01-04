package com.gizwits.lease.enums;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * Enum - 数据类型
 *
 * @author lilh
 * @date 2017/7/5 11:43
 */
public enum GrantType {

    BOOL(0, "未发货"),
    ENUM(1, "已发货");


    /** 代码 */
    private Integer code;

    /** 描述 */
    private String desc;

    private static Map<Integer, String> map = new HashMap<>();

    static {
        Arrays.stream(GrantType.values()).forEach(item -> map.put(item.code, item.desc));
    }

    GrantType(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static String getDesc(Integer code) {
        return map.get(code);
    }

    public static Map<Integer, String> map() {
        return map;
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
