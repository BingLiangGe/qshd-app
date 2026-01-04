package com.gizwits.lease.device.service.impl;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.device.dao.DeviceDao;
import com.gizwits.lease.device.dao.DeviceExtBatteryDao;
import com.gizwits.lease.device.dao.DeviceStatusLogMapper;
import com.gizwits.lease.device.dto.DeviceStatusLogDto;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceExtBattery;
import com.gizwits.lease.device.event.DeviceStatus;
import com.gizwits.lease.device.event.DeviceStatusEnum;
import com.gizwits.lease.device.event.DeviceStatusEvt;
import com.gizwits.lease.device.event.EventDeviceStatusChange;
import com.gizwits.lease.device.event.EventDeviceStatusTypeEnum;
import com.gizwits.lease.device.service.IDeviceStatusLogService;
import com.gizwits.lease.device.vo.DeviceStatusLogVo;

/**
 * 设备状态日志管理
 * 
 * @author chendegui
 *
 */
@Service
public class DeviceStatusLogServiceImpl extends ServiceImpl<DeviceStatusLogMapper, DeviceStatusLogDto> implements IDeviceStatusLogService, ApplicationListener<EventDeviceStatusChange> {
	@Autowired
	DeviceStatusLogMapper mapper;

	@Autowired
	DeviceDao deviceDao;

	@Autowired
	DeviceExtBatteryDao deviceExtBatteryDao;

	private Logger logger = LoggerFactory.getLogger(this.getClass());

	@Override
	public Integer insertDto(DeviceStatusLogDto dto) {
		mapper.insertDeviceStatusLog(dto);
		return dto.getLogId();
	}

	@Override
	public DeviceStatusLogDto read(Integer icId) {
		return mapper.selectDeviceStatusLogById(icId);
	}

	@Override
	public int update(DeviceStatusLogDto vo) {
		return mapper.updateDeviceStatusLog(vo);
	}

	@Override
	public int delete(String ids) {
		List<Integer> list = idToList(ids);
		if (list.isEmpty()) {
			return 0;
		}
		return mapper.deleteDeviceStatusLogByIdList(list);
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
	public List<DeviceStatusLogDto> readDeviceStatusLogDtoListByParams(Map<String, Object> params) {
		return mapper.selectDeviceStatusLogListByParams(params);
	}

	@Override
	public Page<DeviceStatusLogVo> getPageByParams(Map<String, Object> params) {
		Integer pageNum = (null == params.get("pageNum")) ? 1 : (Integer) params.get("pageNum");
		Integer pageSize = (null == params.get("pageSize")) ? 10 : (Integer) params.get("pageSize");
		Page<DeviceStatusLogVo> page = new Page<DeviceStatusLogVo>(pageNum, pageSize);
		Wrapper<DeviceStatusLogDto> wrapper = new EntityWrapper<DeviceStatusLogDto>();
		//wrapper.eq(column, value); //todo... 查询条件
		List<DeviceStatusLogDto> list = mapper.selectPage(page, wrapper);
		page.setRecords(toVo(list));
		return page;
	}

	@Override
	public DeviceStatusLogVo toVo(DeviceStatusLogDto source) {
		DeviceStatusLogVo target = new DeviceStatusLogVo();
		if (null == source) {
			return target;
		}
		BeanUtils.copyProperties(source, target);
		//todo...特殊字段
		return target;
	}

	@Override
	public List<DeviceStatusLogVo> toVo(List<DeviceStatusLogDto> sources) {
		List<DeviceStatusLogVo> targets = new ArrayList<DeviceStatusLogVo>();
		for (DeviceStatusLogDto s : sources) {
			targets.add(toVo(s));
		}
		return targets;
	}

	/**
	 * 处理设备的状态改变
	 */
	@Override
	public void onApplicationEvent(EventDeviceStatusChange event) {
		Object source = event.getSource();
		logger.warn("Parameters accepted : {}", event.getSource());
		if (!(source instanceof DeviceStatusEvt)) {
			logger.warn("Parameter type cannot be processed : {}", event.getSource());
			return;
		}
		DeviceStatusEvt sc = (DeviceStatusEvt) source;
		String sno = sc.getSno();
		if (StringUtils.isEmpty(sno)) {
			logger.warn("Parameter can not be empty : sno={}", sno);
			return;
		}
		int statusOld = getLastStatusNew(sc);
		int statusNew = sc.getStatus().code();
		//判断状态是否记录过
		if(sc.getType() == EventDeviceStatusTypeEnum.MACHINE_REPORT){
			//相同的状态跳过
			logger.warn("statusOld={}, statusNew={}", statusOld, statusNew);
			if (statusNew == statusOld) {
				logger.warn("Last state is the same, skip. sno={}, state={}", sno, sc.getStatus().msg());
				return;
			}			
			//同一天存在这个状态的也跳过
			Map<String, Object> params = new HashMap<String, Object>();
			params.put("sno", sno);
			params.put("statusNew", statusNew);			
			DeviceStatusLogDto _log = mapper.getTodayDeviceStatusOneByParmas(params);
			if(null != _log){
				logger.warn("Today's state has been recorded. sno={}, state={}", sno, sc.getStatus().msg());
				return;
			}
		}
		if(sc.getType() == EventDeviceStatusTypeEnum.USER_OPERATION){
			
		}
		Device device = deviceDao.selectBySnoAndIncludeDelete(sno);
		if (null == device) {
			logger.warn("Query object is not found by : sno={}", sno);
			return;
		}
		new Thread(new Runnable() {			
			@Override
			public void run() {
				try {
					insertDeviceStatusLog(sc, sno, statusOld, statusNew, device);
				} catch (Exception e) {
					logger.warn("insertDeviceStatusLog :{}" ,e);
					e.printStackTrace();
				}
			}
		}).run();
	}

	private void insertDeviceStatusLog(DeviceStatusEvt sc, String sno, int statusOld, int statusNew, Device device) {
		DeviceStatusLogDto d = new DeviceStatusLogDto();
		d.setLogId(0);
		String barCode = getBarCode(device);
		d.setBarCode(barCode);
		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		d.setCreateTime(format.format(new Date()));
		d.setMac(device.getMac());
		d.setProductId(device.getProductId());
		d.setRemark(sc.getRemark());
		d.setSno(sno);
		d.setStatusNew(statusNew);
		d.setStatusOld(statusOld);
		d.setStatusType(sc.getType().code());
		mapper.insertDeviceStatusLog(d);
	}

	private String getBarCode(Device device) {
		DeviceExtBattery battery = deviceExtBatteryDao.selectById(device.getSno());
		if (null == battery) {
			return null;
		}
		return battery.getBarCode();
	}

	private int getLastStatusNew(DeviceStatusEvt sc) {
		DeviceStatusLogDto dto = mapper.selectLastStatu(sc.getSno());
		if (null == dto) {
			return -1;
		}
		return dto.getStatusNew().intValue();
	}
	
	@Override
	public List<DeviceStatusLogVo> selectLastStatusLogList() {
		List<Integer> status = DeviceStatus.getStatusList();
		List<DeviceStatusLogDto> list = mapper.selectLastStatusLogList(status );
		return toVo(list);
	}
}