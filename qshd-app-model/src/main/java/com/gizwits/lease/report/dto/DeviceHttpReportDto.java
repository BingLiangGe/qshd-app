package com.gizwits.lease.report.dto;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 电池设备HTTP上报
 * </p>
 *
 * @author fuzball
 * @since 2018-10-25
 */

public class DeviceHttpReportDto implements Serializable{

    /**
     * 柜子mac地址
     */
	private String cabinetMac;
    /**
     * 柜子仓门
     */
	private String cabinetDoors;
    /**
     * 电池设备条码
     */
	private String barcode;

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


}
