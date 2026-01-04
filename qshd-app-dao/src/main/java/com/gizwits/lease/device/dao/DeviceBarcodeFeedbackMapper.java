package com.gizwits.lease.device.dao;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.lease.device.dto.DeviceBarcodeFeedbackDto;
import com.gizwits.lease.device.dto.DeviceBarcodeFeedbackReportDto;

@Repository
public interface DeviceBarcodeFeedbackMapper extends BaseMapper<DeviceBarcodeFeedbackDto> {
	public DeviceBarcodeFeedbackDto selectDeviceBarcodeFeedbackById(Integer id);

	public int insertDeviceBarcodeFeedback(DeviceBarcodeFeedbackDto deviceBarcodeFeedbackDto);

	public int updateDeviceBarcodeFeedback(DeviceBarcodeFeedbackDto deviceBarcodeFeedbackDto);

	public List<DeviceBarcodeFeedbackDto> selectDeviceBarcodeFeedback(DeviceBarcodeFeedbackDto deviceBarcodeFeedbackDto);

	public int deleteDeviceBarcodeFeedbackByIdList(List<Integer> list);

	public int updateDeviceBarcodeFeedbackStateByIdList(Map<String, Object> params);

	public List<DeviceBarcodeFeedbackDto> selectDeviceBarcodeFeedbackListByParams(Map<String, Object> params);

	public List<DeviceBarcodeFeedbackReportDto> selectDeviceBarcodeFeedbackReportListByParams(Map<String, Object> params);
	
	
	
}