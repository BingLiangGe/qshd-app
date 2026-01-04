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
 * 
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-01-25
 */
@TableName("dms_cabinet_report_excp")
public class DmsCabinetReportExcp extends Model<DmsCabinetReportExcp> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    /**
     * 电池条码
     */
    @TableField("bar_code")
    private String barCode;
    /**
     * 电柜的MAC地址,运营绑定站点查询使用
     */
    @TableField("cabinet_mac")
    private String cabinetMac;
    /**
     * 仓门
     */
    @TableField("cabinet_door")
    private Integer cabinetDoor;
    /**
     * 站点名称
     */
    @TableField("cabinet_name")
    private String cabinetName;

    /**
     * 省份
     */
    @TableField("cabinet_province")
    private String cabinetProvince;
    /**
     * 城市
     */
    @TableField("cabinet_city")
    private String cabinetCity;
    /**
     * 0异常，1正常
     */
    private Integer status;
    /**
     * 更新时间
     */
    private Date utime;
    /**
     * 创建时间
     */
    private Date ctime;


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

    public String getCabinetMac() {
        return cabinetMac;
    }

    public void setCabinetMac(String cabinetMac) {
        this.cabinetMac = cabinetMac;
    }

    public Integer getCabinetDoor() {
        return cabinetDoor;
    }

    public void setCabinetDoor(Integer cabinetDoor) {
        this.cabinetDoor = cabinetDoor;
    }

    public String getCabinetName() {
        return cabinetName;
    }

    public void setCabinetName(String cabinetName) {
        this.cabinetName = cabinetName;
    }



    public String getCabinetProvince() {
        return cabinetProvince;
    }

    public void setCabinetProvince(String cabinetProvince) {
        this.cabinetProvince = cabinetProvince;
    }

    public String getCabinetCity() {
        return cabinetCity;
    }

    public void setCabinetCity(String cabinetCity) {
        this.cabinetCity = cabinetCity;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Date getUtime() {
        return utime;
    }

    public void setUtime(Date utime) {
        this.utime = utime;
    }

    public Date getCtime() {
        return ctime;
    }

    public void setCtime(Date ctime) {
        this.ctime = ctime;
    }

    @Override
    protected Serializable pkVal() {
        return this.id;
    }

    @Override
    public String toString() {
        return "DmsCabinetReportExcp{" +
        "id=" + id +
        ", barCode=" + barCode +
        ", cabinetMac=" + cabinetMac +
        ", cabinetDoor=" + cabinetDoor +
        ", cabinetName=" + cabinetName +
        ", cabinetProvince=" + cabinetProvince +
        ", cabinetCity=" + cabinetCity +
        ", status=" + status +
        ", utime=" + utime +
        ", ctime=" + ctime +
        "}";
    }
}
