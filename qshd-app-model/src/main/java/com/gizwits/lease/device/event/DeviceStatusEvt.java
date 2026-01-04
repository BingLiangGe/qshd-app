package com.gizwits.lease.device.event;

import org.apache.commons.lang3.builder.ReflectionToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import lombok.Data;

@Data
public class DeviceStatusEvt implements java.io.Serializable {
	private static final long serialVersionUID = 1L;
	private String sno;
	private EventDeviceStatusTypeEnum type; 
	private DeviceStatusEnum status; 
	private String remark;
	
	public DeviceStatusEvt(String sno, EventDeviceStatusTypeEnum type, DeviceStatusEnum status, String remark) {
		this.sno = sno;
		this.type = type;
		this.status = status;
		this.remark = remark;
	}
	
	@Override
	public String toString() {
		return ReflectionToStringBuilder.toString( this , ToStringStyle.MULTI_LINE_STYLE);
	}		
}
