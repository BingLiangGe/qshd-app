package com.gizwits.lease.cabinet.enums;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.cabinet.enums
 * @Author: Micheal.chen
 * @CreateTime: 2019-05-08 10:12
 * @Description: //0 柜子自己禁用上报  1 业务后台控制禁用上报
 */
public enum CabinetDoorConfigCtrlFrom {

    FROM_CABINET(0, "柜子自己禁用上报"),
    FROM_SERVER(1, "业务后台控制上报"),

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

    CabinetDoorConfigCtrlFrom(Integer type, String desc) {

        this.type = type;
        this.desc = desc;
    }

    public static CabinetDoorConfigCtrlFrom get(Integer code) {
        for (CabinetDoorConfigCtrlFrom cabinetDoorConfigCtrlFrom : values()) {
            if (cabinetDoorConfigCtrlFrom.type.equals(code)) {
                return cabinetDoorConfigCtrlFrom;
            }
        }
        return null;
    }
}
