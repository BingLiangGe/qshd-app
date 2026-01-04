package com.gizwits.lease.cabinet.enums;

/**
 * @Author: zhousy
 * @CreateTime: 2020-05-27 11:04
 * @Description:
 */
public enum OtaForceType {

    NOT_FORCE(0, "不强制"),
    FORCE(1, "强制"),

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

    OtaForceType(Integer type, String desc) {

        this.type = type;
        this.desc = desc;
    }

    public static OtaForceType get(Integer code) {
        for (OtaForceType otaRuleType : values()) {
            if (otaRuleType.type.equals(code)) {
                return otaRuleType;
            }
        }
        return null;
    }
}
