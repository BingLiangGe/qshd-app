package com.gizwits.lease.enums;

public enum FeeStandardDiscountType {

	NONE(0, "无"),
	PROMOTION(1, "促销"),
	GIVE(2, "满赠");

	public static FeeStandardDiscountType get(Integer code) {
		for (FeeStandardDiscountType discountType : values()) {
			if (discountType.code.equals(code)) return discountType;
		}
		return null;
	}

	private Integer code;
	private String msg;

	FeeStandardDiscountType(Integer code, String msg) {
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
