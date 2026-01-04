package com.gizwits.lease.cabinet2warning.dto;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.cabinet2warning.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-05-23 17:55
 * @Description: ${Description}
 */
public enum FrontDoorWarningValue {

    OFF(0, "关闭!"),
    ON(1, "打开!"),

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

    FrontDoorWarningValue(Integer type, String desc) {

        this.type = type;
        this.desc = desc;
    }

    public static FrontDoorWarningValue get(Integer code) {
        for (FrontDoorWarningValue frontDoorWarningValue : values()) {
            if (frontDoorWarningValue.type.equals(code)) {
                return frontDoorWarningValue;
            }
        }
        return null;
    }
}
