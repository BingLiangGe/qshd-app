package com.gizwits.lease.device.entity.dto;

import com.gizwits.lease.boliwei.BoliweiCtrlDoorStateRParam;
import com.gizwits.lease.device.entity.DeviceImage;
import com.gizwits.lease.device.entity.DeviceLaunchArea;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @author Micheal.chen
 * @date 2018-10-25
 */
@Data
public class DeviceExtCabinetDoorDto {

	/**
	 * 电池柜设备序列号
	 */
	private String cabinetSno;

	/**
	 * 柜子mac 地址
	 */
	private String mac;
	/**
	 * 门编号
	 */
	private Integer serial;

	/**
	 * 0=启用，1=禁用，2=整柜禁用, 3=整柜启用,当ctrl_type为2和3时可不发doors内容
	 */
	private Integer ctrlType;
	// 禁用并断充判断   0 开启充电且解除禁用   1 禁用且断充
	private Integer chargeCtrlType;

	private List<BoliweiCtrlDoorStateRParam.Doors> doors;


	/**
	 * 状态，0：正常，1：故障
	 */
	private Integer status;
	/**
	 * 是否有电池，1：有，0：没有
	 */
	private Integer isBatteryInside;
	/**
	 * 单元仓门锁状态   0=已关上    1=已打开
	 */
	private Integer doorLock;
	/**
	 * 电池锁状态       0=已锁上    1=已打开
	 */
	private Integer batteryLock;
	/**
	 * 行程开关锁状态   0=已锁上    1=已打开
	 */
	private Integer strokeLock;

	@ApiModelProperty("电池条码")
	private String barCode;

	private Integer power;

	/**
	 * 原因
	 * 禁用或者启用
	 */
	private String reason;

	/**
	 * 设备序列号
	 */
	private String sno;

	/**
	 * 柜子名称
	 */
	private String name;

	/**
	 * 操作人
	 */
	private String userName;

	/**
	 * 禁用的状态：0启用，1禁用
	 */
	private Integer doorEnable;

	private Integer charge;//充电状态 0 = 无充电 1 = 充电中

	private Integer chargeEnable;//单元仓充电使能状态 0 = 充电功能能关闭 1 = 充电功能开启


	/**
	 * 仓门版本号
	 */
	private String cabinet_door_version;

	private DeviceLaunchArea deviceLaunchArea;

	/**
	 * 柜子图片url
	 */
	private List<DeviceImage> imgs;
}
