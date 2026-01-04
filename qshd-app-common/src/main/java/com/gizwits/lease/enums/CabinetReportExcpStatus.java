package com.gizwits.lease.enums;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.enums
 * @Author: Micheal.chen
 * @CreateTime: 2019-01-25 14:03
 * @Description: ${Description}
 */
public enum CabinetReportExcpStatus {

    EXCEPTION(0, "异常"),
    NORMAL(1,"正常");

    private Integer code;

    private String desc;

    CabinetReportExcpStatus(Integer code, String desc) {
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
}
