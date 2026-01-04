package com.gizwits.lease.packages.dto;

import com.baomidou.mybatisplus.annotations.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class TimePackageOrderDto {

	private String orderNo;
	private Integer status;
	private String statusDesc;
	private Integer userId;
	private BigDecimal fee;
	private Object num;
	private String unit;
	private String province;
	private String city;
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date validTime;
	private Integer payType;
	private String payTypeDesc;
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date payTime;
	private String preOrderNo;
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date preValidTime;
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date ctime;
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date utime;
	private String userName;
	private String userMobile;
	private Integer agent_id;
	/**来源类型**/
	private Integer formType;
    private String formTypeDesc;
	/**来源**/
	private String fromName;
	private Integer serviceTypeInt;

	/** 服务类型 0 单电  1 双电 */
	private Object serviceType;

	/** 退款金额 */
	private Double refundFee;

}
