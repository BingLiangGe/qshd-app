package com.gizwits.lease.dms.device.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;
import java.util.Date;

/**
 * 电池日志表
 */
@TableName("dms_battery_log")
public class DmsBatteryLog extends Model<DmsBatteryLog> {
    @Override
    protected Serializable pkVal() {
        return this.id;
    }

    /**
     *Id
     */
//    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 创建时间
     */
    private Date ctime;

    /**
     * 操作类型
     * BatteryLogType
     */
    private Integer type;

    /**
     * 操作人
     */
    @TableField("user_id")
    private Integer userId;

    /**
     * 操作人名称
     */
    @TableField("user_name")
    private String userName;

    /**
     * 电池barcode
     */
//    @TableField("bar_code")
    private String barCode;

    /**
     * 创建仓库id
     */
//    @TableField("depot_id")
    private Integer depotId;

    /**
     * 仓库名称
     */
//    @TableField("depot_name")
    private String depotName;

    /**
     * 批次
     */
    private String batch;

    /**
     * 柜子id
     */
//    @TableField("cabinet_sno")
    private String cabinetSno;

    /**
     * 柜子名称
     */
    @TableField("cabinet_name")
    private String cabinetName;

    /**
     * 仓门号
     */
//    @TableField("door_number")
    private Integer doorNumber;

    /**
     * 订单id
     */
//    @TableField("order_no")
    private String orderNo;

    /**
     * 操作节点
     */
    private Integer node;

    /**
     * 占用天数
     */
    private Integer occupy;

    /**
     * 回收供应商接受方
     */
    private String supplierName;

    /**
     * 调拨运营
     */
    private String collect;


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

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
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

    public Integer getDepotId() {
        return depotId;
    }

    public void setDepotId(Integer depotId) {
        this.depotId = depotId;
    }

    public String getDepotName() {
        return depotName;
    }

    public void setDepotName(String depotName) {
        this.depotName = depotName;
    }

    public String getBatch() {
        return batch;
    }

    public void setBatch(String batch) {
        this.batch = batch;
    }

    public String getCabinetSno() {
        return cabinetSno;
    }

    public void setCabinetSno(String cabinetSno) {
        this.cabinetSno = cabinetSno;
    }

    public String getCabinetName() {
        return cabinetName;
    }

    public void setCabinetName(String cabinetName) {
        this.cabinetName = cabinetName;
    }

    public Integer getDoorNumber() {
        return doorNumber;
    }

    public void setDoorNumber(Integer doorNumber) {
        this.doorNumber = doorNumber;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public Integer getNode() {
        return node;
    }

    public void setNode(Integer node) {
        this.node = node;
    }

    public Integer getOccupy() {
        return occupy;
    }

    public void setOccupy(Integer occupy) {
        this.occupy = occupy;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    public String getCollect() {
        return collect;
    }

    public void setCollect(String collect) {
        this.collect = collect;
    }
}