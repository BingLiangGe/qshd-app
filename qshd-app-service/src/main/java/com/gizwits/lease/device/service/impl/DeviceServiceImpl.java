package com.gizwits.lease.device.service.impl;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.model.HttpRespObject;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.entity.SysUserExt;
import com.gizwits.boot.sys.service.SysUserExtService;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.boot.utils.*;
import com.gizwits.lease.app.utils.LeaseUtil;
import com.gizwits.lease.benefit.entity.ShareBenefitRuleDetailDevice;
import com.gizwits.lease.benefit.service.ShareBenefitRuleDetailDeviceService;
import com.gizwits.lease.benefit.service.ShareBenefitSheetService;
import com.gizwits.lease.boliwei.*;
import com.gizwits.lease.boliwei.BoliweiStateRParam.Door;
import com.gizwits.lease.cabinet.enums.CabinetAndrProtocolFrom;
import com.gizwits.lease.cabinet.enums.CabinetAndrProtocolType;
import com.gizwits.lease.cabinet.enums.DoorCodingStatus;
import com.gizwits.lease.china.entity.ChinaArea;
import com.gizwits.lease.china.service.ChinaAreaService;
import com.gizwits.lease.company.entity.Company;
import com.gizwits.lease.company.service.CompanyService;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.*;
import com.gizwits.lease.device.cabinet2.*;
import com.gizwits.lease.device.cabinet2.ota.dto.RemoteControllerAndrCabinetDto;
import com.gizwits.lease.device.dao.DeviceDao;
import com.gizwits.lease.device.dao.DeviceExtBatteryDao;
import com.gizwits.lease.device.dto.CtrlDoorChargeParam;
import com.gizwits.lease.device.dto.DeviceBarcodeFeedbackDto;
import com.gizwits.lease.device.dto.DeviceCommandLogDto;
import com.gizwits.lease.device.entity.*;
import com.gizwits.lease.device.entity.dto.*;
import com.gizwits.lease.device.event.EventDeviceStatusTypeEnum;
import com.gizwits.lease.device.service.*;
import com.gizwits.lease.device.vo.*;
import com.gizwits.lease.dms.device.dto.BatteryInOutCabinet2UsePasswordOptDto;
import com.gizwits.lease.dms.device.dto.BatteryInOutCabinetResultDto;
import com.gizwits.lease.dms.device.dto.BatteryInOutCabinetUserPasswordLoginDto;
import com.gizwits.lease.dms.device.dto.CabinetDeviceQueryDto;
import com.gizwits.lease.dms.device.entity.DmsBattery;
import com.gizwits.lease.dms.device.entity.DmsBatteryLifeRecord;
import com.gizwits.lease.dms.device.protocol.CabinetProtocol;
import com.gizwits.lease.dms.device.protocol.CtrlParam;
import com.gizwits.lease.dms.dto.*;
import com.gizwits.lease.dms.enums.BatterySourceEnums;
import com.gizwits.lease.dms.enums.BatteryStatus;
import com.gizwits.lease.dms.enums.CtrlTypeEnums;
import com.gizwits.lease.dms.enums.TypeEnums;
import com.gizwits.lease.dms.service.*;
import com.gizwits.lease.dms.user.entity.DmsUser;
import com.gizwits.lease.dms.user.entity.DmsUserBindCabinet;
import com.gizwits.lease.enums.*;
import com.gizwits.lease.event.BindGizwitsDeviceEvent;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.install.entity.InstallFeeRule;
import com.gizwits.lease.install.service.InstallFeeRuleService;
import com.gizwits.lease.manager.dto.OperatorAllotDeviceDto;
import com.gizwits.lease.manager.dto.OperatorExtDto;
import com.gizwits.lease.manager.entity.Agent;
import com.gizwits.lease.manager.entity.Manufacturer;
import com.gizwits.lease.manager.entity.Operator;
import com.gizwits.lease.manager.service.AgentService;
import com.gizwits.lease.manager.service.ManufacturerService;
import com.gizwits.lease.manager.service.OperatorService;
import com.gizwits.lease.model.DeviceAddressModel;
import com.gizwits.lease.model.MapDataEntity;
import com.gizwits.lease.model.dto.DeviceHistoricalTrackDto;
import com.gizwits.lease.operator.entity.OperatorExt;
import com.gizwits.lease.operator.service.OperatorExtService;
import com.gizwits.lease.order.dto.OffLineOrderDto;
import com.gizwits.lease.order.dto.OffLineOrderResultDto;
import com.gizwits.lease.order.dto.SendCommadDto;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.entity.OrderBatteryBase;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.pinkey.service.CabinetPinKeyService;
import com.gizwits.lease.product.dto.*;
import com.gizwits.lease.product.entity.Product;
import com.gizwits.lease.product.entity.ProductCommandConfig;
import com.gizwits.lease.product.entity.ProductDataPoint;
import com.gizwits.lease.product.entity.ProductServiceMode;
import com.gizwits.lease.product.service.*;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.user.service.UserWeixinService;
import com.gizwits.lease.util.*;
import com.gizwits.lease.utils.CabinetVersionUtils;
import com.gizwits.lease.utils.aes.AesCBCEncryptUtils;
import com.google.gson.Gson;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.RandomStringUtils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.awt.geom.Rectangle2D;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 设备表 服务实现类
 * </p>
 *
 * @author zhl
 * @since 2017-07-11
 */
@Service
public class DeviceServiceImpl extends ServiceImpl<DeviceDao, Device> implements DeviceService {
    protected static Logger logger = LoggerFactory.getLogger("DEVICE_LOGGER");

    @Autowired
    private DeviceDao deviceDao;

    @Autowired
    private DeviceExtBatteryDao deviceExtBatteryDao;

    @Autowired
    private OperatorService operatorService;

    @Autowired
    private OperatorExtService operatorExtService;

    @Autowired
    private ManufacturerService manufacturerService;

    @Autowired
    private SysUserExtService sysUserExtService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private ProductServiceModeService productServiceModeService;

    @Autowired
    private ProductServiceDetailService productServiceDetailService;

    @Autowired
    private DeviceLaunchAreaService deviceLaunchAreaService;

    @Autowired
    private ProductCommandConfigService productCommandConfigService;

    @Autowired
    private ProductDeviceChangeService productDeviceChangeService;

    @Autowired
    private ShareBenefitRuleDetailDeviceService shareBenefitRuleDetailDeviceService;

    @Autowired
    private ShareBenefitSheetService shareBenefitSheetService;

    @Autowired
    private OrderBaseService orderBaseService;

    @Autowired
    private BatteryLogUtil batteryLogUtil;

    @Autowired
    private ProductService productService;

    @Autowired
    private ProductDataPointService productDataPointService;

    @Autowired
    private UserWeixinService userWeixinService;

    @Autowired
    private DeviceGroupToDeviceService deviceGroupToDeviceService;

    @Autowired
    private AgentService agentService;

    @Autowired
    private UserService userService;

    @Autowired
    private DeviceServiceModeSettingService deviceServiceModeSettingService;


    @Autowired
    private DeviceToProductServiceModeService deviceToProductServiceModeService;

    @Autowired
    private InstallFeeRuleService installFeeRuleService;

    @Autowired
    private DeviceExtBatteryService deviceExtBatteryService;

	@Autowired
	private DeviceExtCabinetDoorService deviceExtCabinetDoorService;
	
	@Autowired
	private EventUtil event;


    @Autowired
    private IDmsUserService dmsUserService;

    @Autowired
    private IDmsBatteryLifeRecordService batteryLifeRecordService;

    @Autowired
    private IDmsBatteryService dmsBatteryService;
    @Autowired
    private DeviceExtCabinetPasswordService cabinetPasswordService;//TODO 柜子扩展，密码服务类

    @Autowired
    IDmsUserBindCabinetService userBindCabinetService;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private IOperationRecordService operationRecordService;
    @Autowired
    private BoliweiCtrlService boliweiCtrlService;
    @Autowired
    private CabinetPinKeyService cabinetPinKeyService;
    @Autowired
    private CompanyService companyService;

    @Autowired
    private ChinaAreaService chinaAreaService;
    @Autowired
    private MeituanPushLogUtil meituanPushLogUtil;

    @Autowired
    private CabinetControlLogUtil cabinetControlLogUtil;

