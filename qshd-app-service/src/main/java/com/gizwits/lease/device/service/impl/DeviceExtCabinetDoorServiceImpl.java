package com.gizwits.lease.device.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.app.utils.LeaseUtil;
import com.gizwits.lease.boliwei.*;
import com.gizwits.lease.boliwei.qshd.BoliweiCtrlResponseParam;
import com.gizwits.lease.cabinet.enums.*;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.DeviceStatus;
import com.gizwits.lease.device.cabinet2.*;
import com.gizwits.lease.device.cabinet2.ota.dto.RemoteControllerAndrCabinetDto;
import com.gizwits.lease.device.cabinet2.ota.entity.CabinetOtaUpdateHistoryRecorde;
import com.gizwits.lease.device.cabinet2.ota.entity.OtaPackage;
import com.gizwits.lease.device.cabinet2.ota.entity.OtaRuleUpgradeRecord;
import com.gizwits.lease.device.cabinet2.ota.service.CabinetOtaUpdateHistoryRecordeService;
import com.gizwits.lease.device.cabinet2.ota.service.OtaPackageService;
import com.gizwits.lease.device.cabinet2.ota.service.OtaRuleUpgradeRecordService;
import com.gizwits.lease.device.cabinet2.protocol.CabinetAndrProtocol;
import com.gizwits.lease.device.battery.dto.BatteryUpdateDto;
import com.gizwits.lease.device.battery.dto.CabinetReportBatDto;
import com.gizwits.lease.device.dao.DeviceExtCabinetDoorDao;
import com.gizwits.lease.device.dao.OperationRecordDao;
import com.gizwits.lease.device.dto.CtrlDoorChargeParam;
import com.gizwits.lease.device.dto.DeviceCommandLogDto;
import com.gizwits.lease.device.entity.*;
import com.gizwits.lease.device.entity.dto.DeviceExtCabinetDoorDto;
import com.gizwits.lease.device.entity.dto.DeviceExtCabinetDoorQueryDto;
import com.gizwits.lease.device.entity.dto.DeviceExtCabinetFaultDoorDto;
import com.gizwits.lease.device.service.*;
import com.gizwits.lease.dms.dto.DeviceDto;
import com.gizwits.lease.dms.service.CabinetCtrlService;
import com.gizwits.lease.enums.BoliweiLockStatus;
import com.gizwits.lease.enums.CabinetStatus;
import com.gizwits.lease.enums.DeviceCabinetDoorEnableStatus;
import com.gizwits.lease.enums.OperationRecordType;
import com.gizwits.lease.dms.enums.BatterySourceEnums;
import com.gizwits.lease.dms.enums.BatteryStatus;
import com.gizwits.lease.enums.*;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.util.*;
import com.gizwits.lease.utils.CabinetVersionUtils;
import com.gizwits.lease.utils.FindBarCodeUtils;
import com.gizwits.lease.utils.aes.AesCBCEncryptUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.util.*;

/**
 * <p>
 * 电池柜门 服务实现类
 * </p>
 *
 * @author micheal
 * @since 2018-10-25
 */
@Slf4j
@Service
public class DeviceExtCabinetDoorServiceImpl extends ServiceImpl<DeviceExtCabinetDoorDao, DeviceExtCabinetDoor> implements DeviceExtCabinetDoorService {

    @Autowired
    private RedisService redisService;

    @Autowired
    private DeviceService deviceService;
    @Autowired
    private DeviceExtDisabelConfigService deviceExtDisabelConfigService;

    @Autowired
    private BoliweiCtrlService boliweiCtrlService;
    @Autowired
    private IOperationRecordService operationRecordService;

    @Autowired
    private DeviceExtCabinetDoorDao deviceExtCabinetDoorDao;

    @Autowired
    private OperationRecordDao operationRecordDao;

    @Autowired
    private SysUserService sysUserService;
    @Autowired
    private DeviceExtCabinetDoorDisableLogService deviceExtCabinetDoorDisableLogService;
    @Autowired
    private OtaPackageService otaPackageService;

    @Autowired
    private CabinetOtaUpdateHistoryRecordeService otaUpdateHistoryRecordeService;

    @Autowired
    private DeviceLaunchAreaService deviceLaunchAreaService;

    @Autowired
    private DeviceImageService deviceImageService;

    @Autowired
    private CabinetControlLogUtil cabinetControlLogUtil;

    @Autowired
    OtaRuleUpgradeRecordService otaRuleUpgradeRecordService;

    Logger logger = LoggerFactory.getLogger(DeviceExtCabinetDoorServiceImpl.class);

    @Override
    public Page<DeviceExtCabinetDoorDto> list(Pageable<DeviceExtCabinetDoorQueryDto> queryDto) {
        Page<DeviceExtCabinetDoorDto> page = new Page<>();
        String sno = queryDto.getQuery().getSno();
        BeanUtils.copyProperties(queryDto, page);
        Device device = deviceService.selectById(sno);
        if (Objects.isNull(device)) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }
        BoliweiStateRParam boliweiStateRParam = getBoliweiStateRParam(device);
        List<BoliweiStateRParam.Door> doors = boliweiStateRParam.getDoors();
        List<DeviceExtCabinetDoorDto> list = new LinkedList<>();
        int start = (queryDto.getCurrent() - 1) * queryDto.getSize();
        int end = start + queryDto.getSize();
        for (int i = start; i < doors.size() && i < end; i++) {
            BoliweiStateRParam.Door door = doors.get(i);
            String sn = door.getSn();
            if (BoliweiUtil.isBlankOrNull(sn)) {
                sn = null;
            }
            DeviceExtCabinetDoorDto dto = new DeviceExtCabinetDoorDto();
            CabinetStatus cabinetStatus = null;
            if (Objects.nonNull(door.getStatus())) {
                cabinetStatus = CabinetStatus.valueOf(door.getStatus().toUpperCase());
            } else {
                cabinetStatus = CabinetStatus.valueOf(CabinetStatus.ERR.getCode());
            }

            dto.setStatus(cabinetStatus.getCode());
            dto.setCabinetSno(device.getSno());
            dto.setMac(device.getMac());
            dto.setSerial(door.getIndex());
            dto.setBarCode(sn);
            dto.setIsBatteryInside(sn == null ? 0 : 1);
            //logger.warn("{}->door.isCharge_en=>{}==door>{}",door.getIndex(),door.getCharge_en(),new Gson().toJson(door));
            dto.setCtrlType(door.getBanstat());//DeviceCabinetDoorEnableStatus.java  0:启用 1 禁用
            dto.setDoorEnable(door.getBanstat());
            // 禁用并断充判断   0 开启充电且解除禁用   1 禁用且断充
            dto.setChargeCtrlType(1);
            if (Objects.nonNull(door.getBox_ver())) {
                String box_ver =door.getBox_ver();
                System.out.println("box_ver="+box_ver);
                if (Double.valueOf(box_ver).intValue()<2) {
                    //1.0的单元仓版本，默认都是开启充电的
                    dto.setChargeEnable(DeviceCabinetDoorChargeEnableStatus.ENABLE_CHARGE.getCode());
                } else {
                    if (Objects.nonNull(door.getCharge_en())) {
                        //单元仓充电使能状态 0 = 充电功能能关闭 1 = 充电功能开启
                        dto.setChargeEnable(door.getCharge_en());
                        if (door.getCharge_en().equals(DeviceCabinetDoorChargeEnableStatus.DISABLE_CHARGE.getCode())) {
                            dto.setChargeCtrlType(0);
                        }
                    }
                }

            } else {
                dto.setChargeEnable(DeviceCabinetDoorChargeEnableStatus.ENABLE_CHARGE.getCode());
            }

            if (Objects.nonNull(door.getCharge())) {
                dto.setCharge(door.getCharge());
            }

            if (Objects.nonNull(redisService) && Objects.nonNull(device.getMac()) && Objects.nonNull(door.getIndex())) {
                if (door.getIndex() != null) {
                    Integer ctrlType = redisService.getFaultDoorOpConfigRCommand(device.getMac(), door.getIndex());
                    if (Objects.isNull(ctrlType)) {
                        ctrlType = 0;
                    }
                    dto.setCtrlType(ctrlType);//DeviceCabinetDoorEnableStatus.java  0:启用 1 禁用
                    dto.setDoorEnable(ctrlType);
                }

            }
            System.out.println("doors="+JSONObject.toJSONString(door));
            dto.setPower(door.getEnergy_left() == null ? null : door.getEnergy_left().intValue());
            if(Objects.nonNull(door.getDoor_lock())){
                //单元仓门锁状态
                BoliweiLockStatus doorLock = BoliweiLockStatus.getByMassage(door.getDoor_lock());
                if (doorLock != null) {
                    dto.setDoorLock(doorLock.getCode());
                }
            }
            if(Objects.nonNull(door.getBattery_lock())){
                //电池锁状态
                BoliweiLockStatus batteryLock = BoliweiLockStatus.getByMassage(door.getBattery_lock());
                if (batteryLock != null) {
                    dto.setBatteryLock(batteryLock.getCode());
                }
            }
            if(Objects.nonNull(door.getStroke_lock())){
                //行程开关锁状态
                BoliweiLockStatus strokeLock = BoliweiLockStatus.getByMassage(door.getStroke_lock());
                if (strokeLock != null) {
                    dto.setStrokeLock(strokeLock.getCode());
                }
            }


            DeviceExtCabinetDoor deviceExtCabinetDoor = getDeviceExtCabinetDoor(device.getMac(), door.getIndex());
            if (Objects.nonNull(deviceExtCabinetDoor)) {
                if ("v2".equals(device.getHwVer())) {
                    dto.setCabinet_door_version(deviceExtCabinetDoor.getVer() + "");
                } else if ("v1".equals(device.getHwVer())) {
                    dto.setCabinet_door_version(door.getBox_ver()+"");
                }

            } else {
                dto.setCabinet_door_version("未知");
            }

            //set 柜子仓门禁用原因
            if (dto.getDoorEnable() == 1) {
                OperationRecord operationRecord = operationRecordService.selectOne(new EntityWrapper<OperationRecord>()
                        .eq("sno", sno).eq("serial", door.getIndex()).orderBy("ctime", false).last("limit 1"));
                if (Objects.nonNull(operationRecord) && Objects.nonNull(operationRecord.getReason())) {
                    dto.setReason(operationRecord.getReason());
                } else {
                    dto.setReason("---");
                }
            }
            // 得到详细地址
            DeviceLaunchArea deviceLaunchArea = deviceLaunchAreaService.selectById(device.getLaunchAreaId());
            if (Objects.nonNull(deviceLaunchArea)) {
                deviceLaunchArea.setName(device.getName());
                dto.setDeviceLaunchArea(deviceLaunchArea);
            }
            // 得到柜子图片
            List<DeviceImage> images = deviceImageService.selectList(new EntityWrapper<DeviceImage>().eq("sno",device.getSno()));
            dto.setImgs(images);
            list.add(dto);
        }
        page.setRecords(list);
        page.setTotal(doors.size());

