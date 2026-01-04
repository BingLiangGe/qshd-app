package com.gizwits.lease.enums;

public enum BoliweiCtrlStateType {
	UNKNOWN("-1", "未知状态"),//micheal add
	STAT_IDLE("0", "设备空闲"),//空闲
	STAT_READY("1", "设备正在处理中"),//设备就绪
    STAT_OVERRTIME("2", "指令下发超时"),//设备就绪

	STAT_REMAND_OPENING_D_LOCK("2100", "门锁打开中..."),//还电池过程：开门锁中
	STAT_REMAND_OPENING_B_LOCK("2101", "电池锁打开成功!"),//还电池过程：开电池锁中
	STAT_REMAND_WAITING_BATTERY_IN("2102", "仓门开启成功，请插入电池!"),//还电池过程：等待插入电池
	STAT_REMAND_WAITING_BATTERY_CHECK("2103", "正在识别电池..."),//还电池过程：正在识别电池
	STAT_REMAND_WAITING_CLOSE_DOOR("2104", "请关闭仓门!"),//借电池过程：等待关门

	STAT_BORROW_OPENING_D_LOCK("1100", "门锁打开中..."),//借电池过程：开门锁中
	STAT_BORROW_OPENING_B_LOCK("1101", "电池锁打开中..."),//借电池过程：开电池锁中
	STAT_BORROW_WAITING_BATTERY_OUT("1102", "请取出电池!"),//借电池过程：等待取出电池
	STAT_BORROW_WAITING_CLOSE_DOOR("1103", "电池借出成功，请关闭仓门!"),//借电池过程：等待关门

	STAT_EXCHANGE_REMAND_OPENING_D_LOCK("100", "门锁打开中"),//换电池过程中的还电池过程：开门锁中
	STAT_EXCHANGE_REMAND_OPENING_B_LOCK("101", "电池锁打开中"),//换电池过程中的还电池过程：开电池锁中
	STAT_EXCHANGE_REMAND_WAITING_BATTERY_IN("102", "请插入旧电池"),//换电池过程中的还电池过程：等待插入电池
	STAT_EXCHANGE_REMAND_WAITING_BATTERY_CHECK("103", "正在识别电池"),//换电池过程中的还电池过程：正在识别电池
	STAT_EXCHANGE_REMAND_WAITING_CLOSE_DOOR("104", "请关闭仓门"),//换电池过程中的还电池过程：等待关门
	STAT_EXCHANGE_REMAND_DONE("105", "归还成功"),//换电池过程中的还电池过程：还结束
	STAT_EXCHANGE_BORROW_OPENING_D_LOCK("200", "门锁打开中"),//换电池过程中的借电池过程：开门锁中
	STAT_EXCHANGE_BORROW_OPEN_D_LOCK_FAIL("8200", "新电池弹出失败，即将退回旧电池"),//换电池过程中的借电池过程：开门锁中出错
	STAT_EXCHANGE_BORROW_OPENING_B_LOCK("201", "电池锁打开中"),//换电池过程中的借电池过程：开电池锁中
	STAT_EXCHANGE_BORROW_OPEN_B_LOCK_FAIL("8201", "新电池弹出失败，即将退回旧电池"),//换电池过程中的借电池过程：开电池锁中出错
	STAT_EXCHANGE_BORROW_WAITING_BATTERY_OUT("202", "请取出新电池"),//换电池过程中的借电池过程：等待取出电池
	STAT_EXCHANGE_BORROW_WAITING_CLOSE_DOOR("203", "请关闭仓门"),//换电池过程中的借电池过程：等待关门
	STAT_EXCHANGE_RETURN_OPENING_D_LOCK("300", "门锁打开中"),//换电池过程中的退电池过程：开门锁中
	STAT_EXCHANGE_RETURN_OPENING_B_LOCK("301", "电池锁打开中"),//换电池过程中的退电池过程：开电池锁中
	STAT_EXCHANGE_RETURN_WAITING_BATTERY_OUT("302", "请取出旧电池"),//换电池过程中的退电池过程：等待取出电池
	STAT_EXCHANGE_RETURN_WAITING_CLOSE_DOOR("303", "请关闭仓门"),//换电池过程中的退电池过程：等待关门

