package com.gizwits.lease.boliwei;

import lombok.Data;

@Data
public class BoliweiCabinetProtocol {

	//设置密码
	public static final String OP_SET_PASSWD_A = "set_passwd_a";
	public static final String OP_SET_PASSWD_R = "set_passwd_r";
	//响应柜子上报密码
	public static final String OP_CUR_PASSWD_A="cur_passwd_a";
	public static final String OP_CUR_PASSWD_R="cur_passwd_r";
    //重启上报
    public static final String OP_SET_REBOOT_A = "set_reboot_a";
    public static final String OP_SET_REBOOT_R = "set_reboot_r";

	public static final String OP_QRCODE_A = "qrcode_a";
	public static final String OP_QRCODE_R = "qrcode_r";
	public static final String OP_HEART_A = "heart_a";
	public static final String OP_HEART_R = "heart_r";
	public static final String OP_CTRL_A = "ctrl_a";
	public static final String OP_CTRL_R = "ctrl_r";
	public static final String OP_CTRL_STATE_A = "ctrl_state_a";
	public static final String OP_CTRL_STATE_R = "ctrl_state_r";
	public static final String OP_CTRL_STATE_F = "ctrl_state_f";
	public static final String OP_INT_REMAND_A = "int_remand_a";
	public static final String OP_INT_REMAND_R = "int_remand_r";
	public static final String OP_STATE_A = "state_a";
	public static final String OP_STATE_R = "state_r";

	//仓门开启和禁用设置  包括 仓门控制断电通电等
	public static final String OP_CONFIG_A = "config_a";
	public static final String OP_CONFIG_R = "config_r";

	/**
	 * 20181115 新的借还指令
	 */
	public static final String OP_CTRL_BR_A ="ctrl_br_a";
	public static final String OP_CTRL_BR_R ="ctrl_br_r";

	/**
	 * 20181115 柜子上报用户借还电的结果
	 */
	public  static final String OP_CTRL_RPN_A = "ctrl_rpn_a";
	public  static final String OP_CTRL_RPN_R = "ctrl_rpn_r";

	public  static final String OP_CTRL_RROCESS_A = "ctrl_process_a";


	/**
	 * 20190408 的柜子上报流量卡iccid的信息
	 */
	public  static final String OP_SIM_PARAM_A = "sim_param_a";//服务器-->设备
	public  static final String OP_SIM_PARAM_R = "sim_param_r";//设备-->服务器


	//操作码。“ctrl”、“state”、“qrcode”
	private String op;
	//协议版本号。1.00
	private String ver = "1.3";
	//参数。该字段内包含与操作相关的参数，不同项目可能包含的参数也不同。
	private Object param;
    //pin码
    private Integer pinkey;
	//TODO 下发密码专用
	private Object crypt_conent;
	//订单号+操作序号，防止重复操作
	private String ctrl_number;
	//中断通知序号，防止重复上报
	private String index;
	//Unix时间戳。字符串格式，1510030614
	private String ts;

	public BoliweiCabinetProtocol() {
	}

	public BoliweiCabinetProtocol(String op) {
		this.op = op;
	}
}
