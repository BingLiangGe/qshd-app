package com.gizwits.lease.order.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @Auther: Micheal.chen
 * @Date: 2019-09-18 17:55
 * @Description:
 */
public class MeituanUserOrderResultDto {
    /**
     * 订单号
     */
    private String order_no;
    /**
     * 租借地点
     */
    private String borrow_site_name;


    /**
     * 租借时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    private Date borrow_time;

    /**
     * 归还地点
     */
    private String return_site_name;

    /**
     * 归还时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    private Date return_time;

    /**
     * 电池条码
     */
    private String battery_sn;

    /**
     * 电池电量
     */
    private String battery_soc;

    /**
     * 订单状态描述
     */
    private String order_status_desc;

    /**
     * 电池mac
     */
    private String battery_mac;

    /**
     * 是否蓝牙电池
     */
    private boolean bluetooth;

    /**
     * 预警伐值
     */
    private Integer earlyWarning;

    /**
     * 服务类型 0 单电  1 双电
     */
    private Integer serviceType = 0;

    /**
     * 当前订单状态
     */
    private Integer orderStatus;

    /**
     * 电柜sno
     */
    private String sno;

    /**
     * 是否逾期  0 未逾期  1 逾期
     */
    private Integer isOverdue = 0;

    /**
     * 逾期天数
     */
    private Integer overdueDay;

    /**
     * 逾期每天单价
     */
    private BigDecimal overdueFee;

    /**
     * 逾期金额
     */
    private BigDecimal overdueMoney;

    /**
     * 省
     */
    private String province;

    /**
     * 市
     */
    private String city;

    public String getOrder_no() {
        return order_no;
    }

    public void setOrder_no(String order_no) {
        this.order_no = order_no;
    }

    public String getBorrow_site_name() {
        return borrow_site_name;
    }

    public void setBorrow_site_name(String borrow_site_name) {
        this.borrow_site_name = borrow_site_name;
    }

    public Date getBorrow_time() {
        return borrow_time;
    }

    public void setBorrow_time(Date borrow_time) {
        this.borrow_time = borrow_time;
    }

    public String getReturn_site_name() {
        return return_site_name;
    }

    public void setReturn_site_name(String return_site_name) {
        this.return_site_name = return_site_name;
    }

    public Date getReturn_time() {
        return return_time;
    }

    public void setReturn_time(Date return_time) {
        this.return_time = return_time;
    }

    public String getBattery_sn() {
        return battery_sn;
    }

    public void setBattery_sn(String battery_sn) {
        this.battery_sn = battery_sn;
    }

    public String getBattery_soc() {
        return battery_soc;
    }

    public void setBattery_soc(String battery_soc) {
        this.battery_soc = battery_soc;
    }

    public String getOrder_status_desc() {
        return order_status_desc;
    }

    public void setOrder_status_desc(String order_status_desc) {
        this.order_status_desc = order_status_desc;
    }

    public String getBattery_mac() {
        return battery_mac;
    }

    public void setBattery_mac(String battery_mac) {
        this.battery_mac = battery_mac;
    }

    public boolean isBluetooth() {
        return bluetooth;
    }

    public void setBluetooth(boolean bluetooth) {
        this.bluetooth = bluetooth;
    }

    public Integer getEarlyWarning() {
        return earlyWarning;
    }

    public void setEarlyWarning(Integer earlyWarning) {
        this.earlyWarning = earlyWarning;
    }

    public Integer getServiceType() {
        return serviceType;
    }

    public void setServiceType(Integer serviceType) {
        this.serviceType = serviceType;
    }

    public Integer getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(Integer orderStatus) {
        this.orderStatus = orderStatus;
    }

    public String getSno() {
        return sno;
    }

    public void setSno(String sno) {
        this.sno = sno;
    }

    public Integer getIsOverdue() {
        return isOverdue;
    }

    public void setIsOverdue(Integer isOverdue) {
        this.isOverdue = isOverdue;
    }

    public Integer getOverdueDay() {
        return overdueDay;
    }

    public void setOverdueDay(Integer overdueDay) {
        this.overdueDay = overdueDay;
    }

    public BigDecimal getOverdueFee() {
        return overdueFee;
    }

    public void setOverdueFee(BigDecimal overdueFee) {
        this.overdueFee = overdueFee;
    }

    public BigDecimal getOverdueMoney() {
        return overdueMoney;
    }

    public void setOverdueMoney(BigDecimal overdueMoney) {
        this.overdueMoney = overdueMoney;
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
}


