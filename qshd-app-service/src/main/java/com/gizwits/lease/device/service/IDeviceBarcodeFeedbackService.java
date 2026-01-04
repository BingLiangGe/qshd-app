package com.gizwits.lease.device.service;

import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
//import com.gizwits.lease.device.dto.page.DeviceBarcodeFeedbackPageDto;
import com.gizwits.lease.device.dto.DeviceBarcodeFeedbackDto;
import com.gizwits.lease.device.vo.DeviceBarcodeFeedbackReportVo;
import com.gizwits.lease.device.vo.DeviceBarcodeFeedbackVo;

/**
 * 条形码反馈接口
 * 
 * @author chendegui
 *
 */
public interface IDeviceBarcodeFeedbackService extends IService<DeviceBarcodeFeedbackDto> {
	public Integer insertDto(DeviceBarcodeFeedbackDto dto) ;
	
	public DeviceBarcodeFeedbackDto read(Integer id) ;
	
	public int update(DeviceBarcodeFeedbackDto dto) ;
	
	public int delete(String ids) ;
	
	public List<DeviceBarcodeFeedbackDto> readDeviceBarcodeFeedbackDtoListByParams(Map<String, Object> params) ;
	
	public Page<DeviceBarcodeFeedbackVo> getPageByParams(Map<String, Object> params);

	public DeviceBarcodeFeedbackVo toVo(DeviceBarcodeFeedbackDto source);

	public List<DeviceBarcodeFeedbackVo> toVo(List<DeviceBarcodeFeedbackDto> sources);

	public List<DeviceBarcodeFeedbackReportVo> getFeedbackBatteryList(Map<String, Object> params);
	
	
}