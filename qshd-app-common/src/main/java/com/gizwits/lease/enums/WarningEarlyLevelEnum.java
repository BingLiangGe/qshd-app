package com.gizwits.lease.enums;

/**
 * 电池预警级别
 *
 * @author lilh
 * @date 2017/7/15 17:49
 */
public enum WarningEarlyLevelEnum {

    ONE(1, "常规"),
    TWO(2, "低风险"),
    Three(3, "高风险"),
    Four(4, "事故"),;

    private Integer code;

    private String desc;

    WarningEarlyLevelEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static WarningEarlyLevelEnum get(Integer code) {
        for (WarningEarlyLevelEnum type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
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
