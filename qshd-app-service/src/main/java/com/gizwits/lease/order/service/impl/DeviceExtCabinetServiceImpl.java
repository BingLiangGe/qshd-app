package com.gizwits.lease.order.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.boliwei.BoliweiCabinetProtocol;
import com.gizwits.lease.boliwei.BoliweiCtrlAParam;
import com.gizwits.lease.boliwei.BoliweiCtrlService;
import com.gizwits.lease.boliwei.BoliweiHeartAParam;
import com.gizwits.lease.cabinet.enums.CabinetAndrProtocolType;
import com.gizwits.lease.china.entity.ChinaArea;
import com.gizwits.lease.china.service.ChinaAreaService;
import com.gizwits.lease.company.entity.Company;
import com.gizwits.lease.company.service.CompanyService;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.DeviceOnlineStatus;
import com.gizwits.lease.device.cabinet2.CabinetExistDto;
import com.gizwits.lease.device.cabinet2.ota.dto.CabinetWifiSwitchDto;
import com.gizwits.lease.device.cabinet2.ota.dto.RemoteControllerAndrCabinetDto;
import com.gizwits.lease.device.dao.DeviceDao;
import com.gizwits.lease.device.dao.DeviceLaunchAreaDao;
import com.gizwits.lease.device.dto.CabinetDoorInfoDto;
import com.gizwits.lease.device.dto.DeviceAndrCabinetQueryDto;
import com.gizwits.lease.device.entity.*;
import com.gizwits.lease.device.entity.dto.*;
import com.gizwits.lease.device.service.*;
import com.gizwits.lease.device.vo.DeviceExtCabinetPositionVo;
import com.gizwits.lease.dms.service.IDmsUserBindCabinetService;
import com.gizwits.lease.dms.service.IDmsUserService;
import com.gizwits.lease.dms.user.entity.DmsUser;
import com.gizwits.lease.dms.user.entity.DmsUserBindCabinet;
import com.gizwits.lease.enums.DeviceType;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.fee.dto.FeeStandardDto;
import com.gizwits.lease.fee.service.FeeStandardService;
import com.gizwits.lease.manager.entity.Agent;
import com.gizwits.lease.manager.service.AgentService;
import com.gizwits.lease.order.service.DeviceExtCabinetService;
import com.gizwits.lease.packages.dao.TimePackageOrderDao;
import com.gizwits.lease.packages.dto.TimePackageOrderStatDto;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.util.*;
import com.gizwits.lease.utils.CabinetVersionUtils;
import com.gizwits.lease.utils.ObjectUtils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 电池柜详细信息 服务实现类
 * </p>
 *
 * @author yuqing
 * @since 2018-04-17
 */
@Service
public class DeviceExtCabinetServiceImpl implements DeviceExtCabinetService {

    private static final Logger logger = LoggerFactory.getLogger(DeviceExtCabinetServiceImpl.class);

    @Autowired
    private DeviceDao deviceDao;

    @Autowired
    private DeviceLaunchAreaDao deviceLaunchAreaDao;

    @Autowired
    private SysUserService sysUserService;


    @Autowired
    private DeviceService deviceService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private FeeStandardService feeStandardService;

    @Autowired
    DeviceMapService deviceMapService;

    @Autowired
    private AgentService agentService;
    @Autowired
    private TimePackageOrderDao timePackageOrderDao;

    @Autowired
    BoliweiCtrlService boliweiCtrlService;

    @Autowired
    private IDmsUserBindCabinetService  bindCabinetService;
    @Autowired
    private IDmsUserService dmsUserService;

    @Autowired
    private DeviceExtCabinetDoorService deviceExtCabinetDoorService;

    @Autowired
    private DeviceImageService deviceImageService;

    @Autowired
    private CompanyService companyService;
    @Autowired
    private DeviceModifyRecordService deviceModifyRecordService;

    @Autowired
    private ChinaAreaService chinaAreaService;
    @Autowired
    private MeituanPushLogUtil meituanPushLogUtil;
    @Autowired
    CabinetMacChangeService cabinetMacChangeService;

