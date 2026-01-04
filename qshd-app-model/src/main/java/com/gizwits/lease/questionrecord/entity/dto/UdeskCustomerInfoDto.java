package com.gizwits.lease.questionrecord.entity.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.gizwits.boot.base.Constants;
import io.swagger.models.auth.In;

import java.io.Serializable;
import java.util.Date;

/**
 * @Title: UdeskCustomerInfoDto
 * @Description: 客服系统自定义自段Dto
 * @Auther: geliangbin
 * @Version: 1.0
 * @create 2020/7/17 10:42
 */
public class UdeskCustomerInfoDto implements Serializable {
    /**
     * 用户ID
     */
    private Integer userId;
    /**
     * 用户姓名
     */
    private  String userName;
    /**
     * 用户电话
     */
    private  String  mobile;
    /**
     * 所在城市
     */
    private  String city;

    /**
     * 押金类型
     */
    private  Integer depositType;

    /**
     * 订单编号
     */
    private  String  orderNo;

    /**
     * 订单状态
     */
    private Integer orderStatus;

    /**
     * 归还站点
     */
    private String returnCabinetName;

    /**
     * 租借站点
     */
    private String rentalCabinetName;

    /**
     * 租借窗门
     */
    private Integer rentalCabinetIndex;

    /**
     * 归还窗门
     */
    private Integer returnCabinetIndex;

    /**
     * 归还时间
     */
    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    private Date returnTime;

    /**
     * 归还时间
     */
    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    private Date orderTime;


    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public Integer getDepositType() {
        return depositType;
    }

    public void setDepositType(Integer depositType) {
        this.depositType = depositType;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public Integer getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(Integer orderStatus) {
        this.orderStatus = orderStatus;
    }

    public String getReturnCabinetName() {
        return returnCabinetName;
    }

    public void setReturnCabinetName(String returnCabinetName) {
        this.returnCabinetName = returnCabinetName;
    }

    public String getRentalCabinetName() {
        return rentalCabinetName;
    }

    public void setRentalCabinetName(String rentalCabinetName) {
        this.rentalCabinetName = rentalCabinetName;
    }

    public Integer getRentalCabinetIndex() {
        return rentalCabinetIndex;
    }

    public void setRentalCabinetIndex(Integer rentalCabinetIndex) {
        this.rentalCabinetIndex = rentalCabinetIndex;
    }

    public Integer getReturnCabinetIndex() {
        return returnCabinetIndex;
    }

    public void setReturnCabinetIndex(Integer returnCabinetIndex) {
        this.returnCabinetIndex = returnCabinetIndex;
    }

    public Date getReturnTime() {
        return returnTime;
    }

    public void setReturnTime(Date returnTime) {
        this.returnTime = returnTime;
    }

    public Date getOrderTime() {
        return orderTime;
    }

    public void setOrderTime(Date orderTime) {
        this.orderTime = orderTime;
    }
}
