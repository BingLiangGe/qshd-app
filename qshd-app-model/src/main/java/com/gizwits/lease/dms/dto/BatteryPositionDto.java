package com.gizwits.lease.dms.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * dms首页数据 电池地理位置列表
 */
@Data
public class BatteryPositionDto {

    /** 地区 */
    private String city;

    /**
     * 电池数量
     */
    private Integer batteryCount;

    /**
     * 占比
     */
    private String ratio;

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public Integer getBatteryCount() {
        return batteryCount;
    }

    public void setBatteryCount(Integer batteryCount) {
        this.batteryCount = batteryCount;
    }

    public String getRatio() {
        return ratio;
    }

    public void setRatio(String ratio) {
        this.ratio = ratio;
    }
}
