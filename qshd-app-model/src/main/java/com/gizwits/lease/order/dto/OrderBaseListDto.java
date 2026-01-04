package com.gizwits.lease.order.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.gizwits.boot.base.Constants;
import io.swagger.annotations.ApiModelProperty;

/**
 * Created by yinhui on 2017/7/20.
 */
public class OrderBaseListDto implements Serializable{


    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date ctime;

    /** 订单号 */
    private String orderNo;

    /** 用户昵称 */
    private String userName;

    /** 投放点名称 */
    private String deviceLaunchArea;

    /** 设备名称 */
    private String deviceName;

    /** 对应设备序列号 **/
    private String sno;

    /** 设备mac */
    private String deviceMac;

    /** 支付费用 */
    private Double pay;

    /** 支付时间 */
    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    private Date payTime;

    /** 服务方式id */
    private String payType;

    /** 收费模式 **/
    private Integer service_mode_id;

    /** 收费名称 */
    private String serviceMode;

    /** 状态 */
    private Integer status;

    /** 异常原因 */
    private Integer abnormalReason;

    @ApiModelProperty("卡券优惠金额")
    private BigDecimal cardDiscount;

    /** 用户手机 */
    private String mobile;

    private Integer agentId;
    /**
     * 订单类型
     **/
    private Integer orderType;
    /**
     * battery code
     */
    private String barSn;

    /** 租借时间 */
    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    private Date rentalTime;

    private String  remark;


    private String returnCabinetName;

    private String rentalCabinetMac;

    private String rentalCabinetName;

    private Integer userId;

    /** 租借时长（分钟） */
    private Double rentalDuration;

    /** 归还时间 */
    private Date returnTime;

    public Double getRentalDuration() {
        return rentalDuration;
    }

    public void setRentalDuration(Double rentalDuration) {
        this.rentalDuration = rentalDuration;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }


    public String getDeviceName() {
        return deviceName;
    }

    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public Integer getAbnormalReason() {
        return abnormalReason;
    }

    public void setAbnormalReason(Integer abnormalReason) {
        this.abnormalReason = abnormalReason;
    }

    public Date getCtime() { return ctime; }

    public void setCtime(Date ctime) { this.ctime = ctime; }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getDeviceLaunchArea() {
        return deviceLaunchArea;
    }

    public void setDeviceLaunchArea(String deviceLaunchArea) {
        this.deviceLaunchArea = deviceLaunchArea;
    }

    public String getSno() {
        return sno;
    }

    public void setSno(String sno) {
        this.sno = sno;
    }

    public String getDeviceMac() {
        return deviceMac;
    }

    public void setDeviceMac(String deviceMac) {
        this.deviceMac = deviceMac;
    }

    public Double getPay() {
        return pay;
    }

    public void setPay(Double pay) {
        this.pay = pay;
    }

    public Date getPayTime() {
        return payTime;
    }

    public void setPayTime(Date payTime) {
        this.payTime = payTime;
    }

    public String getPayType() {
        return payType;
    }

    public void setPayType(String payType) {
        this.payType = payType;
    }

    public Integer getService_mode_id() {
        return service_mode_id;
    }

    public void setService_mode_id(Integer service_mode_id) {
        this.service_mode_id = service_mode_id;
    }

    public String getServiceMode() {
        return serviceMode;
    }

    public void setServiceMode(String serviceMode) {
        this.serviceMode = serviceMode;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public BigDecimal getCardDiscount() {
        return cardDiscount;
    }

    public void setCardDiscount(BigDecimal cardDiscount) {
        this.cardDiscount = cardDiscount;
    }

    public void setBarSn(String barSn) {
        this.barSn = barSn;
    }

    public String getBarSn() {
        return barSn;
    }

    public void setRentalTime(Date rentalTime) {
        this.rentalTime = rentalTime;
    }

    public Date getRentalTime() {
        return rentalTime;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getRemark() {
        return remark;
    }

    public Integer getAgentId() {
        return agentId;
    }

    public void setAgentId(Integer agentId) {
        this.agentId = agentId;
    }

    public Integer getOrderType() {
        return orderType;
    }

    public void setOrderType(Integer orderType) {
        this.orderType = orderType;
    }

    public void setReturnCabinetName(String returnCabinetName) {
        this.returnCabinetName = returnCabinetName;
    }

    public String getReturnCabinetName() {
        return returnCabinetName;
    }

    public void setRentalCabinetMac(String rentalCabinetMac) {
        this.rentalCabinetMac = rentalCabinetMac;
    }

    public void setRentalCabinetName(String rentalCabinetName) {
        this.rentalCabinetName = rentalCabinetName;
    }

    public String getRentalCabinetMac() {
        return rentalCabinetMac;
    }

    public String getRentalCabinetName() {
        return rentalCabinetName;
    }

    public Date getReturnTime() {
        return returnTime;
    }

    public void setReturnTime(Date returnTime) {
        this.returnTime = returnTime;
    }

}
