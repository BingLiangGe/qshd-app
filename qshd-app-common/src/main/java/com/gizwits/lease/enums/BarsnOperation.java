package com.gizwits.lease.enums;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-07-03 17:17
 * @Description: 柜子电池快照操作数据来源
 */
public enum  BarsnOperation {

    BORROW_ORDER_SOURCE(0, "借电上报"),
    RETURN_ORDER_SOURCE(1, "还电上报"),
    ASSISTANT_OPERATER_SOURCE(2, "运营助手操作上报"),
    QUERY_ALL_CABINET(3, "整柜查询上报"),
    TIMING_CABINET_SOURCE(4,"柜子定时上报"),
    PASSWORD_CABINET_SOURCE(5,"密码操作上报"),
            ;
    Integer code;
    String desc;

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

    BarsnOperation(Integer code, String desc) {

        this.code = code;
        this.desc = desc;
    }

    public static BarsnOperation get(Integer code) {
        for (BarsnOperation type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }
}
