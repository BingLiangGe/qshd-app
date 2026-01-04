package com.gizwits.lease.device.entity.dto;

import com.baomidou.mybatisplus.annotations.TableField;

import javax.xml.crypto.Data;

/**
 * @author yuqing
 * @date 2018-04-18
 */
public class DeviceExtBatteryDto extends DeviceBaseDto {
    /**
     * 电量
     */
    private Integer power;
    /**
     * 电池条码
     */
    @TableField("bar_code")
    private String barCode;

    private String province;

    private String city;

    private String area;

    private String address;

    private String cabinetSno;

    private String cabinetName;

    private Integer type;
    /**
     * 激活状态 1未激活 2已激活
     */
    private Integer activateStatus;
    private String activateStatusDesc;

    public Integer getPower() {
        return power;
    }

    public void setPower(Integer power) {
        this.power = power;
    }

    public String getBarCode() {
        return barCode;
    }

    public void setBarCode(String barCode) {
        this.barCode = barCode;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCabinetSno() {
        return cabinetSno;
    }

    public void setCabinetSno(String cabinetSno) {
        this.cabinetSno = cabinetSno;
    }

    public String getCabinetName() {
        return cabinetName;
    }

    public void setCabinetName(String cabinetName) {
        this.cabinetName = cabinetName;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public Integer getActivateStatus() {
        return activateStatus;
    }

    public void setActivateStatus(Integer activateStatus) {
        this.activateStatus = activateStatus;
    }

    public String getActivateStatusDesc() {
        return activateStatusDesc;
    }

    public void setActivateStatusDesc(String activateStatusDesc) {
        this.activateStatusDesc = activateStatusDesc;
    }
}