	SUCCESS_BORROW("1104", "租借成功"),//借成功
	SUCCESS_REMAND("2105", "归还成功"),//还成功
	SUCCESS_EXCHANGE("204", "换电成功"),//换成功

	FAILURE_REMAND_OPEN_D_LOCK("6100", "门锁打开失败，请联系管理员!"),//还电池过程：开门锁中出错
	FAILURE_REMAND_OPEN_B_LOCK("6101", "电池锁打开失败，请联系管理员!"),//还电池过程：开电池锁中出错
	FAILURE_REMAND_BATTERY_IN("6102", "未检测到电池，请重新操作!"),//还电池过程：没有插入电池
	FAILURE_REMAND_BATTERY_CHECK("6103", "电池认证失败，请取回电池，以免丢失!"),//还电池过程：识别电池出错
	RETURN_BATTERY_SUCCESS_NOT_CLOSE_DOOR("6104", "仓门没有关闭,归还成功"),//还电池过程：最后没有关门
	RROR_REMAND_NOT_BATTERY_LOCK("6105", "电池锁锁电池失败"),//还电池认证过程：电池锁锁电池失败
	RROR_REMAND_NOT_QSHD_BATTERY("6106", "柜子认证电池失败"),//还电池认证过程：柜子认证电池是否属于骑士换电电池认证失败
	RROR_REMAND_NO_BATTERY_BORROW("6107", "无电池可借"),//当柜子中无可借出电池的条件下，上报此结果,出现场景：换的还过程

	RETURN_BATTERY_FAIL_NOT_CLOSE_DOOR("6108", "仓门没有关闭,归还失败"),

	ERROR_REMAND_CHECK_BATTERY_LOCK_EXCEP("6200", "检测电池锁时通讯异常"),//还电池过程：电柜检测电池锁时通讯异常
	ERROR_REMAND_CHECK_DOOR_EXCEP("6201", "检测仓门是否打开时通讯异常"),//还电池过程：电柜检测仓门是否打开通讯异常
	ERROR_REMAND_CHECK_BATTERY_EXIST_EXCEP("6202", "检测电池是否插入时通讯异常"),//还电池过程：电柜检测电池是否插入时通讯异常
	ERROR_REMAND_CHECK_BATTERY_EXCEP("6203", "检测电池是否识别时通讯异常"),//还电池过程：电柜检测电池是否识别时通讯异常
	ERROR_REMAND_CHECK_CLOSE_BATTERY_EXCEP("6204", "检测仓门是否关闭时通讯异常"),//还电池过程：电柜检测仓门是否关闭时通讯异常
	ERROR_REMAND_CHECK_CLOSE_DOOR_EXCEP("6208", "仓门没有关闭,归还失败,can总线通讯异常"),//还仓门没有关闭,归还失败,can总线通讯异常

	FAILURE_BORROW_OPEN_D_LOCK("7100", "门锁打开失败，请联系管理员!"),//借电池过程：开门锁中出错
	FAILURE_BORROW_OPEN_B_LOCK("7101", "电池锁打开失败，请联系管理员!"),//借电池过程：开电池锁中出错
	FAILURE_BORROW_BATTERY_OUT("7102", "超时未取走电池，您的账户将被冻结!"),//借电池过程：没有取出电池

