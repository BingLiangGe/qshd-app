package com.gizwits.lease.enums;

public enum  OrderAbnormalReason {
	UNKNOW_STATUS(0, "未知状态"),
	STATUS_COMMAND_NULL(1, "产品没有配置状态数据点"),
	SEND_COMMAND_FAIL(2, "云端下发指令失败"),
	DEVICE_STATUS_WRONG(3, "设备上报状态有误"),
	DEVICE_STATUS_TIMEOUT(4, "设备没有上报"),
	USER_WRONG_OPERATE(5, "用户操作失误"),
	FAILURE_BORROW_OPEN_D_LOCK(7100, "门锁打开失败"),//借电池过程：开门锁中出错
	FAILURE_BORROW_OPEN_B_LOCK(7101, "电池锁打开失败"),//借电池过程：开电池锁中出错
	FAILURE_BORROW_BATTERY_OUT(7102, "超时未取走电池"),//借电池过程：没有取出电池
	ERROR_BORROW_NOT_CLOSE_DOOR(7103, "仓门没有关闭"),//借电池过程：最后没有关门

	ERROR_BORROW_CHECK_DOOR_EXCEP(7200, "检测仓门时通讯异常"),//借电池过程：电柜检测仓门通讯异常
	ERROR_BORROW_CHECK_BATTERY_LOCK_EXCEP(7201, "检测电池锁时通讯异常"),//借电池过程：电柜检测电池锁时通讯异常
	ERROR_BORROW_CHECK_BATTERY_EXIST_EXCEP(7202, "检测电池是否取走时通讯异常"),//借电池过程：电柜检测电池是否取走通讯异常
	ERROR_BORROW_CHECK_BATTERY_CLOSE_DOOR_EXIST_EXCEP(7203, "检测关门时通讯异常"),//借电池过程：电柜检测关门时通讯异常
	STAT_BORROW_WAITING_CLOSE_DOOR(1103, "电池借出成功，仓门未关"),//借电池过程：等待关门
	SUCCESS_BORROW(1104, "租借成功"),//借成功
	SUCCESS_REMAND(2105, "归还成功"),//还成功
	PREPARE_RETURN_ORDER(2106, "预备归还"),//在换电二维码结果上报的时候使用到，用于更快的将小程序二维码状态为已消费
	FAILURE_REMAND_OPEN_D_LOCK(6100, "门锁打开失败"),//还电池过程：开门锁中出错
	FAILURE_REMAND_OPEN_B_LOCK(6101, "电池锁打开失败"),//还电池过程：开电池锁中出错
	FAILURE_REMAND_BATTERY_IN(6102, "超时未归还电池"),//还电池过程：没有插入电池
	FAILURE_REMAND_BATTERY_CHECK(6103, "插入的电池无效"),//还电池过程：识别电池出错和订单中电池条码不符合
//	RETURN_BATTERY_SUCCESS_NOT_CLOSE_DOOR(6104, "仓门没有关闭,归还成功"),//还电池过程：最后没有关门
	RETURN_BATTERY_SUCCESS_NOT_CLOSE_DOOR(6104, "超时未关闭仓门，归还失败"),//还电池过程：最后没有关门
	RROR_REMAND_NOT_BATTERY_LOCK(6105, "电池锁锁电池失败"),//还电池认证过程：电池锁锁电池失败
	RROR_REMAND_NOT_QSHD_BATTERY(6106, "柜子认证电池失败"),//还电池认证过程：柜子认证电池是否属于骑士换电电池认证失败
	RROR_REMAND_NO_BATTERY_BORROW(6107, "无电池可借"),//当柜子中无可借出电池的条件下，上报此结果,出现场景：换的还过程
	RETURN_BATTERY_FAIL_NOT_CLOSE_DOOR(6108, "仓门没有关闭,归还失败"),

	ERROR_REMAND_CHECK_BATTERY_LOCK_EXCEP(6200, "检测电池锁时通讯异常"),//还电池过程：电柜检测电池锁时通讯异常
	ERROR_REMAND_CHECK_DOOR_EXCEP(6201, "检测仓门是否打开时通讯异常"),//还电池过程：电柜检测仓门是否打开通讯异常
	ERROR_REMAND_CHECK_BATTERY_EXIST_EXCEP(6202, "检测电池是否插入时通讯异常"),//还电池过程：电柜检测电池是否插入时通讯异常
	ERROR_REMAND_CHECK_BATTERY_EXCEP(6203, "检测电池是否识别时通讯异常"),//还电池过程：电柜检测电池是否识别时通讯异常
	ERROR_REMAND_CHECK_CLOSE_BATTERY_EXCEP(6204, "检测仓门是否关闭时通讯异常"),//还电池过程：电柜检测仓门是否关闭时通讯异常
	ERROR_REMAND_CHECK_CLOSE_DOOR_EXCEP(6208, "仓门没有关闭,归还失败,can总线通讯异常"),//还仓门没有关闭,归还失败,can总线通讯异常


