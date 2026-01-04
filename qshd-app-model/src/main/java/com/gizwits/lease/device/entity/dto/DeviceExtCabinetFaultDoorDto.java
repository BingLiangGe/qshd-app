package com.gizwits.lease.device.entity.dto;

import com.gizwits.lease.boliwei.BoliweiCtrlDoorStateRParam;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @author zsy
 * @date 2019-3-11
 */
@Data
public class DeviceExtCabinetFaultDoorDto {

	/**
	 * 柜子mac 地址
	 */
	private String mac;
	/**
	 * 门编号
	 */
	private Integer serial;

	/**
	 * 单元仓软件版本号
	 */
	private Integer ver;

	/**
	 * 柜子名称
	 */
	private String name;

	/**
	 * 原因
	 * 禁用或者启用
	 */
	private String reason;

	/**
	 * 操作人
	 */
	private String userName;

	/**
	 * 禁用的状态：0启用，1禁用
	 */
	private Integer doorEnable;

	private Date ctime;

	/** 省市区 */
	private String address;

	/**
	 * 单元仓充电状态  0 = 关闭充电 1 = 开启充电
	 */
	private boolean chargeEnable;

	/** 电池条码 */
	private String barsn;


	private  Boolean  door_if_open;

	private Integer barsnOptType;

	private Integer bar_chip_highest_temp;

	/**
	 * 电池锁状态    0=已锁上    1=已打开
	 */
	private Integer batteryLock;
	/**
	 * 行程开关锁状态  0=已锁上    1=已打开
	 */
	private Integer strokeLock;
	/**
	 * 单元仓门锁状态    0=已关上    1=已打开
	 */
	private Integer doorLock;


}
