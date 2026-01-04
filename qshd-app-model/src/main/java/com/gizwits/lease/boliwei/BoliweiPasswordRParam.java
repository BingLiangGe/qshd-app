package com.gizwits.lease.boliwei;

import lombok.Data;

//TODO 下发柜子管理员password

@Data
public class BoliweiPasswordRParam {

	//设备admin密码
	private String passwd;
	//时间戳
	private String ts;

}
