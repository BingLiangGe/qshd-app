package com.gizwits.lease.device.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @author jw
 * @date 2020/1/9 15:43
 * @description BD操作记录对比表
 */
@TableName("operation_record_log")
public class OperationRecordLog extends Model<OperationRecordLog> {
    @Override
    protected Serializable pkVal() {
        return this.id;
    }

    /**
     * 主键,自增长
     */
    @TableId(value="id", type= IdType.AUTO)
    private Integer id;

    /**
     * 操作记录ID
     */
    @TableField("operation_record_id")
    private Integer operationRecordId;

    /**
     * 类型  0  巡检前  1 巡检后
     */
    private Integer type;

    /**
     * 门编号
     */
    private Integer serial;

    /**
     * 工作状态  fault   normal
     */
    private String status;

    /**
     * 禁用状态 0 = 启用 1 = 禁用
     */
    private Integer banstat;

    /**
     * 柜门内电池的sn  若无电池，值为“null”
     */
    private String sn;

    /**
     * 电池剩余电量, 单位: %
     */
    @TableField("energy_left")
    private Integer energyLeft;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date ctime;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getOperationRecordId() {
        return operationRecordId;
    }

    public void setOperationRecordId(Integer operationRecordId) {
        this.operationRecordId = operationRecordId;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public Integer getSerial() {
        return serial;
    }

    public void setSerial(Integer serial) {
        this.serial = serial;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getBanstat() {
        return banstat;
    }

    public void setBanstat(Integer banstat) {
        this.banstat = banstat;
    }

    public String getSn() {
        return sn;
    }

    public void setSn(String sn) {
        this.sn = sn;
    }

    public Integer getEnergyLeft() {
        return energyLeft;
    }

    public void setEnergyLeft(Integer energyLeft) {
        this.energyLeft = energyLeft;
    }

    public Date getCtime() {
        return ctime;
    }

    public void setCtime(Date ctime) {
        this.ctime = ctime;
    }
}