        return page;
    }

    @Override
    public BoliweiStateRParam getBoliweiStateRParam(Device device) {
        int timeMillis = 10000;//缓存时间 // 在10秒内再次请求的话，直接用缓存里的数据
        return getBoliweiStateRParam(device, timeMillis);
    }


    @Override
    public BoliweiStateRParam getBoliweiStateRParam(Device device, int timeMillis) {
        JSONObject doorsJson = redisService.getDoors(device.getMac());
        BoliweiStateRParam boliweiStateRParam = null;
        if (isGetFromCache(timeMillis, doorsJson)) {
            boliweiStateRParam = JSONObject.toJavaObject(doorsJson, BoliweiStateRParam.class);
        }
        if ((null == boliweiStateRParam) || CollectionUtils.isEmpty(boliweiStateRParam.getDoors())) {
            boliweiStateRParam = getDoorsFromCloud(device);
        }
        return boliweiStateRParam;
    }

    /**
     * 设置柜子仓门的禁用和启用状态,充电的 关闭和启用 状态
     *
     * @param deviceExtCabinetDoorDto
     * @return
     */
    @Override
    public boolean setCabinetDoorAndChargeEnableStatus(DeviceExtCabinetDoorDto deviceExtCabinetDoorDto) {
        SysUser user = sysUserService.getCurrentUser();
        String cabinetMac = deviceExtCabinetDoorDto.getMac();
        Integer doorIdx = deviceExtCabinetDoorDto.getDoors().get(0).getIdx();
        Device deviceCabinet = deviceService.getDeviceByMac(cabinetMac);
        if (deviceCabinet == null) {
            LeaseException.throwSystemException(LeaseExceEnums.EQUIPMENT_NOT_ONLINE);
        }
        if (DeviceStatus.OFFLINE.getCode().equals(deviceCabinet.getOnlineStatus())) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_OFFLINE);
        }
        BoliweiCtrlDoorStateRParam boliweiCtrlDoorStateRParam = new BoliweiCtrlDoorStateRParam();
        boolean isNewCabinet = CabinetVersionUtils.isAndroidCabinet(deviceCabinet);
        boolean isDoorStatus = false;//禁用仓门逻辑
        boolean isChargeDoorStatus = false;//关闭充电逻辑
        if (isNewCabinet) {
            /*CabinetDoorConfig cabinetDoorConfig = new CabinetDoorConfig();
            if (0==deviceExtCabinetDoorDto.getCtrlType ()){
                cabinetDoorConfig.setCtrlType (true);
            }else if (1==deviceExtCabinetDoorDto.getCtrlType ()){
                cabinetDoorConfig.setCtrlType (false);
            }
            cabinetDoorConfig.setDoor_no (deviceExtCabinetDoorDto.getDoors().get (0).getIdx ());

            RemoteControllerAndrCabinetDto remoteControllerAndrCabinetDto = new RemoteControllerAndrCabinetDto ();
            remoteControllerAndrCabinetDto.setCabinetAndrProtocolType (CabinetAndrProtocolType.SEND_DOOR_DISABLE_ENABLE.getType ());
            remoteControllerAndrCabinetDto.setCabinetDoorConfig (cabinetDoorConfig);
            remoteControllerAndrCabinetDto.setCabinetAndrProtocolFrom (CabinetAndrProtocolFrom.BACKEND_JS.getType ());
            isDoorStatus=  boliweiCtrlService.remoteControllerAndrCabinet (deviceCabinet,remoteControllerAndrCabinetDto);*/
        } else {

            //设置关闭充电
            CtrlDoorChargeParam chargeParam = new CtrlDoorChargeParam();
            chargeParam.setCfg_type(BoliweiCtrlDoorStateRParamCfgType.CHARGE.getType());
            // 禁用并断充判断   0 开启充电且解除禁用   1 禁用且断充
            if (deviceExtCabinetDoorDto.getChargeCtrlType().equals(0)) {
                //开启充电
                chargeParam.setCtrl_type(DeviceCabinetDoorChargeEnableStatus.ENABLE_CHARGE.getCode());
            } else {
                //关闭充电
                chargeParam.setCtrl_type(DeviceCabinetDoorChargeEnableStatus.DISABLE_CHARGE.getCode());
            }

            chargeParam.setIdx(doorIdx);
            isChargeDoorStatus = boliweiCtrlService.controlCabinetDoorStopCharging(deviceCabinet, chargeParam);
            log.warn("下发设置充电：{}", isChargeDoorStatus);
            //设置禁仓
            boliweiCtrlDoorStateRParam.setCfg_type(BoliweiCtrlDoorStateRParamCfgType.SET_DOOR.getType());
            List<BoliweiCtrlDoorStateRParam.Doors> doorsList = new ArrayList<>();
            BoliweiCtrlDoorStateRParam.Doors stateRDoor = new BoliweiCtrlDoorStateRParam.Doors();
            stateRDoor.setIdx(doorIdx);
            // 禁用并断充判断   0 开启充电且解除禁用   1 禁用且断充
            if (deviceExtCabinetDoorDto.getChargeCtrlType().equals(0)) {
                //解除禁用仓门
                stateRDoor.setStat(DeviceCabinetDoorEnableStatus.ENABLE.getCode());
                boliweiCtrlDoorStateRParam.setCtrl_type(DeviceCabinetDoorEnableStatus.ENABLE.getCode());
            } else {
                //禁用仓门
                stateRDoor.setStat(DeviceCabinetDoorEnableStatus.DISABLE.getCode());
                boliweiCtrlDoorStateRParam.setCtrl_type(DeviceCabinetDoorEnableStatus.DISABLE.getCode());
            }

            doorsList.add(stateRDoor);
            if (doorsList.size() > 0) {
                boliweiCtrlDoorStateRParam.setDoors(doorsList);
                isDoorStatus = boliweiCtrlService.sendDisenbleCabinetDoors(deviceCabinet, boliweiCtrlDoorStateRParam);
                log.warn("下发设置禁用：{}", isChargeDoorStatus);
            }
        }

        boolean getFlag = false;
        for (int i = 0; i < 10; i++) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            Integer EnableStatus = redisService.getFaultDoorOpConfigRCommand(cabinetMac, deviceExtCabinetDoorDto.getDoors().get(0).getIdx());
            if (deviceExtCabinetDoorDto.getCtrlType() == EnableStatus) {
                break;
            } else {
                continue;
            }
        }
        String barCode = deviceExtCabinetDoorDto.getBarCode();
        //添加操作记录
        if (isDoorStatus) {//禁用仓门记录

            deviceExtCabinetDoorDto.getReason();
            //添加操作记录
            OperationRecord operationRecord = new OperationRecord();
            operationRecord.setCtime(new Date());
            operationRecord.setMac(deviceCabinet.getMac());
            operationRecord.setSno(deviceCabinet.getSno());
            operationRecord.setReason(deviceExtCabinetDoorDto.getReason());
            // 禁用并断充判断   0 开启充电且解除禁用   1 禁用且断充
            if (deviceExtCabinetDoorDto.getChargeCtrlType().equals(0)) {
                operationRecord.setType(OperationRecordType.ENABLE.getCode());
            } else {
                operationRecord.setType(OperationRecordType.PROHIBIT.getCode());
            }
            operationRecord.setSysUserId(user.getId());
            operationRecord.setName(deviceCabinet.getName());
            operationRecord.setSerial(doorIdx);
            operationRecord.setUserName(user.getUsername());
            operationRecord.setBarCode(barCode);
            operationRecordDao.insert(operationRecord);
        }
        if (isChargeDoorStatus) {//关闭充电记录
            deviceExtCabinetDoorDto.getReason();
            //添加操作记录
            OperationRecord operationRecord = new OperationRecord();
            operationRecord.setCtime(new Date());
            operationRecord.setMac(deviceCabinet.getMac());
            operationRecord.setSno(deviceCabinet.getSno());
            operationRecord.setReason(deviceExtCabinetDoorDto.getReason());
            // 禁用并断充判断   0 开启充电且解除禁用   1 禁用且断充
            if (deviceExtCabinetDoorDto.getChargeCtrlType().equals(0)) {
                operationRecord.setType(OperationRecordType.CHARGE_OPEN.getCode());
            } else {
                operationRecord.setType(OperationRecordType.CHARGE_OFF.getCode());
            }
            operationRecord.setSysUserId(user.getId());
            operationRecord.setName(deviceCabinet.getName());
            operationRecord.setSerial(doorIdx);
            operationRecord.setUserName(user.getUsername());
            operationRecord.setBarCode(barCode);
            operationRecordDao.insert(operationRecord);
        }
        return isChargeDoorStatus;
    }

    @Override
    public boolean setCabinetDoorEnableStatus(DeviceExtCabinetDoorDto deviceExtCabinetDoorDto) {

        String cabinetMac = deviceExtCabinetDoorDto.getMac();
        Device deviceCabinet = deviceService.getDeviceByMac(cabinetMac);
        if (deviceCabinet == null) {
            LeaseException.throwSystemException(LeaseExceEnums.EQUIPMENT_NOT_ONLINE);
        }
        if (DeviceStatus.OFFLINE.getCode().equals(deviceCabinet.getOnlineStatus())) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_OFFLINE);
        }
        BoliweiCtrlDoorStateRParam ctrlDoorStateRParam = new BoliweiCtrlDoorStateRParam();
        boolean isNewCabinet = CabinetVersionUtils.isAndroidCabinet(deviceCabinet);
        boolean isConfigCabinetDoorStatus = false;
        if (isNewCabinet) {
            CabinetDoorConfig cabinetDoorConfig = new CabinetDoorConfig();
            if (0 == deviceExtCabinetDoorDto.getCtrlType()) {
                cabinetDoorConfig.setForbidden_door(false);
            } else if (1 == deviceExtCabinetDoorDto.getCtrlType()) {
                cabinetDoorConfig.setForbidden_door(true);
            }
            cabinetDoorConfig.setDoor_no(deviceExtCabinetDoorDto.getDoors().get(0).getIdx());
            cabinetDoorConfig.setCtrlFrom(1); //0 代表柜子禁用上报，1 代表运营管理后台禁用上报
            RemoteControllerAndrCabinetDto remoteControllerAndrCabinetDto = new RemoteControllerAndrCabinetDto();
            remoteControllerAndrCabinetDto.setCabinetAndrProtocolType(CabinetAndrProtocolType.SEND_DOOR_DISABLE_ENABLE.getType());
            remoteControllerAndrCabinetDto.setCabinetDoorConfig(cabinetDoorConfig);
            remoteControllerAndrCabinetDto.setCabinetAndrProtocolFrom(CabinetAndrProtocolFrom.BACKEND_JS.getType());
            isConfigCabinetDoorStatus = boliweiCtrlService.remoteControllerAndrCabinet(deviceCabinet, remoteControllerAndrCabinetDto);
        } else {

            ctrlDoorStateRParam.setCfg_type(BoliweiCtrlDoorStateRParam.CFG_TYPE);
            ctrlDoorStateRParam.setTs(Long.toString(System.currentTimeMillis()));
            ctrlDoorStateRParam.setCtrl_type(deviceExtCabinetDoorDto.getCtrlType());

            ctrlDoorStateRParam.setDoors(deviceExtCabinetDoorDto.getDoors());
            BoliweiCabinetProtocol protocol = new BoliweiCabinetProtocol(BoliweiCabinetProtocol.OP_CONFIG_A);
            String encryptdatarParamStr = AesCBCEncryptUtils.encrypt(AesCBCEncryptUtils.KEY, AesCBCEncryptUtils.INITVECTOR, JSONObject.toJSONString(ctrlDoorStateRParam));
            protocol.setCrypt_conent(encryptdatarParamStr);
            String data = JSONObject.toJSONString(protocol);
            isConfigCabinetDoorStatus = DeviceControlAPI.remoteControlRaw(SpecialProduct.BOLIWEI_CABINET_PK, deviceCabinet.getGizDid(), data, null);
        }

        boolean getFlag = false;
        for (int i = 0; i < 10; i++) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            Integer EnableStatus = redisService.getFaultDoorOpConfigRCommand(cabinetMac, deviceExtCabinetDoorDto.getDoors().get(0).getIdx());
            if (deviceExtCabinetDoorDto.getCtrlType() == EnableStatus) {
                break;
            } else {
                continue;
            }
        }
        //添加操作记录
        if (isConfigCabinetDoorStatus) {
            SysUser user = sysUserService.getCurrentUser();
            deviceExtCabinetDoorDto.getReason();
            //添加操作记录
            OperationRecord operationRecord = new OperationRecord();
            operationRecord.setCtime(new Date());
            operationRecord.setMac(deviceCabinet.getMac());
            operationRecord.setSno(deviceCabinet.getSno());
            operationRecord.setReason(deviceExtCabinetDoorDto.getReason());
            operationRecord.setType(deviceExtCabinetDoorDto.getCtrlType());
            operationRecord.setSysUserId(user.getId());
            operationRecord.setName(deviceCabinet.getName());
            operationRecord.setSerial(deviceExtCabinetDoorDto.getDoors().get(0).getIdx());
            operationRecord.setUserName(user.getUsername());
            operationRecord.setBarCode(deviceExtCabinetDoorDto.getBarCode());
            operationRecordDao.insert(operationRecord);
        }
        return isConfigCabinetDoorStatus;
    }


    @Override
    public DeviceExtCabinetDoor getDeviceExtCabinetDoor(String cabinetMac, Integer serial) {
        EntityWrapper<DeviceExtCabinetDoor> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("mac", cabinetMac)
                .eq("serial", serial);
        DeviceExtCabinetDoor deviceExtCabinetDoor = selectOne(entityWrapper);
        return deviceExtCabinetDoor;
    }

    @Override
    public List<DeviceExtCabinetDoor> getDeviceExtCabinetDoorList(String cabinetMac) {
        EntityWrapper<DeviceExtCabinetDoor> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("mac", cabinetMac);
        List<DeviceExtCabinetDoor> deviceExtCabinetDoorList = selectList(entityWrapper);
        return deviceExtCabinetDoorList;
    }

    /**
     * 查询禁仓回访柜子信息
     */
    @Override
    public void sendCabinetDisableLogQuery() {

        List<DeviceExtCabinetDoorDisableLog> list = deviceExtCabinetDoorDisableLogService.getDeviceExtCabinetDoorGroupMac();
        if(!CommonUtil.isNullOrEmpty(list)){
            for (DeviceExtCabinetDoorDisableLog disableLog : list){
                Device device = deviceService.getDeviceByMac(disableLog.getCabinetMac());
                if(Objects.nonNull(device)) {
                    boolean isNewCabinet = CabinetVersionUtils.isAndroidCabinet(device);
                    long sendTime = System.currentTimeMillis();
                    if (isNewCabinet) {
                        RemoteControllerAndrCabinetDto remoteControllerAndrCabinetDto = new RemoteControllerAndrCabinetDto();
                        remoteControllerAndrCabinetDto.setCabinetAndrProtocolType(CabinetAndrProtocolType.REPORT_ALL_STATUS.getType());
                        boliweiCtrlService.remoteControllerAndrCabinet(device, remoteControllerAndrCabinetDto);

                    } else {
                        BoliweiCabinetProtocol protocol = new BoliweiCabinetProtocol(BoliweiCabinetProtocol.OP_STATE_A);
                        protocol.setTs(Long.toString(sendTime));
                        String data = JSONObject.toJSONString(protocol);
                        log.info("【禁仓回访】给设备{}发送{},查询整柜情况", device.getMac(), data);
                        if (!DeviceControlAPI.remoteControlRaw(SpecialProduct.BOLIWEI_CABINET_PK, device.getGizDid(), data, null)) {
                            log.info("【博力威】给设备{}发送{}，云端返回失败！！！", device.getMac(), data);
                        }
                    }
                }
            }
        }
    }

    @Override
    public boolean updateDeviceExtCabinetDoor(DeviceExtCabinetDoor deviceExtCabinetDoor) {
        EntityWrapper<DeviceExtCabinetDoor> entityWrapper = new EntityWrapper<DeviceExtCabinetDoor>();
        entityWrapper.eq("mac", deviceExtCabinetDoor.getMac())
                .eq("serial", deviceExtCabinetDoor.getSerial())
        ;
        boolean flag = update(deviceExtCabinetDoor, entityWrapper);
        return flag;
    }

    @Override
    public Page<DeviceExtCabinetFaultDoorDto> cabinetDoorFaultList(Pageable<DeviceExtCabinetDoorQueryDto> pageable) {
        DeviceExtCabinetDoorQueryDto queryDto = pageable.getQuery();

        if (pageable.getCurrent() < 1) {
            pageable.setCurrent(1);
        }
        queryDto.setBegin(pageable.getOffsetCurrent());
        queryDto.setSize(pageable.getSize());
        queryDto.setDoorEnable(BoliweiCtrlDoorStateRParam.CTRL_TYPE_DISABLE);
        List<DeviceExtCabinetFaultDoorDto> list = deviceExtCabinetDoorDao.listPage(queryDto);
        if (ParamUtil.isNullOrEmptyOrZero(list)) {
            return new Page<>();
        }

        Page<DeviceExtCabinetFaultDoorDto> result = new Page<>();
        result.setRecords(list);
        result.setCurrent(pageable.getCurrent());
        result.setSize(pageable.getSize());
        result.setTotal(deviceExtCabinetDoorDao.findTotalSize());

        return result;
    }

    @Override
    public boolean openDoor(DeviceDto deviceDto) throws InterruptedException, ParseException {

        //TODO 得到柜子
        if (deviceDto.getSno() == null) {
            LeaseException.throwSystemException(LeaseExceEnums.SNO_EMPTY);
        }
        EntityWrapper<Device> selectCabinet = new EntityWrapper<>();
        selectCabinet.eq("sno", deviceDto.getSno())
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());
        Device device = deviceService.selectOne(selectCabinet);

        if (Objects.isNull(device)) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }

        //验证当前柜子上次开空仓请求与当前开仓请求是否小于60S
        Date time = redisService.getOpenDoorTime(device.getMac());
        if (time != null) {
            Date nowDate = new Date();
            Long ltime = time.getTime();
            Long ntime = nowDate.getTime();
            Long sou = ntime - ltime;
            if (sou / 1000 < 60) {
                LeaseException.throwSystemException(LeaseExceEnums.DEVICE_OPEN_DOOR_TIME_ERROR);
            }
        }


        //判断是否小于一个空仓
