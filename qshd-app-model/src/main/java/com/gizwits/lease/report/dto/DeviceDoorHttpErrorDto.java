package com.gizwits.lease.report.dto;


import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.Date;

/**
 * <p>
 * 柜子上报异常乱码条码的仓门，自动触发禁仓
 * </p>
 *
 * @author fuzball
 * @since 2020-3-17
 */
public class DeviceDoorHttpErrorDto {

    /**
     * 柜子mac
     */
    private String mac;
    /**
     * 柜子仓门
     */
    private Integer door = 0;
    /**
     * 电池条码
     */
    private String barcode = "";
    /**
     * 备注数据
     */
    private Object data = "";

    public String getMac() {
        return mac;
    }

    public void setMac(String mac) {
        this.mac = mac;
    }

    public Integer getDoor() {
        return door;
    }

    public void setDoor(Integer door) {
        this.door = door;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }
}
