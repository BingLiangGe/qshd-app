package com.gizwits.lease.dms.dto;

import lombok.Data;

/**
 * dms首页数据 电池状态分布扇形图
 */
@Data
public class DepreciationBatteryDto {

    /** 月份 */
    private Integer month;

    /** 数量 */
    private Integer number;

    public Integer getMonth() {
        return month;
    }

    public void setMonth(Integer month) {
        this.month = month;
    }

    public Integer getNumber() {
        return number;
    }

    public void setNumber(Integer number) {
        this.number = number;
    }
}
