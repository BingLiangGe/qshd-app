package com.gizwits.lease.constant;

public enum RefundMeituanStatus {
	FIND(10,"查询"),
	INITIATED(60,"已发起"),
	LOSS_SUCCESS(81,"丢失电池，已扣除"),
	FAILED_RETRY(98,"线下退款失败，可重试"),
	FAILED(99,"退款失败"),
	SUCCESS(100,"退款成功"),
	;
	/**
	 * 获取美团对应返回数据内容
	 * 10查询  60已发起 81 丢失电池，已扣除 98 线下退款失败，可重试 99 退款失败 100 退款成功
	 * @param code
	 * @return
	 */
	public static RefundMeituanStatus get(Integer code) {
		for (RefundMeituanStatus refundStatus : values()) {
			if (refundStatus.getCode().equals(code)) {
				return refundStatus;
			}
		}
		return null;
	}


	RefundMeituanStatus(Integer code, String msg) {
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
