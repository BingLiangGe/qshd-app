package com.gizwits.lease.electricvehicle.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;
import java.util.Date;

/**
 * 车辆结算统计
 */
@TableName("settlement_statistics")
public class SettlementStatistics extends Model<SettlementStatistics> {
    @Override
    protected Serializable pkVal() {
        return this.id;
    }
    @TableId(value="id",type= IdType.AUTO)
    private Integer id;

    /**
     * 结算月份
     */
    private Date month;

    /**
     * 车辆总数
     */
    @TableField("total_vehicle")
    private Integer totalVehicle=0;

    /**
     * 使用车辆总数
     */
    @TableField("total_usage")
    private Integer totalUsage=0;

    /**
     * 企业id
     */
    @TableField("enterprise_id")
    private Integer enterpriseId=0;



    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getTotalVehicle() {
        return totalVehicle;
    }

    public void setTotalVehicle(Integer totalVehicle) {
        this.totalVehicle = totalVehicle;
    }

    public Integer getTotalUsage() {
        return totalUsage;
    }

    public void setTotalUsage(Integer totalUsage) {
        this.totalUsage = totalUsage;
    }

    public Date getMonth() {
        return month;
    }

    public void setMonth(Date month) {
        this.month = month;
    }

    public Integer getEnterpriseId() {
        return enterpriseId;
    }

    public void setEnterpriseId(Integer enterpriseId) {
        this.enterpriseId = enterpriseId;
    }
}
