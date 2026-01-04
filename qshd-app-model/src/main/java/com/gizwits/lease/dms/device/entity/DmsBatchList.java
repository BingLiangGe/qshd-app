package com.gizwits.lease.dms.device.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.FieldStrategy;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;
import java.util.Date;

/**
 * 出库入库记录表
 */
@TableName("dms_batch_list")
public class DmsBatchList extends Model<DmsBatchList> {
    @Override
    protected Serializable pkVal() {
        return this.id;
    }

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 电池条码
     */
    @TableField("bar_code")
    private String barCode;

    /**
     * 记录类型
     * BatchListType
     */
    private Integer type;

    /**
     * 电池首次入库时间
     */
    @TableField("first_time")
    private Date firstTime;

    /**
     * 出库类型
     * OutStockType
     */
    @TableField(value ="out_type",validate= FieldStrategy.IGNORED)
    private Integer outType;

    /**
     * 出库状态
     * OutStockStatus
     */
    @TableField(value = "out_status",validate= FieldStrategy.IGNORED)
    private Integer outStatus;

    /**
     * 出库接收方
     */
    @TableField(validate= FieldStrategy.IGNORED)
    private String receiver;

    /**
     * 是否成功
     * IsTrueEnum
     */
    private Integer status;

    /**
     * 批次
     */
    private String batch;

    /**
     * 流转批次
     */
    @TableField("circulation_batch")
    private String circulationBatch;

    /**
     * 出库接收方id
     */
    @TableField(value = "receiver_id",validate= FieldStrategy.IGNORED)
    private Integer receiverId;

    /**
     * 所属仓库
     */
    @TableField("depot_id")
    private Integer depotId;

    /**
     * 确认时间
     */
    private Date utime;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getBarCode() {
        return barCode;
    }

    public void setBarCode(String barCode) {
        this.barCode = barCode;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public Date getFirstTime() {
        return firstTime;
    }

    public void setFirstTime(Date firstTime) {
        this.firstTime = firstTime;
    }

    public Integer getOutType() {
        return outType;
    }

    public void setOutType(Integer outType) {
        this.outType = outType;
    }

    public Integer getOutStatus() {
        return outStatus;
    }

    public void setOutStatus(Integer outStatus) {
        this.outStatus = outStatus;
    }

    public String getReceiver() {
        return receiver;
    }

    public void setReceiver(String receiver) {
        this.receiver = receiver;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getBatch() {
        return batch;
    }

    public void setBatch(String batch) {
        this.batch = batch;
    }

    public Integer getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(Integer receiverId) {
        this.receiverId = receiverId;
    }

    public String getCirculationBatch() {
        return circulationBatch;
    }

    public void setCirculationBatch(String circulationBatch) {
        this.circulationBatch = circulationBatch;
    }

    public Integer getDepotId() {
        return depotId;
    }

    public void setDepotId(Integer depotId) {
        this.depotId = depotId;
    }

    public Date getUtime() {
        return utime;
    }

    public void setUtime(Date utime) {
        this.utime = utime;
    }
}
