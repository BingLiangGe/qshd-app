package com.gizwits.lease.dms.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * dms首页数据 柜子地理位置
 */
@Data
public class GeographyPositionDto {

    private String sno;
    private String mac;
    /** 柜子名 */
    private String name;
    /** 经纬度 */
    private String center;
    /**
     * 柜门数量
     */
    private Integer doors;
    /**
     * 电池数据
     */
    private Integer batterys;
    /**
     * 可还电池数
     */
    private Integer repayAvail;
    /**
     * 可借电池数
     */
    private Integer borrowAvail;
    /** 在线状态 */
    private Integer onlineStatus;
    /** 电量 */
    private BigDecimal energy;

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

    public String getCenter() {
        return center;
    }

    public void setCenter(String center) {
        this.center = center;
    }

    public Integer getDoors() {
        return doors;
    }

    public void setDoors(Integer doors) {
        this.doors = doors;
    }

    public Integer getBatterys() {
        return batterys;
    }

    public void setBatterys(Integer batterys) {
        this.batterys = batterys;
    }

    public Integer getRepayAvail() {
        return repayAvail;
    }

    public void setRepayAvail(Integer repayAvail) {
        this.repayAvail = repayAvail;
    }

    public Integer getBorrowAvail() {
        return borrowAvail;
    }

    public void setBorrowAvail(Integer borrowAvail) {
        this.borrowAvail = borrowAvail;
    }

    public Integer getOnlineStatus() {
        return onlineStatus;
    }

    public void setOnlineStatus(Integer onlineStatus) {
        this.onlineStatus = onlineStatus;
    }

    public BigDecimal getEnergy() {
        return energy;
    }

    public void setEnergy(BigDecimal energy) {
        this.energy = energy;
    }
}
