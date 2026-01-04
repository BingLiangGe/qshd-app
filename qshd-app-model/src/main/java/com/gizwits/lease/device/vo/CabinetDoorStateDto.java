package com.gizwits.lease.device.vo;

import io.swagger.annotations.ApiModelProperty;

import java.math.BigDecimal;

public class CabinetDoorStateDto {

    @ApiModelProperty("电池柜设备序列号")
    private String cabinetSno;

    @ApiModelProperty("柜门序号")
    private Integer serial;

    /**
     * @see com.gizwits.lease.enums.CabinetStatus
     */
    @ApiModelProperty("状态")
    private Integer status;

    @ApiModelProperty("电池sn")
    private String sn;

    @ApiModelProperty("电池剩余电量 单位:%")
    private BigDecimal power;

    @ApiModelProperty("门锁状态")
    private Integer doorLock;

    @ApiModelProperty("电池锁状态")
    private Integer batteryLock;

    public Integer getDoorLock() {
        return doorLock;
    }

    public void setDoorLock(Integer doorLock) {
        this.doorLock = doorLock;
    }

    public Integer getBatteryLock() {
        return batteryLock;
    }

    public void setBatteryLock(Integer batteryLock) {
        this.batteryLock = batteryLock;
    }

    public String getCabinetSno() {
        return cabinetSno;
    }

    public void setCabinetSno(String cabinetSno) {
        this.cabinetSno = cabinetSno;
    }

    public Integer getSerial() {
        return serial;
    }

    public void setSerial(Integer serial) {
        this.serial = serial;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getSn() {
        return sn;
    }

    public void setSn(String sn) {
        this.sn = sn;
    }

    public BigDecimal getPower() {
        return power;
    }

    public void setPower(BigDecimal power) {
        this.power = power;
    }
}
