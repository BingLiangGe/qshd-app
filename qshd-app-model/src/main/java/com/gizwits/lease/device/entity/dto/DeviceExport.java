package com.gizwits.lease.device.entity.dto;

/**
 * Description:
 * User: yinhui
 * Date: 2018-01-19
 */
public class DeviceExport {

    private String mac;

    public DeviceExport(String mac) {
        this.mac = mac;
    }

    public String getMac() {
        return mac;
    }

    public void setMac(String mac) {
        this.mac = mac;
    }
}
