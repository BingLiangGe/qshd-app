package com.gizwits.lease.device.event;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class DeviceStatus {
	//仓库
	public static final List<Integer> warehouse = Arrays.asList(
			DeviceStatusEnum.INPUT.code(), 
			DeviceStatusEnum.OUTPUT.code());
	//激活
	public static final List<Integer> activations = Arrays.asList(
			DeviceStatusEnum.ORDER_ACTIVATION.code(),
			DeviceStatusEnum.CONTAINER_ACTIVATION.code());
	//订单
	public static final List<Integer> orders = Arrays.asList(
			DeviceStatusEnum.BE_READY.code()
			,DeviceStatusEnum.ORDER_ABNORMAL.code()
			,DeviceStatusEnum.ORDER_EXPIRE.code()
			,DeviceStatusEnum.ORDER_CREATE.code()
			,DeviceStatusEnum.ORDER_USING.code()
			,DeviceStatusEnum.ORDER_PAUSE.code()
			,DeviceStatusEnum.ORDER_FINISH.code());
	//支付
	public static final List<Integer> pays = Arrays.asList(
			DeviceStatusEnum.PAY_ING.code()
			,DeviceStatusEnum.PAY_FINISH.code()
			,DeviceStatusEnum.PAY_FAIL.code());
	//退款
	public static final List<Integer> refunds = Arrays.asList(
			DeviceStatusEnum.REFUND_ING.code()
			,DeviceStatusEnum.REFUND_FINISH.code()
			,DeviceStatusEnum.REFUND_FAIL.code());
	
	public static List<Integer> getStatusList(){
		List<Integer> status = new ArrayList<Integer>();
		status.addAll(warehouse);
		status.addAll(activations);
		status.addAll(orders);
		status.addAll(pays);
		status.addAll(refunds);
		return status;
	}
}
