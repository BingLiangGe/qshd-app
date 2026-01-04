package com.gizwits.lease.enums;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.enums
 * @Author: Micheal.chen
 * @CreateTime: 2018-12-16 20:20
 * @Description: ${Description}
 */

public enum PinKeyExChangeType {
    CHECK_PINKEY(0, "PIN码在线换电需要校验"),
    UNCHECK_PINKEY(1, "PIN码在线换电不需要校验");

    Integer code;
    String desc;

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

    PinKeyExChangeType(Integer code, String desc) {

        this.code = code;
        this.desc = desc;
    }

    public static PinKeyExChangeType get(Integer code) {
        for (PinKeyExChangeType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }
}

