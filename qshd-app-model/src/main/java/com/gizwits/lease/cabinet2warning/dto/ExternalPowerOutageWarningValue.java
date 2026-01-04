package com.gizwits.lease.cabinet2warning.dto;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.cabinet2warning.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-05-23 17:42
 * @Description: ${Description}
 */
public enum ExternalPowerOutageWarningValue {
    AC_CONTACTOR(0, "交流接触器触发断电!"),
    TRIP_UNIT(1, "脱扣器触发断电!"),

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

    ExternalPowerOutageWarningValue(Integer type, String desc) {

        this.type = type;
        this.desc = desc;
    }

    public static ExternalPowerOutageWarningValue get(Integer code) {
        for (ExternalPowerOutageWarningValue externalPowerOutageWarningValue : values()) {
            if (externalPowerOutageWarningValue.type.equals(code)) {
                return externalPowerOutageWarningValue;
            }
        }
        return null;
    }
}
