package com.gizwits.lease.dms.device.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;
import java.util.Date;

/**
 * 仓库类
 */
@TableName("dms_depot")
public class DmsDepot extends Model<DmsDepot> {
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
     * 仓库名称
     */
    @TableField("depot_name")
    private String depotName;

    /**
     * 创建时间
     */
    private Date ctime;

    /**
     * 修改时间
     */
    private Date utime;

    /**
     * 类型
     * 0总仓 1分仓
     */
    @TableField("depot_type")
    private Integer depotType;

    /**
     * 归属
     */
    @TableField("depot_ascription")
    private String depotAscription;

    /**
     * 入库数
     */
    @TableField("in_stock")
    private Integer inStock;

    /**
     * 出库数
     */
    @TableField("out_stock")
    private Integer outStock;

    /**
     * 当前库存
     */
    private Integer stock;

    /**
     * 省
     */
    private String province;

    /**
     * 市
     */
    private String city;

    /**
     * 详细地址
     */
    private String address;

    /**
     * 状态
     * 0正常 1停用
     */
    private Integer status;

    /**
     * 库容
     */
    @TableField("depot_capacity")
    private Integer depotCapacity;

    /** 代理/运营商id */
    @TableField("ascription_id")
    private Integer ascriptionId;

    /**
     * 归属type
     * 1 代理商 2运营商
     */
    @TableField("attribution_type")
    private Integer attributionType;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getDepotName() {
        return depotName;
    }

    public void setDepotName(String depotName) {
        this.depotName = depotName;
    }

    public Date getCtime() {
        return ctime;
    }

    public void setCtime(Date ctime) {
        this.ctime = ctime;
    }

    public Date getUtime() {
        return utime;
    }

    public void setUtime(Date utime) {
        this.utime = utime;
    }

    public Integer getDepotType() {
        return depotType;
    }

    public void setDepotType(Integer depotType) {
        this.depotType = depotType;
    }

    public String getDepotAscription() {
        return depotAscription;
    }

    public void setDepotAscription(String depotAscription) {
        this.depotAscription = depotAscription;
    }

    public Integer getInStock() {
        return inStock;
    }

    public void setInStock(Integer inStock) {
        this.inStock = inStock;
    }

    public Integer getOutStock() {
        return outStock;
    }

    public void setOutStock(Integer outStock) {
        this.outStock = outStock;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getDepotCapacity() {
        return depotCapacity;
    }

    public void setDepotCapacity(Integer depotCapacity) {
        this.depotCapacity = depotCapacity;
    }

    public Integer getAscriptionId() {
        return ascriptionId;
    }

    public void setAscriptionId(Integer ascriptionId) {
        this.ascriptionId = ascriptionId;
    }

    public Integer getAttributionType() {
        return attributionType;
    }

    public void setAttributionType(Integer attributionType) {
        this.attributionType = attributionType;
    }
}
