package com.gizwits.lease.boliwei;

import lombok.Data;

@Data
public class BoliweiCtrlAParam {

	public static final String CTRL_TYPE_BORROW = "borrow";
	public static final String CTRL_TYPE_REMAND = "remand";
	public static final String CTRL_TYPE_EXCHANGE = "exchange";
	public static final String CTRL_TYPE_DISABLE = "disable";
	public static final String CTRL_TYPE_ENABLE = "enable";
	public static final String CTRL_TYPE_OPEN = "open";
	public static final String CTRL_TYPE_CLOSE = "close";

	public static final String DEVICE_TYPE_DEVICE = "device";
	public static final String DEVICE_TYPE_D_LOCK = "d_lock";
	public static final String DEVICE_TYPE_B_LOCK = "b_lock";

	private String ctrl_type;
	private String device_type;
	private Integer device_number;
	private String sn;

	public BoliweiCtrlAParam(String ctrl_type) {
		this.ctrl_type = ctrl_type;
	}
}
