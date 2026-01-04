package com.gizwits.lease.device.event;

import com.gizwits.boot.exceptions.SystemException;

public enum DeviceStatusEnum {
	//设备状态
	INIT(0, "初始化"),
	PURCHASE(1, "采购"),
	INPUT(2, "入库"),
	OUTPUT(3, "出库"),
	RETURN_GOODS(4, "退货"),
	ORDER_ACTIVATION(5, "订单激活"),
	CONTAINER_ACTIVATION(6, "货柜激活"),
	BE_READY(7, "闲置/服务中"),
	
	//订单状态
	ORDER_ABNORMAL(10,"异常"),
	ORDER_EXPIRE(11, "过期"),
	ORDER_CREATE(12, "租借/创建订单"),
	ORDER_USING(13, "使用中"),
	ORDER_PAUSE(14, "暂停服务"),
	ORDER_FINISH(15, "归还/订单完成"),
	
	//支付
	PAY_ING(20, "支付中"),
	PAY_FINISH(21, "支付完成"),
	PAY_FAIL(22, "支付失败"),
	//退款
	REFUND_ING(30, "退款中"),
	REFUND_FINISH(31, "退款完成"),
	REFUND_FAIL(32, "退款完成"),
	
	//异常状态
	FAULT(41, "故障"),
	RECOVERY(42, "回收"),
	REPAIR(43, "维修"),
	SCRAP(44, "报废"), 
	OFFLINE(45,"设备在线"), 
	ONLINE(46,"设备离线");
 
    private Integer code;
    private String msg;
    DeviceStatusEnum(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }
    public Integer code() {
        return code;
    }
    public String msg() {
        return msg;
    }
    public static DeviceStatusEnum getCodeEnum(Integer sourceCode) throws SystemException {
    	DeviceStatusEnum result = null;
        if (null == sourceCode)
            throw new SystemException("1000", "参数sourceCode不能为NULL!");
        for (DeviceStatusEnum enumObj : DeviceStatusEnum.values()) {
            if (enumObj.code().equals(sourceCode))
                result = enumObj;
        }
        if (null == result) {
            throw new SystemException("1000", "无法匹配到合法的枚举值!");
        }
        return result;
    }
}
