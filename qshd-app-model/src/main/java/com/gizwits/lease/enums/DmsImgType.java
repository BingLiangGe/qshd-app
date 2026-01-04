package com.gizwits.lease.enums;

public enum DmsImgType {
    PURCHASE(0, "采购"),
    WAREHOUSING(1, "入库"),
    OUT_OF_STOCK(2, "出库"),
    RETURN_GOODS(3,"退货")
    ;

    private int type;

    private String name;

    DmsImgType(int type, String name) {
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
