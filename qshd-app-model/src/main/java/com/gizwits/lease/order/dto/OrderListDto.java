package com.gizwits.lease.order.dto;

import java.io.Serializable;

/**
 * 订单列表dto
 * Created by yinhui on 2017/7/20.
 */
public class OrderListDto implements Serializable{
   private OrderBaseListDto orderBaseListDto;
   private  String orderStatus;
    private String orderTypeName;//订单类型名称  自定义展示根据状态返回
   private String deviceName;
   private String service_mode_unit;

    private String serviceModeType;

    private String payTypeDesc;

    private String abnormalReasonDesc;

    private String days;

    private String barCode;

    private String batteryMac;

    private String leaseLocation;

    private String returnCabinetName;

    public String getAbnormalReasonDesc() {
        return abnormalReasonDesc;
    }

    public void setAbnormalReasonDesc(String abnormalReasonDesc) {
        this.abnormalReasonDesc = abnormalReasonDesc;
    }

    public OrderBaseListDto getOrderBaseListDto() {
        return orderBaseListDto;
    }

    public void setOrderBaseListDto(OrderBaseListDto orderBaseListDto) {
        this.orderBaseListDto = orderBaseListDto;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }

    public String getPayTypeDesc() {
        return payTypeDesc;
    }

    public void setPayTypeDesc(String payTypeDesc) {
        this.payTypeDesc = payTypeDesc;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName;
    }

    public String getService_mode_unit() {
        return service_mode_unit;
    }

    public void setService_mode_unit(String service_mode_unit) {
        this.service_mode_unit = service_mode_unit;
    }

    public String getServiceModeType() {
        return serviceModeType;
    }

    public void setServiceModeType(String serviceModeType) {
        this.serviceModeType = serviceModeType;
    }

    public String getDays() {
        return days;
    }

    public void setDays(String days) {
        this.days = days;
    }

    public String getBarCode() {
        return barCode;
    }

    public void setBarCode(String barCode) {
        this.barCode = barCode;
    }

    public String getLeaseLocation() {
        return leaseLocation;
    }

    public void setLeaseLocation(String leaseLocation) {
        this.leaseLocation = leaseLocation;
    }

    public String getBatteryMac() {
        return batteryMac;
    }

    public void setBatteryMac(String batteryMac) {
        this.batteryMac = batteryMac;
    }

    public String getOrderTypeName() {
        return orderTypeName;
    }

    public void setOrderTypeName(String orderTypeName) {
        this.orderTypeName = orderTypeName;
    }

    public void setReturnCabinetName(String returnCabinetName) {
        this.returnCabinetName = returnCabinetName;
    }

    public String getReturnCabinetName() {
        return returnCabinetName;
    }
}
