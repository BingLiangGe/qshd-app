package com.gizwits.lease.order.dto;

import com.baomidou.mybatisplus.annotations.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.gizwits.boot.base.Constants;
import com.gizwits.lease.product.vo.AppProductServiceDetailVo;

import java.io.Serializable;
import java.util.Date;

/**
 * 微信订单列表dto
 * Created by yinhui on 2017/7/28.
 */

public class WXOrderListDto implements Serializable {
    private String orderNo;
    /**
     * 设备电池柜序列号
     */
    private String deviceSno;
    /**
     * 设备电池柜名称（租借地点）
     */
    private String deviceName;
    /**
     * 设备电池柜投放地点
     */
    private String deviceArea;
    /**
     * 电池条码
     */
    private String barCode;
    /**
     * 收费模式名称
     */
    private String serviceModeName;
    /**
     * 租赁时长
     */
    private String duration;

    /**
     * 应付租金
     */
    private Double shouldPayMoney;
    /**
     * 实付租金
     */
    private Double payMoney;
    /**
     * 支付方式
     */
    private String payType;
    /**
     * 租借时间
     */
    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    private Date rentalTime;
    /**
     * 归还时间
     */
    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    private Date reTurnTime;
    /**
     * 归还地点
     */
    private String returnPlace;

    /**
     * 电池设备
     */
    private String batterySno;
    private String batteryMac;
    private Integer batteryOnlineStatus;

    /**
    *订单状态
     */
    private String status;
    private Integer statusCode;
    private String workingMode;

    private Double price;

    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    private Date payTime;
    private AppProductServiceDetailVo appProductServiceDetailVo;

    /**
     * 下单时间（租借时间）
     */
    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    private Date ctime;

    public AppProductServiceDetailVo getAppProductServiceDetailVo() {
        return appProductServiceDetailVo;
    }

    public void setAppProductServiceDetailVo(AppProductServiceDetailVo appProductServiceDetailVo) {
        this.appProductServiceDetailVo = appProductServiceDetailVo;
    }

    public Integer getBatteryOnlineStatus() {
        return batteryOnlineStatus;
    }

    public void setBatteryOnlineStatus(Integer batteryOnlineStatus) {
        this.batteryOnlineStatus = batteryOnlineStatus;
    }

    public String getBarCode() {
        return barCode;
    }

    public void setBarCode(String barCode) {
        this.barCode = barCode;
    }

    public Date getPayTime() {
        return payTime;
    }

    public void setPayTime(Date payTime) {
        this.payTime = payTime;
    }

    public String getWorkingMode() {
        return workingMode;
    }

    public void setWorkingMode(String workingMode) {
        this.workingMode = workingMode;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public String getDeviceSno() {
        return deviceSno;
    }

    public void setDeviceSno(String deviceSno) {
        this.deviceSno = deviceSno;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName;
    }

    public String getDeviceArea() {
        return deviceArea;
    }

    public void setDeviceArea(String deviceArea) {
        this.deviceArea = deviceArea;
    }

    public String getServiceModeName() {
        return serviceModeName;
    }

    public void setServiceModeName(String serviceModeName) {
        this.serviceModeName = serviceModeName;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public Double getShouldPayMoney() {
        return shouldPayMoney;
    }

    public void setShouldPayMoney(Double shouldPayMoney) {
        this.shouldPayMoney = shouldPayMoney;
    }

    public Double getPayMoney() {
        return payMoney;
    }

    public void setPayMoney(Double payMoney) {
        this.payMoney = payMoney;
    }

    public String getPayType() {
        return payType;
    }

    public void setPayType(String payType) {
        this.payType = payType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(Integer statusCode) {
        this.statusCode = statusCode;
    }

    public Date getCtime() {
        return ctime;
    }

    public void setCtime(Date ctime) {
        this.ctime = ctime;
    }

    public Date getRentalTime() { return rentalTime; }

    public void setRentalTime(Date rentalTime) { this.rentalTime = rentalTime; }

    public Date getReTurnTime() { return reTurnTime; }

    public void setReTurnTime(Date reTurnTime) { this.reTurnTime = reTurnTime; }

    public String getReturnPlace() { return returnPlace; }

    public void setReturnPlace(String returnPlace) { this.returnPlace = returnPlace; }

    public String getBatterySno() { return batterySno; }

    public void setBatterySno(String batterySno) { this.batterySno = batterySno; }

	public void setBatteryMac(String batteryMac) {
		this.batteryMac = batteryMac;
	}

	public String getBatteryMac() {
		return batteryMac;
	}
}
