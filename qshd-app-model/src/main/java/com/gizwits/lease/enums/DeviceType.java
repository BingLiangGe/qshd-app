package com.gizwits.lease.enums;

/**
 * @author yuqing
 * @date 2018-04-17
 */
public enum DeviceType {
    NORMAL(0, "普通设备"),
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
