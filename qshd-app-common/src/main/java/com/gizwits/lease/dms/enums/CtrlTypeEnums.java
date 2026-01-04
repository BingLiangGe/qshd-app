package com.gizwits.lease.dms.enums;

public enum CtrlTypeEnums {
    OP_DOOR(1,"开仓"),
    ADD_BAT(2, "添加电池"),
    GET_BAT(3, "取出电池"),
    WAREHOUSING(4,"入库"),
    OUT_OF_STOCK(5,"出库"),
    OP_DOOR_BATCH(6,"批量开仓")
    ;

    private Integer code;
    private String desc;

    private CtrlTypeEnums(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return this.code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getDesc() {
        return this.desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
}
