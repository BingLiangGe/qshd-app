package com.gizwits.lease.device.cabinet2.ota.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.lease.boliwei.BoliweiCtrlService;
import com.gizwits.lease.cabinet.enums.*;
import com.gizwits.lease.device.cabinet2.ota.dto.OtaPackageUpgradeNoticeDto;
import com.gizwits.lease.device.cabinet2.ota.dto.OtaRuleDto;
import com.gizwits.lease.device.cabinet2.ota.dto.OtaRuleQueryDto;
import com.gizwits.lease.device.cabinet2.ota.dto.RemoteControllerAndrCabinetDto;
import com.gizwits.lease.device.cabinet2.ota.entity.OtaPackage;
import com.gizwits.lease.device.cabinet2.ota.entity.OtaRule;
import com.gizwits.lease.cabinet2ota.dao.OtaRuleDao;
import com.gizwits.lease.device.cabinet2.ota.service.OtaPackageService;
import com.gizwits.lease.device.cabinet2.ota.service.OtaRuleService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.device.cabinet2.ota.entity.OtaRuleUpgradeRecord;
import com.gizwits.lease.device.cabinet2.ota.service.OtaRuleUpgradeRecordService;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceExtCabinetDoor;
import com.gizwits.lease.device.service.DeviceExtCabinetDoorService;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.util.RandomUtils;
import com.gizwits.lease.utils.CabinetVersionUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 2.0 柜子ota 升级包升级规则记录表 服务实现类
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-03-19
 */
@Service
public class OtaRuleServiceImpl extends ServiceImpl<OtaRuleDao, OtaRule> implements OtaRuleService {

    @Autowired
    BoliweiCtrlService boliweiCtrlService;

    @Autowired
    OtaPackageService otaPackageService;

    @Autowired
    DeviceService deviceService;
    @Autowired
    OtaRuleUpgradeRecordService otaRuleUpgradeRecordService;
    @Autowired
    DeviceExtCabinetDoorService deviceExtCabinetDoorService;

