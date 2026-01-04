package com.gizwits.lease.enums;

public enum FeeStandardType {

	DAY(1, "按天"),
	TIMES(2, "按次"),
    //TODO 增加按月 2018-07-30
	MONTH(3,"按月");

	public static FeeStandardType get(Integer code) {
		for (FeeStandardType feeStandardType : values()) {
			if (feeStandardType.code.equals(code)) return feeStandardType;
		}
		return null;
	}

	private Integer code;
	private String msg;

	FeeStandardType(Integer code, String msg) {
		this.code = code;
		this.msg = msg;
	}

	public Integer getCode() {
		return code;
	}

	public void setCode(Integer code) {
		this.code = code;
	}

	public String getMsg() {
		return msg;
	}

	public void setMsg(String msg) {
		this.msg = msg;
	}
}