    @Override
    public Integer countDeviceByProductId(Integer productId) {
        EntityWrapper<Device> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("product_id", productId).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());
        entityWrapper.ne("status", DeviceNormalStatus.WAIT_TO_ENTRY.getCode());
        entityWrapper.in("owner_id", sysUserService.resolveSysUserAllSubAdminIds(sysUserService.getCurrentUserOwner()));
        return selectCount(entityWrapper);

    }


    @Override
    public Integer countLeaseDeviceByProductId(Integer productId) {
        EntityWrapper<Device> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("product_id", productId).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());
        entityWrapper.ne("status", DeviceNormalStatus.WAIT_TO_ENTRY.getCode());
        entityWrapper.in("owner_id", sysUserService.resolveSysUserAllSubAdminIds(sysUserService.getCurrentUserOwner()));
        return selectCount(entityWrapper);

    }

    @Override
    public List<Integer> getProductIdByDeviceSno(List<String> snos) {
        EntityWrapper<Device> entityWrapper = new EntityWrapper<>();
        entityWrapper.in("sno", snos).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());
        List<Device> devices = selectList(entityWrapper);
        List<Integer> ids = new ArrayList<>();
        for (Device device : devices) {
            ids.add(device.getProductId());
        }
        return ids;
    }

    @Override
    public List<Integer> getDeviceLaunchAreaIdIdByDeviceSno(List<String> snos) {
        EntityWrapper<Device> entityWrapper = new EntityWrapper<>();
        entityWrapper.in("sno", snos).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());
        List<Device> devices = selectList(entityWrapper);
        List<Integer> ids = new ArrayList<>();
        for (Device device : devices) {
            ids.add(device.getLaunchAreaId());
        }
        return ids;
    }

    @Override
    public Integer countDeviceByDeviceLaunchAreaId(Integer deviceLaunchAreaId) {
        EntityWrapper<Device> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("launch_area_id", deviceLaunchAreaId)
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());
        return selectCount(entityWrapper);
    }


    /**
     * 通过设备ID获取设备所属的微信运营配置
     */
    public SysUserExt getWxConfigByDeviceId(String deviceId) {
        if (StringUtils.isEmpty(deviceId)) {
            return null;
        }
        Device device = selectById(deviceId);
        if (device == null) {
            return null;
        }

        return operatorService.getWxConfigByOperator(device.getOwnerId());
    }

    /**
     * 检查设备是否投入运营
     */
    public boolean checkDeviceIsInOperator(String deviceId) {
        if (StringUtils.isBlank(deviceId)) {
            return false;
        }
        Device device = selectById(deviceId);
        if (device == null) {

            return false;
        }
        if (ParamUtil.isNullOrEmptyOrZero(device.getOwnerId())) {
            return false;
        }
        Operator operator = operatorService.selectOne(new EntityWrapper<Operator>().eq("sys_account_id", device.getOwnerId()).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
        if (operator == null) {
            return false;
        }

        return Objects.equals(operator.getStatus(), StatusType.OPERATING.getCode());
    }


    /**
     * 获取设备直接运营商的SysUserid
     */
    public Integer getDeviceOperatorSysuserid(String deviceId) {
        if (StringUtils.isBlank(deviceId)) {
            return null;
        }
        Device device = selectById(deviceId);
        if (device == null) {
            return null;
        }
        if (ParamUtil.isNullOrEmptyOrZero(device.getOwnerId())) {
            return null;
        }
        Operator operator = operatorService.selectOne(new EntityWrapper<Operator>().eq("sys_account_id", device.getOwnerId()).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
        if (operator == null) {

            return null;
        }
        return operator.getSysAccountId();
    }

    @Override
    public Device getDeviceInfoBySno(String deviceSno) {
        EntityWrapper<Device> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("sno", deviceSno).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());
        return selectOne(entityWrapper);
    }

    /**
     * 根据Mac和ProductKey获取设备信息,如果数据库中不存在则插入一条消息
     */
    public Device getDeviceByMacAndPk(String mac, String productKey) {
        if (StringUtils.isBlank(mac) || StringUtils.isBlank(productKey)) {
            return null;
        }
        return redisService.lock(Device.class, mac, () -> {
            Device device = deviceDao.findByMacAndProductKey(mac, productKey);
            if (ParamUtil.isNullOrEmptyOrZero(device)) {
                device = insertFromReport(mac, productKey);                
            }
            return device;
        });
    }

    /**
     * 根据Mac和productKey插入设备，由于GDMS版的设备来源于设备上报，而不是手工录入，所以用此方法插入设备
     *
     * @param mac
     * @param productKey
     * @return
     */
    @Override
    public Device insertFromReport(String mac, String productKey) {
        if (StringUtils.isBlank(mac) || StringUtils.isBlank(productKey)) {
            return null;
        }
        Product product = productService.selectOne(new EntityWrapper<Product>().eq("gizwits_product_key", productKey).eq("status", 1).eq("is_deleted", 0));
        if (!product.getInsertFromCloud()) {
            return null;
        }
        if (!ParamUtil.isNullOrEmptyOrZero(product)) {
            Device device = new Device();
            Date now = new Date();
            device.setSno(getSno());
            device.setCtime(now);
            device.setUtime(now);
            device.setName("设备" + mac.substring(mac.length() - 6));
            device.setStatus(DeviceNormalStatus.ENTRY.getCode());
            device.setOnlineStatus(DeviceStatus.ONLINE.getCode());
            device.setWorkStatus(DeviceStatus.ONLINE.getCode());
            device.setActivateStatus(DeviceStatus.ONLINE.getCode());
            device.setActivatedTime(now);
            device.setMac(mac);
            device.setProductId(product.getId());
            device.setProductName(product.getName());
            // 上报的设备默认为厂商所有
            device.setSysUserId(product.getManufacturerId());
            device.setOwnerId(product.getManufacturerId());
            device.setOrigin(DeviceOriginType.REPORT.getCode());
            if(product.getGizwitsProductKey().equals(SpecialProduct.BOLIWEI_BATTERY_PK)) {
                device.setType(DeviceType.BATTERY.getType());
            }else if(product.getGizwitsProductKey().equals(SpecialProduct.BOLIWEI_CABINET_PK)){
                device.setType(DeviceType.CABINET.getType());
            }else {
                device.setType(DeviceType.NORMAL.getType());
            }
            insert(device);
            event.publish(device, EventDeviceStatusTypeEnum.MACHINE_REPORT, "设备上报初始化");
        }
        return null;
    }

    /**
     * 从机智云接口获取坐标
     */
    public DeviceAddressModel getDeviceAddressByGizwitsAPI(String productKey, String did, String mac) {
        return productKey.equals(SpecialProduct.BOLIWEI_BATTERY_PK) ?
                DeviceControlAPI.getDeviceGpsStandardProtocol(productKey, did) :
                DeviceControlAPI.getDeviceAddress(productKey, did);
    }

    /**
     * 根据设备上报的数据点调用高德地图接口
     */
    public DeviceAddressModel getDeviceAddressByGD(String productKey, String mac, String networkType) {
        if (StringUtils.isBlank(productKey) || StringUtils.isBlank(mac)) {
            return null;
        }
        if (!redisService.containsDeviceCurrentStatusData(productKey, mac)) {//设备还未上报数据点
            return null;
        }
        JSONObject cacheData = redisService.getDeviceCurrentStatus(productKey, mac);
        if (Objects.equals(cacheData, null)) {
            logger.warn("=====设备{}未上报相应的基站信息,无法执行定位操作======", mac);
            return null;
        }
        MapDataEntity mapDataEntity = JSONObject.parseObject(cacheData.toJSONString(), MapDataEntity.class);
        if (mapDataEntity == null || StringUtils.isBlank(mapDataEntity.getLac1())) {
            return null;
        }
        mapDataEntity.setImei("460");
        // TODO: 2017/8/26 mnc参数通过系统配置,判断是移动还是联通,0是移动，1是联通
        mapDataEntity.setMnc(networkType);
        mapDataEntity.setLac1(Integer.parseInt(mapDataEntity.getLac1(), 16) + "");
        mapDataEntity.setCellid1(Integer.parseInt(mapDataEntity.getCellid1(), 16) + "");
        mapDataEntity.setRssi1(Integer.parseInt(mapDataEntity.getRssi1(), 16) + "");

        mapDataEntity.setLac2(Integer.parseInt(mapDataEntity.getLac2(), 16) + "");
        mapDataEntity.setCellid2(Integer.parseInt(mapDataEntity.getCellid2(), 16) + "");
        mapDataEntity.setRssi2(Integer.parseInt(mapDataEntity.getRssi2(), 16) + "");

        mapDataEntity.setLac2(Integer.parseInt(mapDataEntity.getLac2(), 16) + "");
        mapDataEntity.setCellid2(Integer.parseInt(mapDataEntity.getCellid2(), 16) + "");
        mapDataEntity.setRssi2(Integer.parseInt(mapDataEntity.getRssi2(), 16) + "");

        mapDataEntity.setLac3(Integer.parseInt(mapDataEntity.getLac3(), 16) + "");
        mapDataEntity.setCellid3(Integer.parseInt(mapDataEntity.getCellid3(), 16) + "");
        mapDataEntity.setRssi3(Integer.parseInt(mapDataEntity.getRssi3(), 16) + "");


        return DeviceControlAPI.getDeviceAddressByGDMap(mapDataEntity);
    }

    /**
     * 设备控制
     */
    @Override
    public boolean remoteDeviceControl(String deviceId, String name, Object value) {
        if (ParamUtil.isNullOrEmptyOrZero(deviceId)) {
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        Device device = selectById(deviceId);
        if (device == null) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }
        if (StringUtils.isBlank(device.getGizDid())
                || DeviceStatus.OFFLINE.getCode().equals(device.getOnlineStatus())) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_OFFLINE);
        }
        Product product = productService.getProductByProductId(device.getProductId());
        return DeviceControlAPI.remoteControl(product.getGizwitsProductKey(), device.getGizDid(), name, value,null);

    }

    public boolean remoteDeviceControl(String deviceId, JSONObject attrs) {
        if (ParamUtil.isNullOrEmptyOrZero(deviceId)) {
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        Device device = selectById(deviceId);
        if (device == null) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }
        if (StringUtils.isBlank(device.getGizDid())
                || DeviceStatus.OFFLINE.getCode().equals(device.getOnlineStatus())) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_OFFLINE);
        }
        Product product = productService.getProductByProductId(device.getProductId());
        return DeviceControlAPI.remoteControl(product.getGizwitsProductKey(), device.getGizDid(), attrs,null);
    }

    /**
     * 获取设备的实时数据点状态
     */
    public String getDeviceNowTimeStatus(String deviceId) {
        if (ParamUtil.isNullOrEmptyOrZero(deviceId)) {
            return null;
        }
        Device device = selectById(deviceId);
        if (device == null) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }
        if (StringUtils.isBlank(device.getGizDid())) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_OFFLINE);
        }
        Product product = productService.getProductByProductId(device.getProductId());
        return DeviceControlAPI.deviceNowTimeData(device.getGizDid(), product.getGizwitsAppId());
    }

    /**
     * 下发设备实时状态查询指令,设备在2s内上报所有数据点
     */
    public boolean sendDeviceStatusQueryCommand(String deviceId, String username) {
        if (ParamUtil.isNullOrEmptyOrZero(deviceId)) {
            return false;
        }
        Device device = selectById(deviceId);
        if (device == null) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
            return false;
        }
        if (StringUtils.isBlank(device.getGizDid())) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_OFFLINE);
        }
        Product product = productService.getProductByProductId(device.getProductId());
        return DeviceControlAPI.sendDataQueryCommand(device.getGizDid(), product.getGizwitsProductKey());
    }

    /**
     * 根据订单发送控制指令
     */
    @Override
    public boolean remoteDeviceControlByOrder(OrderBase orderBase) {
        if (ParamUtil.isNullOrEmptyOrZero(orderBase.getSno())
                || ParamUtil.isNullOrEmptyOrZero(orderBase.getCommand())) {
            return false;
        }

        Device device = selectById(orderBase.getSno());
        if (device == null || ParamUtil.isNullOrEmptyOrZero(device.getGizDid())) {
            //获取设备的gizDid
            return false;
        }
        Product product = productService.getProductByProductId(device.getProductId());
        SendCommadDto sendCommadDto = new SendCommadDto ();
        sendCommadDto.setCabintMac (device.getMac ());
        sendCommadDto.setOrderBase (orderBase);
        sendCommadDto.setOrderType ("");
        return DeviceControlAPI.remoteControl(product.getGizwitsProductKey(), device.getGizDid(), orderBase.getCommand(),sendCommadDto);
    }

    /**
     * 更新设备的在线状态
     */
    public boolean updateDeviceOnOffLineStatus(String mac, String productKey, String did, boolean isOnline) {
        Device device = getDeviceByMacAndPk(mac, productKey);
        if (device != null && StringUtils.isNotBlank(did)) {
            device.setGizDid(did);
            device.setActivateStatus(DeviceActiveStatusType.ACTIVE.getCode());
            device.setUtime(new Date());
            if (isOnline) {
                baseMapper.updateActivateStatus(device.getSno(), new Date());
            }
            if (isOnline && !DeviceStatus.ONLINE.getCode().equals(device.getOnlineStatus())) {
                device.setOnlineStatus(DeviceStatus.ONLINE.getCode());
                if (device.getWorkStatus().equals(DeviceStatus.OFFLINE.getCode())) {
                    device.setWorkStatus(DeviceStatus.ONLINE.getCode());
                }
                device.setLastOnlineTime(new Date());
                device.setActivateStatus(DeviceActiveStatusType.ACTIVE.getCode());
                //
                // /***调整设备的经纬度信息***/
                // locationDeviceAddress(productKey, mac);
                //同步设备数据到天气拓展表
//                deviceExtWeatherService.save(device);
                ///event.publish(device.getSno(), EventDeviceStatusTypeEnum.MACHINE_REPORT, DeviceStatusEnum.ONLINE, "设备在线");
            } else if (!isOnline && !DeviceStatus.OFFLINE.getCode().equals(device.getOnlineStatus())) {
                device.setOnlineStatus(DeviceStatus.OFFLINE.getCode());

                device.setOfflineTime (new Date());//记录柜子的离线时间
                //event.publish(device.getSno(), EventDeviceStatusTypeEnum.MACHINE_REPORT, DeviceStatusEnum.OFFLINE, "设备离线");
            }
            return updateById(device);
        }

        return false;
    }

    @Override
    public List<String> getSnosByProductId(List<Integer> productId) {
        SysUser current = sysUserService.getCurrentUserOwner();
        List<Integer> userIds = sysUserService.resolveSysUserAllSubIds(current);
        EntityWrapper<Device> entityWrapper = new EntityWrapper<>();
        entityWrapper.in("product_id", productId).in("owner_id",userIds).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());
        List<Device> list = selectList(entityWrapper);
        List<String> snos = new ArrayList<>();
        for (Device d : list) {
            snos.add(d.getSno());
        }
        return snos;
    }

    public List<Integer> getDeviceLaunchAreaIdByProductId(Integer productId) {
        EntityWrapper<Device> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("product_id", productId).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());
        List<Device> deviceList = selectList(entityWrapper);
        List<Integer> deviceLaunchAreaId = new ArrayList<>();
        for (Device device : deviceList) {
            deviceLaunchAreaId.add(device.getLaunchAreaId());
        }
        return deviceLaunchAreaId;
    }
    
    public void addDevice(DeviceAddDto deviceAddDto) {
        SysUser sysUser = sysUserService.getCurrentUserOwner();
        Device device = new Device();
        /**
         * 因为设备有上报就会存在数据库，只是租赁版不显示在列表，而GDMS会显示在列表。
         * 这时候租赁版进行手工添加时，因为在列表没有，对于用户来说设备不可见，他就认为应该能直接添加，后端要做的是将旧设备的字段更新一下。
         * 而GDMS进行手工添加时，因为在列表是有的，对于用户来说设备已经存在，应该不能添加。
         * 这里通过UncheckOrigin字段去处理这样的逻辑。
         */
        Device oldDevice = getDeviceByMac(deviceAddDto.getMac());
        if (oldDevice != null) {
            if (deviceAddDto.getUncheckOrigin() == null || !oldDevice.getOrigin().equals(deviceAddDto.getUncheckOrigin())) {
                LeaseException.throwSystemException(LeaseExceEnums.DEVICE_EXISTS);
            }
            device.setSno(oldDevice.getSno());
        } else {
            String sno = getSno();
            device.setSno(sno);
        }

        device.setUtime(new Date());
        device.setCtime(new Date());

        //判断产品是否符合规则
        Product product = judgeProductIsExist(deviceAddDto.getProductId());
        if (Objects.isNull(product)) {
            LeaseException.throwSystemException(LeaseExceEnums.PRODUCT_DONT_EXISTS);
        }
        device.setMac(deviceAddDto.getMac());
        device.setName(deviceAddDto.getName());
        device.setLaunchAreaId(deviceAddDto.getDeviceLaunchAreaId());
        device.setLaunchAreaName(deviceAddDto.getDeivceLaunchAreaName());
        if (!ParamUtil.isNullOrEmptyOrZero(deviceAddDto.getProductServiceModeId())) {
            device.setServiceId(deviceAddDto.getProductServiceModeId());
            device.setServiceName(deviceAddDto.getProductServiceModeName());
        }

        device.setProductId(deviceAddDto.getProductId());
        device.setProductName(deviceAddDto.getProductName());
        device.setSysUserId(sysUser.getId());
        //关键
        device.setOwnerId(sysUser.getId());

        //创建二维码
        device = createQrcodeAndAuthDevice(device, product, sysUser, null);

        device.setStatus(0);
       /* device.setWorkStatus(1);
        device.setOnlineStatus(1);
        device.setFaultStatus(0);*/
        device.setSysUserId(sysUser.getId());
        device.setOrigin(DeviceOriginType.INPUT.getCode());
        insertOrUpdate(device);
        event.publish(device, EventDeviceStatusTypeEnum.MACHINE_REPORT, "用户添加设备");
    }

    /**
     * 返回含有二维码内容的device
     */
    @Override
    public Device createQrcodeAndAuthDevice(Device device, Product product, SysUser currentUser, DeviceQrcodeService.QrcodeListener qrcodeListener) {
        //根据当前登录用户获取公众号信息
        // SysUserExt sysUserExt = sysUserExtService.selectById(currentUser.getId());
        SysUserExt sysUserExt = operatorService.getWxConfigByOperator(currentUser.getId());
        Map<String, String> map = QrcodeUtil.createAndSaveQrcode(device, product, sysUserExt);
        if(map == null)LeaseException.throwSystemException(LeaseExceEnums.DEVICE_QRCODE_ERROR);
        //如果是生成微信二维码，则需要微信授权
        if (product.getQrcodeType().equals(QrcodeType.WEIXIN.getCode())) {
            //判断map中是否存在wxDid
            if (!map.containsKey("wxDid")) {
                LeaseException.throwSystemException(LeaseExceEnums.WEIXIN_DEVICE_ID_GET_ERROR);
            }
            device.setWxDid(String.valueOf(map.get("wxDid")));
            device.setWxTicket(String.valueOf(map.get("content")));
            deviceAuthResult(device, sysUserExt);
        } else if (product.getQrcodeType().equals(QrcodeType.WEB.getCode())) {
            device.setContentUrl(map.get("content"));
        }
        if (qrcodeListener != null && !qrcodeListener.doAfterCreateQrcode(String.valueOf(map.get("fileName")))) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_QRCODE_ERROR);
        }
        return device;
    }

    private Product judgeProductIsExist(Integer productId) {
        Product product = productService.selectById(productId);
        //如果产品被删除或者产品为空
        if (product.getIsDeleted().equals(1) || Objects.isNull(product)) {
            return null;
        }
        return product;
    }

    @Override
    public String getSno() {
        String sno = RandomStringUtils.random(20, false, true);
        if (judgeSnoIsExist(sno)) {
            sno = RandomStringUtils.random(20, false, true);
        }
        return sno;
    }


    private boolean judgeSnoIsExist(String sno) {
        EntityWrapper<Device> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("sno", sno).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());
        Device device = selectOne(entityWrapper);
        return !ParamUtil.isNullOrEmptyOrZero(device);
    }

    @Override
    public boolean judgeMacIsExsit(String mac) {
        return !ParamUtil.isNullOrEmptyOrZero(getDeviceByMac(mac));
    }

    /**
     * 获取指定设备的经纬度信息并更新到数据库
     */
    public Device locationDeviceAddress(String productKey, String mac) {
        Device device = getDeviceByMacAndPk(mac, productKey);
        if (Objects.isNull(device)) {
            logger.error("=====产品{}的设备{}不存在====", productKey, mac);
            return null;
        }
        Product product = productService.getProductByProductId(device.getProductId());
        if (Objects.isNull(product)) {
            logger.error("====产品ID为{}的产品PK{}不存在=====", device.getProductId(), productKey);
            return null;
        }
        DeviceAddressModel deviceAddressModel = null;
        if (product.getLocationType().equals(LocationType.GD.getCode())) {
            logger.info("====使用高德地图获取设备经纬度======");
            deviceAddressModel = getDeviceAddressByGD(product.getGizwitsProductKey(), device.getMac(), product.getNetworkType());
        } else if (product.getLocationType().equals(LocationType.GIZWITS.getCode())) {
            logger.info("====使用机智云接口获取设备经纬度======");
            if (StringUtils.isBlank(device.getGizDid())) {
                logger.error("====设备{}的GizDid为空,无法使用机智云接口获取设备经纬度====", device.getSno());
                return device;
            }
            deviceAddressModel = getDeviceAddressByGizwitsAPI(product.getGizwitsProductKey(), device.getGizDid(), device.getMac());
        }

        if (Objects.nonNull(deviceAddressModel)) {
            logger.info("====获取经纬度不为空==={}===", device.getMac());
            //定位后做额外操作 TODO 去掉=电子围栏event
            //CommonEventPublisherUtils.publishEvent(new DeviceLocationEvent("DeviceLocation", deviceAddressModel, device));

            device.setLatitude(deviceAddressModel.getLatitude());
            device.setLongitude(deviceAddressModel.getLongitude());
            device.setCountry(deviceAddressModel.getCountry());
            device.setProvince(deviceAddressModel.getProvince());
            device.setCity(deviceAddressModel.getCity());

            device.setUtime(new Date());
            updateById(device);
        }

        return device;
    }

    @Override
    public DeviceForDetailDto detail(String id) {
        Device device = selectById(id);
        Product product = productService.getProductByProductId(device.getProductId());
        device = locationDeviceAddress(product.getGizwitsProductKey(), device.getMac());

        if (Objects.isNull(device)) {
            LeaseException.throwSystemException(LeaseExceEnums.ENTITY_NOT_EXISTS);
        }
        DeviceForDetailDto result = new DeviceForDetailDto(device);
        result.setWorkStatusDesc(DeviceStatus.getShowName(device.getWorkStatus(), device.getFaultStatus(), device.getLock()));
        if (device.getFaultStatus().equals(DeviceStatus.FAULT.getCode())) {
            result.setWorkStatus(device.getFaultStatus());
        }

        result.setProductKey(product.getGizwitsProductKey());
        result.setLock(device.getLock());
        result.setOnlineStatusDesc(DeviceStatus.getName(result.getOnlineStatus()));
//        result.setServiceMode(resolveServiceMode(device.getServiceId()));
        //查看设备的所有收费模式
        List<Integer> modeIds = deviceToProductServiceModeService.resolveServiceModeIdBySno(id);
        if (!ParamUtil.isNullOrEmptyOrZero(modeIds)) {
            List<ProductServiceDetailForDeviceDto> serviceDetailForDeviceDtos = new ArrayList<>();
            for (Integer modeId : modeIds) {
                serviceDetailForDeviceDtos.add(resolveServiceMode(modeId));
            }
            result.setServiceMode(serviceDetailForDeviceDtos);
        }
        result.setLaunchArea(resolveLaunchArea(device.getLaunchAreaId()));
//        result.setCanModifyLaunchArea(deviceLaunchAreaAssignService.canModify(device.getLaunchAreaId()));
        result.setBelongOperatorName(resolveOwner(device.getOwnerId()));
        result.setControlCommands(getDeviceControlCommandWithNowStatus(product, device.getMac()));
        //判断设备运营商是否存在
        Integer operatorSysUserId = getDeviceOperatorSysuserid(id);
        if (operatorSysUserId != null) {
            Operator operator = operatorService.getOperatorByAccountId(operatorSysUserId);
            if (operator != null) {
                result.setLogoUrl(operator.getLogoUrl());
                result.setDescription(operator.getDescription());
                result.setWebSite(operator.getWebSite());
                result.setPhone(operator.getPhone());

                OperatorExtDto extDto = new OperatorExtDto();
                extDto.setLogoUrl(operator.getLogoUrl());
                extDto.setDescription(operator.getDescription());
                extDto.setPhone(operator.getPhone());

                EntityWrapper<OperatorExt> extEntityWrapper = new EntityWrapper<>();
                extEntityWrapper.eq("operator_id", operator.getId());
                OperatorExt operatorExt = operatorExtService.selectOne(extEntityWrapper);
                if (operatorExt != null) {
                    BeanUtils.copyProperties(operatorExt, extDto);
                }
                result.setOperatorExt(extDto);
            }
        }

        //初装费
        InstallFeeRule installFeeRule = installFeeRuleService.getRuleByDevice(device);
        if(installFeeRule!=null) {
            result.setInstallFee(installFeeRule.getFee());
        }

        //查看是否有权限修改
        SysUser userOwner = sysUserService.getCurrentUserOwner();
        //查看是否能够添加多个收费模式
        result.setCanAddMoreServiceMode(sysUserService.resolveAddMoreServiceMode(userOwner));
        if (Objects.equals(device.getOwnerId(), userOwner.getId())) {
            result.setCanModify(true);
            result.setCanModifyLaunchArea(true);
//            result.setCanModifyServiceMode(true);
        }
        result.setCanModifyServiceMode(true);
        return result;
    }

    @Override
    public ManageDeviceDetailDto getDeviceDetail(String sno) {
        Device device = selectById(sno);
        if (device == null) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }
        DeviceShowDto dto = getDeviceShowDto(device);
        ManageDeviceDetailDto result = new ManageDeviceDetailDto();
        BeanUtils.copyProperties(dto, result);
        result.setLongitude(device.getLongitude());
        result.setLatitude(device.getLatitude());
        return result;
    }

    @Override
    public DeviceForDetailDto detailForApp(String id) {
        Device device = selectById(id);

        if (Objects.isNull(device)) {
            LeaseException.throwSystemException(LeaseExceEnums.ENTITY_NOT_EXISTS);
        }

        Product product = productService.getProductByProductId(device.getProductId());
        DeviceForDetailDto result = new DeviceForDetailDto(device);
        result.setWorkStatusDesc(DeviceStatus.getShowName(device.getWorkStatus(), device.getFaultStatus(), device.getLock()));
        if (device.getFaultStatus().equals(DeviceStatus.FAULT.getCode())) {
            result.setWorkStatus(device.getFaultStatus());
        }

        result.setProductKey(product.getGizwitsProductKey());
        result.setOnlineStatusDesc(DeviceStatus.getName(result.getOnlineStatus()));
        //查看设备的所有收费模式
        List<Integer> modeIds = deviceToProductServiceModeService.resolveServiceModeIdBySno(id);
        if (!ParamUtil.isNullOrEmptyOrZero(modeIds)) {
            List<ProductServiceDetailForDeviceDto> serviceDetailForDeviceDtos = new ArrayList<>();
            for (Integer modeId : modeIds) {
                serviceDetailForDeviceDtos.add(resolveServiceMode(modeId));
            }
            result.setServiceMode(serviceDetailForDeviceDtos);
        }
        result.setLaunchArea(resolveLaunchArea(device.getLaunchAreaId()));
//        result.setCanModifyLaunchArea(deviceLaunchAreaAssignService.canModify(device.getLaunchAreaId()));
        result.setBelongOperatorName(resolveOwner(device.getOwnerId()));
        result.setControlCommands(getDeviceControlCommandWithNowStatus(product, device.getMac()));
        //判断设备运营商是否存在
        Integer operatorSysUserId = getDeviceOperatorSysuserid(id);
        if (operatorSysUserId != null) {
            Operator operator = operatorService.getOperatorByAccountId(operatorSysUserId);
            if (operator != null) {
                result.setLogoUrl(operator.getLogoUrl());
                result.setDescription(operator.getDescription());
                result.setWebSite(operator.getWebSite());
                result.setPhone(operator.getPhone());

                OperatorExtDto extDto = new OperatorExtDto();
                extDto.setLogoUrl(operator.getLogoUrl());
                extDto.setDescription(operator.getDescription());
                extDto.setPhone(operator.getPhone());

                EntityWrapper<OperatorExt> extEntityWrapper = new EntityWrapper<>();
                extEntityWrapper.eq("operator_id", operator.getId()).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());
                OperatorExt operatorExt = operatorExtService.selectOne(extEntityWrapper);
                if (operatorExt != null) {
                    BeanUtils.copyProperties(operatorExt, extDto);
                }
                result.setOperatorExt(extDto);
            }
        }

        return result;
    }

    private List<ProductCommandForDeviceDetailDto> getDeviceControlCommandWithNowStatus(Product product, String mac) {
        List<ProductCommandConfig> commandConfigList = productCommandConfigService.selectList(
                new EntityWrapper<ProductCommandConfig>()
                        .eq("product_id", product.getId())
                        .eq("command_type", CommandType.CONTROL.getCode())
                        .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                        .eq("is_show", ShowType.DISPLAY.getCode()));
        if (CollectionUtils.isNotEmpty(commandConfigList)) {
            List<ProductCommandForDeviceDetailDto> result = new ArrayList<>();
            for (ProductCommandConfig commandConfig : commandConfigList) {
                ProductCommandForDeviceDetailDto deviceDetailDto = new ProductCommandForDeviceDetailDto(commandConfig);
                if (redisService.containsDeviceCurrentStatusData(product.getGizwitsProductKey(), mac)) {
                    JSONObject cacheData = redisService.getDeviceCurrentStatus(product.getGizwitsProductKey(), mac);
                    JSONObject command = JSONObject.parseObject(commandConfig.getCommand());
                    if (command.containsKey("displayName")) {
                        String displayName = command.getString("displayName");
                        deviceDetailDto.setValue(cacheData.get(displayName));
                    }
                }
                result.add(deviceDetailDto);
            }
            return result;
        }

        return null;
    }

    private void resolveModifyLaunchArea(DeviceForDetailDto result) {
        if (Objects.isNull(result.getLaunchArea())) {
            result.setCanModifyLaunchArea(true);
        } else {

        }
    }

    @Override
    public boolean update(DeviceForUpdateDto dto) {
        Device exist = selectById(dto.getSno());
        EntityWrapper<Device> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("mac", dto.getMac()).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()).ne("sno", exist.getSno());
        Device device = selectOne(entityWrapper);
        if (Objects.nonNull(device)) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_MAC_EXISTS);
        }

        exist.setUtime(new Date());
        resolveBasic(exist, dto);
        resolveOperation(exist, dto);
        return updateAllColumnById(exist);
    }

    @Override
    public int deviceAuthResult(Device device, SysUserExt sysUserExt) {
        List<DeviceAuth> deviceAuths = new ArrayList<>();
        //由于微信绑定设备需要记录mac并且长度不能长于16的16进制的字符串
        String mac = device.getMac().substring(device.getMac().length() - 12, device.getMac().length());
        DeviceAuth deviceAuth = new DeviceAuth(device.getWxDid(), mac);
        deviceAuths.add(deviceAuth);
        String res = userWeixinService.authorizeDevice(deviceAuths, sysUserExt);
        logger.info("设备" + device.getSno() + "," + device.getWxDid() + "微信授权结果" + res);

        JSONObject jsonRes = JSON.parseObject(res);
        int errcode = 1;
        if (jsonRes.containsKey("resp")) {
            errcode = jsonRes.getJSONArray("resp").getJSONObject(0)
                    .getInteger("errcode");
        }
        return errcode;
    }

    @Override
    public List<DeviceShowDto> getDeviceByGroupId(Integer groupId) {
        List<DeviceGroupToDevice> deviceGroupToDevices = deviceGroupToDeviceService.selectList(new EntityWrapper<DeviceGroupToDevice>().eq("device_group_id", groupId));
        if (CollectionUtils.isNotEmpty(deviceGroupToDevices)) {
            Set<String> deviceSnos = deviceGroupToDevices.stream().map(DeviceGroupToDevice::getDeviceSno).collect(Collectors.toSet());
            List<Device> devices = selectBatchIds(new ArrayList<>(deviceSnos));
            return devices.stream().map(this::getDeviceShowDto).collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    @Override
    public BatchDeviceWebSocketVo getInfoForControlBatchDevice(BatchDevicePageDto data) {
        SysUser currentUser = sysUserService.getCurrentUser();
        if (Objects.isNull(currentUser)) {
            LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
        }
        List<String> snoList = data.getSnoList();
        if (Objects.isNull(snoList) || snoList.size() == 0) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }
        List<Device> deviceList = selectBatchIds(snoList);
        if (Objects.isNull(deviceList) || deviceList.size() == 0) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }
        if (ParamUtil.isNullOrZero(deviceList.get(0).getProductId())) {
            LeaseException.throwSystemException(LeaseExceEnums.PRODUCT_DONT_EXISTS);
        }
        Product product = productService.selectById(deviceList.get(0).getProductId());
        if (Objects.isNull(product)) {
            LeaseException.throwSystemException(LeaseExceEnums.PRODUCT_DONT_EXISTS);
        }

        //根据product找到数据点
        List<ProductDataPoint> dts = productDataPointService.selectList(new EntityWrapper<ProductDataPoint>().eq("product_id", product.getId()));
        if (dts.size() == 0 || Objects.isNull(dts)) {
            LeaseException.throwSystemException(LeaseExceEnums.DATA_POINT_ILLEGAL_PARAM);
        }
        List<ProductDataPointDto> productDataPointDtos = new ArrayList<>();
        for (ProductDataPoint dt : dts) {
            productDataPointDtos.add(new ProductDataPointDto(dt));
        }

        String userToken = redisService.getUserTokenByUserName(currentUser.getId() + "");
        String uid = redisService.getUidByUsername(currentUser.getId() + "");
        if (StringUtils.isEmpty(userToken) || StringUtils.isEmpty(uid)) {//该操作只操作userToken和uid，其他passcode和host都不处理
            String res = GizwitsUtil.createUser(currentUser.getId() + "", product.getGizwitsAppId());
            JSONObject json = JSONObject.parseObject(res);
            redisService.setUserTokenByUsername(currentUser.getId() + "", String.valueOf(json.get("uid")),
                    String.valueOf(json.get("token")),
                    Long.valueOf(String.valueOf(json.get("expire_at"))));
            userToken = String.valueOf(json.get("token"));
            uid = String.valueOf(json.get("uid"));
        }
        String host = "sandbox.gizwits.com";
        String port = "8080";
        List<String> didList = new ArrayList<>();
        for (int i = 0; i < deviceList.size(); ++i) {
            Device device = deviceList.get(i);
            String res = GizwitsUtil.bindDevice(device.getMac(), product, userToken);
            JSONObject json = JSONObject.parseObject(res);
            if (!Objects.isNull(json.get("host")) && !Objects.isNull(json.get("ws_port"))) {
                host = String.valueOf(json.get("host"));
                port = String.valueOf(json.get("ws_port"));
            }
            didList.add(device.getGizDid());
        }
        BatchDeviceWebSocketVo batchDeviceWebSocketVo = new BatchDeviceWebSocketVo();
        batchDeviceWebSocketVo.setUid(uid);
        batchDeviceWebSocketVo.setToken(userToken);
        batchDeviceWebSocketVo.setBatchDeviceDetailWebSocketVo(new BatchDeviceDetailWebSocketVo(didList, port, port, host));
        batchDeviceWebSocketVo.setGizAppId(product.getGizwitsAppId());
        batchDeviceWebSocketVo.setDataPoints(productDataPointDtos);
        return batchDeviceWebSocketVo;
    }

    @Override
    public String getSnoByOpenid(String openid) {
        String sno = deviceDao.getSnoByOpenid(openid, OrderStatus.USING.getCode());
        return sno;

    }

    /**
     * 兼容续费单的判断
     *
     * @param sno
     * @param canRent
     */
    @Override
    public void checkDeviceIsRenting(String sno, boolean canRent) {
        Device device = getDeviceInfoBySno(sno);
        if (Objects.isNull(device)) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }
        if (DeviceStatus.OFFLINE.getCode().equals(device.getOnlineStatus())) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_OFFLINE);
        }
        if (!canRent && DeviceStatus.USING.getCode().equals(device.getWorkStatus())) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_INUSING_FAIL);
        }
        //投放点判断
        DeviceLaunchArea deviceLaunchArea = deviceLaunchAreaService.getLaunchAreaInfoById(device.getLaunchAreaId());
        if (Objects.isNull(deviceLaunchArea)) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_WITHOUT_LAUNCH_AREA);
        }
        //运营商运营
        SysUserExt sysUserExt = getWxConfigByDeviceId(sno);
        if (Objects.isNull(sysUserExt)) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_NOT_IN_OPERATOR);
        }
        //TODO 博力威不需要运营商，暂时屏蔽，后面再想解决方案
        // Operator operator = operatorService.selectOne(new EntityWrapper<Operator>().eq("sys_account_id", device.getOwnerId()));
        // if (Objects.isNull(operator)) {
        //     LeaseException.throwSystemException(LeaseExceEnums.DEVICE_NOT_IN_OPERATOR);
        // }
    }


    @Override
    public Boolean checkDeviceIfUsedByOpenid(Device device, String openId) {
        if (Objects.isNull(device)) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }
        OrderBase orderBase = orderBaseService.getUsingOrderByOpenid(device.getSno(), openId);
        return !Objects.isNull(orderBase) && device.getSno().equals(orderBase.getSno());
    }

    private void resolveOperation(Device exist, DeviceForUpdateDto dto) {
        boolean has = false;
        if (Objects.nonNull(dto.getServiceId()) && Objects.nonNull(dto.getServiceName())
                && !dto.getServiceId().equals(exist.getServiceId())) {
            has = true;
            checkDeviceServiceMode(exist, dto.getServiceId());
            exist.setServiceId(dto.getServiceId());
            exist.setServiceName(dto.getServiceName());
        }
        if (Objects.nonNull(dto.getLaunchAreaId()) && Objects.nonNull(dto.getLaunchAreaName())
                && !dto.getLaunchAreaId().equals(exist.getLaunchAreaId())) {
            has = true;
            exist.setLaunchAreaId(dto.getLaunchAreaId());
            exist.setLaunchAreaName(dto.getLaunchAreaName());
        }
        if (!Objects.equals(dto.getInstallUserName(), exist.getInstallUserName())) {
            has = true;
            exist.setInstallUserName(dto.getInstallUserName());
        }
        if (!Objects.equals(dto.getInstallUserProvince(), exist.getInstallUserProvince())) {
            has = true;
            exist.setInstallUserProvince(dto.getInstallUserProvince());
        }
        if (!Objects.equals(dto.getInstallUserCity(), exist.getInstallUserCity())) {
            has = true;
            exist.setInstallUserCity(dto.getInstallUserCity());
        }
        if (!Objects.equals(dto.getInstallUserArea(), exist.getInstallUserArea())) {
            has = true;
            exist.setInstallUserArea(dto.getInstallUserArea());
        }
        if (!Objects.equals(dto.getInstallUserAddress(), exist.getInstallUserAddress())) {
            has = true;
            exist.setInstallUserAddress(dto.getInstallUserAddress());
        }
        if (!Objects.equals(dto.getInstallUserMobile(), exist.getInstallUserMobile())) {
            has = true;
            exist.setInstallUserMobile(dto.getInstallUserMobile());
        }
        if (has) {
            publishEvent(exist.getSno(), ProductOperateType.DEVICE_OPERATION);
        }
    }

    private void checkDeviceServiceMode(Device device, Integer newServiceModeId) {
        //判断新的收费模式是否是免费模式
        EntityWrapper<ProductServiceMode> serviceModeEntityWrapper = new EntityWrapper<>();
        serviceModeEntityWrapper.eq("id", newServiceModeId).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());
        ProductServiceMode productServiceMode = productServiceModeService.selectOne(serviceModeEntityWrapper);
        if (Objects.isNull(productServiceMode)) {
            logger.error("=====收费模式{}不存在=====", newServiceModeId);
            LeaseException.throwSystemException(LeaseExceEnums.ENTITY_NOT_EXISTS);
        }
        if (StringUtils.isNotBlank(productServiceMode.getCommand())) {
            Product product = productService.getProductByProductId(device.getProductId());
            if (StringUtils.isBlank(device.getGizDid())
                    || !DeviceControlAPI.remoteControl(product.getGizwitsProductKey(), device.getGizDid(), productServiceMode.getCommand(),null)) {
                logger.warn("====设备{}修改收费模式为{}并下发指令{}失败,将指令放入缓存,等设备上线后下发=====", device.getSno(), productServiceMode.getId(), productServiceMode.getCommand());
                redisService.cacheDeviceControlCommand(product.getGizwitsProductKey(), device.getMac(), productServiceMode.getCommand());
            }
        }
        if (productServiceMode.getIsFree().equals(BooleanEnum.FALSE.getCode())) {//收费的设置不需要判断上级设置情况
            return;
        }

        //对于免费的收费模式需要判断上级给当前设备设置的收费模式类型
        EntityWrapper<DeviceServiceModeSetting> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("sno", device.getSno()).eq("assign_account_id", device.getOwnerId()).eq("is_deleted", BooleanEnum.FALSE.getCode());
        DeviceServiceModeSetting deviceServiceModeSetting = deviceServiceModeSettingService.selectOne(entityWrapper);
        if (Objects.nonNull(deviceServiceModeSetting)) {
            if (deviceServiceModeSetting.getIsFree().equals(BooleanEnum.FALSE.getCode())) {//上级给设备设置的是收费类型而非免费,禁止用户修改设备收费模式
                LeaseException.throwSystemException(LeaseExceEnums.DEVICE_PARENT_SERVICE_MODE_SETTING_LIMIT);
            }
        }
    }

    private void resolveBasic(Device exist, DeviceForUpdateDto dto) {
        if (Objects.nonNull(dto.getMac()) && Objects.nonNull(dto.getName())) {
            exist.setMac(dto.getMac());
            exist.setName(dto.getName());
            publishEvent(exist.getSno(), ProductOperateType.DEVICE_BASIC);
        }
    }

    private void publishEvent(String deviceSno, ProductOperateType operateType) {
        productDeviceChangeService.publishChangeEvent(deviceSno, operateType);
    }

    private DeviceLaunchAreaForDeviceDto resolveLaunchArea(Integer launchAreaId) {
        if (Objects.nonNull(launchAreaId)) {
            DeviceLaunchArea deviceLaunchArea = deviceLaunchAreaService.selectById(launchAreaId);
            if (Objects.nonNull(deviceLaunchArea)) {
                return new DeviceLaunchAreaForDeviceDto(deviceLaunchArea);
            }
        }
        return null;
    }

    @Override
    public ProductServiceDetailForDeviceDto resolveServiceMode(Integer serviceId) {
        if (Objects.nonNull(serviceId)) {
            ProductServiceMode mode = productServiceModeService.selectById(serviceId);
            if (Objects.nonNull(mode)) {
                ProductServiceDetailForDeviceDto dto = new ProductServiceDetailForDeviceDto(mode);
                dto.setPriceAndNumDtoList(productServiceDetailService.getProductPriceDetailByServiceModeId(serviceId));
                return dto;
            }
        }
        return null;
    }

    @Override
    public Integer countByServiceId(Integer serviceId) {
        SysUser sysUser = sysUserService.getCurrentUserOwner();
        EntityWrapper<DeviceToProductServiceMode> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("service_mode_id", serviceId)
                .in("sys_user_id", sysUserService.resolveSysUserAllSubAdminIds(sysUser))
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());
        return deviceToProductServiceModeService.selectCount(entityWrapper);
    }

    @Override
    public Page<DeviceShowDto> listPage(Pageable<DeviceQueryDto> pageable) {

        Page<Device> page = new Page<>();
        BeanUtils.copyProperties(pageable, page);
        DeviceQueryDto queryDto = pageable.getQuery();
        if(Objects.nonNull(queryDto)){
            if (!ParamUtil.isNullOrEmptyOrZero(queryDto.getWorkStatus()) && queryDto.getWorkStatus().equals(DeviceStatus.FAULT.getCode())) {
                queryDto.setFaultStatus(queryDto.getWorkStatus());
                queryDto.setWorkStatus(null);
            }
        }

        Wrapper<Device> wrapper = new EntityWrapper<>();
        if(queryDto.getCabinetType().equals(1)){
            wrapper.eq("type",queryDto.getCabinetType());
        }
        wrapper.eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()).orderBy("last_online_time", false);

        Page<Device> page1 = selectPage(page,
                QueryResolverUtils.parse(pageable.getQuery(), wrapper));
        List<Device> devices = page1.getRecords();
        Page<DeviceShowDto> result = new Page<>();
        BeanUtils.copyProperties(page1, result);
        List<DeviceShowDto> list = new ArrayList<>(devices.size());
        for (Device device : devices) {
            list.add(getDeviceShowDto(device));
        }
        result.setRecords(list);
        return result;
    }

    @Override
    public Page<DeviceShowDto> getListForManage(SysUser sysUser, Pageable<DeviceQueryDto> pageable) {
        Page<DeviceShowDto> result = new Page<>();
        BeanUtils.copyProperties(pageable, result);

        List<DeviceLaunchArea> deviceLaunchAreaList = deviceLaunchAreaService.getListByMaintainerId(sysUser.getId());
        if (CollectionUtils.isEmpty(deviceLaunchAreaList)) {
            result.setRecords(Collections.emptyList());
            return result;
        }
        List<Integer> deviceLaunchAreaIdList = deviceLaunchAreaList.stream().map(DeviceLaunchArea::getId).collect(Collectors.toList());
        if (pageable.getQuery() == null) {
            pageable.setQuery(new DeviceQueryDto());
        }
        pageable.getQuery().setDeviceLaunchAreaIdList(deviceLaunchAreaIdList);

        Page<Device> page = new Page<>();
        BeanUtils.copyProperties(pageable, page);
        page = selectPage(page, QueryResolverUtils.parse(pageable.getQuery(), new EntityWrapper<>()));
        BeanUtils.copyProperties(page, result);
        result.setRecords(page.getRecords().stream().map(item -> getDeviceShowDto(item)).collect(Collectors.toList()));
        return result;
    }

    @Override
    public int getDeviceCountForManage(SysUser sysUser) {
        List<DeviceLaunchArea> deviceLaunchAreaList = deviceLaunchAreaService.getListByMaintainerId(sysUser.getId());
        if (CollectionUtils.isEmpty(deviceLaunchAreaList)) {
            return 0;
        }
        List<Integer> deviceLaunchAreaIdList = deviceLaunchAreaList.stream().map(DeviceLaunchArea::getId).collect(Collectors.toList());
        Wrapper<Device> wrapper = new EntityWrapper();
        wrapper.in("launch_area_id", deviceLaunchAreaIdList);
        wrapper.eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());
        wrapper.ne("status", DeviceNormalStatus.WAIT_TO_ENTRY.getCode());
        return selectCount(wrapper);
    }

    @Override
    public Page<DeviceShowDto> currentListPage(Pageable<DeviceQueryDto> pageable, Integer type) {

        Page<Device> page = new Page<>();
        BeanUtils.copyProperties(pageable, page);

        Wrapper<Device> wrapper = new EntityWrapper<>();
        wrapper.orderBy("last_online_time", false);
        switch (type) {
            case 1:
                wrapper.isNull("launch_area_name");
                break;
            case 2:
                wrapper.isNotNull("launch_area_name");
                break;
            default:
                break;
        }

        Page<Device> page1 = selectPage(page,
                QueryResolverUtils.parse(pageable.getQuery(), wrapper));
        List<Device> devices = page1.getRecords();
        Page<DeviceShowDto> result = new Page<>();
        BeanUtils.copyProperties(page1, result);
        List<DeviceShowDto> list = new ArrayList<>(devices.size());
        for (Device device : devices) {
            list.add(getDeviceShowDto(device));
        }
        result.setRecords(list);
        return result;
    }

    private String getServiceModeForDevice(Device device) {
        List<Integer> modeIds = deviceToProductServiceModeService.resolveServiceModeIdBySno(device.getSno());
        if (!ParamUtil.isNullOrEmptyOrZero(modeIds)) {
            List<String> modeNameList = modeIds.stream().map(modeId -> {
                ProductServiceMode mode = productServiceModeService.selectById(modeId);
                if (mode == null) {
                    return null;
                }
                return mode.getName();
            }).collect(Collectors.toList());
            return StringUtils.join(modeNameList, ",");
        }
        return null;
    }

    private DeviceShowDto getDeviceShowDto(Device device) {
        DeviceShowDto deviceShowDto = new DeviceShowDto();
        deviceShowDto.setSno(device.getSno());
        deviceShowDto.setMac(device.getMac());
        deviceShowDto.setName(device.getName());
        deviceShowDto.setLastOnLineTime(device.getLastOnlineTime());
        deviceShowDto.setProduct(device.getProductName());
        deviceShowDto.setLaunchArea(device.getLaunchAreaName());
        deviceShowDto.setDoors(device.getDoors());
        String serviceMode = getServiceModeForDevice(device);
        if (serviceMode == null) {
            deviceShowDto.setServiceMode(device.getServiceName());
        } else {
            deviceShowDto.setServiceMode(serviceMode);
        }
        deviceShowDto.setLock(device.getLock());
        String onLineStatus = DeviceOnlineStatus.getName(device.getOnlineStatus());
        String workStatus = DeviceStatus.getShowName(device.getWorkStatus(), device.getFaultStatus(), device.getLock());
        deviceShowDto.setWorkStatus(device.getWorkStatus());
        deviceShowDto.setWorkStatusDesc(workStatus);
        String status = DeviceStatus.getName(device.getStatus());
        deviceShowDto.setOnlineStatus(onLineStatus);
        deviceShowDto.setActivateStatus(device.getActivateStatus());
        deviceShowDto.setActivateStatusDesc(DeviceActiveStatusType.getName(device.getActivateStatus()));
        Operator operator = operatorService.selectOne(new EntityWrapper<Operator>().eq("sys_account_id", device.getOwnerId()).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
        if (Objects.nonNull(operator)) {
            deviceShowDto.setBelongOperatorName(operator.getName());
        }
        Agent agent = agentService.getAgentBySysAccountId(device.getOwnerId());
        if (Objects.nonNull(agent)) {
            deviceShowDto.setBelongOperatorName(agent.getName());
        }
        DeviceLaunchArea deviceLaunchArea = deviceLaunchAreaService.getLaunchAreaInfoById(device.getLaunchAreaId());
        if (!ParamUtil.isNullOrEmptyOrZero(deviceLaunchArea)) {
            deviceShowDto.setProvince(deviceLaunchArea.getProvince());
            deviceShowDto.setAddress(deviceLaunchArea.getAddress());
            deviceShowDto.setCity(deviceLaunchArea.getCity());
            deviceShowDto.setArea(deviceLaunchArea.getArea());
        }

        deviceShowDto.setStatus(status);
        return deviceShowDto;
    }

    @Override
    public String resolveOwner(Integer ownerId) {
        if (Objects.nonNull(ownerId)) {
            Operator operator = operatorService.selectOne(new EntityWrapper<Operator>().eq("sys_account_id", ownerId).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
            if (Objects.nonNull(operator)) {
                return operator.getName();
            }
            Agent agent = agentService.selectOne(new EntityWrapper<Agent>().eq("sys_account_id", ownerId).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
            if (Objects.nonNull(agent)) {
                return agent.getName();
            }
        }
        return null;
    }


    @Override
    public String deleteDevice(List<String> snos) {
        List<String> fails = new LinkedList<>();
        StringBuilder sb = new StringBuilder();
        for (String sno : snos) {
            Device device = selectById(sno);
            if (!ParamUtil.isNullOrEmptyOrZero(device)) {
                //判断是否拥有删除此设备的权限
                if (manufacturerService.selectOne(new EntityWrapper<Manufacturer>().eq("sys_account_id", device.getOwnerId()).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())) != null) {
                    device.setUtime(new Date());
                    device.setIsDeleted(DeleteStatus.DELETED.getCode());
                    updateById(device);

                    //删除换电柜，推送到美团项目  2020.01.13
                    DeviceResultDto deviceResultDto = new DeviceResultDto();
                    BeanUtils.copyProperties(device, deviceResultDto);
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
                    deviceResultDto.setShowInClient(false);
                    deviceDto.put("cabinet", deviceResultDto);
                    jsonArray.add(deviceDto);
                    //新增换电柜
                    JSONObject deviceDto2 = new JSONObject();
                    deviceDto2.put("syncContent", 2);
                    deviceResultDto.setShowInClient(false);
                    deviceDto2.put("cabinet", deviceResultDto);
                    jsonArray.add(deviceDto2);
                    //String url = "http://meituan.qishilidian.com/meituan/cabinet/incrementsync";
                    //HttpRespObject httpRespObject = HttpUtil.sendPost(url, jsonArray.toJSONString(), null);
                    meituanPushLogUtil.meituanIncrementsync(jsonArray);

                    //删除分润与设备的对应关系
                    ShareBenefitRuleDetailDevice detailDevice = new ShareBenefitRuleDetailDevice();
                    detailDevice.setUtime(new Date());
                    detailDevice.setIsDeleted(DeleteStatus.DELETED.getCode());
                    EntityWrapper<ShareBenefitRuleDetailDevice> entityWrapper = new EntityWrapper<>();
                    entityWrapper.eq("sno",sno);
                    shareBenefitRuleDetailDeviceService.updateById(detailDevice);

                    RemoteControllerAndrCabinetDto remoteControllerAndrCabinetDto = new RemoteControllerAndrCabinetDto ();
                    CabinetExistDto cabinetExistDto = new CabinetExistDto ();
                    cabinetExistDto.setExist_backend (false);
                    cabinetExistDto.setShow_in_client (false);
                    remoteControllerAndrCabinetDto.setCabinetExistDto (cabinetExistDto);
                    remoteControllerAndrCabinetDto.setCabinetAndrProtocolType (CabinetAndrProtocolType.CABINET_EXIST_BACKEND.getType ());
                    boliweiCtrlService.remoteControllerAndrCabinet (device,remoteControllerAndrCabinetDto);
                } else {
                    fails.add(device.getMac());
                }

                if (Objects.equals(DeviceType.BATTERY.getType(), device.getType())) {
                    deviceExtBatteryDao.deleteSoft(device.getSno());
                }
            }
        }
        switch (fails.size()) {
            case 0:
                sb.append("删除成功");
                break;
            case 1:
                sb.append("设备mac[" + fails.get(0) + "]已有归属，请先解绑设备并重试。");
                break;
            case 2:
                sb.append("设备mac[" + fails.get(0) + "],[" + fails.get(1) + "]已有归属，请先解绑设备并重试。");
                break;
            default:
                sb.append("设备mac[" + fails.get(0) + "],[" + fails.get(1) + "]等已有归属，请先解绑设备并重试。");
                break;
        }
       return sb.toString();
    }

    @Override
    public boolean generateShareSheet(List<Device> devices, Boolean isUnbind) {
        return shareBenefitSheetService.generateShareBenefitSheetForDevices(devices, isUnbind);
    }

    @Override
    public List<Device> listDeviceByOperatorId(List<Integer> operatorIds) {
        EntityWrapper<Device> entityWrapper = new EntityWrapper<>();
        entityWrapper.in("operator_id", operatorIds).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());
        return selectList(entityWrapper);
    }

    public DeviceWebSocketVo getInfoForControlDevice(DevicePageDto data) {
        //不断的获取orderNo的订单的状态是否为USING
        OrderBase orderBase = orderBaseService.selectById(data.getOrderNo());
        //如果是退款就返回错误信息
        if (OrderStatus.REFUNDING.getCode().equals(orderBase.getOrderStatus())
                || OrderStatus.REFUND_FAIL.getCode().equals(orderBase.getOrderStatus())
                || OrderStatus.REFUNDED.getCode().equals(orderBase.getOrderStatus())) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_START_FAIL);
        }
        if (!orderBase.getOrderStatus().equals(OrderStatus.USING.getCode())) {
            logger.warn("===============>订单状态" + orderBase.getOrderStatus() + "不符合获取websocket信息");
            return null;
        }
        //如果为USING将设备的gizwits的内容返回出去
        Device device = getDeviceInfoBySno(data.getSno());
        if (Objects.isNull(device) || device.getIsDeleted() == 1) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }
        //如订单的设备号与设备号不一样
        if (!orderBase.getSno().equals(device.getSno())) {
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        //根据sno查找product
        Product product = productService.getProductByProductId(device.getProductId());
        if (Objects.isNull(product) || product.getIsDeleted() == 1) {
            LeaseException.throwSystemException(LeaseExceEnums.PRODUCT_DONT_EXISTS);
        }
        //根据product找到数据点
        List<ProductDataPoint> dts = productDataPointService.selectList(new EntityWrapper<ProductDataPoint>().eq("product_id", product.getId()));
        if (dts.size() == 0 || Objects.isNull(dts)) {
            LeaseException.throwSystemException(LeaseExceEnums.DATA_POINT_ILLEGAL_PARAM);
        }
        List<ProductDataPointDto> productDataPointDtos = new ArrayList<>();
        for (ProductDataPoint dt : dts) {
            productDataPointDtos.add(new ProductDataPointDto(dt));
        }
        User user = userService.getUserByIdOrOpenidOrMobile(orderBase.getUserId() + "");
        String userToken = redisService.getUserTokenByUserName(user.getUsername());
        String uid = redisService.getUidByUsername(user.getUsername());
        //如果从redis中获取不到，则重新获取
        if (StringUtils.isEmpty(userToken) || StringUtils.isEmpty(uid)) {//该操作只操作userToken和uid，其他passcode和host都不处理
            String res = GizwitsUtil.createUser(user.getUsername(), product.getGizwitsAppId());
            JSONObject json = JSONObject.parseObject(res);
            redisService.setUserTokenByUsername(user.getUsername(), String.valueOf(json.get("uid")),
                    String.valueOf(json.get("token")),
                    Long.valueOf(String.valueOf(json.get("expire_at"))));
            userToken = String.valueOf(json.get("token"));
            uid = String.valueOf(json.get("uid"));
        }
        DeviceWebSocketVo deviceWebSocketVo = new DeviceWebSocketVo();
        deviceWebSocketVo.setUid(uid);
        deviceWebSocketVo.setToken(userToken);
        deviceWebSocketVo.setDeviceDetailWebSocketVo(new DeviceDetailWebSocketVo(device.getGizDid(), device.getGizWsPort(), device.getGizWssPort(), device.getGizHost()));
        deviceWebSocketVo.setGizAppId(product.getGizwitsAppId());
        deviceWebSocketVo.setDataPoints(productDataPointDtos);
        return deviceWebSocketVo;
    }


    @Override
    public DeviceWebSocketVo getInfoForControlDevice2(DevicePageDto data) {
        User user = userService.getCurrentUser();
        String sno = data.getSno();
        Device device = selectById(sno);
        if (Objects.isNull(device) || device.getIsDeleted() == 1) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }
        Product product = productService.getProductByDeviceSno(sno);
        if (Objects.isNull(product) || product.getIsDeleted() == 1) {
            LeaseException.throwSystemException(LeaseExceEnums.PRODUCT_DONT_EXISTS);
        }

        //在机智云绑定设备
        //判断redis里面是否存在token和uid等信息
        if (StringUtils.isEmpty(redisService.getUserTokenByUserName(user.getUsername()))) {
            //TODO 家博会期间使用superAppId
//            String res = GizwitsUtil.createUser(user.getUsername(), product.getGizwitsAppId());
            String res = GizwitsUtil.createUser(user.getUsername(), "799cf934e497415eaf5b743f451b6aa6");
            JSONObject json = JSONObject.parseObject(res);
            redisService.setUserTokenByUsername(user.getUsername(), String.valueOf(json.get("uid")),
                    String.valueOf(json.get("token")),
                    Long.valueOf(String.valueOf(json.get("expire_at"))));
            //异步绑定设备
            CommonEventPublisherUtils.publishEvent(new BindGizwitsDeviceEvent("BindGizwitsDevice", product.getId(), String.valueOf(json.get("token")), sno, user.getUsername()));
        } else { //如果存在就绑定该设备
            String userToken = redisService.getUserTokenByUserName(user.getUsername());
            CommonEventPublisherUtils.publishEvent(new BindGizwitsDeviceEvent("BindGizwitsDevice", product.getId(), userToken, sno, user.getUsername()));
        }


        //根据product找到数据点
        List<ProductDataPoint> dts = productDataPointService.selectList(new EntityWrapper<ProductDataPoint>().eq("product_id", product.getId()));
        if (dts.size() == 0 || Objects.isNull(dts)) {
            LeaseException.throwSystemException(LeaseExceEnums.DATA_POINT_ILLEGAL_PARAM);
        }
        List<ProductDataPointDto> productDataPointDtos = new ArrayList<>();
        for (ProductDataPoint dt : dts) {
            productDataPointDtos.add(new ProductDataPointDto(dt));
        }

        String userToken = redisService.getUserTokenByUserName(user.getUsername());
        String uid = redisService.getUidByUsername(user.getUsername());
        //如果从redis中获取不到，则重新获取
        if (StringUtils.isEmpty(userToken) || StringUtils.isEmpty(uid)) {//该操作只操作userToken和uid，其他passcode和host都不处理
            String res = GizwitsUtil.createUser(user.getUsername(), product.getGizwitsAppId());
            JSONObject json = JSONObject.parseObject(res);
            redisService.setUserTokenByUsername(user.getUsername(), String.valueOf(json.get("uid")),
                    String.valueOf(json.get("token")),
                    Long.valueOf(String.valueOf(json.get("expire_at"))));
            userToken = String.valueOf(json.get("token"));
            uid = String.valueOf(json.get("uid"));
        }
        DeviceWebSocketVo deviceWebSocketVo = new DeviceWebSocketVo();
        deviceWebSocketVo.setUid(uid);
        deviceWebSocketVo.setToken(userToken);
        deviceWebSocketVo.setDeviceDetailWebSocketVo(new DeviceDetailWebSocketVo(device.getGizDid(), device.getGizWsPort(), device.getGizWssPort(), device.getGizHost()));
        deviceWebSocketVo.setGizAppId(product.getGizwitsAppId());
        deviceWebSocketVo.setDataPoints(productDataPointDtos);
        return deviceWebSocketVo;
    }

    @Override
    public List<String> deviceAllotOperator(OperatorAllotDeviceDto operatorAllotDeviceDto) {

        List<String> snos = new ArrayList<>();
        List<Device> devices = selectBatchIds(operatorAllotDeviceDto.getSno());
        for (Device device : devices) {
            if (judgeSnoIsAllot(device)) {
                snos.add(device.getSno());
            } else {
                device.setOwnerId(operatorAllotDeviceDto.getOwnerId());
                updateById(device);
            }
        }
        return snos;
    }

    @Override
    public boolean judgeSnoIsAllot(Device device) {
        boolean flag = false;
        SysUser sysUser = sysUserService.getCurrentUserOwner();
        if (!Objects.equals(device.getOwnerId(), sysUser.getId())) {
            flag = true;
        }
        return flag;
    }

    @Override
    public MJDeviceDetailDto deviceDetailForMahjong(String sno) {
        SysUser user = sysUserService.getCurrentUser();
        Device device = selectOne(new EntityWrapper<Device>().eq("sno", sno)
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
        if (Objects.isNull(device)) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }
        MJDeviceDetailDto deviceDetailDto = new MJDeviceDetailDto(device);
        deviceDetailDto.setWorkStatus(device.getWorkStatus());
        deviceDetailDto.setWorkStatusDesc(DeviceWorkStatus.getName(device.getWorkStatus()));
        if (Objects.equals(device.getOwnerId(), user.getId())) {
            deviceDetailDto.setIsModifyLaunchArea(1);
            deviceDetailDto.setIsModifyServiceMode(1);
        }
        Product product = productService.getProductByDeviceSno(device.getSno());
        if (Objects.isNull(product)) {
            LeaseException.throwSystemException(LeaseExceEnums.PRODUCT_DONT_EXISTS);
        }

        deviceDetailDto.setOnlineStatus(device.getOnlineStatus());
        deviceDetailDto.setOnlineStatusDesc(DeviceOnlineStatus.getName(device.getOnlineStatus()));

       /* JSONObject jsonObject = redisService.getDeviceControlCommand(product.getGizwitsProductKey(), device.getMac());
        if (Objects.nonNull(jsonObject)) {
            String voltage = jsonObject.getString("Voltage");
            Boolean Switch = jsonObject.getBoolean("Switch");
            deviceDetailDto.setVoltage(voltage);
            if (Switch) {
                deviceDetailDto.setIsOpen(1);
            } else {
                deviceDetailDto.setIsOpen(0);
            }
        }*/
        DeviceLaunchArea deviceLaunchArea = deviceLaunchAreaService.getLaunchAreaInfoById(device.getLaunchAreaId());
        if (!ParamUtil.isNullOrEmptyOrZero(deviceLaunchArea)) {
            deviceDetailDto.setProvince(deviceLaunchArea.getProvince());
            deviceDetailDto.setCity(deviceLaunchArea.getCity());
            deviceDetailDto.setArea(deviceLaunchArea.getArea());
            deviceDetailDto.setAddress(deviceLaunchArea.getAddress());
        }

        return deviceDetailDto;
    }

    @Override
    public List<String> deviceDeleteLaunchArea(DeviceWithLaunchArea deviceWithLaunchArea) {
        List<String> snos = new ArrayList<>();
        Integer launchAreaId = deviceWithLaunchArea.getLaunchAreaId();
        logger.info("投放点id=" + launchAreaId + "设备序列号：" + deviceWithLaunchArea.getSno().toString());
        List<Device> devices = selectBatchIds(deviceWithLaunchArea.getSno());
        for (Device device : devices) {
            if (!Objects.equals(device.getLaunchAreaId(), launchAreaId)) {
                snos.add(device.getSno());
            } else {
                device.setLaunchAreaId(null);
                device.setLaunchAreaName(null);
                boolean flag = updateAllColumnById(device);
                if (!flag) {
                    snos.add(device.getSno());
                }
            }
        }
        return snos;
    }

    @Override
    public List<String> deviceWithLaunchArea(DeviceWithLaunchArea deviceWithLaunchArea) {
        List<String> snos = new ArrayList<>();
        Integer launchAreaId = deviceWithLaunchArea.getLaunchAreaId();
        DeviceLaunchArea deviceLaunchArea = deviceLaunchAreaService.selectById(launchAreaId);
        List<Device> devices = selectBatchIds(deviceWithLaunchArea.getSno());
        for (Device device : devices) {
            if (!ParamUtil.isNullOrEmptyOrZero(device.getLaunchAreaId())) {
                snos.add(device.getSno());
            } else {
                device.setLaunchAreaId(launchAreaId);
                device.setLaunchAreaName(deviceLaunchArea.getName());
                boolean flag = updateById(device);
                if (!flag) {
                    snos.add(device.getSno());
                }
            }
        }
        return snos;
    }

    @Override
    public List<String> getFireFailSnos(ListDeviceForFireDto dto) {
        List<String> snos = new ArrayList<>();
        for (String sno : dto.getSnos()) {
            if (ParamUtil.isNullOrEmptyOrZero(dto.getAttrs())) {
                if (!remoteDeviceControl(sno, dto.getName(), dto.getValue())) {
                    snos.add(sno);
                }
            } else {
                if (!remoteDeviceControl(sno, dto.getAttrs())) {
                    snos.add(sno);
                }
            }
        }
        return snos;
    }

    public void sendCallOutToManage(Device device) {
        if (Objects.isNull(device)) {
            logger.error("====设备信息为空====");
            return;
        }
        if (Objects.isNull(device.getLaunchAreaId())) {
            logger.error("====设备{}未设置投放点====", device.getSno());
            return;
        }
        DeviceLaunchArea deviceLaunchArea = deviceLaunchAreaService.selectById(device.getLaunchAreaId());
        if (Objects.isNull(deviceLaunchArea)) {
            logger.error("===设备{}的投放点{}不存在====", device.getSno(), device.getLaunchAreaId());
            return;
        }
        SysUserExt sysUserExt = getWxConfigByDeviceId(device.getSno());
        if (Objects.isNull(sysUserExt)) {
            logger.error("===设备{}未找到相关的微信配置=====", device.getSno());
            return;
        }
        SysUserExt toUser = sysUserExtService.selectById(deviceLaunchArea.getMaintainerId());
        if (Objects.isNull(toUser)) {
            logger.error("===设备{}的投放点{}的维护人员{}不存在=====", device.getSno(), deviceLaunchArea.getId(), deviceLaunchArea.getMaintainerId());
            return;
        }
        if (Objects.isNull(toUser.getWxOpenId())) {
            logger.error("===设备{}的投放点{}的维护人员{}未配置微信openID=====", device.getSno(), deviceLaunchArea.getId(), deviceLaunchArea.getMaintainerId());
            return;
        }

        JSONObject sendData = new JSONObject();
        sendData.put("touser", sysUserExt.getWxOpenId());
        sendData.put("template_id", SysConfigUtils.get(CommonSystemConfig.class).getMahjongCallTemplateId());

        JSONObject firstData = new JSONObject();
        firstData.put("value", "您好，有新的呼叫。");
        firstData.put("color", "#173177");

        JSONObject keyword2 = new JSONObject();
        keyword2.put("value", deviceLaunchArea.getName() + "--" + device.getMac());
        keyword2.put("color", "#173177");

        JSONObject keyword1 = new JSONObject();
        keyword1.put("value", com.gizwits.boot.utils.DateKit.getTimestampString(new Date()));
        keyword1.put("color", "#173177");

        JSONObject remarkData = new JSONObject();
        remarkData.put("value", "请及时处理。");
        remarkData.put("color", "#173177");

        JSONObject body = new JSONObject();
        body.put("first", firstData);
        body.put("keyword1", keyword1);
        body.put("keyword2", keyword2);
        body.put("remark", remarkData);

        sendData.put("data", body);
        logger.info("====发送串货信息信息-====>>>" + body);
        //发送模板消息
        WxUtil.sendTemplateNotice(sendData.toJSONString(), sysUserExt);
    }

    @Override
    public Device getDeviceByQrcode(String qrcode) {
        Wrapper<Device> wrapper = new EntityWrapper<>();
        wrapper.eq("wx_ticket", qrcode).or().eq("content_url", qrcode);
        return selectOne(wrapper);
    }

    @Override
    public Device getDeviceByMac(String mac) {
        Wrapper<Device> wrapper = new EntityWrapper<>();
        wrapper.eq("mac", mac).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());
        return selectOne(wrapper);
    }

    public Device getlastDeletedCabinetDeviceByMac(String mac){
        Wrapper<Device> wrapper = new EntityWrapper<>();
        wrapper.eq("mac", mac)
                .eq ("type",DeviceType.CABINET.getType ())
                .eq("is_deleted", DeleteStatus.DELETED.getCode())
                .orderBy ("ctime",false)
                .last ("limit 1");

        return selectOne(wrapper);
    }

    /**
     * 柜子未能设置仓门编码的情况下不允许用户下订单
     * @param cabinetMac
     */
    @Override
    public void checkCabinet2DoorCodingStatus(String cabinetMac) {
        String doorCodingStatusStr = redisService.getCabinet2DoorCodingStatus (cabinetMac);
        if (StringUtils.isNotEmpty (doorCodingStatusStr)&&!"null".equals (doorCodingStatusStr)){
            Integer doorCodingStatus = Integer.valueOf (doorCodingStatusStr);
            if (DoorCodingStatus.UNCODED.getStatus ().equals (doorCodingStatus)){
                LeaseException.throwSystemException(LeaseExceEnums.DEVICE_NOT_SET_DOOR_CODING);
            }
        }
    }

    @Override
    public Device selectById(String sno) {
        Wrapper<Device> wrapper = new EntityWrapper<>();
        wrapper.eq("sno", sno).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());
        return selectOne(wrapper);
    }

    @Override
    public List<DeviceProductShowDto> show(String sno) {
        Device device = getDeviceInfoBySno(sno);
        if (ParamUtil.isNullOrEmptyOrZero(device)) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }
        ProductCommandConfigForQueryDto queryDto = new ProductCommandConfigForQueryDto();
        queryDto.setProductId(device.getProductId());
        queryDto.setCommandType("SHOW");
        List<ProductCommandConfigForDetailDto> detailDtos = productCommandConfigService.list(queryDto);
        Product product = productService.getProductByDeviceSno(sno);
        JSONObject existDevice = redisService.getDeviceCurrentStatus(product.getGizwitsProductKey(), device.getMac());
        logger.info("getDeviceCurrentStatus mac {} {}", device.getMac(), existDevice.toJSONString());
        List<DeviceProductShowDto> showDtos = new ArrayList<>(detailDtos.size());
        if (!ParamUtil.isNullOrEmptyOrZero(existDevice)) {
            for (ProductCommandConfigForDetailDto detailDto : detailDtos) {
                DeviceProductShowDto deviceProductShowDto = new DeviceProductShowDto();
                String identityName = detailDto.getIdentityName();
                if (StringUtils.isEmpty(identityName)) {
                    identityName = JSONObject.parseObject(detailDto.getCommand()).getString("name");
                }
                String range = JSONObject.parseObject(detailDto.getCommand()).getString("value");
                deviceProductShowDto.setRange(range);
                String value = existDevice.getString(identityName);
                logger.info("get value by identity name {} mac {} -> value {}", identityName, device.getMac(), value);
                JSONObject jsonObject = new JSONObject();
                jsonObject.put(detailDto.getName(), value);
                deviceProductShowDto.setJsonObject(jsonObject);
                deviceProductShowDto.setShowType(detailDto.getShowType());
                showDtos.add(deviceProductShowDto);
            }
        }
        return showDtos;
    }

    @Override
    public void updateLockFlag(String sno, Integer abnormalTimes, Boolean lock) {
        Device forUpdate = new Device();
        forUpdate.setSno(sno);
        forUpdate.setAbnormalTimes(abnormalTimes);
        forUpdate.setLock(lock);
        updateById(forUpdate);
    }

    @Override
    public void assingModeOrArea(DeviceAssignDto deviceAssignDto) {
        SysUser sysUser = sysUserService.getCurrentUser();
        EntityWrapper<Device> entityWrapper = new EntityWrapper<>();
        Device device = new Device();
        switch (deviceAssignDto.getType()) {
            case 1:
                ProductServiceMode serviceMode = productServiceModeService.getProductServiceMode(deviceAssignDto.getAssignId());
                if (ParamUtil.isNullOrEmptyOrZero(serviceMode)) {
                    LeaseException.throwSystemException(LeaseExceEnums.SERVICE_MODE_NOT_EXIST);
                }
                deviceToProductServiceModeService.batchInsertBySno(deviceAssignDto);
                break;
            case 2:
                DeviceLaunchArea launchArea = deviceLaunchAreaService.getLaunchAreaInfoById(deviceAssignDto.getAssignId());
                if (ParamUtil.isNullOrEmptyOrZero(launchArea) || !sysUser.getId().equals(launchArea.getSysUserId())) {
                    LeaseException.throwSystemException(LeaseExceEnums.DEVICE_LAUNCH_AREA_CANT_ASSIGN);
                }
                entityWrapper.in("sno", deviceAssignDto.getSno());
                device.setLaunchAreaId(launchArea.getId());
                device.setLaunchAreaName(launchArea.getName());
                device.setUtime(new Date());
                update(device, entityWrapper);
                break;
            default:
                break;
        }

    }

    @Override
    public List<DeviceDistanceDto> findByPosition(DevicePositionQueryDto queryDto) {
        if (queryDto.getRadius() == null && queryDto.getRectangle() == null) {
            LeaseException.throwSystemException(LeaseExceEnums.ILLEGAL_PARAMETERS);
        }
        if (queryDto.getRectangle() == null) {
            Rectangle2D rectangle = GeoUtil.rectangle(queryDto.getLatitude(), queryDto.getLongitude(), queryDto.getRadius());
            queryDto.setRectangle(new DevicePositionQueryRectangleDto());
            queryDto.getRectangle().setX1(rectangle.getMinX());
            queryDto.getRectangle().setX2(rectangle.getMaxX());
            queryDto.getRectangle().setY1(rectangle.getMinY());
            queryDto.getRectangle().setY2(rectangle.getMaxY());
        }
        List<DeviceDistanceDto> devices = deviceDao.selectByPosition(queryDto);
        return devices;
    }

    @Override
    public JSONObject getCurrentStatusBySno(String sno) {
        Device device = selectById(sno);
        if(device == null){
            // 兼容博力威未上线的电池
            DeviceExtBattery deviceExtBattery = deviceExtBatteryDao.selectById(sno);
            if (deviceExtBattery == null) {
                LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
            }
            return redisService.getDeviceCurrentStatus(SpecialProduct.BOLIWEI_BATTERY_PK, deviceExtBattery.getBarCode());
        }
        Product product = productService.selectById(device.getProductId());
        JSONObject jsonObject = redisService.getDeviceCurrentStatus(product.getGizwitsProductKey(), device.getMac());
        if (SpecialProduct.BOLIWEI_BATTERY_PK.equals (product.getGizwitsProductKey ())){
            if (Objects.nonNull (jsonObject)){
                logger.error ("电池sno:{}的状态:{}",sno,jsonObject.toJSONString ());
//                电池sno:84757360623728664480的状态:{"battery_soc":"100","status_time":1563331726769}
            }else{
                logger.error ("电池sno:{}的状态获取为空!!!!",sno);
            }

        }
        return jsonObject;
    }

	@Autowired
	private IDeviceBarcodeFeedbackService deviceBarcodeFeedbackService;

	@Override
    public List<DeviceBatteryReportVo> getUncontrolledBatteryReport(int timeCacheMillis,Map<String, String> params){
        EntityWrapper<Device> where = new EntityWrapper<>();
        if(null != params){ //增加参数查询，-_-! 脏数据 6k+ 怎么玩？
        	Set<String> ks = params.keySet();
        	for(String k:ks){
        		String v = params.get(k);
        		where.eq(k, v);
        	}
        }
        //Calendar calendar = Calendar.getInstance();//此时打印它获取的是系统当前时间
        //calendar.add(Calendar.DATE, -1);    //得到前一天
        //String  yestedayDate = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss").format(calendar.getTime());
        //where.eq("is_deleted", "0");//.lt("utime", yestedayDate);
        List<Device> devicesAll = selectList(where); 
        List<Device> list  = new ArrayList<Device>();
        List<String> cabinetIds = new ArrayList<String>(); 
        for (Device device : devicesAll) {
        	if(2 == device.getType().intValue()){ //电池
            	if(0 != device.getIsDeleted().intValue()){
            		continue;//过滤删除掉的数据，但下面的脏数据用到
            	}
        		list.add(device);
        	}else if(1 == device.getType().intValue()){ //柜子
        		cabinetIds.add(device.getSno());
        	}
		}
        //不在订单, 获取在使用中的 Mac 地址
        List<String> orderIds = getInUseOrderSnos();
        StringBuffer debug = new StringBuffer();
        debug.append("在用户订单中 " + orderIds.size() + "\n");
                
		Set<String> feedbackSets = getFactoryFeedback();
        debug.append("在工厂反馈中 " + feedbackSets.size() + "\n");
        
        CabinetBatteryInfoDto cabinetBatteryMap = getCabinetBatteryInfo(timeCacheMillis);
        debug.append("在柜子中 " + cabinetBatteryMap.getCabinetSnos().size() + "\n");
		
        Set<String> orderCabinetIds = new HashSet<String>(orderIds);
        debug.append("去掉订单重复电池SNO（脏数据）后，订单数量 " + orderCabinetIds.size() + "\n");
        //debug.append("user order " + snosNotIn +"\n");
        //debug.append("cabinet2 " + cabinetBatteryMap.getCabinetSnos() +"\n");
        orderCabinetIds.addAll(cabinetBatteryMap.getCabinetSnos());
        orderCabinetIds.addAll(feedbackSets);
        debug.append("合计在(订单 + 工厂反馈 + 柜子)中 " + orderCabinetIds.size() + "\n");
               
        
        debug.append("过滤柜子的脏数据: ");
        for (Iterator<String> iterator = orderCabinetIds.iterator(); iterator.hasNext();) {
			String sno = iterator.next();
			if(cabinetIds.contains(sno)){
				iterator.remove();//过滤掉可能包含的柜子，脏数据
				debug.append(sno+",");
			}			
		}
        debug.append("\n过滤脏数据后，在(订单 + 工厂反馈 + 柜子)中 " + orderCabinetIds.size() + "\n");
        
        if(CollectionUtils.isNotEmpty(orderCabinetIds)){
        	//where.notIn("sno", snosNotIn); //用 where的 SQL太长
        }
        List<DeviceBatteryReportVo> result = new ArrayList<DeviceBatteryReportVo>(); 
        
        debug.append("所有的电池数量 " + list.size() + ", sql = "+where.toString()+"\n");
		Map<String, DeviceExtBattery> barCodeMapAll = cabinetBatteryMap.getBarCodeMapAll();
		int filterSize = 0;
        //debug.append("snosNotIn " + snosNotIn +"\n");
        //debug.append("Filter ");
        Map<String, Integer> notFilters = new HashMap<String, Integer>();
        for(String no:orderCabinetIds){
        	notFilters.put(no, 0);
        }
        for(Device device : list){
        	if(orderCabinetIds.contains(device.getSno())){
        		filterSize++;
                //debug.append(device.getSno() + ",");
        		notFilters.put(device.getSno(), 1);
        		continue;
        	}
        	DeviceBatteryReportVo vo = toDeviceBatteryReportVo(device);
        	String barCode = null;
        	try {
				barCode = barCodeMapAll.get(device.getSno()).getBarCode();
			} catch (Exception e) {
			}
        	vo.setBarCode(barCode);
        	result.add(vo);
        }
        
        debug.append("没有过滤到的电池（订单或柜子中存在，但在设备表中不存在） : ");
        Set<String> keys = notFilters.keySet();
        int notFilter = 0;
        for(String key:keys){
        	Integer value = notFilters.get(key);
        	if(1 ==value.intValue()){
        		continue;
        	}
        	notFilter++;
        	debug.append("'"+key + "',");
        }
        debug.append("\n过滤到的电池数量： " + filterSize + "\n");
        debug.append("\n没过滤的电池数量： " + notFilter + "\n");
        debug.append("不受控制的电池数量: " + result.size() + "\n");
        logger.warn("UncontrolledBatteryReport info \n{}", debug.toString());
        return result;
    }

	@Override
    public List<DeviceBatteryReportVo> getControlledBatteryReport(int timeCacheMillis,Map<String, String> params){
        EntityWrapper<Device> where = new EntityWrapper<>();
        if(null != params){ //增加参数查询，-_-! 脏数据 6k+ 怎么玩？
        	Set<String> ks = params.keySet();
        	for(String k:ks){
        		String v = params.get(k);
        		where.eq(k, v);
        	}
        }
        //Calendar calendar = Calendar.getInstance();//此时打印它获取的是系统当前时间
        //calendar.add(Calendar.DATE, -1);    //得到前一天
        //String  yestedayDate = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss").format(calendar.getTime());
        //where.eq("is_deleted", "0");//.lt("utime", yestedayDate);
        List<Device> devicesAll = selectList(where); 
        List<Device> list  = new ArrayList<Device>();
        List<String> cabinetIds = new ArrayList<String>(); 
        for (Device device : devicesAll) {
        	if(2 == device.getType().intValue()){ //电池
            	if(0 != device.getIsDeleted().intValue()){
            		continue;//过滤删除掉的数据，但下面的脏数据用到
            	}
        		list.add(device);
        	}else if(1 == device.getType().intValue()){ //柜子
        		cabinetIds.add(device.getSno());
        	}
		}
        //不在订单, 获取在使用中的 Mac 地址
        List<String> orderIds = getInUseOrderSnos();
        StringBuffer debug = new StringBuffer();
        debug.append("在用户订单中 " + orderIds.size() + "\n");
                
		Set<String> feedbackSets = getFactoryFeedback();
        debug.append("在工厂反馈中 " + feedbackSets.size() + "\n");
        
        CabinetBatteryInfoDto cabinetBatteryMap = getCabinetBatteryInfo(timeCacheMillis);
        debug.append("在柜子中 " + cabinetBatteryMap.getCabinetSnos().size() + "\n");
		
        Set<String> orderCabinetIds = new HashSet<String>(orderIds);
        debug.append("去掉订单重复电池SNO（脏数据）后，订单数量 " + orderCabinetIds.size() + "\n");
        //debug.append("user order " + snosNotIn +"\n");
        //debug.append("cabinet2 " + cabinetBatteryMap.getCabinetSnos() +"\n");
        orderCabinetIds.addAll(cabinetBatteryMap.getCabinetSnos());
        orderCabinetIds.addAll(feedbackSets);
        debug.append("合计在(订单 + 工厂反馈 + 柜子)中 " + orderCabinetIds.size() + "\n");
               
        
        debug.append("过滤柜子的脏数据: ");
        for (Iterator<String> iterator = orderCabinetIds.iterator(); iterator.hasNext();) {
			String sno = iterator.next();
			if(cabinetIds.contains(sno)){
				iterator.remove();//过滤掉可能包含的柜子，脏数据
				debug.append(sno+",");
			}			
		}
        debug.append("\n过滤脏数据后，在(订单 + 工厂反馈 + 柜子)中 " + orderCabinetIds.size() + "\n");
        
        if(CollectionUtils.isNotEmpty(orderCabinetIds)){
        	//where.notIn("sno", snosNotIn); //用 where的 SQL太长
        }
        List<DeviceBatteryReportVo> result = new ArrayList<DeviceBatteryReportVo>(); 
        
        debug.append("所有的电池数量 " + list.size() + ", sql = "+where.toString()+"\n");
		Map<String, DeviceExtBattery> barCodeMapAll = cabinetBatteryMap.getBarCodeMapAll();
		int filterSize = 0;
        //debug.append("snosNotIn " + snosNotIn +"\n");
        //debug.append("Filter ");
        Map<String, Integer> notFilters = new HashMap<String, Integer>();
        for(String no:orderCabinetIds){
        	notFilters.put(no, 0);
        }
        for(Device device : list){
        	if(!orderCabinetIds.contains(device.getSno())){ //这里过滤非
        		continue;
        	}
    		filterSize++;
    		notFilters.put(device.getSno(), 1);
        	DeviceBatteryReportVo vo = toDeviceBatteryReportVo(device);
        	String barCode = null;
        	try {
				barCode = barCodeMapAll.get(device.getSno()).getBarCode();
			} catch (Exception e) {
			}
        	vo.setBarCode(barCode);
        	result.add(vo);
        }
        
        debug.append("在订单、柜子、工厂反馈中存在，但在设备表中不存在 : ");
        Set<String> keys = notFilters.keySet();
        int notFilter = 0;
        for(String key:keys){
        	Integer value = notFilters.get(key);
        	if(1 ==value.intValue()){
        		continue;
        	}
        	notFilter++;
        	debug.append("'"+key + "',");
        }
        debug.append("\n过滤到的电池数量： " + filterSize + "\n");
        debug.append("\n没过滤的电池数量： " + notFilter + "\n");
        debug.append("受控制的电池数量: " + result.size() + "\n");
        logger.warn("ControlledBatteryReport info \n{}", debug.toString());
        return result;
    }

    @Override
    public List<Device> getAllOnLineCabinetDevice() {
        EntityWrapper<Device> wrapper = new EntityWrapper<>();
        wrapper.eq("type", DeviceType.CABINET.getType())
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                .eq("online_status", DeviceOnlineStatus.ONLINE.getCode());
        List<Device> mlists = selectList(wrapper);
        return mlists;
    }
    public Integer getGeneralSite() {
        return deviceDao.getGeneralSite();
    }

    @Override
    public Integer getTotalBattery() {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DATE, -30);
        SimpleDateFormat simpleFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return deviceDao.getTotalBattery(simpleFormat.format(calendar.getTime()));
    }

    @Override
    public Integer getNumberOfOnlineStations() {
        return deviceDao.getNumberOfOnlineStations();
    }

    @Override
    public DeviceAddressModel getLocationByGps(Device device) {
        String did = device.getGizDid();
        Product product = productService.selectById(device.getProductId());
        String productKey = product.getGizwitsProductKey();
        return DeviceControlAPI.getDeviceGpsStandardProtocol(productKey, did);
    }

    @Override
    public DeviceAddressModel getLocationByLbs(Device device) {
        String did = device.getGizDid();
        Product product = productService.selectById(device.getProductId());
        String productKey = product.getGizwitsProductKey();
        return DeviceControlAPI.getDeviceAddress(productKey,did);
    }

    @Override
    public List<DeviceHistoricalTrackDto> getTrajectoryLocation(Device device,Long showTime) {
        String did = device.getGizDid();
        Product product = productService.selectById(device.getProductId());
        String productKey = product.getGizwitsProductKey();
        String productSecret = product.getGizwitsProductSecret();
        Date date = null;
        if(device.getOnlineStatus() == 2){
            //判断修改时间是否大于7天
            Date newDate = new Date();      //获取当前时间
            Date s00 = device.getUtime();  //获取需要比较的目标时间
            Calendar calendar = Calendar.getInstance(); // 得到日历
            calendar.setTime(newDate);// 把当前时间赋给日历
            calendar.add(Calendar.DAY_OF_MONTH, -7); // 设置为7天前
            Date before7days = calendar.getTime(); // 得到7天前的时间
            if (before7days.getTime() > s00.getTime()) {
                // 大于7天的离线时间 抛出异常 提示
                LeaseException.throwSystemException(LeaseExceEnums.NO_DATA_FOR_MORE_THAN_SEVEN_DAYS_OFFLINE);
            }else{
                date = device.getUtime();
            }
        }
        return DeviceControlAPI.getHistoricalTrack(did,showTime,productKey,productSecret,date);
    }


    private Set<String> getFactoryFeedback() {
		List<DeviceBarcodeFeedbackDto> feedbacks = deviceBarcodeFeedbackService.readDeviceBarcodeFeedbackDtoListByParams(new HashMap<String, Object>());
		Set<String> feedbackSets = new HashSet<String>();
		for(DeviceBarcodeFeedbackDto f:feedbacks){
			feedbackSets.add(f.getSnos());
		}
		return feedbackSets;
	}


	private DeviceBatteryReportVo toDeviceBatteryReportVo(Device d) {
		DeviceBatteryReportVo vo = new DeviceBatteryReportVo();
		vo.setActivatedTime(d.getActivatedTime());
    	String activateStatus = "未知";
    	try {
			if(1 == d.getActivateStatus().intValue()){
				activateStatus = "未激活";
			}
			if(2 == d.getActivateStatus().intValue()){
				activateStatus = "激活";
			}
		} catch (Exception e) {
		}
		vo.setActivateStatus(activateStatus ); // 激活状态：1未激活 2激活
    	vo.setCity(d.getCity());
    	vo.setCountry(d.getCountry());
    	vo.setCtime(d.getCtime());
    	vo.setEntryTime(d.getEntryTime());
    	String faultStatus = "未知";
    	try {
			if(6 == d.getFaultStatus().intValue()){
				faultStatus = "故障";
			}
			if(8 == d.getFaultStatus().intValue()){
				faultStatus = "正常";
			}
		} catch (Exception e) {
		}
		vo.setFaultStatus(faultStatus );
    	vo.setLastOnlineTime(d.getLastOnlineTime());
    	vo.setLatitude(d.getLatitude());
    	vo.setLocationUtime(d.getLocationUtime());
    	vo.setLongitude(d.getLongitude());
    	vo.setMac(d.getMac());
    	vo.setName(d.getName());
    	String onlineStatus = "未知";
    	try {
			if(1 == d.getOnlineStatus().intValue()){
				onlineStatus = "在线";
			}
			if(2 == d.getOnlineStatus().intValue()){
				onlineStatus = "离线";
			}
		} catch (Exception e2) {
		}
		vo.setOnlineStatus(onlineStatus );
    	vo.setProvince(d.getProvince());
    	vo.setShiftOutTime(d.getShiftOutTime());
    	vo.setSno(d.getSno());
    	String status = "未知"; //0:入库 1:出库 2:服务中 3:暂停服务 4:已返厂 5:已报废
    	try {
			if(0 == d.getStatus().intValue()){
				status = "入库";
			}
			if(1 == d.getStatus().intValue()){
				status = "出库";
			}
			if(2 == d.getStatus().intValue()){
				status = "服务中";
			}
			if(3 == d.getStatus().intValue()){
				status = "暂停服务";
			}
			if(4 == d.getStatus().intValue()){
				status = "已返厂";
			}
			if(5 == d.getStatus().intValue()){
				status = "已报废";
			}
		} catch (Exception e1) {
		}
		vo.setStatus(status );
    	vo.setUtime(d.getUtime());
    	String workStatus ="未知";//0:离线,1:空闲 2:使用中 3:故障中 4:禁用
    	try {
			if(0 == d.getWorkStatus().intValue()){
				workStatus ="离线";
			}
			if(1 == d.getWorkStatus().intValue()){
				workStatus ="空闲 ";
			}
			if(2 == d.getWorkStatus().intValue()){
				workStatus ="使用中";
			}
			if(3 == d.getWorkStatus().intValue()){
				workStatus ="故障中";
			}
			if(4 == d.getWorkStatus().intValue()){
				workStatus ="禁用";
			}
		} catch (Exception e) {
		}
		vo.setWorkStatus(workStatus );
		return vo;
	}
	
	private List<CabinetDoorVo> getRedisCabinetBoors(int timeCacheMillis){
        EntityWrapper<Device> wrapperLaunch = new EntityWrapper<>();
        wrapperLaunch.eq("type",1).eq("is_deleted", 0).eq("online_status",1);
        List<Device> cabinets = selectList(wrapperLaunch);	      
        List<CabinetDoorVo> result = new ArrayList<CabinetDoorVo>();
        for(Device cabinet : cabinets){
        	BoliweiStateRParam boliweiStateRParam = null;
			try {
				boliweiStateRParam = deviceExtCabinetDoorService.getBoliweiStateRParam(cabinet, timeCacheMillis);
			} catch (Exception e) {
				logger.warn("Boliwei get Cabinet Door error : cabinet2={}, timeCacheMillies={}, error={}", cabinet, timeCacheMillis, e);
				e.printStackTrace();
			}
			if(null == boliweiStateRParam){
				continue;
			}
        	List<Door> doors = boliweiStateRParam.getDoors();
        	for(Door door:doors){// null
        		if(StringUtils.isEmpty(door.getSn()) || StringUtils.equals("null", door.getSn())){
        			door.setSn(null);
        		}
        		result.add(new CabinetDoorVo(door, boliweiStateRParam));
        		//barCodes.add(door.getSn()); //柜门内电池的sn, 电池条码, DeviceExtCabinetDoorDto.barCode
        	}
        }	
        return result;
	}

	public List<CabinetDoorVo> getRedisCabinetBoorsAndSno(int timeCacheMillis){
		List<CabinetDoorVo> doors = getRedisCabinetBoors(timeCacheMillis);
		Map<String, DeviceExtBattery> mapBarCodeToSno = getMapSnoToBarCodeFromDb().getMapBarCode();       
		for(CabinetDoorVo vo :doors){
			DeviceExtBattery deb = mapBarCodeToSno.get(vo.getSn());
			if(null != deb){
				vo.setSno(deb.getSno());
				vo.setCabinetSno(deb.getCabinetSno());
			}    
		}
	     return doors;
	}

	private CabinetBatteryInfoDto getCabinetBatteryInfo(int timeCacheMillis) {		
		List<CabinetDoorVo> doors = getRedisCabinetBoors(timeCacheMillis);
        Set<String> barCodes = new HashSet<String>();
    	for(CabinetDoorVo door:doors){// null
    		if(StringUtils.isEmpty(door.getSn()) || StringUtils.equals("null", door.getSn().toLowerCase())){
    			continue;
    		}
    		barCodes.add(door.getSn()); //柜门内电池的sn, 电池条码, DeviceExtCabinetDoorDto.barCode
    	}  
		Set<String> inCabinetSnos = new HashSet<String>(); //在柜中的电池
		Map<String, DeviceExtBattery> mapSnoToBarCodeAll = getMapSnoToBarCodeFromDb().getMapSno();      
        Set<String> snos = mapSnoToBarCodeAll.keySet();
        for(String sno : snos){
        	String barCode = mapSnoToBarCodeAll.get(sno).getBarCode();
        	if(!barCodes.contains(barCode)){ //过滤不必要的。
        		continue;
        	}
        	inCabinetSnos.add(sno);  
        }
        return new CabinetBatteryInfoDto(inCabinetSnos, mapSnoToBarCodeAll);
	}
	
	private DeviceExtBateryMapVo getMapSnoToBarCodeFromDb(){
        EntityWrapper<DeviceExtBattery> wrapperBarCode = new EntityWrapper<DeviceExtBattery>();
        wrapperBarCode.eq("is_deleted", "0");
        //wrapperBarCode.in("bar_code", barCodes);
        //wrapperBarCode.setSqlSelect("sno,bar_code");
        List<DeviceExtBattery> list = deviceExtBatteryService.selectList(wrapperBarCode);   
		Map<String, DeviceExtBattery> mapBarCode = new HashMap<String, DeviceExtBattery>();      
		Map<String, DeviceExtBattery> mapSno = new HashMap<String, DeviceExtBattery>();      
        for(DeviceExtBattery deviceExtBattery:list){
        	mapBarCode.put(deviceExtBattery.getBarCode(), deviceExtBattery); 
        	mapSno.put(deviceExtBattery.getSno(), deviceExtBattery);       
        }
        return new DeviceExtBateryMapVo(mapBarCode, mapSno);
	}
	
	private List<String> getInUseOrderSnos() {
        List<OrderBatteryBase> list = getBatteryInUserOrder();
        List<String> snos = new ArrayList<String>();
        for(OrderBatteryBase ob : list){
        	snos.add(ob.getBatterySno());
        }
		return snos;
	}


	@Override
	public List<OrderBatteryBase> getBatteryInUserOrder() {
//		EntityWrapper<OrderBase> wrapper = new EntityWrapper<>();
//		wrapper.eq("order_status", "4").eq("is_deleted", "0");
//		return orderBaseService.selectList(wrapper);
		return orderBaseService.getDeviceBatteryList(4);
	}
	
	@Override
    public List<Device> getDeviceList(Integer productId) {
        EntityWrapper<Device> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("product_id", productId).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());
        return selectList(entityWrapper);
    }

    //=======dms service impl ======================
    @Override
    public Device getCabinetDeviceByMac(String cabinetMac) {
        EntityWrapper<Device> wrapper = new EntityWrapper<>();
        wrapper.eq("mac",cabinetMac)
                .eq("is_deleted",DeleteStatus.NOT_DELETED.getCode());
        Device cabinetDevice = selectOne(wrapper);
        return cabinetDevice;
    }

    @Override
    public Device getCabinetDeviceByCabinetSno(String cabinetSno) {
        EntityWrapper<Device> wrapper = new EntityWrapper<>();
        wrapper.eq("sno",cabinetSno)
                .eq("is_deleted",DeleteStatus.NOT_DELETED.getCode());
        Device cabinetDevice = selectOne(wrapper);
        return cabinetDevice;
    }

    @Override
    public DeviceDto openCabinet(DeviceDto deviceDto) {
        //TODO 得到柜子
        if(deviceDto.getSno() == null){
            LeaseException.throwSystemException(LeaseExceEnums.SNO_EMPTY);
        }

        if (deviceDto.getDoor ()<1||deviceDto.getDoor ()>15){
            LeaseException.throwSystemException (LeaseExceEnums.INPUT_DOOR_NO_ERROR);
        }

        EntityWrapper<Device> selectCabinet = new EntityWrapper<>();
        selectCabinet.eq("sno",deviceDto.getSno())
                .eq("is_deleted",DeleteStatus.NOT_DELETED.getCode());
        Device device = selectOne(selectCabinet);

        if (Objects.isNull(device)){
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }
        boolean isNewCabinet = CabinetVersionUtils.isAndroidCabinet (device);
        //判断柜子仓门是否禁用
        DeviceExtCabinetDoor deviceExtCabinetDoor = deviceExtCabinetDoorService
                .selectOne(new EntityWrapper<DeviceExtCabinetDoor>().eq("serial", deviceDto.getDoor())
                        .eq("mac", device.getMac()));
        DmsUser currentUser = dmsUserService.getCurrentUser();
        if(Objects.nonNull(deviceExtCabinetDoor)){
            //TODO 2020-5-25 13:49:11 新增下发开启充电指令
            if(deviceExtCabinetDoor.isChargeEnable()){
                //设置关闭充电
                CtrlDoorChargeParam chargeParam = new CtrlDoorChargeParam();
                chargeParam.setCfg_type(BoliweiCtrlDoorStateRParamCfgType.CHARGE.getType());
                // 开启充电
                chargeParam.setCtrl_type(DeviceCabinetDoorChargeEnableStatus.ENABLE_CHARGE.getCode());

                chargeParam.setIdx(deviceDto.getDoor());
                boolean isChargeDoorStatus = boliweiCtrlService.controlCabinetDoorStopCharging(device, chargeParam);
                logger.warn("DB助手下发设置充电：{}", isChargeDoorStatus);
                if(isChargeDoorStatus){

                    //添加操作记录
                    OperationRecord operationRecord = new OperationRecord();
                    operationRecord.setCtime(new Date());
                    operationRecord.setMac(device.getMac());
                    operationRecord.setSno(device.getSno());
                    operationRecord.setReason("DB运营后台开启单元仓充电");
                    operationRecord.setType(DeviceCabinetDoorChargeEnableStatus.ENABLE_CHARGE.getCode());
                    operationRecord.setSysUserId(currentUser.getId());
                    operationRecord.setName(device.getName());
                    operationRecord.setSerial(deviceDto.getDoor());
                    operationRecord.setUserName(currentUser.getUsername());
                    operationRecordService.insert(operationRecord);
                }
                if (!isChargeDoorStatus) {
                    logger.info("【骑士换电DB后台运营管理】给设备{}发送【启用{}仓充电】指令，云端返回失败！！！", device.getMac(),deviceDto.getDoor());
                    LeaseException.throwSystemException(LeaseExceEnums.SEND_CMD_FAIL);
                }
            }
        }


        //TODO 如果仓门是禁用状态发送指令到柜子启用该仓门
        if (deviceExtCabinetDoor != null && deviceExtCabinetDoor.getDoorEnable().equals(DeviceCabinetDoorEnableStatus.DISABLE.getCode())) {
            DeviceExtCabinetDoorDto deviceExtCabinetDoorDto = new DeviceExtCabinetDoorDto();
            List<BoliweiCtrlDoorStateRParam.Doors> doors = new ArrayList<>();
            BoliweiCtrlDoorStateRParam.Doors dr = new BoliweiCtrlDoorStateRParam.Doors();
            dr.setIdx(deviceDto.getDoor());
            dr.setStat(0);
            doors.add(dr);
            deviceExtCabinetDoorDto.setDoors(doors);
            deviceExtCabinetDoorDto.setCtrlType(BoliweiCtrlDoorStateRParam.CTRL_TYPE_ENABLE);
            deviceExtCabinetDoorDto.setMac(device.getMac());
            deviceExtCabinetDoorDto.setReason("DB运营后台开启禁用仓门");

            String cabinetMac = deviceExtCabinetDoorDto.getMac();
            Device deviceCabinet = deviceService.getDeviceByMac(cabinetMac);
            if(deviceCabinet == null){
                LeaseException.throwSystemException(LeaseExceEnums.EQUIPMENT_NOT_ONLINE);
            }
            if (DeviceStatus.OFFLINE.getCode().equals(deviceCabinet.getOnlineStatus())){
                LeaseException.throwSystemException(LeaseExceEnums.DEVICE_OFFLINE);
            }

            BoliweiCtrlDoorStateRParam ctrlDoorStateRParam = new BoliweiCtrlDoorStateRParam();
            ctrlDoorStateRParam.setCfg_type(BoliweiCtrlDoorStateRParam.CFG_TYPE);
            ctrlDoorStateRParam.setTs(Long.toString(System.currentTimeMillis()));
            ctrlDoorStateRParam.setCtrl_type(deviceExtCabinetDoorDto.getCtrlType());

            ctrlDoorStateRParam.setDoors(deviceExtCabinetDoorDto.getDoors());
            BoliweiCabinetProtocol protocol = new BoliweiCabinetProtocol(BoliweiCabinetProtocol.OP_CONFIG_A);
            String encryptdatarParamStr = AesCBCEncryptUtils.encrypt(AesCBCEncryptUtils.KEY, AesCBCEncryptUtils.INITVECTOR, JSONObject.toJSONString(ctrlDoorStateRParam));

            protocol.setCrypt_conent(encryptdatarParamStr);

//            String paramJson = AesCBCEncryptUtils.decrypt(AesCBCEncryptUtils.KEY, AesCBCEncryptUtils.INITVECTOR, encryptdatarParamStr);
            String data = JSONObject.toJSONString(protocol);


            boolean sendResult=false;
            if (isNewCabinet){
                CabinetDoorConfig cabinetDoorConfig = new CabinetDoorConfig();
                                   cabinetDoorConfig.setForbidden_door (false);
                                   cabinetDoorConfig.setDoor_no (deviceDto.getDoor());
                                   cabinetDoorConfig.setCtrlFrom (1);
                RemoteControllerAndrCabinetDto remoteControllerAndrCabinetDto = new RemoteControllerAndrCabinetDto ();
                remoteControllerAndrCabinetDto.setCabinetAndrProtocolType (CabinetAndrProtocolType.SEND_DOOR_DISABLE_ENABLE.getType ());
                remoteControllerAndrCabinetDto.setCabinetDoorConfig (cabinetDoorConfig);
                remoteControllerAndrCabinetDto.setCabinetAndrProtocolFrom (CabinetAndrProtocolFrom.OPERATION_ASSISTANT.getType ());
                sendResult=  boliweiCtrlService.remoteControllerAndrCabinet (deviceCabinet,remoteControllerAndrCabinetDto);
            }else{
                sendResult = DeviceControlAPI.remoteControlRaw(SpecialProduct.BOLIWEI_CABINET_PK, deviceCabinet.getGizDid(), data,null);

                //写入kafka,推送指令
                DeviceCommandLogDto log = new DeviceCommandLogDto();
                Date nowDate = new Date();
                log.setCabinetMac(device.getMac());
                log.setCtime(nowDate);
                log.setCabinetType(1);
                log.setFrom(CabinetAndrProtocolFrom.OPERATION_ASSISTANT.getType());
                log.setOrderType("整柜的状态");
                log.setDataInfo(data);
                cabinetControlLogUtil.cabinetControlLog(log);

            }


            if(sendResult){
                deviceExtCabinetDoorDto.getReason();
                //添加操作记录
                OperationRecord operationRecord = new OperationRecord();
                operationRecord.setCtime(new Date());
                operationRecord.setMac(deviceExtCabinetDoorDto.getMac());
                operationRecord.setSno(deviceExtCabinetDoorDto.getSno());
                operationRecord.setReason(deviceExtCabinetDoorDto.getReason());
                operationRecord.setType(deviceExtCabinetDoorDto.getCtrlType());
                operationRecord.setSysUserId(currentUser.getId());
                operationRecord.setName(deviceCabinet.getName());
                operationRecord.setSerial(deviceExtCabinetDoorDto.getDoors().get(0).getIdx());
                operationRecord.setUserName(currentUser.getUsername());
                operationRecordService.insert(operationRecord);
            }
            if (!sendResult) {
                logger.info("【骑士换电DB后台运营管理】给设备{}发送【启用仓门】指令，云端返回失败！！！", device.getMac());
                LeaseException.throwSystemException(LeaseExceEnums.SEND_CMD_FAIL);
            }
        }

        String ctrlNumber = LeaseUtil.generateCtrlNo();
        //TODO 保存开仓记录
        DmsBatteryLifeRecord batteryLifeRecord = new DmsBatteryLifeRecord();
        batteryLifeRecord.setCtime(new Date());
        batteryLifeRecord.setCabinetSno(device.getSno());
        batteryLifeRecord.setUserId(currentUser.getId());
        batteryLifeRecord.setCtrlNumber(ctrlNumber);
        batteryLifeRecord.setType(CtrlTypeEnums.OP_DOOR.getCode());

//        if (deviceDto.getCtrlType().equals(DeviceDto.CTRLTYPE_OUT)){
            batteryLifeRecord.setDoor(deviceDto.getDoor());
//        }
        batteryLifeRecordService.insert(batteryLifeRecord);
        deviceDto.setCtrlNumber(ctrlNumber);
        deviceDto.setUserId(currentUser.getId());
        boolean success=false;
        if ( isNewCabinet){
            RemoteControllerAndrCabinetDto remoteControllerAndrCabinetDto = new RemoteControllerAndrCabinetDto ();
            remoteControllerAndrCabinetDto.setCabinetAndrProtocolType (CabinetAndrProtocolType.MANAGER_OPEN_DOOR.getType ());

            OperationAssistantOpenDoorDto operationAssistantOpenDoorDto = new OperationAssistantOpenDoorDto ();
            operationAssistantOpenDoorDto.setCtrl_no (ctrlNumber);
            operationAssistantOpenDoorDto.setDoor_no (deviceDto.getDoor());
            String defaultSendTimeOutTimeStr = SysConfigUtils.get(CommonSystemConfig.class).getDefaultSendTimeOutTime();
            Integer defaultSendTimeOutTime = Integer.valueOf (defaultSendTimeOutTimeStr);
            operationAssistantOpenDoorDto.setTime_out_config (defaultSendTimeOutTime);
            operationAssistantOpenDoorDto.setCtrl_type (deviceDto.getCtrlType ());
            remoteControllerAndrCabinetDto.setOperationAssistantOpenDoorDto (operationAssistantOpenDoorDto);
            remoteControllerAndrCabinetDto.setBatteryLifeRecord (batteryLifeRecord);
            success=boliweiCtrlService.remoteControllerAndrCabinet(device,remoteControllerAndrCabinetDto);//下发开仓指令给2.0 柜子
        }else{
            success = CabinetCtrlService.remoteControllerForRemand(device,deviceDto);

            //写入kafka,推送指令
            DeviceCommandLogDto log = new DeviceCommandLogDto();
            Date nowDate = new Date();
            log.setCabinetMac(device.getMac());
            log.setCtime(nowDate);
            log.setCabinetType(1);
            log.setFrom(CabinetAndrProtocolFrom.OPERATION_ASSISTANT.getType());
            log.setOrderType("整柜的状态");

            CabinetProtocol protocol = new CabinetProtocol(CabinetProtocol.OPEN_DOOR_R);
            protocol.setCtrl_number(deviceDto.getCtrlNumber());
            CtrlParam param = new CtrlParam(deviceDto.getCtrlType());
            param.setSn(device.getSno());
            protocol.setParam(param);
            if(deviceDto != null){
                param.setIndex(deviceDto.getDoor());
            }
            protocol.setTs(System.currentTimeMillis());
            String data = JSONObject.toJSONString(protocol);

            log.setDataInfo(data);
            cabinetControlLogUtil.cabinetControlLog(log);

        }
        //TODO 发送开仓指令

        if(!success){
            logger.info("【骑士换电DB后台运营管理】给设备{}发送【开仓】指令，云端返回失败！！！", device.getMac());
            LeaseException.throwSystemException(LeaseExceEnums.SEND_CMD_FAIL);
        }

        return deviceDto;
    }

    @Override
    public DeviceDto doorInspection(DeviceDto deviceDto) {
        if(deviceDto.getSno() == null){
            LeaseException.throwSystemException(LeaseExceEnums.SNO_EMPTY);
        }
        EntityWrapper<Device> selectCabinet = new EntityWrapper<>();
        selectCabinet.eq("sno",deviceDto.getSno())
                .eq("is_deleted",DeleteStatus.NOT_DELETED.getCode());
        Device device = selectOne(selectCabinet);

        if (Objects.isNull(device)){
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }
        logger.error ("doorInspection===deviceDto.getDoor()===>"+deviceDto.getDoor());
        DeviceExtCabinetDoor deviceExtCabinetDoor = deviceExtCabinetDoorService
                .selectOne(new EntityWrapper<DeviceExtCabinetDoor>().eq("serial", deviceDto.getDoor())
                        .eq("mac", device.getMac()));

        DeviceDto backDevice = new DeviceDto();
        Boolean falg = false;
        String reason = "";
        if(deviceExtCabinetDoor != null && DeviceCabinetDoorEnableStatus.DISABLE.getCode().equals(deviceExtCabinetDoor.getDoorEnable())){
            OperationRecord operationRecord = operationRecordService.selectOne(new EntityWrapper<OperationRecord>()
                    .eq("mac",deviceExtCabinetDoor.getMac())
                    .eq("serial",deviceExtCabinetDoor.getSerial())
                    .groupBy("serial").orderBy("id").last("limit 1"));
            if(Objects.nonNull(operationRecord)){
                falg = true;
                reason = operationRecord.getReason();
            }
        }
        backDevice.setReason(reason);
        backDevice.setFalg(falg);
        return backDevice;
    }

    /**
     * 2.0 柜子
     * 业务后台同步运营助手操作放入电池和取出电池的记录
     * @param offLineOrderResultDto
     * @return
     */
    @Override
    public void syncCabinet2ReportCtrlBatteryResult(OffLineOrderResultDto offLineOrderResultDto){
        String cabinetMac =offLineOrderResultDto.getCabinetMac ();
        logger.info ("2.0柜子上报的运营助手操作结果:"+new Gson ().toJson (offLineOrderResultDto));
        List<OffLineOrderDto> offLineOrderList =offLineOrderResultDto.getOffLineOrderList () ;

        List<BatteryInOutCabinetUserPasswordLoginDto> batteryInOutList = new ArrayList<> ();
        BatteryInOutCabinet2UsePasswordOptDto inOutCabinet2UsePasswordOptDto = new BatteryInOutCabinet2UsePasswordOptDto ();

        for (int i = 0; i < offLineOrderList.size (); i++) {
            OffLineOrderDto  orderDto = offLineOrderList.get (i);


            if (StringUtils.isNotEmpty (orderDto.getDms_password ())){


                BatteryInOutCabinetUserPasswordLoginDto batteryInfo = new BatteryInOutCabinetUserPasswordLoginDto ();
                batteryInfo.setBarSn (orderDto.getBarCode ());
                batteryInfo.setCabinet_login_password (orderDto.getDms_password ());
                batteryInfo.setDoor_no (orderDto.getDoorNO ());

                if (0==orderDto.getOrderInOrOutType ()){
                    batteryInfo.setInOrOutType ( BatteryInOutCabinetResultDto.CTRLTYPE_OUT);
                }else{
                    batteryInfo.setInOrOutType ( BatteryInOutCabinetResultDto.CTRLTYPE_IN);
                }
                batteryInOutList.add (batteryInfo);


            }else{

                BatteryInOutCabinetResultDto batteryInOutCabinetResultDto = new BatteryInOutCabinetResultDto();
                batteryInOutCabinetResultDto.setBarSn (orderDto.getBarCode ());
                batteryInOutCabinetResultDto.setCabinetMac (cabinetMac);
                batteryInOutCabinetResultDto.setCtrlNum (orderDto.getOrderNo ());
                batteryInOutCabinetResultDto.setIndex (orderDto.getDoorNO ());
                if (0==orderDto.getOrderInOrOutType ()){
                    batteryInOutCabinetResultDto.setCtrlType (BatteryInOutCabinetResultDto.CTRLTYPE_OUT);
                }else if (1==orderDto.getOrderInOrOutType ()){
                    batteryInOutCabinetResultDto.setCtrlType (BatteryInOutCabinetResultDto.CTRLTYPE_IN);  //0 代表借订单 1代表归还订单  OrderInOrOutType.java    1 进2 出电池
                }

                batteryInOutCabinetResultDto.setType (orderDto.getOrderResultStatus ());
                if (OrderAbnormalReason.SUCCESS_BORROW.getCode ().equals (orderDto.getOrderResultStatus ())
                        ||OrderAbnormalReason.SUCCESS_REMAND.getCode ().equals (orderDto.getOrderResultStatus ())
                        ||OrderAbnormalReason.STAT_BORROW_WAITING_CLOSE_DOOR.getCode ().equals (orderDto.getOrderResultStatus ())
                ){
                    batteryInOutCabinetResultDto.setResult (BatteryInOutCabinetResultDto.RESULT_OK);
                }else{
                    batteryInOutCabinetResultDto.setResult (BatteryInOutCabinetResultDto.RESULT_FAILURE);

                }
                reportBatteryInOutCabinetResult( batteryInOutCabinetResultDto);
            }

            if (batteryInOutList.size ()>0){
                inOutCabinet2UsePasswordOptDto.setCabinetMac (cabinetMac);
                inOutCabinet2UsePasswordOptDto.setBatteryInOutList (batteryInOutList);
                dmsBatteryService.setDeviceExtCabinetDoorService (deviceExtCabinetDoorService);
                dmsBatteryService.updateBatteryByCabinet2LogInPasswordOpt(inOutCabinet2UsePasswordOptDto);
            }


        }


    }

    @Override
    public boolean reportBatteryInOutCabinetResult(BatteryInOutCabinetResultDto batteryInOutCabinetResultDto) {
        logger.info("柜子上报参数{}",batteryInOutCabinetResultDto.toString());
        //TODO 根据控制编号获得操作人
        DmsBatteryLifeRecord batteryLifeRecord = batteryLifeRecordService.selectOne(new EntityWrapper<DmsBatteryLifeRecord>()
                .eq("ctrl_Number",batteryInOutCabinetResultDto.getCtrlNum())
        );
        //TODO 保存操作记录
        boolean flag =false;
        if(!Objects.isNull(batteryLifeRecord)){
            Device cabinetDevice = getDeviceInfoBySno(batteryLifeRecord.getCabinetSno());

            EntityWrapper<DmsBattery> batteryEntityWrapper = new EntityWrapper<>();
            batteryEntityWrapper.eq("bar_code",batteryInOutCabinetResultDto.getBarSn());
            DmsBattery battery =dmsBatteryService.selectOne(batteryEntityWrapper);

            if (batteryInOutCabinetResultDto.getResult().equals(BatteryInOutCabinetResultDto.RESULT_OK)){
                if (batteryInOutCabinetResultDto.getCtrlType().equals(BatteryInOutCabinetResultDto.CTRLTYPE_IN)){
                    batteryLifeRecord.setLifeStatus(BatteryStatus.SERVICE_CABINET.getCode());
                    batteryLifeRecord.setBarCode(batteryInOutCabinetResultDto.getBarSn());
                    batteryLifeRecord.setType(batteryInOutCabinetResultDto.getType());
                    batteryLifeRecord.setDoor(batteryInOutCabinetResultDto.getIndex());
                    batteryLifeRecord.setCtime(new Date());
                    flag= batteryLifeRecordService.updateById(batteryLifeRecord);
                    Date nowDate = new Date();
                    if (flag){
                        // 放入到柜子中替换当前负责人为柜子的负责人
                        DmsUserBindCabinet bindCabinet = userBindCabinetService.getUserBindCabinetRecordByCabinetMac(batteryInOutCabinetResultDto.getCabinetMac());
                        Integer userId = null;
                        //如果当前柜子无负责人 设置电池的负责人为空
                        if(!Objects.isNull(bindCabinet)){
                            userId = bindCabinet.getUserId();
                        }
                        if (Objects.isNull(battery)){
                            battery = new DmsBattery();
                            battery.setSno(dmsBatteryService.generatetBatteryDeviceSno());
                            battery.setUserId(userId);
                            battery.setBarCode(batteryInOutCabinetResultDto.getBarSn());
                            battery.setStatus(BatteryStatus.SERVICE_CABINET.getCode());
                            battery.setCity(cabinetDevice.getCity());
                            battery.setProvince(cabinetDevice.getProvince());

                            battery.setCtime(nowDate);
                            battery.setUtime(nowDate);
                            battery.setCabinetMac(batteryInOutCabinetResultDto.getCabinetMac());
                            battery.setCabinetDoor(batteryInOutCabinetResultDto.getIndex());
                            battery.setRemark(BatteryStatus.SERVICE_CABINET.getDesc());
                            battery.setSource(BatterySourceEnums.MOBILE_SCAN_CODE.getCode());
                            dmsBatteryService.insert(battery);
                        }else{
                            DmsBattery batteryInCabinetUpdate = new DmsBattery();
                            batteryInCabinetUpdate.setSno(battery.getSno());
                            batteryInCabinetUpdate.setUserId(userId);
                            batteryInCabinetUpdate.setBarCode(batteryInOutCabinetResultDto.getBarSn());
                            batteryInCabinetUpdate.setStatus(BatteryStatus.SERVICE_CABINET.getCode());
                            batteryInCabinetUpdate.setCity(cabinetDevice.getCity());
                            batteryInCabinetUpdate.setProvince(cabinetDevice.getProvince());
                            batteryInCabinetUpdate.setUtime(nowDate);
                            batteryInCabinetUpdate.setCabinetMac(batteryInOutCabinetResultDto.getCabinetMac());
                            batteryInCabinetUpdate.setCabinetDoor(batteryInOutCabinetResultDto.getIndex());
                            batteryInCabinetUpdate.setRemark(BatteryStatus.SERVICE_CABINET.getDesc());
                            dmsBatteryService.updateById(batteryInCabinetUpdate);
                        }

                        /**
                         * 柜子快照的逻辑会用到这里，放入到柜子的电池需要更新柜门仓位的信息
                         *
                         */
                        DeviceExtCabinetDoor deviceExtCabinetDoor = new DeviceExtCabinetDoor ();
                        deviceExtCabinetDoor.setMac (cabinetDevice.getMac ());
                        deviceExtCabinetDoor.setSerial (batteryInOutCabinetResultDto.getIndex ());
                        deviceExtCabinetDoor.setName (cabinetDevice.getName ());
                        deviceExtCabinetDoor.setBarSn (batteryInOutCabinetResultDto.getBarSn());
                        deviceExtCabinetDoor.setBarsnOperation (BarsnOperation.ASSISTANT_OPERATER_SOURCE.getDesc ());
                        deviceExtCabinetDoor.setElectricity (0);
                        deviceExtCabinetDoor.setIsDeleted (DeleteStatus.NOT_DELETED.getCode ());
                        deviceExtCabinetDoorService.updateCabinetDoorBatteryInfo (deviceExtCabinetDoor);


                        OperationRecord operationRecord = new OperationRecord();
                        operationRecord.setCtime(new Date());
                        operationRecord.setMac(cabinetDevice.getMac());
                        operationRecord.setSno(cabinetDevice.getSno());
                        operationRecord.setReason(OperationRecordType.OPEN_DOOR.getDesc());
                        operationRecord.setType(OperationRecordType.OPEN_DOOR.getCode ());
                        operationRecord.setName(cabinetDevice.getName());
                        operationRecord.setSerial(deviceExtCabinetDoor.getSerial());

                        if(Objects.nonNull(batteryLifeRecord.getUserId())){
                            DmsUser dmsUser = dmsUserService.selectById(batteryLifeRecord.getUserId());
                            if(Objects.nonNull(dmsUser)){
                                operationRecord.setSysUserId(dmsUser.getId());
                                operationRecord.setUserName(dmsUser.getUsername());
                            }
                        }
                        if(Objects.nonNull(batteryLifeRecord.getBarCode())){
                            operationRecord.setBarCode(batteryLifeRecord.getBarCode());
                        }
                        operationRecordService.insert(operationRecord);

                    }
                }else if (batteryInOutCabinetResultDto.getCtrlType().equals(BatteryInOutCabinetResultDto.CTRLTYPE_OUT)){
                    batteryLifeRecord.setLifeStatus(BatteryStatus.OPERATOR.getCode());
                    batteryLifeRecord.setBarCode(batteryInOutCabinetResultDto.getBarSn());
                    batteryLifeRecord.setType(batteryInOutCabinetResultDto.getType());
                    batteryLifeRecord.setDoor(batteryInOutCabinetResultDto.getIndex());
                    batteryLifeRecord.setCtime(new Date());
                    flag =batteryLifeRecordService.updateById(batteryLifeRecord);
                    if (flag){
                        if (Objects.isNull(battery)){
                            battery = new DmsBattery();
                            battery.setSno(dmsBatteryService.generatetBatteryDeviceSno());
                            Date nowDate = new Date();
                            battery.setCtime(nowDate);
                            battery.setUserId(batteryLifeRecord.getUserId());
                            battery.setBarCode(batteryInOutCabinetResultDto.getBarSn());
                            battery.setStatus(BatteryStatus.RETURN_FACTORY.getCode());
                            battery.setCity(cabinetDevice.getCity());
                            battery.setProvince(cabinetDevice.getProvince());
                            battery.setUtime(nowDate);
                            battery.setCabinetMac(batteryInOutCabinetResultDto.getCabinetMac());
                            battery.setCabinetDoor(batteryInOutCabinetResultDto.getIndex());
                            battery.setRemark(BatteryStatus.RETURN_FACTORY.getDesc());
                            dmsBatteryService.insert(battery);
                        }else{
                            DmsBattery batteryOutCabinetUpdate = new DmsBattery();
                            batteryOutCabinetUpdate.setSno(battery.getSno());
                            batteryOutCabinetUpdate.setUserId(batteryLifeRecord.getUserId());
                            batteryOutCabinetUpdate.setBarCode(batteryInOutCabinetResultDto.getBarSn());
                            batteryOutCabinetUpdate.setStatus(BatteryStatus.RETURN_FACTORY.getCode());
                            batteryOutCabinetUpdate.setCity(cabinetDevice.getCity());
                            batteryOutCabinetUpdate.setProvince(cabinetDevice.getProvince());
                            batteryOutCabinetUpdate.setUtime(new Date());
                            batteryOutCabinetUpdate.setCabinetMac(batteryInOutCabinetResultDto.getCabinetMac());
                            batteryOutCabinetUpdate.setCabinetDoor(batteryInOutCabinetResultDto.getIndex());
                            batteryOutCabinetUpdate.setRemark(BatteryStatus.RETURN_FACTORY.getDesc());
                            dmsBatteryService.updateById(batteryOutCabinetUpdate);
                        }

                        /**
                         * 柜子快照的逻辑会用到这里，放入到柜子的电池需要更新柜门仓位的信息
                         *
                         */
                        DeviceExtCabinetDoor deviceExtCabinetDoor = new DeviceExtCabinetDoor ();
                        deviceExtCabinetDoor.setMac (cabinetDevice.getMac ());
                        deviceExtCabinetDoor.setSerial (batteryInOutCabinetResultDto.getIndex ());
                        deviceExtCabinetDoor.setName (cabinetDevice.getName ());
                        deviceExtCabinetDoor.setBarSn ("--");
                        deviceExtCabinetDoor.setBarsnOperation (BarsnOperation.ASSISTANT_OPERATER_SOURCE.getDesc ());
                        deviceExtCabinetDoor.setElectricity (0);
                        deviceExtCabinetDoor.setIsDeleted (DeleteStatus.NOT_DELETED.getCode ());
                        deviceExtCabinetDoorService.updateCabinetDoorBatteryInfo (deviceExtCabinetDoor);


                        OperationRecord operationRecord = new OperationRecord();
                        operationRecord.setCtime(new Date());
                        operationRecord.setMac(cabinetDevice.getMac());
                        operationRecord.setSno(cabinetDevice.getSno());
                        operationRecord.setReason(OperationRecordType.TAKE.getDesc());
                        operationRecord.setType(OperationRecordType.TAKE.getCode ());
                        operationRecord.setName(cabinetDevice.getName());
                        operationRecord.setSerial(deviceExtCabinetDoor.getSerial());
                        if(Objects.nonNull(batteryLifeRecord.getUserId())){
                            DmsUser dmsUser = dmsUserService.selectById(batteryLifeRecord.getUserId());
                            if(Objects.nonNull(dmsUser)){
                                operationRecord.setSysUserId(dmsUser.getId());
                                operationRecord.setUserName(dmsUser.getUsername());
                            }
                        }
                        if(Objects.nonNull(batteryLifeRecord.getBarCode())){
                            operationRecord.setBarCode(batteryLifeRecord.getBarCode());
                        }
                        operationRecordService.insert(operationRecord);
                    }
                }
            }else if (batteryInOutCabinetResultDto.getResult().equals(BatteryInOutCabinetResultDto.RESULT_FAILURE)){
                if (batteryInOutCabinetResultDto.getCtrlType().equals(BatteryInOutCabinetResultDto.CTRLTYPE_IN)){
                    batteryLifeRecord.setType(batteryInOutCabinetResultDto.getType());
                    flag= batteryLifeRecordService.updateById(batteryLifeRecord);
                }else if (batteryInOutCabinetResultDto.getCtrlType().equals(BatteryInOutCabinetResultDto.CTRLTYPE_OUT)){
                    batteryLifeRecord.setType(batteryInOutCabinetResultDto.getType());
                    flag =batteryLifeRecordService.updateById(batteryLifeRecord);
                }

            }

            //写入kafka,推送指令
            DeviceCommandLogDto log = new DeviceCommandLogDto();
            Date nowDate = new Date();
            log.setCabinetMac(cabinetDevice.getMac());
            log.setCtime(nowDate);
            boolean isNewCabinet = CabinetVersionUtils.isAndroidCabinet (cabinetDevice);
            if(isNewCabinet){
                log.setCabinetType(2);
            } else {
                log.setCabinetType(1);
            }
            log.setFrom(CabinetAndrProtocolFrom.OPERATION_ASSISTANT.getType());
            log.setOrderType("放电取电结果http上报");
            log.setDataInfo(batteryInOutCabinetResultDto.toString());
            cabinetControlLogUtil.cabinetControlLog(log);

        }

        return flag;
    }

    @Override
    public VerificationDto verificationDischarge(DeviceDto deviceDto) {
        DmsBatteryLifeRecord dmsRecord = batteryLifeRecordService.selectOne(new EntityWrapper<DmsBatteryLifeRecord>()
                .eq("ctrl_Number",deviceDto.getCtrlNumber()));
        VerificationDto verificationDto = new VerificationDto();
        verificationDto.setId(dmsRecord.getId());
        if(dmsRecord != null && dmsRecord.getType() > 1000){
            Integer code = null;
            String desc = null;
            if(dmsRecord.getType().equals(TypeEnums.SUCCESS_BORROW.getCode()) || dmsRecord.getType().equals(TypeEnums.SUCCESS_REMAND.getCode())){
                if (dmsRecord.getBarCode() == null || dmsRecord.getBarCode().equals("") || dmsRecord.getBarCode().equals("null")) {
                    code = TypeEnums.SNO_EMPTY.getCode();
                    desc = TypeEnums.SNO_EMPTY.getDesc();
                }else{
                    code = dmsRecord.getType();
                    desc = TypeEnums.getByCode(dmsRecord.getType()).getDesc();
                    if (dmsRecord.getType().equals(TypeEnums.SUCCESS_BORROW.getCode())) {
                        dmsRecord.setLifeStatus(BatteryStatus.RETURN_FACTORY.getCode());
                        batteryLifeRecordService.updateById(dmsRecord);
                        DmsBattery dmsBattery = dmsBatteryService.selectOne(new EntityWrapper<DmsBattery>().eq("bar_code", dmsRecord.getBarCode()));
                        dmsBattery.setStatus(BatteryStatus.RETURN_FACTORY.getCode());
                        dmsBatteryService.updateById(dmsBattery);

                        // DB领取电池成功添加电池日志
                        DmsUser user = dmsUserService.getCurrentUser();
                        Map<String,Object> map = new HashMap<>();
                        map.put("userName",user.getUsername());
                        map.put("userId",user.getId());
                        map.put("node",BatteryLogNode.DB_COLLAR_USE.getCode());
                        map.put("barCode",dmsBattery.getBarCode());
                        map.put("depotName",null);
                        map.put("batch",dmsBattery.getBatch());
                        map.put("depotId",null);
                        batteryLogUtil.createBatteryLog(BatteryLogType.DB_COLLAR_USE.getCode(),map);

                    } else if (dmsRecord.getType().equals(TypeEnums.SUCCESS_REMAND.getCode())) {
                        dmsRecord.setLifeStatus(BatteryStatus.SERVICE_CABINET.getCode());
                        batteryLifeRecordService.updateById(dmsRecord);
                        DmsBattery dmsBattery = dmsBatteryService.selectOne(new EntityWrapper<DmsBattery>().eq("bar_code", dmsRecord.getBarCode()));
                        dmsBattery.setStatus(BatteryStatus.SERVICE_CABINET.getCode());
                        dmsBatteryService.updateById(dmsBattery);

                        // DB投放电池成功添加电池日志
                        DmsUser user = dmsUserService.getCurrentUser();
                        Map<String,Object> map = new HashMap<>();
                        map.put("userName",user.getUsername());
                        map.put("userId",user.getId());
                        map.put("node",BatteryLogNode.DB_ENTERING_CABINET.getCode());
                        map.put("barCode",dmsBattery.getBarCode());
                        map.put("cabinet_sno",dmsRecord.getCabinetSno());
                        map.put("door",dmsRecord.getDoor());
                        batteryLogUtil.createBatteryLog(BatteryLogType.DB_PUT_IN.getCode(),map);
                    }
                }
            } else {
                code = dmsRecord.getType();
                desc = TypeEnums.getByCode(dmsRecord.getType()).getDesc();
            }
            verificationDto.setCode(code);
            verificationDto.setDesc(desc);
        }
        return verificationDto;
    }

    @Override
    public  List<DoorDto> getDoor(DeviceDto deviceDto) {
        Device device = selectOne(new EntityWrapper<Device>().eq("sno",deviceDto.getSno()));
        if(device == null){
            LeaseException.throwSystemException(LeaseExceEnums.CABINET__DO_NOT_EXIS);
        }
        //TODO 的到柜子信息
        BoliweiStateRParam boliweiStateRParam = deviceExtCabinetDoorService.getBoliweiStateRParam(device);
        List<BoliweiStateRParam.Door> doors = boliweiStateRParam.getDoors();
        List<DoorDto> backDoors = new ArrayList<>();
        // 循环柜子仓门 封装柜子禁用原因
        for(Door door : doors){
            DoorDto doorDto = new DoorDto();
            doorDto.setB_locker(door.getB_locker());
            doorDto.setBanstat(door.getBanstat());  //禁用状态 0 = 启用 1 = 禁用
            doorDto.setCap(door.getCap());
            doorDto.setD_locker(door.getD_locker());
            doorDto.setEnergy_left(door.getEnergy_left());
            doorDto.setIndex(door.getIndex());
            doorDto.setSn(door.getSn().equals("null")?null:door.getSn());
            doorDto.setStatus(door.getStatus());
            doorDto.setVol(door.getVol());

            DeviceDto dd = new DeviceDto();
            dd.setSno(device.getSno());
            dd.setDoor(door.getIndex());
            dd = doorInspection(dd);
            if(dd.getFalg()){
                doorDto.setFalg(dd.getFalg());
                doorDto.setReason(dd.getReason());
            }else{
                doorDto.setFalg(dd.getFalg());
            }
            backDoors.add(doorDto);
        }

        return backDoors;
    }

    @Override
    public List<Device> getCabinetDeviceByArea(CabinetDeviceQueryDto cabinetDeviceQueryDto) {
//        EntityWrapper<Device> entityWrapper = new EntityWrapper<>();
//        entityWrapper.eq("type", DeviceType.CABINET.getType())
//                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
//        ;
//        if (!StringUtils.isEmpty(cabinetDeviceQueryDto.getProvince())) {
//            entityWrapper.eq("province", cabinetDeviceQueryDto.getProvince());
//        }
//        if (!StringUtils.isEmpty(cabinetDeviceQueryDto.getCity())) {
//            entityWrapper.eq("city", cabinetDeviceQueryDto.getCity());
//        }selectList(entityWrapper);
        List<Device> devices = deviceDao.getCabinetDeviceByArea(cabinetDeviceQueryDto);
        return devices;
    }
    @Override
    public boolean sendPassword(Device device, String password) {
	    boolean result= false;
        BoliweiPasswordRParam rParam = new BoliweiPasswordRParam();
        rParam.setPasswd(password);
        rParam.setTs(Long.toString(System.currentTimeMillis()));

        BoliweiCabinetProtocol protocol = new BoliweiCabinetProtocol(BoliweiCabinetProtocol.OP_SET_PASSWD_A);

        String datarParam =aesToPassword( JSONObject.toJSONString( rParam));
        protocol.setCrypt_conent(datarParam);

        String data = JSONObject.toJSONString(protocol);
        logger.info("===>  {}发送密码{}", device.getSno(), data);
        //下发记录，存入数据
        DeviceExtCabinetPassword cabinetPassword = new DeviceExtCabinetPassword();
        cabinetPassword.setCabinetMac(device.getMac());
        cabinetPassword.setCabinetSno(device.getSno());
        cabinetPassword.setCtime(new Date());
        cabinetPassword.setType(1);
        cabinetPassword.setReturnCabinetPassword(rParam.getPasswd());
        cabinetPasswordService.insert(cabinetPassword);
        boolean isNewCabinet = CabinetVersionUtils.isAndroidCabinet (device);
        if (isNewCabinet){
            RemoteControllerAndrCabinetDto remoteControllerAndrCabinetDto = new RemoteControllerAndrCabinetDto ();
            remoteControllerAndrCabinetDto.setCabinetAndrProtocolType (CabinetAndrProtocolType.OUT_BATTERY_THRESHOLD.getType ());
            remoteControllerAndrCabinetDto.setCabinetAndrProtocolFrom (CabinetAndrProtocolFrom.BACKEND_JS.getType ());
            CabinetInfoConfig cabinetInfoConfig = new CabinetInfoConfig ();
            cabinetInfoConfig.setCabinet_login_password (password);
            cabinetInfoConfig.setIs_config_out_bar_value (false);
            remoteControllerAndrCabinetDto.setCabinetInfoConfig (cabinetInfoConfig);
            result =boliweiCtrlService.remoteControllerAndrCabinet (device,remoteControllerAndrCabinetDto);
        }else{
            result = DeviceControlAPI.remoteControlRaw(SpecialProduct.BOLIWEI_CABINET_PK, device.getGizDid(), data,null);

            //写入kafka,推送指令
            DeviceCommandLogDto log = new DeviceCommandLogDto();
            Date nowDate = new Date();
            log.setCabinetMac(device.getMac());
            log.setCtime(nowDate);
            log.setCabinetType(1);
            log.setFrom(CabinetAndrProtocolFrom.BACKEND_JS.getType());
            log.setOrderType("下发柜子密码");
            log.setDataInfo(data);
            cabinetControlLogUtil.cabinetControlLog(log);

        }


        return result;
    }

    @Override
    public List<Device> getAllOnLineAndroidCabinetDevice() {
        EntityWrapper<Device> wrapper = new EntityWrapper<>();
        wrapper.eq("type", DeviceType.CABINET.getType())
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                .eq("online_status", DeviceOnlineStatus.ONLINE.getCode())
                .like ("version","android");
        List<Device> mlists = selectList(wrapper);


        return mlists;
    }

    @Override
    public boolean updateAndroidCabinetOnOffLineStatusByMac(String mac, boolean isOnline) {
	    Device cabinetDevice = getDeviceByMac (mac);
	    if (isOnline){
            cabinetDevice.setOnlineStatus (DeviceOnlineStatus.ONLINE.getCode ());
        }else{
            cabinetDevice.setOnlineStatus (DeviceOnlineStatus.OFFLINE.getCode ());
        }
        return updateById (cabinetDevice);
    }

    @Override
    public List<Device> getAllAndroidCabinetDevice() {
        EntityWrapper<Device> wrapper = new EntityWrapper<>();
        wrapper.eq("type", DeviceType.CABINET.getType())
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                .like ("version","android")
                .orderBy ("ctime",false);
        List<Device> mlists = selectList(wrapper);
        return mlists;
    }

    @Override
    public List<Device> getAndroidCabinetDeviceByCity(String city) {
        EntityWrapper<Device> wrapper = new EntityWrapper<>();
        wrapper.eq("type", DeviceType.CABINET.getType())
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                .eq ("city",city)
                .like ("version","android")
                .orderBy ("ctime",false);
        List<Device> mlists = selectList(wrapper);
        return mlists;
    }

    @Override
    public Integer getAndroidCabinetCount() {
        EntityWrapper<Device> wrapper = new EntityWrapper<>();
        wrapper.eq("type", DeviceType.CABINET.getType())
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                .like ("version","android")
                .orderBy ("ctime",false);
        return selectCount (wrapper);
    }

    @Override
    public Integer getAndroidCabinetUpdateSuccessCount(Integer versionCode) {
        EntityWrapper<Device> wrapper = new EntityWrapper<>();
        wrapper.eq("type", DeviceType.CABINET.getType())
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                .like ("version","android-"+versionCode)
                .orderBy ("ctime",false);
        return selectCount (wrapper);
    }

    @Override
    public boolean sendCabinetSyncUtc(Device device) {
	    boolean result=false;
        boolean isNewCabinet = CabinetVersionUtils.isAndroidCabinet (device);
        if (isNewCabinet){
            RemoteControllerAndrCabinetDto remoteControllerAndrCabinetDto = new RemoteControllerAndrCabinetDto ();
            remoteControllerAndrCabinetDto.setCabinetAndrProtocolType (CabinetAndrProtocolType.SEND_CABINET_SYNC.getType ());
            CabinetSyncDto cabinetSyncDto = new CabinetSyncDto ();
            cabinetSyncDto.setSyncUtc (true);

            int remainderPinkey = cabinetPinKeyService.getRemainderPinKey(device.getMac ());
            String defaultLowPinKeyCountStr = SysConfigUtils.get(CommonSystemConfig.class).getDefaultLowPinKeyCount();
            String enableAckStrategy = SysConfigUtils.get(CommonSystemConfig.class).getEnableAckStrategy();
            Integer lowPinKeyCount = Integer.valueOf (defaultLowPinKeyCountStr);
            if (remainderPinkey<lowPinKeyCount){
                cabinetSyncDto.setSyncPin (true);
            }else{
                cabinetSyncDto.setSyncPin (false);
            }

            if ("true".equals (enableAckStrategy)){
                cabinetSyncDto.setAck_enable (true);
            }else{
                cabinetSyncDto.setAck_enable (false);
            }

            remoteControllerAndrCabinetDto.setSync (cabinetSyncDto);
            result= boliweiCtrlService.remoteControllerAndrCabinet(device,remoteControllerAndrCabinetDto);
        }else{
//            result = DeviceControlAPI.remoteControlRaw(SpecialProduct.BOLIWEI_CABINET_PK, device.getGizDid(), data);
        }
        return result;

    }

    /**
     * 根据柜子Mac，获取设备一些位置等信息
     *
     * @param cabinetMac
     * @return
     */
    @Override
    public DeviceExtCabinetDto getCabinetDeviceInfo(String cabinetMac) {
        return deviceDao.getCabinetDeviceInfo(cabinetMac);
    }

    private String aesToPassword(String password) {
        String encryptStr = AesCBCEncryptUtils.encrypt(AesCBCEncryptUtils.KEY, AesCBCEncryptUtils.INITVECTOR, password);
        logger.info("===> 加密后16进制的密文:{} ", encryptStr);
        return encryptStr;
    }

    @Override
    public String getCabinetCityBySno(String sno) {
        return deviceDao.getCabinetCityBySno(sno);
    }

    @Override
    public String getBatterySocByBarCode(String barcode) {

        if (StringUtils.isEmpty(barcode)){
            LeaseException.throwSystemException(LeaseExceEnums.EMPTY_CODE);
        }
        String battery_soc="--";


        DmsBattery dmsBattery = dmsBatteryService.getBatteryByBarcode(barcode);
        if (dmsBattery != null) {

            if (Objects.nonNull(dmsBattery.getMac())) {

                JSONObject jsonObjectBattery = dmsBatteryService.getBatteryInfoByGiz(dmsBattery.getMac());
                if(jsonObjectBattery!=null){
                    battery_soc= jsonObjectBattery.getString("battery_soc");
                }
                //如果mac、gizdid为空 并且为二代电池
            }else if(dmsBattery.getMac() == null && dmsBattery.getGizDid() ==null && dmsBattery.getSecondType() == 2){
                JSONObject jsonObjectBattery = redisService.getSecondBatteryDeviceCurrentStatus(dmsBattery.getBarCode(),dmsBattery.getSno());
                if(jsonObjectBattery !=null && jsonObjectBattery.getInteger("two_online") ==1){
                    battery_soc= jsonObjectBattery.getString("battery_soc");
                }else{
                    battery_soc="---";
                }
            }
            else{
                DeviceExtBattery deviceExtBattery = deviceExtBatteryService.getDeviceExtBatteryByBarCode(barcode);
                if (Objects.nonNull(deviceExtBattery)) {
                    Device device = deviceService.getDeviceInfoBySno(deviceExtBattery.getSno());
                    if(Objects.nonNull(device)) {
                        JSONObject jsonObjectBattery = dmsBatteryService.getBatteryInfoByGiz(device.getMac());
                        if(jsonObjectBattery!=null){
                            battery_soc= jsonObjectBattery.getString("battery_soc");
                        }
                    }
                }
            }
        }




        return battery_soc;
    }

    @Override
    public List<GeographyPositionDto> getCabinetGeographyData(IndexDataQueryDto indexDataQueryDto) {
        List<CabinetGeographyPositionDto> list = deviceDao.getCabinetGeographyData(indexDataQueryDto);
        List<GeographyPositionDto> geographyPositionDtos = new ArrayList<>();
        for(CabinetGeographyPositionDto dto : list){
            GeographyPositionDto geographyPositionDto = new GeographyPositionDto();
            BeanUtils.copyProperties(dto, geographyPositionDto);
            String lng = dto.getLng();
            String lat = dto.getLat();
            geographyPositionDto.setCenter(lng + "," + lat );
            JSONObject status = redisService.getDeviceCurrentStatus(SpecialProduct.BOLIWEI_CABINET_PK, dto.getMac());
            if (status != null) {
                BoliweiHeartAParam heartAParam = status.toJavaObject(BoliweiHeartAParam.class);
                geographyPositionDto.setBatterys(heartAParam.getBat_sum());
                geographyPositionDto.setBorrowAvail(heartAParam.getBorrow_avail());
                geographyPositionDto.setRepayAvail(heartAParam.getRemand_avail());
                geographyPositionDto.setEnergy(heartAParam.getEnergy());
            }
            geographyPositionDtos.add(geographyPositionDto);
        }

        return geographyPositionDtos;
    }

    @Override
    public LatelyDeviceDto latelyCabinet(String sno) {
        // 返回最近柜子信息
        Device device = getDeviceInfoBySno(sno);
        if(Objects.isNull(device)){
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }
        String exclusive = device.getExclusive();
        if(Objects.isNull(exclusive)){
            LeaseException.throwSystemException(LeaseExceEnums.NO_EXCLUSIVE);
        }

        LatelyDeviceDto returnDto = new LatelyDeviceDto();

        String[] companyIdS = exclusive.split(",");
        for (String cStr : companyIdS){
            Company company = companyService.selectCompany(Integer.valueOf(cStr));
            if(Objects.nonNull(company)){
                returnDto.setCompanyName(company.getCompanyName());
                break;
            }
        }

        // 最近的一个可用站点
        LatelyDeviceDto dto = new LatelyDeviceDto();
        dto.setLatitude(device.getLatitude());
        dto.setLongitude(device.getLongitude());
        dto.setSno(device.getSno());

        List<LatelyDeviceDto> devices = deviceDao.latelyCabinet(dto);
        if(ParamUtil.isNullOrEmptyOrZero(devices)){
            return returnDto;
        }
        for(LatelyDeviceDto latelyDeviceDto : devices){
            String latelyCompanyId = latelyDeviceDto.getExclusive();
            if(Objects.nonNull(latelyCompanyId)){   // 有专属柜配置，则先判断是否是同一个企业在校验柜子是否可用，否则只校验柜子是否可用
                String[] latelyCI = latelyCompanyId.split(",");
                User currentUser = userService.getCurrentUser();
                for(String cStr : latelyCI){
                    if(Objects.equals(currentUser.getCompanyId(), Integer.valueOf(cStr))){
                        JSONObject status = redisService.getDeviceCurrentStatus(SpecialProduct.BOLIWEI_CABINET_PK, latelyDeviceDto.getMac());
                        if (status != null) {
                            BoliweiHeartAParam heartAParam = status.toJavaObject(BoliweiHeartAParam.class);
                            if((heartAParam.getExchange_avail()!=null && heartAParam.getExchange_avail() > 0) || heartAParam.getBorrow_avail() > 0
                                    || heartAParam.getRemand_avail() > 0 || heartAParam.getBat_sum() > 0){ // 可换、可借、可还、有电池
                                returnDto.setLongitude(latelyDeviceDto.getLongitude());
                                returnDto.setLatitude(latelyDeviceDto.getLatitude());
                                returnDto.setDeviceName(latelyDeviceDto.getDeviceName());
                                returnDto.setDistance(latelyDeviceDto.getDistance());
                                returnDto.setSno(latelyDeviceDto.getSno());
                                returnDto.setMac(latelyDeviceDto.getMac());
                            }
                        }
                    }
                }
            } else {
                JSONObject status = redisService.getDeviceCurrentStatus(SpecialProduct.BOLIWEI_CABINET_PK, latelyDeviceDto.getMac());
                if (status != null) {
                    BoliweiHeartAParam heartAParam = status.toJavaObject(BoliweiHeartAParam.class);
                    if((heartAParam.getExchange_avail()!=null && heartAParam.getExchange_avail() > 0) || heartAParam.getBorrow_avail() > 0
                            || heartAParam.getRemand_avail() > 0 || heartAParam.getBat_sum() > 0){ // 可换、可借、可还、有电池
                        returnDto.setLongitude(latelyDeviceDto.getLongitude());
                        returnDto.setLatitude(latelyDeviceDto.getLatitude());
                        returnDto.setDeviceName(latelyDeviceDto.getDeviceName());
                        returnDto.setDistance(latelyDeviceDto.getDistance());
                        returnDto.setSno(latelyDeviceDto.getSno());
                        returnDto.setMac(latelyDeviceDto.getMac());
                    }
                }
            }

        }
        return returnDto;
    }
}