    @Override
    public Page<DeviceExtCabinetDto> list(Pageable<DeviceExtCabinetQueryDto> queryDto) {

        SysUser current = sysUserService.getCurrentUser();
        EntityWrapper<Agent> entityWrapper = new EntityWrapper<Agent>();
        entityWrapper.eq("sys_account_id",current.getId()).eq("is_deleted",0);

        List<TimePackageOrderStatDto> timePackageOrderStatDtoList = timePackageOrderDao.getAllCabinetValidUserCountList();
        if (timePackageOrderStatDtoList.size() > 0) {
            timePackageOrderStatDtoList.forEach(this::cacheCabinetBindUserCount);

        }

        Agent agent= agentService.selectOne(entityWrapper);
        DeviceExtCabinetQueryDto deviceExtCabinetQueryDto= queryDto.getQuery();
        //根据代理商的id取柜子
//        if(Objects.nonNull(agent)){
//            deviceExtCabinetQueryDto.setProvince(agent.getProvince());
//            deviceExtCabinetQueryDto.setCity(agent.getCity());
//        }

        if (!Objects.isNull(agent)){
            deviceExtCabinetQueryDto.setAgent_id(agent.getId());
        }

        List<DeviceExtCabinetDto> cabinetDtos = deviceDao.getCabinetList(queryDto, deviceExtCabinetQueryDto);

        if( !ParamUtil.isNullOrEmptyOrZero(cabinetDtos)){
            cabinetDtos.forEach(dto ->{
                boolean isAndroidDev = false;
                String cabinetVersion = dto.getVersion();
                try {

                    if (StringUtils.isNotEmpty (cabinetVersion)){
                        isAndroidDev=   cabinetVersion.contains ("android");
                    }
                    if(dto.getHwVer().equals("v2")){
                        isAndroidDev = true;
                    }
                }catch (Exception exception){
                    logger.error ("版本判定异常:cabinetVersion="+cabinetVersion);
                }
                if(isAndroidDev){
                    dto.setOneOrTwoCabinet("2代柜");
                } else {
                    dto.setOneOrTwoCabinet("1代柜");
                }

            });
        }

        if (cabinetDtos.size() > 0) {
            cabinetDtos.forEach(this::resolveCabinetInfo);
        }

        Page<DeviceExtCabinetDto> page = PageUtil.buildPageData(queryDto,cabinetDtos,queryDto.getTotal());
        return page;
    }

    private void cacheCabinetBindUserCount(TimePackageOrderStatDto timePackageOrderStatDto){
        if (Objects.nonNull(timePackageOrderStatDto)){
            redisService.cacheCabinetBindUserCounts(timePackageOrderStatDto.getCabinetSno(),timePackageOrderStatDto.getUserValidCount());
        }

    }

    @Override
    public DeviceExtCabinetDto get(String sno) {
        DeviceExtCabinetDto dto = deviceDao.getCabinet(sno);
        if(dto == null){
            //设备sno未找到，需要更新设备sno
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DEVICEEXTCABINET_SNO_NOT_EXIST);
        }

        // 比对wifi状态，不一样，修改
        Integer wifiStatus = redisService.getCabinetHotspotStatus(dto.getMac());
        logger.info("柜子wifi缓存值,进入柜子详情：{}", wifiStatus);
        if(!Objects.equals(wifiStatus,dto.getWifiStatus()) && Objects.nonNull(wifiStatus)){
            Device device = new Device();
            device.setSno(dto.getSno());
            device.setWifiStatus(wifiStatus);
            device.updateById();
            dto.setWifiStatus(wifiStatus);
        }

