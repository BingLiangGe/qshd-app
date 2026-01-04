package com.gizwits.lease.enums;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.enums
 * @Author: zsy
 * @CreateTime: 2019-08-20
 * @Description: 仓门异常上报的枚举类型 ，包括：CAN通讯、电池类型、连接类型、行程开关类型
 */
public enum DeviceDoorHttpReportCommonEnums {

    NOT_TO_EXIST(0,"无->有"),
    EXIST_TO_NOT(1,"有->无"),
    EXIST_TO_EXIST(2,"有->有"),
    NOT_TO_NOT(3,"无->无"),
    ;
    Integer code;
    String desc;
    static Map<Integer,String> map;

    static {
        map = Arrays.stream(DeviceDoorHttpReportCommonEnums.values()).collect(Collectors.toMap(item->item.code, item->item.desc));
    }

    public static String getName(Integer code){
        return map.get(code);
    }
    DeviceDoorHttpReportCommonEnums(Integer code, String desc) {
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
