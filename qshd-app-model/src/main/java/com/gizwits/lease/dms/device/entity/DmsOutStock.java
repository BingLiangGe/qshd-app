package com.gizwits.lease.dms.device.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;
import java.util.Date;

/**
 * 电池出库实体类
 */
@TableName("dms_out_stock")
public class DmsOutStock extends Model<DmsOutStock> {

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
     * 出库批次
     */
    private String batch;

    /**
     * 出库时间
     */
    private Date ctime;

    /**
     * 出库类型
     * OutStockType
     */
    private Integer type;

    /**
     * 创建人id
     */
    @TableField("user_id")
    private Integer userId;

    /**
     * 创建人名称
     */
    @TableField("user_name")
    private String userName;

    /**
     * 出库数量
     */
    private Integer number;

    /**
     * 接收方
     */
    private String collect;

    /**
     * 接受人
     */
    private Integer consignee;

    /**
     * 接受仓库
     */
    @TableField("accept_warehouse")
    private Integer acceptWarehouse;

    /**
     * 状态
     * OutStockStatus
     */
    private Integer status;

    /**
     * 备注
     */
    private String remarks;

    /**
     * 确认时间
     */
    private Date confirmDate;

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
     *所属仓库
     */
    @TableField("depot_id")
    private Integer depotId;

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

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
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

    public Integer getNumber() {
        return number;
    }

    public void setNumber(Integer number) {
        this.number = number;
    }

    public String getCollect() {
        return collect;
    }

    public void setCollect(String collect) {
        this.collect = collect;
    }

    public Integer getConsignee() {
        return consignee;
    }

    public void setConsignee(Integer consignee) {
        this.consignee = consignee;
    }

    public Integer getAcceptWarehouse() {
        return acceptWarehouse;
    }

    public void setAcceptWarehouse(Integer acceptWarehouse) {
        this.acceptWarehouse = acceptWarehouse;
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

    public Date getConfirmDate() {
        return confirmDate;
    }

    public void setConfirmDate(Date confirmDate) {
        this.confirmDate = confirmDate;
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

    public Integer getDepotId() {
        return depotId;
    }

    public void setDepotId(Integer depotId) {
        this.depotId = depotId;
    }
}