        DeviceExtCabinetDto deviceExtCabinetDto = resolveCabinetInfo(dto);
        FeeStandardDto feeStandardDto = feeStandardService.detail(deviceExtCabinetDto.getProvince(), deviceExtCabinetDto.getCity());
        deviceExtCabinetDto.setFeeStandard(feeStandardDto);
        //获取柜子绑定用户信息
        DmsUserBindCabinet userBindCabinet = bindCabinetService.getUserBindCabinetRecordByCabinetSno(sno);
        if(Objects.nonNull(userBindCabinet)){
            EntityWrapper<DmsUser> wrapper = new EntityWrapper<>();
            wrapper.eq("id",userBindCabinet.getUserId());
            wrapper.eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());
            DmsUser dmsUser = dmsUserService.selectOne(wrapper);
            if(Objects.nonNull(dmsUser)){
                deviceExtCabinetDto.setUserName(dmsUser.getUsername());
                deviceExtCabinetDto.setMobile(dmsUser.getMobile());
            }
        }
        String cabinet2HostAddress = redisService.getConnectCabinet2Ip (dto.getMac ());
        String rssi =redisService.getCabinetRssi (dto.getMac ());
        if (StringUtils.isEmpty (cabinet2HostAddress)){
            deviceExtCabinetDto.setCabinet2HostAddress ("--");
        }else{
            deviceExtCabinetDto.setCabinet2HostAddress (cabinet2HostAddress);
        }

        if (StringUtils.isEmpty (rssi)){
            deviceExtCabinetDto.setRssi ("--");
        }else{
            deviceExtCabinetDto.setRssi (rssi);
        }


        Device device = deviceService.getDeviceByMac (dto.getMac ());
        if (Objects.nonNull (device)){
            boolean isNewCabinet = CabinetVersionUtils.isAndroidCabinet (device);
                if (isNewCabinet){
                    if (!"v2".equals (device.getHwVer ())){
                        device.setHwVer ("v2");
                        deviceService.updateById (device);
                    }
                }else{
                    if (!"v1".equals (device.getHwVer ())){
                        device.setHwVer ("v1");
                        deviceService.updateById (device);
                    }
                }
        }


        return deviceExtCabinetDto;
    }

    private DeviceExtCabinetDto resolveCabinetInfo(DeviceExtCabinetDto dto){
        String region = dto.getProvince();
        if (!ParamUtil.isNullOrEmptyOrZero(dto.getCity())) {
            region += "/" + dto.getCity();
            if (!ParamUtil.isNullOrEmptyOrZero(dto.getArea())) {
                region += "/" + dto.getArea();
            }
        }
        dto.setRegion(region);
        Integer validUserCount = redisService.getCacheCabinetBindUserCounts(dto.getSno());
        if (Objects.isNull(validUserCount)){
            validUserCount=0;
        }
        dto.setValidUserCount(validUserCount);
        JSONObject status = redisService.getDeviceCurrentStatus(SpecialProduct.BOLIWEI_CABINET_PK, dto.getMac());
        if (status != null) {
            BoliweiHeartAParam heartAParam = status.toJavaObject(BoliweiHeartAParam.class);
            dto.setBatterys(heartAParam.getBat_sum());
            dto.setBorrowAvail(heartAParam.getBorrow_avail());
            dto.setRepayAvail(heartAParam.getRemand_avail());
            dto.setExchangeAvail(heartAParam.getExchange_avail()!=null && heartAParam.getExchange_avail() > 0);
            dto.setEnergy(heartAParam.getEnergy());

        }
        /*//结算日
        Integer settDay = dto.getSettlementDay();
        if(settDay != null){
            //当前日
            Integer nowDay = DateUtil.getDay();
            //判断当前日期是不是大于结算日
            //如果大于结算日 下个月的统计 如果 小于等于结算日本月统计
            //结束日期
            String startTime = "";
            String endTime = "";
            //当前月
            Integer nowMonth = DateUtil.getMonth();
            //当前年
            Integer nowYer = DateUtil.getYer();
            if(nowDay > settDay){
                startTime = nowYer +"-"+nowMonth+"-"+settDay;
                endTime = nowYer +"-"+(nowMonth+1)+"-"+settDay;
            }else{
                startTime = nowYer +"-"+(nowMonth-1)+"-"+settDay;
                endTime = nowYer +"-"+nowMonth+"-"+settDay;
            }
            Double sumDayuse = cabinetEnergyService.getSvmDayuse(DateUtil.yeatMonthDay(startTime,1),DateUtil.yeatMonthDay(endTime,2));
            dto.setSumDayuse(sumDayuse);
        }*/

        return dto;
    }


    @Override
    public int update(DeviceExtCabinetUpdateDto updateDto) {
//        ChinaArea[] chinaAreas = extractChinaAreas(updateDto);
        SysUser sysUser = sysUserService.getCurrentUser();
        Device device = deviceDao.selectById(updateDto.getSno());
        if (device == null) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }

        Device updateDev = new Device();
        // 企业专属柜逻辑处理
        String exclusive = updateDto.getExclusive();
        if(Objects.nonNull(exclusive) && exclusive != ""){
            String[] companyIds = exclusive.split(",");
            StringBuilder sb = new StringBuilder();  // 类型异常
            StringBuilder companyStr = new StringBuilder();  //企业不存在异常
            for(String companyId : companyIds){

                try {
                    Integer.parseInt(companyId);
                } catch (NumberFormatException e) {
                    sb.append(companyId + " ");
                }

                if("".equals(sb.toString())){
                    Company company = companyService.selectOne(new EntityWrapper<Company>().eq("id", companyId).eq("is_deleted", 0));
                    if(Objects.isNull(company)){
                        companyStr.append(companyId + " ");
                    }
                }

            }
            if( !"".equals(sb.toString())){
                LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR, " ===> “" + sb.toString() + "”请修改为数字");
            }

            if( !"".equals(companyStr.toString())){
                LeaseException.throwSystemException(companyStr.toString(),LeaseExceEnums.COMPANY_NOT_EXIST);
            }

            updateDev.setExclusive(exclusive);
        } else {
            //专属柜设设置为空
            deviceDao.updateExclusiveIsNull(device.getSno());

        }

        DeviceLaunchArea deviceLaunchArea = device.getLaunchAreaId() != null ? deviceLaunchAreaDao.selectById(device.getLaunchAreaId()) : null;
        if (deviceLaunchArea == null) { // impossible
            deviceLaunchArea = AreaUtil.createDeviceLaunchAreaBy(device.getName(), updateDto, sysUser);
        }


        updateDev.setSno(device.getSno());
