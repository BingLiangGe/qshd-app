package com.gizwits.lease.wallet.entity;

import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.gizwits.boot.base.Constants;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 用户延押记录
 *
 * @Author 胡剑波（Bruce）
 * @Date  2020/06/19 14:40
 **/
@TableName("user_delay_deposit_record")
public class UserDelayDepositRecord {

    @TableId(value="id", type= IdType.AUTO)
    private Integer id;

    /**
     * 用户id
     **/
    @TableField("user_id")
    private Integer userId;

    /**
     * 延押开始日期
     **/
    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    @TableField("start_time")
    private Date startTime;

    /**
     * 延押结束日期
     **/
    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    @TableField("end_time")
    private Date endTime;

    /**
     * 延押金额
     **/
    @TableField("delay_money")
    private BigDecimal delayMoney;

    /**
     * 延押天数
     **/
    @TableField("delay_days")
    private BigDecimal delayDays;

    /**
     * 充值订单号
     **/
    @TableField("charge_order_no")
    private String chargeOrderNo;

    /**
     * 关联的企业ID
     **/
    @TableField("company_id")
    private Integer companyId;

    /**
     * 企业名称
     **/
    @TableField("company_name")
    private String companyName;

    /**
     * 延押状态（0=有效， 1=过期）
     **/
    @TableField("status")
    private Integer status;

    /**
     * 是否删除（0=正常，1=删除）
     **/
    @TableField("is_deleted")
    private Integer isDeleted;

    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    @TableField("ctime")
    private Date ctime;

    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    @TableField("utime")
    private Date utime;

    @TableField("province")
    private String province;

    @TableField("city")
    private String city;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    public BigDecimal getDelayMoney() {
        return delayMoney;
    }

    public void setDelayMoney(BigDecimal delayMoney) {
        this.delayMoney = delayMoney;
    }

    public String getChargeOrderNo() {
        return chargeOrderNo;
    }

    public void setChargeOrderNo(String chargeOrderNo) {
        this.chargeOrderNo = chargeOrderNo == null ? null : chargeOrderNo.trim();
    }

    public Integer getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Integer companyId) {
        this.companyId = companyId;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }

    public Date getCtime() {
        return ctime;
    }

    public void setCtime(Date ctime) {
        this.ctime = ctime;
    }

    public Date getUtime() {
        return utime;
    }

    public void setUtime(Date utime) {
        this.utime = utime;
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

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public BigDecimal getDelayDays() {
        return delayDays;
    }

    public void setDelayDays(BigDecimal delayDays) {
        this.delayDays = delayDays;
    }
}