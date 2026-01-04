package com.gizwits.lease.cabinet.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.boliwei.BoliweiCabinetProtocol;
import com.gizwits.lease.boliwei.BoliweiCtrlService;
import com.gizwits.lease.boliwei.BoliweiPasswordRParam;
import com.gizwits.lease.boliwei.BoliweiStateRParam;
import com.gizwits.lease.cabinet.dao.CabinetPasswordDao;
import com.gizwits.lease.cabinet.dto.CabinetGoOnlineSyncDto;
import com.gizwits.lease.cabinet.dto.CabinetPasswordStatus;
import com.gizwits.lease.cabinet.dto.CabinetPasswordSyncDto;
import com.gizwits.lease.cabinet.entity.CabinetPassword;
import com.gizwits.lease.cabinet.enums.CabinetAndrProtocolFrom;
import com.gizwits.lease.cabinet.enums.CabinetAndrProtocolType;
import com.gizwits.lease.cabinet.service.CabinetPasswordService;
import com.gizwits.lease.china.dao.ChinaAreaDao;
import com.gizwits.lease.china.entity.ChinaArea;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.DeviceOnlineStatus;
import com.gizwits.lease.constant.DeviceStatus;
import com.gizwits.lease.device.cabinet2.CabinetInfoConfig;
import com.gizwits.lease.device.cabinet2.CabinetSyncDto;
import com.gizwits.lease.device.cabinet2.ota.dto.RemoteControllerAndrCabinetDto;
import com.gizwits.lease.device.entity.*;
import com.gizwits.lease.device.entity.dto.DeviceExtCabinetUploadDto;
import com.gizwits.lease.device.event.DevicePinStatus;
import com.gizwits.lease.device.service.*;
import com.gizwits.lease.device.service.impl.DeviceImportServiceImpl;
import com.gizwits.lease.dms.service.IDmsUserService;
import com.gizwits.lease.dms.user.entity.DmsUser;
import com.gizwits.lease.enums.DeviceOriginType;
import com.gizwits.lease.enums.DeviceType;
import com.gizwits.lease.enums.OperationRecordType;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.product.entity.Product;
import com.gizwits.lease.product.service.ProductService;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.util.AreaUtil;
import com.gizwits.lease.util.DeviceControlAPI;
import com.gizwits.lease.util.RandomUtils;
import com.gizwits.lease.util.SpecialProduct;
import com.gizwits.lease.utils.CabinetVersionUtils;
import com.gizwits.lease.utils.ObjectUtils;
import com.gizwits.lease.utils.aes.AesCBCEncryptUtils;
import com.gizwits.lease.xls.bean.DataImportErrorWithTemplateItem;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.session.RowBounds;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * <p>
 * 生产柜子登陆密码的表 服务实现类
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-05-17
 */
@Service
public class CabinetPasswordServiceImpl extends ServiceImpl<CabinetPasswordDao, CabinetPassword> implements CabinetPasswordService {

    Logger logger = LoggerFactory.getLogger (CabinetPasswordServiceImpl.class);

    @Autowired
    DeviceService deviceService;
    @Autowired
    private ProductService productService;

    @Autowired
    private IDmsUserService dmsUserService;
    @Autowired
    private DeviceLaunchAreaService deviceLaunchAreaService;
    @Autowired
    private RedisService redisService;
    @Autowired
    private SysUserService sysUserService;
    @Autowired
    private BoliweiCtrlService boliweiCtrlService;
    @Autowired
    private ChinaAreaDao chinaAreaDao;
    @Autowired
    private DeviceExtCabinetPasswordService deviceExtCabinetPasswordService;

    @Autowired
    private IOperationRecordService operationRecordService;

    @Autowired
    private DeviceExtCabinetDoorService deviceExtCabinetDoorService;

    @Autowired
    private OperationRecordLogService operationRecordLogService;

    ExecutorService executor = Executors.newFixedThreadPool (100);

