package com.gizwits.lease.device.service.impl;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.lease.dms.device.entity.DmsBattery;
import com.gizwits.lease.dms.service.IDmsBatteryService;
import com.gizwits.lease.dms.service.impl.DmsBatteryServiceImpl;
import com.gizwits.lease.manager.entity.Agent;
import com.gizwits.lease.manager.service.AgentService;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.lease.device.dao.DeviceDao;
import com.gizwits.lease.device.dao.DeviceExtBatteryDao;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceExtBattery;
import com.gizwits.lease.device.entity.dto.DeviceExtBatteryDto;
import com.gizwits.lease.device.entity.dto.DeviceExtBatteryQueryDto;
import com.gizwits.lease.device.entity.dto.DeviceExtBatteryUpdateDto;
import com.gizwits.lease.device.entity.form.BatteryGpsForm;
import com.gizwits.lease.device.service.DeviceExtBatteryService;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.enums.DeviceActiveStatusType;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.model.DeviceAddressModel;
import com.gizwits.lease.model.DeviceLocationGpsModel;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.util.BoliweiUtil;
import com.gizwits.lease.util.DeviceControlAPI;
import com.gizwits.lease.util.PageUtil;
import com.gizwits.lease.util.SpecialProduct;

import lombok.extern.slf4j.Slf4j;

/**
 * <p>
 * 电池 服务实现类
 * </p>
 *
 * @author yuqing
 * @since 2018-04-18
 */
@Slf4j
@Service
public class DeviceExtBatteryServiceImpl extends ServiceImpl<DeviceExtBatteryDao, DeviceExtBattery> implements DeviceExtBatteryService {

    @Autowired
    private DeviceExtBatteryDao deviceExtBatteryDao;

    @Autowired
    private DeviceDao deviceDao;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private IDmsBatteryService dmsBatteryService;

    @Autowired
    SysUserService sysUserService;

    @Autowired
    AgentService agentService;

    @Override
    public Page<DeviceExtBatteryDto> list(Pageable<DeviceExtBatteryQueryDto> queryDtoPageable) {
        DeviceExtBatteryQueryDto query = queryDtoPageable.getQuery();
        if ("location".equals(query.getSearch()) && StringUtils.isNotBlank(query.getKeyword())) {
            String[] split = query.getKeyword().split(",");
            if (split.length == 2) {
                query.setLongitude(split[0]);
                query.setLatitude(split[1]);
            }
        }

        SysUser SystemUser = sysUserService.getCurrentUser();
        Agent agent = agentService.getAgentBySysAccountId(SystemUser.getId());
        List<DeviceExtBatteryDto> dtoList = null;
        if(Objects.nonNull(agent)){
            query.setAgentId(agent.getId());
            // 查询关联表太多，代理商电池，重写一个查询
            dtoList = deviceExtBatteryDao.agentList(queryDtoPageable, query);
        } else {
            dtoList = deviceExtBatteryDao.list(queryDtoPageable, query);

        }
        if(Objects.nonNull(dtoList)){
            dtoList.forEach(this::fillInfo);
        }
        return PageUtil.buildPageData(queryDtoPageable,dtoList,queryDtoPageable.getTotal());
    }

	private void fillInfo(DeviceExtBatteryDto item) {
		JSONObject status = redisService.getDeviceCurrentStatus(SpecialProduct.BOLIWEI_BATTERY_PK, item.getMac());
		if (status != null && status.containsKey("battery_soc")) {
		    item.setPower(status.getInteger("battery_soc"));
		}
		if(status != null && status.containsKey("status_time")){
		    item.setUtime(status.getDate("status_time"));
        }
		item.setActivateStatusDesc(DeviceActiveStatusType.getName(item.getActivateStatus()));
	}

	@Override
    public DeviceExtBatteryDto detail(String sno) {
        DeviceExtBatteryDto dto = deviceExtBatteryDao.detail(sno);
		DeviceAddressModel model = null;
		if(Objects.nonNull(dto) ){
            if(StringUtils.isNotBlank(dto.getGizDid())) {
                model = DeviceControlAPI.getDeviceGpsStandardProtocol(SpecialProduct.BOLIWEI_BATTERY_PK, dto.getGizDid());
            }

            if(model == null && dto.getLongitude() != null && dto.getLatitude() != null &&
                    dto.getLongitude().compareTo(BigDecimal.ZERO) > 0 &&
                    dto.getLatitude().compareTo(BigDecimal.ZERO) > 0 ){
                model = DeviceControlAPI.regeo(dto.getLongitude().doubleValue(), dto.getLatitude().doubleValue());
            }

            if (model != null && model.getLongitude() != null && model.getLatitude() != null &&
                    model.getLongitude().compareTo(BigDecimal.ZERO) > 0 &&
                    model.getLatitude().compareTo(BigDecimal.ZERO) > 0 ) {
                if (StringUtils.isNotBlank(model.getAddress())) {
                    dto.setAddress(model.getAddress());
                }
                if(dto.getLongitude() == null || dto.getLatitude() == null ||
                        model.getLongitude().compareTo(dto.getLongitude()) != 0 ||
                        model.getLatitude().compareTo(dto.getLatitude()) != 0) {
                    Device forUpdate = new Device();
                    forUpdate.setSno(dto.getSno());
                    dto.setLongitude(model.getLongitude());
                    forUpdate.setLongitude(model.getLongitude());
                    dto.setLatitude(model.getLatitude());
                    forUpdate.setLatitude(model.getLatitude());
                    if (StringUtils.isNotBlank(model.getProvince())) {
                        dto.setProvince(model.getProvince());
                        forUpdate.setProvince(model.getProvince());
                    }
                    if (StringUtils.isNotBlank(model.getCity())) {
                        dto.setCity(model.getCity());
                        forUpdate.setCity(model.getCity());
                    }
                    dto.setLocationUtime(new Date());
                    forUpdate.setLocationUtime(dto.getLocationUtime());
                    deviceService.updateById(forUpdate);
                }
            }
            if(Objects.isNull(dto.getCity())){
                //set dms_battery 里面的 城市
                DmsBattery dmsBattery = dmsBatteryService.selectOne(new EntityWrapper<DmsBattery>()
                        .eq("bar_code", dto.getBarCode()).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                );
                if(Objects.nonNull(dmsBattery)){
                    dto.setCity(dmsBattery.getCity());
                }
            }
            fillInfo(dto);
        }

        return dto;
    }

