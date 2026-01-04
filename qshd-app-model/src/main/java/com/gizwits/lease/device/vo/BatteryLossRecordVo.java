package com.gizwits.lease.device.vo;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.util.Date;

public class BatteryLossRecordVo {
    //丢失操作ID，申请需传递该ID
    private Integer id;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 对应的设备sno
     */
    private String sno;

    /**
     * 用户昵称
     */
    private String userName;
    /**
     * 用户ID
     */
    private Integer userId;
    /**
     * 用户联系方式
     */
    private String userMobile;

    /**
     * 系统用户名称
     */
    private String sysUsername;

    /**
     * 系统申请用户ID
     */
    private Integer sysUserId;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date ctime;

    /**
     * 扣除押金
     */
    private BigDecimal money;
    /**
     * 扣除的企业月租
     */
    private BigDecimal companyFee;
    /**
     * 扣除租金卡号的orderNo
     */
    private String orderNos;
    /**
     * 找回可补偿剩余天数
     */
    private Integer remainderDay;
    /**
     * 找回可补偿天数明细
     */
    private String remainderDayInfo;
    /**
     * 单位，天，月，年
     */
    private String unit;
    /**
     * 找回可补偿的企业余额
     */
    private BigDecimal remainderCompanyMoney;
    /**
     * 扣除的押金订单号
     */
    private String depositOrderNos;
    /**
     * 扣除的押金订单号
     */
    private String depositComapanyOrderNos;
    /**
     * 丢失原因
     */
    private String lossRemake;
    /**
     * 扣除月租
     */
    private Double fee;

    /**
     * 是否是企业用户
     */
    private Integer isCompany;
    /**
     * 企业ID
     */
    private Integer companyId;
    /**
     * 企业名称
     */
    private String companyName;
    /**
     * 审批退回状态 状态：1待审核，2审核通过，3审核不通过，4已退款
     */
    private Integer auditStatus;
    /**
     * 审批时间
     */
    private Date auditTime;
    /**
     * 审批单号
     */
    private String auditRefundNo;
    /**
     * 电池条码
     */
    private String barCode;
    private String province;
    private String city;

    /**
     * 应扣除的逾期金额
     */
    private BigDecimal overdueFee;
    /**
     * 逾期的天数
     */
    private Integer overdueDay;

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

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getSysUsername() {
        return sysUsername;
    }

    public void setSysUsername(String sysUsername) {
        this.sysUsername = sysUsername;
    }

    public Date getCtime() {
        return ctime;
    }

    public void setCtime(Date ctime) {
        this.ctime = ctime;
    }

    public BigDecimal getMoney() {
        return money;
    }

    public void setMoney(BigDecimal money) {
        this.money = money;
    }

    public Double getFee() {
        return fee;
    }

    public void setFee(Double fee) {
        this.fee = fee;
    }

    public Integer getIsCompany() {
        return isCompany;
    }

    public void setIsCompany(Integer isCompany) {
        this.isCompany = isCompany;
    }

    public String getBarCode() {
        return barCode;
    }

    public void setBarCode(String barCode) {
        this.barCode = barCode;
    }

    public BigDecimal getCompanyFee() {
        return companyFee;
    }

    public void setCompanyFee(BigDecimal companyFee) {
        this.companyFee = companyFee;
    }
    public String getDepositOrderNos() {
        return depositOrderNos;
    }

    public void setDepositOrderNos(String depositOrderNos) {
        this.depositOrderNos = depositOrderNos;
    }

    public String getDepositComapanyOrderNos() {
        return depositComapanyOrderNos;
    }

    public void setDepositComapanyOrderNos(String depositComapanyOrderNos) {
        this.depositComapanyOrderNos = depositComapanyOrderNos;
    }

    public String getLossRemake() {
        return lossRemake;
    }

    public void setLossRemake(String lossRemake) {
        this.lossRemake = lossRemake;
    }

    public Integer getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Integer companyId) {
        this.companyId = companyId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getOrderNos() {
        return orderNos;
    }

    public void setOrderNos(String orderNos) {
        this.orderNos = orderNos;
    }

    public Integer getAuditStatus() {
        return auditStatus;
    }

    public void setAuditStatus(Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    public Date getAuditTime() {
        return auditTime;
    }

    public void setAuditTime(Date auditTime) {
        this.auditTime = auditTime;
    }

    public String getAuditRefundNo() {
        return auditRefundNo;
    }

    public void setAuditRefundNo(String auditRefundNo) {
        this.auditRefundNo = auditRefundNo;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getRemainderDay() {
        return remainderDay;
    }

    public void setRemainderDay(Integer remainderDay) {
        this.remainderDay = remainderDay;
    }

    public BigDecimal getRemainderCompanyMoney() {
        return remainderCompanyMoney;
    }

    public void setRemainderCompanyMoney(BigDecimal remainderCompanyMoney) {
        this.remainderCompanyMoney = remainderCompanyMoney;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getUserMobile() {
        return userMobile;
    }

    public void setUserMobile(String userMobile) {
        this.userMobile = userMobile;
    }

    public Integer getSysUserId() {
        return sysUserId;
    }

    public void setSysUserId(Integer sysUserId) {
        this.sysUserId = sysUserId;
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

    public String getRemainderDayInfo() {
        return remainderDayInfo;
    }

    public void setRemainderDayInfo(String remainderDayInfo) {
        this.remainderDayInfo = remainderDayInfo;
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
}
