package com.gizwits.lease.device.entity.dto;

/**
 * @author yuqing
 * @date 2018-04-18
 */
public class DeviceExtBatteryUploadDto {

    private String sno;

    private String mac;

    private String barCode;

    public String getMac() {
        return mac;
    }

    public void setMac(String mac) {
        this.mac = mac;
    }

    public String getBarCode() {
        return barCode;
    }

    public void setBarCode(String barCode) {
        this.barCode = barCode;
    }

    public String getSno() {
        return sno;
    }

    public void setSno(String sno) {
        this.sno = sno;
    }
}
