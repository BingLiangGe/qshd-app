package com.gizwits.lease.work.dto;

public class WorkOrderScanDto {

	private String id;
	private String qrcode;

	public String getId() { return id; }

	public void setId(String id) { this.id = id; }

	public String getQrcode() {
		return qrcode;
	}

	public void setQrcode(String qrcode) {
		this.qrcode = qrcode;
	}
}
