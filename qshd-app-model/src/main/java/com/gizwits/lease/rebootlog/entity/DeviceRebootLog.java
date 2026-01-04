package com.gizwits.lease.rebootlog.entity;

import com.baomidou.mybatisplus.enums.IdType;

import java.util.Date;

import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableName;

import java.io.Serializable;

/**
 * <p>
 *
 * </p>
 *
 * @author fuzball
 * @since 2018-12-28
 */
@TableName("device_reboot_log")
public class DeviceRebootLog extends Model<DeviceRebootLog> {

    private static final long serialVersionUID = 1L;

    /**
     * 自增ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    /**
     * 创建时间
     */
    private Date ctime;
    /**
     * 柜子设备序列号
     */
    @TableField("cabinet_sno")
    private String cabinetSno;
    /**
     * 柜子mac地址
     */
    @TableField("cabinet_mac")
    private String cabinetMac;
    /**
     * 指令级别  1 重启柜子程序  2 重启系统
     */
    private Integer level;
    /**
     * 来源  1 下发  2 上报
     */
    private Integer type;
    /**
     * 操作人员ID
     */
    @TableField("sys_user_id")
    private Integer sysUserId;
    /**
     * 操作人员用户名
     */
    @TableField("manage_name")
    private String manageName;
    /**
     * 下发，上报内容，json存储
     */
    private String info;


    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Date getCtime() {
        return ctime;
    }

    public void setCtime(Date ctime) {
        this.ctime = ctime;
    }

    public String getCabinetSno() {
        return cabinetSno;
    }

    public void setCabinetSno(String cabinetSno) {
        this.cabinetSno = cabinetSno;
    }

    public String getCabinetMac() {
        return cabinetMac;
    }

    public void setCabinetMac(String cabinetMac) {
        this.cabinetMac = cabinetMac;
    }

    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public Integer getSysUserId() {
        return sysUserId;
    }

    public void setSysUserId(Integer sysUserId) {
        this.sysUserId = sysUserId;
    }

    public String getManageName() {
        return manageName;
    }

    public void setManageName(String manageName) {
        this.manageName = manageName;
    }

    public String getInfo() {
        return info;
    }

    public void setInfo(String info) {
        this.info = info;
    }

    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}
