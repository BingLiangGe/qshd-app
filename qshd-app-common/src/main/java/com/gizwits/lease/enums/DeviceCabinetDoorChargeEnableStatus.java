package com.gizwits.lease.enums;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.enums
 * @Author: fuzball
 * @CreateTime: 2019-7-3 11:45:46
 * @Description: 充电状态
 */
public enum DeviceCabinetDoorChargeEnableStatus {
 //0 = 关闭充电 1 = 开启充电
    ENABLE_CHARGE(1,"开启充电"),
    DISABLE_CHARGE(0,"关闭充电"),
    ;
    Integer code;
    String desc;
    static Map<Integer,String> map;

    static {
        map = Arrays.stream(DeviceCabinetDoorChargeEnableStatus.values()).collect(Collectors.toMap(item->item.code, item->item.desc));
    }

    public static String getName(Integer code){
        return map.get(code);
    }
    DeviceCabinetDoorChargeEnableStatus(Integer code, String desc) {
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
