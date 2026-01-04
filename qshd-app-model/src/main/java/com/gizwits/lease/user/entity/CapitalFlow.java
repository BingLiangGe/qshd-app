package com.gizwits.lease.user.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 用户资金流水表
 */
@TableName("capital_flow")
public class CapitalFlow extends Model<CapitalFlow> {
    @Override
    protected Serializable pkVal() {
        return this.id;
    }

    /**
     * 主键,自增长
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 创建时间
     */
    private Date ctime;

    /**
     * 用户id
     */
    @TableField("user_id")
    private Integer userId;

    /**
     * 企业id
     */
    @TableField("enterprise_id")
    private Integer enterpriseId;

    /**
     * 站长id
     */
    @TableField("station_user_id")
    private Integer stationUserId;

    /**
     * 名称
     */
    private String name;

    /**
     * CapitalFlowType
     * 操作类型
     */
    private Integer type;

    /**
     * 流动金额
     */
    @TableField("current_amount")
    private BigDecimal currentAmount;

    /**
     * 流动优惠
     */
    @TableField("mobile_peferences")
    private BigDecimal mobilePeferences;

    /**
     * 账户余额
     */
    @TableField("account_balance")
    private BigDecimal accountBalance;

    /**
     * 优惠余额
     */
    @TableField("preferential_balance")
    private BigDecimal preferentialBalance;

    /**
     * 是否老用户
     */
    @TableField("old_users")
    private Boolean oldUsers;

    /**
     * 操作状态
     */
    private Integer status;

    /** 地区 */
    private String city;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Date getCtime() {
        return ctime;
    }

    public void setCtime(Date ctime) {
        this.ctime = ctime;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Integer getEnterpriseId() {
        return enterpriseId;
    }

    public void setEnterpriseId(Integer enterpriseId) {
        this.enterpriseId = enterpriseId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public BigDecimal getCurrentAmount() {
        return currentAmount;
    }

    public void setCurrentAmount(BigDecimal currentAmount) {
        this.currentAmount = currentAmount;
    }

    public BigDecimal getMobilePeferences() {
        return mobilePeferences;
    }

    public void setMobilePeferences(BigDecimal mobilePeferences) {
        this.mobilePeferences = mobilePeferences;
    }

    public BigDecimal getAccountBalance() {
        return accountBalance;
    }

    public void setAccountBalance(BigDecimal accountBalance) {
        this.accountBalance = accountBalance;
    }

    public BigDecimal getPreferentialBalance() {
        return preferentialBalance;
    }

    public void setPreferentialBalance(BigDecimal preferentialBalance) {
        this.preferentialBalance = preferentialBalance;
    }

    public Boolean getOldUsers() {
        return oldUsers;
    }

    public void setOldUsers(Boolean oldUsers) {
        this.oldUsers = oldUsers;
    }

    public Integer getStationUserId() {
        return stationUserId;
    }

    public void setStationUserId(Integer stationUserId) {
        this.stationUserId = stationUserId;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }
}