    @Override
    public HashSet<String> getCabinetPasswordList(CabinetPasswordSyncDto cabinetPasswordSyncDto) {
        if (Objects.isNull(cabinetPasswordSyncDto)){
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_CABINET_POST_PARAM_ERROR);
        }
        long st = System.currentTimeMillis ()/1000;
        long timeStampInt = 0;
        try{
            timeStampInt = (cabinetPasswordSyncDto.getTimeStamp()/1000);
        }catch (Exception exception){
            LeaseException.throwSystemException (LeaseExceEnums.PARAMS_ERRORS);
        }
        long dv = st - timeStampInt;
        if(dv > 60){ //验证时间戳与当前时间按是否大于1分钟
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_CABINET_TIMEOUT);
        }

        String cabinetMacSecret = cabinetPasswordSyncDto.getMac();
        String cabinetMac = AesCBCEncryptUtils.decrypt(AesCBCEncryptUtils.KEY, AesCBCEncryptUtils.INITVECTOR, cabinetMacSecret);
        if (Objects.isNull (cabinetMac)){
            LeaseException.throwSystemException (LeaseExceEnums.PARAMS_ERRORS);
        }
        cabinetMac = cabinetMac.toLowerCase();
        Device cabinetDevice= deviceService.getDeviceByMac(cabinetMac);
        if (Objects.isNull(cabinetDevice)){
            logger.error("getPinList--cabinet2 mac="+cabinetMac);
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_CABINET_NOT_FOUND);
        }
        //生成密码
        HashSet<String> randomlist = new HashSet<>();

        Integer lenth = 8;
        Integer num=50;
        RandomUtils.generateCabinetPasswordList(lenth, num,randomlist);

        String finalCabinetMac = cabinetMac;
        executor.execute (new Runnable ( ) {
            @Override
            public void run() {
                List<Integer> status = new ArrayList<> ();
                status.add(CabinetPasswordStatus.NEWGENERATION.getStatus ());
                status.add(CabinetPasswordStatus.ALREADYUSED.getStatus ());
                //废弃上一次生成的pinkey
                EntityWrapper<CabinetPassword> entityWrapper = new EntityWrapper<>();
                entityWrapper.eq("cabinet_mac",cabinetDevice.getMac())
                        .in("status", status);
                CabinetPassword updateCabinetPasswordStatus = new CabinetPassword();
                updateCabinetPasswordStatus.setStatus(DevicePinStatus.EXPIRED.getCode());
                update(updateCabinetPasswordStatus,entityWrapper);

                //异步处理插入
                List<CabinetPassword> passwordArrayList = new ArrayList<> ();
                Date nowDate = new Date ();
                //循环插入值
                for(String passwordStr : randomlist){
                    CabinetPassword cabinetPassword = new CabinetPassword();
                    cabinetPassword.setStatus(CabinetPasswordStatus.NEWGENERATION.getStatus ());
                    cabinetPassword.setCtime(nowDate);
                    cabinetPassword.setUtime (nowDate);
                    cabinetPassword.setPassword (passwordStr);
                    cabinetPassword.setCabinetMac(finalCabinetMac);
                    passwordArrayList.add(cabinetPassword);

                }
                boolean result=  insertBatch(passwordArrayList);
                logger.info ("柜子密码批量写入结果{}",result);
                //返回数组
            }
        });



        return randomlist;
    }

    private DeviceLaunchArea parseDeviceLaunchArea(String name, String government, String address, SysUser sysUser) {
        if (org.apache.commons.lang.StringUtils.isBlank(government)) {
            return null;
        }
        String parts[] = government.split("/");
        ChinaArea[] chinaAreas = new ChinaArea[3];
        for (int i = 0; i < parts.length && i < chinaAreas.length; i++) {
            EntityWrapper<ChinaArea> wrapper = new EntityWrapper();
            wrapper.like("name", parts[i] + "%");
            List<ChinaArea> chinaAreaList = chinaAreaDao.selectPage(new RowBounds(0, 10), wrapper);
            if (ObjectUtils.isNullOrEmpty(chinaAreaList)) {
                return null;
            }
            ChinaArea chinaArea = findBestArea(chinaAreaList, parts[i], i);
            if (chinaArea == null) {
                return null;
            }
            chinaAreas[i] = chinaArea;
        }

        return AreaUtil.createDeviceLaunchAreaBy(name, chinaAreas, address, sysUser);
    }

    private ChinaArea findBestArea(List<ChinaArea> chinaAreas, String d, int idx) {
        if (chinaAreas.size() == 1) {
            return chinaAreas.get(0);
        }

        ChinaArea match = null;
        for (ChinaArea ca : chinaAreas) {
            if (Objects.equals(ca.getName(), d)) {
                match = ca;
                break;
            }
        }

        if (match != null && match.getParentCode() == 0 && idx != 0) {
            return null;
        }
        return match;
    }

    /**
     * 首次上线2.0柜子录入系统并返回初始密码
     *
     * @param cabinetGoOnlineSyncDto
     */
    @Override
    public String firstCabinetGoOnline(CabinetGoOnlineSyncDto cabinetGoOnlineSyncDto) {
        if (Objects.isNull(cabinetGoOnlineSyncDto)) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_CABINET_POST_PARAM_ERROR);
        }
        SysUser sysUser = sysUserService.selectById(201145);
        if(Objects.isNull(sysUser)){
            LeaseException.throwSystemException(LeaseExceEnums.CONTACT_CUSTOMER_SERVICE2,"获取权限用户为空，导入失败，请联系开发人员！");
        }
        String firstPassword = RandomStringUtils.random(6, new char[]{'0','1','2','3','4','5','6', '7', '8', '9'});
        String cabinetMacSecret = cabinetGoOnlineSyncDto.getMac();
        String cabinetMac = AesCBCEncryptUtils.decrypt(AesCBCEncryptUtils.KEY, AesCBCEncryptUtils.INITVECTOR, cabinetMacSecret);
        if (Objects.isNull(cabinetMac)) {
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERRORS);
        }
        SimpleDateFormat simpleFormat = new SimpleDateFormat("yyyyMMdd-hh");
        Device device = deviceService.getDeviceByMac(cabinetMac);
        if (Objects.isNull(device)) {
            Date firstTime = new Date();
            String name = "工厂初次上线" + simpleFormat.format(firstTime);
            String governmentArea = "广东省/东莞市/东城区";
            String address = "博力威工厂";
            //首次上线
            String sno = deviceService.getSno();
            device = new Device();
            device.setSno(sno);
            device.setMac(org.apache.commons.lang.StringUtils.lowerCase(cabinetMac));
            device.setUtime(firstTime);
            device.setCtime(firstTime);
            DeviceLaunchArea deviceLaunchArea = parseDeviceLaunchArea(name, governmentArea, address, sysUser);
            deviceLaunchAreaService.insert(deviceLaunchArea);
            device.setLaunchAreaId(deviceLaunchArea.getId());
            device.setLaunchAreaName(deviceLaunchArea.getAddress());
            device.setProvince(deviceLaunchArea.getProvince());
            device.setCity(deviceLaunchArea.getCity());
            device.setName(name);

            device.setLatitude(new BigDecimal(23.1623191179));
            device.setLongitude(new BigDecimal(113.3209168911));
            device.setShowInClient(false);
            device.setWorkStatus(DeviceStatus.OFFLINE.getCode());
            device.setOnlineStatus(2);
            device.setOwnerId(sysUser.getId());
            device.setSysUserId(sysUser.getId());
            device.setOrigin(DeviceOriginType.INPUT.getCode());
            //获取productKey
            String productKey = SpecialProduct.BOLIWEI_CABINET_PK;
            Product product = productService.selectOne(new EntityWrapper<Product>().eq("gizwits_product_key", productKey).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
            if (!ParamUtil.isNullOrEmptyOrZero(product)) {
                device.setProductId(product.getId());
                device.setProductName(product.getName());
                //创建二维码
                device = deviceService.createQrcodeAndAuthDevice(device, product, sysUser, null);
            }

            device.setType(DeviceType.CABINET.getType());

            device.setHwVer("v2");
            deviceService.insert(device);
            String result = AesCBCEncryptUtils.encrypt(AesCBCEncryptUtils.KEY, AesCBCEncryptUtils.INITVECTOR, firstPassword);
            return result;
        }
        return null;
    }

    @Override
    public int getRemainderPasswordCount(String cabinetMac) {
        EntityWrapper<CabinetPassword> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("cabinet_mac",cabinetMac)
                .eq("status",CabinetPasswordStatus.NEWGENERATION.getStatus ());
        int result= selectCount(entityWrapper);
        return result;
    }


    public CabinetPassword getNewCabinetPasswordByMac(String cabinetMac){

            EntityWrapper<CabinetPassword> entityWrapper = new EntityWrapper<>();
            entityWrapper.eq("cabinet_mac",cabinetMac).eq("status",CabinetPasswordStatus.NEWGENERATION.getStatus ());
            List<CabinetPassword> list = selectList(entityWrapper);
            if (list != null && list.size() >0){
                return list.get(0);
            }

            return  null;

    }

    @Override
    public String getCabinetLoginPassword(String sno) {
        //根据sno取柜子mac
        Device device = deviceService.selectById(sno);
        if(ParamUtil.isNullOrEmptyOrZero(device)){
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }

        DmsUser currentUser = dmsUserService.getCurrentUser();

        String cabinetMac = device.getMac();

        boolean isNewCabinet = CabinetVersionUtils.isAndroidCabinet (device);
        if (isNewCabinet || device.getHwVer().equals("v2")){//2.0 的柜子登陆密码个数消耗不均衡的时候通知柜子去拉取密码
            int remainderPasswordCount = getRemainderPasswordCount(cabinetMac);
             String newLoginPasswordCountStr = SysConfigUtils.get(CommonSystemConfig.class).getUnusedCabientLoginPasswordCount();

            if (remainderPasswordCount<Integer.valueOf (newLoginPasswordCountStr)){
                new Thread (new Runnable ( ) {
                    @Override
                    public void run() {
                        try {
                            RemoteControllerAndrCabinetDto remoteControllerAndrCabinetDto = new RemoteControllerAndrCabinetDto ();
                            remoteControllerAndrCabinetDto.setCabinetAndrProtocolType (CabinetAndrProtocolType.SEND_CABINET_SYNC.getType ());
                            CabinetSyncDto cabinetSyncDto = new CabinetSyncDto ();
                            cabinetSyncDto.setSyncUtc (false);
                            cabinetSyncDto.setSyncPin (false);
                            cabinetSyncDto.setSyncCabinetPassword (true);
                            remoteControllerAndrCabinetDto.setSync (cabinetSyncDto);
                            boliweiCtrlService.remoteControllerAndrCabinet(device,remoteControllerAndrCabinetDto);
                            logger.warn ("柜子{}密码不足{}通知柜子同步柜子密码",cabinetMac,newLoginPasswordCountStr);
                        }catch (Exception exception){
                            exception.printStackTrace ( );
                        }
                    }
                }).start ();

            }

        }

        String cacheCabinetPassword =  redisService.getCabinetLoginPassword (device.getMac(),currentUser.getId()+"");
        Date time = new Date();
        if (Objects.isNull(cacheCabinetPassword)){
            //获取码，修改该码状态
            CabinetPassword cabinetPassword = getNewCabinetPasswordByMac(cabinetMac);
            if(Objects.isNull(cabinetPassword)){
                LeaseException.throwSystemException(LeaseExceEnums.NO_CABINET_PASSWORD);
            }
            cabinetPassword.setWorkUserId (currentUser.getId());
            cabinetPassword.setStatus(CabinetPasswordStatus.ALREADYUSED.getStatus ());
            cabinetPassword.setUtime(time);//更新密码时间
            updateById(cabinetPassword);
            String defaultExpired = SysConfigUtils.get(CommonSystemConfig.class).getDefaultCabinetLoginPasswordExpired();
            redisService.cacheCabinetLoginPassword (cabinetMac,currentUser.getId()+"",cabinetPassword.getPassword ()+"", Long.valueOf(defaultExpired));
            return cabinetPassword.getPassword ();
        }else{
            return cacheCabinetPassword;
        }

    }

    @Override
    public JSONObject getCabinetLoginPassword2(String sno) {
        //根据sno取柜子
        Device device = deviceService.selectById(sno);
        if(ParamUtil.isNullOrEmptyOrZero(device)){
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }
        //检查设备是否离线
        if(device.getOnlineStatus()== DeviceOnlineStatus.OFFLINE.getCode()){
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_OFFLINE);
        }
        //获取当前BD用户
        DmsUser currentUser = dmsUserService.getCurrentUser();

        //发送密码设置到柜子
        String password = sendCabinetLoginPassword(device, 2);

        //添加BD的操作记录
        OperationRecord operationRecord = new OperationRecord();
        operationRecord.setSno(device.getSno());
        operationRecord.setMac(device.getMac());
        operationRecord.setReason(OperationRecordType.GET_PASSWORD.getDesc());
        operationRecord.setType(OperationRecordType.GET_PASSWORD.getCode());
        operationRecord.setCtime(new Date());
        operationRecord.setName(device.getName());
        operationRecord.setUserName(currentUser.getUsername());
        operationRecord.setSysUserId(currentUser.getId());
        operationRecord.setDmsUserName(currentUser.getUsername());
        operationRecord.setUserId(currentUser.getId());
