package com.gizwits.lease.device.entity.dto;

import com.gizwits.lease.device.entity.Device;

/**
 * @author yuqing
 * @date 2018-04-17
 */
public class DeviceExtCabinetUploadDto extends Device {

    private String governmentArea;

    private String address;

    public String getGovernmentArea() {
        return governmentArea;
    }

    public void setGovernmentArea(String governmentArea) {
        this.governmentArea = governmentArea;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
