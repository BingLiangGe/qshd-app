package com.gizwits.lease.cabinet.enums;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.cabinet.enums
 * @Author: Micheal.chen
 * @CreateTime: 2019-03-14 14:18
 * @Description: ${Description}
 */
public enum  OrderQrCodeStatus {

//    1:用户领用，2:已消费，3:过期

    ALREADYUSED(1,"已领用"),
    CONSUMED(2,"已消费"),
    EXPIRED(3,"已过期")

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

    OrderQrCodeStatus(Integer type, String desc) {

        this.type = type;
        this.desc = desc;
    }

    public static OrderQrCodeStatus get(Integer code) {
        for (OrderQrCodeStatus qrCodeStatus : values()) {
            if (qrCodeStatus.type.equals(code)) {
                return qrCodeStatus;
            }
        }
        return null;
    }
}