//        deviceExtCabinetService.checkAvail(device.getMac(), BoliweiCtrlAParam.CTRL_TYPE_REMAND);

        String ctrlNumber = LeaseUtil.generateCtrlNo();

        //TODO 保存开仓记录
        SysUser sysUser = sysUserService.getCurrentUser();
        deviceDto.setCtrlNumber(ctrlNumber);
        deviceDto.setUserId(sysUser.getId());


        boolean isNewCabinet = CabinetVersionUtils.isAndroidCabinet(device);
        boolean success = false;
        if (isNewCabinet) {
            CabinetDoorConfig cabinetDoorConfig = new CabinetDoorConfig();
            cabinetDoorConfig.setDoor_no(deviceDto.getDoor());

            RemoteControllerAndrCabinetDto remoteControllerAndrCabinetDto = new RemoteControllerAndrCabinetDto();
            remoteControllerAndrCabinetDto.setCabinetAndrProtocolType(CabinetAndrProtocolType.SEND_DOOR_OPEN.getType());
            remoteControllerAndrCabinetDto.setCabinetDoorConfig(cabinetDoorConfig);

            success = boliweiCtrlService.remoteControllerAndrCabinet(device, remoteControllerAndrCabinetDto);
        } else {
            success = CabinetCtrlService.remoteControllerForRemand(device, deviceDto);
        }

        //TODO 发送开仓指令

        if (!success) {
            logger.info("【骑士换电运营后台运营管理】给设备{}发送【开指定仓】指令，云端返回失败！！！", device.getMac());
            LeaseException.throwSystemException(LeaseExceEnums.SEND_CMD_FAIL);
        }
        OperationRecord operationRecord = new OperationRecord();
        operationRecord.setCtime(new Date());
        operationRecord.setMac(device.getMac());
        operationRecord.setSno(device.getSno());
