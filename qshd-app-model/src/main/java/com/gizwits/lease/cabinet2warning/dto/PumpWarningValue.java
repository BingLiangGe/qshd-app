package com.gizwits.lease.cabinet2warning.dto;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.cabinet2warning.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-05-23 17:53
 * @Description: ${Description}
 */
public enum PumpWarningValue {

    OFF(0, "未启动!"),
    ON(1, "启动!"),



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

    PumpWarningValue(Integer type, String desc) {

        this.type = type;
        this.desc = desc;
    }

    public static PumpWarningValue get(Integer code) {
        for (PumpWarningValue pumpWarningValue : values()) {
            if (pumpWarningValue.type.equals(code)) {
                return pumpWarningValue;
            }
        }
        return null;
    }
}
