package com.gizwits.lease.order.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceLaunchArea;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.product.entity.ProductServiceMode;
import com.gizwits.lease.product.vo.AppProductServiceDetailVo;
import com.gizwits.lease.product.vo.ProductServiceDetailVo;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @Author fuzball
 * @Description  订单前端展示数据优化
 * @Date 2019/12/5 15:43
 * @Param
 * @return
 **/
public class AppOrderVo {
    //创建时间
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date ctime;
    //支付时间
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date payTime;
    //订单号
    private String orderNo;
    //柜子设备sno
    private String sno;
    //柜子设备地址
    private String address;
    //private String duration;

    //private String unit;
    private BigDecimal payMoney;
    //订单状态
    private Integer orderStatus;
    //用户昵称
    private String username;
    //柜子设备名称
    private String deviceName;
    //支付类型
    private String paytype;
    //柜子设备Mac
    private String mac;
    //柜子租借地点
    private String deviceLaunchName;
    //柜子工作状态
    private String workingMode;
    //订单状态码
    private Integer statusCode;
    //订单状态
    private String status;
    //private ProductServiceDetailVo serviceModeDetail;
    //private AppProductServiceDetailVo appServiceModeDetailDto;
    //电池设备sno
    private String batterySno;
    //电池设备Mac
    private String batteryMac;
    //电池在线状态  在线状态，1在线，2离线
    private Integer batteryOnlineStatus;
    //电池条码
    private String barCode;
    //电池电量
    private Integer batterySoc;

    public Integer getBatteryOnlineStatus() {
        return batteryOnlineStatus;
    }

    public void setBatteryOnlineStatus(Integer batteryOnlineStatus) {
        this.batteryOnlineStatus = batteryOnlineStatus;
    }

    public String getBatteryMac() {
        return batteryMac;
    }

    public void setBatteryMac(String batteryMac) {
        this.batteryMac = batteryMac;
    }

    public String getBarCode() {
        return barCode;
    }

    public void setBarCode(String barCode) {
        this.barCode = barCode;
    }

    public String getBatterySno() {
        return batterySno;
    }

    public void setBatterySno(String batterySno) {
        this.batterySno = batterySno;
    }

    /*public AppProductServiceDetailVo getAppServiceModeDetailDto() {
        return appServiceModeDetailDto;
    }*/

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

    /*public void setAppServiceModeDetailDto(AppProductServiceDetailVo appServiceModeDetailDto) {
        this.appServiceModeDetailDto = appServiceModeDetailDto;
    }*/

    public String getWorkingMode() {
        return workingMode;
    }

    public void setWorkingMode(String workingMode) {
        this.workingMode = workingMode;
    }

    public String getDeviceLaunchName() {
        return deviceLaunchName;
    }

    public void setDeviceLaunchName(String deviceLaunchName) {
        this.deviceLaunchName = deviceLaunchName;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName;
    }

    public String getMac() {
        return mac;
    }

    public void setMac(String mac) {
        this.mac = mac;
    }

   /* public ProductServiceDetailVo getServiceModeDetail() {
        return serviceModeDetail;
    }

    public void setServiceModeDetail(ProductServiceDetailVo serviceModeDetail) {
        this.serviceModeDetail = serviceModeDetail;
    }*/

    public Integer getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(Integer orderStatus) {
        this.orderStatus = orderStatus;
    }

    public BigDecimal getPayMoney() {
        return payMoney;
    }

    public Date getPayTime() {
        return payTime;
    }

    public void setPayTime(Date payTime) {
        this.payTime = payTime;
    }

    public void setPayMoney(BigDecimal payMoney) {
        this.payMoney = payMoney;
    }

    public Date getCtime() {
        return ctime;
    }

    public void setCtime(Date ctime) {
        this.ctime = ctime;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public String getSno() {
        return sno;
    }

    public void setSno(String sno) {
        this.sno = sno;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    /*public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }*/

    public void buildOrderVo(OrderBase orderBase, ProductServiceMode serviceMode, DeviceLaunchArea area, Device device) {

    }

    public String getPaytype() {
        return paytype;
    }

    public void setPaytype(String paytype) {
        this.paytype = paytype;
    }

    public Integer getBatterySoc() {
        return batterySoc;
    }

    public void setBatterySoc(Integer batterySoc) {
        this.batterySoc = batterySoc;
    }
}
