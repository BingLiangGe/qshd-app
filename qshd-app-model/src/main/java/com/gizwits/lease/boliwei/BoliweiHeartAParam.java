package com.gizwits.lease.boliwei;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Data
public class BoliweiHeartAParam {

	//总电量，单位：kwh
	private BigDecimal energy;
	//可借用数量
	private Integer borrow_avail;
	//可还数量
	private Integer remand_avail;
	//是否可换，0 or 1
	private Integer exchange_avail;
	//电池数
	private Integer bat_sum;
	//门数
	private Integer door_sum;
	// 充电柜状态：
	// err -> 故障,
	// disable -> 停用,
	// normal -> 正常
	private String status;

	//电柜固件版本
	private String version;
}