	FAILURE_EXCHANGE_RETURN_OPEN_D_LOCK(8300, "退电旧电池弹出失败，仓门开启失败"),//换电池过程中的退电池过程：开门锁中出错
	FAILURE_EXCHANGE_RETURN_OPEN_B_LOCK(8301, "退电旧电池弹出失败,电池锁开失败"),//换电池过程中的退电池过程：开电池锁中出错
	FAILURE_EXCHANGE_RETURN_BATTERY_OUT(8302, "退电超时未取走旧电池"),//换电池过程中的退电池过程：没有取出电池
	FAILURE_EXCHANGE_RETURN_DONE(304, "退电退回成功"),
	ERROR_EXCHANGE_RETURN_NOT_CLOSE_DOOR(8303, "退电没有关闭仓门"),//换电池过程中的退电池过程：最后没有关门
	COMMAND_TIME_OUT(9001, "指令下发超时"),//借的时候下发的指令的时间和到达柜子的时间超过5s 默认阀值异常，此时柜子不响应借指令，借订单自动结束
	SYS_USER_FINSH_ORDER(9002, "订单已被运营结束"),//运营人员结束订单

	CABINET_BUSY_DMS(9003,"柜子占用中，稍后再试"),
	NO_BATTERY_RETURN_DMS(9004,"无空仓可以归还电池"),
	TIMEOUT(99999, "获取设备状态超时"),
	CABINET_OUTAGE_DMS(9005,"柜子断电"),

	SEND_ORDER_CMD_FAIL(9501,"网络异常,下单失败!"),
	SEND_ORDER_CMD_FAIL_DEV_OFFLINE(9502,"设备离线!"),
	QRCODE_ORDER_TIMEOUT_FAILURE(9200,"二维码超时失效!"),
	SEND_CMD_NO_ACK(9201,"当前网络不好，柜子无回应!"),
	NO_BATTERY_BORROW(9202, "无可借用的电池"),//无可借用的电池
	CABINET_BUSY(9203,"柜子占用中，稍后再试"),
	NO_BATTERY_RETURN(9204,"无空仓可以归还电池"),
	CABINET_OUTAGE(9205,"柜子断电"),
	CABINET_DOOR_REPORT_BORROW_EXCEPTION(9206,"单元仓上报无电池,无法判定用户是否取到电池!"),
	CABINET_DOOR_REPORT_RETURN_EXCEPTION(9207,"单元仓上报有电池,无法判定用户是否取到电池!"),

	CABINET_WAIT_DOOR_TIME_OUT_BATTERY_LOCKED_DOOR_OPENED(9208,"等待仓门超时,电池已锁,仓门未关"),
	CABINET_WAIT_DOOR_TIME_OUT_BATTERY_LOCKED_DOOR_CLOSED(9209,"等待仓门超时,电池已锁,仓门已开"),
	CABINET_WAIT_DOOR_TIME_OUT_BATTERY_UNLOCKED_DOOR_OPENED(9210,"等待仓门超时,电池未锁,仓门未关"),
	CABINET_WAIT_DOOR_TIME_OUT_BATTERY_UNLOCKED_DOOR_CLOSED(9211,"等待仓门超时,电池未锁,仓门已开"),


	;


	OrderAbnormalReason(Integer code, String description) {
		this.code = code;
		this.description = description;
	}

	public static OrderAbnormalReason get(Integer code) {
		for (OrderAbnormalReason orderAbnormalReason : values()) {
			if (orderAbnormalReason.code.equals(code)) {
				return orderAbnormalReason;
			}
		}

		return UNKNOW_STATUS;
	}

	public static String orderAbnormalReasonDescription(Integer code){
		for (OrderAbnormalReason orderAbnormalReason : values()) {
			if (orderAbnormalReason.code.equals(code)) {
				return orderAbnormalReason.getDescription();
			}
		}
		return  "未知的异常状态";
	}


	private Integer code;
	private String description;

	public Integer getCode() {
		return code;
	}

	public void setCode(Integer code) {
		this.code = code;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}
}
