package com.gizwits.lease.device.cabinet2.protocol;

import lombok.Data;


public class MeiTuanExchangeDto {
	private Integer state;
	private String msg;
	private Boolean next;
	private String orderNo;
	private String batterySn;

	public Integer getState() {
		return state;
	}

	public void setState(Integer state) {
		this.state = state;
	}

	public String getMsg() {
		return msg;
	}

	public void setMsg(String msg) {
		this.msg = msg;
	}

	public Boolean getNext() {
		return next;
	}

	public void setNext(Boolean next) {
		this.next = next;
	}

	public String getOrderNo() {
		return orderNo;
	}

	public void setOrderNo(String orderNo) {
		this.orderNo = orderNo;
	}

	public String getBatterySn() {
		return batterySn;
	}

	public void setBatterySn(String batterySn) {
		this.batterySn = batterySn;
	}

	@Override
	public String toString() {
		return "MeiTuanExchangeDto{" +
				", state=" + state +
				", msg='" + msg + '\'' +
				", next=" + next +
				", orderNo='" + orderNo + '\'' +
				", batterySn='" + batterySn + '\'' +
				'}';
	}
}
