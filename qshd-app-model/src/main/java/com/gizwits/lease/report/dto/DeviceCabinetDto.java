package com.gizwits.lease.report.dto;

import java.io.Serializable;

/**
 * <p>
 * 电池设备HTTP上报
 * </p>
 *
 * @author fuzball
 * @since 2018-10-25
 */

public class DeviceCabinetDto implements Serializable{

    /**
     * 柜子仓门
     */
	private String Doors;
    /**
     * 电池设备条码
     */
	private String barcode;

	public String getBarcode() {
		return barcode;
	}

	public void setBarcode(String barcode) {
		this.barcode = barcode;
	}


	public String getDoors() {
		return Doors;
	}

	public void setDoors(String doors) {
		Doors = doors;
	}
}
