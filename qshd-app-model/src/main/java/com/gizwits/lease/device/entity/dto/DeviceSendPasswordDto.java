package com.gizwits.lease.device.entity.dto;

import lombok.Data;

import java.util.List;

//TODO 下发柜子设备密码Dto
@Data
public class DeviceSendPasswordDto {

	private List<String> snos;
	private String password;
	private Boolean all = false;

}
