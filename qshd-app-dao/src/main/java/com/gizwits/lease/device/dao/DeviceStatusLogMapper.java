package com.gizwits.lease.device.dao;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.baomidou.mybatisplus.mapper.BaseMapper;

import com.gizwits.lease.device.dto.DeviceStatusLogDto;


public interface DeviceStatusLogMapper extends BaseMapper<DeviceStatusLogDto> {
	public DeviceStatusLogDto selectDeviceStatusLogById(Integer id);

	public int insertDeviceStatusLog(DeviceStatusLogDto deviceStatusLogDto);

	public int updateDeviceStatusLog(DeviceStatusLogDto deviceStatusLogDto);

	public List<DeviceStatusLogDto> selectDeviceStatusLog(DeviceStatusLogDto deviceStatusLogDto);

	public int deleteDeviceStatusLogByIdList(List<Integer> list);

	public int updateDeviceStatusLogStateByIdList(Map<String, Object> params);

	public List<DeviceStatusLogDto> selectDeviceStatusLogListByParams(Map<String, Object> params);

	public DeviceStatusLogDto selectLastStatu(String sno);

	public DeviceStatusLogDto getTodayDeviceStatusOneByParmas(Map<String, Object> params);
	
	public List<DeviceStatusLogDto> selectLastStatusLogList(List<Integer> list);
	
}