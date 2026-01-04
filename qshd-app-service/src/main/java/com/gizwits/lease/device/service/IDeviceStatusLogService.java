package com.gizwits.lease.device.service;

import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
//import com.gizwits.lease.device.dto.page.DeviceStatusLogPageDto;
import com.gizwits.lease.device.dto.DeviceStatusLogDto;
import com.gizwits.lease.device.vo.DeviceStatusLogVo;

/**
 * 设备状态日志接口
 * 
 * @author chendegui
 *
 */
public interface IDeviceStatusLogService extends IService<DeviceStatusLogDto> {
	public Integer insertDto(DeviceStatusLogDto dto) ;
	
	public DeviceStatusLogDto read(Integer id) ;
	
	public int update(DeviceStatusLogDto dto) ;
	
	public int delete(String ids) ;
	
	public List<DeviceStatusLogDto> readDeviceStatusLogDtoListByParams(Map<String, Object> params) ;
	
	public Page<DeviceStatusLogVo> getPageByParams(Map<String, Object> params);

	public DeviceStatusLogVo toVo(DeviceStatusLogDto source);

	public List<DeviceStatusLogVo> toVo(List<DeviceStatusLogDto> sources);

	public List<DeviceStatusLogVo> selectLastStatusLogList();
	
	
}