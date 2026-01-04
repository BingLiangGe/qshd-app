package com.gizwits.lease.device.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 用电记录表
 */
@TableName("electrical_recording")
public class ElectricalRecording extends Model<ElectricalRecording> {

    private static final long serialVersionUID = 1L;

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
     *
     */
    private String mac;

    /**
     * 设备sno
     */
    private String sno;

    /**
     * 添加时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date ctime;

    /**
     * 结算时间段
     */
    @TableField("section")
    private String section;

    /**
     * 是否是最新记录
     */
    @TableField("is_newest")
    private Boolean isNewest;

    /**
     * 当前的的电量
     */
    @TableField("electricity")
    private BigDecimal electricity;

    @TableField("use_electricity")
    private BigDecimal useElectricity;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getSno() {
        return sno;
    }

    public void setSno(String sno) {
        this.sno = sno;
    }

    public Date getCtime() {
        return ctime;
    }

    public void setCtime(Date ctime) {
        this.ctime = ctime;
    }

    public String getSection() {
        return section;
    }

    public void setSection(String section) {
        this.section = section;
    }

    public Boolean getNewest() {
        return isNewest;
    }

    public void setNewest(Boolean newest) {
        isNewest = newest;
    }

    public BigDecimal getElectricity() {
        return electricity;
    }

    public void setElectricity(BigDecimal electricity) {
        this.electricity = electricity;
    }

    public String getMac() {
        return mac;
    }

    public void setMac(String mac) {
        this.mac = mac;
    }

    public BigDecimal getUseElectricity() {
        return useElectricity;
    }

    public void setUseElectricity(BigDecimal useElectricity) {
        this.useElectricity = useElectricity;
    }
}
