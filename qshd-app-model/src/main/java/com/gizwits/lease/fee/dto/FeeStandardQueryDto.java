package com.gizwits.lease.fee.dto;

import lombok.Data;

import java.util.List;

@Data
public class FeeStandardQueryDto {

	private String name;
	private List<Integer> ids;
	private List<Integer> sysUserIds;
	private Integer channel;
}
