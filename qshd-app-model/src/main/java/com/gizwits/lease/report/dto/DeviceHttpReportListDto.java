package com.gizwits.lease.report.dto;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 电池设备HTTP 定时上报
 * </p>
 *
 * @author fuzball
 * @since 2018-10-25
 */

public class DeviceHttpReportListDto implements Serializable{

    /**
     * 柜子mac地址
     */
    private String cabinetMac;
    /**
     * 柜子仓门
     */
    private List<DeviceCabinetDto> cabinet;
    /**
     * 仓门
     */
    private String Doors;
    /**
     * 电池设备条码
     */
    private String barcode;

    public String getCabinetMac() {
        return cabinetMac;
    }

    public void setCabinetMac(String cabinetMac) {
        this.cabinetMac = cabinetMac;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    public String getDoors() {
        return Doors;
    }

    public void setDoors(String doors) {
        Doors = doors;
    }

    public List<DeviceCabinetDto> getCabinet() {
        return cabinet;
    }

    public void setCabinet(List<DeviceCabinetDto> cabinet) {
        this.cabinet = cabinet;
    }

}
