package com.gizwits.lease.electricvehicle.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.FieldStrategy;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;
import java.util.Date;

@TableName("electric_vehicle_user")
public class ElectricVehicleUser extends Model<ElectricVehicleUser> {

    private static final long serialVersionUID = 1L;

    @Override
    protected Serializable pkVal() {
        return this.id;
    }

    /**
     * id
     */
    @TableId(value="id", type = IdType.AUTO)
    private Integer id;

    /**
     * 车辆id
     */
    @TableField("electric_vehicle_id")
    private Integer electricVehicleId;

    /**
     * 用户id
     */
    @TableField("user_id")
    private Integer userId;

    /**
     * 状态
     * 0:正常,1:删除
     */
    private Integer status;

    /**
     * 创建时间
     */
    private Date ctime;

    /**
     *返点时间
     */
    @TableField("point_time")
    private Date pointTime;

    /**
     * 返点状态
     */
    @TableField("point_status")
    private Integer pointStatus;

    /**
     * 更新时间
     */
    private Date utime;

    /**
     * 如果车辆有换人，且已缴费，则填充上一个月绑定用户id
     */
    @TableField(value = "old_user_id",validate= FieldStrategy.IGNORED)
    private Integer oldUserId;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getElectricVehicleId() {
        return electricVehicleId;
    }

    public void setElectricVehicleId(Integer electricVehicleId) {
        this.electricVehicleId = electricVehicleId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Date getCtime() {
        return ctime;
    }

    public void setCtime(Date ctime) {
        this.ctime = ctime;
    }

    public Date getPointTime() {
        return pointTime;
    }

    public void setPointTime(Date pointTime) {
        this.pointTime = pointTime;
    }

    public Integer getPointStatus() {
        return pointStatus;
    }

    public void setPointStatus(Integer pointStatus) {
        this.pointStatus = pointStatus;
    }

    public Date getUtime() {
        return utime;
    }

    public void setUtime(Date utime) {
        this.utime = utime;
    }

    public Integer getOldUserId() {
        return oldUserId;
    }

    public void setOldUserId(Integer oldUserId) {
        this.oldUserId = oldUserId;
    }
}
