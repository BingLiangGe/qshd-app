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
 * 故障仓操作记录表
 */
@TableName("operation_record")
public class OperationRecord extends Model<OperationRecord> {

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
     * 对应设备mac地址
     */
    private String mac;

    /**
     * 对应设备序列号
     */
    private String sno;

    @TableField("sysuserid")
    private Integer sysUserId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date ctime;

    /**
     * 操作原因
     */
    private String reason;

    /**
     * 类型
     */
    private Integer type;

    /**
     * 门编号
     */
    private Integer serial;

    /**
     * 设备名称
     */
    private String name;

    /**
     *操作人名称
     */
    @TableField("sys_user_name")
    private String userName;

    /**
     *操作人名称
     */
    @TableField("bar_code")
    private String barCode;

    /**
     * DB用户id
     */
    @TableField("user_id")
    private Integer userId;

    /**
     * DB用户名称
     */
    @TableField("dms_user_name")
    private String dmsUserName;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getMac() {
        return mac;
    }

    public void setMac(String mac) {
        this.mac = mac;
    }

    public String getSno() {
        return sno;
    }

    public void setSno(String sno) {
        this.sno = sno;
    }

    public Integer getSysUserId() {
        return sysUserId;
    }

    public void setSysUserId(Integer sysUserId) {
        this.sysUserId = sysUserId;
    }

    public Date getCtime() {
        return ctime;
    }

    public void setCtime(Date ctime) {
        this.ctime = ctime;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getBarCode() {
        return barCode;
    }

    public void setBarCode(String barCode) {
        this.barCode = barCode;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getDmsUserName() {
        return dmsUserName;
    }

    public void setDmsUserName(String dmsUserName) {
        this.dmsUserName = dmsUserName;
    }

}
