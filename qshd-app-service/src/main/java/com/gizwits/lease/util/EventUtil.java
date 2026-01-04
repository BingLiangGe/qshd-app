package com.gizwits.lease.util;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.event.DeviceStatusEnum;
import com.gizwits.lease.device.event.DeviceStatusEvt;
import com.gizwits.lease.device.event.EventDeviceStatusChange;
import com.gizwits.lease.device.event.EventDeviceStatusTypeEnum;
import com.gizwits.lease.order.entity.OrderBase;

@Component
public class EventUtil implements ApplicationContextAware {
	private static ApplicationContext context;

	public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
		context = applicationContext;
	}

	public static ApplicationContext getApplicationContext() {
		return context;
	}

	//	public void publish(String sno, EventDeviceStatusTypeEnum type, DeviceStatusEnum status, String remark) {
	//		context.publishEvent(new EventDeviceStatusChange(new DeviceStatusEvt(sno, type, status, remark)));
	//    }

	public void publish(Device device, EventDeviceStatusTypeEnum type, String remark) {
		DeviceStatusEnum status = getDeviceStatus(device);
		context.publishEvent(new EventDeviceStatusChange(new DeviceStatusEvt(device.getSno(), type, status, remark)));
	}

	public void publish(OrderBase order, EventDeviceStatusTypeEnum type, String remark) {
		DeviceStatusEnum status = getOrderStatus(order);
		context.publishEvent(new EventDeviceStatusChange(new DeviceStatusEvt(order.getSno(), type, status, remark)));
	}
	//兼容上面的调用
	public void publish(OrderBase orderBase, Integer orderStatus, EventDeviceStatusTypeEnum type, String remark) {
		OrderBase payingOrder = new OrderBase();
        BeanUtils.copyProperties(orderBase, payingOrder);
        payingOrder.setOrderStatus(orderStatus);
        publish(payingOrder, type, remark);		
	}
	
	private DeviceStatusEnum getOrderStatus(OrderBase order) {
		// 订单状态,-1:过期 0:创建 1:支付中 2:支付完成 3:支付失败 4:使用中 5:订单完成 6:退款中 7:已退款 8:退款失败
		int status;
		try {
			status = order.getOrderStatus().intValue();
		} catch (Exception e) {
			e.printStackTrace();
			return DeviceStatusEnum.ORDER_CREATE;
		}
		if (OrderStatus.ABNORMAL.getCode().intValue() == status) {
			return DeviceStatusEnum.ORDER_ABNORMAL;
		}
		if (OrderStatus.EXPIRE.getCode().intValue() == status) {
			return DeviceStatusEnum.ORDER_EXPIRE;
		}
		if (OrderStatus.INIT.getCode().intValue() == status) {
			return DeviceStatusEnum.ORDER_CREATE;
		}
		if (OrderStatus.PAYING.getCode().intValue() == status) {
			return DeviceStatusEnum.PAY_ING;
		}
		if (OrderStatus.PAYED.getCode().intValue() == status) {
			return DeviceStatusEnum.PAY_FINISH;
		}
		if (OrderStatus.FAIL.getCode().intValue() == status) {
			return DeviceStatusEnum.PAY_FAIL;
		}
		if (OrderStatus.USING.getCode().intValue() == status) {
			return DeviceStatusEnum.ORDER_USING;
		}
		if (OrderStatus.FINISH.getCode().intValue() == status) {
			return DeviceStatusEnum.ORDER_FINISH;
		}
		if (OrderStatus.REFUNDING.getCode().intValue() == status) {
			return DeviceStatusEnum.REFUND_ING;
		}
		if (OrderStatus.REFUNDED.getCode().intValue() == status) {
			return DeviceStatusEnum.REFUND_FINISH;
		}
		if (OrderStatus.REFUND_FAIL.getCode().intValue() == status) {
			return DeviceStatusEnum.REFUND_FAIL;
		}
		return DeviceStatusEnum.ORDER_CREATE; //默认是创建状态
	}

	/**
	 * 获取设备的状态
	 * 
	 * @param device
	 * @return
	 */
	private DeviceStatusEnum getDeviceStatus(Device device) {
		// workStatus 设备工作状态,0:离线,1:空闲 2:使用中 3:故障中 4:禁用
		// status 设备状态,0:入库 1:出库 2:服务中 3:暂停服务 4:已返厂 5:已报废
		int status;
		try {
			status = device.getStatus().intValue();
		} catch (Exception e) {
			e.printStackTrace();
			return DeviceStatusEnum.INIT;
		}
		if (0 == status) {
			return DeviceStatusEnum.INPUT;
		}
		if (1 == status) {
			return DeviceStatusEnum.OUTPUT;
		}
		if (2 == status) {
			return DeviceStatusEnum.BE_READY; // 闲置/服务中
		}
		if (3 == status) {
			return DeviceStatusEnum.ORDER_PAUSE;
		}
		if (4 == status) {
			return DeviceStatusEnum.FAULT;
		}
		if (5 == status) {
			return DeviceStatusEnum.SCRAP;
		}
		return DeviceStatusEnum.INIT;
	}

}