	FAILURE_EXCHANGE_REMAND_OPEN_D_LOCK("8100", "门锁打开失败，请联系管理员"),//换电池过程中的还电池过程：开门锁中出错
	FAILURE_EXCHANGE_REMAND_OPEN_B_LOCK("8101", "电池锁打开失败，请联系管理员"),//换电池过程中的还电池过程：开电池锁中出错
	FAILURE_EXCHANGE_REMAND_BATTERY_IN("8102", "超时未归还电池，请重新操作"),//换电池过程中的还电池过程：没有插入电池
	FAILURE_EXCHANGE_REMAND_BATTERY_CHECK("8103", "插入的电池无效，请取走电池"),//换电池过程中的还电池过程：识别电池出错
	FAILURE_EXCHANGE_BORROW_BATTERY_OUT("8202", "超时未取走新电池，您的账户将被冻结!"),//换电池过程中的借电池过程：没有取出电池
	FAILURE_EXCHANGE_RETURN_OPEN_D_LOCK("8300", "旧电池弹出失败，已结束订单"),//换电池过程中的退电池过程：开门锁中出错
	FAILURE_EXCHANGE_RETURN_OPEN_B_LOCK("8301", "旧电池弹出失败，已结束订单"),//换电池过程中的退电池过程：开电池锁中出错
	FAILURE_EXCHANGE_RETURN_BATTERY_OUT("8302", "超时未取走旧电池，您的账户将被冻结!"),//换电池过程中的退电池过程：没有取出电池
	FAILURE_EXCHANGE_RETURN_DONE("304", "退回成功"),//退成功

	ERROR_REMAND_NOT_CLOSE_DOOR("6104", "您没有关闭仓门，请注意！"),//还电池过程：最后没有关门
	ERROR_BORROW_NOT_CLOSE_DOOR("7103", "您没有关闭仓门，请注意！"),//借电池过程：最后没有关门
	ERROR_EXCHANGE_REMAND_NOT_CLOSE_DOOR("8104", "您没有关闭仓门，请注意！"),//换电池过程中的还电池过程：最后没有关门
	ERROR_EXCHANGE_BORROW_NOT_CLOSE_DOOR("8203", "您没有关闭仓门，请注意！"),//换电池过程中的借电池过程：最后没有关门
	ERROR_EXCHANGE_RETURN_NOT_CLOSE_DOOR("8303", "您没有关闭仓门，请注意！"),//换电池过程中的退电池过程：最后没有关门
	COMMAND_TIME_OUT("9001", "指令发送超时,请联系管理员"),//借的时候下发的指令的时间和到达柜子的时间超过5s 默认阀值异常，此时柜子不响应借指令，借订单自动结束
	SYS_USER_FINSH_ORDER("9002", "订单已被运营结束"),//运营人员结束订单
	NO_BATTERY_BORROW("9202", "无可借用的电池"),//无可借用的电池
	CABINET_BUSY("9203","柜子占用中，稍后再试"),
	NO_BATTERY_RETURN("9204","无空仓可以归还电池"),
	CABINET_OUTAGE("9205","柜子断电"),
	CABINET_DOOR_REPORT_BORROW_EXCEPTION("9206","单元仓上报无电池,无法判定用户是否取到电池!"),
	CABINET_DOOR_REPORT_RETURN_EXCEPTION("9207","单元仓上报有电池,无法判定用户是否取到电池!"),

	CABINET_WAIT_DOOR_TIME_OUT_BATTERY_LOCKED_DOOR_OPENED("9208","等待仓门超时,电池已锁,仓门未关"),
	CABINET_WAIT_DOOR_TIME_OUT_BATTERY_LOCKED_DOOR_CLOSED("9209","等待仓门超时,电池已锁,仓门已开"),
	CABINET_WAIT_DOOR_TIME_OUT_BATTERY_UNLOCKED_DOOR_OPENED("9210","等待仓门超时,电池未锁,仓门未关"),
	CABINET_WAIT_DOOR_TIME_OUT_BATTERY_UNLOCKED_DOOR_CLOSED("9211","等待仓门超时,电池未锁,仓门已开"),
	TIMEOUT("99999", "获取设备状态超时"),
	;

	public static BoliweiCtrlStateType getByType(String type) {
		for (BoliweiCtrlStateType status : values()) {
			if (status.getType().equals(type)) return status;
		}
		return null;
	}

	private String type;
	private String msg;

	BoliweiCtrlStateType(String type, String msg) {
		this.type = type;
		this.msg = msg;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getMsg() {
		return msg;
	}

	public void setMsg(String msg) {
		this.msg = msg;
	}
}
