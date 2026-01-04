package com.gizwits.lease.device.dto.page;

import java.util.List;
import java.io.Serializable;
import org.apache.commons.lang3.builder.ReflectionToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import com.gizwits.lease.device.dto.DeviceStatusLogDto;

/** 设备状态日志分页 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DeviceStatusLogPageDto implements Serializable {
	private static final long serialVersionUID = 1L;
	/** 设备状态日志列表 */
	private List<DeviceStatusLogDto> list;
	
	/** 页码，从1开始 */
	private int pageNum; 
	
	/** 页面大小 */
	private int pageSize; 
	
	/** 起始行 */
	private int startRow;  
	
	/** 末行 */
	private int endRow; 
	
	/** 总数 */
	private long total;

	/** 总页数 */
	private int pages; 

	@Override
	public String toString() {
		return ReflectionToStringBuilder.toString( this , ToStringStyle.MULTI_LINE_STYLE);
	}	
}