    @Override
    public boolean createOtaRule(OtaRuleDto otaRuleDto) {
        boolean flag = false;
        List<String> cityList = otaRuleDto.getCityList();
        Integer packageId = otaRuleDto.getOtaPackageId();
        Date beginTime = otaRuleDto.getBeginTime();
        Date endTime = otaRuleDto.getEndTime();
        Integer type = otaRuleDto.getOtaRuleType();
        List<String> cabinetMacLIst = otaRuleDto.getCabinetMacList();
        Integer forceType = otaRuleDto.getForceType();

        OtaPackage otaPackage = otaPackageService.getOtaPackageById(packageId);

        if (Objects.isNull(otaPackage)) {
            LeaseException.throwSystemException(LeaseExceEnums.OTAPACKAGE_DONT_EXISTS);
        }
        Integer otaPackageType = otaPackage.getType();
        Integer otaVersion = Integer.valueOf(otaPackage.getVersion());

        if (otaPackage.getStatus().equals(OtaPackageStatus.UNCHECK.getStatus())) {
            LeaseException.throwSystemException(LeaseExceEnums.OTAPACKAGE_UNCHECK);
        }

        String sno = String.valueOf(System.currentTimeMillis()) + "-" + RandomUtils.createRandomCharData(3);
        Date nowDate = new Date();
        ArrayList<OtaRuleUpgradeRecord> otaRuleUpgradeRecords = new ArrayList<>();
        if (OtaRuleType.CITY_CABINET.getType().equals(otaRuleDto.getOtaRuleType())) { //创建区域规则
            if (Objects.nonNull(cityList)) {
                for (int i = 0; i < cityList.size(); i++) {
                    String city = cityList.get(i);
                    flag = createOtaRule(sno, type, city, packageId, beginTime, endTime, "--", forceType);

                    // 插入升级记录
                    List<Device> devices = deviceService.selectList(new EntityWrapper<Device>()
                            .eq("city", city)
                            .eq("type", 1)
                            .eq("is_deleted", 0)
                            .eq("hw_ver", "v2")
                            .like("version","android"));
                    if (Objects.nonNull(devices)) {
                        devices.forEach(device -> {
                            if (OtaForceType.FORCE.getType().equals(forceType)){
                                OtaRuleUpgradeRecord record = setOtaRuleUpgradeRecord(device, nowDate, otaPackage, sno);
                                otaRuleUpgradeRecords.add(record);

                            } else {  //  比对版本，高版本升级
                                if(OtapackageType.CABINET_APK.getType().equals(otaPackageType)){ // 柜子apk
                                    int androidDevCodeVer = 0;
                                    if(Objects.nonNull(device.getVersion())){
                                        androidDevCodeVer = CabinetVersionUtils.getAndroidDevCodeVer(device.getVersion());
                                    }

                                    if(otaVersion > androidDevCodeVer){
                                        OtaRuleUpgradeRecord record = setOtaRuleUpgradeRecord(device, nowDate, otaPackage, sno);
                                        otaRuleUpgradeRecords.add(record);
                                    }

                                } else if (OtapackageType.DOOR_FIRMWARE.getType().equals(otaPackageType)) {
                                    List<DeviceExtCabinetDoor> deviceExtCabinetDoors = deviceExtCabinetDoorService.selectList(new EntityWrapper<DeviceExtCabinetDoor>().
                                            eq("mac", device.getMac()).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
                                    if(Objects.nonNull(deviceExtCabinetDoors) && deviceExtCabinetDoors.size() > 0){
                                        for(DeviceExtCabinetDoor decd : deviceExtCabinetDoors){
                                            Integer ver = decd.getVer();
                                            if(Objects.isNull(ver) || otaVersion > ver){
                                                OtaRuleUpgradeRecord record = setOtaRuleUpgradeRecord(device, nowDate, otaPackage, sno);
                                                otaRuleUpgradeRecords.add(record);
                                                break;
                                            }
                                        }
                                    }

                                } else if (OtapackageType.FIRE_SYS_FIRMWARE.getType().equals(otaPackageType)) {
                                    Integer fireDeviceVer = device.getFireDeviceVer();
                                    if(Objects.isNull(fireDeviceVer) || otaVersion > fireDeviceVer){
                                        OtaRuleUpgradeRecord record = setOtaRuleUpgradeRecord(device, nowDate, otaPackage, sno);
                                        otaRuleUpgradeRecords.add(record);
                                    }

                                } else if (OtapackageType.CABINET_PUMP_FIRMWARE.getType().equals(otaPackageType)) {
                                    Integer pumpDeviceVersion = device.getPumpDeviceVersion();
                                    if(Objects.isNull(pumpDeviceVersion) || otaVersion > pumpDeviceVersion){
                                        OtaRuleUpgradeRecord record = setOtaRuleUpgradeRecord(device, nowDate, otaPackage, sno);
                                        otaRuleUpgradeRecords.add(record);
                                    }

                                } else if (OtapackageType.CABINET_FIRMWARE.getType().equals(otaPackageType)) {  // 系统固件不管强制，不强制，都升级（强哥）
                                    OtaRuleUpgradeRecord record = setOtaRuleUpgradeRecord(device, nowDate, otaPackage, sno);
                                    otaRuleUpgradeRecords.add(record);
                                }
                            }

                        });
                    }
                }
                otaRuleUpgradeRecordService.insertBatch(otaRuleUpgradeRecords);
            }
        } else if (OtaRuleType.PART_CABINET.getType().equals(otaRuleDto.getOtaRuleType())) {//创建按照柜子mac 升级的规则
            if (Objects.nonNull(cabinetMacLIst)) {
                for (int i = 0; i < cabinetMacLIst.size(); i++) {
                    String mac = cabinetMacLIst.get(i);
                    flag = createOtaRule(sno, type, "--", packageId, beginTime, endTime, mac, forceType);

                    //插入升级记录
                    Device device = deviceService.selectOne(new EntityWrapper<Device>()
                            .eq("mac", mac)
                            .eq("type", 1)
                            .eq("is_deleted", 0)
                            .eq("hw_ver", "v2"));
                    if (Objects.nonNull(device)) {
                        if (OtaForceType.FORCE.getType().equals(forceType)){
                            OtaRuleUpgradeRecord record = setOtaRuleUpgradeRecord(device, nowDate, otaPackage, sno);
                            otaRuleUpgradeRecords.add(record);

                        } else {  //  比对版本，高版本升级
                            if(OtapackageType.CABINET_APK.getType().equals(otaPackageType)){ // 柜子apk
                                int androidDevCodeVer = 0;
                                if(Objects.nonNull(device.getVersion())){
                                    androidDevCodeVer = CabinetVersionUtils.getAndroidDevCodeVer(device.getVersion());
                                }

                                if(otaVersion > androidDevCodeVer){
                                    OtaRuleUpgradeRecord record = setOtaRuleUpgradeRecord(device, nowDate, otaPackage, sno);
                                    otaRuleUpgradeRecords.add(record);
                                }

                            } else if (OtapackageType.DOOR_FIRMWARE.getType().equals(otaPackageType)) {
                                List<DeviceExtCabinetDoor> deviceExtCabinetDoors = deviceExtCabinetDoorService.selectList(new EntityWrapper<DeviceExtCabinetDoor>().
                                        eq("mac", device.getMac()).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
                                if(Objects.nonNull(deviceExtCabinetDoors) && deviceExtCabinetDoors.size() > 0){
                                    for(DeviceExtCabinetDoor decd : deviceExtCabinetDoors){
                                        Integer ver = decd.getVer();
                                        if(Objects.isNull(ver) || otaVersion > ver){
                                            OtaRuleUpgradeRecord record = setOtaRuleUpgradeRecord(device, nowDate, otaPackage, sno);
                                            otaRuleUpgradeRecords.add(record);
                                            break;
                                        }
                                    }
                                }

                            } else if (OtapackageType.FIRE_SYS_FIRMWARE.getType().equals(otaPackageType)) {
                                Integer fireDeviceVer = device.getFireDeviceVer();
                                if(Objects.isNull(fireDeviceVer) || otaVersion > fireDeviceVer){
                                    OtaRuleUpgradeRecord record = setOtaRuleUpgradeRecord(device, nowDate, otaPackage, sno);
                                    otaRuleUpgradeRecords.add(record);
                                }

                            } else if (OtapackageType.CABINET_PUMP_FIRMWARE.getType().equals(otaPackageType)) {
                                Integer pumpDeviceVersion = device.getPumpDeviceVersion();
                                if(Objects.isNull(pumpDeviceVersion) || otaVersion > pumpDeviceVersion){
                                    OtaRuleUpgradeRecord record = setOtaRuleUpgradeRecord(device, nowDate, otaPackage, sno);
                                    otaRuleUpgradeRecords.add(record);
                                }

                            } else if (OtapackageType.CABINET_FIRMWARE.getType().equals(otaPackageType)) {  // 系统固件都升级
                                OtaRuleUpgradeRecord record = setOtaRuleUpgradeRecord(device, nowDate, otaPackage, sno);
                                otaRuleUpgradeRecords.add(record);
                            }
                        }
                    }

                }
                otaRuleUpgradeRecordService.insertBatch(otaRuleUpgradeRecords);
            }
        } else if (OtaRuleType.ALL_CABINET_.getType().equals(otaRuleDto.getOtaRuleType())) {
            flag = createOtaRule(sno, type, "--", packageId, beginTime, endTime, "--", forceType);

            //插入升级记录
            List<Device> devices = deviceService.selectList(new EntityWrapper<Device>()
                    .eq("type", 1)
                    .eq("is_deleted", 0)
                    .eq("hw_ver", "v2"));
            if (Objects.nonNull(devices)) {
                devices.forEach(device -> {
                    if (OtaForceType.FORCE.getType().equals(forceType)){
                        OtaRuleUpgradeRecord record = setOtaRuleUpgradeRecord(device, nowDate, otaPackage, sno);
                        otaRuleUpgradeRecords.add(record);

                    } else {  //  比对版本，高版本升级
                        if(OtapackageType.CABINET_APK.getType().equals(otaPackageType)){ // 柜子apk
                            int androidDevCodeVer = 0;
                            if(Objects.nonNull(device.getVersion())){
                                androidDevCodeVer = CabinetVersionUtils.getAndroidDevCodeVer(device.getVersion());
                            }

                            if(otaVersion > androidDevCodeVer){
                                OtaRuleUpgradeRecord record = setOtaRuleUpgradeRecord(device, nowDate, otaPackage, sno);
                                otaRuleUpgradeRecords.add(record);
                            }

                        } else if (OtapackageType.DOOR_FIRMWARE.getType().equals(otaPackageType)) {
                            List<DeviceExtCabinetDoor> deviceExtCabinetDoors = deviceExtCabinetDoorService.selectList(new EntityWrapper<DeviceExtCabinetDoor>().
                                    eq("mac", device.getMac()).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
                            if(Objects.nonNull(deviceExtCabinetDoors) && deviceExtCabinetDoors.size() > 0){
                                for(DeviceExtCabinetDoor decd : deviceExtCabinetDoors){
                                    Integer ver = decd.getVer();
                                    if(Objects.isNull(ver) || otaVersion > ver){
                                        OtaRuleUpgradeRecord record = setOtaRuleUpgradeRecord(device, nowDate, otaPackage, sno);
                                        otaRuleUpgradeRecords.add(record);
                                        break;
                                    }
                                }
                            }

                        } else if (OtapackageType.FIRE_SYS_FIRMWARE.getType().equals(otaPackageType)) {
                            Integer fireDeviceVer = device.getFireDeviceVer();
                            if(Objects.isNull(fireDeviceVer) || otaVersion > fireDeviceVer){
                                OtaRuleUpgradeRecord record = setOtaRuleUpgradeRecord(device, nowDate, otaPackage, sno);
                                otaRuleUpgradeRecords.add(record);
                            }

                        } else if (OtapackageType.CABINET_PUMP_FIRMWARE.getType().equals(otaPackageType)) {
                            Integer pumpDeviceVersion = device.getPumpDeviceVersion();
                            if(Objects.isNull(pumpDeviceVersion) || otaVersion > pumpDeviceVersion){
                                OtaRuleUpgradeRecord record = setOtaRuleUpgradeRecord(device, nowDate, otaPackage, sno);
                                otaRuleUpgradeRecords.add(record);
                            }

                        } else if (OtapackageType.CABINET_FIRMWARE.getType().equals(otaPackageType)) {  // 系统固件都升级
                            OtaRuleUpgradeRecord record = setOtaRuleUpgradeRecord(device, nowDate, otaPackage, sno);
                            otaRuleUpgradeRecords.add(record);
                        }
                    }

                });
            }
            otaRuleUpgradeRecordService.insertBatch(otaRuleUpgradeRecords);
        }

        return flag;
    }

    private OtaRuleUpgradeRecord setOtaRuleUpgradeRecord(Device device, Date nowDate, OtaPackage otaPackage, String ruleSno){
        OtaRuleUpgradeRecord record = new OtaRuleUpgradeRecord();
        record.setCabinetMac(device.getMac());
        record.setCabinetSno(device.getSno());
        record.setCabinetName(device.getName());
        record.setRuleSno(ruleSno);
        record.setUpgradeStatus(OtaUpgradeStatus.NOTSTART.getType());
        record.setCtime(nowDate);
        record.setUtime(nowDate);
        record.setVersion(Integer.valueOf(otaPackage.getVersion()));
        record.setOtaPackageId(otaPackage.getId());
        record.setProvince(device.getProvince());
        record.setCity(device.getCity());
        return record;
    }

    @Override
    public boolean deleteOtaRule(List<String> otaRuleSnoList) {
        EntityWrapper<OtaRule> entityWrapper = new EntityWrapper<> ();
        entityWrapper.in ("sno",otaRuleSnoList);
        OtaRule updateOtaRule = new OtaRule();
        updateOtaRule.setIsDeleted (DeleteStatus.DELETED.getCode ());
     return    update (updateOtaRule,entityWrapper);
    }

    @Override
    public boolean startOtaRule(String otaRuleSno) {


        OtaRule otaRule =getOtaRuleBySno(otaRuleSno);

        if (Objects.isNull (otaRule)){
            LeaseException.throwSystemException (LeaseExceEnums.OTARULE_DONT_EXISTS);
        }

        if (otaRule.getStatus ().equals (OtaRuleStatus.RUNING.getType ())){//如果已经存在进行中的升级规则则不允许在开始其它的升级规则
            LeaseException.throwSystemException (LeaseExceEnums.OTARULE_EXISTS);
        }

        OtaPackage otaPackage = otaPackageService.getOtaPackageById (otaRule.getOtaPackageId ());

        if (Objects.isNull (otaPackage)){//判断升级包是否存在
            LeaseException.throwSystemException (LeaseExceEnums.OTAPACKAGE_DONT_EXISTS);
        }

      if (otaPackage.getStatus ().equals (OtaPackageStatus.UNCHECK.getStatus ())){
          LeaseException.throwSystemException (LeaseExceEnums.OTAPACKAGE_UNCHECK);
      }

        EntityWrapper<OtaRule> entityWrapper = new EntityWrapper<> ();
        entityWrapper.eq ("sno",otaRuleSno)
                .eq ("is_deleted",DeleteStatus.NOT_DELETED.getCode ());
        OtaRule updateOtaRule = new OtaRule();
        updateOtaRule.setStatus (OtaRuleStatus.RUNING.getType ());
        update (updateOtaRule,entityWrapper);

        OtaPackageUpgradeNoticeDto otaPackageUpgradeNoticeDto =  new OtaPackageUpgradeNoticeDto ();
        otaPackageUpgradeNoticeDto.setOta_type (OtaPackageUpgradeNoticeDto.TYPE_UPGRADENOTICE);
        otaPackageUpgradeNoticeDto.setOtaPackageId (otaRule.getOtaPackageId ());
        otaPackageUpgradeNoticeDto.setOtaRuleBeginTime (otaRule.getBeginTime ());
        Device cabinetDevcie = new Device ();
        cabinetDevcie.setMac ("--");

        RemoteControllerAndrCabinetDto remoteControllerAndrCabinetDto = new RemoteControllerAndrCabinetDto ();
        remoteControllerAndrCabinetDto.setCabinetAndrProtocolType (CabinetAndrProtocolType.PUSH_OTA.getType ());
        remoteControllerAndrCabinetDto.setOtaPackageUpgradeNoticeDto (otaPackageUpgradeNoticeDto);
       return boliweiCtrlService.remoteControllerAndrCabinet (cabinetDevcie,remoteControllerAndrCabinetDto);
    }

    @Override
    public OtaRule getOtaRuleBySno(String otaRuleSno) {
        EntityWrapper<OtaRule> entityWrapper = new EntityWrapper<> ();
        entityWrapper.eq ("sno",otaRuleSno)
                .eq ("is_deleted", DeleteStatus.NOT_DELETED.getCode ())
                .orderBy ("ctime",false)
                .last ("limit 1")
        ;
        return selectOne (entityWrapper);
    }

    @Override
    public List<OtaRule> getOtaRuleListBySno(String otaRuleSno,Integer otaRuleType) {
        EntityWrapper<OtaRule> entityWrapper = new EntityWrapper<> ();
        entityWrapper.eq ("sno",otaRuleSno)
                .eq ("type",otaRuleType)
                .eq ("is_deleted", DeleteStatus.NOT_DELETED.getCode ())
                .orderBy ("ctime",false)
        ;
        return selectList (entityWrapper);
    }
    private boolean createOtaRule(String sno,Integer type,String city,Integer packageId,Date beginTime,Date endTime,String cabinetMac, Integer forceType){
        OtaRule otaRule=  new OtaRule ();
        Date nowDate = new Date ();
        otaRule.setSno (sno);
        otaRule.setType (type);
        otaRule.setCity (city);
        otaRule.setOtaPackageId (packageId);
        otaRule.setBeginTime (beginTime);
        otaRule.setEndTime (endTime);
        otaRule.setStatus (OtaRuleStatus.NOTSTART.getType ());
        otaRule.setCabinetMac (cabinetMac);
        otaRule.setCtime (nowDate);
        otaRule.setUtime (nowDate);
        otaRule.setForceType(forceType);

      return   insert (otaRule);
    }

    @Override
    public List<OtaRule> getOtaRuleByPackageId(Integer packageId) {
        EntityWrapper<OtaRule> entityWrapper = new EntityWrapper<> ();
        entityWrapper.eq ("ota_package_id",packageId)
                .eq ("is_deleted", DeleteStatus.NOT_DELETED.getCode ())
                .orderBy ("ctime",false);
        return  selectList (entityWrapper);
    }



    @Override
    public Page<OtaRuleDto> pageList(Pageable<OtaRuleQueryDto> pageable) {
        OtaRuleQueryDto queryDto = pageable.getQuery();
        if (pageable.getCurrent() < 1) {
            pageable.setCurrent(1);
        }


        Integer current = pageable.getCurrent ();
        Integer pageSize = pageable.getSize ();

        EntityWrapper<OtaRule> entityWrapper = new EntityWrapper<> ();
        entityWrapper.orderBy ("ctime",false);
        entityWrapper.eq ("is_deleted",DeleteStatus.NOT_DELETED.getCode ());

        if (Objects.nonNull (queryDto.getPackageId ())){
            entityWrapper.eq ("ota_package_id",queryDto.getPackageId ());
        }

        if (!StringUtils.isEmpty (queryDto.getOtaRuleSno ())){
            entityWrapper.like ("sno",queryDto.getOtaRuleSno ());
        }
        if (Objects.nonNull(queryDto.getOtaRuleType ())){
            entityWrapper.like ("type",queryDto.getOtaRuleType ()+"");
        }
        entityWrapper.groupBy ("sno");

        if (Objects.nonNull (queryDto.getBeginTime ())&&Objects.nonNull (queryDto.getEndTime ())){
            entityWrapper.gt ("ctime",queryDto.getBeginTime ());
            entityWrapper.lt ("ctime",queryDto.getEndTime ());
        }

        Page<OtaRule> page = new Page<> ();
        page.setSize (pageSize);
        page.setCurrent (current);

        Page<OtaRule> otaRulePage= selectPage (page,entityWrapper);
        List<OtaRule> otaRules = otaRulePage.getRecords ();
        List<OtaRuleDto> resultList = new ArrayList<> ();
        for (int i = 0; i <otaRules.size () ; i++) {
            OtaRule otaRule =otaRules.get (i);
            OtaRuleDto otaRuleDto = new OtaRuleDto ();
            otaRuleDto.setOtaRuleType (otaRule.getType ());
            otaRuleDto.setOtaPackageId (otaRule.getOtaPackageId ());
            otaRuleDto.setOtaRuleSno (otaRule.getSno ());
            otaRuleDto.setBeginTime (otaRule.getBeginTime ());
            otaRuleDto.setEndTime (otaRule.getEndTime ());
            List<OtaRule> otaRuleList = getOtaRuleListBySno (otaRule.getSno (),otaRule.getType ());


                List<String> cityList = new ArrayList<> ();
                List<String> cabinetMacList = new ArrayList<> ();
                for (int j = 0; j <otaRuleList.size () ; j++) {
                    if (OtaRuleType.CITY_CABINET.getType ().equals (otaRule.getType ())) {
                        cityList.add (otaRuleList.get (j).getCity ());
                        otaRuleDto.setCityList (cityList);
                    }else if (OtaRuleType.PART_CABINET.getType ().equals (otaRule.getType ())){
                        cabinetMacList.add (otaRuleList.get (j).getCabinetMac ());
                        otaRuleDto.setCabinetMacList (cabinetMacList);
                    }
                }


            resultList.add (otaRuleDto);
        }
        Page<OtaRuleDto> resultPage =  new Page<> ();
        resultPage.setRecords (resultList);
        resultPage.setCurrent (current);
        resultPage.setSize (pageSize);
        resultPage.setTotal (resultList.size ());

        return resultPage;
    }

    @Override
    public List<OtaRule> getOtaRuleListForStatusRuning() {
        EntityWrapper<OtaRule> entityWrapper = new EntityWrapper<> ();
        entityWrapper.eq ("status",OtaRuleStatus.RUNING.getType ())
                .eq ("is_deleted", DeleteStatus.NOT_DELETED.getCode ())
                .orderBy ("ctime",false)
        ;
        return selectList (entityWrapper);
    }


}
