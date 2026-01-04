package com.gizwits.lease.cabinet.enums;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.cabinet.enums
 * @Author: Micheal.chen
 * @CreateTime: 2019-03-13 19:42
 * @Description: ${Description}
 */
public enum OrderQrCodeType {

    BORROW_CODE(0, "借电"),
    RETURN_CODE(1, "还电"),
    EXCHANGE_CODE(2, "换电"),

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

    OrderQrCodeType(Integer type, String desc) {

        this.type = type;
        this.desc = desc;
    }

    public static OrderQrCodeType get(Integer code) {
        for (OrderQrCodeType orderQrCodeType : values()) {
            if (orderQrCodeType.type.equals(code)) {
                return orderQrCodeType;
            }
        }
        return null;
    }
}
