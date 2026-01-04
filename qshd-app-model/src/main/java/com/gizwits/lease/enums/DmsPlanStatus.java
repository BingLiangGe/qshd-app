package com.gizwits.lease.enums;

public enum DmsPlanStatus {
    STAY(0, "待审批"),
    PASS(1, "审批通过"),
    NOT_PASS(2, "审批不通过"),
    COMPLETED(3,"已完成");

    private int type;

    private String name;

    DmsPlanStatus(int type, String name) {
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
