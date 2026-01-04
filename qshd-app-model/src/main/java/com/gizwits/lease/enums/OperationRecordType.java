package com.gizwits.lease.enums;

import java.util.Map;

public enum OperationRecordType {
    ENABLE(0, "启用"),
    PROHIBIT(1, "禁用"),
    OPEN_DOOR(4, "开空仓"),
    CHARGE_DOOR_ENABLE(5,"启用仓门用且开启充电"),
    CHARGE_DOOR_DISENABLE(6,"禁用仓门且关闭充电"),
    CHARGE_OPEN(7,"开启充电"),
    CHARGE_OFF(8,"关闭充电"),
    TAKE(9,"取电池"),
    GET_PASSWORD(10,"申请密码")

    ;

    private Integer code;

    private String desc;

    private static Map<Integer, String> codeToDesc;

    OperationRecordType(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public static String getDesc(Integer code) {
        return codeToDesc.get(code);
    }
}
