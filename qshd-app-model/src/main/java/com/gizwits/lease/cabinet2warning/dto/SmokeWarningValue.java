package com.gizwits.lease.cabinet2warning.dto;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.cabinet2warning.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-05-23 17:36
 * @Description: ${Description}
 */
public enum SmokeWarningValue {

    OFF(0, "未触发烟感!"),
    ON(1, "触发了烟感!"),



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

    SmokeWarningValue(Integer type, String desc) {

        this.type = type;
        this.desc = desc;
    }

    public static SmokeWarningValue get(Integer code) {
        for (SmokeWarningValue smokeWarningValue : values()) {
            if (smokeWarningValue.type.equals(code)) {
                return smokeWarningValue;
            }
        }
        return null;
    }
}
