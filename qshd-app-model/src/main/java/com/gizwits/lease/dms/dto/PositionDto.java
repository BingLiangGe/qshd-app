package com.gizwits.lease.dms.dto;

import lombok.Data;

/**
 * dms首页数据 电池状态分布扇形图
 */
@Data
public class PositionDto {

    /** 经度 */
    private String lng;

    /** 纬度 */
    private String lat;

    public String getLng() {
        return lng;
    }

    public void setLng(String lng) {
        this.lng = lng;
    }

    public String getLat() {
        return lat;
    }

    public void setLat(String lat) {
        this.lat = lat;
    }
}
