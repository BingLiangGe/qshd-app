package com.gizwits.lease.device.entity;

import java.math.BigDecimal;
import java.util.Date;

import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableName;

import java.io.Serializable;

/**
 * <p>
 * 电池疑似丢失记录列表
 * </p>
 *
 * @author fuzball
 * @since 2019-01-22
 */
@TableName("battery_doubt_loss")
public class BatteryDoubtLoss extends Model<BatteryDoubtLoss> {

    private static final long serialVersionUID = 1L;

    /**
     * 订单号
     */
    @TableId("order_no")
    private String orderNo;
    /**
     * 统计时间
     */
    private Date ctime;
    /**
     * 更新操作时间
     */
    private Date utime;
    /**
     * 所属用户ID
     */
    @TableField("user_id")
    private Integer userId;
    /**
     * 所属用户昵称
     */
    private String username;
    /**
     * 所属企业ID
     */
    @TableField("company_id")
    private Integer companyId;
    /**
     * 所属企业名称
     */
    @TableField("company_name")
    private String companyName;
    /**
     * 企业代缴金额
     */
    @TableField("company_fee")
    private BigDecimal companyFee;
    /**
     * 订单借出的电池条码
     */
    @TableField("order_ba_sn")
    private String orderBaSn;
    /**
     * 订单用户涉及操作
     */
    @TableField("order_commad")
    private String orderCommad;
    /**
     * 订单最终操作
     */
    @TableField("order_remark")
    private String orderRemark;

    /**
     * 订单最终状态
     */
    @TableField("order_status")
    private Integer orderStatus;
    /**
     * 设备Mac
     */
    @TableField("cabinet_mac")
    private String cabinetMac;
    /**
     * 设备名称
     */
    @TableField("device_sno_name")
    private String deviceSnoName;
    /**
     * 设备名称
     */
    @TableField("device_mac_name")
    private String deviceMacName;
    /**
     * 是否标识删除
     */
    @TableField("is_deleted")
    private Integer isDeleted;
    /**
     * 处理状态
     */
    private Integer status;

    public Integer getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(Integer orderStatus) {
        this.orderStatus = orderStatus;
    }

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

    public Date getUtime() {
        return utime;
    }

    public void setUtime(Date utime) {
        this.utime = utime;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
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

    public BigDecimal getCompanyFee() {
        return companyFee;
    }

    public void setCompanyFee(BigDecimal companyFee) {
        this.companyFee = companyFee;
    }

    public String getOrderBaSn() {
        return orderBaSn;
    }

    public void setOrderBaSn(String orderBaSn) {
        this.orderBaSn = orderBaSn;
    }

    public String getOrderCommad() {
        return orderCommad;
    }

    public void setOrderCommad(String orderCommad) {
        this.orderCommad = orderCommad;
    }

    public String getOrderRemark() {
        return orderRemark;
    }

    public void setOrderRemark(String orderRemark) {
        this.orderRemark = orderRemark;
    }

    public String getCabinetMac() {
        return cabinetMac;
    }

    public void setCabinetMac(String cabinetMac) {
        this.cabinetMac = cabinetMac;
    }

    public Integer getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    @Override
    protected Serializable pkVal() {
        return this.orderNo;
    }

    public String getDeviceSnoName() {
        return deviceSnoName;
    }

    public void setDeviceSnoName(String deviceSnoName) {
        this.deviceSnoName = deviceSnoName;
    }

    public String getDeviceMacName() {
        return deviceMacName;
    }

    public void setDeviceMacName(String deviceMacName) {
        this.deviceMacName = deviceMacName;
    }
}
