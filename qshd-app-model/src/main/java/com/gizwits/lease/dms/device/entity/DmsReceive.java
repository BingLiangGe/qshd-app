package com.gizwits.lease.dms.device.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;
import java.util.Date;


/**
 * dms入库记录表
 */
@TableName("dms_receive")
public class DmsReceive extends Model<DmsReceive>{
    @Override
    protected Serializable pkVal() {
        return this.id;
    }

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 批次
     */
    private String batch;

    /**
     * 创建时间
     */
    private Date ctime;

    /**
     * 供应商id
     */
    @TableField("supplier_id")
    private Integer supplierId;

    /**
     * 供应商名称
     */
    @TableField("supplier_name")
    private String supplierName;

    /**
     * 计划入库数
     */
    @TableField("plan_num")
    private Integer planNum;

    /**
     * 实际入库数
     */
    @TableField("atual_num")
    private Integer atualNum;

    /**
     * 类型
     * 0 总仓入库 1 分仓入库 2 总仓返厂 3 分仓返厂
     * 枚举
     * DmsReceiveType
     */
    private Integer type;

    /**
     * 状态
     * 0 待确认 1 已确认
     * 枚举
     * DmsRecevieStatus
     */
    private Integer status;

    /**
     * 备注
     */
    private String remarks;

    /**
     * 用户id
     */
    @TableField("user_id")
    private Integer userId;

    /**
     *用户名称
     */
    @TableField("user_name")
    private String userName;

    /**
     * 仓库id
     */
    @TableField("depot_id")
    private Integer depotId;

    /**
     * 计划id
     */
    @TableField("plan_id")
    private Integer planId;

    /**
     * 计划名称
     */
    @TableField("plan_name")
    private String planName;

    /**
     * 入库确认时间
     */
    @TableField("status_date")
    private Date statusDate;

    /**
     *确认人id
     */
    @TableField("confirm_id")
    private Integer confirmId;

    /**
     * 确认人名称
     */
    @TableField("confirm_name")
    private String confirmName;

    /**
     * 库存数量
     */
    @TableField("stock_num")
    private Integer stockNum;

    /**
     * 出库批次
     */
    @TableField("out_batch")
    private String outBatch;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getBatch() {
        return batch;
    }

    public void setBatch(String batch) {
        this.batch = batch;
    }

    public Date getCtime() {
        return ctime;
    }

    public void setCtime(Date ctime) {
        this.ctime = ctime;
    }

    public Integer getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(Integer supplierId) {
        this.supplierId = supplierId;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    public Integer getPlanNum() {
        return planNum;
    }

    public void setPlanNum(Integer planNum) {
        this.planNum = planNum;
    }

    public Integer getAtualNum() {
        return atualNum;
    }

    public void setAtualNum(Integer atualNum) {
        this.atualNum = atualNum;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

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

    public Integer getDepotId() {
        return depotId;
    }

    public void setDepotId(Integer depotId) {
        this.depotId = depotId;
    }

    public Integer getPlanId() {
        return planId;
    }

    public void setPlanId(Integer planId) {
        this.planId = planId;
    }

    public String getPlanName() {
        return planName;
    }

    public void setPlanName(String planName) {
        this.planName = planName;
    }

    public Date getStatusDate() {
        return statusDate;
    }

    public void setStatusDate(Date statusDate) {
        this.statusDate = statusDate;
    }

    public Integer getConfirmId() {
        return confirmId;
    }

    public void setConfirmId(Integer confirmId) {
        this.confirmId = confirmId;
    }

    public String getConfirmName() {
        return confirmName;
    }

    public void setConfirmName(String confirmName) {
        this.confirmName = confirmName;
    }

    public Integer getStockNum() {
        return stockNum;
    }

    public void setStockNum(Integer stockNum) {
        this.stockNum = stockNum;
    }

    public String getOutBatch() {
        return outBatch;
    }

    public void setOutBatch(String outBatch) {
        this.outBatch = outBatch;
    }
}
