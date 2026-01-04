package com.gizwits.lease.device.entity.dto;

import java.io.Serializable;

/**
 * Description:
 * User: yinhui
 * Date: 2018-02-28
 */
public class UserBindDeviceDto implements Serializable{

    private String mac;

    // private Integer isManager=1;

    public String getMac() { return mac; }

    public void setMac(String mac) { this.mac = mac; }
    //
    // public Integer getIsManager() {
    //     return isManager;
    // }
    //
    // public void setIsManager(Integer isManager) {
    //     this.isManager = isManager;
    // }
}