//        operationRecord.setReason(device.getReason());
        //开空仓
        operationRecord.setType(OperationRecordType.OPEN_DOOR.getCode());
        operationRecord.setSysUserId(sysUser.getId());
        operationRecord.setName(device.getName());
        operationRecord.setSerial(deviceDto.getDoor());
        operationRecord.setUserName(sysUser.getUsername());
        operationRecordDao.insert(operationRecord);

        //移除上一条redis里的开启空仓时间
        redisService.deleteOpenDoorTime(device.getMac());
        //新添加到redis记录当前开仓时间
        redisService.cacheOpenDoorTime(device.getMac(), new Date());
        return true;
    }


    /**
     * 保存仓门的版本号到表device_ext_cabinet_door
     *
     * @param cabinetDevce
     * @param cabinetAndrProtocol
     */
    @Override
    public void reportCabinetDoorVer(Device cabinetDevce, CabinetAndrProtocol cabinetAndrProtocol) {
        CabinetAndrDoorDto cabinetAndrDoorDto = JSONObject.parseObject(cabinetAndrProtocol.getData().toString(), CabinetAndrDoorDto.class);
        List<CabinetAndrDoorInfo> doorInfoList = cabinetAndrDoorDto.getDoors();
        String cabinetApkVersion = cabinetAndrDoorDto.getApk_version();
        doorInfoList.forEach(cabinetAndrDoorInfo -> {
            DeviceExtCabinetDoor cabinetDoor = getDeviceExtCabinetDoor(cabinetDevce.getMac(), cabinetAndrDoorInfo.getDoor_no());

            if (Objects.isNull(cabinetDoor)) {
                cabinetDoor = new DeviceExtCabinetDoor();
                cabinetDoor.setMac(cabinetDevce.getMac());
                cabinetDoor.setName(cabinetDevce.getName());
                cabinetDoor.setUtime(new Date());
                cabinetDoor.setSerial(cabinetAndrDoorInfo.getDoor_no());
                cabinetDoor.setVer(cabinetAndrDoorInfo.getVer());
                cabinetDoor.setDoorEnable(DeviceCabinetDoorEnableStatus.ENABLE.getCode());
                insert(cabinetDoor);
            } else {
                if (Objects.nonNull(cabinetAndrDoorInfo.getVer())) {
                    if (!cabinetAndrDoorInfo.getVer().equals(cabinetDoor.getVer())) {
                        cabinetDoor.setVer(cabinetAndrDoorInfo.getVer());
                        updateDeviceExtCabinetDoor(cabinetDoor);
                    }
                }
            }

        });

        if (Objects.nonNull(cabinetApkVersion)) {
            if (!cabinetApkVersion.equals(cabinetDevce.getVersion())) {
                cabinetDevce.setVersion(cabinetApkVersion);
                boolean updateApkVersionResult = deviceService.updateById(cabinetDevce);
                if (updateApkVersionResult) {//当版本发生变化得时候，记录柜子得升级历史记录
                    Integer apkVersiosnCode = CabinetVersionUtils.getAndroidDevCodeVer(cabinetApkVersion);
                    OtaPackage otaPackage = otaPackageService.getOtaPackageByVersionAndType(String.valueOf(apkVersiosnCode), OtapackageType.CABINET_APK.getType());
                    CabinetOtaUpdateHistoryRecorde cabinetOtaUpdateHistoryRecorde = new CabinetOtaUpdateHistoryRecorde();
                    cabinetOtaUpdateHistoryRecorde.setCabinetSno(cabinetDevce.getSno());
                    cabinetOtaUpdateHistoryRecorde.setCabinetApkVersion(cabinetApkVersion);
                    cabinetOtaUpdateHistoryRecorde.setOtaPackageId(otaPackage.getId());
                    cabinetOtaUpdateHistoryRecorde.setCtime(new Date());
                    otaUpdateHistoryRecordeService.insert(cabinetOtaUpdateHistoryRecorde);
                }
            }
        }

        if (Objects.nonNull(cabinetAndrDoorDto.getFire_dev_ver())) {
            if (!cabinetAndrDoorDto.getFire_dev_ver().equals(cabinetDevce.getFireDeviceVer())) {
                cabinetDevce.setFireDeviceVer(cabinetAndrDoorDto.getFire_dev_ver());
                deviceService.updateById(cabinetDevce);
            }

        }

        if (Objects.nonNull(cabinetAndrDoorDto.getPump_dev_ver())) {
            if (!cabinetAndrDoorDto.getPump_dev_ver().equals(cabinetDevce.getPumpDeviceVersion())) {
                cabinetDevce.setPumpDeviceVersion(cabinetAndrDoorDto.getPump_dev_ver());
                deviceService.updateById(cabinetDevce);
            }
        }

        List<OtaPackage> otaPackageUnCheckList = otaPackageService.getOtaPackageByStatus(OtaPackageStatus.UNCHECK.getStatus());
        for (int i = 0; i < otaPackageUnCheckList.size(); i++) {
            OtaPackage otaPackage = otaPackageUnCheckList.get(i);
            logger.info("固件类型:{}的软件版本号是:{}", otaPackage.getType(), otaPackage.getVersion());
            if (OtapackageType.DOOR_FIRMWARE.getType().equals(otaPackage.getType())) {//单元仓固件

                for (int j = 0; j < doorInfoList.size(); j++) {
                    if (doorInfoList.get(j).getVer().equals(Integer.valueOf(otaPackage.getVersion()))) {
                        otaPackage.setStatus(OtaPackageStatus.VERIFICATION.getStatus());
                        otaPackageService.updateById(otaPackage);
                        break;
                    }
                }
            } else if (OtapackageType.FIRE_SYS_FIRMWARE.getType().equals(otaPackage.getType())) {//消防固件
                if (Objects.nonNull(cabinetAndrDoorDto.getFire_dev_ver())) {
                    if (cabinetAndrDoorDto.getFire_dev_ver().equals(Integer.valueOf(otaPackage.getVersion()))) {
                        otaPackage.setStatus(OtaPackageStatus.VERIFICATION.getStatus());
                        otaPackageService.updateById(otaPackage);
                    }
                }
            } else if (OtapackageType.CABINET_APK.getType().equals(otaPackage.getType())) {
                if (Objects.nonNull(cabinetAndrDoorDto.getApk_version())) {

                    Integer deviceVersion = CabinetVersionUtils.getAndroidDevCodeVer(cabinetAndrDoorDto.getApk_version());
                    logger.info("柜子apk 的软件版本号是:{} 是否验证:{}", deviceVersion, deviceVersion.equals(Integer.valueOf(otaPackage.getVersion())));
                    if (deviceVersion.equals(Integer.valueOf(otaPackage.getVersion()))) {
                        otaPackage.setStatus(OtaPackageStatus.VERIFICATION.getStatus());
                        otaPackageService.updateById(otaPackage);
                    }
                }
            } else if (OtapackageType.CABINET_PUMP_FIRMWARE.getType().equals(otaPackage.getType())) {
                if (Objects.nonNull(cabinetAndrDoorDto.getPump_dev_ver())) {
                    if (cabinetAndrDoorDto.getPump_dev_ver().equals(Integer.valueOf(otaPackage.getVersion()))) {
                        otaPackage.setStatus(OtaPackageStatus.VERIFICATION.getStatus());
                        otaPackageService.updateById(otaPackage);
                    }
                }
            }//apk 验证结束
        }

        updateRuleUpgradeRecord(cabinetDevce.getMac(), cabinetAndrDoorDto);

    }


    @Override
    public boolean updateCabinetDoorBatteryInfo(DeviceExtCabinetDoor cabinetDoor) {
        DeviceExtCabinetDoor deviceExtCabinetDoor = getDeviceExtCabinetDoor(cabinetDoor.getMac(), cabinetDoor.getSerial());
        boolean result = false;
        Date nowDate = new Date();
        if (Objects.nonNull(deviceExtCabinetDoor)) {

            deviceExtCabinetDoor.setUtime(nowDate);
            if (StringUtils.isNotEmpty(cabinetDoor.getName())) {
                if (!cabinetDoor.getName().equals(deviceExtCabinetDoor.getName())) {
                    deviceExtCabinetDoor.setName(cabinetDoor.getName());
                }
            }
            if (StringUtils.isNotEmpty(cabinetDoor.getBarSn())) {
                if (!cabinetDoor.getBarSn().equals(deviceExtCabinetDoor.getBarSn())) {
                    deviceExtCabinetDoor.setBarSn(cabinetDoor.getBarSn());
                }
            }

            if (StringUtils.isNotEmpty(cabinetDoor.getBarSn())) {
                if (!cabinetDoor.getBarSn().equals(deviceExtCabinetDoor.getBarSn())) {
                    deviceExtCabinetDoor.setBarSn(cabinetDoor.getBarSn());
                }
            }
            if (Objects.nonNull(cabinetDoor.isDoor_if_open())) {
                deviceExtCabinetDoor.setDoor_if_open(cabinetDoor.isDoor_if_open());
            }

            deviceExtCabinetDoor.setBarutime(nowDate);
            deviceExtCabinetDoor.setElectricity(cabinetDoor.getElectricity());
            if (Objects.nonNull(cabinetDoor.getBarsnOptType())) {
                deviceExtCabinetDoor.setBarsnOptType(cabinetDoor.getBarsnOptType());
            }
            if (StringUtils.isNotEmpty(cabinetDoor.getBarsnOperation())) {
                deviceExtCabinetDoor.setBarsnOperation(cabinetDoor.getBarsnOperation());
            }

            if (!deviceExtCabinetDoor.getIsDeleted().equals(cabinetDoor.getIsDeleted())) {
                deviceExtCabinetDoor.setIsDeleted(DeleteStatus.NOT_DELETED.getCode());
            }

            result = updateDeviceExtCabinetDoor(deviceExtCabinetDoor);
        } else {
            deviceExtCabinetDoor = new DeviceExtCabinetDoor();
            deviceExtCabinetDoor.setMac(cabinetDoor.getMac());
            deviceExtCabinetDoor.setSerial(cabinetDoor.getSerial());
            deviceExtCabinetDoor.setName(cabinetDoor.getName());
            deviceExtCabinetDoor.setBarSn(cabinetDoor.getBarSn());
            deviceExtCabinetDoor.setElectricity(cabinetDoor.getElectricity());
            if (Objects.nonNull(cabinetDoor.isDoor_if_open())) {
                deviceExtCabinetDoor.setDoor_if_open(cabinetDoor.isDoor_if_open());
            }
            if (Objects.nonNull(cabinetDoor.getBarsnOptType())) {
                deviceExtCabinetDoor.setBarsnOptType(cabinetDoor.getBarsnOptType());
            }
            if (StringUtils.isNotEmpty(cabinetDoor.getBarsnOperation())) {
                deviceExtCabinetDoor.setBarsnOperation(cabinetDoor.getBarsnOperation());
            }

            deviceExtCabinetDoor.setBarutime(nowDate);
            deviceExtCabinetDoor.setUtime(nowDate);

            result = insert(deviceExtCabinetDoor);
        }
//logger.info ("更新站点:{}柜门:{}快照电池信息:{} 的结果:{}",cabinetDoor.getName(),cabinetDoor.getSerial (),cabinetDoor.getBarSn (),result);
        return result;
    }

    private boolean isGetFromCache(int timeMillis, JSONObject doorsJson) {
        if (null == doorsJson) {
            return false;
        }
        if (System.currentTimeMillis() - doorsJson.getDate("status_time").getTime() < timeMillis) {
            return true;
        }
        return false;
    }


    private BoliweiStateRParam getDoorsFromCloud(Device device) {
        boolean isNewCabinet = CabinetVersionUtils.isAndroidCabinet(device);

        long sendTime = System.currentTimeMillis();
        if (isNewCabinet) {

            RemoteControllerAndrCabinetDto remoteControllerAndrCabinetDto = new RemoteControllerAndrCabinetDto();
            remoteControllerAndrCabinetDto.setCabinetAndrProtocolType(CabinetAndrProtocolType.REPORT_ALL_STATUS.getType());
            boliweiCtrlService.remoteControllerAndrCabinet(device, remoteControllerAndrCabinetDto);

        } else {
            BoliweiCabinetProtocol protocol = new BoliweiCabinetProtocol(BoliweiCabinetProtocol.OP_STATE_A);

            protocol.setTs(Long.toString(sendTime));
            String data = JSONObject.toJSONString(protocol);
            log.info("【博力威】给设备{}发送{},查询整柜情况", device.getMac(), data);
            if (!DeviceControlAPI.remoteControlRaw(SpecialProduct.BOLIWEI_CABINET_PK, device.getGizDid(), data, null)) {
                log.info("【博力威】给设备{}发送{}，云端返回失败！！！", device.getMac(), data);
                LeaseException.throwSystemException(LeaseExceEnums.SEND_CMD_FAIL);
            }

            //写入kafka,推送指令
            DeviceCommandLogDto log = new DeviceCommandLogDto();
            Date nowDate = new Date();
            log.setCabinetMac(device.getMac());
            log.setCtime(nowDate);
            log.setCabinetType(1);
            log.setFrom(CabinetAndrProtocolFrom.BACKEND_JS.getType());
            log.setOrderType("整柜的状态");
            log.setDataInfo(data);
            cabinetControlLogUtil.cabinetControlLog(log);

        }
        for (int i = 0; i < 200; i++) {
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            JSONObject doorsJson = redisService.getDoors(device.getMac());
            if (doorsJson == null) {
                continue;
            }
            Date status_time = doorsJson.getDate("status_time");
            if (status_time == null || status_time.getTime() < sendTime) {
                continue;
            }
            return JSONObject.toJavaObject(doorsJson, BoliweiStateRParam.class);
        }

        LeaseException.throwSystemException(LeaseExceEnums.SEND_CMD_TIMEOUT);
        return null;
    }

    /**
     * 2
     * @param cabinetDevice
     * @param doorNo
     * @param battery_chip_realtime_highest_temperature
     * @return
     */

    /**
     * 2.0 柜子整柜查询的时候柜子上报柜子中电池的电芯的最高的温度
     *
     * @param cabinetDevice
     * @param fullCabinetDoorData
     * @return
     */
    @Override
    public boolean updateCabinetDoorBatteryTempture(Device cabinetDevice, FullCabinetDoorData fullCabinetDoorData) {
        Integer doorNo = fullCabinetDoorData.getDoorNo();
        String barSn = fullCabinetDoorData.getSn();
        Integer battery_chip_realtime_highest_temperature = fullCabinetDoorData.getBattery_chip_realtime_highest_temperature();
        DeviceExtCabinetDoor deviceExtCabinetDoor = getDeviceExtCabinetDoor(cabinetDevice.getMac(), doorNo);
        boolean result = false;
        if (Objects.isNull(deviceExtCabinetDoor)) {
            deviceExtCabinetDoor = new DeviceExtCabinetDoor();
            deviceExtCabinetDoor.setMac(cabinetDevice.getMac());
            deviceExtCabinetDoor.setSerial(doorNo);
            deviceExtCabinetDoor.setName(cabinetDevice.getName());
            deviceExtCabinetDoor.setBatteryChipHighestTempture(battery_chip_realtime_highest_temperature);
            deviceExtCabinetDoor.setUtime(new Date());
            result = insert(deviceExtCabinetDoor);
        } else {
            if (Objects.nonNull(battery_chip_realtime_highest_temperature)) {
                if (!battery_chip_realtime_highest_temperature.equals(deviceExtCabinetDoor.getBatteryChipHighestTempture())) {
                    deviceExtCabinetDoor.setBatteryChipHighestTempture(battery_chip_realtime_highest_temperature);
                    deviceExtCabinetDoor.setUtime(new Date());
                    result = updateDeviceExtCabinetDoor(deviceExtCabinetDoor);
                }
            }
        }

        return result;
    }


    /**
     * 上报整柜信息中，查询有无需要禁用预警的电池
     *
     * @param stateRParam
     * @param device
     */
    @Override
    public void cabinetReportAllDoorInfo(Device device, BoliweiStateRParam stateRParam) {
        try {
            if (Objects.isNull(stateRParam)) {
                logger.error("柜子整柜查询上报有问题!!!业务后台无法解析");
                return;
            }
            List<BoliweiStateRParam.Door> doors = stateRParam.getDoors();

            String cabinetMac = device.getMac();
            String cabinetName = device.getName();
            List<BatteryUpdateDto> mBatUpdateDtoList = new ArrayList<>();

            BoliweiCtrlDoorStateRParam boliweiCtrlDoorStateRParam = new BoliweiCtrlDoorStateRParam();
            List<BoliweiCtrlDoorStateRParam.Doors> doorsList = new ArrayList<>();
            List<OperationRecord> operationRecordChargelist = new ArrayList<>();
            for (BoliweiStateRParam.Door door : doors) {
                String barSn = door.getSn();
                Integer doorNo = door.getIndex();
                Integer electricity = door.getEnergy_left().intValue();

                BatteryUpdateDto batteryUpdateDto = new BatteryUpdateDto();
                boolean isDisenble = false;
                if (StringUtils.isEmpty(barSn) || "null".equals(barSn)) {
                    batteryUpdateDto.setBarCode("--");
                } else {
                    batteryUpdateDto.setBarCode(barSn);
                    batteryUpdateDto.setCabinetIndex(doorNo);
                    batteryUpdateDto.setOrderNo("--");
                    batteryUpdateDto.setRemark("整柜查询上报");
                    batteryUpdateDto.setBatteryStatus(BatteryStatus.SERVICE_CABINET.getCode());
                    batteryUpdateDto.setSource(BatterySourceEnums.CABINET_REPORT.getCode());
                    mBatUpdateDtoList.add(batteryUpdateDto);

                    if (redisService.containWarningDevice(door.getSn())) {
                        logger.warn("发现柜子上报，预警电池需处理：{}", door.getSn());
                        //缓存中，有该电池，则禁用仓门，且发送断电指令
                        isDisenble = true;//确认要禁用断电
                        //禁用仓门记录
                        OperationRecord operationRecord = new OperationRecord();
                        operationRecord.setCtime(new Date());
                        operationRecord.setMac(device.getMac());
                        operationRecord.setSno(device.getSno());
                        operationRecord.setReason("预警电池禁仓");
                        operationRecord.setType(OperationRecordType.PROHIBIT.getCode());
                        operationRecord.setName(device.getName());
                        operationRecord.setSerial(door.getIndex());
                        operationRecord.setBarCode(barSn);
                        operationRecordChargelist.add(operationRecord);

                        //0 = 关闭充电 1 = 开启充电   关闭充电记录
                        OperationRecord operationRecordCharge = new OperationRecord();
                        operationRecordCharge.setCtime(new Date());
                        operationRecordCharge.setMac(device.getMac());
                        operationRecordCharge.setSno(device.getSno());
                        operationRecordCharge.setReason("预警电池关闭充电");
                        operationRecordCharge.setType(OperationRecordType.CHARGE_OFF.getCode());
                        operationRecordCharge.setName(device.getName());
                        operationRecordCharge.setSerial(door.getIndex());
                        operationRecordCharge.setBarCode(barSn);
                        operationRecordChargelist.add(operationRecordCharge);

                        //处理完成之后，暂不删除该缓存，待上报禁用成功之后，再操作删除
                        CtrlDoorChargeParam chargeParam = new CtrlDoorChargeParam();
                        chargeParam.setCfg_type(BoliweiCtrlDoorStateRParamCfgType.CHARGE.getType());
                        chargeParam.setCtrl_type(DeviceCabinetDoorChargeEnableStatus.DISABLE_CHARGE.getCode());
                        chargeParam.setIdx(door.getIndex());
                        boliweiCtrlService.controlCabinetDoorStopCharging(device, chargeParam);

                        boliweiCtrlDoorStateRParam.setCtrl_type(DeviceCabinetDoorEnableStatus.DISABLE.getCode());
                        boliweiCtrlDoorStateRParam.setCfg_type(BoliweiCtrlDoorStateRParamCfgType.SET_DOOR.getType());

                        BoliweiCtrlDoorStateRParam.Doors stateRDoor = new BoliweiCtrlDoorStateRParam.Doors();
                        stateRDoor.setIdx(door.getIndex());
                        stateRDoor.setStat(DeviceCabinetDoorEnableStatus.DISABLE.getCode());
                        doorsList.add(stateRDoor);

                        //删除监控的缓存电池条码
                        boolean isDelRedis = redisService.deleteWarningDevice(door.getSn());
                        log.warn("删除缓存电池条码：{}", isDelRedis);
                    }
                }
                DeviceExtCabinetDoor deviceExtCabinetDoor = new DeviceExtCabinetDoor();
                deviceExtCabinetDoor.setMac(cabinetMac);
                deviceExtCabinetDoor.setSerial(doorNo);
                deviceExtCabinetDoor.setName(cabinetName);
                deviceExtCabinetDoor.setUtime(new Date());
                deviceExtCabinetDoor.setBarsnOperation(BarsnOperation.QUERY_ALL_CABINET.getDesc());
                //设置版本号
                if(Objects.nonNull(door.getBox_ver())) {
                    deviceExtCabinetDoor.setVer(Double.valueOf(door.getBox_ver()).intValue());
                }else {
                    deviceExtCabinetDoor.setVer(0);
                }
                if(Objects.nonNull(door.getBattery_lock())) {
                    //保存电池锁状态
                    deviceExtCabinetDoor.setBatteryLock(door.getBattery_lock());
                }
                if(Objects.nonNull(door.getStroke_lock())) {
                    //保存行程开关锁状态
                    deviceExtCabinetDoor.setStrokeLock(door.getStroke_lock());
                }
                if(Objects.nonNull(door.getDoor_lock())) {
                    //保存单元仓门锁状态
                    deviceExtCabinetDoor.setDoorLock(door.getDoor_lock());
                }


                if (isDisenble) {//是否禁用和禁止充电
                    deviceExtCabinetDoor.setDoorEnable(DeviceCabinetDoorEnableStatus.DISABLE.getCode());
                    deviceExtCabinetDoor.setChargeEnable(false);
                    boliweiCtrlDoorStateRParam.setCtrl_type(DeviceCabinetDoorEnableStatus.DISABLE.getCode());
                }
                if (electricity > 0 && (StringUtils.isEmpty(barSn) || "null".equals(barSn))) {
                    deviceExtCabinetDoor.setBarSn("有电池,无法读取条码!");
                } else if (StringUtils.isNotEmpty(barSn) && !"null".equals(barSn)) {
                    deviceExtCabinetDoor.setBarSn(barSn);
                } else {
                    deviceExtCabinetDoor.setBarSn("--");
                }
                deviceExtCabinetDoor.setElectricity(electricity);
                deviceExtCabinetDoor.setIsDeleted(DeleteStatus.NOT_DELETED.getCode());
                updateCabinetDoorBatteryInfo(deviceExtCabinetDoor);
            }

            if (doorsList.size() > 0) {
                boliweiCtrlDoorStateRParam.setDoors(doorsList);

                boliweiCtrlService.sendDisenbleCabinetDoors(device, boliweiCtrlDoorStateRParam);
            }
            if (operationRecordChargelist.size() > 0) {
                operationRecordService.insertBatch(operationRecordChargelist);
            }
            CabinetReportBatDto cabinetReportBatDto = new CabinetReportBatDto();
            cabinetReportBatDto.setCabinetMac(cabinetMac);
            cabinetReportBatDto.setBatteryUpdateDtoList(mBatUpdateDtoList);
            //增加一个异步处理
            this.updateDoorDisableLog(device,stateRParam);
            boliweiCtrlService.commintBatteryWarehouse(cabinetReportBatDto);
        } catch (Exception ex) {
            logger.warn("整柜数据上报,操作异常：{}", ex);
        }
    }

    public void updateDoorDisableLog(Device device, BoliweiStateRParam stateRParam){
        try {
            logger.info("整柜上报，禁仓回访查询={}",device.getMac());
            List<BoliweiStateRParam.Door> doors = stateRParam.getDoors();

            String cabinetMac = device.getMac();
            BoliweiCtrlDoorStateRParam boliweiCtrlDoorStateRParam = new BoliweiCtrlDoorStateRParam();
            List<BoliweiCtrlDoorStateRParam.Doors> doorsList = new ArrayList<>();
            List<OperationRecord> operationRecordChargelist = new ArrayList<>();
            Calendar calendar = Calendar.getInstance();
            calendar.add(Calendar.MINUTE,-10);
            Date endTime =calendar.getTime();
            //查询当前柜子的禁仓回访记录
            List<DeviceExtCabinetDoorDisableLog> list = deviceExtCabinetDoorDisableLogService.getDeviceExtCabinetDoor(cabinetMac);
            logger.warn("查询当前柜子的禁仓回访记录:{},endTime:{}",JSONObject.toJSONString(list),endTime.getTime());
            if(!CommonUtil.isNullOrEmpty(list)){
                for (DeviceExtCabinetDoorDisableLog disableLog :list){
                    //增加下时间判断
                    if(disableLog.getUtime().getTime()<endTime.getTime()) {
                        for (BoliweiStateRParam.Door door : doors) {
                            String barSn = door.getSn();
                            if (StringUtils.isEmpty(barSn) || "null".equals(barSn)) {
                                barSn = "--";
                            }
                            if (barSn.length()>10) {
                                //如果有匹配，就下发解除禁用指令
                                logger.info("禁仓回访，电池存在，准备检测条件，是否满足解除禁用" +
                                                "|条码={}|仓门={}|单元仓门锁={}|电池锁={}",
                                        door.getSn(),
                                        door.getIndex(),
                                        door.getDoor_lock(),
                                        door.getStroke_lock(),
                                        door.getBattery_lock()
                                );
                                if (door.getDoor_lock().equals(1)) {
                                    //单元仓门锁状态    0=已关上    1=已打开
                                    logger.warn("禁仓回访，条码={}|仓门={},单元仓门锁已打开", door.getSn(), door.getIndex());
                                    continue;
                                }
                                if (door.getStroke_lock().equals(1)) {
                                    //行程开关锁状态  0=已锁上    1=已打开
                                    logger.warn("禁仓回访，条码={}|仓门={},行程开关已打开", door.getSn(), door.getIndex());
                                    continue;
                                }
                                if (door.getBattery_lock().equals(1)) {
                                    //电池锁状态    0=已锁上    1=已打开
                                    logger.warn("禁仓回访，条码={}|仓门={},电池锁已打开,", door.getSn(), door.getIndex());
                                    continue;
                                }
                                //全部条件满足，发送解除禁仓，恢复充电指令

                                OperationRecord operationRecord = new OperationRecord();
                                operationRecord.setCtime(new Date());
                                operationRecord.setMac(device.getMac());
                                operationRecord.setSno(device.getSno());
                                operationRecord.setReason("系统自动解除禁仓");
                                operationRecord.setType(OperationRecordType.ENABLE.getCode());
                                operationRecord.setName(device.getName());
                                operationRecord.setSerial(door.getIndex());
                                operationRecord.setBarCode(barSn);
                                operationRecordChargelist.add(operationRecord);

                                //0 = 关闭充电 1 = 开启充电   关闭充电记录
                                OperationRecord operationRecordCharge = new OperationRecord();
                                operationRecordCharge.setCtime(new Date());
                                operationRecordCharge.setMac(device.getMac());
                                operationRecordCharge.setSno(device.getSno());
                                operationRecordCharge.setReason("系统自动开启充电");
                                operationRecordCharge.setType(OperationRecordType.CHARGE_OPEN.getCode());
                                operationRecordCharge.setName(device.getName());
                                operationRecordCharge.setSerial(door.getIndex());
                                operationRecord.setBarCode(barSn);
                                operationRecordChargelist.add(operationRecordCharge);

                                //处理完成之后，暂不删除该缓存，待上报禁用成功之后，再操作删除
                                CtrlDoorChargeParam chargeParam = new CtrlDoorChargeParam();
                                chargeParam.setCfg_type(BoliweiCtrlDoorStateRParamCfgType.CHARGE.getType());
                                chargeParam.setCtrl_type(DeviceCabinetDoorChargeEnableStatus.ENABLE_CHARGE.getCode());
                                chargeParam.setIdx(door.getIndex());
                                //控制柜子单元仓的充电和停止充电的功能
                                logger.info("整柜上报，回访禁仓，下发开启充电指令={}", JSONObject.toJSONString(chargeParam));
                                boliweiCtrlService.controlCabinetDoorStopCharging(device, chargeParam);

                                boliweiCtrlDoorStateRParam.setCtrl_type(DeviceCabinetDoorEnableStatus.ENABLE.getCode());
                                boliweiCtrlDoorStateRParam.setCfg_type(BoliweiCtrlDoorStateRParamCfgType.SET_DOOR.getType());
                                BoliweiCtrlDoorStateRParam.Doors stateRDoor = new BoliweiCtrlDoorStateRParam.Doors();
                                stateRDoor.setIdx(door.getIndex());
                                stateRDoor.setStat(DeviceCabinetDoorEnableStatus.ENABLE.getCode());
                                doorsList.add(stateRDoor);
                            }
                        }
                        disableLog.setIsDelete(1);
                    }
                }

                if (doorsList.size() > 0) {
                    boliweiCtrlDoorStateRParam.setDoors(doorsList);
                    logger.info("整柜上报，回访禁仓，下发解除禁仓指令={}",JSONObject.toJSONString(boliweiCtrlDoorStateRParam));
                    boliweiCtrlService.sendDisenbleCabinetDoors(device, boliweiCtrlDoorStateRParam);
                }
                if (operationRecordChargelist.size() > 0) {
                    operationRecordService.insertBatch(operationRecordChargelist);
                }
                deviceExtCabinetDoorDisableLogService.updateBatchById(list);
            }
        }catch (Exception ex){
            logger.error("整柜上报，回访禁仓电池异常,{}",ex);

        }
    }
    @Override
    public String remandBarcodeWarning(Device device, BoliweiCtrlResponseParam param) {
        //TODO 监控要禁仓的条码电池 2020-3-14 22:22:17
        String prohibitBarCode = null;

        /*//0 禁用  1启用指定条码  2 启用模糊匹配条码  3启用匹配开头条码 4启用匹配结尾条码 99以上 全部规则
        Integer enableProhibitBarCode = SysConfigUtils.get(CommonSystemConfig.class).getProhibitBarCodeEnable();
        //是否启用城市禁用匹配规则 0 禁用  1启用
        Integer enableProhibitBarCodeCity = SysConfigUtils.get(CommonSystemConfig.class).getProhibitBarCodeCityEnable();

        if(enableProhibitBarCode>0){
            //启用之后，查询所属区域，判断城市区域
            DeviceLaunchArea deviceLaunchArea= deviceLaunchAreaService.getLaunchAreaInfoById(device.getLaunchAreaId());
            String city=null;
            String cityarea = null;
            boolean prohibitBarCodecity =false;
            boolean prohibitBarCodecityarea=false;
            if (Objects.nonNull(deviceLaunchArea.getCity())) {
                city = deviceLaunchArea.getCity();
                prohibitBarCodecity = FindBarCodeUtils.findBarcodeTocity(city);
            }
            if (Objects.nonNull(deviceLaunchArea.getArea())) {
                cityarea = deviceLaunchArea.getArea();
                prohibitBarCodecityarea = FindBarCodeUtils.findBarcodeTocityarea(cityarea);
            }
            //获取配置地区区域
            if(enableProhibitBarCodeCity>0){
                if(prohibitBarCodecity==true && prohibitBarCodecityarea==true){
                    if(enableProhibitBarCode ==1){
                        prohibitBarCode = FindBarCodeUtils.findBarcode(param.getSn());
                    }else if(enableProhibitBarCode ==2){
                        //启用模糊匹配规则
                        prohibitBarCode = FindBarCodeUtils.containsBarcode(param.getSn());
                    }else if(enableProhibitBarCode ==3){
                        //3启用匹配开头条码
                        prohibitBarCode = FindBarCodeUtils.startsWithBarcode(param.getSn());
                    }else if(enableProhibitBarCode ==4){
                        //4启用匹配结尾条码
                        prohibitBarCode = FindBarCodeUtils.endsWithBarcode(param.getSn());
                    }else if (enableProhibitBarCode>99){
                        //启用全部规则
                        prohibitBarCode = FindBarCodeUtils.findBarcode(param.getSn());
                        if(prohibitBarCode==null){
                            prohibitBarCode = FindBarCodeUtils.containsBarcode(param.getSn());
                            if(prohibitBarCode==null){
                                prohibitBarCode = FindBarCodeUtils.startsWithBarcode(param.getSn());
                                if(prohibitBarCode==null){
                                    prohibitBarCode = FindBarCodeUtils.endsWithBarcode(param.getSn());
                                }
                            }
                        }
                    }else{
                        prohibitBarCode = FindBarCodeUtils.findBarcode(param.getSn());
                    }
                }
            }else{
                if(enableProhibitBarCode ==1){
                    prohibitBarCode = FindBarCodeUtils.findBarcode(param.getSn());
                }else if(enableProhibitBarCode ==2){
                    //启用模糊匹配规则
                    prohibitBarCode = FindBarCodeUtils.containsBarcode(param.getSn());
                }else if(enableProhibitBarCode ==3){
                    //3启用匹配开头条码
                    prohibitBarCode = FindBarCodeUtils.startsWithBarcode(param.getSn());
                }else if(enableProhibitBarCode ==4){
                    //4启用匹配结尾条码
                    prohibitBarCode = FindBarCodeUtils.endsWithBarcode(param.getSn());
                }else if (enableProhibitBarCode>99){
                    //启用全部规则
                    prohibitBarCode = FindBarCodeUtils.findBarcode(param.getSn());
                    if(prohibitBarCode==null){
                        prohibitBarCode = FindBarCodeUtils.containsBarcode(param.getSn());
                        if(prohibitBarCode==null){
                            prohibitBarCode = FindBarCodeUtils.startsWithBarcode(param.getSn());
                            if(prohibitBarCode==null){
                                prohibitBarCode = FindBarCodeUtils.endsWithBarcode(param.getSn());
                            }
                        }
                    }
                }else{
                    prohibitBarCode = FindBarCodeUtils.findBarcode(param.getSn());
                }
            }
            logger.info("自动禁仓配置情况|" +
                    "启用规则="+enableProhibitBarCode+"|" +
                    "城市规则="+enableProhibitBarCodeCity+","+city+"="+prohibitBarCodecity+","+cityarea+"="+prohibitBarCodecityarea+"|" +
                    "匹配条码="+prohibitBarCode);
        }*/

        if (redisService.containWarningDevice(param.getSn())) {
            BoliweiCtrlDoorStateRParam boliweiCtrlDoorStateRParam = new BoliweiCtrlDoorStateRParam();
            List<BoliweiCtrlDoorStateRParam.Doors> doorsList = new ArrayList<>();
            List<OperationRecord> operationRecordChargelist = new ArrayList<>();
            String barSn = param.getSn();
            Integer doorNo = param.getIndex();

            BatteryUpdateDto batteryUpdateDto = new BatteryUpdateDto();
            logger.warn("发现柜子上报，预警电池需处理：{}", param.getSn());
            //缓存中，有该电池，则禁用仓门，且发送断电指令
            //禁用仓门记录
            OperationRecord operationRecord = new OperationRecord();
            operationRecord.setCtime(new Date());
            operationRecord.setMac(device.getMac());
            operationRecord.setSno(device.getSno());
            operationRecord.setReason("预警电池禁仓");
            operationRecord.setType(OperationRecordType.PROHIBIT.getCode());
            operationRecord.setName(device.getName());
            operationRecord.setSerial(doorNo);
            operationRecord.setBarCode(barSn);
            operationRecordChargelist.add(operationRecord);

            //0 = 关闭充电 1 = 开启充电   关闭充电记录
            OperationRecord operationRecordCharge = new OperationRecord();
            operationRecordCharge.setCtime(new Date());
            operationRecordCharge.setMac(device.getMac());
            operationRecordCharge.setSno(device.getSno());
            operationRecordCharge.setReason("预警电池关闭充电");
            operationRecordCharge.setType(OperationRecordType.CHARGE_OFF.getCode());
            operationRecordCharge.setName(device.getName());
            operationRecordCharge.setSerial(param.getIndex());
            operationRecordCharge.setBarCode(barSn);
            operationRecordChargelist.add(operationRecordCharge);

            //处理完成之后，暂不删除该缓存，待上报禁用成功之后，再操作删除
            CtrlDoorChargeParam chargeParam = new CtrlDoorChargeParam();
            chargeParam.setCfg_type(BoliweiCtrlDoorStateRParamCfgType.CHARGE.getType());
            chargeParam.setCtrl_type(DeviceCabinetDoorChargeEnableStatus.DISABLE_CHARGE.getCode());
            chargeParam.setIdx(param.getIndex());
            //下发关闭充电
            boliweiCtrlService.controlCabinetDoorStopCharging(device, chargeParam);

            boliweiCtrlDoorStateRParam.setCtrl_type(DeviceCabinetDoorEnableStatus.DISABLE.getCode());
            boliweiCtrlDoorStateRParam.setCfg_type(BoliweiCtrlDoorStateRParamCfgType.SET_DOOR.getType());
            BoliweiCtrlDoorStateRParam.Doors stateRDoor = new BoliweiCtrlDoorStateRParam.Doors();
            stateRDoor.setIdx(param.getIndex());
            stateRDoor.setStat(DeviceCabinetDoorEnableStatus.DISABLE.getCode());
            doorsList.add(stateRDoor);

            //删除监控的缓存电池条码
            boolean isDelRedis = redisService.deleteWarningDevice(param.getSn());
            log.warn("删除缓存电池条码：{}", isDelRedis);
            //下发禁用仓门
            boliweiCtrlDoorStateRParam.setDoors(doorsList);
            boliweiCtrlService.sendDisenbleCabinetDoors(device, boliweiCtrlDoorStateRParam);
            //下发完指令后，插入操作记录
            operationRecordService.insertBatch(operationRecordChargelist);
            //更新快照
            DeviceExtCabinetDoor deviceExtCabinetDoor = new DeviceExtCabinetDoor();
            deviceExtCabinetDoor.setMac(device.getMac());
            deviceExtCabinetDoor.setSerial(doorNo);
            deviceExtCabinetDoor.setName(device.getName());
            deviceExtCabinetDoor.setUtime(new Date());
            deviceExtCabinetDoor.setBarsnOperation(BarsnOperation.RETURN_ORDER_SOURCE.getDesc());
            deviceExtCabinetDoor.setDoorEnable(DeviceCabinetDoorEnableStatus.DISABLE.getCode());
            deviceExtCabinetDoor.setChargeEnable(false);
            deviceExtCabinetDoor.setBarSn(barSn);
            deviceExtCabinetDoor.setIsDeleted(DeleteStatus.NOT_DELETED.getCode());
            updateCabinetDoorBatteryInfo(deviceExtCabinetDoor);
        }else {
            //启用之后，查询所属区域，判断城市区域
            DeviceLaunchArea deviceLaunchArea= deviceLaunchAreaService.getLaunchAreaInfoById(device.getLaunchAreaId());
            DeviceExtDisabelConfig deviceExtDisabelConfig =  deviceExtDisabelConfigService.getBarCode(param.getSn());
            if(Objects.nonNull(deviceExtDisabelConfig)){
                prohibitBarCode=deviceExtDisabelConfig.getBarCode();
            }
            if (Objects.nonNull(prohibitBarCode)) {
                List<OperationRecord> operationRecordChargelist = new ArrayList<>();
                String barSn = param.getSn();
                Integer doorNo = param.getIndex();
                if(Objects.nonNull(deviceExtDisabelConfig.getCity())){//判断配置城市不为空
                    if(Objects.isNull(deviceLaunchArea)){
                        return prohibitBarCode;
                    }
                    if(Objects.isNull(deviceLaunchArea.getCity())){
                        return prohibitBarCode;
                    }

                    if(Objects.nonNull(deviceExtDisabelConfig.getArea())){//判断配置区域不为空
                        if(Objects.isNull(deviceLaunchArea.getArea())){
                            return prohibitBarCode;
                        }
                        //此处判断城市和区域匹配
                        if(!deviceExtDisabelConfig.getCity().equals(deviceLaunchArea.getCity()) ){
                            return prohibitBarCode;
                        }
                        if(!deviceExtDisabelConfig.getArea().equals(deviceLaunchArea.getArea())) {
                            return prohibitBarCode;
                        }
                    }else{
                        //此处只判断城市
                        if(!deviceExtDisabelConfig.getCity().equals(deviceLaunchArea.getCity())){
                            //匹配不同就跳出
                            return prohibitBarCode;
                        }
                    }
                }
                logger.warn("发现柜子上报，问题电池需处理：{}", param.getSn());
                //缓存中，有该电池，则禁用仓门，且发送断电指令
                //禁用仓门记录
                OperationRecord operationRecord = new OperationRecord();
                operationRecord.setCtime(new Date());
                operationRecord.setMac(device.getMac());
                operationRecord.setSno(device.getSno());
                operationRecord.setReason(deviceExtDisabelConfig.getReason());
                operationRecord.setType(OperationRecordType.PROHIBIT.getCode());
                operationRecord.setName(device.getName());
                operationRecord.setSerial(doorNo);
                operationRecord.setBarCode(barSn);
                operationRecordChargelist.add(operationRecord);

                //0 = 关闭充电 1 = 开启充电   关闭充电记录
                OperationRecord operationRecordCharge = new OperationRecord();
                operationRecordCharge.setCtime(new Date());
                operationRecordCharge.setMac(device.getMac());
                operationRecordCharge.setSno(device.getSno());

                operationRecordCharge.setReason(deviceExtDisabelConfig.getReason());

                operationRecordCharge.setType(OperationRecordType.CHARGE_OFF.getCode());
                operationRecordCharge.setName(device.getName());
                operationRecordCharge.setSerial(param.getIndex());
                operationRecordCharge.setBarCode(barSn);
                operationRecordChargelist.add(operationRecordCharge);

                //处理完成之后，暂不删除该缓存，待上报禁用成功之后，再操作删除
                CtrlDoorChargeParam chargeParam = new CtrlDoorChargeParam();
                chargeParam.setCfg_type(BoliweiCtrlDoorStateRParamCfgType.CHARGE.getType());
                chargeParam.setCtrl_type(DeviceCabinetDoorChargeEnableStatus.DISABLE_CHARGE.getCode());
                chargeParam.setIdx(param.getIndex());
                //下发关闭充电
                boliweiCtrlService.controlCabinetDoorStopCharging(device, chargeParam);

                BoliweiCtrlDoorStateRParam boliweiCtrlDoorStateRParam = new BoliweiCtrlDoorStateRParam();
                List<BoliweiCtrlDoorStateRParam.Doors> doorsList = new ArrayList<>();
                BoliweiCtrlDoorStateRParam.Doors stateRDoor = new BoliweiCtrlDoorStateRParam.Doors();
                stateRDoor.setIdx(param.getIndex());
                stateRDoor.setStat(DeviceCabinetDoorEnableStatus.DISABLE.getCode());
                doorsList.add(stateRDoor);

                boliweiCtrlDoorStateRParam.setCtrl_type(DeviceCabinetDoorEnableStatus.DISABLE.getCode());
                boliweiCtrlDoorStateRParam.setCfg_type(BoliweiCtrlDoorStateRParamCfgType.SET_DOOR.getType());
                //下发禁用仓门
                boliweiCtrlDoorStateRParam.setDoors(doorsList);

                boliweiCtrlService.sendDisenbleCabinetDoors(device, boliweiCtrlDoorStateRParam);
                //下发完指令后，插入操作记录
                operationRecordService.insertBatch(operationRecordChargelist);
                //更新快照
                DeviceExtCabinetDoor deviceExtCabinetDoor = new DeviceExtCabinetDoor();
                deviceExtCabinetDoor.setMac(device.getMac());
                deviceExtCabinetDoor.setSerial(doorNo);
                deviceExtCabinetDoor.setName(device.getName());
                deviceExtCabinetDoor.setUtime(new Date());
                deviceExtCabinetDoor.setBarsnOperation(BarsnOperation.RETURN_ORDER_SOURCE.getDesc());
                deviceExtCabinetDoor.setDoorEnable(DeviceCabinetDoorEnableStatus.DISABLE.getCode());
                deviceExtCabinetDoor.setChargeEnable(false);
                deviceExtCabinetDoor.setBarSn(barSn);
                deviceExtCabinetDoor.setIsDeleted(DeleteStatus.NOT_DELETED.getCode());
                updateCabinetDoorBatteryInfo(deviceExtCabinetDoor);

                deviceExtDisabelConfig.setIsDisable(1);
                deviceExtDisabelConfig.updateById();
            }
        }
        return prohibitBarCode;
    }

    /**
     * 2.0 柜子上报柜子仓门里面电池信息的快照，此数据和柜门管理是实时同步的
     *
     * @param cabinet2DoorCaptureShot
     */
    @Override
    public void updateCabinet2DoorCaptureShot(Device cabinetDevice, Cabinet2DoorCaptureShot cabinet2DoorCaptureShot) {
        Integer capture_shot_transformatioin_type = cabinet2DoorCaptureShot.getCapture_shot_transformatioin_type();
        List<Cabinet2DoorCaptureShot.Door> doors = cabinet2DoorCaptureShot.getDoors();
        if (CaptureShotTransformatioinType.all_cabinet_door_status.getType().equals(capture_shot_transformatioin_type)) {
            for (int i = 0; i < doors.size(); i++) {
                Cabinet2DoorCaptureShot.Door doorInfo = doors.get(i);
                String batterySn = doorInfo.getSn();
                Integer bar_energy_left = doorInfo.getBar_energy_left();//电池电量
                Integer door_no = doorInfo.getDoor_no(); //仓门
                boolean if_door_open = doorInfo.isIf_door_open(); //仓门是否打开
                boolean if_has_battery = doorInfo.isIf_has_battery();//是否有电池

                DeviceExtCabinetDoor deviceExtCabinetDoor = new DeviceExtCabinetDoor();
                deviceExtCabinetDoor.setMac(cabinetDevice.getMac());
                deviceExtCabinetDoor.setSerial(door_no);
                deviceExtCabinetDoor.setElectricity(bar_energy_left);


                if (StringUtils.isEmpty(batterySn) || "null".equals(batterySn)) {
                    if (if_has_battery) {
                        batterySn = "有电池,无法读取条码";
                    } else {
                        batterySn = "无电池信息,柜子不应该上报!";
                    }
                } else {
                    deviceExtCabinetDoor.setBarSn(batterySn);
                }
                deviceExtCabinetDoor.setDoor_if_open(if_door_open);
                deviceExtCabinetDoor.setIsDeleted(DeleteStatus.NOT_DELETED.getCode());
                updateCabinetDoorBatteryInfo(deviceExtCabinetDoor);
            }
        } else if (CaptureShotTransformatioinType.single_cabient_door_status.getType().equals(capture_shot_transformatioin_type)) {
            for (int i = 0; i < doors.size(); i++) {
                Cabinet2DoorCaptureShot.Door doorInfo = doors.get(i);

                String batterySn = doorInfo.getSn();
                Integer bar_energy_left = doorInfo.getBar_energy_left();//电池电量
                Integer door_no = doorInfo.getDoor_no(); //仓门
                boolean if_cabinet_rental_battery = doorInfo.isIf_cabinet_rental_battery();
                Integer opt_battery_type = doorInfo.getOpt_battery_type();
                String opt_order_no_or_password = doorInfo.getOpt_order_no_or_password();
                boolean if_has_battery = doorInfo.isIf_has_battery();//是否有电池
                boolean if_door_open = doorInfo.isIf_door_open(); //仓门是否打开

                DeviceExtCabinetDoor deviceExtCabinetDoor = new DeviceExtCabinetDoor();
                deviceExtCabinetDoor.setMac(cabinetDevice.getMac());
                deviceExtCabinetDoor.setSerial(door_no);
                deviceExtCabinetDoor.setElectricity(bar_energy_left);

                if (if_has_battery) {
                    if (StringUtils.isEmpty(batterySn) || "null".equals(batterySn)) {
                        batterySn = "有电池,无法读取电池条码";
                    }
                }

                if (if_cabinet_rental_battery) {
                    deviceExtCabinetDoor.setBarSn("--");
                } else {
                    deviceExtCabinetDoor.setBarSn(batterySn);
                }
                deviceExtCabinetDoor.setBarsnOptType(opt_battery_type);
                deviceExtCabinetDoor.setBarsnOperation(opt_order_no_or_password);
                deviceExtCabinetDoor.setDoor_if_open(if_door_open);
                deviceExtCabinetDoor.setIsDeleted(DeleteStatus.NOT_DELETED.getCode());
                updateCabinetDoorBatteryInfo(deviceExtCabinetDoor);
            }
        }

    }

    @Override
    public List<DeviceExtCabinetDoor> getUnDeletedCabinetDoorListByCabinetMac(String cabinetMac) {
        EntityWrapper<DeviceExtCabinetDoor> doorEntityWrapper = new EntityWrapper<>();
        doorEntityWrapper.eq("mac", cabinetMac)
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());

        return selectList(doorEntityWrapper);
    }


    @Override
    public void checkRemoveDontUseCabinetDoor(Device cabinetDevice, List<Integer> querAllCabinetdoorNoList) {
        String cabinetMac = cabinetDevice.getMac();
        List<DeviceExtCabinetDoor> cabinetDoorList = getUnDeletedCabinetDoorListByCabinetMac(cabinetMac);
        if (cabinetDoorList.size() > querAllCabinetdoorNoList.size()) {
            for (int i = 0; i < cabinetDoorList.size(); i++) {
                DeviceExtCabinetDoor deviceExtCabinetDoor = cabinetDoorList.get(i);
                deviceExtCabinetDoor.setIsDeleted(DeleteStatus.DELETED.getCode());
                deviceExtCabinetDoor.setUtime(new Date());
                EntityWrapper<DeviceExtCabinetDoor> entityWrapper = new EntityWrapper<DeviceExtCabinetDoor>();
                entityWrapper.eq("mac", deviceExtCabinetDoor.getMac())
                        .eq("serial", deviceExtCabinetDoor.getSerial());
                update(deviceExtCabinetDoor, entityWrapper);
            }

            for (int i = 0; i < querAllCabinetdoorNoList.size(); i++) {
                Integer doorNo = querAllCabinetdoorNoList.get(i);
                DeviceExtCabinetDoor deviceExtCabinetDoor = getDeviceExtCabinetDoor(cabinetMac, doorNo);
                if (Objects.nonNull(deviceExtCabinetDoor)) {
                    deviceExtCabinetDoor.setIsDeleted(DeleteStatus.NOT_DELETED.getCode());
                    deviceExtCabinetDoor.setUtime(new Date());
                    EntityWrapper<DeviceExtCabinetDoor> entityWrapper = new EntityWrapper<DeviceExtCabinetDoor>();
                    entityWrapper.eq("mac", deviceExtCabinetDoor.getMac())
                            .eq("serial", deviceExtCabinetDoor.getSerial());
                    update(deviceExtCabinetDoor, entityWrapper);

                }
            }

        }
    }

    @Override
    public List<Object> getDoorVersion() {
        List<Object> doorVersions = deviceExtCabinetDoorDao.getDoorVersion();
        return doorVersions;
    }

    @Override
    public List<DeviceExtCabinetDoor> testBarCode() {
        return deviceExtCabinetDoorDao.getDoorBarcode();
    }

    /**
     * 柜子版本上报，根据柜子mac、ruleSno修改升级记录,如果是单元仓升级，记录升级失败/成功单元仓数
     * @param mac
     * @param ruleSno
     */
    private void updateRuleUpgradeRecord(String mac, CabinetAndrDoorDto cabinetAndrDoorDto){
        String ruleSno = cabinetAndrDoorDto.getRule_sno();
        if(Objects.nonNull(ruleSno)){   // ruleSno 不为空更新升级记录
            List<CabinetAndrDoorInfo> doorInfoList = cabinetAndrDoorDto.getDoors();
            logger.info("柜子mac：{}，apk版本：{}，消防版固件版本：{}，水泵版的版本号：{}，ruleSno：{}", mac,cabinetAndrDoorDto.getApk_version(), cabinetAndrDoorDto.getFire_dev_ver(), cabinetAndrDoorDto.getPump_dev_ver(), ruleSno);
            OtaRuleUpgradeRecord record = otaRuleUpgradeRecordService.selectOne(new EntityWrapper<OtaRuleUpgradeRecord>()
                    .eq("cabinet_mac", mac)
                    .eq("rule_sno", ruleSno));
            if(Objects.nonNull(record)){
                OtaPackage otaPackage = otaPackageService.selectById(record.getOtaPackageId());
                if (OtapackageType.DOOR_FIRMWARE.getType().equals(otaPackage.getType())) {//单元仓固件
                    int successDoor = 0,failDoor = 0;
                    for (int j = 0; j < doorInfoList.size(); j++) {
                        if (doorInfoList.get(j).getVer().equals(Integer.valueOf(otaPackage.getVersion()))) {
                            record.setUpgradeStatus(OtaUpgradeStatus.SUCCESS.getType());
                            record.setUtime(new Date());
                            successDoor ++;
                        } else {
                            failDoor++;
                        }
                    }
                    record.setSuccessDoor(successDoor);
                    record.setFailDoor(failDoor);
                    if(successDoor <= 0){
                        record.setUpgradeStatus(OtaUpgradeStatus.FAIL.getType());
                    }
                    record.updateById();
                } else if (OtapackageType.FIRE_SYS_FIRMWARE.getType().equals(otaPackage.getType())) {//消防固件
                    if (Objects.nonNull(cabinetAndrDoorDto.getFire_dev_ver())) {
                        if (cabinetAndrDoorDto.getFire_dev_ver().equals(Integer.valueOf(otaPackage.getVersion()))) {
                            record.setUpgradeStatus(OtaUpgradeStatus.SUCCESS.getType());
                            record.setUtime(new Date());
                            record.updateById();
                        } else {
                            record.setUpgradeStatus(OtaUpgradeStatus.FAIL.getType());
                            record.setUtime(new Date());
                            record.updateById();
                        }
                    }
                } else if (OtapackageType.CABINET_APK.getType().equals(otaPackage.getType())) {
                    if (Objects.nonNull(cabinetAndrDoorDto.getApk_version())) {
                        Integer deviceVersion = CabinetVersionUtils.getAndroidDevCodeVer(cabinetAndrDoorDto.getApk_version());
                        if (deviceVersion.equals(Integer.valueOf(otaPackage.getVersion()))) {
                            record.setUpgradeStatus(OtaUpgradeStatus.SUCCESS.getType());
                            record.setUtime(new Date());
                            record.updateById();
                        } else {
                            record.setUpgradeStatus(OtaUpgradeStatus.FAIL.getType());
                            record.setUtime(new Date());
                            record.updateById();
                        }
                    }
                } else if (OtapackageType.CABINET_PUMP_FIRMWARE.getType().equals(otaPackage.getType())) {
                    if (Objects.nonNull(cabinetAndrDoorDto.getPump_dev_ver())) {
                        if (cabinetAndrDoorDto.getPump_dev_ver().equals(Integer.valueOf(otaPackage.getVersion()))) {
                            record.setUpgradeStatus(OtaUpgradeStatus.SUCCESS.getType());
                            record.setUtime(new Date());
                            record.updateById();
                        } else {
                            record.setUpgradeStatus(OtaUpgradeStatus.FAIL.getType());
                            record.setUtime(new Date());
                            record.updateById();
                        }
                    }
                }

            }

        }

    }



}
