package com.gizwits.lease.constant;

public enum  RefundStatus {
	APPLY(1,"待审核"),
	PASS(2,"已通过"),
	NO_PASS(3,"不通过"),
	REFUNDED(4,"已退款"),
	;

	public static RefundStatus get(Integer code) {
		for (RefundStatus refundStatus : values()) {
			if (refundStatus.getCode().equals(code)) {
				return refundStatus;
			}
		}
		return null;
	}

	/**
	 * 获取美团对应返回数据内容
	 * 10查询  60已发起 98 线下退款失败，可重试 99 退款失败 100 退款成功
	 * @param code
	 * @return
	 */
	public static int getMtrefundStatus (Integer code){
		for (RefundStatus refundStatus : values()) {
			if (refundStatus.getCode().equals(code)) {
				if(refundStatus.getCode().equals(1)||refundStatus.getCode().equals(2)){
					return 60;
				}else if(refundStatus.getCode().equals(3)){
					return 99;
				}else if (refundStatus.getCode().equals(4)){
					return 100;
				}
			}
		}
		return 98;
	}

	RefundStatus(Integer code, String msg) {
		this.code = code;
		this.msg = msg;
	}

	private Integer code;
	private String msg;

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
