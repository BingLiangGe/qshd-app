package com.gizwits.lease.boliwei;

import lombok.Data;

@Data
public class BoliweiQrcodeRParam {

	//设备二维码
	private String dev_qr;
	//微信小程序二维码
	private String wechat_qr;
	//时间戳
	private String ts;

}
