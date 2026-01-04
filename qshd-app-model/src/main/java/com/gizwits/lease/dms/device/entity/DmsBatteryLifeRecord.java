package com.gizwits.lease.dms.device.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 *  电池操作记录
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-01-16
 */
@TableName("dms_battery_life_record")
public class DmsBatteryLifeRecord extends Model<DmsBatteryLifeRecord> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    /**
     * 创建时间
     */
    private Date ctime;
    /**
     * 用户id
     */
    @TableField("user_id")
    private Integer userId;
    /**
     * 电池sno
     */
    @TableField("bar_code")
    private String barCode;
    /**
     * BatteryStatus
     * 状态
     */
    @TableField("life_status")
    private Integer lifeStatus;
    /**
     * 描述
     */
    private String remark;
    /**
     * 柜子sno
     */
    @TableField("cabinet_sno")
    private String cabinetSno;
    /**
     * 仓门
     */
    private Integer door;
    /**
     * 随机控制编号
     */
    @TableField("ctrl_number")
    private String ctrlNumber;
    /**
     * 类型
     */
    private Integer type;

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

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getBarCode() {
        return barCode;
    }

    public void setBarCode(String barCode) {
        this.barCode = barCode;
    }

    public Integer getLifeStatus() {
        return lifeStatus;
    }

    public void setLifeStatus(Integer lifeStatus) {
        this.lifeStatus = lifeStatus;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getCabinetSno() {
        return cabinetSno;
    }

    public void setCabinetSno(String cabinetSno) {
        this.cabinetSno = cabinetSno;
    }

    public Integer getDoor() {
        return door;
    }

    public void setDoor(Integer door) {
        this.door = door;
    }

    public String getCtrlNumber() {
        return ctrlNumber;
    }

    public void setCtrlNumber(String ctrlNumber) {
        this.ctrlNumber = ctrlNumber;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }


    @Override
    protected Serializable pkVal() {
        return this.id;
    }

    @Override
    public String toString() {
        return "DmsBatteryLifeRecord{" +
        "id=" + id +
        ", ctime=" + ctime +
        ", userId=" + userId +
        ", barCode=" + barCode +
        ", lifeStatus=" + lifeStatus +
        ", remark=" + remark +
        ", cabinetSno=" + cabinetSno +
        ", door=" + door +
        ", ctrlNumber=" + ctrlNumber +
        ", type=" + type +
        "}";
    }
}
