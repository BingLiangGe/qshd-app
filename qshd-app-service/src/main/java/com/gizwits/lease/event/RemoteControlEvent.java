package com.gizwits.lease.event;

import com.gizwits.lease.device.entity.Device;
import lombok.Data;
import org.springframework.context.ApplicationEvent;

@Data
public class RemoteControlEvent extends ApplicationEvent {

	private Device device;
	private String raw;

	public RemoteControlEvent(Object source) {
		super(source);
	}
}
