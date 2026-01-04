package com.gizwits.lease.enums;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

public enum OrderServiceType {
	WORK_ORDER_MESSAGE(0, "单电池"),
	DEVICE_MESSAGE(1,"双电池"),
	;

	private Integer code;
	private String name;

	static Map<Integer,String> map;

	static {
		map = Arrays.stream(OrderServiceType.values()).collect(Collectors.toMap(item -> item.code, item -> item.name));
	}

	public static String getName(Integer code){
		return map.get(code);
	}
	OrderServiceType(Integer code, String name) {
		this.code = code;
		this.name = name;
	}

	public Integer getCode() {
		return code;
	}

	public void setCode(Integer code) {
		this.code = code;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}
}