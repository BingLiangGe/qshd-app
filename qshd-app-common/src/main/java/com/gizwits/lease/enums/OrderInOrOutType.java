package com.gizwits.lease.enums;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.enums
 * @Author: Micheal.chen
 * @CreateTime: 2019-04-13 11:03
 * @Description: ${Description}
 */

public enum OrderInOrOutType {

    RENTAL_ORDER(0, "借订单"),
    RETURN_ORDER(1, "归还订单"),

    ;
    Integer type;
    String desc;

    public void setType(Integer type) {
        this.type = type;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public Integer getType() {
        return type;
    }

    public String getDesc() {
        return desc;
    }

    OrderInOrOutType(Integer type, String desc) {

        this.type = type;
        this.desc = desc;
    }

    public static OrderInOrOutType get(Integer type) {
        for (OrderInOrOutType inOrOutType : values()) {
            if (inOrOutType.type.equals(type)) {
                return inOrOutType;
            }
        }
        return null;
    }
}
