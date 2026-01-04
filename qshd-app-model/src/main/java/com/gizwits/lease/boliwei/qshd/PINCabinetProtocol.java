package com.gizwits.lease.boliwei.qshd;

import lombok.Data;

import java.io.Serializable;
@Data
public class PINCabinetProtocol implements Serializable {

	//操作码。“ctrl”、“state”、“qrcode”
	private String op;
	//协议版本号。1.00
	private String ver;
	//pin码
	private Integer pinkey;
	//参数。该字段内包含与操作相关的参数，不同项目可能包含的参数也不同。
	private Object param;
	//TODO 下发密码专用
	private Object crypt_conent;
	//订单号+操作序号，防止重复操作
	private String ctrl_number;
	//中断通知序号，防止重复上报
	private String index;
	//Unix时间戳。字符串格式，1510030614
	private String ts;
    //mac地址
	private String mac;
    public PINCabinetProtocol() {
    }

    public PINCabinetProtocol(String op) {
        this.op = op;
    }
}
