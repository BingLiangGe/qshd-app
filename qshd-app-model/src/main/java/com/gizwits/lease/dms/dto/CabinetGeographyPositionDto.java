package com.gizwits.lease.dms.dto;

import lombok.Data;

import java.math.BigDecimal;


@Data
public class CabinetGeographyPositionDto {

    private String mac;
    /** 柜子名 */
    private String name;
    /**
     * 柜门数量
     */
    private Integer doors;
    /** 在线状态 */
    private Integer onlineStatus;
    /** 经度 */
    private String lng;
    /** 纬度 */
    private String lat;

    public String getMac() {
        return mac;
    }

    public void setMac(String mac) {
        this.mac = mac;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getDoors() {
        return doors;
    }

    public void setDoors(Integer doors) {
        this.doors = doors;
    }

    public Integer getOnlineStatus() {
        return onlineStatus;
    }

    public void setOnlineStatus(Integer onlineStatus) {
        this.onlineStatus = onlineStatus;
    }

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
