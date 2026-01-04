package com.gizwits.lease.enums;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 返卷类型
 */
public enum ExtractType {

    NO_HANDLE(1,"未处理"),
    HANDLE(2, "已处理"),
    REFUSE(3, "已拒绝"),



    ;
    Integer code;
    String desc;
    static Map<Integer,String> map;

    static {
        map = Arrays.stream(ExtractType.values()).collect(Collectors.toMap(item->item.code, item->item.desc));
    }

    public static String getName(Integer code){
        return map.get(code);
    }
    ExtractType(Integer code, String desc) {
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

    public static Map<Integer, String> getMap() {
        return map;
    }

    public static void setMap(Map<Integer, String> map) {
        DeviceActiveStatusType.map = map;
    }
}
