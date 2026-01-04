package com.gizwits.lease.order.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 订单查询dto
 * Created by yinhui on 2017/7/20.
 */
public class OrderQueryDto implements Serializable{
    private  Integer deviceLaunchAreaId;
    private  String deviceLaunchArea;
    private  String deviceMac;
    private String barSn;//电池条码
    private  String userName;
    private Integer userId;
    private  String orderNo;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    private Date beginTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    private Date endTime;

    private  Integer status;
    private Integer orderType;
    @JsonIgnore
    private List<Integer> sysUserIds;

    private  Integer currentPage;
    private Integer pagesize;
    @JsonIgnore
    private  Integer begin;
    @JsonIgnore
    private  Integer end;

    private Integer operatorAccountId;

    private String mobile;
    @JsonIgnore
    private List<String> ids;

    /** 卡支付时的卡号 */
    private String payCardNum;

    @JsonIgnore
    private Integer payType;

    @ApiModelProperty("条码")
    private String barCode;

    @ApiModelProperty("租借地点")
    private String leaseLocation;

    private List<String> snos;

    private String sno;

    private Integer agentId;

    /** 省 */
    private String province;

    /** 市 */
    private String city;
    /** 区 */
    private String area;

    /** 租借时间最小值 */
    private Integer rentalTimeMin;
    /** 租借时间最大值 */
    private Integer entalTimeMax;

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public Integer getRentalTimeMin() {
        return rentalTimeMin;
    }

    public void setRentalTimeMin(Integer rentalTimeMin) {
        this.rentalTimeMin = rentalTimeMin;
    }

    public Integer getEntalTimeMax() {
        return entalTimeMax;
    }

    public void setEntalTimeMax(Integer entalTimeMax) {
        this.entalTimeMax = entalTimeMax;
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

    public void setAgentId(Integer agentId) {
        this.agentId = agentId;
    }

    public Integer getAgentId() {
        return agentId;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Integer getDeviceLaunchAreaId() {return deviceLaunchAreaId;}

    public void setDeviceLaunchAreaId(Integer deviceLaunchAreaId) {this.deviceLaunchAreaId = deviceLaunchAreaId;}

    public String getDeviceLaunchArea() {return deviceLaunchArea;}

    public void setDeviceLaunchArea(String deviceLaunchArea) {this.deviceLaunchArea = deviceLaunchArea;}

    public String getDeviceMac() {return deviceMac;}

    public void setDeviceMac(String deviceMac) {this.deviceMac = deviceMac;}

    public String getUserName() {return userName;}

    public void setUserName(String userName) {this.userName = userName;}

    public String getOrderNo() {return orderNo;}

    public void setOrderNo(String orderNo) {this.orderNo = orderNo;}

    public Date getBeginTime() {return beginTime;}

    public void setBeginTime(Date beginTime) {this.beginTime = beginTime;}

    public Date getEndTime() {return endTime;}

    public void setEndTime(Date endTime) {this.endTime = endTime;}

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public List<Integer> getSysUserIds() {
        return sysUserIds;
    }

    public void setSysUserIds(List<Integer> sysUserIds) {
        this.sysUserIds = sysUserIds;
    }

    public Integer getCurrentPage() {
        return currentPage;
    }

    public void setCurrentPage(Integer currentPage) {
        this.currentPage = currentPage;
    }

    public Integer getPagesize() {
        return pagesize;
    }

    public void setPagesize(Integer pagesize) {
        this.pagesize = pagesize;
    }


    public Integer getBegin() {
        return begin;
    }

    public void setBegin(Integer begin) {
        this.begin = begin;
    }

    public Integer getEnd() {return end;}

    public void setEnd(Integer end) {
        this.end = end;
    }

    public Integer getOperatorAccountId() {
        return operatorAccountId;
    }

    public void setOperatorAccountId(Integer operatorAccountId) {
        this.operatorAccountId = operatorAccountId;
    }


    public List<String> getIds() {
        return ids;
    }

    public void setIds(List<String> ids) {
        this.ids = ids;
    }

    public String getPayCardNum() {
        return payCardNum;
    }

    public void setPayCardNum(String payCardNum) {
        this.payCardNum = payCardNum;

    }

    public Integer getPayType() {
        return payType;
    }

    public void setPayType(Integer payType) {
        this.payType = payType;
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

    public List<String> getSnos() {
        return snos;
    }

    public void setSnos(List<String> snos) {
        this.snos = snos;
    }

    public String getSno() {
        return sno;
    }

    public void setSno(String sno) {
        this.sno = sno;
    }

    public Integer getOrderType() {
        return orderType;
    }

    public void setOrderType(Integer orderType) {
        this.orderType = orderType;
    }

    public String getBarSn() {
        return barSn;
    }

    public void setBarSn(String barSn) {
        this.barSn = barSn;
    }
}
