package com.gizwits.lease.device.event;

import org.springframework.context.ApplicationEvent;

public class EventDeviceStatusChange extends ApplicationEvent{
	public EventDeviceStatusChange(DeviceStatusEvt source) {
		super(source);
	}
	private static final long serialVersionUID = 5716466074926687888L;

}
