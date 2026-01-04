package com.gizwits.lease.warning.entity;

import com.baomidou.mybatisplus.enums.IdType;

import java.util.Date;

import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableName;

import java.io.Serializable;

/**
 * <p>
 * 机智云上报电池原始日志数据
 * </p>
 *
 * @author fuzball
 * @since 2019-06-18
 */
@TableName("warning_early_battery_gizwits_info")
public class WarningEarlyBatteryGizwitsInfo extends Model<WarningEarlyBatteryGizwitsInfo> {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Date ctime;
    /**
     * 电池条码
     */
    private String sn;
    /**
     * 电池剩余百分比
     */
    @TableField("battery_soc")
    private Integer batterySoc;
    /**
     * 电池健康百分比
     */
    @TableField("battery_soh")
    private Integer batterySoh;
    /**
     * 电池温度数据
     */
    @TableField("bat_temp")
    private Integer batTemp;
    /**
     * 循环次数
     */
    @TableField("cycle_counter")
    private Integer cycleCounter;
    /**
     * 电池总电压
     */
    @TableField("pack_voltage")
    private Integer packVoltage;
    /**
     * 电池故障  一期不用，二期预留；使用时解析
     */
    @TableField("battery_error")
    private String batteryError;
    /**
     * 电池告警  使用时解析
     */
    @TableField("battery_alarm")
    private String batteryAlarm;


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Date getCtime() {
        return ctime;
    }

    public void setCtime(Date ctime) {
        this.ctime = ctime;
    }

    public String getSn() {
        return sn;
    }

    public void setSn(String sn) {
        this.sn = sn;
    }

    public Integer getBatterySoc() {
        return batterySoc;
    }

    public void setBatterySoc(Integer batterySoc) {
        this.batterySoc = batterySoc;
    }

    public Integer getBatterySoh() {
        return batterySoh;
    }

    public void setBatterySoh(Integer batterySoh) {
        this.batterySoh = batterySoh;
    }

    public Integer getBatTemp() {
        return batTemp;
    }

    public void setBatTemp(Integer batTemp) {
        this.batTemp = batTemp;
    }

    public Integer getCycleCounter() {
        return cycleCounter;
    }

    public void setCycleCounter(Integer cycleCounter) {
        this.cycleCounter = cycleCounter;
    }

    public Integer getPackVoltage() {
        return packVoltage;
    }

    public void setPackVoltage(Integer packVoltage) {
        this.packVoltage = packVoltage;
    }

    public String getBatteryError() {
        return batteryError;
    }

    public void setBatteryError(String batteryError) {
        this.batteryError = batteryError;
    }

    public String getBatteryAlarm() {
        return batteryAlarm;
    }

    public void setBatteryAlarm(String batteryAlarm) {
        this.batteryAlarm = batteryAlarm;
    }

    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}
