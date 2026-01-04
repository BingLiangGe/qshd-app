package com.gizwits.lease.constant;

public enum RefundIsOnline {
	online(1,"线上退款"),
	offline(2,"线下退款"),
	;

	public static RefundIsOnline get(Integer code) {
		for (RefundIsOnline refundStatus : values()) {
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
		for (RefundIsOnline refundStatus : values()) {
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

	RefundIsOnline(Integer code, String msg) {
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
