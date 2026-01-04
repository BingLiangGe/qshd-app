package com.gizwits.lease.device.entity.dto;

/**
 *  Pin 码换电，电池的sn校验
 */
public class DeviceBatteryDto {

    private String cabinetMac;

    private Integer pinKey;

    public String getCabinetMac() {
        return cabinetMac;
    }

    public void setCabinetMac(String cabinetMac) {
        this.cabinetMac = cabinetMac;
    }

    public Integer getPinKey() {
        return pinKey;
    }

    public void setPinKey(Integer pinKey) {
        this.pinKey = pinKey;
    }
}
