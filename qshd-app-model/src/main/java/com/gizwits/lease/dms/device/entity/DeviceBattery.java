package com.gizwits.lease.dms.device.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;

@TableName("filtering_barcode")
public class DeviceBattery extends Model<DeviceBattery> {

    @Override
    protected Serializable pkVal() {
        return id;
    }

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    private Integer type;

    @TableField("bar_code")
    private String barCode;

    @TableField("repeat_bar_code")
    private String repeatBarCode;

    private Integer status;

    /**
     * 是否注销
     */
    @TableField("is_cancellation")
    private Boolean isCancellation = true;

    @TableField("is_deleted")
    private Boolean isDeleted;

    private String city;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getBarCode() {
        return barCode;
    }

    public void setBarCode(String barCode) {
        this.barCode = barCode;
    }

    public String getRepeatBarCode() {
        return repeatBarCode;
    }

    public void setRepeatBarCode(String repeatBarCode) {
        this.repeatBarCode = repeatBarCode;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Boolean getCancellation() {
        return isCancellation;
    }

    public void setCancellation(Boolean cancellation) {
        isCancellation = cancellation;
    }

    public Boolean getDeleted() {
        return isDeleted;
    }

    public void setDeleted(Boolean deleted) {
        isDeleted = deleted;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }
}
