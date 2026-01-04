package com.gizwits.lease.device.entity.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 设备列表展示dto
 * Created by yinhui on 2017/7/26.
 */
public class DeviceShowDto implements Serializable{
    private String sno;
    private String mac;
    private String name;
    private String product;
    private String launchArea;
    private String serviceMode;
    private Date   lastOnLineTime;
    private String status;
    private String onlineStatus;
    private String workStatusDesc;
    
    private Integer workStatus;
    private String gizDid;

    private String province;
    private String city;
    private String area;
    private String address;


    /** 所属运营商 */
    private String belongOperatorName;

    /**
     * 激活状态 0未激活 1已激活
     */
    private Integer activateStatus;
    private String activateStatusDesc;

    private Integer borrowBarValue;

    private Boolean lock;

    /**
     * 博力威门数量
     */
    private Integer doors;

    /**
     * 经度
     */
    private BigDecimal longitude;
    /**
     * 纬度
     */
    private BigDecimal latitude;

    private Integer cityId;

    private String personLable;

    public Integer getBorrowBarValue() {
        return borrowBarValue;
    }

    public void setBorrowBarValue(Integer borrowBarValue) {
        this.borrowBarValue = borrowBarValue;
    }

    public Boolean getLock() {
        return lock;
    }

    public void setLock(Boolean lock) {
        this.lock = lock;
    }

    public String getGizDid() {
        return gizDid;
    }

    public void setGizDid(String gizDid) {
        this.gizDid = gizDid;
    }

    public String getSno() {
        return sno;
    }

    public void setSno(String sno) {
        this.sno = sno;
    }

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

    public String getProduct() {
        return product;
    }

    public void setProduct(String product) {
        this.product = product;
    }

    public String getLaunchArea() {
        return launchArea;
    }

    public void setLaunchArea(String launchArea) {
        this.launchArea = launchArea;
    }

    public String getServiceMode() {
        return serviceMode;
    }

    public void setServiceMode(String serviceMode) {
        this.serviceMode = serviceMode;
    }

    public Date getLastOnLineTime() {
        return lastOnLineTime;
    }

    public void setLastOnLineTime(Date lastOnLineTime) {
        this.lastOnLineTime = lastOnLineTime;
    }

    public String getStatus() {return status;}

    public void setStatus(String status) {this.status = status;}

    public String getOnlineStatus() {
        return onlineStatus;
    }

    public void setOnlineStatus(String onlineStatus) {
        this.onlineStatus = onlineStatus;
    }

    public String getBelongOperatorName() {
        return belongOperatorName;
    }

    public void setBelongOperatorName(String belongOperatorName) {
        this.belongOperatorName = belongOperatorName;
    }

    public String getWorkStatusDesc() {return workStatusDesc;}

    public void setWorkStatusDesc(String workStatusDesc) {this.workStatusDesc = workStatusDesc;}

    public Integer getWorkStatus() {
        return workStatus;
    }

    public void setWorkStatus(Integer workStatus) {
        this.workStatus = workStatus;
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

    public Integer getDoors() {
        return doors;
    }

    public void setDoors(Integer doors) {
        this.doors = doors;
    }

    public BigDecimal getLongitude() {
        return longitude;
    }

    public void setLongitude(BigDecimal longitude) {
        this.longitude = longitude;
    }

    public BigDecimal getLatitude() {
        return latitude;
    }

    public void setLatitude(BigDecimal latitude) {
        this.latitude = latitude;
    }

    public Integer getCityId() {
        return cityId;
    }

    public void setCityId(Integer cityId) {
        this.cityId = cityId;
    }

    public String getPersonLable() {
        return personLable;
    }

    public void setPersonLable(String personLable) {
        this.personLable = personLable;
    }
}
