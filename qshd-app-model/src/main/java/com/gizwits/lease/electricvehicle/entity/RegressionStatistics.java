package com.gizwits.lease.electricvehicle.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;
import java.util.Date;

/**
 * 返点记录实体
 */
@TableName(value = "regression_statistics")
public class RegressionStatistics extends Model<RegressionStatistics> {
    @Override
    protected Serializable pkVal() {
        return this.id;
    }

    @TableId(value="id",type= IdType.AUTO)
    private Integer id;

    /**
     * 车架号
     */
    @TableField("frame_number")
    private String frameNumber;

    /**
     * 车牌号
     */
    @TableField("license_plate_number")
    private String licensePlateNumber;

    /**
     * 用户id
     */
    @TableField("user_id")
    private Integer userId;

    /**
     * 用户Name
     */
    @TableField("user_name")
    private String userName;

    /**
     * 手机
     */
    private String mobile;

    /**
     * 返点状态
     */
    @TableField("point_status")
    private Integer pointStatus;

    /**
     *返点时间
     */
    @TableField("point_time")
    private Date pointTime;

    /**
     * 所属企业
     */
    @TableField("affiliated_enterprises")
    private String affiliatedEnterprises;

    /**
     * 企业id
     */
    @TableField("enterprise_id")
    private Integer enterpriseId;

    /**
     * 创建时间
     */
    private Date ctime;

    /**
     * 0:正常,1:失效
     */
    private Integer status;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getFrameNumber() {
        return frameNumber;
    }

    public void setFrameNumber(String frameNumber) {
        this.frameNumber = frameNumber;
    }

    public String getLicensePlateNumber() {
        return licensePlateNumber;
    }

    public void setLicensePlateNumber(String licensePlateNumber) {
        this.licensePlateNumber = licensePlateNumber;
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

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public Integer getPointStatus() {
        return pointStatus;
    }

    public void setPointStatus(Integer pointStatus) {
        this.pointStatus = pointStatus;
    }

    public Date getPointTime() {
        return pointTime;
    }

    public void setPointTime(Date pointTime) {
        this.pointTime = pointTime;
    }

    public String getAffiliatedEnterprises() {
        return affiliatedEnterprises;
    }

    public void setAffiliatedEnterprises(String affiliatedEnterprises) {
        this.affiliatedEnterprises = affiliatedEnterprises;
    }

    public Integer getEnterpriseId() {
        return enterpriseId;
    }

    public void setEnterpriseId(Integer enterpriseId) {
        this.enterpriseId = enterpriseId;
    }

    public Date getCtime() {
        return ctime;
    }

    public void setCtime(Date ctime) {
        this.ctime = ctime;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
