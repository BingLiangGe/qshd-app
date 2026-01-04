package com.gizwits.lease.dms.dto;

import lombok.Data;

import java.util.Objects;

/**
 * dms首页数据 电池状态分布折线图数据
 */
@Data
public class BatteryStateDto {

    /**
     * 电池数量
     */
    private Object count;

    /**
     * 时间串
     */
    private String time;

    public Object getCount() {
        return count;
    }

    public void setCount(Object count) {
        this.count = count;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }
}