//        operationRecord.setDmsUserName("测试");
//        operationRecord.setUserId(1);
        operationRecordService.insert(operationRecord);

        //记录整柜查询结果
        BoliweiStateRParam boliweiStateRParam = deviceExtCabinetDoorService.getBoliweiStateRParam(device);
        List<BoliweiStateRParam.Door> doors = boliweiStateRParam.getDoors();
        for(BoliweiStateRParam.Door door:doors){
            OperationRecordLog operationRecordLog = new OperationRecordLog();
            operationRecordLog.setOperationRecordId(operationRecord.getId());
            operationRecordLog.setType(0);
            operationRecordLog.setSerial(door.getIndex());
            operationRecordLog.setStatus(door.getStatus());
            operationRecordLog.setBanstat(door.getBanstat());
            operationRecordLog.setSn(door.getSn());
            operationRecordLog.setEnergyLeft(door.getEnergy_left().intValue());
            operationRecordLog.setCtime(new Date());
            operationRecordLogService.insert(operationRecordLog);
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("password", password);
        jsonObject.put("operationRecordId", operationRecord.getId());

        return jsonObject;
    }

    @Override
    public void getCabinetLoginPasswordFinish(JSONObject jsonObject) {
        //根据sno取柜子
        Device device = deviceService.selectById(jsonObject.getString("sno"));
        if(ParamUtil.isNullOrEmptyOrZero(device)){
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }

        //检查设备是否离线
        if(device.getOnlineStatus()== DeviceOnlineStatus.OFFLINE.getCode()){
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_OFFLINE);
        }

        //发送密码设置到柜子
        sendCabinetLoginPassword(device, 1);

        //记录整柜查询结果
        BoliweiStateRParam boliweiStateRParam = deviceExtCabinetDoorService.getBoliweiStateRParam(device);
        List<BoliweiStateRParam.Door> doors = boliweiStateRParam.getDoors();
        for(BoliweiStateRParam.Door door:doors){
            OperationRecordLog operationRecordLog = new OperationRecordLog();
            operationRecordLog.setOperationRecordId(jsonObject.getInteger("operationRecordId"));
            operationRecordLog.setType(1);
            operationRecordLog.setSerial(door.getIndex());
            operationRecordLog.setStatus(door.getStatus());
            operationRecordLog.setBanstat(door.getBanstat());
            operationRecordLog.setSn(door.getSn());
            operationRecordLog.setEnergyLeft(door.getEnergy_left().intValue());
            operationRecordLog.setCtime(new Date());
            operationRecordLogService.insert(operationRecordLog);
        }
    }

    /**
     *
     * @param device
     * @param type  类型 1 系统发送  2  BD申请发送
     * @return
     */
    @Override
    public String sendCabinetLoginPassword(Device device, int type){
        //生成随机密码
        String password = RandomStringUtils.random(6, new char[]{'0','1','2','3','4','5','6', '7', '8', '9'});

        //下发记录，存入数据
        DeviceExtCabinetPassword cabinetPassword = new DeviceExtCabinetPassword();
        cabinetPassword.setCabinetMac(device.getMac());
        cabinetPassword.setCabinetSno(device.getSno());
        cabinetPassword.setCtime(new Date());
        if(type==1){
            cabinetPassword.setType(4);
        }else{
            cabinetPassword.setType(6);
        }
        cabinetPassword.setReturnCabinetPassword(password);
        deviceExtCabinetPasswordService.insert(cabinetPassword);

        //清除Redis缓存中数据
        redisService.deleteCabinetLoginPasswordCache(device.getMac());

        boolean isNewCabinet = CabinetVersionUtils.isAndroidCabinet (device);
        if (isNewCabinet){
            RemoteControllerAndrCabinetDto remoteControllerAndrCabinetDto = new RemoteControllerAndrCabinetDto ();
            remoteControllerAndrCabinetDto.setCabinetAndrProtocolType (CabinetAndrProtocolType.OUT_BATTERY_THRESHOLD.getType ());
            remoteControllerAndrCabinetDto.setCabinetAndrProtocolFrom (CabinetAndrProtocolFrom.BACKEND_JS.getType ());
            CabinetInfoConfig cabinetInfoConfig = new CabinetInfoConfig ();
            cabinetInfoConfig.setCabinet_login_password (password);
            cabinetInfoConfig.setIs_config_out_bar_value (false);
            remoteControllerAndrCabinetDto.setCabinetInfoConfig (cabinetInfoConfig);
            boliweiCtrlService.remoteControllerAndrCabinet (device,remoteControllerAndrCabinetDto);
            if(type==1){
                logger.info("系统生成，{}发送密码到2代柜{}", device.getSno(), cabinetInfoConfig.getCabinet_login_password());
            }else{
                logger.info("BD主动申请，{}发送密码到2代柜{}", device.getSno(), cabinetInfoConfig.getCabinet_login_password());
            }
        }else{
            BoliweiPasswordRParam rParam = new BoliweiPasswordRParam();
            rParam.setPasswd(password);
            rParam.setTs(Long.toString(System.currentTimeMillis()));
            BoliweiCabinetProtocol protocol = new BoliweiCabinetProtocol(BoliweiCabinetProtocol.OP_SET_PASSWD_A);
            String datarParam = aesToPassword( JSONObject.toJSONString( rParam));
            protocol.setCrypt_conent(datarParam);
            String data = JSONObject.toJSONString(protocol);
            DeviceControlAPI.remoteControlRaw(SpecialProduct.BOLIWEI_CABINET_PK, device.getGizDid(), data,null);
            if(type==1){
                logger.info("系统生成，{}发送密码到1代柜{}", device.getSno(), rParam.getPasswd());
            }else{
                logger.info("BD主动申请，{}发送密码到1代柜{}", device.getSno(), rParam.getPasswd());
            }
        }
        for (int i = 0; i < 200; i++) {
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            String cacheCabinetPassword =  redisService.getCabinetLoginPassword (device.getMac());
            if (StringUtils.isEmpty(cacheCabinetPassword)) {
                continue;
            }

            //之前申请的密码设置为失效
            DeviceExtCabinetPassword deviceExtCabinetPassword = deviceExtCabinetPasswordService.selectOne(
                    new EntityWrapper<DeviceExtCabinetPassword>()
                            .eq("cabinet_sno", device.getSno())
                            .eq("cabinet_mac", device.getMac())
                            .eq("type", 7));
            if(Objects.nonNull(deviceExtCabinetPassword)){
                deviceExtCabinetPassword.setType(8);
                deviceExtCabinetPasswordService.updateById(deviceExtCabinetPassword);
            }
            //上报记录，存入数据
            DeviceExtCabinetPassword cabinetLoginPassword = new DeviceExtCabinetPassword();
            cabinetLoginPassword.setCabinetMac(device.getMac());
            cabinetLoginPassword.setCabinetSno(device.getSno());
            cabinetLoginPassword.setCtime(new Date());
            if(type==1){
                cabinetLoginPassword.setType(5);
            }else{
                cabinetLoginPassword.setType(7);
            }
            cabinetLoginPassword.setReturnCabinetPassword(cacheCabinetPassword);
            deviceExtCabinetPasswordService.insert(cabinetLoginPassword);
            if(type==1){
                logger.info("系统生成，收到柜子{}密码{}", device.getSno(), cacheCabinetPassword);
            }else{
                logger.info("BD主动申请，收到柜子{}密码{}", device.getSno(), cacheCabinetPassword);
            }
            return cacheCabinetPassword;
        }
        LeaseException.throwSystemException(LeaseExceEnums.SEND_CMD_TIMEOUT);
        return null;
    }

    private String aesToPassword(String password) {
        String encryptStr = AesCBCEncryptUtils.encrypt(AesCBCEncryptUtils.KEY, AesCBCEncryptUtils.INITVECTOR, password);
        logger.info("===> 加密后16进制的密文:{} ", encryptStr);
        return encryptStr;
    }

}
