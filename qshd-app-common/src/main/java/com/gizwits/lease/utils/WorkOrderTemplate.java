package com.gizwits.lease.utils;

import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceAlarm;
import com.gizwits.lease.enums.OrderAbnormalReason;
import com.gizwits.lease.enums.WorkOrderType;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.work.entity.WorkOrder;

import java.util.List;
import java.util.Map;

public class WorkOrderTemplate {

	public static String generateDefaultDesc(WorkOrder workOrder){
		return "您收到了一张" + WorkOrderType.get(workOrder.getType()).getName() + "工单，工单号为"+workOrder.getId()+"，请及时处理";
	}

	public static String generateAppReportDesc(String userName, String deviceName, String fault){
		return String.format("用户[%s]上报了维护工单，设备[%s]发生了故障[%s]，请及时处理。", userName, deviceName, fault);
	}

	public static String generateTransformDesc(Map<Device, List<DeviceAlarm>> deviceAlarmMap){
		StringBuilder sb = new StringBuilder();
		for (Device device:deviceAlarmMap.keySet()) {
			sb.append(String.format("设备[%s]发生了以下故障：", device.getName()));
			List<DeviceAlarm> deviceAlarmList = deviceAlarmMap.get(device);
			deviceAlarmList.forEach(deviceAlarm -> {
				sb.append(deviceAlarm.getName());
				sb.append('、');
			});
			sb.deleteCharAt(sb.lastIndexOf("、"));
			sb.append('\n');
		}
		return sb.toString();
	}

	public static String generateAbnormalOrderDesc(OrderBase orderBase){
		return String.format("订单[%s]发送了异常[%s]，导致锁定了设备[%s]，不能继续运营，请及时排查问题，然后到设备列表解锁设备。",
				orderBase.getOrderNo(), OrderAbnormalReason.get(orderBase.getAbnormalReason()).getDescription(), orderBase.getSno());
	}

}
