package com.gizwits.lease.dms.dto;

import lombok.Data;

/**
 * dms首页数据 电池状态分布扇形图
 */
@Data
public class BatteryFanChartDto {

    public BatteryFanChartDto(){}
    public BatteryFanChartDto(String titleName, Integer batteryNumber, String proportion) {
        this.titleName = titleName;
        this.batteryNumber = batteryNumber;
        Proportion = proportion;
    }

    /** 标题名 */
    private String titleName;

    /** 电池数 */
    private Integer batteryNumber;

    /** 百分比 */
    private String Proportion;

    public String getTitleName() {
        return titleName;
    }

    public void setTitleName(String titleName) {
        this.titleName = titleName;
    }

    public Integer getBatteryNumber() {
        return batteryNumber;
    }

    public void setBatteryNumber(Integer batteryNumber) {
        this.batteryNumber = batteryNumber;
    }

    public String getProportion() {
        return Proportion;
    }

    public void setProportion(String proportion) {
        Proportion = proportion;
    }
}
