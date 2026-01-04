package com.gizwits.lease.electricvehicle.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;
import java.util.Date;

/**
 * 电动车
 */
@TableName("electric_vehicle")
public class ElectricVehicle extends Model<ElectricVehicle> {
    @Override
    protected Serializable pkVal() {
        return this.id;
    }

    @TableId(value="id",type= IdType.AUTO)
    private Integer id;

//    /**
//     * 采集id
//     */
//    @TableField("collection_number")
//    private String collectionNumber;

    /**
     * 车牌号
     */
    @TableField("license_plate_number")
    private String licensePlateNumber;

    /**
     * 车架号
     */
    @TableField("frame_number")
    private String frameNumber;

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
     * 修改时间
     */
    private Date utime;

    /**
     *是否删除
     */
    @TableField("is_deleted")
    private Boolean isDeleted;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

//    public String getCollectionNumber() {
//        return collectionNumber;
//    }
//
//    public void setCollectionNumber(String collectionNumber) {
//        this.collectionNumber = collectionNumber;
//    }

    public String getLicensePlateNumber() {
        return licensePlateNumber;
    }

    public void setLicensePlateNumber(String licensePlateNumber) {
        this.licensePlateNumber = licensePlateNumber;
    }

    public String getFrameNumber() {
        return frameNumber;
    }

    public void setFrameNumber(String frameNumber) {
        this.frameNumber = frameNumber;
    }

    public String getAffiliatedEnterprises() {
        return affiliatedEnterprises;
    }

    public void setAffiliatedEnterprises(String affiliatedEnterprises) {
        this.affiliatedEnterprises = affiliatedEnterprises;
    }

    public Date getCtime() {
        return ctime;
    }

    public void setCtime(Date ctime) {
        this.ctime = ctime;
    }

    public Boolean getDeleted() {
        return isDeleted;
    }

    public void setDeleted(Boolean deleted) {
        isDeleted = deleted;
    }

    public Integer getEnterpriseId() {
        return enterpriseId;
    }

    public void setEnterpriseId(Integer enterpriseId) {
        this.enterpriseId = enterpriseId;
    }

    public Date getUtime() {
        return utime;
    }

    public void setUtime(Date utime) {
        this.utime = utime;
    }
}
