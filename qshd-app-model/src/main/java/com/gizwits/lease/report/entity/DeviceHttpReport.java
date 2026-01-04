package com.gizwits.lease.report.entity;

import com.baomidou.mybatisplus.enums.IdType;
import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableName;
import java.io.Serializable;

/**
 * <p>
 * 电池设备HTTP上报
 * </p>
 *
 * @author fuzball
 * @since 2018-10-25
 */
@TableName("device_http_report")
public class DeviceHttpReport extends Model<DeviceHttpReport> {

    private static final long serialVersionUID = 1L;

    /**
     * 自增ID
     */
	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
    /**
     * 创建时间
     */
	private Date ctime;
    /**
     * 更新时间
     */
	private Date utime;
    /**
     * 订单号
     */
	@TableField("order_no")
	private String orderNo;
    /**
     * 柜子mac地址
     */
	@TableField("cabinet_mac")
	private String cabinetMac;
    /**
     * 柜子仓门
     */
	@TableField("cabinet_doors")
	private String cabinetDoors;
    /**
     * 电池设备条码
     */
	private String barcode;
    /**
     * 当前状态
     */
	private String status;
    /**
     * 上报类型 1、在柜子 2、不在柜子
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

	public Date getUtime() {
		return utime;
	}

	public void setUtime(Date utime) {
		this.utime = utime;
	}

	public String getOrderNo() {
		return orderNo;
	}

	public void setOrderNo(String orderNo) {
		this.orderNo = orderNo;
	}

	public String getCabinetMac() {
		return cabinetMac;
	}

	public void setCabinetMac(String cabinetMac) {
		this.cabinetMac = cabinetMac;
	}

	public String getCabinetDoors() {
		return cabinetDoors;
	}

	public void setCabinetDoors(String cabinetDoors) {
		this.cabinetDoors = cabinetDoors;
	}

	public String getBarcode() {
		return barcode;
	}

	public void setBarcode(String barcode) {
		this.barcode = barcode;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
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

}
