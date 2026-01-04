package com.gizwits.lease.device.service.impl;


import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
//import com.gizwits.lease.device.dto.page.DeviceBarcodeFeedbackPageDto;
import com.gizwits.lease.device.dao.DeviceBarcodeFeedbackMapper;
import com.gizwits.lease.device.dto.DeviceBarcodeFeedbackDto;
import com.gizwits.lease.device.dto.DeviceBarcodeFeedbackReportDto;
import com.gizwits.lease.device.service.IDeviceBarcodeFeedbackService;
import com.gizwits.lease.device.vo.DeviceBarcodeFeedbackReportVo;
import com.gizwits.lease.device.vo.DeviceBarcodeFeedbackVo;

/**
 * 条形码反馈管理
 * 
 * @author chendegui
 *
 */
@Service
public class DeviceBarcodeFeedbackServiceImpl extends ServiceImpl<DeviceBarcodeFeedbackMapper, DeviceBarcodeFeedbackDto>  implements IDeviceBarcodeFeedbackService{
	@Autowired
	DeviceBarcodeFeedbackMapper mapper;

	private Logger logger = LoggerFactory.getLogger(this.getClass());

	@Override
	public Integer insertDto(DeviceBarcodeFeedbackDto dto) {
		mapper.insertDeviceBarcodeFeedback(dto);
		return dto.getId();
	}

	@Override
	public DeviceBarcodeFeedbackDto read(Integer icId) {
		return mapper.selectDeviceBarcodeFeedbackById(icId);
	}

	@Override
	public int update(DeviceBarcodeFeedbackDto vo) {
		return mapper.updateDeviceBarcodeFeedback(vo);
	}

	@Override
	public int delete(String ids) {
		List<Integer> list = idToList(ids);
		if (list.isEmpty()) {
			return 0;
		}
		return mapper.deleteDeviceBarcodeFeedbackByIdList(list);
	}

	//为了支持多个逗号分隔的ID操作
	private List<Integer> idToList(String ids) {
		List<Integer> list = new ArrayList<Integer>();
		if (StringUtils.isEmpty(ids)) {
			return list;
		}
		ids = ids.replace("，", ",");
		String[] split = ids.split(",");
		for (int i = 0; i < split.length; i++) {
			String id = split[i];
			try {
				//list.add(id);
				list.add(Integer.valueOf(id));
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		return list;
	}

	@Override
	public List<DeviceBarcodeFeedbackDto> readDeviceBarcodeFeedbackDtoListByParams(Map<String, Object> params) {
		return mapper.selectDeviceBarcodeFeedbackListByParams(params);
	}

	@Override
	public Page<DeviceBarcodeFeedbackVo> getPageByParams(Map<String, Object> params) {
		Integer pageNum = (null == params.get("pageNum")) ? 1 : (Integer) params.get("pageNum");
		Integer pageSize = (null == params.get("pageSize")) ? 10 : (Integer) params.get("pageSize");
		Page<DeviceBarcodeFeedbackVo> page = new Page<DeviceBarcodeFeedbackVo>(pageNum, pageSize);
		Wrapper<DeviceBarcodeFeedbackDto> wrapper = new EntityWrapper<DeviceBarcodeFeedbackDto>();
		//wrapper.eq(column, value); //todo... 查询条件
		List<DeviceBarcodeFeedbackDto> list = mapper.selectPage(page, wrapper);
		page.setRecords(toVo(list));
		return page;
	}

	@Override
	public DeviceBarcodeFeedbackVo toVo(DeviceBarcodeFeedbackDto source) {
		DeviceBarcodeFeedbackVo target = new DeviceBarcodeFeedbackVo();
		if (null == source) {
			return target;
		}
		BeanUtils.copyProperties(source, target);
		//todo...特殊字段
		return target;
	}
	
	@Override
	public List<DeviceBarcodeFeedbackVo> toVo(List<DeviceBarcodeFeedbackDto> sources) {
		List<DeviceBarcodeFeedbackVo> targets = new ArrayList<DeviceBarcodeFeedbackVo>();
		for (DeviceBarcodeFeedbackDto s : sources) {
			targets.add(toVo(s));
		}
		return targets;
	}

	@Override
	public List<DeviceBarcodeFeedbackReportVo> getFeedbackBatteryList(Map<String, Object> params) {
		List<DeviceBarcodeFeedbackReportDto> list = mapper.selectDeviceBarcodeFeedbackReportListByParams(params);
		List<DeviceBarcodeFeedbackReportVo> result = new ArrayList<DeviceBarcodeFeedbackReportVo>();
		for(DeviceBarcodeFeedbackReportDto d : list){
			result.add(toVo(d));
		}
		return result;
	}

	public DeviceBarcodeFeedbackReportVo toVo(DeviceBarcodeFeedbackReportDto source) {
		DeviceBarcodeFeedbackReportVo target = new DeviceBarcodeFeedbackReportVo();
		if (null != source) {
			BeanUtils.copyProperties(source, target);
			//todo...特殊字段
			String workStatus = getWorkStatus(source);
			target.setWorkStatus(workStatus);
			
			String onlineStatus = getOnlineStatus(source);
			target.setOnlineStatus(onlineStatus);
				
			String status = getStatus(source);
			System.out.println(source);
			target.setStatus(status);
		}
		return target;
	}

	private String getStatus(DeviceBarcodeFeedbackReportDto source) {
		// 设备状态,0:入库 1:出库 2:服务中 3:暂停服务 4:已返厂 5:已报废 6:待入库(信息不完整)
		String status = "未知";
		Integer s = source.getStatus();
		if(null == s){
			return status;
		}
		if(1 == s){ return "在线"; }
		if(2 == s){ return "离线"; }
		if(3 == s){ return "使用中"; }
		if(4 == s){ return "空闲"; }
		if(5 == s){ return "禁用"; }
		if(6 == s){ return "故障"; }
		return status;
	}

	
	private String getOnlineStatus(DeviceBarcodeFeedbackReportDto source) {
		// 在线状态，1在线，2离线")
		String onlineStatus = "未知";
		Integer s = source.getOnlineStatus();
		if(null == s){
			return onlineStatus;
		}
		if(1 == s){ return "在线"; }
		if(2 == s){ return "离线"; }
		return onlineStatus;
	}

	private String getWorkStatus(DeviceBarcodeFeedbackReportDto source) {
		// 设备工作状态：1在线，2离线,3:使用中,4:空闲 5:禁用 6:故障 7待机，8正常，9报警")
		String workStatus = "未知";
		Integer s = source.getWorkStatus();
		if(null == s){
			return workStatus;
		}
		if(1 == s){ return "在线"; }
		if(2 == s){ return "离线"; }
		if(3 == s){ return "使用中"; }
		if(4 == s){ return "空闲"; }
		if(5 == s){ return "禁用"; }
		if(6 == s){ return "故障"; }
		if(7 == s){ return "待机"; }
		if(8 == s){ return "正常"; }
		if(9 == s){ return "报警"; }
		return workStatus;
	}
	
}