package com.gizwits.lease.enums;

public enum  DmsRecevieStatus {
    TO_BO_CONFIRMED (0, "待确认"),
    CONFIRMED(1, "已确认"),
            ;

    private int type;

    private String name;

    DmsRecevieStatus(int type, String name) {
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
