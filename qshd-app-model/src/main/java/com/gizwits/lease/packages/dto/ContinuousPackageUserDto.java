package com.gizwits.lease.packages.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class ContinuousPackageUserDto {

	private String nickname;
	private String mobile;
	private Integer countUse;

}
