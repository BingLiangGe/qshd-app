package com.gizwits.lease.device.entity.dto;

import lombok.Data;

import java.util.List;

@Data
public class DeviceSendQrcodeDto {

	private List<String> snos;
	private Boolean all = false;

}
