package com.gizwits.lease.enums;

public enum BoliweiLockStatus {
	LOCKED(0, "已关上"),
	OPENED(1, "已打开");

	public static BoliweiLockStatus getByMassage(int code) {
		for (BoliweiLockStatus status : values()) {
			if (status.getCode().equals(code)) return status;
		}
		return null;
	}

	private Integer code;
	private String message;

	BoliweiLockStatus(Integer code, String message) {
		this.code = code;
		this.message = message;
	}

	public Integer getCode() {
		return code;
	}

	public void setCode(Integer code) {
		this.code = code;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}
}
