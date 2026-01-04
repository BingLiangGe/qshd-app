package com.gizwits.lease.order.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.gizwits.lease.product.dto.ProductServiceModeDetailForAppDto;
import io.swagger.annotations.ApiModelProperty;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Created by zhl on 2017/9/8.
 */
public class AppOrderDetailVo {
    private String orderNo;

    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date ctime;

    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date payTime;

    private Double money;

    @ApiModelProperty("卡券优惠金额")
    private BigDecimal cardDiscount;

    private String username;
    private String payType;
    private String deviceName;
    private String sno;
    private String mac;
    private String serviceName;
    private String launchName;
    private String operatorName;
    private String unit;
    private Double duration;
    private Integer statusCode;
    private String status;
    /**
     * 博力威电池
     */
    private Integer batteryOnlineStatus;
    private String batteryMac;
    private String batterySno;
    private String barCode;

    private Integer serviceId;

    public Integer getBatteryOnlineStatus() {
        return batteryOnlineStatus;
    }

    public void setBatteryOnlineStatus(Integer batteryOnlineStatus) {
        this.batteryOnlineStatus = batteryOnlineStatus;
    }

    public String getBatterySno() {
        return batterySno;
    }

    public void setBatterySno(String batterySno) {
        this.batterySno = batterySno;
    }

    public String getBarCode() {
        return barCode;
    }

    public void setBarCode(String barCode) {
        this.barCode = barCode;
    }

    public Integer getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(Integer statusCode) {
        this.statusCode = statusCode;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public Double getDuration() {
        return duration;
    }

    public void setDuration(Double duration) {
        this.duration = duration;
    }

    private ProductServiceModeDetailForAppDto serviceDetail;

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public Date getCtime() {
        return ctime;
    }

    public void setCtime(Date ctime) {
        this.ctime = ctime;
    }

    public Date getPayTime() {
        return payTime;
    }

    public void setPayTime(Date payTime) {
        this.payTime = payTime;
    }

    public Double getMoney() {
        return money;
    }

    public void setMoney(Double money) {
        this.money = money;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPayType() {
        return payType;
    }

    public void setPayType(String payType) {
        this.payType = payType;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName;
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

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public String getLaunchName() {
        return launchName;
    }

    public void setLaunchName(String launchName) {
        this.launchName = launchName;
    }

    public String getOperatorName() {
        return operatorName;
    }

    public void setOperatorName(String operatorName) {
        this.operatorName = operatorName;
    }

    public Integer getServiceId() { return serviceId; }

    public void setServiceId(Integer serviceId) { this.serviceId = serviceId; }

    public ProductServiceModeDetailForAppDto getServiceDetail() {
        return serviceDetail;
    }

    public void setServiceDetail(ProductServiceModeDetailForAppDto serviceDetail) {
        this.serviceDetail = serviceDetail;
    }

    public BigDecimal getCardDiscount() {
        return cardDiscount;
    }

    public void setCardDiscount(BigDecimal cardDiscount) {
        this.cardDiscount = cardDiscount;
    }

	public void setBatteryMac(String batteryMac) {
		this.batteryMac = batteryMac;
	}

	public String getBatteryMac() {
		return batteryMac;
	}
}
