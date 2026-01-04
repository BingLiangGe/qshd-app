package com.gizwits.lease.enums;

public enum DmsReceiveType {
    TOTAL_WAREHOUSING(0, "总仓入库"),
    SUB_WAREHOUSING(1, "分仓入库"),
    RETURN_MAIN_WAREHOUSE(2, "总仓返厂"),
    SEPARATE_WAREHOUSES_RETURN_FACTORIES(3,"分仓返厂"),
    FIRST_WAREHOUSING(4,"首次入库"),
    ;

    private int type;

    private String name;

    DmsReceiveType(int type, String name) {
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