//        updateDev.setSettlementDay(updateDto.getSettlementDay());
        if (StringUtils.isNotBlank(updateDto.getName())) {
            updateDev.setName(updateDto.getName().trim());
        }

        if (deviceLaunchArea.getId() == null) {
            // not exists
            deviceLaunchArea.setLatitude(updateDto.getLatitude());
            deviceLaunchArea.setLongitude(updateDto.getLongitude());
            deviceLaunchAreaDao.insert(deviceLaunchArea);
            updateDev.setLaunchAreaId(deviceLaunchArea.getId());
            updateDev.setLaunchAreaName(deviceLaunchArea.getName());
            logger.warn("sno={} which DeviceLaunchArea is null,add new one.launchAreaId={}", device.getSno(), deviceLaunchArea.getId());
        } else {
            deviceLaunchArea.setAddress(updateDto.getAddress());
            deviceLaunchArea.setProvince(updateDto.getProvince());
            deviceLaunchArea.setCity(updateDto.getCity());
            deviceLaunchArea.setArea(updateDto.getArea());
//            if(Objects.nonNull(updateDto.getStreet())){
//                deviceLaunchArea.setStreet(updateDto.getStreet());
//            }
            if (updateDto.getAddress() != null) {
                deviceLaunchArea.setAddress(updateDto.getAddress());
            }
            updateDev.setLaunchAreaName(deviceLaunchArea.getAddress());
            deviceLaunchAreaDao.updateAllColumnById(deviceLaunchArea);
        }
        updateDev.setProvince(deviceLaunchArea.getProvince());
        updateDev.setCity(deviceLaunchArea.getCity());

        if (updateDto.getLongitude() != null && updateDto.getLatitude() != null) {
            updateDev.setLongitude(new BigDecimal(updateDto.getLongitude()));
            updateDev.setLatitude(new BigDecimal(updateDto.getLatitude()));
        }else if (device.getLatitude() == null && device.getLongitude() == null) {
            updateDev.setLatitude(new BigDecimal(deviceLaunchArea.getLatitude()));
            updateDev.setLongitude(new BigDecimal(deviceLaunchArea.getLongitude()));
        }
        if (updateDto.getShowInClient()!= null) {
            updateDev.setShowInClient(updateDto.getShowInClient());
            boolean isNewCabinet = CabinetVersionUtils.isAndroidCabinet (device);
            if (isNewCabinet){
                RemoteControllerAndrCabinetDto remoteControllerAndrCabinetDto = new RemoteControllerAndrCabinetDto ();
                CabinetExistDto cabinetExistDto = new CabinetExistDto ();
                cabinetExistDto.setExist_backend (true);
                cabinetExistDto.setShow_in_client (updateDto.getShowInClient());
                remoteControllerAndrCabinetDto.setCabinetExistDto (cabinetExistDto);
                remoteControllerAndrCabinetDto.setCabinetAndrProtocolType (CabinetAndrProtocolType.CABINET_EXIST_BACKEND.getType ());
                if (DeviceOnlineStatus.ONLINE.getCode ().equals (device.getOnlineStatus ())){
                    try{
                        boliweiCtrlService.remoteControllerAndrCabinet (device,remoteControllerAndrCabinetDto);
                    }catch (Exception exception){
                        logger.error ("2.0柜子发送指令异常");
                        exception.printStackTrace ();
                    }

                }

            }

        }
        updateDev.setUtime(new Date());

        if (updateDto.isActivationSave()){
            updateDev.setActivatedTime(new Date());
        }

        //修复重复更新
        //deviceDao.updateCity(updateDev.getSno(), updateDev.getProvince(), updateDev.getCity());
        updateDev.setRemarks(updateDto.getRemarks());

        /**
         * 2.0 的柜子端的显示屏幕中需要展示站点名称，如果站点名称被修改则需要推送消息到柜子，柜子重新更新站点信息
         * micheal.chen add
         */

        boolean isNewCabinet = CabinetVersionUtils.isAndroidCabinet (device);
        if (isNewCabinet){
            RemoteControllerAndrCabinetDto remoteControllerAndrCabinetDto = new RemoteControllerAndrCabinetDto ();
            remoteControllerAndrCabinetDto.setCabinetAndrProtocolType (CabinetAndrProtocolType.REQUEST_QR_CODE.getType ());
            if (DeviceOnlineStatus.ONLINE.getCode ().equals (device.getOnlineStatus ())){
                try{
                    boliweiCtrlService.remoteControllerAndrCabinet(device,remoteControllerAndrCabinetDto);
                }catch (Exception exception){
                    logger.error ("2.0柜子发送指令异常");
                    exception.printStackTrace ();
                }
            }
        }

        // 加上设备日志
        DeviceModifyRecord deviceModifyRecord = new DeviceModifyRecord();
        BeanUtils.copyProperties(updateDto, deviceModifyRecord);
        deviceModifyRecord.setSysUserId(sysUser.getId());
        deviceModifyRecord.setUsername(sysUser.getUsername());
        deviceModifyRecordService.insert(deviceModifyRecord);

        int result = deviceDao.updateById(updateDev);

        //修改换电柜，推送到美团项目  2020.01.13
        updateDev = deviceService.getCabinetDeviceByCabinetSno(updateDev.getSno());
        DeviceResultDto deviceResultDto = new DeviceResultDto();
        BeanUtils.copyProperties(updateDev, deviceResultDto);
        ChinaArea chinaArea = chinaAreaService.getAreaByName(deviceResultDto.getCity());
        if(Objects.nonNull(chinaArea)){
            deviceResultDto.setCityId(chinaArea.getCode());
        }else{
            deviceResultDto.setCityId(110100);
        }
        JSONArray jsonArray = new JSONArray();
        //新增换电站
        JSONObject deviceDto = new JSONObject();
        deviceDto.put("syncContent", 1);
        deviceDto.put("cabinet", deviceResultDto);
        jsonArray.add(deviceDto);
        //新增换电柜
        JSONObject deviceDto2 = new JSONObject();
        deviceDto2.put("syncContent", 2);
        deviceDto2.put("cabinet", deviceResultDto);
        jsonArray.add(deviceDto2);
        //String url = "http://meituan.qishilidian.com/meituan/cabinet/incrementsync";
        //HttpRespObject httpRespObject = HttpUtil.sendPost(url, jsonArray.toJSONString(), null);
        meituanPushLogUtil.meituanIncrementsync(jsonArray);
        return result;
    }

    @Override
    public List<DeviceExtCabinetPositionDto> findByPosition(DevicePositionQueryDto queryDto) {
        if (queryDto.getRadius() == null && queryDto.getRectangle() == null) {
            LeaseException.throwSystemException(LeaseExceEnums.ILLEGAL_PARAMETERS);
        }
        /*if (queryDto.getRectangle() == null) {
            Rectangle2D rectangle = GeoUtil.rectangle(queryDto.getLatitude(), queryDto.getLongitude(), queryDto.getRadius());
            queryDto.setRectangle(new DevicePositionQueryRectangleDto());
            queryDto.getRectangle().setX1(rectangle.getMinX());
            queryDto.getRectangle().setX2(rectangle.getMaxX());
            queryDto.getRectangle().setY1(rectangle.getMinY());
            queryDto.getRectangle().setY2(rectangle.getMaxY());
        }*/
        Integer redius = queryDto.getRadius();
        redius = redius * 1000;
        queryDto.setRadius(redius);
        //logger.info("query:{}", JSONObject.toJSONString(queryDto));
        queryDto.setType(DeviceType.CABINET.getType());
        List<DeviceDistanceDto> deviceDistanceDtos = deviceDao.selectByPosition(queryDto);
        return expandToDeviceExtCabinetPosition(deviceDistanceDtos);
    }

    @Override
    public DeviceExtCabinetDto getForApp(String sno) {
        DeviceExtCabinetDto dto = get(sno);
        //获取电池柜的缓存数据
        JSONObject jsonObject = redisService.getDeviceCurrentStatus(SpecialProduct.BOLIWEI_CABINET_PK, dto.getMac());
        logger.info("心跳缓存柜子电池数据：{}",jsonObject);

        if (!ParamUtil.isNullOrEmptyOrZero(jsonObject)) {
            BoliweiHeartAParam heartAParam = jsonObject.toJavaObject(BoliweiHeartAParam.class);
            dto.setBorrowAvail(heartAParam.getBorrow_avail());
            dto.setRepayAvail(heartAParam.getRemand_avail());
            dto.setExchangeAvail(heartAParam.getExchange_avail()!=null && heartAParam.getExchange_avail() > 0);
        }
        return dto;
    }

    private List<DeviceExtCabinetPositionDto> expandToDeviceExtCabinetPosition(List<DeviceDistanceDto> distanceDtos) {
        if (ObjectUtils.isNullOrEmpty(distanceDtos)) {
            return (List) distanceDtos;
        }
        DeviceExtCabinetQueryDto queryDto = new DeviceExtCabinetQueryDto();
        queryDto.setSnos(distanceDtos.stream().map(DeviceBaseDto::getSno).collect(Collectors.toList()));
        Pageable pageable = new Pageable();
        pageable.setSize(distanceDtos.size());
        List<DeviceExtCabinetDto> cabinetDtos = deviceDao.getCabinetList(pageable, queryDto);

        List<DeviceExtCabinetPositionDto> cabinetPositionDtos = new ArrayList<>(distanceDtos.size());
        Map<String, DeviceExtCabinetDto> cabinetDtoMap = cabinetDtos.stream().collect(Collectors.toMap(DeviceExtCabinetDto::getSno, item -> item));

        for (DeviceDistanceDto item : distanceDtos) {
            DeviceExtCabinetPositionDto positionDto = new DeviceExtCabinetPositionDto();
            BeanUtils.copyProperties(item, positionDto);

            DeviceExtCabinetDto cabinetDto = cabinetDtoMap != null ? cabinetDtoMap.get(positionDto.getSno()) : null;

            if (cabinetDto != null) {
                resolveCabinetInfo(cabinetDto);
                BeanUtils.copyProperties(cabinetDto, positionDto);
            }

            // 得到柜子图片
            List<DeviceImage> images = deviceImageService.selectList(new EntityWrapper<DeviceImage>().eq("sno",cabinetDto.getSno()));
            if(Objects.isNull(images)){
                // 查询是否有老站点，取老站点的数据
                Device device = deviceService.getDeviceInfoBySno(cabinetDto.getSno());
                if(Objects.nonNull(device)){
                    CabinetMacChange cabinetMacChange = cabinetMacChangeService.selectOne(new EntityWrapper<CabinetMacChange>()
                            .eq("new_mac", device.getMac()).orderBy("ctime", false).last("limit 1"));
                    while (Objects.nonNull(cabinetMacChange)){
                        images = deviceImageService.selectList(new EntityWrapper<DeviceImage>().eq("sno",cabinetMacChange.getOldSno()));
                        if(Objects.nonNull(images)){
                            break;
                        }
                        cabinetMacChange = cabinetMacChangeService.selectOne(new EntityWrapper<CabinetMacChange>()
                                .eq("new_mac", cabinetMacChange.getOldMac()).orderBy("ctime", false).last("limit 1"));

                    }
                }
            }
            List<String> list = new ArrayList<>();
            for(DeviceImage deviceImage : images){
                list.add(deviceImage.getUrl());
            }
            positionDto.setImgs(list);

            positionDto.setLimitDistance(SysConfigUtils.get(CommonSystemConfig.class).getLimitDistance());

            cabinetPositionDtos.add(positionDto);
        }

        return cabinetPositionDtos;
    }

    @Override
    public void checkAvail(String mac, String ctrlType){
        JSONObject jsonObject = redisService.getDeviceCurrentStatus(SpecialProduct.BOLIWEI_CABINET_PK, mac);
        if (jsonObject != null) {
	        BoliweiHeartAParam param = jsonObject.toJavaObject(BoliweiHeartAParam.class);
            if (param != null) {
                switch (ctrlType) {
                    case BoliweiCtrlAParam.CTRL_TYPE_BORROW:
                        if(param.getBorrow_avail() == null || param.getBorrow_avail() < 1){
                            LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_BATTERY);
                        }
                        break;
                    case BoliweiCtrlAParam.CTRL_TYPE_REMAND:
                        if(param.getRemand_avail() == null || param.getRemand_avail() < 1){
                            LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_TOW_DOOR);
                        }
                        break;
                    case BoliweiCtrlAParam.CTRL_TYPE_EXCHANGE:
                        if(param.getExchange_avail() == null || param.getExchange_avail() < 1){
                            if(param.getBorrow_avail() == null || param.getBorrow_avail() < 1){
                                LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_BATTERY);
                            }else {
                                LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_DOOR);
                            }
                        }
                        break;
                }
                return;
            }
        }
        LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_STATUS);
    }



    @Override
    public Page<DeviceExtCabinetDto> getAgentCabinetList(DeviceExtCabinetQueryDto queryDto ) {
        Pageable pageable = new Pageable();
        pageable.setSize(queryDto.getPageSize());
        pageable.setCurrent(queryDto.getCurrentPage());
        pageable.setQuery(queryDto);
        List<DeviceExtCabinetDto> cabinetDtos = deviceDao.getAgentCabinetList(pageable, queryDto);
        Page<DeviceExtCabinetDto> page = new Page<>();
        BeanUtils.copyProperties(pageable, page);
        page.setRecords(cabinetDtos);
        return page;
    }

    @Override
    public Page<Device> getAndroidCabinetPageList(Pageable<DeviceAndrCabinetQueryDto> pageableQueryDto) {

        DeviceAndrCabinetQueryDto queryDto = pageableQueryDto.getQuery();
        if (pageableQueryDto.getCurrent() < 1) {
            pageableQueryDto.setCurrent(1);
        }


        Integer current = pageableQueryDto.getCurrent ();
        Integer pageSize = pageableQueryDto.getSize ();

        EntityWrapper<Device> entityWrapper = new EntityWrapper<> ();
        entityWrapper.orderBy ("ctime",false);
        entityWrapper.eq ("is_deleted",DeleteStatus.NOT_DELETED.getCode ());
        entityWrapper.eq ("type",DeviceType.CABINET.getType ());
        entityWrapper.like ("version","android");

        if (!StringUtils.isEmpty (queryDto.getName ())){
            entityWrapper.like ("name",queryDto.getName ());
        }
        if (!StringUtils.isEmpty (queryDto.getMac ())){
            entityWrapper.like ("mac",queryDto.getMac ());
        }

        if (!StringUtils.isEmpty (queryDto.getCity ())){
            entityWrapper.like ("city",queryDto.getCity ());
        }

        if (Objects.nonNull (queryDto.getOnlineStatus ())){
            entityWrapper.eq ("online_status",queryDto.getOnlineStatus ());
        }


        if (Objects.nonNull (queryDto.getBeginTime ())&&Objects.nonNull (queryDto.getEndTime ())){
            entityWrapper.gt ("ctime",queryDto.getBeginTime ());
            entityWrapper.lt ("ctime",queryDto.getEndTime ());
        }

        if (queryDto.isGroupByCity ()){
            entityWrapper.groupBy ("city");
        }

        Page<Device> page = new Page<> ();
        page.setSize (pageSize);
        page.setCurrent (current);

        page = deviceService.selectPage (page,entityWrapper);

        return page ;
    }
    
    
    @Override
    public boolean querySimIccid(DeviceSimInfoQueryDto deviceSimInfoQueryDto) {


        List<String> cabinetMacList = deviceSimInfoQueryDto.getCabinetMac ();
        cabinetMacList.forEach (cabinetMac->{
            Device device =deviceService.getDeviceByMac (cabinetMac);
            if (Objects.nonNull (device)){
                boolean  success =false;
                boolean isNewCabinet = CabinetVersionUtils.isAndroidCabinet (device);
                if (isNewCabinet){
                    RemoteControllerAndrCabinetDto remoteControllerAndrCabinetDto = new RemoteControllerAndrCabinetDto ();
                    remoteControllerAndrCabinetDto.setCabinetAndrProtocolType (CabinetAndrProtocolType.CABINET_SIMCARD_ICCID.getType ());
                    success= boliweiCtrlService.remoteControllerAndrCabinet(device,remoteControllerAndrCabinetDto);
                }else{
                    BoliweiCabinetProtocol protocol = new BoliweiCabinetProtocol(BoliweiCabinetProtocol.OP_SIM_PARAM_A);
                    protocol.setTs(System.currentTimeMillis()+"");
                    String data = JSONObject.toJSONString(protocol);
                    success = DeviceControlAPI.remoteControlRaw(SpecialProduct.BOLIWEI_CABINET_PK, device.getGizDid(), data,null);
                }
              if (!success){
                  logger.error ("柜子{}发送查询命流量卡iccid令失败",cabinetMac);
              }
            }

        });


      return  true;
    }

    @Override
    public List<CabinetDoorInfoDto> cabinetDoorCaptureShot(String cabinetMac) {
        Device cabinetDevice = deviceService.getDeviceByMac (cabinetMac);
        if (Objects.isNull (cabinetDevice)){
            LeaseException.throwSystemException (LeaseExceEnums.DEVICE_DONT_EXISTS);
        }


        List<CabinetDoorInfoDto> result = new ArrayList<> ();
        List<DeviceExtCabinetDoor> deviceExtCabinetDoorList = deviceExtCabinetDoorService.getDeviceExtCabinetDoorList (cabinetMac);
        for (int i = 0; i < deviceExtCabinetDoorList.size (); i++) {
            DeviceExtCabinetDoor deviceExtCabinetDoor = deviceExtCabinetDoorList.get (i);
            if (deviceExtCabinetDoor.getIsDeleted ().equals (DeleteStatus.DELETED.getCode ())){
                continue;
            }
            CabinetDoorInfoDto cabinetDoorInfoDto = new CabinetDoorInfoDto ();
            cabinetDoorInfoDto.setBarSn (deviceExtCabinetDoor.getBarSn ());
            if (Objects.isNull (deviceExtCabinetDoor.getElectricity ())){
                cabinetDoorInfoDto.setBarElectricity (0);
            }else{
                cabinetDoorInfoDto.setBarElectricity (deviceExtCabinetDoor.getElectricity ());
            }

            cabinetDoorInfoDto.setDoorNo (deviceExtCabinetDoor.getSerial ());
            cabinetDoorInfoDto.setUtime (deviceExtCabinetDoor.getBarutime ());
            cabinetDoorInfoDto.setDoorStatus (deviceExtCabinetDoor.getDoorEnable ()); //0 启用的状态，1 禁用的状态
            if ("--".equals (deviceExtCabinetDoor.getBarSn ())||StringUtils.isEmpty (deviceExtCabinetDoor.getBarSn ())){
                cabinetDoorInfoDto.setExistBar (false);
            }else{
                cabinetDoorInfoDto.setExistBar (true);
            }
            String cabinetDoorStatusDesc = "";
            if (Objects.nonNull (deviceExtCabinetDoor.getDoorEnable ())){
                if (1==deviceExtCabinetDoor.getDoorEnable ()){
                    if (Objects.nonNull (deviceExtCabinetDoor.isDoor_if_open ())){
                        if (deviceExtCabinetDoor.isDoor_if_open ()){
                            cabinetDoorStatusDesc ="禁用,仓门打开";
                        }else{
                            cabinetDoorStatusDesc ="禁用,仓门关闭";
                        }
                    }else{
                        cabinetDoorStatusDesc="禁用";
                    }

                }else if (0==deviceExtCabinetDoor.getDoorEnable ()){
                    if (Objects.nonNull (deviceExtCabinetDoor.isDoor_if_open ())){
                        if (deviceExtCabinetDoor.isDoor_if_open ()){
                            cabinetDoorStatusDesc ="仓门打开";
                        }else{
                            cabinetDoorStatusDesc ="仓门关闭";
                        }
                    }else{
                        cabinetDoorStatusDesc="正常";
                    }

                }
            }

            cabinetDoorInfoDto.setDoor_if_open (deviceExtCabinetDoor.isDoor_if_open ());
            cabinetDoorInfoDto.setCabinetDoorStatusDesc (cabinetDoorStatusDesc);
            cabinetDoorInfoDto.setBattery_chip_realtime_highest_temperature (deviceExtCabinetDoor.getBatteryChipHighestTempture ());
            result.add (cabinetDoorInfoDto);
        }

        return result;
    }

    @Override
    public List<DeviceExtCabinetPositionVo> getCabinetPosition(DevicePositionQueryDto queryDto) {
        List<DeviceExtCabinetPositionDto> dtos = findByPosition(queryDto);
        List<DeviceExtCabinetPositionVo> list = new ArrayList<>(dtos.size());
        if(ParamUtil.isNullOrEmptyOrZero(dtos)){
            return list;
        }
        for(DeviceExtCabinetPositionDto dto : dtos){
            Integer borrowAvail = dto.getBorrowAvail(); //可借数
            Integer repayAvail = dto.getRepayAvail(); //可还电池数
            DeviceExtCabinetPositionVo vo = new DeviceExtCabinetPositionVo();
            BeanUtils.copyProperties(dto, vo);

            Object borrowAvailStr = borrowAvail;
            if(Objects.nonNull(borrowAvail) && borrowAvail >= 3){
                borrowAvailStr = "3+";
            }
            vo.setBorrowAvail(borrowAvailStr);

            Object repayAvailStr = repayAvail;
            if(Objects.nonNull(repayAvail) && repayAvail >= 1){
                repayAvailStr = "有";
            }
            vo.setRepayAvail(repayAvailStr);

            list.add(vo);
        }
        return list;
    }

    /* private ChinaArea[] extractChinaAreas(DeviceExtCabinetUpdateDto updateDto) {
        Integer[] areas = new Integer[]{updateDto.getProvince(), updateDto.getCity(), updateDto.getArea()};
        ChinaArea[] chinaAreas = new ChinaArea[3];

        for (int i = 0; i < areas.length; i++) {
            EntityWrapper<ChinaArea> wrapper = new EntityWrapper<>();
            wrapper.eq("code", areas[i]);
            chinaAreas[i] = chinaAreaDao.selectList(wrapper).stream().findFirst().orElse(null);
            if (chinaAreas[i] == null) {
                LeaseException.throwSystemException(LeaseExceEnums.GOVERNMENT_AREA_ERROR);
            }
        }

        return chinaAreas;
    }*/

    @Override
    public Boolean updateWifi(DeviceWifiUpdateDto dto) {
        String mac = dto.getMac();
        Integer type = dto.getType()?1:0;
        Device device = deviceService.getDeviceByMac(mac);
        if(Objects.isNull(device)){
            LeaseException.throwSystemException (LeaseExceEnums.DEVICE_DONT_EXISTS);
        }
        CabinetWifiSwitchDto cabinetWifiSwitchDto = new CabinetWifiSwitchDto();
        cabinetWifiSwitchDto.setIf_ap_on(type == 0 ? false : true);
        RemoteControllerAndrCabinetDto cabinetDto = new RemoteControllerAndrCabinetDto();
        cabinetDto.setWifiSwitchDto(cabinetWifiSwitchDto);
        cabinetDto.setCabinetAndrProtocolType(CabinetAndrProtocolType.WIFI_SWITCH.getType());
        cabinetDto.setEx(false);
        Date nowDate = new Date();
        for (int i =5; i > 0; i--) {
            boliweiCtrlService.remoteControllerAndrCabinet(device, cabinetDto);
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            Integer status = redisService.getCabinetHotspotStatus(mac).intValue();
            logger.info("柜子wifi缓存值,发送指令：{}", status);
            if(Objects.nonNull(status) && status != type){
                device.setWifiStatus(status);
                device.setUtime(nowDate);
                device.updateById();
                return true;
            }

        }
        return false;
    }

}
