package com.gizwits.lease.dms.enums;

/**
 * @BelongsProject: dms
 * @BelongsPackage: com.qshd.dms.enums
 * @Author: Micheal.chen
 * @CreateTime: 2019-01-14 13:56
 * @Description: ${Description}
 */
public enum DeviceType {
    CABINET(1, "电池柜"),
    BATTERY(2, "电池");

    private int type;

    private String name;

    DeviceType(int type, String name) {
        this.type = type;
        this.name = name;
    }

    public int getType() {
        return type;
    }

    public String getName() {
        return name;
    }
}