    @Override
    public int update(DeviceExtBatteryUpdateDto updateDto) {
	    if (StringUtils.isNotBlank(updateDto.getMac())) {
		    EntityWrapper<Device> entityWrapper = new EntityWrapper<>();
		    entityWrapper.eq("mac", updateDto.getMac()).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()).ne("sno", updateDto.getSno());
		    if (deviceDao.selectCount(entityWrapper) > 0) {
			    LeaseException.throwSystemException(LeaseExceEnums.DEVICE_MAC_EXISTS);
		    }
	    }
	    if (StringUtils.isNotBlank(updateDto.getBarCode())) {
		    EntityWrapper<DeviceExtBattery> entityWrapper = new EntityWrapper<>();
		    entityWrapper.eq("bar_code", updateDto.getBarCode()).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()).ne("sno", updateDto.getSno());
		    if (selectCount(entityWrapper) > 0) {
			    LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_BARCODE_EXIST);
		    }
	    }

        Device forUpdateDevice = new Device();
        forUpdateDevice.setMac(updateDto.getMac());
        forUpdateDevice.setName(updateDto.getBarCode());
        forUpdateDevice.setSno(updateDto.getSno());
        forUpdateDevice.setUtime(new Date());

        if (deviceDao.updateById(forUpdateDevice) < 0) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }

        DeviceExtBattery forUpdateBattery = new DeviceExtBattery();
        forUpdateBattery.setSno(updateDto.getSno());
        forUpdateBattery.setBarCode(updateDto.getBarCode());
        forUpdateBattery.setUtime(forUpdateDevice.getUtime());

        deviceExtBatteryDao.updateById(forUpdateBattery);
        return 1;
    }

    @Override
    public DeviceExtBattery saveBarCode(String barCode) {
        if (BoliweiUtil.isBlankOrNull(barCode)) {
            log.warn("battery bar_code is wrong: " + barCode);
            return null;
        }
        DeviceExtBattery battery = new DeviceExtBattery();
        battery.setSno(deviceService.getSno());
        battery.setBarCode(barCode);
        log.info("insert new battery bar_code {} sno {}", battery.getBarCode(), battery.getSno());
        insert(battery);
        return battery;
    }
    
    @Override
	public DeviceLocationGpsModel getBatteryGpsByGizwitsAPI(BatteryGpsForm from){
        return getDeviceLocationGpsModel(SpecialProduct.BOLIWEI_BATTERY_PK, from);
	}

    @Override
	public DeviceLocationGpsModel getCabinetGpsByGizwitsAPI(BatteryGpsForm from){
        return getDeviceLocationGpsModel(SpecialProduct.BOLIWEI_BATTERY_PK, from);
	}

    @Override
    public DeviceExtBattery getDeviceExtBatteryByBarCode(String barCode) {
            EntityWrapper<DeviceExtBattery> wrapper = new EntityWrapper<>();
            wrapper.eq("bar_code",barCode)
                    .eq("is_deleted",DeleteStatus.NOT_DELETED.getCode())
                    .orderBy ("ctime",false)
                    .last ("limit 1")
               ;

        DeviceExtBattery deviceExtBattery=  selectOne(wrapper);
        return deviceExtBattery;
    }

    private DeviceLocationGpsModel getDeviceLocationGpsModel(String productKey, BatteryGpsForm from) {
		DeviceExtBatteryDto dto = deviceExtBatteryDao.detail(from.getSno());
        DeviceLocationGpsModel model = null;
        if(null == dto){
        	model = new DeviceLocationGpsModel();
        	model.setMsg("record was not found : by sno=" + from.getSno());
            return model;
        }
        if(StringUtils.isNotBlank(dto.getGizDid())) {
	         model = DeviceControlAPI.getDeviceGpsLocation(productKey, dto.getGizDid(), from.getStartTime(), from.getEndTime(),
	        		 from.getSort(), from.getSkip(), from.getLimit());
        }	
        return model;
	}    
}
