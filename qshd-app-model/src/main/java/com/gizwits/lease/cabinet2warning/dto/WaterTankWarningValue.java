package com.gizwits.lease.cabinet2warning.dto;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.cabinet2warning.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-05-23 17:49
 * @Description: ${Description}
 */
public enum WaterTankWarningValue {
    NO_WATER(0, "无水!"),
    HAVE_WATER(1, "有水!"),




    ;
    Integer type;
    String desc;

    public void setType(Integer type) {
        this.type = type;
    }

    public Integer getType() {
        return type;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    WaterTankWarningValue(Integer type, String desc) {

        this.type = type;
        this.desc = desc;
    }

    public static WaterTankWarningValue get(Integer code) {
        for (WaterTankWarningValue waterTankWarningValue : values()) {
            if (waterTankWarningValue.type.equals(code)) {
                return waterTankWarningValue;
            }
        }
        return null;
    }
}
