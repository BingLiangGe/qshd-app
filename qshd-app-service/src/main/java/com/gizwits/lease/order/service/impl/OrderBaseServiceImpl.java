package com.gizwits.lease.order.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.api.SmsApi;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.entity.SysUserExt;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.boot.utils.*;
import com.gizwits.lease.app.utils.LeaseUtil;
import com.gizwits.lease.boliwei.BoliweiCabinetProtocol;
import com.gizwits.lease.boliwei.BoliweiCtrlAParam;
import com.gizwits.lease.boliwei.BoliweiCtrlService;
import com.gizwits.lease.boliwei.qshd.BoliweiCtrlResponseParam;
import com.gizwits.lease.boliwei.qshd.QshdBatteryParam;
import com.gizwits.lease.cabinet.enums.CabinetAndrProtocolFrom;
import com.gizwits.lease.cabinet.enums.CabinetAndrProtocolType;
import com.gizwits.lease.cabinet.enums.DoorCodingStatus;
import com.gizwits.lease.cabinet.enums.OrderQrCodeType;
import com.gizwits.lease.card.dto.CardConsumeDto;
import com.gizwits.lease.card.service.CardService;
import com.gizwits.lease.china.entity.ChinaArea;
import com.gizwits.lease.china.service.ChinaAreaService;
import com.gizwits.lease.company.entity.Company;
import com.gizwits.lease.company.entity.CompanyUser;
import com.gizwits.lease.company.service.CompanyService;
import com.gizwits.lease.company.service.CompanyUserService;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.config.NettyConfig;
import com.gizwits.lease.constant.*;
import com.gizwits.lease.device.battery.dto.BatteryUpdateDto;
import com.gizwits.lease.device.battery.dto.CabinetReportBatDto;
import com.gizwits.lease.device.cabinet2.*;
import com.gizwits.lease.device.cabinet2.ota.dto.RemoteControllerAndrCabinetDto;
import com.gizwits.lease.device.cabinet2.pin.dto.PinOrderListDto;
import com.gizwits.lease.device.cabinet2.pin.dto.PinOrderResultDto;
import com.gizwits.lease.device.cabinet2.pin.dto.PinOrderSyncResultDto;
import com.gizwits.lease.device.cabinet2.protocol.CabinetAndrProtocol;
import com.gizwits.lease.device.cabinet2.protocol.SendCabinetEvent;
import com.gizwits.lease.device.dao.DeviceDao;
import com.gizwits.lease.device.dao.DeviceExtBatteryDao;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceExtBattery;
import com.gizwits.lease.device.entity.DeviceExtCabinetDoor;
import com.gizwits.lease.device.entity.DeviceLaunchArea;
import com.gizwits.lease.device.entity.dto.DeviceExtBatteryDto;
import com.gizwits.lease.device.event.DevicePinStatus;
import com.gizwits.lease.device.event.EventDeviceStatusTypeEnum;
import com.gizwits.lease.device.service.*;
import com.gizwits.lease.device.vo.DeviceUsingVo;
import com.gizwits.lease.dms.device.entity.DmsBattery;
import com.gizwits.lease.dms.enums.BatteryStatus;
import com.gizwits.lease.dms.service.IDmsBatteryService;
import com.gizwits.lease.email.MailOperation;
import com.gizwits.lease.email.auth.MailAuthenticator;
import com.gizwits.lease.email.bean.MailBean;
import com.gizwits.lease.enums.*;
import com.gizwits.lease.event.BindGizwitsDeviceEvent;
import com.gizwits.lease.exceptions.ExcelException;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.export.ExportHelper;
import com.gizwits.lease.fee.dto.FeeStandardDto;
import com.gizwits.lease.fee.entity.FeeStandard;
import com.gizwits.lease.fee.service.FeeStandardService;
import com.gizwits.lease.flow.service.AgentBillDetailService;
import com.gizwits.lease.install.entity.InstallFeeOrder;
import com.gizwits.lease.install.entity.InstallFeeRule;
import com.gizwits.lease.install.service.InstallFeeOrderService;
import com.gizwits.lease.install.service.InstallFeeRuleService;
import com.gizwits.lease.integral.RecordService;
import com.gizwits.lease.integral.StrategyService;
import com.gizwits.lease.integral.entity.Record;
import com.gizwits.lease.integral.entity.Strategy;
import com.gizwits.lease.manager.entity.Agent;
import com.gizwits.lease.manager.entity.Operator;
import com.gizwits.lease.manager.service.AgentService;
import com.gizwits.lease.manager.service.OperatorService;
import com.gizwits.lease.manager.service.UserAgentService;
import com.gizwits.lease.message.entity.MessageTemplate;
import com.gizwits.lease.message.service.MessageTemplateService;
import com.gizwits.lease.order.dao.OrderBaseCommandLogDao;
import com.gizwits.lease.order.dao.OrderBaseDao;
import com.gizwits.lease.order.dto.*;
import com.gizwits.lease.order.entity.*;
import com.gizwits.lease.order.entity.dto.EarlyEndDto;
import com.gizwits.lease.order.entity.dto.OrderBaseOccupyDto;
import com.gizwits.lease.order.service.*;
import com.gizwits.lease.order.vo.AppOrderDetailVo;
import com.gizwits.lease.order.vo.AppOrderVo;
import com.gizwits.lease.order.vo.DoorOrderListVo;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.pinkey.entity.CabinetPinKey;
import com.gizwits.lease.pinkey.service.CabinetPinKeyService;
import com.gizwits.lease.pinorder.entity.CabinetPinOrder;
import com.gizwits.lease.pinorder.service.CabinetPinOrderService;
import com.gizwits.lease.product.dto.ProductServiceModeDetailForAppDto;
import com.gizwits.lease.product.entity.Product;
import com.gizwits.lease.product.entity.ProductCommandConfig;
import com.gizwits.lease.product.entity.ProductServiceDetail;
import com.gizwits.lease.product.entity.ProductServiceMode;
import com.gizwits.lease.product.service.ProductCommandConfigService;
import com.gizwits.lease.product.service.ProductService;
import com.gizwits.lease.product.service.ProductServiceDetailService;
import com.gizwits.lease.product.service.ProductServiceModeService;
import com.gizwits.lease.product.vo.AppProductServiceDetailVo;
import com.gizwits.lease.product.vo.ProductServiceDetailVo;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.trade.service.TradeBaseService;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.entity.UserChargeCard;
import com.gizwits.lease.user.entity.UserWxExt;
import com.gizwits.lease.user.service.TestUserService;
import com.gizwits.lease.user.service.UserChargeCardService;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.user.service.UserWxExtService;
import com.gizwits.lease.util.DateUtil;
import com.gizwits.lease.util.*;
import com.gizwits.lease.utils.CabinetVersionUtils;
import com.gizwits.lease.utils.JxlExcelUtils;
import com.gizwits.lease.utils.aes.AesCBCEncryptUtils;
import com.gizwits.lease.wallet.entity.UserWallet;
import com.gizwits.lease.wallet.entity.UserWalletChargeOrder;
import com.gizwits.lease.wallet.entity.UserWalletIgnore;
import com.gizwits.lease.wallet.service.UserWalletChargeOrderService;
import com.gizwits.lease.wallet.service.UserWalletIgnoreService;
import com.gizwits.lease.wallet.service.UserWalletService;
import com.google.gson.Gson;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.map.HashedMap;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 订单表 服务实现类
 * </p>
 *
 * @author rongmc
 * @since 2017-06-30
 */
@Service
public class OrderBaseServiceImpl extends ServiceImpl<OrderBaseDao, OrderBase> implements OrderBaseService {

    private static Logger loggerOrder = LoggerFactory.getLogger("ORDER_LOGGER");

    @Autowired
    private OrderBaseDao orderBaseDao;

    @Autowired
    private DeviceExtBatteryDao deviceExtBatteryDao;

    @Autowired
    private DeviceExtCabinetService deviceExtCabinetService;

    @Autowired
    private TradeBaseService tradeBaseService;

    @Autowired
    private OrderStatusFlowService orderStatusFlowService;

    @Autowired
    private OrderExtByQuantityService orderExtByQuantityService;

    @Autowired
    private ProductServiceDetailService productServiceDetailService;

    @Autowired
    private ProductServiceModeService productServiceModeService;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private DeviceDao deviceDao;

    @Autowired
    private OrderPayRecordService orderPayRecordService;

    @Autowired
    private OrderExtByTimeService orderExtByTimeService;

    @Autowired
    private UserService userService;

    @Autowired
    private UserWxExtService userWxExtService;

    @Autowired
    private ProductCommandConfigService productCommandConfigService;
    @Autowired
    private DeviceLaunchAreaService deviceLaunchAreaService;

    @Autowired
    private ProductService productService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private SysUserService sysUserService;
    @Autowired
    private BatteryLogUtil batteryLogUtil;

    @Autowired
    private OperatorService operatorService;

    @Autowired
    private MessageTemplateService messageTemplateService;

    @Autowired
    private UserChargeCardService userChargeCardService;

    @Autowired
    private CardService cardService;

    @Autowired
    private InstallFeeRuleService installFeeRuleService;
    @Autowired
    private InstallFeeOrderService installFeeOrderService;

    @Autowired
    private OrderExtCabinetService orderExtCabinetService;

    @Autowired
    private TimePackageOrderService timePackageOrderService;

    @Autowired
    private UserWalletService userWalletService;

    @Autowired
    private FeeStandardService feeStandardService;

    @Autowired
    private TestUserService testUserService;
    @Autowired
    private CompanyUserService companyUserService;

    @Autowired
    private OrderBaseService orderBaseService;

    @Autowired
    private EventUtil event;

    @Autowired
    AgentService agentService;

    @Autowired
    private BoliweiCtrlService boliweiCtrlService;

    @Autowired
    DeviceExtBatteryService deviceExtBatteryService;

    @Autowired
    private CabinetPinKeyService cabinetPinKeyService;

    @Autowired
    private CabinetPinOrderService cabinetPinOrderService;

    @Autowired
    RestTemplate restTemplate;

    @Autowired
    private BatteryLossRecordService batteryLossRecordService;

    @Autowired
    private IDmsBatteryService dmsBatteryService;
    @Autowired
    private IOrderBaseCommandLogService orderlogService;
    @Autowired
    private OrderBaseCommandLogDao orderBaseCommandLogDao;

    @Autowired
    private ApplicationEventPublisher applicationEventPublisher;

    @Autowired
    DeviceExtCabinetDoorService deviceExtCabinetDoorService;

    @Autowired
    private CompanyService companyService;

    @Autowired
    private RecordService recordService;

    @Autowired
    private StrategyService strategyService;

    @Autowired
    private ChinaAreaService chinaAreaService;

    @Autowired
    private OrderBaseReturnBatteryInfoService orderBaseReturnBatteryInfoService;

    @Autowired
    private UserWalletChargeOrderService userWalletChargeOrderService;

    @Autowired
    UserAgentService userAgentService;

    @Autowired
    AgentBillDetailService agentBillDetailService;

    @Autowired
    private UserWalletIgnoreService userWalletIgnoreService;

    @Override
    public Integer getPinKey(AppUsingOrderDto orderDto, Integer fromType) {
        //pin码换电使用次数
        String defaultPinKeyUseCount = SysConfigUtils.get(CommonSystemConfig.class).getDefaultPinKeyUseCount();
        int count = Integer.valueOf(defaultPinKeyUseCount);

        //根据sno取柜子mac
        Device device = deviceService.selectById(orderDto.getSno());
        if (ParamUtil.isNullOrEmptyOrZero(device)) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }

        User currentUser = userService.getCurrentUser();

        //增加专属柜判断
        String exclusive = device.getExclusive();
        if(org.apache.commons.lang3.StringUtils.isNotEmpty(exclusive)){
            boolean result = true;
            String[] companyIds = exclusive.split(",");

            Company company = null;
            for(String companyId:companyIds){
                EntityWrapper<Company> wrapper = new EntityWrapper<>();
                wrapper.eq("id", Integer.valueOf(companyId)).eq("is_deleted", false);
                company = companyService.selectOne(wrapper);
                if(Objects.nonNull(company)){
                    break;
                }
            }

            //专属柜企业不存在，不存在专属
            if(Objects.isNull(company)){
                result = false;
            }else{
                CompanyUser companyUser = companyUserService.selectOne(new EntityWrapper<CompanyUser>()
                        .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                        .eq("user_id", currentUser.getId()));
                if(Objects.nonNull(companyUser)){
                    for(String companyId:companyIds){
                        if(Integer.valueOf(companyId)==companyUser.getCompanyId()){
                            result = false;
                            break;
                        }
                    }
                }
            }

            if(result){
                LeaseException.throwSystemException(LeaseExceEnums.EXCLUSIVE_DEVICE, "骑士您好！本站为"+company.getCompanyName()+"专属换电柜，请在地图查看离您最近的站点，前往使用");
            }
        }

        if (!DeviceStatus.OFFLINE.getCode().equals(device.getOnlineStatus())) {//判断设备是否为离线，离线，不做忙状态判断
            if (!DeviceStatus.FREE.getCode().equals(device.getWorkStatus())) {//判断设备上报的工作状态是否为空闲，否则提示设备非空闲
                LeaseException.throwSystemException(LeaseExceEnums.DEVICE_NOT_FREE);
            }
        }

        userWalletService.checkValidDepositeAndTimePackageOrder(currentUser, device);

        //限制预删除用户
        //判断用户是否为预删除的企业用户    2020-04-17
        CompanyUser companyUser = companyUserService.selectOne(new EntityWrapper<CompanyUser>()
                .eq("user_id", currentUser.getId())
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                .eq("pre_deleted", 1));
        if(Objects.nonNull(companyUser)){
            loggerOrder.info("查询到用户{}为企业预删除用户，不能试用PIN码换电", currentUser.getId());
            LeaseException.throwSystemException(LeaseExceEnums.PREDELETE_USER_NOT_PIN);
        }

        OrderBase usingPreOrder = orderBaseService.selectOne(new EntityWrapper<OrderBase>().eq("order_no",orderDto.getOrderNo()).eq("order_status", OrderStatus.USING.getCode())
                .eq("user_id", currentUser.getId()).orderBy("pay_time", false).last("limit 1"));
        if (usingPreOrder == null) {
            loggerOrder.warn("【骑士换电】getPinKey usingOrder订单查询为空，条件user_id:{}，进行pin 码换电 操作，充电柜sno：{}", currentUser.getId(), orderDto.getSno());
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS_NOT_ALLOWED_PGET);
        }

        if (UserStatus.BLACK.getCode().equals(currentUser.getStatus())) {
            LeaseException.throwSystemException(LeaseExceEnums.USER_IN_BLACK);
        }

        if (StringUtils.isEmpty(usingPreOrder.getBatterySn())) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS_OR_NOBATTERY);
        }

        String mac = device.getMac();
        //判断当天pin码换电次数

        int i = cabinetPinKeyService.countUse(mac, currentUser.getId());
        if (i > count) {
            LeaseException.throwSystemException(LeaseExceEnums.EXCEED_USE_COUNT);
        }

        boolean isNewCabinet = CabinetVersionUtils.isAndroidCabinet(device);
        if (isNewCabinet) {//2.0 的柜子pin 码个数消耗不均衡的时候通知柜子去拉取pin 码
            int remainderPinkey = cabinetPinKeyService.getRemainderPinKey(mac);
            String defaultLowPinKeyCountStr = SysConfigUtils.get(CommonSystemConfig.class).getDefaultLowPinKeyCount();
            String enableAckStrategy = SysConfigUtils.get(CommonSystemConfig.class).getEnableAckStrategy();
            Integer lowPinKeyCount = Integer.valueOf(defaultLowPinKeyCountStr);
            if (remainderPinkey < lowPinKeyCount) {
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        try {
//                            String defaultExpired = SysConfigUtils.get(CommonSystemConfig.class).getDefaultPinKeyExpired();
//                            Integer sleepTime= Integer.valueOf (defaultExpired);
//                            Thread.sleep (sleepTime*60*1000);
                            RemoteControllerAndrCabinetDto remoteControllerAndrCabinetDto = new RemoteControllerAndrCabinetDto();
                            remoteControllerAndrCabinetDto.setCabinetAndrProtocolType(CabinetAndrProtocolType.SEND_CABINET_SYNC.getType());
                            CabinetSyncDto cabinetSyncDto = new CabinetSyncDto();
                            cabinetSyncDto.setSyncUtc(false);
                            cabinetSyncDto.setSyncPin(true);
                            if ("true".equals(enableAckStrategy)) {
                                cabinetSyncDto.setAck_enable(true);
                            } else {
                                cabinetSyncDto.setAck_enable(false);
                            }
                            remoteControllerAndrCabinetDto.setSync(cabinetSyncDto);
                            boliweiCtrlService.remoteControllerAndrCabinet(device, remoteControllerAndrCabinetDto);
                            loggerOrder.error("柜子{}pin 码不足200通知柜子同步pin 码", mac);
                        } catch (Exception exception) {
                            exception.printStackTrace();
                        }
                    }
                }).start();

            }

        }

        String cachePinKey = redisService.getUserOrderPinKey(device.getMac(),orderDto.getOrderNo(), currentUser.getId() + "");
        if(cachePinKey == null){
            cachePinKey = redisService.getUserCabinetPinKey(device.getMac(), currentUser.getId() + "");
        }
        Date time = new Date();
        if (Objects.isNull(cachePinKey)) {
            //获取码，修改该码状态
            CabinetPinKey cabinetPinKey = cabinetPinKeyService.getCabinetPinKeyByMac(mac);
            if (Objects.isNull(cabinetPinKey)) {
                LeaseException.throwSystemException(LeaseExceEnums.NO_CODE);
            }
            cabinetPinKey.setUserId(currentUser.getId());
            cabinetPinKey.setStatus(DevicePinStatus.ALREADYUSED.getCode());
            cabinetPinKey.setUtime(time);//更新pinkey时间
            cabinetPinKeyService.updateById(cabinetPinKey);
            CabinetPinOrder cabinetPinOrder = new CabinetPinOrder();
            cabinetPinOrder.setOrderNo(LeaseUtil.generateOrderNo(TradeOrderType.CONSUME.getCode()));
            cabinetPinOrder.setCtime(time);
            cabinetPinOrder.setUtime(time);//更新pinirder时间
            cabinetPinOrder.setPinId(cabinetPinKey.getId());//增加插入pinkeyID
            cabinetPinOrder.setUserId(currentUser.getId());
            cabinetPinOrder.setCabinetMac(mac);
            cabinetPinOrder.setCabinetName(device.getName());//更新设备站点名称
            cabinetPinOrder.setUserNickname(currentUser.getNickname());//更新用户昵称
            cabinetPinOrder.setPinkey(cabinetPinKey.getPinkey());
            cabinetPinOrder.setPinStatus(cabinetPinKey.getStatus());
            cabinetPinOrder.setBindOrderNo(orderDto.getOrderNo());
            if (DeviceOnlineStatus.ONLINE.getCode().equals(device.getOnlineStatus())) {
                cabinetPinOrder.setIsOnline(true);
            }
            cabinetPinOrderService.insert(cabinetPinOrder);
            String defaultExpired = SysConfigUtils.get(CommonSystemConfig.class).getDefaultPinKeyExpired();
            redisService.cacheUserOrderPinKey(mac,orderDto.getOrderNo(), currentUser.getId() + "", cabinetPinKey.getPinkey() + "", Long.valueOf(defaultExpired));
            loggerOrder.error("用户{}=========新=======拉取到的pin 码=={}===绑定订单{}===", currentUser.getNickname(), cabinetPinKey.getPinkey(),orderDto.getOrderNo());
            return cabinetPinKey.getPinkey();
        } else {
            loggerOrder.error("用户{}=========缓存=======拉取到的pin 码==={}===绑定订单{}===", currentUser.getNickname(), cachePinKey,orderDto.getOrderNo());
            return Integer.valueOf(cachePinKey);
        }


    }

    public OrderBase getOrderBaseByTradeNo(String tradeNo) {
        if (ParamUtil.isNullOrEmpty(tradeNo)) {
            return null;
        }
        return orderBaseDao.findByTradeNo(tradeNo);
    }

    /**
     * 获取设备最近的一个使用中订单
     */
    @Override
    public OrderBase getDeviceLastUsingOrder(String deviceId) {
        if (StringUtils.isBlank(deviceId)) {
            return null;
        }
        return orderBaseDao.findByDeviceIdAndStatus(deviceId, OrderStatus.USING.getCode());
    }

    /**
     * 获取设备最近的一个异常 或 支付完成的 ，使用中的  订单
     */
    @Override
    public OrderBase getDeviceLastErrOrder(Integer userId) {
        if (userId < 1) {
            return null;
        }
        List<Integer> status = new ArrayList<Integer>();
        status.add(OrderStatus.ABNORMAL.getCode());
        status.add(OrderStatus.PAYED.getCode());
        status.add(OrderStatus.USING.getCode());
        return orderBaseDao.findByUserIdAndStatusToErr(userId, status);
    }

    /**
     * 获取设备上指定状态的最新订单
     *
     * @param deviceId
     * @param status
     * @return
     */
    @Override
    public OrderBase getDeviceLastOrderByStatus(String deviceId, Integer status) {
        if (StringUtils.isBlank(deviceId)) {
            return null;
        }
        return orderBaseDao.findByDeviceIdAndStatus(deviceId, status);
    }

    @Override
    public OrderBase getOrderBaseByOrderNo(String orderNo) {
        return selectById(orderNo);
    }


    @Override
    public Page<OrderListDto> getOrderListDtoPage(OrderQueryDto orderQueryDto) {
        Pageable<OrderQueryDto> pageable = new Pageable<>();
        pageable.setCurrent(orderQueryDto.getCurrentPage());
        pageable.setSize(orderQueryDto.getPagesize());
        pageable.setQuery(orderQueryDto);
        return getOrderListDtoPage(pageable);
    }

    @Override
    public Page<OrderListDto> getOrderListDtoPageForBattery(OrderQueryDto orderQueryDto) {
        /*if (StringUtils.isNotBlank(orderQueryDto.getBarCode())) {
            EntityWrapper<DeviceExtBattery> wrapper = new EntityWrapper<>();
            wrapper.like("bar_code", String.format("%%%s%%", orderQueryDto.getBarCode()));
            Page<DeviceExtBattery> batteryPage = new Page<>(0, 100);
            SqlHelper.fillWrapper(batteryPage, wrapper);
            List<DeviceExtBattery> batteries = deviceExtBatteryDao.selectPage(batteryPage, wrapper);
            if (com.gizwits.lease.utils.ObjectUtils.isNullOrEmpty(batteries)) {
                return empty(orderQueryDto.getCurrentPage(), orderQueryDto.getPagesize());
            }
            orderQueryDto.setSnos(batteries.stream().map(DeviceExtBattery::getSno).collect(Collectors.toList()));
        } else if (StringUtils.isNotBlank(orderQueryDto.getLeaseLocation())) {
            orderQueryDto.setSnos(deviceExtBatteryDao.selectBatterySnoByName(orderQueryDto.getLeaseLocation(), 0, 100));
            if (com.gizwits.lease.utils.ObjectUtils.isNullOrEmpty(orderQueryDto.getSnos())) {
                return empty(orderQueryDto.getCurrentPage(), orderQueryDto.getPagesize());
            }
        }
        if (orderQueryDto.getSno() != null && StringUtils.isBlank(orderQueryDto.getSno())) {
            orderQueryDto.setSno(null);
        }*/

        SysUser current = sysUserService.getCurrentUser();
        EntityWrapper<Agent> entityWrapper = new EntityWrapper<Agent>();
        entityWrapper.eq("sys_account_id", current.getId()).eq("is_deleted", 0);
        Agent agent = agentService.selectOne(entityWrapper);
        if (Objects.nonNull(agent)) {
            orderQueryDto.setAgentId(agent.getId());
            //代理商改用地区区分
//            orderQueryDto.setProvince(agent.getProvince());
//            orderQueryDto.setCity(agent.getCity());
            Date ctime = agent.getCtime();
            Date beginTime = orderQueryDto.getBeginTime();
            if (Objects.isNull(beginTime)) {
                orderQueryDto.setBeginTime(ctime);
            } else {
                if (beginTime.before(ctime)) {
                    orderQueryDto.setBeginTime(ctime);
                }
            }
            List<Integer> boliweiUserIDs = new ArrayList<>();
            boliweiUserIDs.add(201145);//boliwei 在sys_user 表的id
            orderQueryDto.setSysUserIds(boliweiUserIDs);
        }
        Page<OrderListDto> page = getOrderListDtoPage(orderQueryDto);

        if (!com.gizwits.lease.utils.ObjectUtils.isNullOrEmpty(page.getRecords())) {
            List<OrderExtCabinet> orderExtCabinets = orderExtCabinetService.selectBatchIds(
                    page.getRecords().stream().map(orderListDto -> orderListDto.getOrderBaseListDto().getOrderNo()).collect(Collectors.toList()));
            Map<String, OrderExtCabinet> orderExtCabinetMap =
                    orderExtCabinets.stream().collect(Collectors.toMap(OrderExtCabinet::getOrderNo, orderExtCabinet -> orderExtCabinet));

            page.getRecords().forEach(item -> {
//                item.setLeaseLocation(item.getDeviceName());
                OrderExtCabinet orderExtCabinet = orderExtCabinetMap.get(item.getOrderBaseListDto().getOrderNo());
                if (!ParamUtil.isNullOrEmptyOrZero(orderExtCabinet)) {
                    DeviceExtBatteryDto batteryDto = deviceExtBatteryDao.detail(orderExtCabinet.getBatterySno());

                    if (batteryDto != null) {
                        item.setBarCode(batteryDto.getBarCode());
                        item.setBatteryMac(batteryDto.getMac());

                    }
                } else {
                    item.setBarCode(item.getOrderBaseListDto().getBarSn());//micheal add
                }
            });

        }
        return page;
    }

    /**
     * 订单导出使用，屏蔽了旧订单电池条码的循环查询，引起数据无法导出
     *
     * @param orderQueryDto
     * @return
     */
    @Override
    public Page<OrderListDto> getOrderListDtoPageForBatteryExport(OrderQueryDto orderQueryDto) {

        SysUser current = sysUserService.getCurrentUser();
        EntityWrapper<Agent> entityWrapper = new EntityWrapper<Agent>();
        entityWrapper.eq("sys_account_id", current.getId()).eq("is_deleted", 0);
        Agent agent = agentService.selectOne(entityWrapper);
        if (Objects.nonNull(agent)) {
            orderQueryDto.setAgentId(agent.getId());
            List<Integer> boliweiUserIDs = new ArrayList<>();
            boliweiUserIDs.add(201145);//boliwei 在sys_user 表的id
            orderQueryDto.setSysUserIds(boliweiUserIDs);

        }
        Page<OrderListDto> page = getOrderListDtoPage(orderQueryDto);

        return page;
    }

    /**
     * micheal add for app
     *
     * @param orderQueryDto
     * @return
     */
    @Override
    public Page<OrderListDto> getAppOrderListDtoPage(OrderQueryDto orderQueryDto) {
        Pageable<OrderQueryDto> pageable = new Pageable<>();
        pageable.setCurrent(orderQueryDto.getCurrentPage());
        pageable.setSize(orderQueryDto.getPagesize());
        pageable.setQuery(orderQueryDto);

        Page<OrderBase> page = new Page<>();
        BeanUtils.copyProperties(pageable, page);
        EntityWrapper<OrderBase> entityWrapper = new EntityWrapper<>();
        User user = userService.getCurrentUser();
        Integer userId = user.getId();
        Integer[] orderStatuss = {OrderStatus.USING.getCode(), OrderStatus.FINISH.getCode(), OrderStatus.REFUNDED.getCode()};
        entityWrapper.eq("user_id", userId);
        entityWrapper.in("order_status", orderStatuss);

        Page<OrderBase> orderBasePage = selectPage(page, QueryResolverUtils.parse(pageable.getQuery(), entityWrapper));


        //Page<OrderListDto> paget = orderBaseService.getOrderListDtoPage(orderQueryDto);


        Page<OrderListDto> result = new Page<>();
        BeanUtils.copyProperties(orderBasePage, result);

        List<OrderBase> mOrders = orderBasePage.getRecords();
        List<OrderListDto> mlist = new ArrayList<>();
        for (OrderBase orderBase : mOrders) {
            OrderListDto orderListDto = new OrderListDto();
            String status = OrderStatus.getOrderStatus(orderBase.getOrderStatus()).getMsg();
            orderListDto.setOrderStatus(status);
            orderListDto.setBatteryMac(orderBase.getMac());
            Integer payTypeCode = orderBase.getPayType();
            String paytype = PayType.getPayType(payTypeCode).getName();
            orderListDto.setPayTypeDesc(paytype);
            Device device = deviceService.selectById(orderBase.getSno());
            if (device != null) {
                orderListDto.setDeviceName(device.getName());
            }
            mlist.add(orderListDto);

        }
        result.setRecords(mlist);
        return result;
    }


    private Page<OrderListDto> empty(int current, int size) {
        Page<OrderListDto> page = new Page();
        page.setCurrent(current);
        page.setSize(size);
        page.setTotal(0);
        page.setRecords(null);
        return page;
    }

    public Page<OrderListDto> getOrderListDtoPage(Pageable<OrderQueryDto> pageable) {
        OrderQueryDto query = pageable.getQuery();
        if (pageable.getCurrent() < 1) {
            pageable.setCurrent(1);
        }
        query.setBegin((pageable.getCurrent() - 1) * pageable.getSize());
        query.setEnd(pageable.getCurrent() * pageable.getSize());
        query.setPagesize(pageable.getSize());
        List<OrderBaseListDto> orderBaseListDtos = orderBaseDao.listPage(query);
        List<OrderListDto> orderListDtos = new ArrayList<>();

        for (OrderBaseListDto o : orderBaseListDtos) {
            OrderListDto orderListDto = new OrderListDto();

            orderListDto.setDeviceName(o.getDeviceName());
            String status = OrderStatus.getMsg(o.getStatus());
            orderListDto.setOrderStatus(status);
            OrderType orderType = OrderType.get(o.getOrderType());
            if (Objects.nonNull(orderType)) {
                orderListDto.setOrderTypeName(orderType.getDesc());
            }
            //loggerOrder.info("订单类型：{}",orderListDto.getOrderTypeName());
            orderListDto.setPayTypeDesc(PayType.getName(Integer.parseInt(o.getPayType())));
            if (o.getAbnormalReason() != null) {
                if (Objects.nonNull(o.getRemark())) {
                    orderListDto.setAbnormalReasonDesc(o.getRemark());
                } else {
                    orderListDto.setAbnormalReasonDesc(OrderAbnormalReason.get(o.getAbnormalReason()).getDescription());
                }

            }
            orderListDto.setBarCode(o.getBarSn());
            if (Objects.isNull(o.getPayTime())) {//micheal add
                o.setPayTime(o.getRentalTime());
            }
            //如果订单不是使用中或创建状态，且没有归还时间，设置订单时长为null
//            if((!OrderStatus.USING.getCode().equals(o.getStatus())&& Objects.isNull(o.getReturnTime())) || !OrderStatus.USING.getCode().equals(o.getStatus()) && !OrderStatus.INIT.getCode().equals(o.getStatus())) {
//                o.setRentalDuration(null);
//            }
            orderListDto.setOrderBaseListDto(o);
            orderListDto.setReturnCabinetName(o.getReturnCabinetName());
            orderListDto.setLeaseLocation(o.getRentalCabinetName());
            orderListDtos.add(orderListDto);
        }
        Page<OrderListDto> page = new Page<>();
        page.setSize(pageable.getSize());
        page.setCurrent(pageable.getCurrent());
        page.setRecords(orderListDtos);
        page.setTotal(orderBaseDao.findTotalSize(query));
        return page;
    }

    @Override
    public PageOrderAppList<OrderListDto> getOrderAppListDtoPage(OrderQueryDto orderQueryDto) {
        Integer currentPage = orderQueryDto.getCurrentPage();
        Integer pageSize = orderQueryDto.getPagesize();
        Integer begin = (currentPage - 1) * pageSize;
        Integer end = currentPage * pageSize;
        orderQueryDto.setBegin(begin);
        orderQueryDto.setEnd(end);

       /* SysUser sysUser = sysUserService.getCurrentUser();
        orderQueryDto.setOperatorAccountId(sysUser.getId());*/
        User user = userService.getCurrentUser();
        orderQueryDto.setUserId(user.getId());
        // Integer[] orderStatuss = {OrderStatus.USING.getCode(), OrderStatus.FINISH.getCode(), OrderStatus.REFUNDED.getCode()};


        List<OrderBaseListDto> orderBaseListDtos = orderBaseDao.appListPage(orderQueryDto);
        List<OrderListDto> orderListDtos = new ArrayList<>();

        for (OrderBaseListDto o : orderBaseListDtos) {
            OrderListDto orderListDto = new OrderListDto();
            orderListDto.setOrderBaseListDto(o);
            String status = OrderStatus.getOrderStatus(o.getStatus()).getMsg();
            orderListDto.setOrderStatus(status);
            String sno = o.getSno();
            if (!StringUtils.isEmpty(sno)) {
                Device device = deviceService.getDeviceInfoBySno(sno);
                if (!ParamUtil.isNullOrEmptyOrZero(device)) {
                    orderListDto.setDeviceName(device.getName());
                }
            }
            orderListDto.setPayTypeDesc(o.getPayType());
            //只需要列出下单的时候的收费情况
            OrderExtByQuantity orderExtByQuantity = orderExtByQuantityService.selectById(o.getOrderNo());
            if (orderExtByQuantity != null) {
                orderListDto.setDays(orderExtByQuantity.getQuantity() + "");
                orderListDto.setService_mode_unit(orderExtByQuantity.getUnit());
                orderListDto.setServiceModeType(orderExtByQuantity.getServiceType());
            }
            orderListDtos.add(orderListDto);
        }
        PageOrderAppList<OrderListDto> page = new PageOrderAppList<>();
        page.setSize(orderQueryDto.getPagesize());
        page.setCurrent(orderQueryDto.getCurrentPage());
        page.setRecords(orderListDtos);
        page.setTotal(orderBaseDao.findAppListTotalSize(orderQueryDto));

        Double totalPay = orderBaseDao.appListPaySum(orderQueryDto);
        page.setTotalPay(totalPay);
        return page;
    }

    @Override
    public OrderDetailDto orderDetail(OrderBase orderBase) {
        OrderDetailDto orderDetailDto = createOrderDetailDto(orderBase);
        Device device = deviceDao.selectById(orderBase.getSno());

        orderDetailDto.setLeaseLocation(device.getName());
        orderDetailDto.setDeviceLaunchArea(orderBase.getLaunchAreaName() == null ? device.getLaunchAreaName() : orderBase.getLaunchAreaName());
        //set系统用户id和订单sno
        orderDetailDto.setSno(orderBase.getSno());
        orderDetailDto.setId(orderBase.getUserId());
        orderDetailDto.setServiceMode(orderBase.getServiceModeName());
        Date ctime = orderBase.getCtime();
        if (Objects.equals(orderBase.getOrderStatus(), OrderStatus.FINISH.getCode())) {

            Date utime = orderBase.getUtime();
            Long time = utime.getTime() - ctime.getTime();
            orderDetailDto.setDeviceUseTime(time);
        }

        if (Objects.equals(orderBase.getOrderStatus(), OrderStatus.USING.getCode())) {
            Date utime = new Date();
            Long time = utime.getTime() - ctime.getTime();
            orderDetailDto.setDeviceUseTime(time);
        }

        return orderDetailDto;
    }


    private OrderDetailDto createOrderDetailDto(OrderBase orderBase) {
        String orderNo = orderBase.getOrderNo();
        OrderDetailDto orderDetailDto = new OrderDetailDto();
        orderDetailDto.setDeviceMac(orderBase.getMac());
        orderDetailDto.setOrderNo(orderNo);
        orderDetailDto.setStatus(orderBase.getOrderStatus());
        String status = OrderStatus.getOrderStatus(orderBase.getOrderStatus()).getMsg();
        orderDetailDto.setOrderStatus(status);
        orderDetailDto.setOrderTime(orderBase.getCtime());
        orderDetailDto.setPay(orderBase.getAmount());

        orderDetailDto.setCardDiscount(orderBase.getCardDiscount());

        orderDetailDto.setPayTime(orderBase.getPayTime());
        Integer payTypeCode = orderBase.getPayType();
        orderDetailDto.setPayTypeCode(payTypeCode);
        String payType = PayType.getPayType(payTypeCode).getName();
        orderDetailDto.setPayType(payType);
        if (orderBase.getAbnormalReason() != null) {
            if (Objects.isNull(OrderAbnormalReason.get(orderBase.getAbnormalReason()))) {
                BoliweiCtrlStateType byType = BoliweiCtrlStateType.getByType(orderBase.getAbnormalReason() + "");
                if (Objects.nonNull(byType)) {
                    orderDetailDto.setAbnormalReasonDesc(byType.getMsg());
                }
            } else {
                orderDetailDto.setAbnormalReasonDesc(OrderAbnormalReason.get(orderBase.getAbnormalReason()).getDescription());
            }

        }
        orderDetailDto.setUserName(orderBase.getUserName());

        //归还时间 归还地点
        OrderExtCabinet orderExtCabinet = orderExtCabinetService.selectById(orderNo);
        if (!ParamUtil.isNullOrEmptyOrZero(orderExtCabinet)) {
            orderDetailDto.setReturnTime(orderExtCabinet.getReturnTime());
            orderDetailDto.setRentalTime(orderExtCabinet.getRentalTime());
            Device returnDevice = deviceService.getDeviceInfoBySno(orderExtCabinet.getReturnCabinetSno());
            if (!ParamUtil.isNullOrEmptyOrZero(returnDevice)) {
                orderDetailDto.setReturnPlace(returnDevice.getName());
            }
            DeviceExtBatteryDto batteryDto = deviceExtBatteryDao.detail(orderExtCabinet.getBatterySno());
            if (batteryDto != null) {
                orderDetailDto.setBarCode(batteryDto.getBarCode());
            }
        } else {//micheal add新订单流程
            orderDetailDto.setRentalTime(orderBase.getRentalTime());
            orderDetailDto.setReturnTime(orderBase.getReturnTime());
            orderDetailDto.setReturnPlace(orderBase.getReturnCabinetName());
            orderDetailDto.setBarCode(orderBase.getBatterySn());
        }

        List<OrderCommandDto> orderCommandDtos = getOrderCommand(orderNo);
        orderDetailDto.setOrderCommandDtos(orderCommandDtos);
        return orderDetailDto;
    }

    public OrderAppDetailDto orderAppDetail(OrderBase orderBase) {
        OrderAppDetailDto orderDetailDto = new OrderAppDetailDto();
        orderDetailDto.setDeviceMac(orderBase.getMac());
        orderDetailDto.setOrderNo(orderBase.getOrderNo());
        orderDetailDto.setStatus(orderBase.getOrderStatus());
        String status = OrderStatus.getOrderStatus(orderBase.getOrderStatus()).getMsg();
        orderDetailDto.setOrderStatus(status);
        orderDetailDto.setOrderTime(orderBase.getCtime());
        orderDetailDto.setPay(orderBase.getAmount());
        orderDetailDto.setPayTime(orderBase.getPayTime());
        Integer payTypeCode = orderBase.getPayType();
        orderDetailDto.setPayTypeCode(payTypeCode);
        String payType = PayType.getPayType(payTypeCode).getName();
        orderDetailDto.setPayType(payType);
        orderDetailDto.setUserName(orderBase.getUserName());
        Device device = deviceService.selectById(orderBase.getSno());
        orderDetailDto.setDeviceLaunchArea(orderBase.getLaunchAreaName() == null ? device.getLaunchAreaName() : orderBase.getLaunchAreaName());
        orderDetailDto.setDeviceName(device.getName());
        //只需要列出下单的时候的收费情况
        OrderExtByQuantity orderExtByQuantity = orderExtByQuantityService.selectById(orderBase.getOrderNo());
        if (!ParamUtil.isNullOrEmptyOrZero(orderExtByQuantity)) {
            String serviceType = orderExtByQuantity.getPrice() + "元" + orderExtByQuantity.getQuantity() + orderExtByQuantity.getUnit();
            orderDetailDto.setServicetype(serviceType);
        }
        orderDetailDto.setServiceMode(orderBase.getServiceModeName());
        return orderDetailDto;
    }

    /**
     * 查找待分润的的订单
     */
    public List<OrderBase> getReadyForShareBenefit(String sno, Date lastExecuteTime) {
        return orderBaseDao.listReadyForShareBenefitOrder(lastExecuteTime, sno);
    }

    private OrderBase createOrderForWeiXin(ProductServiceDetail productServiceDetail, ProductServiceMode serviceMode, User user, Device device, SysUserExt sysUserExt) {
        //查询该用户是否有未完成支付的订单
//        List<OrderBase> unfinishOrderList = orderBaseDao.findByUserIdAndStatus(user.getId(), OrderStatus.USING.getCode());
//        if (unfinishOrderList != null && unfinishOrderList.size() > 0) {
//            loggerOrder.warn("====>>>用户[" + user.getOpenid() + "]存在未完成订单,不能下单");
//            LeaseException.throwSystemException(LeaseExceEnums.HAS_UNFINISH_ORDER);
//        }

        //查询该设备的收费模式详情
      /*  List<ProductServiceDetail> serviceDetailList = productServiceDetailService.getProductServiceDetailByServiceModelId(serviceMode.getId());
        if (ParamUtil.isNullOrEmptyOrZero(serviceDetailList)) {
            LeaseException.throwSystemException(LeaseExceEnums.SERVICE_MODE_CONFIG_ERROR);
        }
        //判断收费模式详情的serviceModeId与设备的seviceId是否一致
        if (!productServiceDetail.getServiceModeId().equals(device.getServiceId())) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_SERVICE_MODEL_DETAIL_NOT_EXIST);
        }*/

        return createOrderBase(productServiceDetail, serviceMode, user, device, sysUserExt.getSysUserId());
    }

    /**
     * 根据收费模式，用户，设备，订单归属人创建订单
     *
     * @param productServiceDetail 收费模式
     * @param serviceMode
     * @param user                 用户
     * @param device               设备
     * @param sysUserId            订单归属人
     * @return
     */
    private OrderBase createOrderBase(ProductServiceDetail productServiceDetail, ProductServiceMode serviceMode, User user, Device device, Integer sysUserId) {
        OrderBase orderBase = new OrderBase();
        orderBase.setOrderNo(LeaseUtil.generateOrderNo(TradeOrderType.CONSUME.getCode()));
        orderBase.setCtime(new Date());
        orderBase.setSno(device.getSno());
        orderBase.setMac(device.getMac());
        //将收费模式详情的价格填上去
        BigDecimal price = new BigDecimal(productServiceDetail.getPrice()).setScale(2, BigDecimal.ROUND_HALF_UP);
        orderBase.setAmount(price.doubleValue());
        orderBase.setOriginalPrice(price);
        //将订单状态设置为创建状态
        orderBase.setOrderStatus(OrderStatus.INIT.getCode());
        orderBase.setServiceModeId(serviceMode.getId());
        orderBase.setServiceModeDetailId(productServiceDetail.getId());
        orderBase.setServiceModeName(serviceMode.getName());
        orderBase.setLaunchAreaId(device.getLaunchAreaId());
        orderBase.setLaunchAreaName(device.getLaunchAreaName());
        orderBase.setUserId(user.getId());
        orderBase.setUserName(user.getNickname());

        if (device.getOwnerId() != null) {
            orderBase.setSysUserId(device.getOwnerId());
        } else {
            orderBase.setSysUserId(device.getSysUserId());
        }

        orderBase.setCommand(productServiceDetail.getCommand());
        insert(orderBase);
        orderStatusFlowService.saveOne(orderBase, OrderStatus.INIT.getCode(), user.getId() + "");

        //TODO 需要根据serviceMode来判断是按量,按时......收费,这样直接写肯定是有问题的
        OrderExtByQuantity orderExtByQuantity = new OrderExtByQuantity();
        orderExtByQuantity.setOrderNo(orderBase.getOrderNo());
        orderExtByQuantity.setCtime(new Date());
        orderExtByQuantity.setQuantity(productServiceDetail.getNum());
        orderExtByQuantity.setPrice(orderBase.getAmount());
        orderExtByQuantity.setUnit(productServiceDetail.getUnit());
        orderExtByQuantity.setServiceType(productServiceDetail.getServiceType());
        orderExtByQuantityService.insert(orderExtByQuantity);

        event.publish(orderBase, EventDeviceStatusTypeEnum.USER_OPERATION, "创建订单");
        return orderBase;
    }

    @Override
    public void updateOrderStatusAndHandle(OrderBase orderBase, Integer status) {
        //修改的标志
        Boolean flag = false;
        //判断订单状态是否存在
        if (Objects.isNull(orderBase.getOrderStatus()) || Objects.isNull(status)) {
            loggerOrder.error("要修改订单状态{}有误:{}", orderBase.getOrderStatus(), LeaseExceEnums.ORDER_STATUS_ERROR.getMessage());
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_STATUS_ERROR);
        }

        Date utime = new Date();
        //获取订单流程map
        OrderStatusMap map = new OrderStatusMap();
        //根据现有的订单状态获取要转换的订单状态
        List<Integer> statusList = map.get(orderBase.getOrderStatus());
        if (statusList != null && statusList.size() > 0) {
            for (Integer s : statusList) {
                if (s.equals(status)) {
                    //记录订单状态流向
                    loggerOrder.info("订单:" + orderBase.getOrderNo() + "从" + OrderStatus.getOrderStatus(orderBase.getOrderStatus()) + "修改成" + OrderStatus.getOrderStatus(status));
                    orderStatusFlowService.saveOne(orderBase, status, orderBase.getUserId() + "");
                    orderBase.setOrderStatus(status);
                    orderBase.setUtime(utime);
                    updateById(orderBase);
                    event.publish(orderBase, EventDeviceStatusTypeEnum.USER_OPERATION, "修改订单状态");
                    flag = true;
                    break;
                }
            }
        }
        loggerOrder.warn("修改订单状态:{}", flag);
        //修改不成功
        if (!flag) {
            loggerOrder.error("订单状态修改失败:" + orderBase.getOrderNo() + "不能从" + OrderStatus.getOrderStatus(orderBase.getOrderStatus()) + "修改成" + OrderStatus.getOrderStatus(status));
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_CHANGE_STATUS_FAIL);
        }
        //修改成功后做相应的操作
        handleDueToOrderStatus(orderBase, utime);
    }

    @Override
    public void updateOrderStatusAndHandle(String orderNo, Integer status) {
        if (StringUtils.isEmpty(orderNo)) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
        }
        OrderBase orderBase = selectById(orderNo);
        //如果更新不成功
        updateOrderStatusAndHandle(orderBase, status);
    }


    public Page<WXOrderListDto> getWXOrderListPage(Pageable<WXOrderQueryDto> pageable) {
        Page<OrderBase> page = new Page<>();
        BeanUtils.copyProperties(pageable, page);
        EntityWrapper<OrderBase> entityWrapper = new EntityWrapper<>();

        // String openId = pageable.getQuery().getOpenId();
        User user = userService.getCurrentUser();
        // if (user == null) {
        //     loggerOrder.info("查询订单列表时,openId="+openId);
        //     LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
        // }
        Integer userId = user.getId();
        entityWrapper.eq("user_id", userId).eq("is_deleted", 0);
        if (pageable.getQuery().getCardNum() != null) {
            entityWrapper.eq("pay_card_num", pageable.getQuery().getCardNum());
        }
        if (pageable.getQuery().getStartTime() != null) {
            entityWrapper.ge("ctime", pageable.getQuery().getStartTime());
        }
        if (pageable.getQuery().getEndTime() != null) {
            entityWrapper.le("ctime", pageable.getQuery().getEndTime());
        }
        Integer[] orderStatuss = {OrderStatus.USING.getCode(), OrderStatus.FINISH.getCode(), OrderStatus.LOSE.getCode(), OrderStatus.FINISHBYSYSUSER.getCode(), OrderStatus.LOSE_REMAND.getCode()};
        entityWrapper.in("order_status", orderStatuss);
        Page<OrderBase> basePage = selectPage(page, QueryResolverUtils.parse(pageable.getQuery(), entityWrapper));
        List<OrderBase> orderBases = basePage.getRecords();
        List<WXOrderListDto> wxOrderListDtos = new ArrayList<>();
        Page<WXOrderListDto> result = new Page<>();
        for (OrderBase orderBase : orderBases) {
            WXOrderListDto wxOrderListDto = getWxOrderListDto(orderBase);
            wxOrderListDtos.add(wxOrderListDto);
        }
        BeanUtils.copyProperties(basePage, result);
        result.setRecords(wxOrderListDtos);
        return result;
    }

    public WXOrderListDto getWxOrderListDto(OrderBase orderBase) {
        WXOrderListDto wxOrderListDto = new WXOrderListDto();
        wxOrderListDto.setCtime(orderBase.getCtime());
        String orderNo = orderBase.getOrderNo();
        wxOrderListDto.setOrderNo(orderNo);
        wxOrderListDto.setDeviceSno(orderBase.getSno());
        wxOrderListDto.setServiceModeName(orderBase.getServiceModeName());
        wxOrderListDto.setStatusCode(orderBase.getOrderStatus());
        String status = OrderStatus.getOrderStatus(orderBase.getOrderStatus()).getMsg();
        wxOrderListDto.setStatusCode(orderBase.getOrderStatus());
        wxOrderListDto.setStatus(status);
        Integer payTypeCode = orderBase.getPayType();
        String paytype = PayType.getPayType(payTypeCode).getName();
        wxOrderListDto.setPayType(paytype);
        wxOrderListDto.setPayMoney(orderBase.getAmount());
        OrderExtByTime orderExtByTime = orderExtByTimeService.selectById(orderNo);
        if (!ParamUtil.isNullOrEmptyOrZero(orderExtByTime)) {
            wxOrderListDto.setShouldPayMoney(orderExtByTime.getPrice());
        }
        Device device = deviceService.selectById(orderBase.getSno());
        if (!ParamUtil.isNullOrEmptyOrZero(device)) {
            wxOrderListDto.setDeviceArea(orderBase.getLaunchAreaName() == null ? device.getLaunchAreaName() : orderBase.getLaunchAreaName());
            wxOrderListDto.setDeviceName(device.getName());
        }

        //只需要列出下单的时候的收费情况
        OrderExtByQuantity orderExtByQuantity = orderExtByQuantityService.selectById(orderBase.getOrderNo());
        // ProductServiceMode serviceMode = productServiceModeService.selectById(orderBase.getServiceModeId());
        // if(Objects.nonNull(serviceMode)){
        //     List<ProductServiceDetail> list = productServiceDetailService.selectList(new EntityWrapper<ProductServiceDetail>().eq("service_mode_id", serviceMode.getId()).orderBy("num"));
        //     if(CollectionUtils.isNotEmpty(list)){
        if (Objects.nonNull(orderExtByQuantity)) {
            List<ProductServiceDetailVo> resList = new ArrayList<>();
            // for (int i = 0; i < list.size(); ++i) {
            ProductServiceDetailVo productServiceDetailVo = new ProductServiceDetailVo();
            productServiceDetailVo.setNum(orderExtByQuantity.getQuantity());
            productServiceDetailVo.setPrice(orderExtByQuantity.getPrice());
            productServiceDetailVo.setUnit(orderExtByQuantity.getUnit());
            productServiceDetailVo.setServiceType(orderExtByQuantity.getServiceType());
            resList.add(productServiceDetailVo);
            wxOrderListDto.setPrice(productServiceDetailVo.getPrice());
            // }
            AppProductServiceDetailVo appServiceModeDetailDto = new AppProductServiceDetailVo();
            appServiceModeDetailDto.setList(resList);
            appServiceModeDetailDto.setUnit(orderExtByQuantity.getUnit());
            wxOrderListDto.setAppProductServiceDetailVo(appServiceModeDetailDto);
        }


        // }
        // wxOrderListDto.setWorkingMode(serviceMode.getWorkingMode());
        // }

        if (Objects.isNull(orderBase.getPayTime())) {//micehal add newOrder
            wxOrderListDto.setPayTime(orderBase.getCtime());
        } else {
            wxOrderListDto.setPayTime(orderBase.getPayTime());
        }


        //获取收费模式名称
        if (!ParamUtil.isNullOrEmptyOrZero(orderExtByQuantity)) {
            wxOrderListDto.setDuration(orderExtByQuantity.getQuantity() + orderExtByQuantity.getUnit());
        }

        ProductServiceDetail productServiceDetail = productServiceDetailService.selectById(orderBase.getServiceModeDetailId());
        if (productServiceDetail != null) {
            wxOrderListDto.setPrice(productServiceDetail.getPrice());
        }
        //归还时间 归还地点
        OrderExtCabinet orderExtCabinet = orderExtCabinetService.selectById(orderBase.getOrderNo());
        if (!ParamUtil.isNullOrEmptyOrZero(orderExtCabinet)) {
            wxOrderListDto.setReTurnTime(orderExtCabinet.getReturnTime());
            wxOrderListDto.setRentalTime(orderExtCabinet.getRentalTime());
            wxOrderListDto.setBatterySno(orderExtCabinet.getBatterySno());
            DeviceExtBatteryDto batteryDto = deviceExtBatteryDao.detail(orderExtCabinet.getBatterySno());
            if (batteryDto != null) {
                wxOrderListDto.setBatteryMac(batteryDto.getMac());
                wxOrderListDto.setBarCode(batteryDto.getBarCode());
                wxOrderListDto.setBatteryOnlineStatus(batteryDto.getOnlineStatus());
            }
            Device returnCabinet = deviceService.getDeviceInfoBySno(orderExtCabinet.getReturnCabinetSno());
            if (!ParamUtil.isNullOrEmptyOrZero(returnCabinet) && !ParamUtil.isNullOrEmptyOrZero(returnCabinet.getLaunchAreaId())) {
                wxOrderListDto.setReturnPlace(returnCabinet.getName());
            }
        } else {//新的订单流程中不会往OrderExtCabinet表里面插入数据，所以订单历史的记录从order_base 表获取
            wxOrderListDto.setRentalTime(orderBase.getRentalTime());
            wxOrderListDto.setBarCode(orderBase.getBatterySn());
            wxOrderListDto.setReTurnTime(orderBase.getReturnTime());
            wxOrderListDto.setReturnPlace(orderBase.getReturnCabinetName());
            wxOrderListDto.setDeviceName(orderBase.getRentalCabinetName());

            DeviceExtBattery deviceExtBattery = deviceExtBatteryService.getDeviceExtBatteryByBarCode(orderBase.getBatterySn());
            if (Objects.nonNull(deviceExtBattery)) {
                Device batteryDevice = deviceService.getDeviceInfoBySno(deviceExtBattery.getSno());
                if (Objects.nonNull(batteryDevice)) {
                    wxOrderListDto.setBatteryMac(batteryDevice.getMac());
                }
            }

        }
        return wxOrderListDto;
    }

    @Override
    public WXOrderListDto getWxPayingOrder(String deviceSno) {
        if (StringUtils.isBlank(deviceSno)) {
            return null;
        }
        OrderBase orderBase = orderBaseDao.findByDeviceIdAndStatus(deviceSno, OrderStatus.PAYING.getCode());
        WXOrderListDto wxOrderListDto = getWxOrderListDto(orderBase);
        return wxOrderListDto;
    }

    @Override
    public void deleteUserShowOrder(List<String> orderNos) {
        List<OrderBase> orderBases = selectBatchIds(orderNos);
        for (OrderBase orderBase : orderBases) {
            orderBase.setIsDeleted(1);
            updateById(orderBase);
        }
    }

    /**
     * 检查设备和订单,是否满足下单和支付的条件
     *
     * @param sno
     * @return
     */
    @Override
    public Map<String, Object> checkBeforeOrder(String sno, Integer userBrowserAgentType) {
        /**
         * 1、检查设备是否存在
         * 2、检查设备是否投入运营,并获取投入运营的微信配置
         * 3、查看该设备对应的收费模式是否为免费
         * 4、检查设备是否空闲可用
         * 5、检查用户是否存在
         * 6、检查用户是否存在未完成的订单
         */
        Map<String, Object> result = new HashedMap();
        Device device = deviceService.getDeviceInfoBySno(sno);
        if (device == null) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }

      /*  //查询该设备对应的收费模式
        ProductServiceMode serviceMode = productServiceModeService.selectById(device.getServiceId()) ;

        if (Objects.isNull(serviceMode) || ParamUtil.isNullOrEmptyOrZero(serviceMode.getUnit())) {//免费模式
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_SERVICE_MODEL_FREE);
        }*/

        SysUserExt sysUserExt = deviceService.getWxConfigByDeviceId(sno);

        if (sysUserExt == null) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_NOT_IN_OPERATOR);
        }

        if (device.getLock()) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_LOCKED);
        }

        User user = userService.getCurrentUser();
        if (user.getStatus().equals(UserStatus.BLACK.getCode())) {
            LeaseException.throwSystemException(LeaseExceEnums.USER_IN_BLACK);
        }

        boolean canRenew = false;
        if (!DeviceStatus.FREE.getCode().equals(device.getWorkStatus())) {
            // 获取设备当前订单
            OrderBase orderBase = getDeviceLastUsingOrder(device.getSno());
            // 如果是本人正在用，允许续费，否则报错设备非空闲
            if (orderBase != null && orderBase.getUserId().equals(user.getId())) {
                canRenew = true;
                result.put("lastOrderNo", orderBase.getOrderNo());
            } else {
                LeaseException.throwSystemException(LeaseExceEnums.DEVICE_NOT_FREE);
            }
        }

        // 博力威
        Product product = productService.selectById(device.getProductId());
        if (product.getGizwitsProductKey().equals(SpecialProduct.BOLIWEI_CABINET_PK)) {
            // 检查城市  检查对应城市押金
            UserWallet depositWallet = userWalletService.selectUserWallet(user.getId(), WalletEnum.DEPOSIT.getCode(), device.getProvince(), device.getCity());
            if (depositWallet == null || depositWallet.getMoney() <= 0d) {
                //TODO 企业免押用户 2018-9-3 14:24:05 fzr
                CompanyUser companyUser = companyUserService.getCompanyUser(user.getId());
                if (companyUser != null) {
                    loggerOrder.warn("订单下单，查找到{}企业押金用户：{}，内测有效期到{}", companyUser.getCompanyName(), user.getNickname(), companyUser.getTimePackageValidTime());
                    if (!device.getProvince().startsWith(AreaUtil.cutSuffix(companyUser.getProvince())) || !device.getCity().startsWith(AreaUtil.cutSuffix(companyUser.getCity()))) {
                        LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_DEPOSIT, device.getCity());
                    }
                } else {
                    LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_DEPOSIT, device.getCity());
                }
            }
            TimePackageOrder validOrderByArea = timePackageOrderService.getValidOrder(user.getId(), device.getProvince(), device.getCity());
            if (validOrderByArea == null) {
                LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_PACKAGE, device.getCity());
            }
            loggerOrder.info("用户{}包月有效期至{}", user.getId(), validOrderByArea.getValidTime());
            // 检查是否有可租电池
            deviceExtCabinetService.checkAvail(device.getMac(), BoliweiCtrlAParam.CTRL_TYPE_BORROW);
        }

        // 检查是否需要支付初装费
        InstallFeeOrder installFeeOrder = installFeeOrderService.getOrderByUserIdAndSno(user.getId(), device.getSno(),
                OrderStatus.PAYED);
        if (installFeeOrder == null) {
            InstallFeeRule installFeeRule = installFeeRuleService.getRuleByDevice(device);
            if (installFeeRule != null) {
                LeaseException.throwSystemException(LeaseExceEnums.INSTALL_FEE_NEED);
            }
        }

        result.put("device", device);
        result.put("sysUserExt", sysUserExt);
        result.put("user", user);
        result.put("canRenew", canRenew);
        return result;
    }

    private boolean hasUsingOrderOnProduct(Integer userId, Integer productId) {
        if (Objects.isNull(userId) || Objects.isNull(productId)) {
            loggerOrder.error("=====执行方法hasUsingOrderOnProduct的两个参数userId:{},productId:{}有异常====", userId, productId);
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
            return true;
        }
        if (orderBaseDao.countUsingOrderByUserIdAndProductId(userId, productId) > 0) {
            loggerOrder.info("=====用户{},在产品{}已有在使用中的订单,不能重复下单======", userId, productId);
            return true;
        }

        return false;
    }

    //TODO 用户扫柜子二维码，进行下单 借/换 电
    @Override
    @Transactional
    public AppOrderVo createOrder(PayOrderDto payOrderDto, Integer userBrowserAgentType) {
        Map<String, Object> map = checkBeforeOrder(payOrderDto.getSno(), userBrowserAgentType);
        if (map == null) {
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        User user = (User) map.get("user");
        Device device = (Device) map.get("device");
        SysUserExt sysUserExt = (SysUserExt) map.get("sysUserExt");
        Boolean canRenew = (Boolean) map.get("canRenew");
       /* //判断用户是否有使用中订单
        if (hasUsingOrderOnProduct(user.getId(),device.getProductId())) {
            OrderBase orderBase = orderBaseDao.findUsingOrderByUserIdAndProductId(user.getId(),device.getProductId());
            AppOrderVo appOrderVo = new AppOrderVo();
            appOrderVo.setPayMoney(new BigDecimal(orderBase.getAmount()).setScale(2, BigDecimal.ROUND_HALF_UP));
            appOrderVo.setOrderNo(orderBase.getOrderNo());
            appOrderVo.setCtime(orderBase.getCtime());
            appOrderVo.setStatusCode(orderBase.getOrderStatus());
            appOrderVo.setStatus(OrderStatus.getMsg(orderBase.getOrderStatus()));
            return appOrderVo;
        }*/
        //查询该设备对应的收费模式
        ProductServiceMode serviceMode = productServiceModeService.selectById(payOrderDto.getServiceModeId());
        if (Objects.isNull(serviceMode) || ParamUtil.isNullOrEmptyOrZero(serviceMode.getUnit())) {//免费模式
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_SERVICE_MODEL_FREE);
        }

        Double lastRest = 0.0;
        Double lastUsed = 0.0;

        ProductServiceDetail productServiceDetail = null;
        //获取时长
        Double duration = null;
        //选择数据设定好的收费模式
        if (!ParamUtil.isNullOrZero(payOrderDto.getProductServiceDetailId())) {
            productServiceDetail = productServiceDetailService.selectById(payOrderDto.getProductServiceDetailId());
            if (Objects.isNull(productServiceDetail)) {
                LeaseException.throwSystemException(LeaseExceEnums.DEVICE_SERVICE_MODEL_DETAIL_NOT_EXIST);
            }
            Double num = productServiceDetail.getNum();
            if (canRenew) {
                // 续费，获取现有的值，累加上去
                ProductCommandConfig commandConfig = productCommandConfigService.selectById(serviceMode.getServiceTypeId());
                lastRest = getRefDataPointValue(commandConfig, device).doubleValue();
                Double countNum = num + lastRest;
                String command = productCommandConfigService.getCommandByConfig(commandConfig, countNum);
                productServiceDetail.setCommand(command);
            }
            duration = num;
        } else if (!ParamUtil.isNullOrZero(payOrderDto.getQuantity())) {//选择自定义数量
            ProductCommandConfig commandConfig = productCommandConfigService.selectById(serviceMode.getServiceTypeId());
            Double price = serviceMode.getUnitPrice();
            productServiceDetail = new ProductServiceDetail();
            productServiceDetail.setServiceModeId(device.getServiceId());
            Double num = payOrderDto.getQuantity();
            String command = "";
            if (canRenew) {
                // 续费，获取现有的值，累加上去
                lastRest = getRefDataPointValue(commandConfig, device).doubleValue();
                Double countNum = num + lastRest;
                command = productCommandConfigService.getCommandByConfig(commandConfig, countNum);
            } else {
                command = productCommandConfigService.getCommandByConfig(commandConfig, num);
            }
            //增加冷热水的控制指令
            if (!ParamUtil.isNullOrEmptyOrZero(payOrderDto.getName()) &&
                    (!ParamUtil.isNullOrEmptyOrZero(payOrderDto.getValue()))) {
                JSONObject jsonObject = JSON.parseObject(command);
                jsonObject.put(payOrderDto.getName(), payOrderDto.getValue());
                command = jsonObject.toJSONString();
            }
            productServiceDetail.setCommand(command);
            productServiceDetail.setPrice(num * price);
            productServiceDetail.setNum(num);
            productServiceDetail.setUnit(serviceMode.getUnit());
            //TODO:有问题这种获取订单时长
            duration = num;
        } else {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_SERVICE_MODEL_DETAIL_NOT_EXIST);
        }
        DeviceLaunchArea area = deviceLaunchAreaService.selectById(device.getLaunchAreaId());
        if (Objects.isNull(area)) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_WITHOUT_LAUNCH_AREA);
        }
        //创建订单
        OrderBase orderBase = createOrderForWeiXin(productServiceDetail, serviceMode, user, device, sysUserExt);

        //卡券处理
        if (!ParamUtil.isNullOrEmptyOrZero(payOrderDto.getCardId())) {
            CardConsumeDto cardConsumeDto = new CardConsumeDto(payOrderDto.getCardId(), payOrderDto.getCardCode(), orderBase.getOrderNo());
            cardService.useCardForOrder(user, cardConsumeDto);
            orderBase = selectById(orderBase.getOrderNo());
            if (orderBase == null) {
                loggerOrder.error("order " + orderBase.getOrderNo() + "NOT EXIST for user " + user.getId() + " pay with card " + payOrderDto.getCardId());
                LeaseException.throwSystemException(LeaseExceEnums.OPERATION_FAIL);
            }
        }

        if (orderBase.getAmount().equals(0.0)) {
            loggerOrder.info("order {} amount zero update status payed", orderBase.getAmount());
            updateOrderStatusAndHandle(orderBase, OrderStatus.PAYING.getCode());
            OrderBase updatePayTimeForOrder = new OrderBase();
            updatePayTimeForOrder.setOrderNo(orderBase.getOrderNo());
            Date payTime = new Date();
            updatePayTimeForOrder.setPayTime(payTime);
            updateById(updatePayTimeForOrder);
            orderBase.setPayTime(payTime);
            updateOrderStatusAndHandle(orderBase, OrderStatus.PAYED.getCode());
        }

        //续费单处理
        OrderExtByQuantity quantity = orderExtByQuantityService.selectById(orderBase.getOrderNo());
        String lastOrderNo = (String) map.get("lastOrderNo");
        OrderBase lastOrderBase = selectById(lastOrderNo);
        if (!ParamUtil.isNullOrEmptyOrZero(lastOrderBase)) {
            //将续费单号记录到上一个订单中
            lastOrderBase.setRenewOrderNo(orderBase.getOrderNo());
            lastOrderBase.setUtime(new Date());
            updateById(lastOrderBase);
        }
        OrderExtByQuantity oldQuantity = orderExtByQuantityService.selectById(lastOrderNo);
        if (!ParamUtil.isNullOrEmptyOrZero(oldQuantity) && !ParamUtil.isNullOrEmptyOrZero(quantity)) {
            //标记续费单
            orderBase.setRemark("续费单");
            updateById(orderBase);
            lastUsed = oldQuantity.getQuantity() + (oldQuantity.getLastRest() == null ? 0 : oldQuantity.getLastRest()) - lastRest;
            quantity.setLastRest(lastRest);
            quantity.setLastUsed(lastUsed);
            orderExtByQuantityService.updateById(quantity);
        }

        AppOrderVo appOrderVo = new AppOrderVo();
        appOrderVo.setPayMoney(new BigDecimal(orderBase.getAmount()).setScale(2, BigDecimal.ROUND_HALF_UP));
        appOrderVo.setOrderNo(orderBase.getOrderNo());
        //appOrderVo.setUnit(serviceMode.getUnit());
        appOrderVo.setCtime(orderBase.getCtime());
        //appOrderVo.setDuration(duration + "");
        appOrderVo.setSno(device.getSno());
        appOrderVo.setAddress("地址不详");
        if (!Objects.isNull(area)) {
            appOrderVo.setAddress(area.getName());
        }
        return appOrderVo;
    }

    @Override
    @Transactional
    public AppOrderVo createOrderForBoliwei(PayOrderDto payOrderDto) {
        Map<String, Object> map = checkBeforeOrder(payOrderDto.getSno(), null);
        User user = (User) map.get("user");
        Device device = (Device) map.get("device");
        SysUserExt sysUserExt = (SysUserExt) map.get("sysUserExt");

        //查询该设备对应的投放点
        DeviceLaunchArea area = deviceLaunchAreaService.selectById(device.getLaunchAreaId());
        if (Objects.isNull(area)) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_WITHOUT_LAUNCH_AREA);
        }

        // 收费标准
        FeeStandardDto feeStandardDto = feeStandardService.detail(area.getProvince(), area.getCity());
        if (feeStandardDto == null) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_SERVICE_MODEL_DETAIL_NOT_EXIST);
        }

        // 包月处理
        ProductServiceDetail productServiceDetail = new ProductServiceDetail();
        productServiceDetail.setPrice(0d);
        productServiceDetail.setCommand("{}");
        productServiceDetail.setNum(1d);
        productServiceDetail.setUnit("天");
        productServiceDetail.setServiceType("套餐");
        ProductServiceMode serviceMode = new ProductServiceMode();
        serviceMode.setName(feeStandardDto.getName());
        serviceMode.setUnit(feeStandardDto.getUnit());
        //创建订单
        OrderBase orderBase = createOrderForWeiXin(productServiceDetail, serviceMode, user, device, sysUserExt);

        AppOrderVo appOrderVo = new AppOrderVo();
        appOrderVo.setPayMoney(new BigDecimal(orderBase.getAmount()).setScale(2, BigDecimal.ROUND_HALF_UP));
        appOrderVo.setOrderNo(orderBase.getOrderNo());
        //appOrderVo.setUnit(serviceMode.getUnit());
        appOrderVo.setCtime(orderBase.getCtime());
        //appOrderVo.setDuration(productServiceDetail.getNum() + "");
        appOrderVo.setSno(device.getSno());
        appOrderVo.setAddress(area.getName());
        Integer id = device.getAgentId();
        if (Objects.nonNull(id)) {
            orderBase.setAgentId(id);
        }


        return appOrderVo;
    }

    @Override
    public AppOrderVo createOrder(User user, PayOrderDto payOrderDto, Integer userBrowserAgentType) {
        Map<String, Object> map = checkBeforeOrder(payOrderDto.getSno(), userBrowserAgentType);
        if (map == null) {
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        Device device = (Device) map.get("device");
//        ProductServiceMode serviceMode = (ProductServiceMode) map.get("serviceMode");
        SysUserExt sysUserExt = (SysUserExt) map.get("sysUserExt");

       /* //判断用户是否有使用中订单
        if (hasUsingOrderOnProduct(user.getId(),device.getProductId())) {
            OrderBase orderBase = orderBaseDao.findUsingOrderByUserIdAndProductId(user.getId(),device.getProductId());
            AppOrderVo appOrderVo = new AppOrderVo();
            appOrderVo.setPayMoney(new BigDecimal(orderBase.getAmount()).setScale(2, BigDecimal.ROUND_HALF_UP));
            appOrderVo.setOrderNo(orderBase.getOrderNo());
            appOrderVo.setCtime(orderBase.getCtime());
            appOrderVo.setStatusCode(orderBase.getOrderStatus());
            appOrderVo.setStatus(OrderStatus.getMsg(orderBase.getOrderStatus()));
            return appOrderVo;
        }*/
        //查询该设备对应的收费模式
        ProductServiceMode serviceMode = productServiceModeService.selectById(payOrderDto.getServiceModeId());
        if (Objects.isNull(serviceMode) || ParamUtil.isNullOrEmptyOrZero(serviceMode.getUnit())) {//免费模式
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_SERVICE_MODEL_FREE);
        }

        ProductServiceDetail productServiceDetail = null;
        //获取时长
        Double duration = null;
        //选择数据设定好的收费模式
        if (!ParamUtil.isNullOrZero(payOrderDto.getProductServiceDetailId())) {
            productServiceDetail = productServiceDetailService.selectById(payOrderDto.getProductServiceDetailId());
            if (Objects.isNull(productServiceDetail)) {
                LeaseException.throwSystemException(LeaseExceEnums.DEVICE_SERVICE_MODEL_DETAIL_NOT_EXIST);
            }
            duration = productServiceDetail.getNum();
        } else if (!ParamUtil.isNullOrZero(payOrderDto.getQuantity())) {//选择自定义数量
            ProductCommandConfig commandConfig = productCommandConfigService.selectById(serviceMode.getServiceTypeId());
            Double price = serviceMode.getUnitPrice();
            productServiceDetail = new ProductServiceDetail();
            productServiceDetail.setServiceModeId(device.getServiceId());
            String command = productCommandConfigService.getCommandByConfig(commandConfig, payOrderDto.getQuantity());
            //增加冷热水的控制指令
            if (!ParamUtil.isNullOrEmptyOrZero(payOrderDto.getName()) && (!ParamUtil.isNullOrEmptyOrZero(payOrderDto.getValue()))) {
                JSONObject jsonObject = JSON.parseObject(command);
                jsonObject.put(payOrderDto.getName(), payOrderDto.getValue());
                command = jsonObject.toJSONString();
            }
            productServiceDetail.setCommand(command);
            productServiceDetail.setPrice(payOrderDto.getQuantity() * price);
            productServiceDetail.setNum(payOrderDto.getQuantity());
            productServiceDetail.setUnit(serviceMode.getUnit());
            //TODO:有问题这种获取订单时长
            duration = payOrderDto.getQuantity();
        } else {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_SERVICE_MODEL_DETAIL_NOT_EXIST);
        }
        DeviceLaunchArea area = deviceLaunchAreaService.selectById(device.getLaunchAreaId());
        if (Objects.isNull(area)) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_WITHOUT_LAUNCH_AREA);
        }
        //创建订单
        OrderBase orderBase = createOrderForWeiXin(productServiceDetail, serviceMode, user, device, sysUserExt);

        AppOrderVo appOrderVo = new AppOrderVo();
        appOrderVo.setPayMoney(new BigDecimal(orderBase.getAmount()).setScale(2, BigDecimal.ROUND_HALF_UP));
        appOrderVo.setOrderNo(orderBase.getOrderNo());
        appOrderVo.setOrderStatus(orderBase.getOrderStatus());
        //appOrderVo.setUnit(serviceMode.getUnit());
        appOrderVo.setCtime(orderBase.getCtime());
        //appOrderVo.setDuration(duration + "");
        appOrderVo.setSno(device.getSno());
        appOrderVo.setAddress("地址不详");
        if (!Objects.isNull(area)) {
            appOrderVo.setAddress(area.getName());
        }
        return appOrderVo;
    }


    private Integer getRefDataPointValue(ProductCommandConfig commandConfig, Device device) {
        Product product = productService.selectById(device.getProductId());
        JSONObject deviceCurrentStatus =
                redisService.getDeviceCurrentStatus(product.getGizwitsProductKey(), device.getMac().toUpperCase());
        if (ParamUtil.isNullOrEmptyOrZero(deviceCurrentStatus)) {
            LeaseException.throwSystemException(LeaseExceEnums.REDIS_WITHOUT_DEVICE_INFO);
        }

        Integer value = deviceCurrentStatus.getInteger(commandConfig.getRefDataPoint());
        if (value == null) value = 0;
        return value;
    }


    private Boolean validParamForChargeCard(String cardNum, Device device) {
        if (StringUtils.isBlank(cardNum)) {
            loggerOrder.error("创建订单时，充值卡号为空");
            return false;
        }
        if (ParamUtil.isNullOrEmptyOrZero(device)) {
            loggerOrder.error("设备不存在，请查看数据库");
            return false;
        }
        return true;
    }

    @Override
    public OrderBase createOrderForChargeCard(String cardNum, Device device) {
        if (!validParamForChargeCard(cardNum, device)) {
            return null;
        }
        //获取设备的收费模式，详情，最终获取设备对应的消费金额
        ProductServiceMode serviceMode = productServiceModeService.selectById(device.getServiceId());
        if (ParamUtil.isNullOrEmptyOrZero(serviceMode)) {
            loggerOrder.error("收费模式" + device.getServiceId() + "不存在");
            return null;
        }
        List<ProductServiceDetail> serviceDetailList = productServiceDetailService.getProductServiceDetailByServiceModelId(serviceMode.getId());
        if (CollectionUtils.isEmpty(serviceDetailList)) {
            loggerOrder.error("收费模式" + serviceMode.getId() + "对应的收费详情不存在");
            return null;
        }
        //无论是定时，按次，按锅，按圈都是使用收费详情里面的第一个
        ProductServiceDetail productServiceDetail = serviceDetailList.get(0);
        //获取cardNum对应的用户
        UserChargeCard userChargeCard = userChargeCardService.selectOne(new EntityWrapper<UserChargeCard>().eq("card_num", cardNum));
        if (ParamUtil.isNullOrEmptyOrZero(userChargeCard)) {
            loggerOrder.error("充值卡:" + cardNum + "不存在");
            return null;
        }
        if (userChargeCard.getMoney().compareTo(productServiceDetail.getPrice()) < 0) {
            loggerOrder.error("===充值卡{}的剩余金额{}不够本地设备收费{}使用-====", userChargeCard.getCardNum(), userChargeCard.getMoney(), productServiceDetail.getPrice());
            return null;
        }

        User user = userService.selectById(userChargeCard.getUserId());
        if (ParamUtil.isNullOrEmptyOrZero(user)) {
            loggerOrder.error("用户" + userChargeCard.getUserId() + "不存在");
            return null;
        }
        //获取该订单的归属人员
        SysUserExt sysUserExt = deviceService.getWxConfigByDeviceId(device.getSno());
        if (ParamUtil.isNullOrEmptyOrZero(sysUserExt)) {
            loggerOrder.error("设备为投入运营，请查看数据库中是否有运营商与设备" + device.getSno() + "有关联");
            return null;
        }
        DeviceLaunchArea area = deviceLaunchAreaService.selectById(device.getLaunchAreaId());
        if (ParamUtil.isNullOrEmptyOrZero(area)) {
            loggerOrder.error("投放点：" + device.getLaunchAreaId() + "不存在");
            return null;
        }
        redisService.cacheDeviceLockByOrder(device.getSno(), userChargeCard.getCardNum(), 5L);//锁定5秒钟,防止重复刷卡问题
        OrderBase orderBase = createOrderBase(productServiceDetail, serviceMode, user, device, sysUserExt.getSysUserId());
        orderBase.setPayCardNum(cardNum);
        orderBase.setPayType(PayType.CARD.getCode());
        return orderBase;
    }

    @Override
    public AppOrderVo getUsingOrderByUserIdentify(String userIdentify) {
        //如果根据openid可用找到该用户在该公众号存在订单并且订单状态为使用中，则返回该订单信息
        User user = userService.getUserByIdOrOpenidOrMobile(userIdentify);
        List<OrderBase> list = selectList(new EntityWrapper<OrderBase>().eq("user_id", user.getId()).eq("order_status", OrderStatus.USING.getCode()));
        if (ParamUtil.isNullOrZero(list)) {//判断订单是否存在
            return null;
        }
        if (list.size() > 1) {//判断是否存在多个使用中的订单
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_IN_USING_REPEAT);
        }

        OrderBase orderBase = list.get(0);

        //如果不存在就返回null回去
        if (Objects.isNull(orderBase)) {
            return null;
        }
        // ProductServiceMode productServiceMode = productServiceModeService.selectById(orderBase.getServiceModeId());

        OrderExtByQuantity orderExtByQuantity = orderExtByQuantityService.selectById(orderBase.getOrderNo());
        if (Objects.isNull(orderExtByQuantity)) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_EXT_QUANTITY_NOT_EXIST);
        }
        AppOrderVo appOrderVo = new AppOrderVo();
        appOrderVo.setSno(orderBase.getSno());
        appOrderVo.setPayMoney(new BigDecimal(orderBase.getAmount()).setScale(2, BigDecimal.ROUND_HALF_UP));
        appOrderVo.setPayTime(orderBase.getPayTime());
        //appOrderVo.setUnit(orderExtByQuantity.getUnit());
        appOrderVo.setCtime(orderBase.getCtime());
        appOrderVo.setOrderNo(orderBase.getOrderNo());
        //appOrderVo.setDuration(orderExtByQuantity.getQuantity() + "");
        return appOrderVo;
    }

    public List<DeviceUsingVo> getUsingDeviceList(String name) {
        User user = userService.getCurrentUser();
        if (Objects.isNull(user)) {
            loggerOrder.error("=====用户{}不存在====");
            LeaseException.throwSystemException(LeaseExceEnums.ENTITY_NOT_EXISTS);
        }
        List<String> snos = new ArrayList<>();
        if (!ParamUtil.isNullOrEmptyOrZero(name)) {
            snos = deviceService.selectList(new EntityWrapper<Device>().like("name", name)).stream().map(Device::getSno).collect(Collectors.toList());
        }

        EntityWrapper<OrderBase> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("user_id", user.getId()).eq("order_status", OrderStatus.USING.getCode());
        if (!ParamUtil.isNullOrEmptyOrZero(snos)) {
            entityWrapper.in("sno", snos);
        }
        List<OrderBase> usingOrderList = selectList(entityWrapper);

        // 把最后是该用户使用的设备也添加上
        List<Integer> orderStatusList = Arrays.asList(OrderStatus.PAYED.getCode(), OrderStatus.USING.getCode(), OrderStatus.FINISH.getCode());
        List<OrderBase> orders = baseMapper.selectDeviceLastOrder(orderStatusList, user.getId(), snos);
        List<String> usingDeviceSnos = usingOrderList.stream().map(order -> order.getSno()).distinct().collect(Collectors.toList());
        for (OrderBase orderBase : orders) {
            if (!usingDeviceSnos.contains(orderBase.getSno())) {
                usingOrderList.add(orderBase);
            }
        }

        if (CollectionUtils.isNotEmpty(usingOrderList)) {
            List<DeviceUsingVo> deviceList = new ArrayList<>();
            for (OrderBase order : usingOrderList) {
                DeviceUsingVo deviceVo = new DeviceUsingVo();
                deviceVo.setOrderNo(order.getOrderNo());
                deviceVo.setPayTime(order.getPayTime());
                deviceVo.setServiceId(order.getServiceModeId());
                deviceVo.setServiceName(order.getServiceModeName());
                Device device = deviceService.getDeviceInfoBySno(order.getSno());
                if (Objects.isNull(device)) {
                    loggerOrder.error("====订单{}d关联的设备{}不存在=====", order.getOrderNo(), order.getSno());
                    continue;
                }
                Product product = productService.getProductByProductId(device.getProductId());
                if (Objects.isNull(product)) {
                    loggerOrder.error("====订单{}关联的设备{}相关的产品{}不存在{}=====", order.getOrderNo(), device.getSno(),
                            device.getProductId());
                    continue;
                }
                OrderExtByQuantity extByQuantity = orderExtByQuantityService.selectById(order.getOrderNo());
                if (Objects.nonNull(extByQuantity)) {
                    deviceVo.setQuantity(extByQuantity.getQuantity());
                    deviceVo.setUnit(extByQuantity.getUnit());
                }
                deviceVo.setProductKey(product.getGizwitsProductKey());
                deviceVo.setMac(device.getMac());
                deviceVo.setDeviceName(device.getName());
                deviceVo.setSno(device.getSno());
                deviceVo.setStatusCode(device.getWorkStatus() + "");
                deviceVo.setStatus(DeviceStatus.getShowName(device.getWorkStatus(), device.getFaultStatus(), device.getLock()));
                deviceVo.setOnlineStatus(device.getOnlineStatus());
                deviceVo.setOnlineStatusDescription(DeviceOnlineStatus.getName(device.getOnlineStatus()));
                deviceList.add(deviceVo);
            }
            return deviceList;
        }
        return null;
    }

    public AppOrderVo getOrderDetail(String orderNo) {
        if (StringUtils.isBlank(orderNo)) {
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        OrderBase orderBase = selectById(orderNo);
        if (Objects.isNull(orderBase)) {
            LeaseException.throwSystemException(LeaseExceEnums.ENTITY_NOT_EXISTS);
        }
        User user = userService.getUserByIdOrOpenidOrMobile(orderBase.getUserId() + "");
        if (Objects.isNull(user)) {
            LeaseException.throwSystemException(LeaseExceEnums.ENTITY_NOT_EXISTS);
        }
        Device device = deviceService.getDeviceInfoBySno(orderBase.getSno());

        AppOrderVo appOrderVo = new AppOrderVo();
        appOrderVo.setSno(orderBase.getSno());
        appOrderVo.setPayMoney(new BigDecimal(orderBase.getAmount()).setScale(2, BigDecimal.ROUND_HALF_UP));
        appOrderVo.setPayTime(orderBase.getPayTime());
        appOrderVo.setCtime(orderBase.getCtime());
        appOrderVo.setOrderNo(orderBase.getOrderNo());
        appOrderVo.setUsername(user.getNickname());
        appOrderVo.setMac(device.getMac());
        appOrderVo.setDeviceLaunchName(device.getLaunchAreaName());
        String status = OrderStatus.getOrderStatus(orderBase.getOrderStatus()).getMsg();
        appOrderVo.setStatusCode(orderBase.getOrderStatus());
        appOrderVo.setStatus(status);
        ProductServiceMode serviceMode = null;
        if (orderBase.getServiceModeId() != null) {
            serviceMode = productServiceModeService.selectById(orderBase.getServiceModeId());
        }
        if (Objects.nonNull(serviceMode)) {
            //appOrderVo.setUnit(serviceMode.getUnit());
            appOrderVo.setWorkingMode(serviceMode.getWorkingMode());
            if (orderBase.getServiceModeDetailId() != null) {
                EntityWrapper<ProductServiceDetail> entityWrapper = new EntityWrapper<>();
                entityWrapper.eq("id", orderBase.getServiceModeDetailId());
                ProductServiceDetail productServiceDetail = productServiceDetailService.selectOne(entityWrapper);
                if (Objects.nonNull(productServiceDetail)) {
                    List<ProductServiceDetail> list = productServiceDetailService.selectList(new EntityWrapper<ProductServiceDetail>().eq("service_mode_id", serviceMode.getId()).orderBy("num"));
                    if (CollectionUtils.isNotEmpty(list)) {
                        List<ProductServiceDetailVo> resList = new ArrayList<>();
                        for (int i = 0; i < list.size(); ++i) {
                            ProductServiceDetailVo productServiceDetailVo = new ProductServiceDetailVo(list.get(i));
                            resList.add(productServiceDetailVo);
                        }
                        AppProductServiceDetailVo appServiceModeDetailDto = new AppProductServiceDetailVo();
                        appServiceModeDetailDto.setList(resList);
                        appServiceModeDetailDto.setUnit(serviceMode.getUnit());
                        //appOrderVo.setAppServiceModeDetailDto(appServiceModeDetailDto);
                    }
                    //appOrderVo.setServiceModeDetail(new ProductServiceDetailVo(productServiceDetail));
                }
            }
        }
        return appOrderVo;
    }

    @Override
    public OrderBase getUsingOrderByOpenid(String sno, String openid) {
        //如果根据openid可用找到该用户在该公众号存在订单并且订单状态为使用中，则返回该订单信息
        User user = userService.getUserByIdOrOpenidOrMobile(openid);
        EntityWrapper<OrderBase> entityWrapper = new EntityWrapper<>();
        if (!ParamUtil.isNullOrEmptyOrZero(sno)) {
            entityWrapper.eq("sno", sno);
        }
        entityWrapper.eq("user_id", user.getId())
                .eq("order_status", OrderStatus.USING.getCode());
        List<OrderBase> list = selectList(entityWrapper);
        if (ParamUtil.isNullOrZero(list)) {//判断订单是否存在
            return null;
        }
        if (list.size() > 1) {//判断是否存在多个使用中的订单
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_IN_USING_REPEAT);
        }
        return list.get(0);
    }

    @Override
    public AppOrderVo judgeOrder(String orderNo) {
        OrderBase orderBase = selectById(orderNo);
        if (Objects.isNull(orderBase)) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
        }
        AppOrderVo appOrderVo = new AppOrderVo();
        appOrderVo.buildOrderVo(orderBase, null, null, null);
        return appOrderVo;
    }

    @Override
    @Transactional
    public void earlyEnd(EarlyEndDto earlyEndDto) {
        if (StringUtils.isBlank(earlyEndDto.getOrderNo())) {
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        OrderBase orderBase = selectById(earlyEndDto.getOrderNo());
        if (Objects.isNull(orderBase)) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
        }
        if (StringUtils.isNotBlank(earlyEndDto.getOpenid())) {
            User user = userService.getUserByIdOrOpenidOrMobile(orderBase.getUserId().toString());
            if (Objects.isNull(user)) {
                LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
            }
            if (!StringUtils.equals(earlyEndDto.getOpenid(), user.getOpenid())) {
                LeaseException.throwSystemException(LeaseExceEnums.ORDER_NOT_CURRENT_USER);
            }
        } else if (!OrderUtil.isAuthorizedOrder(orderBase, sysUserService)) {
            // 当前系统用户不能看到该订单
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
        }

        // 订单是使用中的状态
        if (!orderBase.getOrderStatus().equals(OrderStatus.USING.getCode())) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_STATUS_ERROR);
        }

        // 控制设备结束使用
        Device device = deviceService.getDeviceInfoBySno(orderBase.getSno());
        if (device == null) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }

        Product product = productService.getProductByProductId(device.getProductId());
        if (product == null) {
            LeaseException.throwSystemException(LeaseExceEnums.PRODUCT_DONT_EXISTS);
        }

        String productKey = product.getGizwitsProductKey();
        JSONObject command = redisService.getProductStatusCommand(productKey, StatusCommandType.FINISH.getCode());
        JSONObject finishCommand = new JSONObject();
        for (String key : command.keySet()) {
            JSONObject object = command.getJSONObject(key);
            if (object != null) {
                Object value = object.get("value");
                if (value != null) {
                    finishCommand.put(key, value);
                }
            }
        }
        if (finishCommand.isEmpty()) {
            finishCommand = command;
        }

        loggerOrder.info("early end order:" + earlyEndDto.getOrderNo() + " control device stop sno:" + device.getSno()
                + " productKey:{} did:{} command:{}", productKey, device.getGizDid(), finishCommand);

        if (finishCommand == null || finishCommand.isEmpty()) {
            LeaseException.throwSystemException(LeaseExceEnums.COMMAND_NOT_EXISTS);
        }

        boolean success = DeviceControlAPI.remoteControl(productKey, device.getGizDid(), finishCommand, null);
        if (!success) {
            // 控制失败
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_CONTROL_FAIL);
        }

        // 提前结束订单
        OrderBase earlyEndOrder = new OrderBase();
        earlyEndOrder.setOrderNo(earlyEndDto.getOrderNo());
        earlyEndOrder.setEarlyEnd(true);
        earlyEndOrder.setEarlyEndTime(new Date());
        updateById(earlyEndOrder);
        loggerOrder.info("early end order:" + earlyEndDto.getOrderNo() + " save early end time");
    }

    @Override
    public List<OrderBase> findByUserIdAndStatus(Integer id, Integer code) {
        List<OrderBase> list = orderBaseDao.findByUserIdAndStatus(id, code);
        if(ParamUtil.isNullOrEmptyOrZero(list)){
            return null;
        }
        return list;
    }


    @Override
    public void resolveLeaseMessage(OrderBase orderBase) {
        //判断订单的到期提醒时间
        //查看是否设有消息提醒
        loggerOrder.info("处理订单{}的消息提醒", orderBase.getOrderNo());
        Product product = productService.getProductByDeviceSno(orderBase.getSno());
        ProductServiceMode serviceMode = productServiceModeService.getProductServiceMode(orderBase.getServiceModeId());
        OrderExtByQuantity orderExtByQuantity = orderExtByQuantityService.selectById(orderBase.getOrderNo());
//        MessageTemplate messageTemplate = messageTemplateService.getByProductIdAndServiceId(product.getId(), serviceMode.getId());
        List<MessageTemplate> messageTemplateList = messageTemplateService.selectList(new EntityWrapper<MessageTemplate>().eq("product_id", product.getId()).eq("service_id", serviceMode.getId())
                .eq("depend_on_data_point", 0).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
        double days = orderExtByQuantity.getQuantity();
        int quality = Integer.parseInt(new java.text.DecimalFormat("0").format(days));
        //将下单时长转为毫秒
        long qualityTime = 0;
        loggerOrder.info("判断收费模式的收费类型：serviceType=" + serviceMode.getServiceType());
        switch (serviceMode.getUnit()) {
            case "分":
                qualityTime = quality * 60 * 1000L;
                //订单到期时间
                Date deadLine = DateKit.addMinute(orderBase.getPayTime(), quality);
                loggerOrder.info("订单到期时间 deadLine = " + deadLine.toString());
                break;
            case "时":
                qualityTime = quality * 60 * 60 * 1000L;
                //订单到期时间
                deadLine = DateKit.addHour(orderBase.getPayTime(), quality);
                loggerOrder.info("订单到期时间 deadLine = " + deadLine.toString());
                break;
            case "天":
                qualityTime = quality * 24 * 60 * 60 * 1000L;
                //订单到期时间
                deadLine = DateKit.addDate(orderBase.getPayTime(), quality);
                loggerOrder.info("订单到期时间 deadLine = " + deadLine.toString());
                break;
            case "月":
                int dayInMonth = DateKit.getDay(orderBase.getPayTime());
                qualityTime = quality * dayInMonth * 24 * 60 * 60 * 1000L;
                //订单到期时间
                deadLine = DateKit.addDate(orderBase.getPayTime(), dayInMonth);
                loggerOrder.info("订单到期时间 deadLine = " + deadLine.toString());
                break;
            case "周":
                qualityTime = quality * 7 * 24 * 60 * 60 * 1000L;
                deadLine = DateKit.addDate(orderBase.getPayTime(), 7);
                loggerOrder.info("订单到期时间 deadLine = " + deadLine.toString());
                break;
            case "年":
                Calendar calendar = Calendar.getInstance();
                calendar.setTime(orderBase.getPayTime());
                calendar.add(Calendar.YEAR, 1);
                deadLine = calendar.getTime();
                qualityTime = DateKit.differentDays(orderBase.getPayTime(), deadLine);
                loggerOrder.info("订单到期时间 deadLine = " + deadLine.toString());
                break;
            default:
                break;

        }

        long pay = orderBase.getPayTime().getTime();

        if (!ParamUtil.isNullOrEmptyOrZero(messageTemplateList)) {
            for (MessageTemplate messageTemplate : messageTemplateList) {
                if (messageTemplate.getRateType().equals(RateType.PRECENT.getCode())) {
                    Double rate = messageTemplate.getRate();
                    long metion1 = (long) (pay + (1 - rate) * qualityTime);
                    String str = (new SimpleDateFormat("yyyy-MM-dd HH:mm")).format(metion1);
                    loggerOrder.info("缓存订单到期时间：time = " + str + "，，订单号：orderNo = " + orderBase.getOrderNo());
                    redisService.cacheOrderLeaseRemind(str, orderBase);
                } else if (messageTemplate.getRateType().equals(RateType.NUM.getCode())) {
                    double rent = messageTemplate.getRate();
                    long metion2 = (long) (pay + (days - rent) * 24 * 60 * 60 * 1000L);
                    String str = (new SimpleDateFormat("yyyy-MM-dd HH:mm")).format(metion2);
                    loggerOrder.info("缓存订单到期时间：time = " + str + "，，订单号：orderNo = " + orderBase.getOrderNo());
                    redisService.cacheOrderLeaseRemind(str, orderBase);
                }
            }
        }
    }


    private void handleDueToOrderStatus(OrderBase orderBase, Date updateTime) {
        if (Objects.isNull(orderBase)) {
            loggerOrder.error("====>订单状态为" + LeaseExceEnums.ORDER_DONT_EXISTS.getMessage());
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
        }

        loggerOrder.info("====>订单状态为" + orderBase.getOrderStatus() + "执行操作");
        OrderStatus orderStatus = OrderStatus.getOrderStatus(orderBase.getOrderStatus());
        switch (orderStatus) {
            case EXPIRE: // 过期
                loggerOrder.info("====>订单状态为" + OrderStatus.EXPIRE.getMsg() + " 执行==撤销卡券==操作");
                //注解移除卡券
                //removeCardDiscount(orderBase); // 撤销卡券使用
                break;
            case PAYED://
                loggerOrder.info("====>订单状态为" + OrderStatus.PAYED.getMsg() + " 执行==绑定==操作");
                //CommonEventPublisherUtils.publishEvent(new WxPayCallbackEvent("WxPayCallback", orderBase));
                //TODO 注解机智云设备绑定
                // createGizUserAndBindGizevice(orderBase);
                break;
            case FAIL:
                loggerOrder.debug("订单支付失败操作，该状态无操作===");
                break;
            case USING:
                loggerOrder.debug("订单使用中操作，该状态无操作====");
                OrderBase updateOrderServiceTime = new OrderBase();
                updateOrderServiceTime.setOrderNo(orderBase.getOrderNo());
                updateOrderServiceTime.setServiceStartTime(updateTime);
                updateOrderServiceTime.setServiceEndTime(getOrderServiceEndTime(orderBase, updateTime));
                loggerOrder.debug("订单使用时间 {} {}", updateOrderServiceTime.getServiceStartTime(), updateOrderServiceTime.getServiceEndTime());
                updateById(updateOrderServiceTime);
                // 博力威不是按时租赁
                // sendMessage(orderBase);
                break;
            case FINISH: // 订单已完成
                loggerOrder.info("====>订单状态为" + OrderStatus.FINISH.getMsg() + " 执行==退款==操作");
                //注解退款业务了逻辑
                //refundIfNeed(orderBase, updateTime);
                break;
        }
    }

    /**
     * 如果订单需要退款则执行退款操作
     *
     * @param orderBase
     * @param updateTime
     */
    private void refundIfNeed(OrderBase orderBase, Date updateTime) {

        if (!OrderUtil.isEarlyEnd(orderBase)) { // 不能退款
            return;
        }

        Integer availableTime = CommonUtil.getAvailableTime(orderBase.getCommand());

        if (availableTime == null) {
            loggerOrder.warn("orderNo={},command={} can not get Available_Time", orderBase.getOrderNo(), orderBase.getCommand());
            return;
        }

        Date set = orderBase.getServiceEndTime();
        orderBase.setServiceEndTime(updateTime);

        BigDecimal usedMoney = OrderUtil.calcUsedMoney(orderBase, availableTime);

        orderBase.setServiceEndTime(set);

        loggerOrder.info("orderNo={},usedMoney={},amount={}", orderBase.getOrderNo(), usedMoney, orderBase.getAmount());

        if (CommonUtil.isZero(usedMoney.subtract(CommonUtil.round(orderBase.getAmount(), 2)))) { // 不能退款
            return;
        }

        try {
            tradeBaseService.refund(orderBase, usedMoney, 0 /*只能退款一次*/);
        } catch (Exception e) {
            loggerOrder.error("orderNo=" + orderBase.getOrderNo(), e);
        }
    }

    private Date getOrderServiceEndTime(OrderBase orderBase, Date startTime) {
        Date serviceEndTime = null;
        Integer at = CommonUtil.getAvailableTime(orderBase.getCommand());
        if (at != null) {
            serviceEndTime = DateKit.addMinute(startTime, at);
        }
        return serviceEndTime;
    }

    private void createGizUserAndBindGizevice(OrderBase orderBase) {
        //获取当前设备的产品
        loggerOrder.info("====>订单状态为" + orderBase.getOrderStatus() + " 执行操作");
        Product product = productService.getProductByDeviceSno(orderBase.getSno());
        User user = userService.getUserByIdOrOpenidOrMobile(orderBase.getUserId() + "");
        //支付回调成功就说明该订单可用
        //判断redis里面是否存在token和uid等信息
        loggerOrder.info("====>判断redis里面是否存在token和uid等信息");
        if (StringUtils.isEmpty(redisService.getUserTokenByUserName(user.getUsername()))) {
            String res = GizwitsUtil.createUser(user.getUsername(), product.getGizwitsAppId());
            JSONObject json = JSONObject.parseObject(res);
            redisService.setUserTokenByUsername(user.getUsername(), String.valueOf(json.get("uid")),
                    String.valueOf(json.get("token")),
                    Long.valueOf(String.valueOf(json.get("expire_at"))));
            //异步绑定设备
            loggerOrder.info("====>事件-异步绑定设备product.getId:{},orderBase.getSno:{},user.getUsername：{}", product.getId(), orderBase.getSno(), user.getUsername());
            CommonEventPublisherUtils.publishEvent(new BindGizwitsDeviceEvent("BindGizwitsDevice", product.getId(), String.valueOf(json.get("token")), orderBase.getSno(), user.getUsername()));
        } else { //如果存在就绑定该设备
            String userToken = redisService.getUserTokenByUserName(user.getUsername());
            loggerOrder.info("====>事件-直接绑定设备product.getId:{},orderBase.getSno:{},user.getUsername：{}", product.getId(), orderBase.getSno(), user.getUsername());
            CommonEventPublisherUtils.publishEvent(new BindGizwitsDeviceEvent("BindGizwitsDevice", product.getId(), userToken, orderBase.getSno(), user.getUsername()));
        }
    }

    @Override
    public Page<WXOrderListDto> WxOrderListPage(Pageable<OrderQueryByMobileDto> pageable) {
        OrderQueryByMobileDto dto = pageable.getQuery();
        String mobile = dto.getMobile();
        User user = userService.getUserByIdOrOpenidOrMobile(mobile);
        dto.setUserId(user.getId());
        Page<OrderBase> page = new Page<>();
        BeanUtils.copyProperties(pageable, page);
        Page<OrderBase> page1 = selectPage(page, QueryResolverUtils.parse(dto, new EntityWrapper<OrderBase>()));
        List<OrderBase> list = page1.getRecords();
        List<WXOrderListDto> wxOrderListDtos = new ArrayList<>(list.size());
        for (OrderBase orderBase : list) {
            WXOrderListDto wxOrderListDto = getWxOrderListDto(orderBase);
            wxOrderListDtos.add(wxOrderListDto);
        }
        Page<WXOrderListDto> result = new Page<>();
        BeanUtils.copyProperties(page1, result);
        result.setRecords(wxOrderListDtos);
        return result;
    }


    @Transactional
    public Boolean checkAndUpdateConsumeOrder(String orderNo, Double totalFee) {
        loggerOrder.info("订单 orderNo ：[]处理", orderNo);
        OrderBase orderBase = getOrderBaseByOrderNo(orderNo);
        if (orderBase == null) {
            loggerOrder.error("====>>>>> 订单orderNo[" + orderBase.getOrderNo() + "]在系统中未找到");
            return false;
        }
        //检查订单的状态是否是未支付
        if (orderBase.getPayTime() != null || OrderStatus.PAYED.getCode().equals(orderBase.getOrderStatus())) {
            loggerOrder.warn("====>>>> 订单tradeNo[" + IdGenerator.generateTradeNo(orderBase.getOrderNo()) + "]的状态为已支付,本次支付回调不做处理");
            return false;
        }

        //检查订单金额是否一致,注:微信回调中的金额单位是分,需要转换为元
        if (!totalFee.equals(orderBase.getAmount())) {
            loggerOrder.error("====>>>>> 订单orderNo[" + orderNo + "]的金额为[" + orderBase.getAmount() + "]与支付回调的金额[" + totalFee + "]的金额不匹配,本次支付回调不做处理");
            return false;
        }

        orderBase.setPayTime(new Date());
        updateOrderStatusAndHandle(orderBase, OrderStatus.PAYED.getCode());
        orderPayRecordService.updateOne(orderBase.getOrderNo(), OrderStatus.PAYED.getCode());

        return true;
    }

    @Override
    public AppOrderVo getForAppOrder(AppUsingOrderDto orderDto) {
        User user = userService.getCurrentUser();
        UserWxExt userWxExt = userWxExtService.getByOpenid(user.getOpenid());
        //OrderBase orderBase = getUsingOrderByOpenid(orderDto.getSno(), userWxExt.getOpenid());
        //判断是否存在异常订单 或 支付完成的订单 ,使用中订单 ,但是小程序端
        OrderBase usingOrder = getUsingOrderByUserId(user.getId(), orderDto.getOrderNo());
        //如果不存在就返回null回去
        if (Objects.isNull(usingOrder)) {
            return null;
        }

        AppOrderVo appOrderVo = getAppOrderVo(usingOrder);
        if (Objects.isNull(appOrderVo.getBarCode())) {
            appOrderVo.setBarCode(usingOrder.getBatterySn());
        }
        if (Objects.isNull(appOrderVo.getPayTime())) {
            appOrderVo.setPayTime(usingOrder.getRentalTime());
        }

        if (StringUtils.isEmpty(appOrderVo.getBatterySno()) || "null".equals(appOrderVo.getBatterySno())) {
            DeviceExtBattery deviceExtBattery = deviceExtBatteryService.getDeviceExtBatteryByBarCode(usingOrder.getBatterySn());
            if (Objects.nonNull(deviceExtBattery)) {
                appOrderVo.setBatterySno(deviceExtBattery.getSno());
            }

        }
        if (Objects.isNull(appOrderVo.getBatteryMac())) {
            DeviceExtBattery deviceExtBattery = deviceExtBatteryService.getDeviceExtBatteryByBarCode(usingOrder.getBatterySn());
            if (Objects.nonNull(deviceExtBattery)) {
                Device batteryDevice = deviceService.getDeviceInfoBySno(deviceExtBattery.getSno());
                if (Objects.nonNull(batteryDevice)) {
                    appOrderVo.setBatteryMac(batteryDevice.getMac());
                }
            }
        }

        if (Objects.isNull(appOrderVo.getDeviceName())) {
            appOrderVo.setDeviceName(usingOrder.getRentalCabinetName());
        }

        return appOrderVo;
    }

    private AppOrderVo getAppOrderVo(OrderBase orderBase) {
        OrderExtByQuantity orderExtByQuantity = orderExtByQuantityService.selectById(orderBase.getOrderNo());
        if (Objects.isNull(orderExtByQuantity)) {
            orderExtByQuantity = new OrderExtByQuantity();
            orderExtByQuantity.setUnit("天");
            orderExtByQuantity.setQuantity(1d);
//            LeaseException.throwSystemException(LeaseExceEnums.ORDER_EXT_QUANTITY_NOT_EXIST);
        }

        AppOrderVo appOrderVo = new AppOrderVo();
        appOrderVo.setSno(orderBase.getSno());

        appOrderVo.setPayTime(orderBase.getPayTime());
        //appOrderVo.setUnit(orderExtByQuantity.getUnit());
        appOrderVo.setCtime(orderBase.getCtime());
        appOrderVo.setOrderNo(orderBase.getOrderNo());

        appOrderVo.setStatusCode(orderBase.getOrderStatus());
        appOrderVo.setBarCode(orderBase.getBatterySn());
        String status = OrderStatus.getOrderStatus(orderBase.getOrderStatus()).getMsg();
        appOrderVo.setStatus(status);
        //增加支付方式信息
        Integer payTypeCode = orderBase.getPayType();
        String paytype = PayType.getPayType(payTypeCode).getName();
        appOrderVo.setPaytype(paytype);
        //增加设备站点信息，设备地点信息
        Device device = deviceService.selectById(orderBase.getSno());
        if (!ParamUtil.isNullOrEmptyOrZero(device)) {
            appOrderVo.setAddress(orderBase.getLaunchAreaName() == null ? device.getLaunchAreaName() : orderBase.getLaunchAreaName());
            appOrderVo.setDeviceName(device.getName());
        }

        DmsBattery dmsBattery = dmsBatteryService.getBatteryByBarcode(orderBase.getBatterySn());
        if (dmsBattery != null) {
            appOrderVo.setBarCode(dmsBattery.getBarCode());
            if (Objects.nonNull(dmsBattery.getMac())) {
                if (Objects.nonNull(dmsBattery.getOnlineStatus())) {
                    appOrderVo.setBatteryOnlineStatus(dmsBattery.getOnlineStatus());
                }else{
                    appOrderVo.setBatteryOnlineStatus(2);
                }
                JSONObject jsonObjectBattery = dmsBatteryService.getBatteryInfoByGiz(dmsBattery.getMac());
                if(jsonObjectBattery!=null){
                    appOrderVo.setBatterySoc(jsonObjectBattery.getInteger("battery_soc"));
                }
                appOrderVo.setBatteryMac(dmsBattery.getMac());
            }
        }
        return appOrderVo;
    }

    @Override
    public List<AppOrderVo> getForAppOrderList(AppOrderListDto listDto) {

        EntityWrapper<OrderBase> entityWrapper = new EntityWrapper<>();
        User user = listDto.getUser();
        entityWrapper.eq("user_id", user.getId())
                .eq("order_status", OrderStatus.USING.getCode());
        List<OrderBase> list = selectList(entityWrapper);
        List<AppOrderVo> appOrderVoList = new ArrayList<>();

        list.forEach(item -> {
            appOrderVoList.add(getAppOrderVo(item));
        });
        return appOrderVoList;
    }

    public AppOrderDetailVo getOrderDetailForApp(String orderNo) {
        if (StringUtils.isBlank(orderNo)) {
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        OrderBase orderBase = selectById(orderNo);
        if (Objects.isNull(orderBase)) {
            loggerOrder.error("====订单{}不存在====", orderBase.getOrderNo());
            LeaseException.throwSystemException(LeaseExceEnums.ENTITY_NOT_EXISTS);
        }
        Device device = deviceService.selectById(orderBase.getSno());
        if (Objects.isNull(device)) {
            loggerOrder.error("====订单{}关联的设备{}不存在====", orderBase.getOrderNo(), orderBase.getSno());
            LeaseException.throwSystemException(LeaseExceEnums.ENTITY_NOT_EXISTS);
        }
        User user = userService.getUserByIdOrOpenidOrMobile(orderBase.getUserId() + "");
        if (Objects.isNull(user)) {
            loggerOrder.error("====订单{}关联的用户{}不存在===", orderBase.getOrderNo(), orderBase.getUserId());
            LeaseException.throwSystemException(LeaseExceEnums.ENTITY_NOT_EXISTS);
        }

        Operator operator = operatorService.getOperatorByAccountId(orderBase.getSysUserId());
        if (Objects.isNull(operator)) {
            loggerOrder.error("====订单{}关联的运营商sysAccountId:{}不存在====", orderBase.getOrderNo(), orderBase.getSysUserId());
            LeaseException.throwSystemException(LeaseExceEnums.ENTITY_NOT_EXISTS);
        }

        // ProductServiceMode serviceMode = productServiceModeService.selectById(orderBase.getServiceModeId());
        // if (Objects.isNull(serviceMode)) {
        //     loggerOrder.error("====订单{}关联的收费模式{}不存在====", orderBase.getOrderNo(), orderBase.getServiceModeDetailId());
        //     LeaseException.throwSystemException(LeaseExceEnums.ENTITY_NOT_EXISTS);
        // }
        // double price = productServiceDetailService.getMinPrice(serviceMode.getServiceTypeId());
        // double amount = orderBase.getAmount();
        // double num = new BigDecimal((amount/price)).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();

        //只需要列出下单的时候的收费情况
        OrderExtByQuantity orderExtByQuantity = orderExtByQuantityService.selectById(orderNo);
        ProductServiceDetail serviceDetail = new ProductServiceDetail();
        if (orderExtByQuantity != null) {
            serviceDetail.setUnit(orderExtByQuantity.getUnit());
            serviceDetail.setNum(orderExtByQuantity.getQuantity());
            serviceDetail.setPrice(orderExtByQuantity.getPrice());
            serviceDetail.setServiceType(orderExtByQuantity.getServiceType());
        }
        AppOrderDetailVo appOrderDetailVo = new AppOrderDetailVo();
        appOrderDetailVo.setCtime(orderBase.getCtime());
        appOrderDetailVo.setPayTime(orderBase.getPayTime());
        appOrderDetailVo.setPayType(PayType.getName(orderBase.getPayType()));
        appOrderDetailVo.setServiceName(orderBase.getServiceModeName());
        appOrderDetailVo.setServiceId(orderBase.getServiceModeId());
        appOrderDetailVo.setMoney(orderBase.getAmount());
        appOrderDetailVo.setCardDiscount(orderBase.getCardDiscount());
        appOrderDetailVo.setOrderNo(orderNo);
        if (StringUtils.isBlank(user.getNickname())) {
            appOrderDetailVo.setUsername(user.getUsername());
        } else {
            appOrderDetailVo.setUsername(user.getNickname());
        }
        appOrderDetailVo.setMac(device.getMac());
        appOrderDetailVo.setSno(device.getSno());
        appOrderDetailVo.setDeviceName(device.getName());
        appOrderDetailVo.setLaunchName(orderBase.getLaunchAreaName() == null ? device.getLaunchAreaName() : orderBase.getLaunchAreaName());
        appOrderDetailVo.setOperatorName(operator.getName());
        appOrderDetailVo.setServiceDetail(new ProductServiceModeDetailForAppDto(serviceDetail));
        appOrderDetailVo.setUnit(serviceDetail.getUnit());
        appOrderDetailVo.setDuration(serviceDetail.getNum());
        appOrderDetailVo.setStatusCode(orderBase.getOrderStatus());
        appOrderDetailVo.setStatus(OrderStatus.getMsg(orderBase.getOrderStatus()));

        OrderExtCabinet orderExtCabinet = orderExtCabinetService.selectById(orderBase.getOrderNo());
        if (orderExtCabinet != null) {
            appOrderDetailVo.setBatterySno(orderExtCabinet.getBatterySno());
            DeviceExtBatteryDto batteryDto = deviceExtBatteryDao.detail(orderExtCabinet.getBatterySno());
            if (batteryDto != null) {
                appOrderDetailVo.setBatteryMac(batteryDto.getMac());
                appOrderDetailVo.setBarCode(batteryDto.getBarCode());
                appOrderDetailVo.setBatteryOnlineStatus(batteryDto.getOnlineStatus());
            }
        }

        return appOrderDetailVo;
    }

    @Override
    public void checkNeedClockCorrect(Device device, String productKey) {
        if (Objects.isNull(device)) {
            if (loggerOrder.isDebugEnabled()) {
                loggerOrder.debug("===checkNeedClockCorrect==设备不存在");
            }
            return;
        }
        //使用中订单
        OrderBase orderBase = getDeviceLastUsingOrder(device.getSno());
        if (Objects.isNull(orderBase)) {
            if (loggerOrder.isDebugEnabled()) {
                loggerOrder.debug("====设备{}不存在正在使用中的订单====", device.getSno());
            }
            orderBase = getDeviceLastOrderByStatus(device.getSno(), OrderStatus.PAYED.getCode());
            if (Objects.isNull(orderBase)) {
                loggerOrder.debug("====设备{}不存在支付完成的订单,不执行时钟校准====", device.getSno());
                return;
            }
        }
        //订单的收费模式
        ProductServiceMode serviceMode = productServiceModeService.selectById(orderBase.getServiceModeId());
        if (Objects.isNull(serviceMode)) {
            if (loggerOrder.isDebugEnabled()) {
                loggerOrder.debug("====设备{}的订单{}的收费模式{}不存在====", device.getSno(), orderBase.getOrderNo(), orderBase.getServiceModeId());
            }
            return;
        }
        //收费模式的收费指令
        ProductCommandConfig commandConfig = productCommandConfigService.selectById(serviceMode.getServiceTypeId());
        if (Objects.isNull(commandConfig)) {
            if (loggerOrder.isDebugEnabled()) {
                loggerOrder.debug("====设备{}的订单{}的收费模式{}的收费指令{}不存在====", device.getSno(), orderBase.getOrderNo(), orderBase.getServiceModeId(), serviceMode.getServiceTypeId());
            }
            return;
        }
        //收费指令是否需要时钟校准
        if (!commandConfig.getIsClockCorrect().equals(BooleanEnum.TRUE.getCode())) {
            if (loggerOrder.isDebugEnabled()) {
                loggerOrder.debug("====设备{}的订单{}的收费模式{}的收费指令{}不需要时钟校准功能====", device.getSno(), orderBase.getOrderNo(), orderBase.getServiceModeId(), serviceMode.getServiceTypeId());
            }
            return;
        }

        redisService.cacheNeedClockCorrectDevice(productKey, device.getMac());


    }

    @Override
    public boolean handleNeedClockCorrect(String productKey, Device device, JSONObject realTimeData) {

        //使用中订单
        OrderBase orderBase = getDeviceLastUsingOrder(device.getSno());
        if (Objects.isNull(orderBase)) {
            if (loggerOrder.isDebugEnabled()) {
                loggerOrder.debug("====设备{}不存在正在使用中的订单====", device.getSno());
            }
            orderBase = getDeviceLastOrderByStatus(device.getSno(), OrderStatus.PAYED.getCode());
            if (Objects.isNull(orderBase)) {
                loggerOrder.debug("====设备{}不存在支付完成的订单,不执行时钟校准====", device.getSno());
                return false;
            }
        }

        //订单的收费模式
        ProductServiceMode serviceMode = productServiceModeService.selectById(orderBase.getServiceModeId());
        if (Objects.isNull(serviceMode)) {
            if (loggerOrder.isDebugEnabled()) {
                loggerOrder.debug("====设备{}的订单{}的收费模式{}不存在====", device.getSno(), orderBase.getOrderNo(), orderBase.getServiceModeId());
            }
            return false;
        }

        if (Objects.isNull(serviceMode)) {
            if (loggerOrder.isDebugEnabled()) {
                loggerOrder.debug("====设备{}的订单{}的收费模式{}不存在====", device.getSno(), orderBase.getOrderNo(), orderBase.getServiceModeId());
            }
            return false;
        }
        //收费模式的收费指令
        ProductCommandConfig commandConfig = productCommandConfigService.selectById(serviceMode.getServiceTypeId());
        if (Objects.isNull(commandConfig)) {
            if (loggerOrder.isDebugEnabled()) {
                loggerOrder.debug("====设备{}的订单{}的收费模式{}的收费指令{}不存在====", device.getSno(), orderBase.getOrderNo(), orderBase.getServiceModeId(), serviceMode.getServiceTypeId());
            }
            return false;
        }

        //订单使用中的状态流
        OrderStatusFlow orderStatusFlow = orderStatusFlowService.selectOne(new EntityWrapper<OrderStatusFlow>().eq("order_no", orderBase.getOrderNo()).eq("now_status", OrderStatus.USING.getCode()));
        if (Objects.isNull(orderStatusFlow)) {
            if (loggerOrder.isDebugEnabled()) {
                loggerOrder.debug("====设备{}的订单{}的使用中时间未找到====", device.getSno(), orderBase.getOrderNo());
            }
            return false;
        }

        JSONObject orderCommand = JSONObject.parseObject(orderBase.getCommand());
        if (!orderCommand.containsKey(commandConfig.getClockCorrectDatapoint())) {
            loggerOrder.warn("====设备{}的订单{}的指令{}中不包含时钟校准的数据点{}====", device.getSno(), orderBase.getOrderNo(), orderBase.getCommand(), commandConfig.getClockCorrectDatapoint());
            return false;
        }

        Double diffMinutes = (double) (System.currentTimeMillis() - orderStatusFlow.getCtime().getTime()) / (1000 * 60);

        //未配置数据点换算值,默认设置为1
        if (Objects.isNull(commandConfig.getCalculateValue()) || commandConfig.getCalculateValue() == 0) {
            commandConfig.setCalculateValue(1);
        }
        //未配置校准的误差范围,默认值设置为0
        if (Objects.isNull(commandConfig.getErrorRange())) {
            commandConfig.setErrorRange(0);
        }

        loggerOrder.debug("=====设备{}的收费模式有时钟校准的需求,根据订单{}获取购买时指令{}===", device.getMac(), orderBase.getOrderNo(), orderCommand.toJSONString());
        if (realTimeData.containsKey(commandConfig.getClockCorrectDatapoint())) {
            Double lastRemainTime = realTimeData.getDouble(commandConfig.getClockCorrectDatapoint());
            Double maxRangeValue = lastRemainTime * commandConfig.getCalculateValue() + commandConfig.getErrorRange();
            Double minRangeValue = lastRemainTime * commandConfig.getCalculateValue() - commandConfig.getErrorRange();

            Double sendValue = (orderCommand.getDouble(commandConfig.getClockCorrectDatapoint()) * commandConfig.getCalculateValue() - diffMinutes) / commandConfig.getCalculateValue();
            sendValue = Math.ceil(sendValue);
            if (sendValue.equals(lastRemainTime)) {
                loggerOrder.debug("=====设备{}的收费校准就按出来的值{}与设备上报的值{}相同,不用执行命令下发=====", device.getMac(), sendValue, lastRemainTime);
                redisService.deleteNeedClockCorrectDevice(productKey, device.getMac());
                return false;
            }

            if (diffMinutes >= maxRangeValue || diffMinutes <= minRangeValue) {
                if (sendValue <= 0) {
                    redisService.deleteNeedClockCorrectDevice(productKey, device.getMac());
                    return false;
                }
                orderCommand.put(commandConfig.getClockCorrectDatapoint(), sendValue);
                loggerOrder.debug("=====设备{}下发指令{}====", device.getMac(), orderCommand.toJSONString());
                if (deviceService.remoteDeviceControl(device.getSno(), orderCommand)) {
                    redisService.deleteNeedClockCorrectDevice(productKey, device.getMac());
                    return true;
                }
            } else {
                loggerOrder.debug("====设备{}上报的数据点值为{}与计算误差值{}计算后的返回不在实时时间{}范围内,不执行时钟校准", device.getMac(), lastRemainTime, commandConfig.getErrorRange(), diffMinutes);
                redisService.deleteNeedClockCorrectDevice(productKey, device.getMac());
                return false;
            }
        } else {
            loggerOrder.debug("====设备{}有时钟校准订单{},但此次上报内容{}中未包含校准数据点{},此次上报忽略====", device.getMac(), orderBase.getOrderNo(), realTimeData.toJSONString(), commandConfig.getClockCorrectDatapoint());
        }

        return false;
    }

    @Override
    public void handleAbnormalOrder(OrderBase orderBase, OrderAbnormalReason reason) {
        orderBase.setAbnormalReason(reason.getCode());
        updateOrderStatusAndHandle(orderBase, OrderStatus.ABNORMAL.getCode());
    }

    @Override
    public void updateAmountByCardDiscount(String orderNo, String cardId, String cardCode, BigDecimal cardDiscount) {
        int rows = baseMapper.updateAmountByCardDiscount(orderNo, cardId, cardCode, cardDiscount);
        if (rows == 0) {
            LeaseException.throwSystemException(LeaseExceEnums.OPERATION_FAIL);
        }
    }

    @Override
    @Transactional
    public void removeCardDiscount(OrderBase orderBase) {
        loggerOrder.info("order {} remove card discount cardId {} code {}", orderBase.getSno(), orderBase.getCardId(), orderBase.getCardCode());
        int rows = baseMapper.updateByRemovingCardDiscount(orderBase.getOrderNo());
        if (rows > 0) {
            cardService.rollbackCardConsumption(orderBase);
            orderBase.setCardId(null);
            orderBase.setCardCode(null);
            orderBase.setCardDiscount(null);
        }
    }

    @Override
    public List<OrderBatteryBase> getDeviceBatteryList(Integer orderStatus) {
        return baseMapper.getDeviceBatteryList(orderStatus);
    }


    /**
     * 用户【借，换，还】订单操作之前检查设备的情况是否满足借用的条件
     */
    private void checkCabinetDeviceStatusForOrder(Device device, User currentUser) {

        if (device == null) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }

        //增加专属柜判断
        String exclusive = device.getExclusive();
        if(org.apache.commons.lang3.StringUtils.isNotEmpty(exclusive)){
            boolean result = true;
            String[] companyIds = exclusive.split(",");

            Company company = null;
            for(String companyId:companyIds){
                EntityWrapper<Company> wrapper = new EntityWrapper<>();
                wrapper.eq("id", Integer.valueOf(companyId)).eq("is_deleted", false);
                company = companyService.selectOne(wrapper);
                if(Objects.nonNull(company)){
                    break;
                }
            }

            //专属柜企业不存在，不存在专属
            if(Objects.isNull(company)){
                result = false;
            }else{
                CompanyUser companyUser = companyUserService.selectOne(new EntityWrapper<CompanyUser>()
                        .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                        .eq("user_id", currentUser.getId()));
                if(Objects.nonNull(companyUser)){
                    for(String companyId:companyIds){
                        if(Integer.valueOf(companyId)==companyUser.getCompanyId()){
                            result = false;
                            break;
                        }
                    }
                }
            }

            if(result){
                LeaseException.throwSystemException(LeaseExceEnums.EXCLUSIVE_DEVICE, "骑士您好！本站为"+company.getCompanyName()+"专属换电柜，请在地图查看离您最近的站点，前往使用");
            }
        }

        String userIdStr = redisService.getcacheCabinetCtrlUser(device.getMac());
        if (Objects.isNull(userIdStr)) {
            redisService.cacheCabinetCtrlUser(device.getMac(), currentUser.getId());
        } else {
            if (!userIdStr.equals(currentUser.getId() + "")) {
                LeaseException.throwSystemException(LeaseExceEnums.QSHD_CABINET_USING);
            }

        }

        if (DeviceStatus.OFFLINE.getCode().equals(device.getOnlineStatus())) {//判断设备上报的工作状态是否为空闲，否则提示设备非空闲
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_OFFLINE);
        }

        if (!DeviceStatus.FREE.getCode().equals(device.getWorkStatus())) {//判断设备上报的工作状态是否为空闲，否则提示设备非空闲
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_NOT_FREE);
        }


        if (device.getLock()) {//多次异常后锁定设备，即柜子不可用
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_LOCKED);
        }
    }

    /**
     * @Author fuzball
     * @Description 校验netty归还电池成功后，能否再下发借指令
     * @Date 2019/12/16 16:19
     * @Param  currentUser
     * @Param  launchAreaId
     * @return 布尔型
     **/
    private boolean checkUserOrderUsingForBorrowOrder(User currentUser, Device cabinetDevice) {
        if (UserStatus.BLACK.getCode().equals(currentUser.getStatus())) {
            return false;
        }
        //检测设备地区，检测收费管理规则，单电还是双电，统计使用中订单数比较
        DeviceLaunchArea area = deviceLaunchAreaService.selectById(cabinetDevice.getLaunchAreaId());
        if(Objects.isNull(area)){
            loggerOrder.error("校验netty归还电池成功后,查询站点{}城市为空",cabinetDevice.getName());
            return false;
        }
        FeeStandard feeStandard = feeStandardService.selectOne(new EntityWrapper<FeeStandard>()
                .eq("city", area.getCity()));
//        FeeStandardDto feeStandardDto = feeStandardService.detail(area.getProvince(), area.getCity());
        if(Objects.isNull(feeStandard)){
            loggerOrder.error("校验netty归还电池成功后,查询{}{}地区收费为空",area.getProvince(), area.getCity());
            return false;
        }
        EntityWrapper<OrderBase> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("user_id", currentUser.getId())
                .eq("order_status", OrderStatus.USING.getCode());
        List<OrderBase> list = selectList(entityWrapper);
        if (feeStandard.getServiceType().equals(OrderServiceType.WORK_ORDER_MESSAGE.getCode())) {
            //单电
            if (list.size() > OrderServiceType.WORK_ORDER_MESSAGE.getCode()) {
                loggerOrder.error("超过单电订单使用数:{}",list.size());
                return false;
            }
        } else if (feeStandard.getServiceType().equals(OrderServiceType.DEVICE_MESSAGE.getCode())) {
            if (list.size() > OrderServiceType.DEVICE_MESSAGE.getCode()) {
                loggerOrder.error("超过双电订单使用数:{}",list.size());
                return false;
            }
        }
        if (UserStatus.BLACK.getCode().equals(currentUser.getStatus())) {
            loggerOrder.error("借电失败，用户在黑名单：{}，{}",currentUser.getId(),currentUser.getMobile());
            LeaseException.throwSystemException(LeaseExceEnums.USER_IN_BLACK);
        }
        return true;
    }

    private void checkUserOrderUsingListForBorrowOrder(User currentUser, Device device) {
        if (UserStatus.BLACK.getCode().equals(currentUser.getStatus())) {
            LeaseException.throwSystemException(LeaseExceEnums.USER_IN_BLACK);
        }
        //检测设备地区，检测收费管理规则，单电还是双电，统计使用中订单数比较
        DeviceLaunchArea area = deviceLaunchAreaService.selectById(device.getLaunchAreaId());
        FeeStandardDto feeStandardDto = feeStandardService.detail(area.getProvince(), area.getCity());
        EntityWrapper<OrderBase> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("user_id", currentUser.getId())
                .eq("order_status", OrderStatus.USING.getCode());
        List<OrderBase> list = selectList(entityWrapper);
        if (feeStandardDto.getServiceType().equals(OrderServiceType.WORK_ORDER_MESSAGE.getCode())) {
            //单电
            if (list.size() > OrderServiceType.WORK_ORDER_MESSAGE.getCode()) {
                LeaseException.throwSystemException(LeaseExceEnums.ORDER_IN_USING_REPEAT_FOR_APP);
            }
        } else if (feeStandardDto.getServiceType().equals(OrderServiceType.DEVICE_MESSAGE.getCode())) {
            if (list.size() > OrderServiceType.DEVICE_MESSAGE.getCode()) {
                LeaseException.throwSystemException(LeaseExceEnums.ORDER_IN_USING_MULTIPLE_REPEAT_FOR_APP);
            }
        }
    }

    private void checkUserOrderStatusForBorrowOrder(User currentUser) {

        OrderBase orderBaseToErr = orderBaseService.getUsingOrderByUserId(currentUser.getId());
        if (orderBaseToErr != null) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_IN_USING_REPEAT_FOR_APP);
        }

        if (UserStatus.BLACK.getCode().equals(currentUser.getStatus())) {
            LeaseException.throwSystemException(LeaseExceEnums.USER_IN_BLACK);
        }
    }

    private OrderBase checkUserOrderStatusForChangeOrder(Device cabinetDevice, User currentUser,String orderNo) {

        OrderBase usingOrder = orderBaseService.getUsingOrderByUserId(currentUser.getId(),orderNo);
        if (usingOrder == null) {
            loggerOrder.warn("【骑士换电】usingOrder订单查询为空，条件user_id:{}，进行 归还 操作，充电柜mac：{}", currentUser.getId(), cabinetDevice.getMac());
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
        }

        //换电或还电时，判断柜子城市和借电柜子城市一致
        Device device = deviceService.selectById(usingOrder.getSno());
        if(Objects.nonNull(device)){
            DeviceLaunchArea cabinetDeviceArea = deviceLaunchAreaService.selectById(cabinetDevice.getLaunchAreaId());
            DeviceLaunchArea deviceArea = deviceLaunchAreaService.selectById(device.getLaunchAreaId());
            if(Objects.nonNull(cabinetDeviceArea) && Objects.nonNull(deviceArea)){
                if(!cabinetDeviceArea.getCity().equals(deviceArea.getCity())){
                    LeaseException.throwSystemException(LeaseExceEnums.CITY_NOT_MATCH, "\""+deviceArea.getCity()+"\"请到该城市操作");
                }
            }
        }

        /*if (UserStatus.BLACK.getCode().equals(currentUser.getStatus())) {
            LeaseException.throwSystemException(LeaseExceEnums.USER_IN_BLACK);
        }*/

        return usingOrder;
    }


    @Override
    public AppOrderVo borrowOrderOnCabinet2(Device cabinetDevice, User currentUser, Integer fromType) {
        if (Objects.nonNull(cabinetDevice)) {
            loggerOrder.info("收到用户:{}在2.0柜子{}操作【借】电业务操作请求", currentUser.getNickname(), cabinetDevice.getName());
            if ("v1".equals(cabinetDevice.getHwVer())) {
                LeaseException.throwSystemException(LeaseExceEnums.INTERFACE_REQUST_ERRORS);
            }
        }
        checkCabinetDeviceStatusForOrder(cabinetDevice, currentUser);
        deviceService.checkCabinet2DoorCodingStatus(cabinetDevice.getMac());
        deviceExtCabinetService.checkAvail(cabinetDevice.getMac(), BoliweiCtrlAParam.CTRL_TYPE_BORROW);
        //检测用户单电，还是多电，是否有使用中的订单
        checkUserOrderUsingListForBorrowOrder(currentUser, cabinetDevice);
        userWalletService.checkValidDepositeAndTimePackageOrder(currentUser, cabinetDevice);

        OrderBase orderBase = createOrderBase(cabinetDevice, currentUser);

        RemoteControllerAndrCabinetDto remoteControllerAndrCabinetDto = new RemoteControllerAndrCabinetDto();
        remoteControllerAndrCabinetDto.setCabinetAndrProtocolType(CabinetAndrProtocolType.SEND_BORROW.getType());
        remoteControllerAndrCabinetDto.setOrderBase(orderBase);
        orderBase.setOrderType(OrderType.SWEEP_CODE_BORROW.getCode());
        orderBase.setOrderStatus(OrderStatus.USING.getCode());
        orderBase.setFromType(fromType);
        updateById(orderBase);
        if (boliweiCtrlService.remoteControllerAndrCabinet(cabinetDevice, remoteControllerAndrCabinetDto)) {
            loggerOrder.error("===给2.0 柜子{}下借订单指令成功====", cabinetDevice.getMac());
        } else {
            loggerOrder.info("【骑士换电】给2.0柜子设备{}发送借电订单，云端返回失败！！！", cabinetDevice.getMac());
            LeaseException.throwSystemException(LeaseExceEnums.SEND_CMD_FAIL);
        }

        AppOrderVo appOrderVo = new AppOrderVo();
        appOrderVo.setOrderNo(orderBase.getOrderNo());
        appOrderVo.setSno(cabinetDevice.getSno());
        Integer id = cabinetDevice.getAgentId();
        if (Objects.nonNull(id)) {
            orderBase.setAgentId(id);
        }
        loggerOrder.info("【骑士换电】用户{}给设备{}发送借电订单{}appTodev【借】", currentUser.getId(), cabinetDevice.getMac(), appOrderVo.getOrderNo());

        //插入代理商绑定关系
        Boolean aBoolean = userAgentService.userBindAgent(currentUser.getId(), cabinetDevice);
        if(aBoolean){
            addAgentBill(currentUser.getId());
        }

        return appOrderVo;
    }

    public void addAgentBill(Integer userId){
        try {
            UserWalletChargeOrder userWalletChargeOrder = userWalletChargeOrderService.selectOne(new EntityWrapper<UserWalletChargeOrder>()
                    .eq("user_id", userId)
                    .eq("wallet_type", WalletEnum.PACKAGE.getCode()).gt("fee", 0));
            if(Objects.nonNull(userWalletChargeOrder)){
                agentBillDetailService.addAgentBill(userWalletChargeOrder);
            }
        } catch (Exception e) {
            loggerOrder.error("第一次扫码，代理商添加新用户账单userId:{},异常:{}", userId, e);
        }
    }


    @Override
    public AppOrderVo borrowBatteryOnCabinet(Device cabinetDevice, User currentUser , Integer fromType) {
        if (Objects.nonNull(cabinetDevice)) {
            loggerOrder.info("收到用户:{}在1.0柜子{}操作【借】电业务操作请求", currentUser.getNickname(), cabinetDevice.getName());
            if ("v2".equals(cabinetDevice.getHwVer())) {
                LeaseException.throwSystemException(LeaseExceEnums.INTERFACE_REQUST_ERRORS);
            }
        }

        checkCabinetDeviceStatusForOrder(cabinetDevice, currentUser);
        deviceExtCabinetService.checkAvail(cabinetDevice.getMac(), BoliweiCtrlAParam.CTRL_TYPE_BORROW);
        //检测用户单电，还是多电，是否有使用中的订单
        checkUserOrderUsingListForBorrowOrder(currentUser, cabinetDevice);

        userWalletService.checkValidDepositeAndTimePackageOrder(currentUser, cabinetDevice);


        OrderBase orderBase = createOrderBase(cabinetDevice, currentUser);
        orderBase.setOrderType(OrderType.SWEEP_CODE_BORROW.getCode());
        orderBase.setOrderStatus(OrderStatus.USING.getCode());
        orderBase.setFromType(fromType);
        updateById(orderBase);
        if (boliweiCtrlService.remoteControllerForBorrow(cabinetDevice, orderBase)) {

        } else {
            loggerOrder.info("【骑士换电】给设备{}发送借电订单，云端返回失败！！！", cabinetDevice.getMac());
            LeaseException.throwSystemException(LeaseExceEnums.SEND_ORDER_CMD_FAIL);
        }

        AppOrderVo appOrderVo = new AppOrderVo();
        appOrderVo.setOrderNo(orderBase.getOrderNo());
        appOrderVo.setSno(cabinetDevice.getSno());
        Integer id = cabinetDevice.getAgentId();
        if (Objects.nonNull(id)) {
            orderBase.setAgentId(id);
        }
        loggerOrder.info("【骑士换电】用户{}给设备{}发送借电订单{}appTodev【借】", currentUser.getId(), cabinetDevice.getMac(), appOrderVo.getOrderNo());

        // 绑定代理商用户
        //插入代理商绑定关系
        Boolean aBoolean = userAgentService.userBindAgent(currentUser.getId(), cabinetDevice);
        if(aBoolean){
            addAgentBill(currentUser.getId());
        }

        return appOrderVo;
    }

    @Override
    public AppOrderVo changeBatteryOnCabinet(Device cabinetDevice, User currentUser,String orderNo,Integer fromType) {
        if (Objects.nonNull(cabinetDevice)) {
            loggerOrder.info("收到用户:{}在1.0柜子{}操作【换】电业务操作请求--->原orderNo={}", currentUser.getNickname(), cabinetDevice.getName(), orderNo);
            if ("v2".equals(cabinetDevice.getHwVer())) {
                LeaseException.throwSystemException(LeaseExceEnums.INTERFACE_REQUST_ERRORS);
            }
        }

        String resId = redisService.generateLockId(OrderBaseServiceImpl.class, orderNo);
        boolean isLock = redisService.lock(resId, true);
        if(!isLock){
            loggerOrder.error("订单号{}，获取锁失败重复提交", orderNo);
            LeaseException.throwSystemException(LeaseExceEnums.CHANGE_BATTERY_IN_USE);
        }
        loggerOrder.error("订单号{}，获取锁成功", orderNo);

        AppOrderVo appOrderVo = new AppOrderVo();
        try{
            checkCabinetDeviceStatusForOrder(cabinetDevice, currentUser);
            deviceExtCabinetService.checkAvail(cabinetDevice.getMac(), BoliweiCtrlAParam.CTRL_TYPE_EXCHANGE);
            OrderBase usingPreOrder = checkUserOrderStatusForChangeOrder(cabinetDevice, currentUser,orderNo);

            userWalletService.checkValidDepositeAndTimePackageOrder(currentUser, cabinetDevice);

            if (StringUtils.isEmpty(usingPreOrder.getBatterySn())) {
                LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS_OR_NOBATTERY);
            }

            String orderFlow = redisService.getOrderFlow(orderNo);
            if(StringUtils.isNotEmpty(orderFlow)){
                loggerOrder.error("订单号{}，获取到进行中订单", orderNo);
                LeaseException.throwSystemException(LeaseExceEnums.CHANGE_BATTERY_IN_USE);
            }else{
                OrderBase o1 = checkUserOrderStatusForChangeOrder(cabinetDevice, currentUser,orderNo);
                loggerOrder.info("再次获取订单信息:{}", o1);
                if (OrderStatus.USING.getCode() == o1.getOrderStatus()) {
                    redisService.setOrderFlow(orderNo);
                }
            }

            //先清掉订单上一次的控制状态
            redisService.deleteBoliweiCabinetCtrlState(usingPreOrder.getOrderNo());

            //为了兼容旧的订单流程到新的订单流程切换开始
            if (Objects.isNull(usingPreOrder.getBatterySn())) {
                OrderExtCabinet orderExtCabinet = orderExtCabinetService.getOrderExtCabinetByOrderNo(usingPreOrder.getOrderNo());
                if (Objects.nonNull(orderExtCabinet)) {
                    usingPreOrder.setBatterySn(orderExtCabinet.getBatteryBarCode());
                }

            }
            //为了兼容旧的订单流程到新的订单流程切换结束
            /**
             * 判断改用户是否存在未冲抵的pin 码订单记录，最近的一次使用pin 码的记录时间和使用中订单的时间进行比较
             * 如果进行中的订单时间在pin 码记录的时间后面说明用户使用pin 码之后有进行过扫码换电则下发电池sn 校验，
             * 否则换电的时候下发不用校验电池sn 的指令
             */
            boolean isSendRemand_ex = true;

            EntityWrapper<CabinetPinOrder> cabinetPinKeyEntityWrapper = new EntityWrapper<>();
            cabinetPinKeyEntityWrapper.eq("user_id", currentUser.getId())
                    .gt("ctime", usingPreOrder.getCtime())
                    .eq("is_online", 0)// 0 离线 1 在线 用户扫码的柜子是一个离线的柜子则不需要进行校验电池sn
                    .isNotNull("pinkey")
                    .isNull("qrcode_type")
                    .orderBy("ctime", false)
                    .last("limit 1");
            CabinetPinOrder last_PinOrder = cabinetPinOrderService.selectOne(cabinetPinKeyEntityWrapper);//查询上一条pinOrder
            loggerOrder.error("最后一个pin 码记录Last_PinOrder=" + last_PinOrder);

            if (Objects.nonNull(last_PinOrder)) {
                loggerOrder.info("用户{}在订单{}之后在柜子{}有领用的pin码{}记录", last_PinOrder.getUserId(), usingPreOrder.getOrderNo(), last_PinOrder.getCabinetMac(), last_PinOrder.getPinkey());
//                if (!Last_PinOrder.getIsOnline ()){//用户扫码的柜子是一个离线的柜子则不需要进行校验电池sn
                isSendRemand_ex = false;

                if (!boliweiCtrlService.remoteControllerForRemandChangeUnCheck(cabinetDevice, usingPreOrder)) {
                    loggerOrder.info("【骑士换电】给设备{}发送【换-还-不校验电池sn】指令订单{}，云端返回失败！！！", cabinetDevice.getMac(), usingPreOrder.getOrderNo());
                    LeaseException.throwSystemException(LeaseExceEnums.SEND_ORDER_CMD_FAIL);
                }

            } else {
                CabinetPinOrder cabinetPinOrder = cabinetPinOrderService.getUserAlreadyUsedLastCabinetPinCodeOrderByUserId(currentUser.getId());
                if (Objects.nonNull(cabinetPinOrder)) {
                    loggerOrder.info("用户{}存在在线pin码 {} 记录,订单号{}，pin 码状态{},是否在线:{}", currentUser.getId(), cabinetPinOrder.getPinkey(), cabinetPinOrder.getOrderNo(), DevicePinStatus.get(cabinetPinOrder.getPinStatus()).getMsg(),cabinetPinOrder.getIsOnline());
                    //if (usingPreOrder.getCtime().before(cabinetPinOrder.getCtime())) {
                    isSendRemand_ex = false;
                    if (!boliweiCtrlService.remoteControllerForRemandChange(cabinetDevice, usingPreOrder)) {
                        loggerOrder.info("【骑士换电】给设备{}发送【换-还】指令订单{}，云端返回失败！！！", cabinetDevice.getMac(), usingPreOrder.getOrderNo());
                        LeaseException.throwSystemException(LeaseExceEnums.SEND_ORDER_CMD_FAIL);
                    }
                    //}
                }
            }

            if (isSendRemand_ex) {
                if (!boliweiCtrlService.remoteControllerForRemandChange(cabinetDevice, usingPreOrder)) {
                    loggerOrder.info("【骑士换电】给设备{}发送【换-还】指令订单{}，云端返回失败！！！", cabinetDevice.getMac(), usingPreOrder.getOrderNo());
                    LeaseException.throwSystemException(LeaseExceEnums.SEND_ORDER_CMD_FAIL);
                }
            }
            loggerOrder.info("【骑士换电】用户{}给设备{}发送换->归还 是否校验：{} 指令成功,操作订单:{}", currentUser.getId(), cabinetDevice.getMac(),isSendRemand_ex, usingPreOrder.getOrderNo());

            OrderBase newCteateOrder = changeBatteryPreInitNextBorrow(cabinetDevice, currentUser, usingPreOrder);

            appOrderVo.setOrderNo(newCteateOrder.getOrderNo());
            //redisService.cacheUserPreOrderNumber(returnCabinetSno,usingPreOrder.getUserId(),usingPreOrder.getOrderNo());

            // 更新来源
            if(Objects.nonNull(newCteateOrder)){
                OrderBase updateOrder = new OrderBase();
                updateOrder.setFromType(fromType);
                updateOrder.setUtime(new Date());
                update(updateOrder,new EntityWrapper<OrderBase>().eq("order_no",newCteateOrder.getOrderNo()));
            }

        }finally {
            redisService.unlock(resId);
            loggerOrder.error("订单号{}，释放锁成功", orderNo);
        }

        return appOrderVo;
    }


    @Override
    public AppOrderVo changeBatteryOnCabinet2(Device cabinetDevice, User currentUser, String orderNo, Integer fromType) {
        if (Objects.nonNull(cabinetDevice)) {
            loggerOrder.info("收到用户:{}在2.0柜子{}操作【换】电业务操作请求-->原{}", currentUser.getNickname(), cabinetDevice.getName(), orderNo);
            if ("v1".equals(cabinetDevice.getHwVer())) {
                LeaseException.throwSystemException(LeaseExceEnums.INTERFACE_REQUST_ERRORS);
            }
        }

        String resId = redisService.generateLockId(OrderBaseServiceImpl.class, orderNo);
        boolean isLock = redisService.lock(resId, true);
        if(!isLock){
            loggerOrder.error("订单号{}，获取锁失败重复提交", orderNo);
            LeaseException.throwSystemException(LeaseExceEnums.CHANGE_BATTERY_IN_USE);
        }
        loggerOrder.error("订单号{}，获取锁成功", orderNo);

        AppOrderVo appOrderVo = new AppOrderVo();
        try{
            checkCabinetDeviceStatusForOrder(cabinetDevice, currentUser);
            deviceExtCabinetService.checkAvail(cabinetDevice.getMac(), BoliweiCtrlAParam.CTRL_TYPE_EXCHANGE);
            deviceService.checkCabinet2DoorCodingStatus(cabinetDevice.getMac());
            OrderBase usingOrder = checkUserOrderStatusForChangeOrder(cabinetDevice, currentUser,orderNo);


            userWalletService.checkValidDepositeAndTimePackageOrder(currentUser, cabinetDevice);

            if (StringUtils.isEmpty(usingOrder.getBatterySn())) {
                LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS_OR_NOBATTERY);
            }

            String orderFlow = redisService.getOrderFlow(orderNo);
            if(StringUtils.isNotEmpty(orderFlow)){
                loggerOrder.error("订单号{}，获取到进行中订单", orderNo);
                LeaseException.throwSystemException(LeaseExceEnums.CHANGE_BATTERY_IN_USE);
            }else{
                OrderBase o1 = checkUserOrderStatusForChangeOrder(cabinetDevice, currentUser,orderNo);
                loggerOrder.info("再次获取订单信息:{}", o1);
                if (OrderStatus.USING.getCode() == o1.getOrderStatus()) {
                    redisService.setOrderFlow(orderNo);
                }
            }

            //先清掉订单上一次的控制状态
            redisService.deleteBoliweiCabinetCtrlState(usingOrder.getOrderNo());


            /**
             * 判断改用户是否存在未冲抵的pin 码订单记录，最近的一次使用pin 码的记录时间和使用中订单的时间进行比较
             * 如果进行中的订单时间在pin 码记录的时间后面说明用户使用pin 码之后有进行过扫码换电则下发电池sn 校验，
             * 否则换电的时候下发不用校验电池sn 的指令
             */
            boolean isSendRemand_ex = true;


            EntityWrapper<CabinetPinOrder> cabinetPinKeyEntityWrapper = new EntityWrapper<>();
            cabinetPinKeyEntityWrapper.eq("user_id", currentUser.getId())
                    .gt("ctime", usingOrder.getCtime())
                    .eq("is_online", 0)// 0 离线 1 在线 用户扫码的柜子是一个离线的柜子则不需要进行校验电池sn
                    .isNotNull("pinkey")
                    .isNull("qrcode_type")
                    .orderBy("ctime", false)
                    .last("limit 1");
            CabinetPinOrder Last_PinOrder = cabinetPinOrderService.selectOne(cabinetPinKeyEntityWrapper);//查询上一条pinOrder
            loggerOrder.error("最后一个pin 码记录Last_PinOrder=" + Last_PinOrder);

            if (Objects.nonNull(Last_PinOrder)) {
                loggerOrder.info("用户{}在订单{}之后在柜子{}有领用的pin码{}记录", Last_PinOrder.getUserId(), usingOrder.getOrderNo(), Last_PinOrder.getCabinetMac(), Last_PinOrder.getPinkey());
//                if (!Last_PinOrder.getIsOnline ()){//用户扫码的柜子是一个离线的柜子则不需要进行校验电池sn
                isSendRemand_ex = false;
                RemoteControllerAndrCabinetDto remoteControllerAndrCabinetDto = new RemoteControllerAndrCabinetDto();
                remoteControllerAndrCabinetDto.setCabinetAndrProtocolType(CabinetAndrProtocolType.SEND_RETURN.getType());
                remoteControllerAndrCabinetDto.setOrderBase(usingOrder);
                remoteControllerAndrCabinetDto.setEx(true);
                remoteControllerAndrCabinetDto.setReturnCheck(false);
                if (!boliweiCtrlService.remoteControllerAndrCabinet(cabinetDevice, remoteControllerAndrCabinetDto)) {
                    loggerOrder.info("【骑士换电】给2.0柜子设备{}发送【换-还-不校验电池sn】指令订单{}，云端返回失败！！！", cabinetDevice.getMac(), usingOrder.getOrderNo());
                    LeaseException.throwSystemException(LeaseExceEnums.SEND_CMD_FAIL);
                }
            } else {
                CabinetPinOrder cabinetPinOrder = cabinetPinOrderService.getUserAlreadyUsedLastCabinetPinCodeOrderByUserId(currentUser.getId());
                if (Objects.nonNull(cabinetPinOrder)) {
                    loggerOrder.info("用户{}存在在线pin 码{}记录,订单号{}，pin 码状态{},是否在线:{}", currentUser.getId(), cabinetPinOrder.getPinkey(), cabinetPinOrder.getOrderNo(), DevicePinStatus.get(cabinetPinOrder.getPinStatus()).getMsg(),cabinetPinOrder.getIsOnline());
                    //if (usingOrder.getCtime().before(cabinetPinOrder.getCtime())) {
                    isSendRemand_ex = false;
                    RemoteControllerAndrCabinetDto remoteControllerAndrCabinetDto = new RemoteControllerAndrCabinetDto();
                    remoteControllerAndrCabinetDto.setCabinetAndrProtocolType(CabinetAndrProtocolType.SEND_RETURN.getType());
                    remoteControllerAndrCabinetDto.setOrderBase(usingOrder);
                    remoteControllerAndrCabinetDto.setEx(true);
                    remoteControllerAndrCabinetDto.setReturnCheck(true);
                    if (!boliweiCtrlService.remoteControllerAndrCabinet(cabinetDevice, remoteControllerAndrCabinetDto)) {
                        loggerOrder.info("【骑士换电】给2.0柜子设备{}发送【换-还】指令订单{}，云端返回失败！！！", cabinetDevice.getMac(), usingOrder.getOrderNo());
                        LeaseException.throwSystemException(LeaseExceEnums.SEND_CMD_FAIL);
                    }

                    //}
                }
            }

            if (isSendRemand_ex) {
                RemoteControllerAndrCabinetDto remoteControllerAndrCabinetDto = new RemoteControllerAndrCabinetDto();
                remoteControllerAndrCabinetDto.setCabinetAndrProtocolType(CabinetAndrProtocolType.SEND_RETURN.getType());
                remoteControllerAndrCabinetDto.setOrderBase(usingOrder);
                remoteControllerAndrCabinetDto.setEx(true);
                remoteControllerAndrCabinetDto.setReturnCheck(true);
                if (!boliweiCtrlService.remoteControllerAndrCabinet(cabinetDevice, remoteControllerAndrCabinetDto)) {
                    loggerOrder.info("【骑士换电】给2.0柜子设备{}发送【换-还】指令订单{}，云端返回失败！！！", cabinetDevice.getMac(), usingOrder.getOrderNo());
                    LeaseException.throwSystemException(LeaseExceEnums.SEND_CMD_FAIL);
                }

            }

            loggerOrder.info("【骑士换电】用户{}给设备{}发送换->归还 是否校验：{} 指令成功,操作订单:{}", currentUser.getId(), cabinetDevice.getMac(),isSendRemand_ex, usingOrder.getOrderNo());

            OrderBase initCreateBorrowOrder = changeBatteryPreInitNextBorrow(cabinetDevice, currentUser, usingOrder);
            //redisService.cacheUserPreOrderNumber(returnCabinetSno,usingPreOrder.getUserId(),usingPreOrder.getOrderNo());
            appOrderVo.setOrderNo(initCreateBorrowOrder.getOrderNo());

            // 更新来源
            if(Objects.nonNull(initCreateBorrowOrder)){
                OrderBase updateOrder = new OrderBase();
                updateOrder.setFromType(fromType);
                updateOrder.setUtime(new Date());
                update(updateOrder,new EntityWrapper<OrderBase>().eq("order_no",initCreateBorrowOrder.getOrderNo()));
            }

        }finally {
            redisService.unlock(resId);
            loggerOrder.error("订单号{}，释放锁成功", orderNo);
        }

        return appOrderVo;
    }


    private OrderBase changeBatteryPreInitNextBorrow(Device cabinetDevice, User currentUser, OrderBase usingOrder) {
        Date nowDate = new Date();
        boolean isUpdate = false;
        OrderBase newCteateOrder = getLastCreateOrder(currentUser);//获取用户最新创建的订单
        //判断创建的订单是否为空，或者订单的renewOrderNo 是否和当前订单order_no 不匹配
        if (newCteateOrder == null) {
            //不匹配，则创建新的订单
            newCteateOrder = createOrderBase(cabinetDevice, currentUser);
        } else {
            isUpdate = true;

        }

        OrderBase forUpdate = new OrderBase();
        forUpdate.setOrderNo(newCteateOrder.getOrderNo());
        // 利用续费订单字段记录换电池时新旧订单对应的关系
        forUpdate.setRenewOrderNo(usingOrder.getOrderNo());
        Integer id = cabinetDevice.getAgentId();
        if (Objects.nonNull(id)) {
            forUpdate.setAgentId(id);
        }
        if (isUpdate) {
            forUpdate.setRentalCabinetMac(cabinetDevice.getMac());
            forUpdate.setRentalCabinetName(cabinetDevice.getName());
            forUpdate.setMac(cabinetDevice.getMac());
            forUpdate.setSno(cabinetDevice.getSno());
            forUpdate.setCtime(nowDate);
            forUpdate.setUtime(nowDate);
            forUpdate.setRentalTime(nowDate);
        }
        orderBaseService.updateById(forUpdate);

        return newCteateOrder;

    }


    @Override
    public AppOrderVo returnBatteryOnCabinet2(Device cabinetDevice, User currentUser, String orderNo) {
        if (Objects.nonNull(cabinetDevice)) {
            loggerOrder.info("收到用户:{}在2.0柜子{}操作【还】电业务操作请求-->原{}", currentUser.getNickname(), cabinetDevice.getName(), orderNo);
            if ("v1".equals(cabinetDevice.getHwVer())) {
                LeaseException.throwSystemException(LeaseExceEnums.INTERFACE_REQUST_ERRORS);
            }
        }

        String resId = redisService.generateLockId(OrderBaseServiceImpl.class, orderNo);
        boolean isLock = redisService.lock(resId, true);
        if(!isLock){
            loggerOrder.error("订单号{}，获取锁失败重复提交", orderNo);
            LeaseException.throwSystemException(LeaseExceEnums.RETURN_BATTERY_IN_USE);
        }
        loggerOrder.error("订单号{}，获取锁成功", orderNo);

        AppOrderVo appOrderVo = new AppOrderVo();
        try{
            checkCabinetDeviceStatusForOrder(cabinetDevice, currentUser);
            deviceService.checkCabinet2DoorCodingStatus(cabinetDevice.getMac());

            deviceExtCabinetService.checkAvail(cabinetDevice.getMac(), BoliweiCtrlAParam.CTRL_TYPE_REMAND);
            OrderBase usingOrder = checkUserOrderStatusForChangeOrder(cabinetDevice,currentUser,orderNo);
            //使用公共方法
//            OrderBase usingOrder = orderBaseService.getUsingOrderByUserId(currentUser.getId(),orderNo);
//            if (usingOrder == null) {
//                loggerOrder.warn("【骑士换电】usingOrder订单查询为空，条件user_id:{}，进行 归还 操作，充电柜Mac：{}", currentUser.getId(), cabinetDevice.getMac());
//                LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
//            }


            if (StringUtils.isEmpty(usingOrder.getBatterySn())) {
                LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS_OR_NOBATTERY);
            }

            redisService.deleteCacheUserPreOrderNumber(cabinetDevice.getSno(), currentUser.getId());

            //先清掉订单上一次的控制状态
            redisService.deleteBoliweiCabinetCtrlState(usingOrder.getOrderNo());

            String orderFlow = redisService.getOrderFlow(orderNo);
            if(StringUtils.isNotEmpty(orderFlow)){
                loggerOrder.error("订单号{}，获取到进行中订单", orderNo);
                LeaseException.throwSystemException(LeaseExceEnums.RETURN_BATTERY_IN_USE);
            }else{
                redisService.setOrderFlow(orderNo);
                checkUserOrderStatusForChangeOrder(cabinetDevice, currentUser,orderNo);
            }

            RemoteControllerAndrCabinetDto remoteControllerAndrCabinetDto = new RemoteControllerAndrCabinetDto();
            remoteControllerAndrCabinetDto.setCabinetAndrProtocolType(CabinetAndrProtocolType.SEND_RETURN.getType());
            remoteControllerAndrCabinetDto.setOrderBase(usingOrder);
            remoteControllerAndrCabinetDto.setReturnCheck(true);
            if (!boliweiCtrlService.remoteControllerAndrCabinet(cabinetDevice, remoteControllerAndrCabinetDto)) {
                loggerOrder.info("【骑士换电】给2.0柜子设备{}发送【还】指令，云端返回失败！！！", cabinetDevice.getMac());
                LeaseException.throwSystemException(LeaseExceEnums.SEND_CMD_FAIL);
            }
            appOrderVo.setOrderNo(usingOrder.getOrderNo());
            loggerOrder.info("【骑士换电】用户{}给设备{}下还订单{}appTodev【还】", currentUser.getId(), cabinetDevice.getMac(), usingOrder.getOrderNo());

        }finally {
            redisService.unlock(resId);
            loggerOrder.error("订单号{}，释放锁成功", orderNo);
        }


        return appOrderVo;
    }

    public OrderBase remandBatteryFinshOrder(Device cabinetDevice, User currentUser,String orderNo) {
        if (Objects.nonNull(cabinetDevice)) {
            loggerOrder.info("收到用户:{}在1.0柜子{}操作【还】电业务操作请求", currentUser.getNickname(), cabinetDevice.getName());
            if ("v2".equals(cabinetDevice.getHwVer())) {
                LeaseException.throwSystemException(LeaseExceEnums.INTERFACE_REQUST_ERRORS);
            }
        }

        String resId = redisService.generateLockId(OrderBaseServiceImpl.class, orderNo);
        boolean isLock = redisService.lock(resId, true);
        if(!isLock){
            loggerOrder.error("订单号{}，获取锁失败重复提交", orderNo);
            LeaseException.throwSystemException(LeaseExceEnums.RETURN_BATTERY_IN_USE);
        }
        loggerOrder.error("订单号{}，获取锁成功", orderNo);

        OrderBase usingOrder = null;
        try{
            checkCabinetDeviceStatusForOrder(cabinetDevice, currentUser);
            deviceExtCabinetService.checkAvail(cabinetDevice.getMac(), BoliweiCtrlAParam.CTRL_TYPE_REMAND);
            usingOrder = checkUserOrderStatusForChangeOrder(cabinetDevice,currentUser,orderNo);
            //重复判断
//            if (usingOrder == null) {
//                loggerOrder.warn("【骑士换电】usingOrder订单查询为空，条件user_id:{}，进行 归还 操作，充电柜Mac：{}", currentUser.getId(), cabinetDevice.getMac());
//                LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
//            }


            if (StringUtils.isEmpty(usingOrder.getBatterySn())) {
                LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS_OR_NOBATTERY);
            }

            redisService.deleteCacheUserPreOrderNumber(cabinetDevice.getSno(), currentUser.getId());


            //为了兼容旧的订单流程到新的订单流程切换开始
            if (Objects.isNull(usingOrder.getBatterySn())) {
                OrderExtCabinet orderExtCabinet = orderExtCabinetService.getOrderExtCabinetByOrderNo(usingOrder.getOrderNo());
                if (Objects.nonNull(orderExtCabinet)) {
                    usingOrder.setBatterySn(orderExtCabinet.getBatteryBarCode());
                }

            }
            //为了兼容旧的订单流程到新的订单流程切换结束

            //先清掉订单上一次的控制状态
            redisService.deleteBoliweiCabinetCtrlState(usingOrder.getOrderNo());

            String orderFlow = redisService.getOrderFlow(orderNo);
            if(StringUtils.isNotEmpty(orderFlow)){
                loggerOrder.error("订单号{}，获取到进行中订单", orderNo);
                LeaseException.throwSystemException(LeaseExceEnums.RETURN_BATTERY_IN_USE);
            }else{
                redisService.setOrderFlow(orderNo);
                checkUserOrderStatusForChangeOrder(cabinetDevice, currentUser,orderNo);
            }

            if (!boliweiCtrlService.remoteControllerForRemand(cabinetDevice, usingOrder)) {
                loggerOrder.info("【骑士换电】给设备{}发送【还】指令，云端返回失败！！！", cabinetDevice.getMac());
                LeaseException.throwSystemException(LeaseExceEnums.SEND_ORDER_CMD_FAIL);
            }
            loggerOrder.info("【骑士换电】用户{}给设备{}下还订单{}appTodev【还】", currentUser.getId(), cabinetDevice.getMac(), usingOrder.getOrderNo());

        }finally {
            redisService.unlock(resId);
            loggerOrder.error("订单号{}，释放锁成功", orderNo);
        }

        return usingOrder;

    }

    @Override
    public OrderBase getNextBorrowCreateOrder(String renewOrderNo, User user) {
        EntityWrapper<OrderBase> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("renew_order_no", renewOrderNo).eq("order_status", OrderStatus.INIT.getCode()).eq("user_id", user.getId());
        OrderBase orderBase = selectOne(entityWrapper);
        return orderBase;
    }

    @Override
    public OrderBase createOrderBase(Device cabinetDevice, User currentUser) {
        loggerOrder.info("新订单流程创建订单：{},{}", currentUser.getId(), currentUser.getNickname());
        OrderBase orderBase = new OrderBase();
        orderBase.setOrderNo(LeaseUtil.generateOrderNo(TradeOrderType.CONSUME.getCode()));


        orderBase.setCtime(new Date());
        orderBase.setSno(cabinetDevice.getSno());
        orderBase.setMac(cabinetDevice.getMac());
        orderBase.setOrderStatus(OrderStatus.INIT.getCode());
        orderBase.setLaunchAreaId(cabinetDevice.getLaunchAreaId());
        orderBase.setLaunchAreaName(cabinetDevice.getLaunchAreaName());
        orderBase.setUserId(currentUser.getId());
        orderBase.setUserName(currentUser.getNickname());

        if (cabinetDevice.getOwnerId() != null) {
            orderBase.setSysUserId(cabinetDevice.getOwnerId());
        } else {
            orderBase.setSysUserId(cabinetDevice.getSysUserId());
        }
        orderBase.setCommand("-");
        orderBase.setServiceModeName(cabinetDevice.getCity());

        orderBase.setRentalCabinetMac(cabinetDevice.getMac());
        orderBase.setRentalCabinetName(cabinetDevice.getName());
        orderBase.setUtime(new Date());
        orderBase.setRentalTime(new Date());
        insert(orderBase);

        return orderBase;
    }


    @Override
    public void finshOrderBySystemUser(OrderBase orderBase, SysUser sysUser, String reason) {
        OrderBase updateOrderBase = new OrderBase();
        updateOrderBase.setOrderNo(orderBase.getOrderNo());
        updateOrderBase.setOrderStatus(OrderStatus.FINISHBYSYSUSER.getCode());
        if (Objects.isNull(orderBase.getRemark()) || "null".equals(orderBase.getRemark()) || "".equals(orderBase.getRemark())) {
            updateOrderBase.setRemark("管理员" + sysUser.getUsername() + "手动结束");
        } else {
            updateOrderBase.setRemark(orderBase.getRemark() + " 管理员" + sysUser.getUsername() + "手动结束");
        }


        if (Objects.isNull(orderBase.getReturnCabinetMac())) {
            redisService.deleteCacheCabinetCtrlUser(orderBase.getRentalCabinetMac());
        } else {
            redisService.deleteCacheCabinetCtrlUser(orderBase.getReturnCabinetMac());
        }

        //计算订单时长
        Double rentalDuration = batteryLossRecordService.getRentalDuration(orderBase);
        updateOrderBase.setRentalDuration(rentalDuration);
        updateOrderBase.setUtime(new Date());
        orderBaseService.updateById(updateOrderBase);
        orderBaseService.sysUserFinshOrderBaseForWidgetAppPollingStatus(orderBase);

        String message = "管理员" + sysUser.getUsername() + "手动结束,原因:" + reason;
        orderlogService.savaCommandLog(orderBase.getOrderNo(), CommandLogType.SYS_USER_CLOSE_ORDER.getDesc(), orderBase.getMac(), null,
                orderBase.getBatterySn(), Integer.valueOf(CommandLogType.SYS_USER_CLOSE_ORDER.getType()), null, message, null, null,
                CabinetAndrProtocolFrom.BACKEND_JS.getType());

        OrderBase endOrderBase = orderBaseService.getOrderBaseByOrderNo(orderBase.getOrderNo());
        BatteryUpdateDto batteryUpdateDto = new BatteryUpdateDto();
        List<BatteryUpdateDto> mBatUpdateDtoList = new ArrayList<>();
        batteryUpdateDto.setCabinetIndex(endOrderBase.getRentalCabinetIndex());
        batteryUpdateDto.setBarCode(endOrderBase.getBatterySn());
        batteryUpdateDto.setOrderNo(endOrderBase.getOrderNo());
        batteryUpdateDto.setBatteryStatus(BatteryStatus.SERVICE_ORDER_END.getCode());
        batteryUpdateDto.setRemark("管理员" + sysUser.getUsername() + "手动结束");
        mBatUpdateDtoList.add(batteryUpdateDto);
        CabinetReportBatDto cabinetReportBatDto = new CabinetReportBatDto();
        cabinetReportBatDto.setCabinetMac(endOrderBase.getRentalCabinetMac());
        cabinetReportBatDto.setBatteryUpdateDtoList(mBatUpdateDtoList);
        boliweiCtrlService.commintBatteryWarehouse(cabinetReportBatDto);

    }

    /**
     * 恢复手动结束的订单
     *
     * @param orderBase
     */
    @Override
    public void restoreOrderBySystemUser(OrderBase orderBase, SysUser sysUser, String reason) {
        String dateTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        OrderBase updateOrderBase = new OrderBase();
        updateOrderBase.setOrderNo(orderBase.getOrderNo());
        updateOrderBase.setOrderStatus(OrderStatus.USING.getCode());
        if (Objects.isNull(orderBase.getRemark()) || "null".equals(orderBase.getRemark()) || "".equals(orderBase.getRemark())) {
            updateOrderBase.setRemark("管理员" + sysUser.getUsername() + "恢复使用");
        } else {
            updateOrderBase.setRemark(orderBase.getRemark() + " 管理员" + sysUser.getUsername() + "恢复使用");
        }
        updateOrderBase.setUtime(new Date());
        updateOrderBase.setCommand(orderBase.getCommand() + "," + dateTime + ":管理员" + sysUser.getUsername() + "恢复使用");

        if (Objects.isNull(orderBase.getReturnCabinetMac())) {
            redisService.deleteCacheCabinetCtrlUser(orderBase.getRentalCabinetMac());
        } else {
            redisService.deleteCacheCabinetCtrlUser(orderBase.getReturnCabinetMac());
        }

        //恢复订单设置订单时长为null
        updateOrderBase.setRentalDuration(null);
        orderBaseService.updateById(updateOrderBase);
        String message = "管理员" + sysUser.getUsername() + "恢复使用,原因:" + reason;
        orderlogService.savaCommandLog(orderBase.getOrderNo(), CommandLogType.SYS_USER_RESTORE_ORDER.getDesc(), orderBase.getMac(), null,
                orderBase.getBatterySn(), Integer.valueOf(CommandLogType.SYS_USER_RESTORE_ORDER.getType()), null, message, null, null,
                CabinetAndrProtocolFrom.BACKEND_JS.getType());

        OrderBase endOrderBase = orderBaseService.getOrderBaseByOrderNo(orderBase.getOrderNo());
        BatteryUpdateDto batteryUpdateDto = new BatteryUpdateDto();
        List<BatteryUpdateDto> mBatUpdateDtoList = new ArrayList<>();
        batteryUpdateDto.setCabinetIndex(endOrderBase.getRentalCabinetIndex());
        batteryUpdateDto.setBarCode(endOrderBase.getBatterySn());
        batteryUpdateDto.setOrderNo(endOrderBase.getOrderNo());
        batteryUpdateDto.setBatteryStatus(BatteryStatus.SERVICE_ORDER.getCode());
        batteryUpdateDto.setRemark("管理员" + sysUser.getUsername() + "恢复使用");
        mBatUpdateDtoList.add(batteryUpdateDto);
        CabinetReportBatDto cabinetReportBatDto = new CabinetReportBatDto();
        cabinetReportBatDto.setCabinetMac(endOrderBase.getRentalCabinetMac());
        cabinetReportBatDto.setBatteryUpdateDtoList(mBatUpdateDtoList);
        boliweiCtrlService.commintBatteryWarehouse(cabinetReportBatDto);

    }

    @Override
    public OrderBase getLastCreateOrder(User currentUser) {
        EntityWrapper<OrderBase> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("order_status", OrderStatus.INIT.getCode())
                .eq("user_id", currentUser.getId())
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                .orderBy("ctime", false)
                .last(" limit 1");
        OrderBase orderBase = selectOne(entityWrapper);
        return orderBase;
    }

    @Override
    public Integer getOrderDayCount() {
        return baseMapper.getOrderDayCount();
    }

    @Override
    public Integer getOrderAllCount() {
        return baseMapper.getOrderAllCount();
    }

    @Override
    public String recordAbnormalReason(String command, String cabinetMac, Integer index, Integer resultType, String originReason, boolean isOffLine) {
        String offLine = "";
        if (isOffLine) {
            offLine = "离线结果";
        }
        String dateTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        if (BoliweiCtrlAParam.CTRL_TYPE_BORROW.equals(command)) {
            if (OrderAbnormalReason.FAILURE_BORROW_OPEN_D_LOCK.getCode().equals(resultType)) {
                originReason = originReason + "--" + dateTime + offLine + "借电:" + cabinetMac + ":" + index + "号仓门锁打开失败";
            } else if (OrderAbnormalReason.FAILURE_BORROW_OPEN_B_LOCK.getCode().equals(resultType)) {
                originReason = originReason + "--" + dateTime + offLine + "借电:" + cabinetMac + ":" + index + "号仓电池锁打开失败";
            } else if (OrderAbnormalReason.FAILURE_BORROW_BATTERY_OUT.getCode().equals(resultType)) {
                originReason = originReason + "--" + dateTime + offLine + "借电:" + cabinetMac + ":" + index + "号仓超时未取走电池";
            } else if (OrderAbnormalReason.ERROR_BORROW_NOT_CLOSE_DOOR.getCode().equals(resultType)) {
                originReason = originReason + "--" + dateTime + offLine + "借电:" + cabinetMac + ":" + index + "号仓门没有关闭";
            } else if (OrderAbnormalReason.SUCCESS_BORROW.getCode().equals(resultType)) {
                originReason = originReason + "--" + dateTime + offLine + "借电:" + cabinetMac + ":" + index + "号仓租借成功";
            } else if (OrderAbnormalReason.UNKNOW_STATUS.getCode().equals(resultType)) {
                originReason = originReason + "--" + cabinetMac + ":" + dateTime + offLine + "未知的状态";
            }
        } else if (BoliweiCtrlAParam.CTRL_TYPE_REMAND.equals(command)) {
            if (OrderAbnormalReason.FAILURE_REMAND_OPEN_D_LOCK.getCode().equals(resultType)) {
                originReason = originReason + "--" + dateTime + offLine + "还电:" + cabinetMac + ":" + index + "号仓门锁打开失败";
            } else if (OrderAbnormalReason.FAILURE_REMAND_OPEN_B_LOCK.getCode().equals(resultType)) {
                originReason = originReason + "--" + dateTime + offLine + "还电:" + cabinetMac + ":" + index + "号仓电池锁打开失败";
            } else if (OrderAbnormalReason.FAILURE_REMAND_BATTERY_IN.getCode().equals(resultType)) {
                originReason = originReason + "--" + dateTime + offLine + "还电:" + cabinetMac + ":" + index + "号仓超时未归还电池";
            } else if (OrderAbnormalReason.FAILURE_REMAND_BATTERY_CHECK.getCode().equals(resultType)) {
                originReason = originReason + "--" + dateTime + offLine + "还电:" + cabinetMac + ":" + index + "号仓插入的电池无效";
            } else if (OrderAbnormalReason.RETURN_BATTERY_SUCCESS_NOT_CLOSE_DOOR.getCode().equals(resultType)) {
                originReason = originReason + "--" + dateTime + offLine + "还电:" + cabinetMac + ":" + index + "号仓门没有关闭";
            } else if (OrderAbnormalReason.SUCCESS_REMAND.getCode().equals(resultType)) {
                originReason = originReason + "--" + dateTime + offLine + "还电:" + cabinetMac + ":" + index + "号仓归还成功";
            } else if (OrderAbnormalReason.UNKNOW_STATUS.getCode().equals(resultType)) {
                originReason = originReason + "--" + cabinetMac + ":" + dateTime + offLine + "未知的状态";
            }
        }
        if (originReason.length() >= 600) {
            originReason = originReason.substring(originReason.length() - 600, originReason.length());
        }

        return originReason;
    }

    @Override
    public OrderBase getRunOrderByBarCode(String barCode) {
        EntityWrapper<OrderBase> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("bar_sn", barCode)
                .eq("order_status", OrderStatus.USING.getCode())
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                .orderBy("ctime", false);
        OrderBase orderBase = orderBaseService.selectOne(entityWrapper);
        return orderBase;
    }


    /**
     * 小程序调用生成对应的二维码 和用户扫码二维码之后是否在柜子端消费的结果
     *
     * @param widgetQrCodeDto requestQrCodeType 0:代表借电，1:代表还电,2:代表换电，  >>>>当前项目只支持2换电！！
     * @param option          getQrCode 代表获取二维码字符串，getSanQrCodeResult 代表获取用户扫码成功与否的结果
     *                        -1 代表无此码，2代表已经领用，3 代表已经消费4 代表已失效
     * @return
     */
    @Override
    public String qrCodeOrder(WidgetQrCodeDto widgetQrCodeDto, String option) {

        //二维码换电-获取二维码禁用   2020-07-15
        loggerOrder.info("二维码换电-获取二维码");
        LeaseException.throwSystemException(LeaseExceEnums.GET_QRCODE_DISABLE);

        User currentUser = userService.getCurrentUser();
        String result = "";
        if ("getQrCode".equals(option)) {
            result = getQrCodeString(currentUser, widgetQrCodeDto);

            return result;
        } else if ("getSanQrCodeResult".equals(option)) {
            Integer resultInteger = getCabinetScanQrCodeResult(currentUser, widgetQrCodeDto);
            DevicePinStatus qrCodeOrderStats = DevicePinStatus.get(resultInteger);
            if (Objects.nonNull(qrCodeOrderStats)) {
                loggerOrder.info("用户:{}轮询二维码使用结果{}", currentUser.getNickname(), qrCodeOrderStats.getMsg());
            }

            return String.valueOf(resultInteger);  // -1 代表无此码，2代表已经领用，3 代表已经消费4 代表已失效
        }

        return "";
    }

    private String getQrCodeString(User currentUser, WidgetQrCodeDto widgetQrCodeDto) {

        if (OrderQrCodeType.EXCHANGE_CODE.getType().equals(widgetQrCodeDto.getRequestQrCodeType())) {

            Integer userId = currentUser.getId();
            String userid = redisService.getRequestQrcodeUserId(userId);
            if (StringUtils.isNotEmpty(userid)) {
                LeaseException.throwSystemException(LeaseExceEnums.TOO_MUCH_REQUEST);
            } else {
                redisService.cacheRequestQrcodeUserId(userId);
            }

            OrderBase usingOrder = getUsingOrderByUserId(currentUser.getId(), widgetQrCodeDto.getOrderNo());//因为是换电码，所以换电的前提是保证用户手中存在一个使用中的订单

            if (usingOrder == null) {//有无进行中的订单判断是产生换电码还是借电码
                loggerOrder.warn("【骑士换电】usingOrder订单查询为空，条件user_id:{}", currentUser.getId());
                LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);

            }

            if (UserStatus.BLACK.getCode().equals(currentUser.getStatus())) { //判断用户是否在黑名单，如果在黑名单不允许用户获取二维码
                LeaseException.throwSystemException(LeaseExceEnums.USER_IN_BLACK);
            }
            Device lastCabinetDevice = deviceService.getDeviceByMac(usingOrder.getMac());


            if (Objects.isNull(lastCabinetDevice)) {

                lastCabinetDevice = deviceService.getlastDeletedCabinetDeviceByMac(usingOrder.getMac());
                loggerOrder.error("旧的柜子不存在新的柜子mac是{}" + lastCabinetDevice.getMac());
            }
            userWalletService.checkValidDepositeAndTimePackageOrderByUser(currentUser, lastCabinetDevice.getProvince(), lastCabinetDevice.getCity());

            //限制预删除用户
            //判断用户是否为预删除的企业用户    2020-04-17
            CompanyUser companyUser = companyUserService.selectOne(new EntityWrapper<CompanyUser>()
                    .eq("user_id", currentUser.getId())
                    .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                    .eq("pre_deleted", 1));
            if(Objects.nonNull(companyUser)){
                loggerOrder.info("查询到用户{}为企业预删除用户，不能试用二维码换电", currentUser.getId());
                LeaseException.throwSystemException(LeaseExceEnums.PREDELETE_USER_NOT_QRCODE);
            }

            String returnBarSn = usingOrder.getBatterySn();
            if (Objects.isNull(returnBarSn) || "".equals(returnBarSn) || "null".equals(returnBarSn) || "--".equals(returnBarSn)) {
                LeaseException.throwSystemException(LeaseExceEnums.ORDER_INVALID_BARSN_CODE);
            }

            String usingOrderNo = usingOrder.getOrderNo();
//            CabinetPinOrder historyPinOrder = cabinetPinOrderService.getUserAlreadyUsedPinOrderByRetrunOrderNo (usingOrderNo);//根据用户进行中的订单号获取用户已经领用的二维码或者pin 码订单
//            CabinetPinOrder lastPinOrder = cabinetPinOrderService.getUserAlreadyUsedLastCabinetPinCodeOrderByUserId (currentUser.getId());//获取最后一个领用未能冲销的记录

            /**
             * 拉取pin 码之前判断是否已经存在用户领用的的pin 码订单记录，如果已经存在情况下，说明用户已经领用了pin 码，且柜子未能上报结果，或者用户领用了未消费
             * 需要在查询用户领用的最后一个pin 码记录，根据最后一个领用的pin 码记录的借订单号去记录下一次的还订单号
             */
//            if (Objects.nonNull (historyPinOrder)){
//
//                EntityWrapper<CabinetPinOrder> cabinetPinKeyEntityWrapper = new EntityWrapper<>();
//                cabinetPinKeyEntityWrapper.eq("user_id", currentUser.getId())
//                        .gt("ctime", historyPinOrder.getCtime())
//                        .isNotNull ("qrcode_type")
//                        .isNull ("pinkey")
//                        .orderBy("ctime", false)
//                        .last("limit 1");
//                CabinetPinOrder cabinetQrCodeOrder =cabinetPinOrderService.selectOne (cabinetPinKeyEntityWrapper);
//                if (Objects.nonNull (cabinetQrCodeOrder)){
//                    usingOrderNo = cabinetQrCodeOrder.getOrderNo ();
//                }else{
//                    usingOrderNo = historyPinOrder.getOrderNo ();
//                }
//
//            }

            boolean isCheckBarSn = true;
//            if (Objects.nonNull (lastPinOrder)){
//                if (lastPinOrder.getCtime ().after (usingOrder.getCtime ())){
//                    isCheckBarSn = false;
//                }
//            }
            CabinetPinOrder cabinetPinOrder = new CabinetPinOrder();
            Date nowDate = new Date();
            cabinetPinOrder.setOrderNo(LeaseUtil.generateOrderNo(TradeOrderType.CONSUME.getCode()));
            cabinetPinOrder.setRemandOrderNo(usingOrderNo);
            cabinetPinOrder.setCtime(nowDate);
            cabinetPinOrder.setUtime(nowDate);//更新pinirder时间
            cabinetPinOrder.setUserId(currentUser.getId());
            cabinetPinOrder.setCabinetMac(lastCabinetDevice.getMac());
            cabinetPinOrder.setCabinetName(lastCabinetDevice.getName());
            cabinetPinOrder.setUserNickname(currentUser.getNickname());//更新用户昵称
            cabinetPinOrder.setPinStatus(DevicePinStatus.ALREADYUSED.getCode());
            cabinetPinOrder.setQrCodeType(OrderQrCodeType.EXCHANGE_CODE.getType());
            cabinetPinOrderService.insert(cabinetPinOrder);

            OrderQrCodeDto orderQrCodeDto = new OrderQrCodeDto();
            orderQrCodeDto.setReturnOrderNo(usingOrderNo);
            orderQrCodeDto.setReturnBarCode(usingOrder.getBatterySn());
            orderQrCodeDto.setBorrowOrderNo(cabinetPinOrder.getOrderNo());
            orderQrCodeDto.setTs(System.currentTimeMillis());
            orderQrCodeDto.setType(cabinetPinOrder.getQrCodeType());
            orderQrCodeDto.set_return_check(isCheckBarSn);


            Gson gson = new Gson();
            String result = gson.toJson(orderQrCodeDto);
            loggerOrder.info("用户:{}获取二维码result:{}", currentUser.getNickname(), result);
            result = NettyConfig.isOpenCabinet2Encrype() ? AesCBCEncryptUtils.encrypt(AesCBCEncryptUtils.KEY, AesCBCEncryptUtils.INITVECTOR, result) : result;
            result = orderQrCodeDto.getReturnOrderNo() + "--" + result;
            return result;
        } else {
            LeaseException.throwSystemException("0001111", "功能待开发");
        }


        return "";
    }

    // -1 代表无此码，2代表已经领用，3 代表已经消费4 代表已失效
    private Integer getCabinetScanQrCodeResult(User currentUser, WidgetQrCodeDto widgetQrCodeDto) {
        if (OrderQrCodeType.EXCHANGE_CODE.getType().equals(widgetQrCodeDto.getRequestQrCodeType())) {
            CabinetPinOrder cabinetPinOrder = cabinetPinOrderService.getPinOrderByRetrunOrderNo(widgetQrCodeDto.getOrderNo(), currentUser.getId());
            if (Objects.isNull(cabinetPinOrder)) {
                loggerOrder.error("根据二维码归还订单号查找不到订单!");
                LeaseException.throwSystemException(LeaseExceEnums.ORDER_TYPE_NOT_EXIST);
            }

            if (DevicePinStatus.ALREADYUSED.getCode().equals(cabinetPinOrder.getPinStatus())) {

//            String timeStr=   redisService.getCacheCabinetQrcodeOrderStatus (widgetQrCodeDto.getReturnOrderNum ());
//            if (StringUtils.isNotEmpty (timeStr)){
//                long timeOld = Long.valueOf (timeStr);
//                long diffTime = (System.currentTimeMillis ()-timeOld)/1000;
//                if (diffTime>150){
//                    return DevicePinStatus.EXPIRED.getCode ();
//                }
//            }else{
//                redisService.cacheCabinetQrcodeOrderStatus (widgetQrCodeDto.getReturnOrderNum (),String.valueOf (System.currentTimeMillis ()));
//            }

                return DevicePinStatus.ALREADYUSED.getCode();
            } else if (DevicePinStatus.CONSUMED.getCode().equals(cabinetPinOrder.getPinStatus())) {

                return DevicePinStatus.CONSUMED.getCode();
            } else if (DevicePinStatus.EXPIRED.getCode().equals(cabinetPinOrder.getPinStatus())) {//柜子端判定二维码的是否已经失效，如果已经失效则返回已失效给到小程序
                return DevicePinStatus.EXPIRED.getCode();
            }

        }
        return -1;
    }


    @Override
    public OrderBase getUsingOrderByUserId(Integer userId) {
        EntityWrapper<OrderBase> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("order_status", OrderStatus.USING.getCode())
                .eq("user_id", userId)
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                .orderBy("ctime", false);
        List<OrderBase> list = selectList(entityWrapper);
        if (ParamUtil.isNullOrZero(list)) {//判断订单是否存在
            return null;
        }
        if (list.size() > 1) {//判断是否存在多个使用中的订单
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_IN_USING_REPEAT);
        }
        return list.get(0);
    }

    /**
     * 查询用户指定订单
     *
     * @param userId
     * @param orderNo
     * @return
     */
    @Override
    public OrderBase getUsingOrderByUserId(Integer userId, String orderNo) {
        EntityWrapper<OrderBase> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("order_status", OrderStatus.USING.getCode())
                .eq("order_no", orderNo)
                .eq("user_id", userId)
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                .orderBy("ctime", false);
        OrderBase orderBase = selectOne(entityWrapper);
        if (ParamUtil.isNullOrZero(orderBase)) {//判断订单是否存在
            return null;
        }
        return orderBase;
    }

    public void updateOrderOnProgress(String OrderNo, String sn, Integer doorNo, Integer orderResultType) {

    }

    @Override
    public String recordOrderAbnormalReason(String cabinetMac, Integer index, Integer resultType, String originReason) {
        String dateTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        switch (resultType) {
            case 1104: // SUCCESS_BORROW(1104, "租借成功"),//借成功
                originReason = originReason + "--" + dateTime + "借电:" + cabinetMac + ":" + index + "号仓借成功";
                break;
            case 2105: // SUCCESS_REMAND(2105, "归还成功"),//还成功
                originReason = originReason + "--" + dateTime + "还电:" + cabinetMac + ":" + index + "号仓还成功";
                break;
            case 7100: //FAILURE_BORROW_OPEN_D_LOCK(7100, "门锁打开失败"),//借电池过程：开门锁中出错
                originReason = originReason + "--" + dateTime + "借电:" + cabinetMac + ":" + index + "号仓门锁打开失败";
                break;
            case 7101: // FAILURE_BORROW_OPEN_B_LOCK(7101, "电池锁打开失败"),//借电池过程：开电池锁中出错
                originReason = originReason + "--" + dateTime + "借电:" + cabinetMac + ":" + index + "号仓电池锁打开失败";
                break;
            case 7102: // FAILURE_BORROW_BATTERY_OUT(7102, "超时未取走电池"),//借电池过程：没有取出电池
                originReason = originReason + "--" + dateTime + "借电:" + cabinetMac + ":" + index + "号仓超时未取走电池";
                break;
            case 7103: // ERROR_BORROW_NOT_CLOSE_DOOR(7103, "仓门没有关闭"),//借电池过程：最后没有关门
                originReason = originReason + "--" + dateTime + "借电:" + cabinetMac + ":" + index + "号仓门没有关闭";
                break;
            case 7200: // ERROR_BORROW_CHECK_DOOR_EXCEP(7200, "检测仓门时通讯异常"),//借电池过程：电柜检测仓门通讯异常
                originReason = originReason + "--" + dateTime + "借电:" + cabinetMac + ":" + index + "号仓检测仓门时通讯异常";
                break;
            case 7201: // ERROR_BORROW_CHECK_BATTERY_LOCK_EXCEP(7201, "检测电池锁时通讯异常"),//借电池过程：电柜检测电池锁时通讯异常
                originReason = originReason + "--" + dateTime + "借电:" + cabinetMac + ":" + index + "号仓检测电池锁时通讯异常";
                break;
            case 7202: //ERROR_BORROW_CHECK_BATTERY_EXIST_EXCEP(7202, "检测电池是否取走时通讯异常"),//借电池过程：电柜检测电池是否取走通讯异常
                originReason = originReason + "--" + dateTime + "借电:" + cabinetMac + ":" + index + "号仓检测电池是否取走时通讯异常";
                break;
            case 6100: //FAILURE_REMAND_OPEN_D_LOCK(6100, "门锁打开失败"),//还电池过程：开门锁中出错
                originReason = originReason + "--" + dateTime + "还电:" + cabinetMac + ":" + index + "号仓门锁打开失败";
                break;
            case 6101: //FAILURE_REMAND_OPEN_B_LOCK(6101, "电池锁打开失败"),//还电池过程：开电池锁中出错
                originReason = originReason + "--" + dateTime + "还电:" + cabinetMac + ":" + index + "号仓电池锁打开失败";
                break;
            case 6102: //FAILURE_REMAND_BATTERY_IN(6102, "超时未归还电池"),//还电池过程：没有插入电池
                originReason = originReason + "--" + dateTime + "还电:" + cabinetMac + ":" + index + "号仓超时未归还电池";
                break;
            case 6103: //FAILURE_REMAND_BATTERY_CHECK(6103, "插入的电池无效"),//还电池过程：识别电池出错
                originReason = originReason + "--" + dateTime + "还电:" + cabinetMac + ":" + index + "号仓插入的电池无效";
                break;
            case 6104: //ERROR_REMAND_NOT_CLOSE_DOOR(6104, "仓门没有关闭"),//还电池过程：最后没有关门
                originReason = originReason + "--" + dateTime + "还电:" + cabinetMac + ":" + index + "号仓仓门没有关闭";
                break;
            case 6105:
                originReason = originReason + "--" + dateTime + "还电:" + cabinetMac + ":" + index + "号仓电池锁锁电池失败";
                break;
            case 6106:
                originReason = originReason + "--" + dateTime + "还电:" + cabinetMac + ":" + index + "号仓柜子认证电池失败";
                break;

            case 6107:
                originReason = originReason + "--" + dateTime + "还电:" + cabinetMac + ":" + "无电池可借";
                break;
            case 6200: //ERROR_REMAND_CHECK_BATTERY_LOCK_EXCEP(6200, "检测电池锁时通讯异常"),//还电池过程：电柜检测电池锁时通讯异常
                originReason = originReason + "--" + dateTime + "还电:" + cabinetMac + ":" + index + "号仓检测电池锁时通讯异常";
                break;
            case 6201: //  ERROR_REMAND_CHECK_DOOR_EXCEP(6201, "检测仓门是否打开时通讯异常"),//还电池过程：电柜检测仓门是否打开通讯异常
                originReason = originReason + "--" + dateTime + "还电:" + cabinetMac + ":" + index + "号仓检测仓门是否打开时通讯异常";
                break;
            case 6202: //  ERROR_REMAND_CHECK_BATTERY_EXIST_EXCEP(6202, "检测电池是否插入时通讯异常"),//还电池过程：电柜检测电池是否插入时通讯异常
                originReason = originReason + "--" + dateTime + "还电:" + cabinetMac + ":" + index + "号仓检测电池是否插入时通讯异常";
                break;
            case 6203: //  ERROR_REMAND_CHECK_BATTERY_EXCEP(6203, "检测电池是否识别时通讯异常"),//还电池过程：电柜检测电池是否识别时通讯异常
                originReason = originReason + "--" + dateTime + "还电:" + cabinetMac + ":" + index + "号仓检测电池是否识别时通讯异常";
                break;

            case 9001: // COMMAND_TIME_OUT(9001, "指令下发超时"),//借的时候下发的指令的时间和到达柜子的时间超过5s 默认阀值异常，此时柜子不响应借指令，借订单自动结束
                originReason = originReason + "--" + dateTime + "借电:" + cabinetMac + ":" + "指令下发超时";
                break;

            case 9002: // COMMAND_TIME_OUT(9001, "指令下发超时"),//借的时候下发的指令的时间和到达柜子的时间超过5s 默认阀值异常，此时柜子不响应借指令，借订单自动结束
                originReason = originReason + "--" + dateTime + "借电:" + cabinetMac + ":" + index + "号仓无可借用的电池";
                break;
            case 9003:
                originReason = originReason + "--" + dateTime + "借电:" + cabinetMac + ":" + "柜子占用中，稍后再试";
                break;
        }

        if (originReason.length() >= 600) {
            originReason = originReason.substring(originReason.length() - 600, originReason.length());
        }

        return originReason;
    }

    @Override
    public void handOrderBase() throws IOException {
        //的到昨天的最大时刻
        Date endDayOfYesterDay = DateUtil.getEndDayOfYesterDay();
        //查询昨天以前的数据
        //的到超时订单
        List<OrderBaseOccupyDto> orderBases = orderBaseDao.batteryOccupancyList(endDayOfYesterDay);

        List<OrderBaseOccupyDto> list = new ArrayList<>();
        for (OrderBaseOccupyDto orderBase : orderBases) {
            if (orderBase.getServiceModeName().equals("--")) {
                continue;
            }

            String serviceModeName = orderBase.getServiceModeName();
            if (!orderBase.getServiceModeName().endsWith("市")) {
                serviceModeName = serviceModeName + "市";
            }
            // 验证用户是否有在使用中或未激活或已冻结的月卡.
            TimePackageOrder timePackageOrder = timePackageOrderService.selectOne(new EntityWrapper<TimePackageOrder>()
                    .eq("user_id", orderBase.getUserId())
                    .ge("active_status", 0).last("limit 1"));

//            if(timePackageOrder != null &&timePackageOrder.getValidTime() == null){
//                continue;
//            }
            if (Objects.nonNull(timePackageOrder)) {
                continue;
            }
//            if(timePackageOrder != null && timePackageOrder.getValidTime().getTime() > new Date().getTime()){
//                continue;
//            }
            Date ctime = null;
            if (timePackageOrder == null) {
//                ctime = orderBase.getCtime();
                //如果用户没有在使用中或未激活或已冻结的月卡，就获取最近的已失效的月卡有效期    2020-02-20
                TimePackageOrder timePackageOrder1 = timePackageOrderService.selectOne(new EntityWrapper<TimePackageOrder>()
                        .eq("user_id", orderBase.getUserId())
                        .eq("status", 2)
                        .eq("active_status", -1)
                        .orderBy("valid_time", false).last("limit 1"));
                if(Objects.isNull(timePackageOrder1)){
                    loggerOrder.warn("订单{}逾期扣费失败，{}用户查询不到过期月卡", orderBase.getOrderNo(), orderBase.getUserId());
                    continue;
                }
                ctime = timePackageOrder1.getValidTime();
            }
            //这段代码不会执行，已经注释掉  2020-02-20
//            else {
//                ctime = timePackageOrder.getValidTime();
//            }

            //使用小时数
            long hour = DateUtil.differentDaysByMillisecond(new Date(), ctime);
            //使用天数
            long days = DateUtil.dayDiff(ctime, new Date());


            // 扣除用户占用金额
            FeeStandard feeStandard = feeStandardService.selectOne(new EntityWrapper<FeeStandard>().eq("city", serviceModeName));

            if (Objects.nonNull(feeStandard)) {
                // 得到配置信息
                BigDecimal beFee = feeStandard.getBeOverdueFee();
                Integer beNum = feeStandard.getBeOverdueNub();
                beNum = beNum.intValue() * 24;
                //把判断条件修改成从套餐中获取
//                if (hour > 72) {
                if (hour > beNum) {
                    // 判断用户是否企业
                    User user = userService.selectById(orderBase.getUserId());
                    if(Objects.isNull(user)){
                        loggerOrder.warn("订单{}逾期扣费失败，查询不到用户{}", orderBase.getOrderNo(), orderBase.getUserId());
                        continue;
                    }
                    // 每日占用扣除金额
                    Double daily = 8.0;
//                    FeeStandard feeStandard1 = feeStandardService.selectOne(new EntityWrapper<FeeStandard>().eq("ctiy",serviceModeName));
//                    if(Objects.nonNull(feeStandard1)){
                    if (Objects.nonNull(feeStandard.getBeOverdueFee())) {
                        daily = feeStandard.getBeOverdueFee().doubleValue();
                    }
//                    }
                    // 非企业用户
                    if (user.getCompanyId().equals(0)) {
                        UserWallet userWallet = userWalletService.selectOne(new EntityWrapper<UserWallet>()
                                .eq("user_id", user.getId())
                                .eq("wallet_type", WalletEnum.DEPOSIT.getCode())
                                .like("city", serviceModeName)
                                .last("limit 1"));

                        //记录押金扣费
                        if (Objects.nonNull(userWallet) && Objects.nonNull(userWallet.getMoney())) {
                            //逾期扣除暂时暂停

                            //押金金额小于0就不再扣除   2020-05-08
                            if(userWallet.getMoney() > 0){
                                Double money = userWallet.getMoney() - daily;
                                money = money<0 ? 0d : money;
                                userWallet.setMoney(money);
                                userWalletService.updateById(userWallet);
                            }

                            //记录逾期天数
                            UserWalletChargeOrder userWalletChargeOrder = userWalletChargeOrderService.selectOne(new EntityWrapper<UserWalletChargeOrder>().eq("user_id", user.getId())
                                    .eq("wallet_type", WalletEnum.DEPOSIT.getCode())
                                    .like("city", serviceModeName)
                                    .eq("status", 5)
                                    .gt("fee", 0)
                                    .orderBy("pay_time", false)
                                    .last("limit 1"));
                            if(Objects.nonNull(userWalletChargeOrder)){
                                Integer overdueDay = userWalletChargeOrder.getOverdueDay();
                                if(Objects.nonNull(overdueDay)){
                                    userWalletChargeOrder.setOverdueDay(overdueDay + 1);
                                } else {
                                    userWalletChargeOrder.setOverdueDay(1);
                                }
                                userWalletChargeOrder.setUtime(new Date());
                                userWalletChargeOrder.updateById();

                            }

                            //生成资金流水
                            DateForFeeUtil.createFlow(2, 2, 2, 1, new BigDecimal(0), new BigDecimal(daily),
                                    userWallet.getUserId(), CapitalFlowType.DEDUCTION_OF_OVERDUE_DEPOSIT.getCode(), true, 1);

                            //生成占用积分扣除
                            Record record = recordService.selectOne(new EntityWrapper<Record>().eq("strategy_key", StrategyKey.RENT_BREAK.getCode()));
                            if (user.getAvailableIntegral() > record.getChange().intValue()) {
                                user.setAvailableIntegral(user.getAvailableIntegral() - record.getChange().intValue());
                            } else {
                                user.setAvailableIntegral(0);
                            }
                            //生成积分记录
                            IntegralUtil.createIntegralRecords(StrategyKey.OVER_RENT.getCode(), user.getId(), null);
                        }
                    } else if (user.getCompanyId() > 0) {
                        // 得到企业最低保证金
                        Company company = companyService.selectById(user.getCompanyId());
                        BigDecimal depositMininum = company.getDepositMininum();

                        DateForFeeUtil.createFlow(2, 2, 2, 2, new BigDecimal(0), new BigDecimal(daily),
                                company.getId(), CapitalFlowType.DEDUCTION_OF_OVERDUE_DEPOSIT.getCode(), true, 1);
                    }
                }
            }
            Integer shortStatus = ShortStatusEnum.FALSE.getCode();
            OrderBaseOccupyDto orderBaseOccupyDto = new OrderBaseOccupyDto();
            orderBaseOccupyDto.setBatterySn(orderBase.getBatterySn() == null ? orderBase.getBarCode() : orderBase.getBatterySn());
            DmsBattery dmsBattery = dmsBatteryService.selectOne(new EntityWrapper<DmsBattery>()
                    .eq("bar_code", orderBaseOccupyDto.getBatterySn()));
            if (dmsBattery != null) {
                orderBaseOccupyDto.setBatteryStatus(BatteryStatus.get(dmsBattery.getStatus()).getDesc());
            }
            //如果大于15小时小于48小时 且未发送过短信 发短信提醒
            if (hour >= 15 && hour <= 48 && shortStatus.equals(ShortStatusEnum.FALSE.getCode())) {
                sendingSMS(orderBase);
                shortStatus = ShortStatusEnum.SMS.getCode();
            } else if (hour > 48 && !shortStatus.equals(ShortStatusEnum.MAIL.getCode())) { //大于48小时未归还 统计Excel报表
                //判断是否发送过短信
                orderBaseOccupyDto.setCity(orderBase.getServiceModeName());
                orderBaseOccupyDto.setUserId(orderBase.getUserId());
                orderBaseOccupyDto.setHour(hour);
                orderBaseOccupyDto.setMoble(orderBase.getMobile());
//                JSONObject status = redisService.getDeviceCurrentStatus(SpecialProduct.BOLIWEI_BATTERY_PK, orderBase.getMac());
//                if (status != null) {
//                    orderBaseOccupyDto.setUtime(status.getDate("status_time"));
//                }
                orderBaseOccupyDto.setUtime(orderBase.getUtime());
                orderBaseOccupyDto.setRelatedParty(orderBase.getNickname());
                orderBaseOccupyDto.setCtime(ctime);
                orderBaseOccupyDto.setOrderNo("'" + orderBase.getOrderNo());
                //获取押金缴费类型
                UserWallet userWallet = userWalletService.selectOne(new EntityWrapper<UserWallet>().eq("wallet_type", 2)
                        .eq("city", orderBaseOccupyDto.getCity()).eq("user_id", orderBase.getUserId()));
                if (userWallet != null && userWallet.getCompanyId() != null && userWallet.getCompanyId() > 0) {
                    orderBaseOccupyDto.setDepositType("企业代缴");
                } else {
                    orderBaseOccupyDto.setDepositType("自费");
                }
                orderBaseOccupyDto.setRelatedParty(orderBase.getNickname());
                orderBaseOccupyDto.setCtime(ctime);
                orderBaseOccupyDto.setOrderNo("'" + orderBase.getOrderNo());
                //判断是否企业用户 如果是企业用户返回企业名称
                CompanyUser companyUser = companyUserService.getCompanyUser(orderBase.getUserId());
                if (Objects.nonNull(companyUser)) {
                    orderBaseOccupyDto.setCompanyNmae(companyUser.getCompanyName());
                } else {
                    orderBaseOccupyDto.setCompanyNmae("--");
                }
                shortStatus = ShortStatusEnum.MAIL.getCode();
                list.add(orderBaseOccupyDto);

                // 占用电池日志记录log
                Map<String, Object> map = new HashMap<>();
                map.put("node", BatteryLogNode.OCCUPY.getCode());
                map.put("barCode", orderBase.getBatterySn());
                map.put("occupy", days);
                map.put("orderNo", orderBase.getOrderNo());
                batteryLogUtil.createBatteryLog(BatteryLogType.OCCUPY.getCode(), map);
            } else {
                continue;
            }
            //发送邮件或短信添加发送标识
            OrderBase o = orderBaseService.selectById(orderBase.getOrderNo());
            o.setShortStatus(shortStatus);
            if(Objects.isNull(dmsBattery)){
                loggerOrder.warn("订单{}逾期扣费失败，订单电池条码为空", orderBase.getOrderNo());
            }else{
                dmsBattery.setStatus(BatteryStatus.OCCUPY.getCode());
                dmsBatteryService.updateById(dmsBattery);
            }
            orderBaseService.updateById(o);
        }
        //发送邮件
        if (list.size() > 0) {
            sendMessage(list);
        }
    }

    /**
     * 发送短信
     *
     * @param orderBase
     */
    private void sendingSMS(OrderBaseOccupyDto orderBase) {
        String apiKey = SysConfigUtils.get(CommonSystemConfig.class).getMessageApiKey();

//        String thawText = "尊敬的骑士用户，您好！您租借的""电池未及时归还，为不影响您后续使用，" +
//                "请及时缴纳月租或归还电池！如有疑问请联系客服4008321832，感谢您的支持!";
        String thawText = "骑士用户，您好！您租借的" + orderBase.getBatterySn() + "电池未及时归还，为不影响您后续使用，" +
                "请及时缴纳月租或归还电池！如有疑问请联系于专员：18823749993，感谢您的支持！";

        Map<String, String> params = new HashedMap();
        String msgPlatform = SysConfigUtils.get(CommonSystemConfig.class).getMessagePlatform();
        if (SmsPlatform.YUNPIAN.getCode().equals(msgPlatform)) {
            try {
                SmsApi.sendSms(apiKey, thawText, orderBase.getMobile(), params);
            } catch (Exception ex) {

            }
        } else if (SmsPlatform.HONELIAN.getCode().equals(msgPlatform)) {
            try {
                SmsUtils.sendSms(apiKey, thawText, orderBase.getMobile(), params);
            } catch (Exception ex) {

            }

        }else if (SmsPlatform.YUNXIN.getCode().equals(msgPlatform)){
            try {
                YunXinSmsUtils.sendSms(thawText, orderBase.getMobile(), params);
            } catch (Exception ex) {

            }
        }else if (SmsPlatform.RUOFENG.getCode().equals(msgPlatform)){
            try {
                RuoFengSmsUtils.sendSms(thawText, orderBase.getMobile(), params);
            }catch (Exception ex){

            }
        }
    }


    private void sendMessage(List<OrderBaseOccupyDto> list) {
        FileOutputStream fileOutputStream = null;
        String filePath = SysConfigUtils.get(CommonSystemConfig.class).getEmailExportXlsPath();
        Date date = new Date();
        SimpleDateFormat fileTimeName = new SimpleDateFormat("yyyy-MM-dd HH_mm_ss");
        String fileName = "电池占用数据" + fileTimeName.format(date) + ".xls";
        ExportHelper<OrderBaseOccupyDto, String> helper = new ExportHelper<>();

        String[] title = {"条码", "电池状态", "订单编号", "占用时长", "最后上报时间", "月卡到期时间",
                "所在城市", "关联人", "关联人电话", "UID", "企业名称", "押金类型"};
        String[] properties = {"batterySn", "batteryStatus", "orderNo", "hour", "utime", "ctime",
                "city", "relatedParty", "moble", "userId", "companyNmae", "depositType"};
//        "latestLocation","最新位置","状态",
        helper.setTitles(title);
        helper.setProperties(properties);
        try {
            String ExportFileTitleName = "默认";
            fileOutputStream = new FileOutputStream(filePath + fileName);
            ExportFileTitleName = fileName.substring(0, fileName.length() - 4);
            export(ExportFileTitleName, helper, list, fileOutputStream);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }

        String EmailTitle = fileName.substring(0, fileName.length() - 4);
        sendMail(EmailTitle, fileName, filePath);
    }

    public void sendMail(String EmailTtile, String fileName, String filePath) {
        //开始发送邮件
        MailOperation send = new MailOperation();
        String from = MailAuthenticator.USERNAME; //"你的邮箱地址";
        String[] to = SysConfigUtils.get(CommonSystemConfig.class).getToOccupyEmailAddress();// 收件人
        loggerOrder.warn("to:{}", JSONObject.toJSONString(to));
//        String[] to = {"wangwei@qishihuandian.com"};// 收件人
        String[] toCC = SysConfigUtils.get(CommonSystemConfig.class).getToOccupyCCEmailAddress();//抄送人
        loggerOrder.warn("toCC:{}", JSONObject.toJSONString(toCC));
        String subject = EmailTtile;//"输入邮件主题";
        //邮箱内容
        StringBuffer sb = new StringBuffer();
        MailBean mb = new MailBean();
        mb.setFromAddress(from);
        mb.setToAddress(to);
        mb.setToCarbonCopyAddress(toCC);
        mb.setSubject(subject);
        mb.attachFile(filePath + fileName);
        try {
            String res = send.sendMail(mb);
            System.out.println(res);
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }


    private void export(String filename, ExportHelper<?, ?> helper, List<?> map, OutputStream os) {

        try {
            JxlExcelUtils.listToExcel(map, helper.getTitles(), helper.getProperties(), filename, os);

        } catch (ExcelException e) {
            loggerOrder.error(e.getMessage());
        }
    }

    /**
     * 根据订单号查询、格式化订单操作记录
     *
     * @param orderNo
     * @return
     */
    private List<OrderCommandDto> getOrderCommand(String orderNo) {
        List<OrderBaseCommandLog> orderBaseCommands = orderBaseCommandLogDao.getOrderBaseCommand(orderNo);
        ArrayList<OrderCommandDto> orderCommandDtos = new ArrayList<>();
        if (!ParamUtil.isNullOrEmptyOrZero(orderBaseCommands)) {
            for (OrderBaseCommandLog obcl : orderBaseCommands) {
                OrderCommandDto dto = new OrderCommandDto();
                dto.setTime(obcl.getCtime());
                String cabinetMac = obcl.getCabinetMac();
                Integer cabinetDoor = obcl.getCabinetDoor();
                String cursn = obcl.getCursn();
                Device cabinet = deviceService.getCabinetDeviceByMac(cabinetMac);
                String cabinetAndDoor = null;
                if (Objects.nonNull(cabinet)) {
                    if (Objects.nonNull(cabinetDoor)) {
                        cabinetAndDoor = cabinet.getName() + ":" + cabinetDoor + "号仓";
                    } else {
                        cabinetAndDoor = cabinet.getName() + ":---" + "号仓";
                    }
                }
                dto.setCabinetAndDoor(cabinetAndDoor);
                String orderType = obcl.getOrderType();
                String errCode = obcl.getErrCode();
                if (Objects.nonNull(errCode)) {
                    Integer code = Integer.valueOf(errCode);
                    if (OrderAbnormalReason.SUCCESS_BORROW.getCode().equals(code) || OrderAbnormalReason.SUCCESS_REMAND.getCode().equals(code)) { //租借成功、归还成功
                        dto.setResultType(1);
                    } else {
                        dto.setResultType(0);
                        //补全电池条码信息
                        cursn = cursn != null ? cursn : "---";
                        if (orderType.contains("失败")) {
                            cabinetAndDoor = cabinetAndDoor + "插入电池条码:" + cursn;
                        }
                        dto.setCabinetAndDoor(cabinetAndDoor);
                    }
                    dto.setResult(OrderAbnormalReason.orderAbnormalReasonDescription(code));
                } else {
                    //丢失、手动结束、恢复 标识异常操作
                    if ("管理员恢复订单".equals(orderType) || "管理员结束订单".equals(orderType) || "管理员丢失订单".equals(orderType) || "系统自动结束".equals(orderType)) {
                        dto.setResultType(0);
                    } else {
                        dto.setResultType(1);
                    }
                    dto.setResult("操作成功");
                }
                if ("管理员恢复订单".equals(orderType) || "管理员结束订单".equals(orderType)) {
                    orderType = obcl.getMessage();
                } else if ("管理员丢失订单".equals(orderType)) {
                    //取Message逗号前的一行话
                    String message = obcl.getMessage();
                    orderType = StringUtils.substringBefore(message, "，");
                }
                dto.setOperationOrUnusual(orderType);
                orderCommandDtos.add(dto);
            }
        }
        return orderCommandDtos;
    }

    @Override
    public OrderBase getOrderBaseByBarCode(String barCode) {
        EntityWrapper<OrderBase> wrapper = new EntityWrapper<>();
        wrapper.eq("bar_sn", barCode).orderBy("ctime", false).last("limit 1");
        return selectOne(wrapper);
    }


    //TODO 归还电池   readyToBorrowNextBattery继续下一次使用  or 直接归还
    @Override
    public AppOrderVo returnBattery(String returnCabinetSno, boolean readyToBorrowNextBattery) {

        User currentUser = userService.getCurrentUser();
        Device cabinet = deviceService.selectById(returnCabinetSno);
        if (cabinet == null) {//查找设备未被删除
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }
        if (cabinet.getLock()) {//多次异常后锁定设备，即柜子不可用
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_LOCKED);
        }
        if (!DeviceStatus.FREE.getCode().equals(cabinet.getWorkStatus())) {//判断设备上报的工作状态是否为空闲，否则提示设备非空闲
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_NOT_FREE);
        }
        OrderBase usingOrder = orderBaseService.selectOne(new EntityWrapper<OrderBase>().eq("order_status", OrderStatus.USING.getCode())
                .eq("user_id", currentUser.getId()).orderBy("pay_time", false).last("limit 1"));
        if (usingOrder == null) {
            loggerOrder.warn("博力威usingOrder订单查询为空，条件user_id:{}，进行 {} 操作，充电柜sno：{}", currentUser.getId(), readyToBorrowNextBattery ? "换电" : "归还", returnCabinetSno);
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
        }
        //TODO 上报之后，对异常订单，跟支付完成订单，指定进行归还，不做借和换处理,不下发换指令 2018-9-14 16:56:22 fzr
        if (usingOrder.getOrderStatus().equals(OrderStatus.ABNORMAL.getCode()) || usingOrder.getOrderStatus().equals(OrderStatus.PAYED.getCode())) {
            readyToBorrowNextBattery = false;
            loggerOrder.warn("博力威usingOrder订单查询不合场景:{}，条件user_id:{}，进行 {} 操作，充电柜sno：{}", OrderStatus.getOrderStatus(usingOrder.getOrderStatus()), currentUser.getId(), readyToBorrowNextBattery ? "换电" : "归还", returnCabinetSno);
        }

        OrderExtCabinet orderExtCabinet = orderExtCabinetService.selectById(usingOrder.getOrderNo());

        //新的订单流程下了借订单，切换到旧的订单流程上进行换或者还电的操作兼容begin
        String barCode = "";
        if (Objects.isNull(orderExtCabinet)) {
            barCode = usingOrder.getBatterySn();
            if (StringUtils.isEmpty(barCode)) {
                LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS_OR_NOBATTERY);
            }
        } else {
            barCode = orderExtCabinet.getBatteryBarCode();
            if (StringUtils.isBlank(barCode)) {
                barCode = deviceExtBatteryDao.selectById(orderExtCabinet.getBatterySno()).getBarCode();
            }
        }


        //新的订单流程下了借订单，切换到旧的订单流程上进行换或者还电的操作兼容end
//        if (orderExtCabinet == null) {
//
//            log.warn("博力威orderExtCabinet查询为空，条件getOrderNo:{}，进行 {} 操作，充电柜sno：{}", usingOrder.getOrderNo(), readyToBorrowNextBattery ? "换电" : "归还", returnCabinetSno);
//            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
//        }

        loggerOrder.info("博力威订单{}进行{}操作，充电柜{}", usingOrder.getOrderNo(),
                readyToBorrowNextBattery ? "换电" : "归还", returnCabinetSno);

        // 防止重复开门
        // if (redisService.hasOpenDoorByUser(currentUser.getId())) {
        //     LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_REPEAT_OPEN_DOOR);
        // }

        String cmdType;
        AppOrderVo nextOrder = null;
        //获取电池柜的缓存数据
        if (readyToBorrowNextBattery) {
            nextOrder = boliweiCtrlService.readyToBorrowNextBattery(cabinet, usingOrder);
            cmdType = BoliweiCtrlAParam.CTRL_TYPE_EXCHANGE;
        } else {
            cmdType = BoliweiCtrlAParam.CTRL_TYPE_REMAND;
        }
        // 换电池要有1个空门，1个可租；归还时要有2个空门
        deviceExtCabinetService.checkAvail(cabinet.getMac(), cmdType);
        //先清掉订单上一次的控制状态
        redisService.deleteBoliweiCabinetCtrlState(usingOrder.getOrderNo());
        //下发指令
        BoliweiCtrlAParam param = new BoliweiCtrlAParam(cmdType);
        param.setSn(barCode);
        boliweiCtrlService.sendByEAPI(cabinet, usingOrder, param);
        loggerOrder.info("设备{}接收订单{}的{}指令成功！！！", cabinet.getMac(), usingOrder.getOrderNo(), cmdType);
        return nextOrder;
    }

    //======================1.0柜子的订单业务相关==============================
    @Override
    public void borrowOrderSuccess(Device device, BoliweiCtrlResponseParam boliweiCtrlResponseParam, String ctrlNumber) {
        loggerOrder.info("【换电】== 借成功上报处理流程，设备：{},站点：{}，订单号：{},param==>{}", device.getMac(), device.getName(), ctrlNumber, JSONObject.toJSONString(boliweiCtrlResponseParam));
        String orderNo = BoliweiUtil.parseCtrlNumber(ctrlNumber);
        OrderBase orderBase = orderBaseService.selectById(orderNo);

        if (Objects.isNull(orderBase)) {
            loggerOrder.error("【骑士换电】==borrowOrderSuccess=app 下单的时候创建订单{}失败，重新创建进行中的订单boliweiCtrlResponseParam={}", ctrlNumber, boliweiCtrlResponseParam);
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);

        }
        Map<String, Object> map = new HashMap<>();
        // 记录借出上报电池记录
        map.put("cabinet_sno", device.getSno());
        map.put("cabinetName", device.getName());
        map.put("doorNumber", boliweiCtrlResponseParam.getIndex());
        map.put("node", BatteryLogNode.BORROW_ELECTRICITY.getCode());
        map.put("barCode", boliweiCtrlResponseParam.getSn());
        map.put("user_id", orderBase.getUserId());
        map.put("order_no", orderNo);
        batteryLogUtil.createBatteryLog(BatteryLogType.BORROW_BATTERY.getCode(), map);

        String orderNoCache = redisService.getcacheOrderNo("borrow_ok" + orderBase.getOrderNo());//防止柜子上报三次借成功的结果
        if (!StringUtils.isEmpty(orderNoCache)) {
            loggerOrder.error("柜子{}重复多次上报借订单{}结果", device.getMac(), orderNoCache);
            return;
        } else {
            redisService.cacheOrderNo("borrow_ok" + orderBase.getOrderNo());
        }

        String batterySno = boliweiCtrlResponseParam.getSn();
        Integer cabinetIndex = boliweiCtrlResponseParam.getIndex();
        String resultType = boliweiCtrlResponseParam.getType();
        String batterySoc = boliweiCtrlResponseParam.getBatSoc();
        orderBase.setAbnormalReason(Integer.valueOf(resultType));
        String remark = cabinetIndex + "号仓 " + OrderAbnormalReason.orderAbnormalReasonDescription(Integer.valueOf(resultType));

        orderBase.setRemark(remark);
        orderBase.setBatterySn(batterySno);
        orderBase.setRentalCabinetIndex(cabinetIndex);
        orderBase.setRentalCabinetMac(device.getMac());
        orderBase.setRentalCabinetName(device.getName());
        orderBase.setRentalTime(new Date());
        orderBase.setUtime(new Date());
        String originCommand = orderBase.getCommand();
        String commandRecord = orderBaseService.recordAbnormalReason(BoliweiCtrlAParam.CTRL_TYPE_BORROW, device.getMac(), cabinetIndex, Integer.valueOf(resultType), originCommand, false);
        orderBase.setCommand(commandRecord);
        orderBase.setMac(device.getMac());
        orderBaseService.updateById(orderBase);
        redisService.deleteCacheCabinetCtrlUser(device.getMac());
        DeviceExtBattery deviceExtBattery = deviceExtBatteryService.getDeviceExtBatteryByBarCode(batterySno);
        if (Objects.nonNull(deviceExtBattery)) {
            Device deviceBattery = deviceService.getDeviceInfoBySno(deviceExtBattery.getSno());
            if (Objects.nonNull(deviceBattery)) {
                QshdBatteryParam qshdBatteryParam = new QshdBatteryParam();
                qshdBatteryParam.setBattery_soc(batterySoc);
                JSONObject jsonObject = (JSONObject) JSONObject.toJSON(qshdBatteryParam);
                redisService.cacheDeviceCurrentStatus(SpecialProduct.BOLIWEI_BATTERY_PK, deviceBattery.getMac(), jsonObject);
            }
        }
        redisService.deleteCacheOrderNo("borrow_ok" + orderBase.getOrderNo());
        loggerOrder.info("【换电】==借成功==用户{}在站点{}借走电池{}生成借订单{}", orderBase.getUserId() + ":" + orderBase.getUserName(), orderBase.getRentalCabinetName(), batterySno, orderBase.getOrderNo());
        loggerOrder.info("【换电】==借成功上报处理流程==end");
        if (!StringUtils.isEmpty(batterySno)) {
            CabinetReportBatDto cabinetReportBatteryDto = boliweiCtrlService.initCabinetReportBatteryDto(orderNo, device.getMac(), cabinetIndex, batterySno, BatteryStatus.SERVICE_ORDER.getCode(), "借订单上报");
            boliweiCtrlService.commintBatteryWarehouse(cabinetReportBatteryDto);
        }


        DeviceExtCabinetDoor deviceExtCabinetDoor = new DeviceExtCabinetDoor();
        deviceExtCabinetDoor.setMac(device.getMac());
        deviceExtCabinetDoor.setSerial(cabinetIndex);
        deviceExtCabinetDoor.setName(device.getName());
        deviceExtCabinetDoor.setBarSn("--");
        deviceExtCabinetDoor.setBarsnOperation(BarsnOperation.BORROW_ORDER_SOURCE.getDesc());
        deviceExtCabinetDoor.setElectricity(0);
        deviceExtCabinetDoor.setIsDeleted(DeleteStatus.NOT_DELETED.getCode());
        deviceExtCabinetDoorService.updateCabinetDoorBatteryInfo(deviceExtCabinetDoor);


    }

    /**
     * 默认HTTPS 接口
     *
     * @param device
     * @param boliweiCtrlResponseParam
     * @param ctrlNumber
     */
    @Override
    public OrderBase remandOrderSuccessPIN(Device device, BoliweiCtrlResponseParam boliweiCtrlResponseParam, String ctrlNumber, boolean isRemanEX) {
        loggerOrder.info("【Pin码换电】归还成功，上报处理流程，设备：{},站点：{}，订单号：{},param==>{}", device.getMac(), device.getName(), ctrlNumber, JSONObject.toJSONString(boliweiCtrlResponseParam));
        OrderBase orderBase = boliweiCtrlService.getOrderFromCtrlNumber(ctrlNumber);
        loggerOrder.info("【Pin码换电】==归还成功 订单更新之前==>{}", JSONObject.toJSONString(orderBase));
        if (Objects.isNull(orderBase)) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
        }
        String batterySn = boliweiCtrlResponseParam.getSn();
        String tip = "条码:" + batterySn;
        if (Objects.nonNull(batterySn) && !"null".equals(batterySn)) {

            if (Objects.nonNull(orderBase.getBatterySn())) {
                if (!orderBase.getBatterySn().equals(batterySn)) {
                    orderBase.setBarSnReturn(batterySn);
                    tip = "pin码换电对不上电池sn，还sn:" + batterySn;
                } else {
                    if (StringUtils.isNotEmpty(boliweiCtrlResponseParam.getCursn())) {
                        tip = "pin码换电对不上电池sn，还sn:" + boliweiCtrlResponseParam.getCursn();
                    }
                }
            } else {
                tip = "pin码换电,订单中没有电池条码，还sn:" + batterySn;
            }

        }
        Integer cabinetIndex = boliweiCtrlResponseParam.getIndex();
        orderBase.setReturnCabinetIndex(cabinetIndex);
        orderBase.setReturnCabinetMac(device.getMac());
        orderBase.setReturnCabinetName(device.getName());
        String resultType = boliweiCtrlResponseParam.getType();
        orderBase.setAbnormalReason(Integer.valueOf(resultType));
        String remark = cabinetIndex + "号仓 " + OrderAbnormalReason.orderAbnormalReasonDescription(Integer.valueOf(resultType)) + tip;

        orderBase.setReturnTime(new Date());
        loggerOrder.warn("【Pin码换电】==归还成功 订单更新内容==>{}", JSONObject.toJSONString(orderBase));
        String commandProgress = orderBase.getCommand();
        String newCommandProgress = commandProgress + "--在线pin码还结果:" + device.getMac() + ":" + remark;
        if (newCommandProgress.length() >= 600) {
            newCommandProgress = newCommandProgress.substring(newCommandProgress.length() - 600, newCommandProgress.length());
        }
        orderBase.setCommand(newCommandProgress);
        //设置订单时长
        Double rentalDuration = boliweiCtrlService.getRentalDuration(orderBase);
        orderBase.setRentalDuration(rentalDuration);


        if (OrderAbnormalReason.SUCCESS_REMAND.getCode().equals(Integer.valueOf(resultType))) {
            orderBase.setOrderStatus(OrderStatus.FINISH.getCode());
        }

        orderBaseService.updateById(orderBase);


        if (!StringUtils.isEmpty(batterySn)) {
            CabinetReportBatDto cabinetReportBatteryDto = boliweiCtrlService.initCabinetReportBatteryDto("--", device.getMac(), cabinetIndex, batterySn, BatteryStatus.SERVICE_CABINET.getCode(), "pin码订单归还上报");
            boliweiCtrlService.commintBatteryWarehouse(cabinetReportBatteryDto);
        }

        DeviceExtCabinetDoor deviceExtCabinetDoor = new DeviceExtCabinetDoor();
        deviceExtCabinetDoor.setMac(device.getMac());
        deviceExtCabinetDoor.setSerial(cabinetIndex);
        deviceExtCabinetDoor.setName(device.getName());
        deviceExtCabinetDoor.setBarSn(batterySn);
        deviceExtCabinetDoor.setBarsnOperation(BarsnOperation.RETURN_ORDER_SOURCE.getDesc());
        deviceExtCabinetDoor.setElectricity(0);
        deviceExtCabinetDoor.setIsDeleted(DeleteStatus.NOT_DELETED.getCode());
        deviceExtCabinetDoorService.updateCabinetDoorBatteryInfo(deviceExtCabinetDoor);

        if (isRemanEX) {
            loggerOrder.info("【Pin码换电】== 换--》还 成功 {},站点：{}，开始创建新的订单", device.getMac(), device.getName());
            User user = userService.getUserByUserId(orderBase.getUserId());
            //查询用户是否存在使用中的订单，如果存在使用中的订单不需要在创建新的订单给柜子，否则柜子会多开有电池的仓门
            /**
             * TODO 2019-12-16 双电业务,判断订单双电订单类型，如果为双电，则查询订单使用中集合，单电则查询单个使用中订单
             */
            boolean isNext = checkUserOrderUsingForBorrowOrder(user,device);
            if (isNext) {
                OrderBase newOrder = orderBaseService.getLastCreateOrder(user);//获取用户最新创建的订单
                //判断创建的订单是否为空，或者订单的renewOrderNo 是否和当前订单order_no 不匹配
                if (newOrder == null) {
                    newOrder = orderBaseService.createOrderBase(device, user);
                } else {
                    newOrder.setMac(device.getMac());
                    newOrder.setRentalCabinetMac(device.getMac());
                    newOrder.setRentalCabinetName(device.getName());
                    newOrder.setSno(device.getSno());
                }
                newOrder.setOrderType(OrderType.PIN_ONLINE.getCode());//设置订单类型为在线扫码换电
                newOrder.setOrderStatus(OrderStatus.USING.getCode());
                newOrder.setCtime(new Date());
                orderBaseService.updateById(newOrder);
                loggerOrder.info("【PIN码换电】走HTTPS 换-还成功,生成借订单:{}", JSONObject.toJSONString(newOrder));
                String supplement = "PIN码 换-还成功[" + orderBase.getOrderNo() + "],生成借订单" + CommandLogType.PIN_BORROW.getDesc() + ",站点名称[" + device.getName() + "]";
                orderlogService.savaCommandLog(newOrder.getOrderNo(), "PIN码" + CommandLogType.PIN_BORROW.getDesc(), device.getMac(), boliweiCtrlResponseParam.getIndex(),
                        boliweiCtrlResponseParam.getSn(), Integer.valueOf(CommandLogType.PIN_BORROW.getType()), false, boliweiCtrlResponseParam.getType(), supplement, JSONObject.toJSONString(boliweiCtrlResponseParam), boliweiCtrlResponseParam.getCursn(), CabinetAndrProtocolFrom.CABINET.getType());

                redisService.deleteCacheCabinetCtrlUser(device.getMac());
                return newOrder;
            } else {
                //已存在使用中订单，更新订单租借地点，租借mac
                /*usingOrder.setCtime(new Date());
                usingOrder.setUtime(new Date());
                usingOrder.setMac(device.getMac());
                usingOrder.setRentalCabinetMac(device.getMac());
                usingOrder.setRentalCabinetName(device.getName());
                usingOrder.setSno(device.getSno());
                usingOrder.setOrderType(OrderType.QSHD_APP.getCode());
                usingOrder.updateById();*/
                loggerOrder.info("【Pin码换电】已有使用中订单 走HTTPS== 换--》还 成功 {},站点：{}，已有使用中的订单=={}", device.getMac(), device.getName(), isNext);
                redisService.deleteCacheCabinetCtrlUser(device.getMac());

                //return null;
            }

        } else {
            loggerOrder.info("【PIN码换电】 还电池成功 ");
        }
        redisService.deleteCacheCabinetCtrlUser(device.getMac());
        return null;
    }


    /**
     * PIN码 换电   换---还不校验
     * 用户之前使用过pin 码换电之后会存在之前使用中的订单电池sn和现在换电归还电池不匹配的情况，
     * 此时需要把归还的电池的sn 进行保存登记，并且标记订单状态为结束，
     *
     * @param device
     * @param boliweiCtrlResponseParam
     * @param ctrlNumber
     * @return
     */
    @Override
    public OrderBase remandForUncheckBarSnOrderSuccessPIN(Device device, BoliweiCtrlResponseParam boliweiCtrlResponseParam, String ctrlNumber) {
        loggerOrder.info("【Pin码换电】== 还》不校验 成功 上报处理流程，设备：{},站点：{}，订单号：{},param==>{}", device.getMac(), device.getName(), ctrlNumber, JSONObject.toJSONString(boliweiCtrlResponseParam));
        OrderBase orderBase = boliweiCtrlService.getOrderFromCtrlNumber(ctrlNumber);
        loggerOrder.info("【Pin码换电】==还》不校验 成功  订单更新之前==>{}", JSONObject.toJSONString(orderBase));
        if (Objects.isNull(orderBase)) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
        }

        String batterySno = boliweiCtrlResponseParam.getSn();
        Integer cabinetIndex = boliweiCtrlResponseParam.getIndex();
        String tip = "";
        if (Objects.nonNull(orderBase.getBatterySn())) {
            if (!orderBase.getBatterySn().equals(batterySno)) {
                orderBase.setBarSnReturn(batterySno);
                tip = "pin码换电对不上电池sn，还sn:" + batterySno;
            }
        }


        orderBase.setReturnCabinetIndex(cabinetIndex);
        orderBase.setReturnCabinetMac(device.getMac());
        orderBase.setReturnCabinetName(device.getName());
        orderBase.setOrderStatus(OrderStatus.FINISH.getCode());
        String resultType = boliweiCtrlResponseParam.getType();
        orderBase.setAbnormalReason(Integer.valueOf(resultType));
        String doorTip = "";
        if (Integer.valueOf(resultType).equals(OrderAbnormalReason.RETURN_BATTERY_SUCCESS_NOT_CLOSE_DOOR.getCode())) {
            doorTip = cabinetIndex + "号";
        }
        String remark = doorTip + OrderAbnormalReason.orderAbnormalReasonDescription(Integer.valueOf(resultType)) + tip;
        orderBase.setRemark(remark);
        orderBase.setReturnTime(new Date());

        //计算归还时间，set
        Double rentalDuration = boliweiCtrlService.getRentalDuration(orderBase);
        orderBase.setRentalDuration(rentalDuration);
        loggerOrder.info("【Pin码换电】==还》不校验 成功  订单更新内容==>{}", JSONObject.toJSONString(orderBase));
        orderBaseService.updateById(orderBase);

        if (!StringUtils.isEmpty(batterySno)) {
            CabinetReportBatDto cabinetReportBatteryDto = boliweiCtrlService.initCabinetReportBatteryDto("--", device.getMac(), cabinetIndex, batterySno, BatteryStatus.SERVICE_CABINET.getCode(), "pin码订单归还上报");
            boliweiCtrlService.commintBatteryWarehouse(cabinetReportBatteryDto);
        }

        DeviceExtCabinetDoor deviceExtCabinetDoor = new DeviceExtCabinetDoor();
        deviceExtCabinetDoor.setMac(device.getMac());
        deviceExtCabinetDoor.setSerial(cabinetIndex);
        deviceExtCabinetDoor.setName(device.getName());
        deviceExtCabinetDoor.setBarSn(batterySno);
        deviceExtCabinetDoor.setBarsnOperation(BarsnOperation.RETURN_ORDER_SOURCE.getDesc());
        deviceExtCabinetDoor.setElectricity(0);
        deviceExtCabinetDoor.setIsDeleted(DeleteStatus.NOT_DELETED.getCode());
        deviceExtCabinetDoorService.updateCabinetDoorBatteryInfo(deviceExtCabinetDoor);

        User user = userService.getUserByUserId(orderBase.getUserId());
        /**
         * TODO 2019-12-16 双电业务,判断订单双电订单类型，如果为双电，则查询订单使用中集合，单电则查询单个使用中订单
         */
        boolean isNext = checkUserOrderUsingForBorrowOrder(user,device);
        if (isNext) {
            loggerOrder.info("【Pin码换电】== 还》不校验 成功 {},站点：{}，开始创建新的订单", device.getMac(), device.getName());
            OrderBase newOrder = orderBaseService.getLastCreateOrder(user);//获取用户最新创建的订单
            //判断创建的订单是否为空，或者订单的renewOrderNo 是否和当前订单order_no 不匹配
            if (newOrder == null) {
                //不匹配，则创建新的订单
                newOrder = orderBaseService.createOrderBase(device, user);
            } else {
                newOrder.setMac(device.getMac());
                newOrder.setRentalCabinetMac(device.getMac());
                newOrder.setSno(device.getSno());
                newOrder.setRentalCabinetName(device.getName());

            }
            newOrder.setOrderStatus(OrderStatus.USING.getCode());
            newOrder.setCtime(new Date());
            newOrder.setOrderType(OrderType.PIN_ONLINE.getCode());
            loggerOrder.info("【PIN码换电】走HTTPS 还》不校验 成功,生成借订单:{}", JSONObject.toJSONString(newOrder));
            orderBaseService.updateById(newOrder);
            String supplement = "PIN码 换-还不校验成功[" + orderBase.getOrderNo() + "],返回生成租借订单" + newOrder.getOrderNo() + ",站点名称[" + device.getName() + "]";
            orderlogService.savaCommandLog(newOrder.getOrderNo(), "PIN码" + CommandLogType.PIN_BORROW.getDesc(), device.getMac(), boliweiCtrlResponseParam.getIndex(),
                    boliweiCtrlResponseParam.getSn(), Integer.valueOf(CommandLogType.PIN_BORROW.getType()), false, boliweiCtrlResponseParam.getType(), supplement, JSONObject.toJSONString(boliweiCtrlResponseParam), boliweiCtrlResponseParam.getCursn(), CabinetAndrProtocolFrom.CABINET.getType());

            return newOrder;
        } else {
            //已存在使用中订单，更新订单租借地点，租借mac
            /*usingOrder.setCtime(new Date());
            usingOrder.setUtime(new Date());
            usingOrder.setMac(device.getMac());
            usingOrder.setRentalCabinetMac(device.getMac());
            usingOrder.setRentalCabinetName(device.getName());
            usingOrder.setSno(device.getSno());
            usingOrder.setOrderType(OrderType.QSHD_APP.getCode());
            usingOrder.updateById();*/
            /*String supplement = "PIN码 换-还不校验成功[" + orderBase.getOrderNo() + "],返回已有租借订单" + usingOrder.getOrderNo() + ",站点名称[" + device.getName() + "]";
            orderlogService.savaCommandLog(orderBase.getOrderNo(), "PIN码" + CommandLogType.PIN_BORROW.getDesc(), device.getMac(), boliweiCtrlResponseParam.getIndex(),
                    boliweiCtrlResponseParam.getSn(), Integer.valueOf(CommandLogType.PIN_BORROW.getType()), false, boliweiCtrlResponseParam.getType(), supplement, JSONObject.toJSONString(boliweiCtrlResponseParam), boliweiCtrlResponseParam.getCursn());*/
            loggerOrder.info("【Pin码换电】 已有使用中订单 走HTTPS== 还》不校验 成功 {},站点：{}，已有使用中的订单=={}", device.getMac(), device.getName(), isNext);
            return null;
        }


    }


    @Override
    public void remandOrderSuccess(Device device, BoliweiCtrlResponseParam boliweiCtrlResponseParam, String ctrlNumber, boolean isRemandEx) {
        loggerOrder.info("【骑士换电】=站点{}归还电池成功开始更新订单{}boliweiCtrlResponseParam={}", device.getName(), ctrlNumber, boliweiCtrlResponseParam);
        OrderBase orderBase = boliweiCtrlService.getOrderFromCtrlNumber(ctrlNumber);
        if (Objects.isNull(orderBase)) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);

        }
        Map<String, Object> map = new HashMap<>();
        // 记录归还上报电池记录
        map.put("cabinet_sno", device.getSno());
        map.put("cabinetName", device.getName());
        map.put("doorNumber", boliweiCtrlResponseParam.getIndex());
        map.put("node", BatteryLogNode.RETURN_ELECTRICITY.getCode());
        map.put("barCode", boliweiCtrlResponseParam.getSn());
        map.put("order_no", orderBase.getOrderNo());
        map.put("user_id", orderBase.getUserId());
        batteryLogUtil.createBatteryLog(BatteryLogType.BATTERY_RETURN.getCode(), map);

        String batterySn = boliweiCtrlResponseParam.getSn();
        loggerOrder.info("归还成功 ==>,电池条码：{}", batterySn);
        if (Objects.nonNull(batterySn) && !"null".equals(batterySn)) {
            if (Objects.nonNull(orderBase.getBatterySn())) {
                if (!batterySn.equals(orderBase.getBatterySn())) {
                    orderBase.setBarSnReturn(batterySn);
                }
            }

        }
        Integer cabinetIndex = boliweiCtrlResponseParam.getIndex();
        orderBase.setReturnCabinetIndex(cabinetIndex);
        orderBase.setReturnCabinetMac(device.getMac());
        orderBase.setReturnCabinetName(device.getName());
        orderBase.setOrderStatus(OrderStatus.FINISH.getCode());
        String resultType = boliweiCtrlResponseParam.getType();
        orderBase.setAbnormalReason(Integer.valueOf(resultType));

        String remark = cabinetIndex + "号仓 " + OrderAbnormalReason.orderAbnormalReasonDescription(Integer.valueOf(resultType));
        orderBase.setRemark(remark);
        orderBase.setReturnTime(new Date());
        orderBase.setUtime(new Date());
        String originCommand = orderBase.getCommand();
        String commandRecord = orderBaseService.recordAbnormalReason(BoliweiCtrlAParam.CTRL_TYPE_REMAND, device.getMac(), cabinetIndex, Integer.valueOf(resultType), originCommand, false);
        orderBase.setCommand(commandRecord);
        //set 租借时长
        double rentalDuration = boliweiCtrlService.getRentalDuration(orderBase);
        orderBase.setRentalDuration(rentalDuration);
        //记录归还电池信息
        String batSoc = boliweiCtrlResponseParam.getBatSoc();
        OrderBaseReturnBatteryInfo orderBaseReturnBatteryInfo = new OrderBaseReturnBatteryInfo();
        orderBaseReturnBatteryInfo.setOrderNo(orderBase.getOrderNo());
        orderBaseReturnBatteryInfo.setCtime(new Date());
        orderBaseReturnBatteryInfo.setReturnCabinetName(device.getName());
        orderBaseReturnBatteryInfo.setReturnCabinetMac(device.getMac());
        orderBaseReturnBatteryInfo.setReturnCabinetIndex(cabinetIndex);
        orderBaseReturnBatteryInfo.setBatterySn(orderBase.getBatterySn());
        orderBaseReturnBatteryInfo.setRentalDuration(rentalDuration);
        if(StringUtils.isNotEmpty(batSoc)){
            Integer batSocInt = Integer.parseInt(batSoc);
            orderBaseReturnBatteryInfo.setBatSoc(batSocInt);
        }else{
            orderBaseReturnBatteryInfo.setBatSoc(0);
        }
        orderBaseReturnBatteryInfo.setServiceModeName(orderBase.getServiceModeName());
        orderBaseReturnBatteryInfo.setUserId(orderBase.getUserId());
        orderBaseReturnBatteryInfo.setUserName(orderBase.getUserName());
        orderBaseReturnBatteryInfoService.insert(orderBaseReturnBatteryInfo);

        orderBaseService.updateById(orderBase);
        if (!StringUtils.isEmpty(batterySn)) {
            CabinetReportBatDto cabinetReportBatteryDto = boliweiCtrlService.initCabinetReportBatteryDto("--", device.getMac(), cabinetIndex, batterySn, BatteryStatus.SERVICE_CABINET.getCode(), "订单归还上报");
            boliweiCtrlService.commintBatteryWarehouse(cabinetReportBatteryDto);
        }

        DeviceExtCabinetDoor deviceExtCabinetDoor = new DeviceExtCabinetDoor();
        deviceExtCabinetDoor.setMac(device.getMac());
        deviceExtCabinetDoor.setSerial(cabinetIndex);
        deviceExtCabinetDoor.setName(device.getName());
        deviceExtCabinetDoor.setBarSn(batterySn);
        deviceExtCabinetDoor.setBarsnOperation(BarsnOperation.RETURN_ORDER_SOURCE.getDesc());
        deviceExtCabinetDoor.setElectricity(0);
        deviceExtCabinetDoor.setIsDeleted(DeleteStatus.NOT_DELETED.getCode());
        deviceExtCabinetDoorService.updateCabinetDoorBatteryInfo(deviceExtCabinetDoor);

        //String remandOrderNumber = redisService.getCacheUserPreOrderNumber(device.getSno(), orderBase.getUserId());
        loggerOrder.info("【骑士换电】用户{}在站点{}归还电池成功结束进行中的订单{}", orderBase.getUserId() + ":" + orderBase.getUserName(), device.getName(), ctrlNumber);
        if (isRemandEx) {//换订单
            String OrderNo = redisService.getcacheOrderNo(orderBase.getOrderNo());
            if (!StringUtils.isEmpty(OrderNo)) {
                redisService.deleteCacheCabinetCtrlUser(device.getMac());
                loggerOrder.error("remandOrderSuccess归还的订单{}产生两个进行中的订单", OrderNo);
                return;
            } else {
                redisService.cacheOrderNo(orderBase.getOrderNo());
            }


            User user = userService.getUserByUserId(orderBase.getUserId());

            //查询用户是否存在使用中的订单，如果存在使用中的订单不需要在创建新的订单给柜子，否则柜子会多开有电池的仓门
            /**
             * TODO 2019-12-16 双电业务,判断订单双电订单类型，如果为双电，则查询订单使用中集合，单电则查询单个使用中订单
             */
            boolean isNext = checkUserOrderUsingForBorrowOrder(user,device);
            if (isNext) {
                OrderBase newOrder = orderBaseService.getLastCreateOrder(user);//获取用户最新创建的订单
                //判断创建的订单是否为空，或者订单的renewOrderNo 是否和当前订单order_no 不匹配
                if (newOrder == null) {
                    //不匹配，则创建新的订单
                    newOrder = orderBaseService.createOrderBase(device, user);
                } else {
                    newOrder.setMac(device.getMac());
                    newOrder.setRentalCabinetMac(device.getMac());
                    newOrder.setCtime(new Date());
                    newOrder.setRentalCabinetName(device.getName());
                    newOrder.setSno(device.getSno());

                }

                newOrder.setOrderStatus(OrderStatus.USING.getCode());
                orderBaseService.updateById(newOrder);

//            //先清掉订单上一次的控制状态
//            redisService.deleteBoliweiCabinetCtrlState(remandOrderNumber);
                loggerOrder.info("【骑士换电】用户{}在站点{}开始借电池，生成新的借订单{}", orderBase.getUserId() + ":" + orderBase.getUserName(), device.getName(), newOrder.getOrderNo());
                String message = "换电流程，" + orderBase.getOrderNo() + " 归还成功,下发租借订单-" + newOrder.getOrderNo() + ",站点名称[" + device.getName() + "]";

                loggerOrder.info("【骑士换电】走MQTT 机智云");
                boliweiCtrlService.remoteControllerForBorrow(device, newOrder);
            } else {
                //已存在使用中订单，更新订单租借地点，租借mac
                /*usingOrder.setCtime(new Date());
                usingOrder.setUtime(new Date());
                usingOrder.setMac(device.getMac());
                usingOrder.setRentalCabinetMac(device.getMac());
                usingOrder.setRentalCabinetName(device.getName());
                usingOrder.setSno(device.getSno());*/
                loggerOrder.info("【骑士换电】已存在使用中订单 用户{}在站点{}开始借电池，新的借订单详情=》{}", orderBase.getUserId() + ":" + orderBase.getUserName(), device.getName(), isNext);
                loggerOrder.info("【骑士换电】走MQTT 机智云  只打印，不下发指令");
                /*remoteControllerForBorrow(device, usingOrder);*/
            }
            redisService.deleteCacheOrderNo(OrderNo);

        } else {
            loggerOrder.info("【骑士换电】归还成功");
        }
        redisService.deleteCacheCabinetCtrlUser(device.getMac());
    }

    /**
     * 用户之前使用过pin 码换电之后会存在之前使用中的订单电池sn和现在换电归还电池不匹配的情况，
     * 此时需要把归还的电池的sn 进行保存登记，并且标记订单状态为结束，
     *
     * @param device
     * @param boliweiCtrlResponseParam
     * @param ctrlNumber
     */
    @Override
    public void remandForUncheckBarSnOrderSuccess(Device device, BoliweiCtrlResponseParam boliweiCtrlResponseParam, String ctrlNumber) {
        loggerOrder.info("【换电】== 还》不校验 上报处理流程，设备：{},站点：{}，订单号：{},param==>{}", device.getMac(), device.getName(), ctrlNumber, JSONObject.toJSONString(boliweiCtrlResponseParam));
        OrderBase orderBase = boliweiCtrlService.getOrderFromCtrlNumber(ctrlNumber);
        loggerOrder.info("【换电】==还》不校验  订单更新之前==>{}", JSONObject.toJSONString(orderBase));
        if (Objects.isNull(orderBase)) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
        }

        String batterySno = boliweiCtrlResponseParam.getSn();
        Integer cabinetIndex = boliweiCtrlResponseParam.getIndex();
        String tip = "";
        if (Objects.nonNull(orderBase.getBatterySn())) {
            if (!orderBase.getBatterySn().equals(batterySno)) {
                orderBase.setBarSnReturn(batterySno);
                tip = "pin码换电对不上电池sn，还sn:" + batterySno;
            }
        }


        orderBase.setReturnCabinetIndex(cabinetIndex);
        orderBase.setReturnCabinetMac(device.getMac());
        orderBase.setReturnCabinetName(device.getName());
        orderBase.setOrderStatus(OrderStatus.FINISH.getCode());
        String resultType = boliweiCtrlResponseParam.getType();
        orderBase.setAbnormalReason(Integer.valueOf(resultType));
        String remark = cabinetIndex + "号仓 " + OrderAbnormalReason.orderAbnormalReasonDescription(Integer.valueOf(resultType)) + tip;
        orderBase.setRemark(remark);
        orderBase.setReturnTime(new Date());
        loggerOrder.info("【换电】==还》不校验  订单更新内容==>{}", JSONObject.toJSONString(orderBase));

        orderBase.setUtime(new Date());
        String originCommand = orderBase.getCommand();
        String commandRecord = orderBaseService.recordAbnormalReason(BoliweiCtrlAParam.CTRL_TYPE_REMAND, device.getMac(), cabinetIndex, Integer.valueOf(resultType), originCommand, false);
        orderBase.setCommand(commandRecord);

        //set 租借时长
        double rentalDuration = boliweiCtrlService.getRentalDuration(orderBase);
        orderBase.setRentalDuration(rentalDuration);

        orderBaseService.updateById(orderBase);


        if (!StringUtils.isEmpty(batterySno)) {
            if (!StringUtils.isEmpty(batterySno)) {
                CabinetReportBatDto cabinetReportBatteryDto = boliweiCtrlService.initCabinetReportBatteryDto("--", device.getMac(), cabinetIndex, batterySno, BatteryStatus.SERVICE_CABINET.getCode(), "订单归还上报");
                boliweiCtrlService.commintBatteryWarehouse(cabinetReportBatteryDto);
            }
        }

        DeviceExtCabinetDoor deviceExtCabinetDoor = new DeviceExtCabinetDoor();
        deviceExtCabinetDoor.setMac(device.getMac());
        deviceExtCabinetDoor.setSerial(cabinetIndex);
        deviceExtCabinetDoor.setName(device.getName());
        deviceExtCabinetDoor.setBarSn(batterySno);
        deviceExtCabinetDoor.setBarsnOperation(BarsnOperation.RETURN_ORDER_SOURCE.getDesc());
        deviceExtCabinetDoor.setElectricity(0);
        deviceExtCabinetDoor.setIsDeleted(DeleteStatus.NOT_DELETED.getCode());
        deviceExtCabinetDoorService.updateCabinetDoorBatteryInfo(deviceExtCabinetDoor);

        String OrderNo = redisService.getcacheOrderNo(orderBase.getOrderNo());
        if (!StringUtils.isEmpty(OrderNo)) {
            redisService.deleteCacheCabinetCtrlUser(device.getMac());
            loggerOrder.error("remandForUncheckBarSnOrderSuccess归还的订单{}产生两个进行中的订单", OrderNo);
            return;
        } else {
            redisService.cacheOrderNo(orderBase.getOrderNo());
        }

        User user = userService.getUserByUserId(orderBase.getUserId());
        //查询用户是否存在使用中的订单，如果存在使用中的订单不需要在创建新的订单给柜子，否则柜子会多开有电池的仓门
        /**
         * TODO 2019-12-16 双电业务,判断订单双电订单类型，如果为双电，则查询订单使用中集合，单电则查询单个使用中订单
         */
        boolean isNext = checkUserOrderUsingForBorrowOrder(user,device);
        if (isNext) {
            OrderBase newOrder = orderBaseService.getLastCreateOrder(user);//获取用户最新创建的订单
            //判断创建的订单是否为空，或者订单的renewOrderNo 是否和当前订单order_no 不匹配
            if (newOrder == null) {
                //不匹配，则创建新的订单
                newOrder = orderBaseService.createOrderBase(device, user);
            } else {
                newOrder.setMac(device.getMac());
                newOrder.setRentalCabinetMac(device.getMac());
                newOrder.setRentalCabinetName(device.getName());
                newOrder.setCtime(new Date());
                newOrder.setSno(device.getSno());
            }
            newOrder.setOrderStatus(OrderStatus.USING.getCode());

            orderBaseService.updateById(newOrder);
            String message = "换-还-不校验流程，" + orderBase.getOrderNo() + " 归还成功,下发租借订单-" + newOrder.getOrderNo() + ",站点名称[" + device.getName() + "]";
            boliweiCtrlService.remoteControllerForBorrow(device, newOrder);
            orderlogService.savaCommandLog(orderBase.getOrderNo(), CommandLogType.SCAN_BORROW.getDesc(), device.getMac(), null,
                    null, 1, null, message, JSONObject.toJSONString(newOrder), null, CabinetAndrProtocolFrom.CABINET.getType());
            loggerOrder.info("【骑士换电】换-还-不校验-用户{}在站点{}开始借电池，生成新的借订单{}", orderBase.getUserId() + ":" + orderBase.getUserName(), device.getName(), newOrder.getOrderNo());
        } else {
            //已存在使用中订单，更新订单租借地点，租借mac
            /*usingOrder.setCtime(new Date());
            usingOrder.setUtime(new Date());
            usingOrder.setMac(device.getMac());
            usingOrder.setRentalCabinetMac(device.getMac());
            usingOrder.setRentalCabinetName(device.getName());
            usingOrder.setSno(device.getSno());
            remoteControllerForBorrow(device, usingOrder);*/

            String message = "换-还-不校验流程，" + orderBase.getOrderNo() + " 归还成功,已有使用中订单-" + orderBase.getOrderNo() + ",站点名称[" + device.getName() + "]";
            loggerOrder.info("【骑士换电】 已有使用中订单 换-还-不校验-用户{}在站点{}开始借电池，新的借订单详情{}", orderBase.getUserId() + ":" + orderBase.getUserName(), device.getName(),isNext);
            loggerOrder.info("【骑士换电】走MQTT 机智云  只打印，不下发指令");
        }
        redisService.deleteCacheOrderNo(OrderNo);
        redisService.deleteCacheCabinetCtrlUser(device.getMac());
    }

    /**
     * 偷盗电池用户拉黑
     * @param ctrlNumber      订单号
     * @param prohibitBarCode 电池条码
     */
    @Override
    public void remandStealBarSnOrderInBlock(String ctrlNumber,String prohibitBarCode) {
        if(Objects.nonNull(prohibitBarCode)) {
            if (prohibitBarCode.equals("AUGW481821B619237")) {
                OrderBase orderBase = boliweiCtrlService.getOrderFromCtrlNumber(ctrlNumber);
                if (Objects.isNull(orderBase)) {
                    return;
                }
                User user = userService.selectById(orderBase.getUserId());
                if (Objects.nonNull(user)) {
                    user.setStatus(UserStatus.BLACK.getCode());
                    user.setUtime(new Date());
                    user.setMoveInBlackTime(new Date());
                    user.setMoveOutBlackTime(null);
                    user.setRemark("拿走AUGW481821B619237电池，系统拉黑,请勿解除");
                    userService.updateById(user);
                    String textMarkdown = "{\n" +
                            "\"msgtype\": \"markdown\",\n" +
                            "\"markdown\": {\"title\":\"偷盗电池拉黑\",\n" +
                            "\"text\": \"用户ID:"+user.getId()+",拿走AUGW481821B619237电池，系统拉黑,请勿解除 \n";
                    try {
                        String pushType = SysConfigUtils.get(CommonSystemConfig.class).getPushTodingdingType();
                        String url = HttpUtils.WEBHOOK_TOKEN_TEST;
                        if ("prod".equals(pushType)) {
                            url = SysConfigUtils.get(CommonSystemConfig.class).getPushDDWeekReportStatistics();
                        } else {
                            url = SysConfigUtils.get(CommonSystemConfig.class).getPushDDForTestUrl();
                        }
                        String msg = HttpUtils.sendPushMes(url, textMarkdown);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }


    @Override
    public void syncOffLineOrder(OffLineOrderResultDto offLineOrderResultDto) {
        List<OffLineOrderDto> list = offLineOrderResultDto.getOffLineOrderList();
        String cabinetMac = offLineOrderResultDto.getCabinetMac();
        Device cabinetDevcie = deviceService.getDeviceByMac(cabinetMac);
        if (Objects.isNull(cabinetDevcie)) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }
        Date nowDate = new Date();
        list.forEach(offLineOrderDto -> {
            OrderBase orderBase = null;
            String message = null;
            String logOrdeNo = null;

            loggerOrder.info("柜子{}离线缓存结果上报{}", cabinetMac, offLineOrderDto.toString());
            if (OrderInOrOutType.RENTAL_ORDER.getType().equals(offLineOrderDto.getOrderInOrOutType())) {//借订单结果处理
                orderBase = boliweiCtrlService.getOrderFromCtrlNumber(offLineOrderDto.getOrderNo());
                if (Objects.nonNull(orderBase)) {

                    Integer borrowDoorNo = offLineOrderDto.getDoorNO();
                    Integer borrowOrderStatus = offLineOrderDto.getOrderResultStatus();
                    String borrowBarCode = offLineOrderDto.getBarCode();
                    String cabinetName = cabinetDevcie.getName();


                    orderBase.setBatterySn(borrowBarCode);
                    orderBase.setRentalCabinetIndex(borrowDoorNo);
                    orderBase.setRentalCabinetName(cabinetName);
                    orderBase.setRentalCabinetMac(cabinetMac);
                    orderBase.setAbnormalReason(borrowOrderStatus);
                    orderBase.setUtime(nowDate);
                    OrderAbnormalReason orderAbnormalReason = OrderAbnormalReason.get(borrowOrderStatus);

                    if (Objects.isNull(orderAbnormalReason)) {
                        orderBase.setRemark("未知状态");
                    } else {
                        String borrowOrderRemark = borrowDoorNo + "号仓 " + OrderAbnormalReason.orderAbnormalReasonDescription(borrowOrderStatus);
                        orderBase.setRemark(borrowOrderRemark);
                        orderBase.setRemark(orderAbnormalReason.getDescription());

                    }
                    String originCommand = orderBase.getCommand();
                    String commandRecord = orderBaseService.recordAbnormalReason(BoliweiCtrlAParam.CTRL_TYPE_BORROW, cabinetMac, offLineOrderDto.getDoorNO(), offLineOrderDto.getOrderResultStatus(), originCommand, true);
                    orderBase.setCommand(commandRecord);
                    orderBaseService.updateById(orderBase);
                    message = "柜子借订单离线缓存结果上报，" + orderBase.getOrderNo() + ",站点名称[" + cabinetDevcie.getName() + "]";
                    logOrdeNo = orderBase.getOrderNo();

                    /**
                     * 柜子快照更新
                     */
                    if (OrderAbnormalReason.SUCCESS_BORROW.getCode().equals(offLineOrderDto.getOrderResultStatus()) ||
                            OrderAbnormalReason.ERROR_BORROW_NOT_CLOSE_DOOR.getCode().equals(offLineOrderDto.getOrderResultStatus())) {
                        DeviceExtCabinetDoor deviceExtCabinetDoor = new DeviceExtCabinetDoor();
                        deviceExtCabinetDoor.setMac(cabinetMac);
                        deviceExtCabinetDoor.setSerial(offLineOrderDto.getDoorNO());
                        deviceExtCabinetDoor.setName(cabinetDevcie.getName());
                        deviceExtCabinetDoor.setBarSn("--");
                        deviceExtCabinetDoor.setBarsnOperation(BarsnOperation.BORROW_ORDER_SOURCE.getDesc());
                        deviceExtCabinetDoor.setElectricity(0);
                        deviceExtCabinetDoor.setIsDeleted(DeleteStatus.NOT_DELETED.getCode());
                        deviceExtCabinetDoorService.updateCabinetDoorBatteryInfo(deviceExtCabinetDoor);
                    }

                } else {
                    loggerOrder.error("借订单为null,柜子{}上报订单号{}数据异常", cabinetMac, offLineOrderDto.getOrderNo());
                    message = "柜子借订单离线缓存结果上报，借订单为null,上报订单号 " + offLineOrderDto.getOrderNo() + " 数据异常,站点名称[" + cabinetDevcie.getName() + "]";
                    logOrdeNo = offLineOrderDto.getOrderNo();
                }
                orderlogService.savaCommandLog(logOrdeNo, CommandLogType.SCAN_OFFLINE_BORROW_RESULT.getDesc(), cabinetDevcie.getMac(), offLineOrderDto.getDoorNO(),
                        offLineOrderDto.getBarCode(), Integer.valueOf(CommandLogType.SCAN_OFFLINE_BORROW_RESULT.getType()), offLineOrderDto.getOrderResultStatus().toString(),
                        message, JSONObject.toJSONString(offLineOrderDto), null, CabinetAndrProtocolFrom.CABINET.getType());
            } else if (OrderInOrOutType.RETURN_ORDER.getType().equals(offLineOrderDto.getOrderInOrOutType())) {// 归还订单结果上报
                orderBase = boliweiCtrlService.getOrderFromCtrlNumber(offLineOrderDto.getOrderNo());

                Integer returnDoorNo = offLineOrderDto.getDoorNO();
                Integer returnOrderStatus = offLineOrderDto.getOrderResultStatus();

                if (Objects.nonNull(orderBase)) {

                    String barCode = offLineOrderDto.getBarCode();
                    if (Objects.nonNull(barCode) && !"null".equals(barCode)) {
                        if (Objects.nonNull(orderBase.getBatterySn()) && !"null".equals(orderBase.getBatterySn())) {
                            if (!orderBase.getBatterySn().equals(barCode)) {
                                orderBase.setBarSnReturn(barCode);
                            }
                        } else {
                            orderBase.setBatterySn(barCode);
                        }

                    }
                    orderBase.setReturnCabinetIndex(offLineOrderDto.getDoorNO());
                    orderBase.setReturnCabinetName(cabinetDevcie.getName());
                    orderBase.setReturnCabinetMac(cabinetMac);
                    orderBase.setAbnormalReason(offLineOrderDto.getOrderResultStatus());
                    String returnRemark = returnDoorNo + "号仓 " + OrderAbnormalReason.orderAbnormalReasonDescription(returnOrderStatus);
                    orderBase.setRemark(returnRemark);
                    OrderAbnormalReason orderAbnormalReason = OrderAbnormalReason.get(offLineOrderDto.getOrderResultStatus());

                    if (Objects.isNull(orderAbnormalReason)) {
                        orderBase.setRemark("未知状态");
                    } else {
                        orderBase.setRemark(orderAbnormalReason.getDescription());

                    }
                    String originCommand = orderBase.getCommand();
                    String commandRecord = orderBaseService.recordAbnormalReason(BoliweiCtrlAParam.CTRL_TYPE_REMAND, cabinetMac, offLineOrderDto.getDoorNO(), offLineOrderDto.getOrderResultStatus(), originCommand, true);
                    orderBase.setCommand(commandRecord);
                    orderBase.setUtime(nowDate);

                    if (OrderStatus.USING.getCode().equals(orderBase.getOrderStatus())) {
                        if (OrderAbnormalReason.SUCCESS_REMAND.getCode().equals(offLineOrderDto.getOrderResultStatus())) {
                            orderBase.setOrderStatus(OrderStatus.FINISH.getCode());
                        }
                    }
                    orderBaseService.updateById(orderBase);

                    message = "柜子归还订单离线缓存结果上报，" + orderBase.getOrderNo() + ",站点名称[" + cabinetDevcie.getName() + "]";
                    logOrdeNo = orderBase.getOrderNo();

                    /**
                     * 柜子快照更新
                     */
                    if (OrderAbnormalReason.SUCCESS_REMAND.getCode().equals(offLineOrderDto.getOrderResultStatus())) {
                        DeviceExtCabinetDoor deviceExtCabinetDoor = new DeviceExtCabinetDoor();
                        deviceExtCabinetDoor.setMac(cabinetMac);
                        deviceExtCabinetDoor.setSerial(offLineOrderDto.getDoorNO());
                        deviceExtCabinetDoor.setName(cabinetDevcie.getName());
                        deviceExtCabinetDoor.setBarSn(offLineOrderDto.getBarCode());
                        deviceExtCabinetDoor.setBarsnOperation(BarsnOperation.RETURN_ORDER_SOURCE.getDesc());
                        deviceExtCabinetDoor.setElectricity(0);
                        deviceExtCabinetDoor.setIsDeleted(DeleteStatus.NOT_DELETED.getCode());
                        deviceExtCabinetDoorService.updateCabinetDoorBatteryInfo(deviceExtCabinetDoor);
                    }


                } else {
                    loggerOrder.error("还订单为null,柜子{}上报订单号{}数据异常", cabinetMac, offLineOrderDto.getOrderNo());
                    message = "柜子归还订单离线缓存结果上报，还订单为null,上报订单号 " + offLineOrderDto.getOrderNo() + " 数据异常,站点名称[" + cabinetDevcie.getName() + "]";
                    logOrdeNo = offLineOrderDto.getOrderNo();
                }
                orderlogService.savaCommandLog(logOrdeNo, CommandLogType.SCAN_OFFLINE_REMAND_RESULT.getDesc(), cabinetDevcie.getMac(), offLineOrderDto.getDoorNO(),
                        offLineOrderDto.getBarCode(), Integer.valueOf(CommandLogType.SCAN_OFFLINE_REMAND_RESULT.getType()), offLineOrderDto.getOrderResultStatus().toString(),
                        message, JSONObject.toJSONString(offLineOrderDto), null, CabinetAndrProtocolFrom.CABINET.getType());

            }

        });
    }


    //==================以下是2.0 柜子订单业务流程处理=============================

    @Override
    public void borrowOrderReport(Device cabinetDevice, OrderCtrlResultData orderCtrlResultData) throws IOException {

        String cabinetMac = cabinetDevice.getMac();
        String cabinetName = cabinetDevice.getName();
        String ctrlNumber = orderCtrlResultData.getOrder_no();
        Integer cabinetDoorNo = orderCtrlResultData.getDoor_no();
        Integer resultType = orderCtrlResultData.getOrder_result_type();
        String batterySn = orderCtrlResultData.getSn();
        Integer batterySoc = orderCtrlResultData.getBatSoc();
        String remark = "";
        Date nowDate = new Date();
        OrderBase orderBase = boliweiCtrlService.getOrderFromCtrlNumber(ctrlNumber);
        if (Objects.isNull(orderBase)) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);

        }


        OrderBase updateOrderBase = new OrderBase();
        updateOrderBase.setOrderNo(orderBase.getOrderNo());
        updateOrderBase.setAbnormalReason(resultType);
        updateOrderBase.setBatterySn(batterySn);
        updateOrderBase.setRentalCabinetIndex(cabinetDoorNo);
        updateOrderBase.setRentalCabinetMac(cabinetMac);
        updateOrderBase.setRentalCabinetName(cabinetName);
        if (OrderAbnormalReason.COMMAND_TIME_OUT.getCode().equals(resultType)
                || OrderAbnormalReason.CABINET_BUSY.getCode().equals(resultType)
                || OrderAbnormalReason.RROR_REMAND_NO_BATTERY_BORROW.getCode().equals(resultType)) {
            remark = OrderAbnormalReason.orderAbnormalReasonDescription(resultType);
        } else {
            remark = cabinetDoorNo + "号仓 " + OrderAbnormalReason.orderAbnormalReasonDescription(resultType);
        }

        updateOrderBase.setRemark(remark);
        String originCommand = orderBase.getCommand();
        String commandRecord = orderBaseService.recordOrderAbnormalReason(cabinetMac, cabinetDoorNo, resultType, originCommand);
        updateOrderBase.setCommand(commandRecord);
        updateOrderBase.setRentalTime(nowDate);
        updateOrderBase.setUtime(nowDate);
        if (OrderAbnormalReason.RROR_REMAND_NO_BATTERY_BORROW.getCode().equals(resultType)) {
            /*OrderAbnormalReason.COMMAND_TIME_OUT.getCode().equals(resultType)
                    || OrderAbnormalReason.FAILURE_BORROW_OPEN_D_LOCK.getCode().equals(resultType)
                    || OrderAbnormalReason.CABINET_BUSY.getCode().equals(resultType)
                    || OrderAbnormalReason.RROR_REMAND_NO_BATTERY_BORROW.getCode().equals(resultType)*/
            updateOrderBase.setOrderStatus(OrderStatus.SYS_FINISH.getCode());//收到柜子端超时反馈，门锁打开失败，柜子繁忙的时候结束订单
        }
        orderBaseService.updateById(updateOrderBase);

        if (OrderAbnormalReason.SUCCESS_BORROW.getCode().equals(resultType) || OrderAbnormalReason.ERROR_BORROW_NOT_CLOSE_DOOR.getCode().equals(resultType)) {
            DeviceExtBattery deviceExtBattery = deviceExtBatteryService.getDeviceExtBatteryByBarCode(batterySn);
            if (Objects.nonNull(deviceExtBattery)) {
                Device deviceBattery = deviceService.getDeviceInfoBySno(deviceExtBattery.getSno());
                if (Objects.nonNull(deviceBattery)) {
                    QshdBatteryParam qshdBatteryParam = new QshdBatteryParam();
                    qshdBatteryParam.setBattery_soc(String.valueOf(batterySoc));
                    JSONObject jsonObject = (JSONObject) JSONObject.toJSON(qshdBatteryParam);
                    redisService.cacheDeviceCurrentStatus(SpecialProduct.BOLIWEI_BATTERY_PK, deviceBattery.getMac(), jsonObject);
                }

            }
            /**
             * 柜门快照更新
             */
            DeviceExtCabinetDoor deviceExtCabinetDoor = new DeviceExtCabinetDoor();
            deviceExtCabinetDoor.setMac(cabinetMac);
            deviceExtCabinetDoor.setSerial(cabinetDoorNo);
            deviceExtCabinetDoor.setName(cabinetName);
            deviceExtCabinetDoor.setBarSn("--");
            deviceExtCabinetDoor.setBarsnOperation(BarsnOperation.BORROW_ORDER_SOURCE.getDesc());
            deviceExtCabinetDoor.setElectricity(0);
            deviceExtCabinetDoor.setIsDeleted(DeleteStatus.NOT_DELETED.getCode());
            deviceExtCabinetDoorService.updateCabinetDoorBatteryInfo(deviceExtCabinetDoor);

        }

        if (OrderAbnormalReason.SUCCESS_BORROW.getCode().equals(resultType)) {
            // 记录借还操作电池日志log
            Map<String, Object> map = new HashMap<>();
            if (orderCtrlResultData.getOrder_result_type().equals(OrderAbnormalReason.SUCCESS_BORROW.getCode())) {
                // 记录借出上报电池记录
                map.put("cabinet_sno", cabinetDevice.getSno());
                map.put("cabinetName", cabinetDevice.getName());
                map.put("doorNumber", orderCtrlResultData.getDoor_no());
                map.put("node", BatteryLogNode.BORROW_ELECTRICITY.getCode());
                map.put("barCode", orderCtrlResultData.getSn());
                map.put("order_no", orderBase.getOrderNo());
                map.put("user_id", orderBase.getUserId());
                loggerOrder.info("开始往kafka中推送数据");
                batteryLogUtil.createBatteryLog(BatteryLogType.BORROW_BATTERY.getCode(), map);
            }
        }

        if (OrderAbnormalReason.FAILURE_BORROW_BATTERY_OUT.getCode().equals(resultType)) {
            User user = userService.selectById(orderBase.getUserId());
            user.setStatus(UserStatus.BLACK.getCode());
            user.setMoveInBlackTime(nowDate);
            user.setMoveOutBlackTime(null);
            user.setUtime(nowDate);
            loggerOrder.info("【换电】==借出失败 用户进入黑名单：{}，{},{}", user.getId(), user.getNickname(), user.getMobile());
            userService.updateAllColumnById(user);
            //添加操作记录
            if(Objects.nonNull(user.getOpenid())){
                userService.setUserBlack(user.getOpenid(), "超时未取出电池（系统）");
            }

            // 根据配置扣除积分
            Integer availableIntegral = user.getAvailableIntegral();
            Strategy strategy = strategyService.selectOne(new EntityWrapper<Strategy>().eq("strategy_key", StrategyKey.BLACKLIST.getCode()));
            if (strategy.getScore() > 0) {
//                if (availableIntegral > strategy.getScore()) {
//                    user.setAvailableIntegral(availableIntegral - strategy.getScore());
                    IntegralUtil.createIntegralRecords(StrategyKey.BLACKLIST.getCode(),user.getId(), strategy.getScore());
//                }
            }

        }
        redisService.deleteCacheCabinetCtrlUser(cabinetMac);

        OrderLogDto orderLogDto = new OrderLogDto();
        orderLogDto.setCabinetMac(cabinetMac);
        orderLogDto.setOrderNo(ctrlNumber);
        orderLogDto.setDoorNo(cabinetDoorNo);
        orderLogDto.setBarCode(batterySn);
        orderLogDto.setResultType(resultType);
        orderLogDto.setLogType(CommandLogType.SCAN_BORROW_ORDER_REPORT.getDesc());
        orderLogDto.setFrom(CabinetAndrProtocolFrom.CABINET.getType());
        orderLogDto.setCabinetType(1);
        orderLogDto.setUserId(orderBase.getUserId());
        orderlogService.saveOrderLog(orderLogDto);


    }

    @Override
    public void remandOrderReport(Device cabinetDevice, OrderCtrlResultData orderCtrlResultData) {
        String cabinetMac = cabinetDevice.getMac();
        String cabinetName = cabinetDevice.getName();
        String ctrlNumber = orderCtrlResultData.getOrder_no();
        Integer cabinetDoorNo = orderCtrlResultData.getDoor_no();
        Integer resultType = orderCtrlResultData.getOrder_result_type();
        String batterySn = orderCtrlResultData.getSn();
        boolean isEx = orderCtrlResultData.isIf_change_battery_process();
        Integer batSoc = orderCtrlResultData.getBatSoc();
        boolean isSuccess = (OrderAbnormalReason.SUCCESS_REMAND.getCode().equals(resultType));
        Date nowDate = new Date();
        String remark = "";

        OrderBase orderBase = boliweiCtrlService.getOrderFromCtrlNumber(ctrlNumber);

        if (Objects.isNull(orderBase)) {
            loggerOrder.error("柜子上报订单归还结果订单号不存在!!" + ctrlNumber);
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);

        }

        String diffBatteryTip = "";
        if (Objects.nonNull(batterySn)) {
            if (!batterySn.equals(orderBase.getBatterySn())) {
                diffBatteryTip = batterySn;
            }
        } else {
            diffBatteryTip = "归还电池条码为空";
        }

        OrderBase updateOrderBase = new OrderBase();
        updateOrderBase.setOrderNo(orderBase.getOrderNo());
//        updateOrderBase.setBarSnReturn(batterySn);
        updateOrderBase.setReturnCabinetIndex(cabinetDoorNo);
        updateOrderBase.setReturnCabinetMac(cabinetMac);
        updateOrderBase.setReturnCabinetName(cabinetName);

        updateOrderBase.setAbnormalReason(resultType);
        remark = cabinetDoorNo + "号仓 " + OrderAbnormalReason.orderAbnormalReasonDescription(resultType) + diffBatteryTip;
        updateOrderBase.setRemark(remark);
        updateOrderBase.setReturnTime(nowDate);
        updateOrderBase.setUtime(nowDate);
        String originCommand = orderBase.getCommand();
        String commandRecord = orderBaseService.recordOrderAbnormalReason(cabinetMac, cabinetDoorNo, resultType, originCommand);
        updateOrderBase.setCommand(commandRecord);
        if (isSuccess) {
            updateOrderBase.setOrderStatus(OrderStatus.FINISH.getCode());

            /**
             * 柜门快照更新
             */
            DeviceExtCabinetDoor deviceExtCabinetDoor = new DeviceExtCabinetDoor();
            deviceExtCabinetDoor.setMac(cabinetMac);
            deviceExtCabinetDoor.setSerial(cabinetDoorNo);
            deviceExtCabinetDoor.setName(cabinetName);
            deviceExtCabinetDoor.setBarSn(batterySn);
            deviceExtCabinetDoor.setBarsnOperation(BarsnOperation.RETURN_ORDER_SOURCE.getDesc());
            deviceExtCabinetDoor.setElectricity(0);
            deviceExtCabinetDoor.setIsDeleted(DeleteStatus.NOT_DELETED.getCode());
            deviceExtCabinetDoorService.updateCabinetDoorBatteryInfo(deviceExtCabinetDoor);


        }
        //set 租借时长
        orderBase.setReturnTime(nowDate);
        double rentalDuration = boliweiCtrlService.getRentalDuration(orderBase);
        updateOrderBase.setRentalDuration(rentalDuration);
        orderBaseService.updateById(updateOrderBase);

        //记录归还电池信息
        OrderBaseReturnBatteryInfo orderBaseReturnBatteryInfo = new OrderBaseReturnBatteryInfo();
        orderBaseReturnBatteryInfo.setOrderNo(orderBase.getOrderNo());
        orderBaseReturnBatteryInfo.setCtime(new Date());
        orderBaseReturnBatteryInfo.setReturnCabinetName(cabinetName);
        orderBaseReturnBatteryInfo.setReturnCabinetMac(cabinetMac);
        orderBaseReturnBatteryInfo.setReturnCabinetIndex(cabinetDoorNo);
        orderBaseReturnBatteryInfo.setBatterySn(orderBase.getBatterySn());
        orderBaseReturnBatteryInfo.setRentalDuration(rentalDuration);
        orderBaseReturnBatteryInfo.setBatSoc(batSoc);
        orderBaseReturnBatteryInfo.setServiceModeName(orderBase.getServiceModeName());
        orderBaseReturnBatteryInfo.setUserId(orderBase.getUserId());
        orderBaseReturnBatteryInfo.setUserName(orderBase.getUserName());
        orderBaseReturnBatteryInfoService.insert(orderBaseReturnBatteryInfo);

        if (!StringUtils.isEmpty(batterySn)) {
            if (isSuccess) {
                CabinetReportBatDto cabinetReportBatteryDto = boliweiCtrlService.initCabinetReportBatteryDto("--", cabinetMac, cabinetDoorNo, batterySn, BatteryStatus.SERVICE_CABINET.getCode(), "订单归还上报");
                boliweiCtrlService.commintBatteryWarehouse(cabinetReportBatteryDto);
            }

        }


        OrderLogDto orderLogDto = new OrderLogDto();
        orderLogDto.setCabinetMac(cabinetMac);
        orderLogDto.setOrderNo(ctrlNumber);
        orderLogDto.setDoorNo(cabinetDoorNo);
        orderLogDto.setBarCode(batterySn);
        orderLogDto.setResultType(resultType);
        orderLogDto.setLogType(CommandLogType.SCAN_RETURN_ORDER_REPORT.getDesc());
        orderLogDto.setFrom(CabinetAndrProtocolFrom.CABINET.getType());
        orderLogDto.setCabinetType(2);
        orderLogDto.setUserId(orderBase.getUserId());
        orderlogService.saveOrderLog(orderLogDto);


        loggerOrder.info("【骑士换电】用户{}在站点{}归还电池成功结束进行中的订单{}", orderBase.getUserId() + ":" + orderBase.getUserName(), cabinetName, ctrlNumber);
        Map<String, Object> map = new HashMap<>();
        map.put("cabinet_sno", cabinetDevice.getSno());
        map.put("cabinetName", cabinetDevice.getName());
        map.put("doorNumber", orderCtrlResultData.getDoor_no());
        map.put("node", BatteryLogNode.RETURN_ELECTRICITY.getCode());
        map.put("barCode", orderCtrlResultData.getSn());
        map.put("user_id", orderBase.getUserId());
        map.put("order_no", orderBase.getOrderNo());
        batteryLogUtil.createBatteryLog(BatteryLogType.BATTERY_RETURN.getCode(), map);

        if (isEx && isSuccess) {//换订单

            User user = userService.getUserByUserId(orderBase.getUserId());

            //查询用户是否存在使用中的订单，如果存在使用中的订单不需要在创建新的订单给柜子，否则柜子会多开有电池的仓门
            /**
             * TODO 2019-12-16 双电业务,判断订单双电订单类型，如果为双电，则查询订单使用中集合，单电则查询单个使用中订单
             */
           boolean isNext = checkUserOrderUsingForBorrowOrder(user,cabinetDevice);
            if (isNext) {
                OrderBase newOrder = orderBaseService.getLastCreateOrder(user);//获取用户最新创建的订单
                //判断创建的订单是否为空，或者订单的renewOrderNo 是否和当前订单order_no 不匹配
                if (Objects.isNull(newOrder)) {
                    //不匹配，则创建新的订单
                    newOrder = orderBaseService.createOrderBase(cabinetDevice, user);
                } else {
                    newOrder.setMac(cabinetMac);
                    newOrder.setRentalCabinetMac(cabinetMac);
                    newOrder.setCtime(nowDate);
                    newOrder.setRentalCabinetName(cabinetName);
                    newOrder.setSno(cabinetDevice.getSno());
                }

                newOrder.setOrderStatus(OrderStatus.USING.getCode());

                String doorCodingStatusStr = redisService.getCabinet2DoorCodingStatus(cabinetMac);
                if (StringUtils.isNotEmpty(doorCodingStatusStr) && !"null".equals(doorCodingStatusStr)) {
                    Integer doorCodingStatus = Integer.valueOf(doorCodingStatusStr);
                    if (DoorCodingStatus.UNCODED.getStatus().equals(doorCodingStatus)) {
                        newOrder.setOrderStatus(OrderStatus.SYS_FINISH.getCode());
                        newOrder.setRemark("柜子未设置仓门编码");
                        orderBaseService.updateById(newOrder);
                        return;
                    }
                }

                orderBaseService.updateById(newOrder);

//            //先清掉订单上一次的控制状态
//            redisService.deleteBoliweiCabinetCtrlState(remandOrderNumber);
                loggerOrder.info("【骑士换电】用户{}在站点{}开始借电池，生成新的借订单{}", orderBase.getUserId() + ":" + orderBase.getUserName(), cabinetName, newOrder.getOrderNo());
                CabinetAndrProtocol cabinetAndrProtocol = new CabinetAndrProtocol();
                cabinetAndrProtocol.setMac(cabinetMac);
                cabinetAndrProtocol.setType(CabinetAndrProtocolType.SEND_BORROW.getType());
                cabinetAndrProtocol.setFrom(CabinetAndrProtocolFrom.SERVER.getType());
                cabinetAndrProtocol.setTs(System.currentTimeMillis());
                OrderCtrlData orderCtrlData = new OrderCtrlData();
                orderCtrlData.setOrder_no(BoliweiUtil.generatorCtrlNumber(newOrder.getOrderNo()));
                orderCtrlData.setIf_change_battery_process(true);
                Gson gson = new Gson();
                String str = gson.toJson(orderCtrlData);
                cabinetAndrProtocol.setData(str);
                SendCabinetEvent cabinetEvent = new SendCabinetEvent(this);
                cabinetEvent.setCabinetAndrProtocol(cabinetAndrProtocol);
                applicationEventPublisher.publishEvent(cabinetEvent);

                boliweiCtrlService.checkSendCommandAck(cabinetAndrProtocol, newOrder, null);

            } else {
                //loggerOrder.error("===逻辑上不存在的情况用户:{}订单:{}", user.getUsername(), usingOrder.getOrderNo());
                loggerOrder.error("===已存在使用中订单:{}", user.getId());
            }


        }
        redisService.deleteCacheCabinetCtrlUser(cabinetMac);
    }

    @Override
    public void qrCodeOrderReport(Device cabinetDevice, CabinetAndrProtocol cabinetAndrProtocol) {
        loggerOrder.info("二维码订单结果上报:" + cabinetAndrProtocol.toString());
        CabinetScanQrCodeResultData orderQrCodeResultData = new Gson().fromJson(cabinetAndrProtocol.getData().toString(), CabinetScanQrCodeResultData.class);
        boolean isOnlineResult = orderQrCodeResultData.is_online();
        String returnOrderNo = orderQrCodeResultData.getReturnOrderNo();
        String returnOrderBarCode = orderQrCodeResultData.getReturnBarCode();
        Integer returnOrderResultType = orderQrCodeResultData.getReturnType();
        Integer returnDoorNo = orderQrCodeResultData.getReturnDoorNo();
        String returnRemark = "";
        String borrowRemark = "";
        String cabinetMac = cabinetDevice.getMac();
        String cabinetName = cabinetDevice.getName();
        Date orderTime = new Date(orderQrCodeResultData.getOrder_ts());
        Date nowDate = new Date();


        String borrowOrderNo = orderQrCodeResultData.getBorrowOrderNo();
        String borrowBarCode = orderQrCodeResultData.getBorrowBarCode();
        Integer borrowDoorNo = orderQrCodeResultData.getBorrowDoorNo();
        Integer borrowOrderResultType = orderQrCodeResultData.getBorrowType();

        boolean isValidTime = orderQrCodeResultData.isValidTime();

        if (isOnlineResult) {//柜子一直处于在线的时候的结果上报
            CabinetPinOrder cabinetPinOrder = null;
            /***=======先更新pinOrder========**/
            if (StringUtils.isNotEmpty(borrowOrderNo)) {
                EntityWrapper<CabinetPinOrder> wrapper = new EntityWrapper<>();
                wrapper.eq("order_no", borrowOrderNo)
                        .orderBy("id", false)
                        .last("limit 1");
                cabinetPinOrder = cabinetPinOrderService.selectOne(wrapper);
            }


            if (Objects.isNull(cabinetPinOrder)) {
                cabinetPinOrder = cabinetPinOrderService.getUserAlreadyUsedPinOrderByRetrunOrderNo(returnOrderNo);//根据用户归还的订单号获取用户已经领用的二维码或者pin 码订单

            }

            if (!isValidTime) {
                cabinetPinOrder.setRemark(OrderAbnormalReason.QRCODE_ORDER_TIMEOUT_FAILURE.getDescription());
                cabinetPinOrder.setPinStatus(DevicePinStatus.CONSUMED.getCode());
                cabinetPinOrder.setInOrderStatus(OrderAbnormalReason.QRCODE_ORDER_TIMEOUT_FAILURE.getCode());
                cabinetPinOrder.setInOrderStatus(OrderAbnormalReason.QRCODE_ORDER_TIMEOUT_FAILURE.getCode());
                cabinetPinOrder.setUtime(nowDate);
                cabinetPinOrderService.updateById(cabinetPinOrder);
                return;
            }
//在二维码归还结果上报的时候，当用户展示二维码给柜子扫描，柜子扫描到二维码之后先上报结果，
// 并且returnType 为2106 此时业务后台修改二维码的状态为已消费，然后用户在进行换电之后柜子再次上报换电结果
            if (OrderAbnormalReason.PREPARE_RETURN_ORDER.getCode().equals(returnOrderResultType)) {
                cabinetPinOrder.setPinStatus(DevicePinStatus.CONSUMED.getCode());
                cabinetPinOrder.setUtime(nowDate);
                cabinetPinOrderService.updateById(cabinetPinOrder);

                EntityWrapper<CabinetPinOrder> wrapper = new EntityWrapper<>();
                wrapper.eq("remand_order_no", returnOrderNo)
                        .eq("pin_status", DevicePinStatus.ALREADYUSED.getCode())
                        .lt("ctime", cabinetPinOrder.getCtime())
                        .orderBy("id", false);
                List<CabinetPinOrder> cabinetPinOrderList = cabinetPinOrderService.selectList(wrapper);
                List<CabinetPinOrder> updateCabinetPinQrOrderStatus = new ArrayList<>();
                for (int i = 0; i < cabinetPinOrderList.size(); i++) {
                    CabinetPinOrder qrCodeOrder = cabinetPinOrderList.get(i);
                    qrCodeOrder.setPinStatus(DevicePinStatus.EXPIRED.getCode());
                    updateCabinetPinQrOrderStatus.add(qrCodeOrder);
                }
                if (updateCabinetPinQrOrderStatus.size() > 0) {
                    cabinetPinOrderService.updateBatchById(updateCabinetPinQrOrderStatus);
                }

                return;
            }
            if (Objects.isNull(cabinetPinOrder)) {
                cabinetPinOrder = cabinetPinOrderService.getUserConsumedPinOrderByRetrunOrderNo(returnOrderNo);//根据用户归还的订单号获取用户已消费的二维码或者pin 码订单

            }

            cabinetPinOrder.setQrCodeType(orderQrCodeResultData.getOpt_type());
            cabinetPinOrder.setIsOnline(true);
            cabinetPinOrder.setCabinetMac(cabinetMac);
            cabinetPinOrder.setCabinetName(cabinetName);

            cabinetPinOrder.setInBarSn(returnOrderBarCode);//归还电池sn
            cabinetPinOrder.setInIdx(returnDoorNo);//归还电池仓门
            cabinetPinOrder.setInOrderStatus(returnOrderResultType);//归还状态
            cabinetPinOrder.setRemandOrderNo(returnOrderNo);//归还的订单号
            String pinOrderRemark;
            pinOrderRemark = "归还:" + OrderAbnormalReason.orderAbnormalReasonDescription(returnOrderResultType);

            cabinetPinOrder.setOutOrderStatus(borrowOrderResultType);
            cabinetPinOrder.setOutIdx(borrowDoorNo);
            cabinetPinOrder.setOutBarSn(borrowBarCode);
            cabinetPinOrder.setUtime(nowDate);
            pinOrderRemark = pinOrderRemark + "  借出:" + OrderAbnormalReason.orderAbnormalReasonDescription(borrowOrderResultType);
            cabinetPinOrder.setRemark(pinOrderRemark);
            cabinetPinOrder.setPinStatus(DevicePinStatus.CONSUMED.getCode());
            cabinetPinOrderService.updateById(cabinetPinOrder);
            /***=======更新pinOrder=结束======**/

            boolean isReturnSuccess = false;
            if (OrderAbnormalReason.SUCCESS_REMAND.getCode().equals(returnOrderResultType)) {//2105 归还成功
                isReturnSuccess = true;
            }
            OrderBase returnOrder = orderBaseService.getOrderBaseByOrderNo(returnOrderNo);
            if (Objects.isNull(returnOrder)) {
                returnOrder = orderBaseService.getUsingOrderByUserId(cabinetPinOrder.getUserId()); //中间存在离线二维码的使用，且柜子没有上报到业务后台进行冲销，针对这种情况，则查询到当前进行中的订单，则结束处理
                returnOrderNo = returnOrder.getOrderNo();
            } else {

                OrderBase currentOrderBase = orderBaseService.getUsingOrderByUserId(cabinetPinOrder.getUserId());
                if (Objects.nonNull(currentOrderBase)) {
                    if (returnOrder.getCtime().before(currentOrderBase.getCtime())) {
                        returnOrderNo = currentOrderBase.getOrderNo();
                    }
                }
            }


            if (Objects.nonNull(returnOrder)) { //不为空说明订单是没有断掉且连续的
                OrderBase updateReturnOrderBase = new OrderBase();
                updateReturnOrderBase.setOrderNo(returnOrderNo);
//                updateReturnOrderBase.setBarSnReturn(returnOrderBarCode);
                updateReturnOrderBase.setReturnCabinetIndex(returnDoorNo);
                updateReturnOrderBase.setReturnCabinetMac(cabinetMac);
                updateReturnOrderBase.setReturnCabinetName(cabinetName);
                updateReturnOrderBase.setAbnormalReason(returnOrderResultType);

                String diffBatteryTip = "";
                if (OrderAbnormalReason.FAILURE_REMAND_BATTERY_CHECK.getCode().equals(returnOrderResultType)) {
                    diffBatteryTip = returnOrderBarCode;
                }

                returnRemark = returnDoorNo + "号仓 " + OrderAbnormalReason.orderAbnormalReasonDescription(returnOrderResultType) + diffBatteryTip;
                updateReturnOrderBase.setRemark(returnRemark);
                updateReturnOrderBase.setReturnTime(orderTime);
                updateReturnOrderBase.setUtime(nowDate);
                String returnOrderCommand = returnOrder.getCommand();
                String commandRecord = orderBaseService.recordOrderAbnormalReason(cabinetMac, returnDoorNo, returnOrderResultType, returnOrderCommand);
                updateReturnOrderBase.setCommand(commandRecord);
                if (isReturnSuccess) {
                    updateReturnOrderBase.setOrderStatus(OrderStatus.FINISH.getCode());

                    DeviceExtCabinetDoor deviceExtCabinetDoor = new DeviceExtCabinetDoor();
                    deviceExtCabinetDoor.setMac(cabinetMac);
                    deviceExtCabinetDoor.setSerial(returnDoorNo);
                    deviceExtCabinetDoor.setName(cabinetName);
                    deviceExtCabinetDoor.setBarSn(returnOrderBarCode);
                    deviceExtCabinetDoor.setBarsnOperation(BarsnOperation.RETURN_ORDER_SOURCE.getDesc());
                    deviceExtCabinetDoor.setElectricity(0);
                    deviceExtCabinetDoor.setIsDeleted(DeleteStatus.NOT_DELETED.getCode());
                    deviceExtCabinetDoorService.updateCabinetDoorBatteryInfo(deviceExtCabinetDoor);

                }

                orderBaseService.updateById(updateReturnOrderBase);


                OrderLogDto orderLogDto = new OrderLogDto();
                orderLogDto.setCabinetMac(cabinetMac);
                orderLogDto.setOrderNo(returnOrderNo);
                orderLogDto.setDoorNo(returnDoorNo);
                orderLogDto.setBarCode(returnOrderBarCode);
                orderLogDto.setResultType(returnOrderResultType);
                orderLogDto.setLogType(CommandLogType.QRCODE_RETURN_ORDER_REPORT.getDesc());
                orderLogDto.setFrom(CabinetAndrProtocolFrom.CABINET.getType());
                orderLogDto.setCabinetType(2);
                orderLogDto.setUserId(cabinetPinOrder.getUserId());
                orderlogService.saveOrderLog(orderLogDto);


            } else {
                loggerOrder.error("======>>>>柜子上报数据出现异常，用户无进行中的订单，柜子却上报了换电二维码的结果到业务后台!!!!<<<=====");
                //此地方不能抛出异常，否则用户手上会多出电池且无借订单更新
            }

            //此时借订单表是不存在借订单的,把二维码中的借订单还原到订单表中
//            OrderBase borrowOrder = orderBaseService.getOrderBaseByOrderNo (borrowOrderNo);
            OrderBase borrowOrder = new OrderBase();
            borrowOrder.setOrderNo(borrowOrderNo);
            borrowOrder.setAbnormalReason(borrowOrderResultType);
            borrowOrder.setBatterySn(borrowBarCode);
            borrowOrder.setRentalCabinetIndex(borrowDoorNo);
            borrowOrder.setRentalCabinetMac(cabinetMac);
            borrowOrder.setRentalCabinetName(cabinetName);
            borrowOrder.setServiceModeName(cabinetDevice.getCity());
            borrowRemark = borrowDoorNo + "号仓 " + OrderAbnormalReason.orderAbnormalReasonDescription(borrowOrderResultType);
            borrowOrder.setRemark(borrowRemark);
            String originCommand = "";
            String borrowOrderCommand = orderBaseService.recordOrderAbnormalReason(cabinetMac, borrowDoorNo, borrowOrderResultType, originCommand);
            borrowOrder.setCommand(borrowOrderCommand);
            borrowOrder.setRentalTime(orderTime);
            borrowOrder.setUtime(nowDate);
            borrowOrder.setCtime(nowDate);
            borrowOrder.setSno(cabinetDevice.getSno());
            borrowOrder.setMac(cabinetDevice.getMac());
            borrowOrder.setOrderType(OrderType.QRCODE_ONLINE.getCode());

            borrowOrder.setLaunchAreaId(cabinetDevice.getLaunchAreaId());
            borrowOrder.setLaunchAreaName(cabinetDevice.getLaunchAreaName());
            User currentUser = userService.getUserByUserId(cabinetPinOrder.getUserId());
            borrowOrder.setUserId(currentUser.getId());
            borrowOrder.setUserName(currentUser.getNickname());

            if (cabinetDevice.getOwnerId() != null) {
                borrowOrder.setSysUserId(cabinetDevice.getOwnerId());
            } else {
                borrowOrder.setSysUserId(cabinetDevice.getSysUserId());
            }


            if (isReturnSuccess) {
                if (OrderAbnormalReason.NO_BATTERY_BORROW.getCode().equals(borrowOrderResultType)) {
                    /*OrderAbnormalReason.COMMAND_TIME_OUT.getCode().equals(borrowOrderResultType)
                            || OrderAbnormalReason.FAILURE_BORROW_OPEN_D_LOCK.getCode().equals(borrowOrderResultType)
                            || OrderAbnormalReason.CABINET_BUSY.getCode().equals(borrowOrderResultType)
                            || OrderAbnormalReason.NO_BATTERY_BORROW.getCode().equals(borrowOrderResultType)
                            || OrderAbnormalReason.RROR_REMAND_NO_BATTERY_BORROW.getCode().equals(borrowOrderResultType)*/
                    borrowOrder.setOrderStatus(OrderStatus.SYS_FINISH.getCode());//收到柜子端超时反馈，门锁打开失败，柜子繁忙的时候结束订单
                } else {
                    borrowOrder.setOrderStatus(OrderStatus.USING.getCode());
                    if (OrderAbnormalReason.SUCCESS_BORROW.getCode().equals(borrowOrderResultType) || OrderAbnormalReason.ERROR_BORROW_NOT_CLOSE_DOOR.getCode().equals(borrowOrderResultType)) {
                        /**
                         * 柜门快照更新
                         */
                        DeviceExtCabinetDoor deviceExtCabinetDoor = new DeviceExtCabinetDoor();
                        deviceExtCabinetDoor.setMac(cabinetMac);
                        deviceExtCabinetDoor.setSerial(borrowDoorNo);
                        deviceExtCabinetDoor.setName(cabinetName);
                        deviceExtCabinetDoor.setBarSn("--");
                        deviceExtCabinetDoor.setBarsnOperation(BarsnOperation.BORROW_ORDER_SOURCE.getDesc());
                        deviceExtCabinetDoor.setElectricity(0);
                        deviceExtCabinetDoor.setIsDeleted(DeleteStatus.NOT_DELETED.getCode());
                        deviceExtCabinetDoorService.updateCabinetDoorBatteryInfo(deviceExtCabinetDoor);
                    }
                }
                orderBaseService.insert(borrowOrder);
            }

            OrderLogDto orderLogDto = new OrderLogDto();
            orderLogDto.setCabinetMac(cabinetMac);
            orderLogDto.setOrderNo(borrowOrderNo);
            orderLogDto.setDoorNo(borrowDoorNo);
            orderLogDto.setBarCode(borrowBarCode);
            orderLogDto.setResultType(borrowOrderResultType);
            orderLogDto.setLogType(CommandLogType.QRCODE_BORROW_ORDER_REPORT.getDesc());
            orderLogDto.setFrom(CabinetAndrProtocolFrom.CABINET.getType());
            orderLogDto.setCabinetType(2);
            orderLogDto.setUserId(cabinetPinOrder.getUserId());
            orderlogService.saveOrderLog(orderLogDto);


        } else {//离线订单结果
            CabinetPinOrder cabinetPinOrder = cabinetPinOrderService.getUserAlreadyUsedPinOrderByRetrunOrderNo(returnOrderNo);
            if (Objects.isNull(cabinetPinOrder)) {
                loggerOrder.error("===orderQrCodeResultData===" + orderQrCodeResultData.toString());
                return;
            }

            if (!isValidTime) {
                cabinetPinOrder.setRemark("二维码超时失效");
                cabinetPinOrder.setPinStatus(DevicePinStatus.CONSUMED.getCode());
                cabinetPinOrderService.updateById(cabinetPinOrder);
                return;
            }

            if (Objects.isNull(cabinetPinOrder)) {
                cabinetPinOrder = cabinetPinOrderService.getUserConsumedPinOrderByRetrunOrderNo(returnOrderNo);//根据用户归还的订单号获取用户已消费的二维码或者pin 码订单

            }

            cabinetPinOrder.setQrCodeType(orderQrCodeResultData.getOpt_type());
            cabinetPinOrder.setIsOnline(false);
            cabinetPinOrder.setCabinetMac(cabinetMac);
            cabinetPinOrder.setCabinetName(cabinetName);

            cabinetPinOrder.setInBarSn(returnOrderBarCode);//归还电池sn
            cabinetPinOrder.setInIdx(returnDoorNo);//归还电池仓门
            cabinetPinOrder.setInOrderStatus(returnOrderResultType);//归还状态
            cabinetPinOrder.setRemandOrderNo(returnOrderNo);//归还的订单号
            String pinOrderRemark;
            pinOrderRemark = "归还:" + OrderAbnormalReason.orderAbnormalReasonDescription(returnOrderResultType);

            cabinetPinOrder.setOutOrderStatus(borrowOrderResultType);
            cabinetPinOrder.setOutIdx(borrowDoorNo);
            cabinetPinOrder.setOutBarSn(borrowBarCode);
            cabinetPinOrder.setUtime(nowDate);
            pinOrderRemark = pinOrderRemark + "  借出:" + OrderAbnormalReason.orderAbnormalReasonDescription(borrowOrderResultType);
            cabinetPinOrder.setRemark(pinOrderRemark);
            cabinetPinOrder.setPinStatus(DevicePinStatus.CONSUMED.getCode());
            cabinetPinOrderService.updateById(cabinetPinOrder);

            //离线的二维码订单结果上报，判断在这归还的订单号是否就是用户正在使用中的订单号


        }

    }

    @Override
    public PinOrderSyncResultDto pinCodeOrderSyncToCabinet2(PinOrderResultDto pinOrderResultDto) {
        loggerOrder.info("柜子上报的pin 码换电结果为:{}", new Gson().toJson(pinOrderResultDto));
        PinOrderSyncResultDto pinOrderSyncResultDto = new PinOrderSyncResultDto();
        String cabinetMac = pinOrderResultDto.getCabinetMac().toLowerCase();
        if (StringUtils.isEmpty(cabinetMac)) {
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        Device device = deviceService.getDeviceByMac(cabinetMac);
        if (Objects.isNull(device)) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }

        if (pinOrderResultDto.isOnlineResult()) {//在线pin 码订单结果上报
            if (pinOrderResultDto.getOrderListDtos().size() > 1) {
                loggerOrder.error("站点mac:{} PIN码结果上报存在问题，在线pin 码结果上报为多个{}", cabinetMac, pinOrderResultDto.getOrderListDtos().toString());
                LeaseException.throwSystemException(LeaseExceEnums.DEVICE_CABINET_PIN_ORDER_REPORT_MANY);
            }
            PinOrderListDto pinOrder = pinOrderResultDto.getOrderListDtos().get(0);
            EntityWrapper<CabinetPinKey> wrapper = new EntityWrapper<>();
            wrapper.eq("cabinet_mac", cabinetMac)
                    .eq("pinkey", pinOrder.getPinkey())
                    .orderBy("ctime", false)
                    .last("limit 1");
            CabinetPinKey cabinetPinKey = cabinetPinKeyService.selectOne(wrapper);
            if (cabinetPinKey == null) {
                //查询为空
                loggerOrder.error("柜子{}未查询到pinkey:{} ", cabinetMac, pinOrder.getPinkey());
                LeaseException.throwSystemException(LeaseExceEnums.DEVICE_CABINET_PIN_ORDER_NOT_FOUND);
            }

            if (OrderInOrOutType.RETURN_ORDER.getType().equals(pinOrder.getOrderInOrOutType())) {//归还订单结果上报
                if (syncReturnPinOrder(device, pinOrder, cabinetPinKey)) {//目前pin 码是换电码，所以归还成功之后创建借订单
                    OrderBase orderBase = createPinCodeBorrowOrder(device, cabinetPinKey.getUserId(), pinOrder.getOrderNo());
                    pinOrderSyncResultDto.setBorrowOrderNo(orderBase.getOrderNo());
                    return pinOrderSyncResultDto;
                }
            } else if (OrderInOrOutType.RENTAL_ORDER.getType().equals(pinOrder.getOrderInOrOutType())) {//借订单结果上报
                OrderBase borrowOrder = syncBorrowPinOrder(device, pinOrder, cabinetPinKey);
                pinOrderSyncResultDto.setBorrowOrderNo(borrowOrder.getOrderNo());
                boolean isok =redisService.deleteUserOrderPinKeyCache(cabinetPinKey.getCabinetMac(),pinOrder.getOrderNo(), cabinetPinKey.getUserId() + "");
                if(!isok) {
                    //TODO 兼容双电删除失败的情况,可能为旧流程未删除
                    redisService.deleteUserCabinetPinKeyCache(cabinetPinKey.getCabinetMac(), cabinetPinKey.getUserId() + "");
                }
            }


            //查询pinOrder   根据pin码ID 查询
            EntityWrapper<CabinetPinOrder> selectWrapper = new EntityWrapper<>();
            selectWrapper.eq("cabinet_mac", device.getMac()).eq("pin_id", cabinetPinKey.getId());
            CabinetPinOrder cabinetPinOrder = cabinetPinOrderService.selectOne(selectWrapper);
            if (DevicePinStatus.ALREADYUSED.getCode().equals(cabinetPinOrder.getPinStatus())) {
                cabinetPinOrder.setPinStatus(DevicePinStatus.CONSUMED.getCode());
                cabinetPinOrder.setIsOnline(true);
                cabinetPinOrderService.updateById(cabinetPinOrder);

            }

        } else {//柜子离线后缓存的pin 码订单结果上报
            List<CabinetPinOrder> cabinetPinOrderList = new ArrayList<>();
            List<PinOrderListDto> orderList = pinOrderResultDto.getOrderListDtos();
            for (int i = 0; i < orderList.size(); i++) {
                PinOrderListDto pinOrderListDto = orderList.get(i);
                CabinetPinOrder cabinetPinOrder = cabinetPinOrderService.getCabinetPinOrder(cabinetMac, pinOrderListDto.getPinkey());

                if (Objects.isNull(cabinetPinOrder)) {
                    loggerOrder.warn("查询消费pin 码记录:柜子{}上报的pin码{}查询不到", cabinetMac, pinOrderListDto.getPinkey());
                    cabinetPinOrder = cabinetPinOrderService.getConsumedCabinetPinOrder(cabinetMac, pinOrderListDto.getPinkey());
                }

                if (Objects.nonNull(cabinetPinOrder)) {
                    long orderEndTimeLong = pinOrderListDto.getOrder_end_time();
                    Date orderEndTimeDate = new Date(orderEndTimeLong);
                    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    String orderEndTimeStr = simpleDateFormat.format(orderEndTimeDate);
                    if (OrderInOrOutType.RETURN_ORDER.getType().equals(pinOrderListDto.getOrderInOrOutType())) {//归还订单结果同步
                        cabinetPinOrder.setInBarSn(pinOrderListDto.getBarCode());
                        cabinetPinOrder.setInIdx(pinOrderListDto.getDoorNo());
                        cabinetPinOrder.setInOrderStatus(pinOrderListDto.getOrderResultType());
                        String orderAbnormalReasonStr = "";
                        if (Objects.isNull(OrderAbnormalReason.get(pinOrderListDto.getOrderResultType()))) {
                            orderAbnormalReasonStr = OrderAbnormalReason.UNKNOW_STATUS.getDescription();
                        } else {
                            orderAbnormalReasonStr = orderEndTimeStr + OrderAbnormalReason.get(pinOrderListDto.getOrderResultType()).getDescription();
                        }
                        cabinetPinOrder.setRemark(cabinetPinOrder.getRemark() + " 发生时间:" + orderAbnormalReasonStr);
                    } else if (OrderInOrOutType.RENTAL_ORDER.getType().equals(pinOrderListDto.getOrderInOrOutType())) {//租借订单结果同步

                        cabinetPinOrder.setOutBarSn(pinOrderListDto.getBarCode());
                        cabinetPinOrder.setOutIdx(pinOrderListDto.getDoorNo());
                        cabinetPinOrder.setOutOrderStatus(pinOrderListDto.getOrderResultType());
                        cabinetPinOrder.setRemark(cabinetPinOrder.getRemark() + " 发生时间:" + orderEndTimeStr + OrderAbnormalReason.get(pinOrderListDto.getOrderResultType()).getDescription());
                    }
                    cabinetPinOrder.setIsOnline(false);
                    cabinetPinOrder.setPinStatus(DevicePinStatus.CONSUMED.getCode());
                    cabinetPinOrder.setCabinetName(device.getName());
                    cabinetPinOrder.setCabinetMac(cabinetMac);
                    cabinetPinOrder.setUtime(new Date());
                    cabinetPinOrderList.add(cabinetPinOrder);
                    //更新pin key 表的状态为已消费
                    CabinetPinKey cabinetPinKey = cabinetPinKeyService.selectById(cabinetPinOrder.getPinId());
                    if (Objects.nonNull(cabinetPinKey)) {
                        cabinetPinKey.setStatus(DevicePinStatus.CONSUMED.getCode());
                        cabinetPinKey.setUtime(new Date());
                        cabinetPinKeyService.updateById(cabinetPinKey);
                    }

                }
            }
            if (cabinetPinOrderList.size() > 0) {
                cabinetPinOrderService.updateBatchById(cabinetPinOrderList);
            } else {
                loggerOrder.error("无法同步一个空数据,客户端上传的订单数据异常，离线订单数据为零");
//                    LeaseException.throwSystemException (LeaseExceEnums.DEVICE_CABINET_POST_PARAM_ERROR);
            }

        }

        return pinOrderSyncResultDto;
    }


    private boolean syncReturnPinOrder(Device device, PinOrderListDto pinOrder, CabinetPinKey cabinetPinKey) {
        OrderBase returnOrderBase = orderBaseService.selectById(pinOrder.getOrderNo());
        if (Objects.isNull(returnOrderBase)) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
        }

        Integer cabinetDoorNo = pinOrder.getDoorNo();
        String cabinetMac = device.getMac();
        String cabinetName = device.getName();
        Integer returnOrderResultType = pinOrder.getOrderResultType();
        String returnBarCode = pinOrder.getBarCode();

        String tip = "";

        if (Objects.nonNull(returnBarCode)) {
            if (!returnBarCode.equals(returnOrderBase.getBatterySn())) {
                returnOrderBase.setBarSnReturn(returnBarCode);
                tip = "pin码换电对不上电池sn，还sn:" + returnBarCode;
            }
        } else {
            tip = "pin码换电,订单中没有电池条码，还sn:" + returnBarCode;
        }


        returnOrderBase.setReturnCabinetIndex(cabinetDoorNo);
        returnOrderBase.setReturnCabinetMac(cabinetMac);
        returnOrderBase.setReturnCabinetName(cabinetName);
        if (OrderAbnormalReason.SUCCESS_REMAND.getCode().equals(returnOrderResultType)) {
            returnOrderBase.setOrderStatus(OrderStatus.FINISH.getCode());

            /**
             * 柜门快照更新
             */
            DeviceExtCabinetDoor deviceExtCabinetDoor = new DeviceExtCabinetDoor();
            deviceExtCabinetDoor.setMac(cabinetMac);
            deviceExtCabinetDoor.setSerial(cabinetDoorNo);
            deviceExtCabinetDoor.setName(cabinetName);
            deviceExtCabinetDoor.setBarSn(returnBarCode);
            deviceExtCabinetDoor.setBarsnOperation(BarsnOperation.RETURN_ORDER_SOURCE.getDesc());
            deviceExtCabinetDoor.setElectricity(0);
            deviceExtCabinetDoor.setIsDeleted(DeleteStatus.NOT_DELETED.getCode());
            deviceExtCabinetDoorService.updateCabinetDoorBatteryInfo(deviceExtCabinetDoor);
        }

        Integer resultType = pinOrder.getOrderResultType();
        returnOrderBase.setAbnormalReason(resultType);
        String doorTip = "";
        if (OrderAbnormalReason.RETURN_BATTERY_SUCCESS_NOT_CLOSE_DOOR.getCode().equals(resultType)) {
            doorTip = cabinetDoorNo + "号";
        }
        String remark = doorTip + OrderAbnormalReason.orderAbnormalReasonDescription(resultType) + tip;
        returnOrderBase.setRemark(remark);
        String progressOrderRecoder = returnOrderBase.getCommand();
        String commandRecord = orderBaseService.recordOrderAbnormalReason(device.getMac(), cabinetDoorNo, resultType, progressOrderRecoder);
        if (commandRecord.length() > 600) {
            commandRecord = commandRecord.substring(commandRecord.length() - 600, commandRecord.length());
        }
        returnOrderBase.setCommand(commandRecord);
        returnOrderBase.setReturnTime(new Date());
        loggerOrder.warn("【Pin码换电】==归还成功 订单更新内容==>{}", JSONObject.toJSONString(returnOrderBase));

        //设置订单时长
        Double rentalDuration = boliweiCtrlService.getRentalDuration(returnOrderBase);
        returnOrderBase.setRentalDuration(rentalDuration);
        boolean result = orderBaseService.updateById(returnOrderBase);


        if (StringUtils.isNotEmpty(returnBarCode)) {
            CabinetReportBatDto cabinetReportBatteryDto = boliweiCtrlService.initCabinetReportBatteryDto("--", device.getMac(), cabinetDoorNo, returnBarCode, BatteryStatus.SERVICE_CABINET.getCode(), "pin码订单归还上报");
            boliweiCtrlService.commintBatteryWarehouse(cabinetReportBatteryDto);
        }

        OrderLogDto orderLogDto = new OrderLogDto();
        orderLogDto.setCabinetMac(cabinetMac);
        orderLogDto.setOrderNo(returnOrderBase.getOrderNo());
        orderLogDto.setDoorNo(cabinetDoorNo);
        orderLogDto.setBarCode(returnBarCode);
        orderLogDto.setResultType(returnOrderResultType);
        orderLogDto.setLogType(CommandLogType.PIN_RETURN_ORDER_REPORT.getDesc());
        orderLogDto.setFrom(CabinetAndrProtocolFrom.CABINET.getType());
        orderLogDto.setCabinetType(2);
        orderLogDto.setUserId(returnOrderBase.getUserId());
        orderlogService.saveOrderLog(orderLogDto);


        CabinetPinOrder cabinetPinOrder = cabinetPinOrderService.getPinCodeOrderByPinCodeId(cabinetPinKey.getId());
        cabinetPinOrder.setInOrderStatus(returnOrderResultType);
        cabinetPinOrder.setInBarSn(returnBarCode);
        cabinetPinOrder.setInIdx(cabinetDoorNo);
        cabinetPinOrder.setRemandOrderNo(returnOrderBase.getOrderNo());
        cabinetPinOrder.setRemark(remark);
        cabinetPinOrderService.updateById(cabinetPinOrder);

        return result;
    }


    /**
     * 柜子在线pin 码换电，用户归还电池成功之后创建用户借出的订单发送给柜子借订单号用于借出电池
     *
     * @param cabinetDevice
     * @param userId
     * @param returnOrderNo 归还订单号
     * @return
     */
    private OrderBase createPinCodeBorrowOrder(Device cabinetDevice, Integer userId, String returnOrderNo) {
        String cabinetMac = cabinetDevice.getMac();
        String cabinetName = cabinetDevice.getName();
        String cabinetSno = cabinetDevice.getSno();
        //查询用户是否存在使用中的订单，如果存在使用中的订单不需要在创建新的订单给柜子，否则柜子会多开有电池的仓门
        User user = userService.getUserByUserId(userId);
        Date nowDate = new Date();
        /**
         * TODO 2019-12-16 双电业务,判断订单双电订单类型，如果为双电，则查询订单使用中集合，单电则查询单个使用中订单
         */
        boolean isNext = checkUserOrderUsingForBorrowOrder(user,cabinetDevice);
        loggerOrder.warn("PIN码归还成功，是否可进行换{}",isNext);

        if (isNext) {
            OrderBase newOrder = orderBaseService.getLastCreateOrder(user);//获取用户最新创建的订单
            //判断创建的订单是否为空，或者订单的renewOrderNo 是否和当前订单order_no 不匹配
            if (newOrder == null) {
                newOrder = orderBaseService.createOrderBase(cabinetDevice, user);
            } else {
                newOrder.setMac(cabinetMac);
                newOrder.setRentalCabinetMac(cabinetMac);
                newOrder.setRentalCabinetName(cabinetName);
                newOrder.setSno(cabinetSno);
            }
            newOrder.setOrderType(OrderType.PIN_ONLINE.getCode());//设置订单类型为在线pin 码换电
            newOrder.setOrderStatus(OrderStatus.USING.getCode());
            newOrder.setCtime(nowDate);
            newOrder.setUtime(nowDate);
            OrderBase returnOrderBase = orderBaseService.selectById(returnOrderNo);
            if(Objects.nonNull(returnOrderBase)){
                newOrder.setFromType(returnOrderBase.getFromType());
            }
            orderBaseService.updateById(newOrder);
            return newOrder;

        }
        return new OrderBase();
    }


    /**
     * 柜子在线pin 码换电，同步保存柜子上报的pin码借出电池的订单结果
     * 2.0 的柜子
     *
     * @param device
     * @param pinOrder
     */
    private OrderBase syncBorrowPinOrder(Device device, PinOrderListDto pinOrder, CabinetPinKey cabinetPinKey) {
        String borrowOrderNo = pinOrder.getOrderNo();
        if (StringUtils.isEmpty(borrowOrderNo)) {
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }

        OrderBase orderBase = orderBaseService.selectById(borrowOrderNo);

        if (Objects.isNull(orderBase)) {
            loggerOrder.error("pin 码换订，柜子{}上报订单号{}无法找到借订单，柜子上报有误!!", device.getMac(), pinOrder.getOrderNo());
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);

        }

        String borrowBarCode = pinOrder.getBarCode();
        Integer cabinetDoorNo = pinOrder.getDoorNo();
        String cabinetMac = device.getMac();
        String cabinetName = device.getName();
        Integer resultType = pinOrder.getOrderResultType();
        orderBase.setAbnormalReason(resultType);
        String doorTip = "";
        if (OrderAbnormalReason.ERROR_BORROW_NOT_CLOSE_DOOR.getCode().equals(resultType)) {
            doorTip = cabinetDoorNo + "号";
        }
        String remark = doorTip + OrderAbnormalReason.orderAbnormalReasonDescription(resultType);

        orderBase.setRemark(remark);
        orderBase.setBatterySn(borrowBarCode);
        orderBase.setRentalCabinetIndex(cabinetDoorNo);
        orderBase.setRentalCabinetMac(device.getMac());
        orderBase.setRentalCabinetName(device.getName());
        orderBase.setRentalTime(new Date());
        orderBase.setUtime(new Date());
        String originCommand = orderBase.getCommand();
        String commandRecord = orderBaseService.recordAbnormalReason(BoliweiCtrlAParam.CTRL_TYPE_BORROW, device.getMac(), cabinetDoorNo, resultType, originCommand, false);
        orderBase.setCommand(commandRecord);
        orderBase.setMac(device.getMac());
        orderBase.setOrderType(OrderType.PIN_ONLINE.getCode());

        if (OrderAbnormalReason.RROR_REMAND_NO_BATTERY_BORROW.getCode().equals(resultType)) {
            /*OrderAbnormalReason.COMMAND_TIME_OUT.getCode().equals(resultType)
                    || OrderAbnormalReason.FAILURE_BORROW_OPEN_D_LOCK.getCode().equals(resultType)
                    || OrderAbnormalReason.CABINET_BUSY.getCode().equals(resultType)
                    || OrderAbnormalReason.RROR_REMAND_NO_BATTERY_BORROW.getCode().equals(resultType)*/
            orderBase.setOrderStatus(OrderStatus.SYS_FINISH.getCode());//收到柜子端超时反馈，门锁打开失败，柜子繁忙的时候结束订单
        }

        orderBaseService.updateById(orderBase);
        redisService.deleteCacheCabinetCtrlUser(device.getMac());
        loggerOrder.info("【换电】==借成功==用户{}在站点{}借走电池{}生成借订单{}", orderBase.getUserId() + ":" + orderBase.getUserName(), orderBase.getRentalCabinetName(), borrowBarCode, orderBase.getOrderNo());
        loggerOrder.info("【换电】==借成功上报处理流程==end");
        if (!StringUtils.isEmpty(borrowBarCode)) {
            CabinetReportBatDto cabinetReportBatteryDto = boliweiCtrlService.initCabinetReportBatteryDto(borrowOrderNo, device.getMac(), cabinetDoorNo, borrowBarCode, BatteryStatus.SERVICE_ORDER.getCode(), "借订单上报");
            boliweiCtrlService.commintBatteryWarehouse(cabinetReportBatteryDto);
        }

        /**
         * 订单操作流程记录
         */
        OrderLogDto orderLogDto = new OrderLogDto();
        orderLogDto.setCabinetMac(cabinetMac);
        orderLogDto.setOrderNo(borrowOrderNo);
        orderLogDto.setDoorNo(cabinetDoorNo);
        orderLogDto.setBarCode(borrowBarCode);
        orderLogDto.setResultType(resultType);
        orderLogDto.setLogType(CommandLogType.PIN_BORROW_ORDER_REPORT.getDesc());
        orderLogDto.setFrom(CabinetAndrProtocolFrom.CABINET.getType());
        orderLogDto.setCabinetType(2);
        orderLogDto.setUserId(orderBase.getUserId());
        orderlogService.saveOrderLog(orderLogDto);

        if (OrderAbnormalReason.SUCCESS_BORROW.getCode().equals(resultType) || OrderAbnormalReason.ERROR_BORROW_NOT_CLOSE_DOOR.getCode().equals(resultType)) {
            /**
             * 柜门快照更新
             */
            DeviceExtCabinetDoor deviceExtCabinetDoor = new DeviceExtCabinetDoor();
            deviceExtCabinetDoor.setMac(cabinetMac);
            deviceExtCabinetDoor.setSerial(cabinetDoorNo);
            deviceExtCabinetDoor.setName(cabinetName);
            deviceExtCabinetDoor.setBarSn("--");
            deviceExtCabinetDoor.setBarsnOperation(BarsnOperation.BORROW_ORDER_SOURCE.getDesc());
            deviceExtCabinetDoor.setElectricity(0);
            deviceExtCabinetDoor.setIsDeleted(DeleteStatus.NOT_DELETED.getCode());
            deviceExtCabinetDoorService.updateCabinetDoorBatteryInfo(deviceExtCabinetDoor);
        }


        CabinetPinOrder cabinetPinOrder = cabinetPinOrderService.getPinCodeOrderByPinCodeId(cabinetPinKey.getId());
        cabinetPinOrder.setOutOrderStatus(resultType);
        cabinetPinOrder.setOutBarSn(borrowBarCode);
        cabinetPinOrder.setOutIdx(cabinetDoorNo);
        cabinetPinOrder.setRemark(remark);
        cabinetPinOrderService.updateById(cabinetPinOrder);

        return orderBase;
    }


    /**
     * 2.0 的柜子通过netty 上报结果失败的时候通过http 进行结果上报
     *
     * @param offLineOrderResultDto
     */
    @Override
    public void syncCabinet2OrderResult(OffLineOrderResultDto offLineOrderResultDto) {
        List<OffLineOrderDto> list = offLineOrderResultDto.getOffLineOrderList();
        String cabinetMac = offLineOrderResultDto.getCabinetMac();
        Device cabinetDevcie = deviceService.getDeviceByMac(cabinetMac);

        if (Objects.isNull(cabinetDevcie)) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }
        String cabinetName = cabinetDevcie.getName();
        loggerOrder.info("收到柜子{}订单结果数:{}", cabinetMac, list.size());
        Date nowDate = new Date();
        list.forEach(offLineOrderDto -> {
            OrderBase orderBase = null;
            String message = null;
            String logOrdeNo = null;

            loggerOrder.info("2.0柜子{}离线缓存结果上报{}", cabinetMac, offLineOrderDto.toString());
            if (OrderInOrOutType.RENTAL_ORDER.getType().equals(offLineOrderDto.getOrderInOrOutType())) {//借订单结果处理


                orderBase = boliweiCtrlService.getOrderFromCtrlNumber(offLineOrderDto.getOrderNo());

                String borrowOrderNo = orderBase.getOrderNo();
                String borrowBarCode = offLineOrderDto.getBarCode();
                Integer cabinetDoorNo = offLineOrderDto.getDoorNO();
                Integer borrowOrderResultType = offLineOrderDto.getOrderResultStatus();

                if (Objects.nonNull(orderBase)) {
                    orderBase.setBatterySn(borrowBarCode);
                    orderBase.setRentalCabinetIndex(cabinetDoorNo);
                    orderBase.setRentalCabinetName(cabinetName);
                    orderBase.setRentalCabinetMac(cabinetMac);
                    orderBase.setAbnormalReason(offLineOrderDto.getOrderResultStatus());
                    orderBase.setUtime(nowDate);
                    OrderAbnormalReason orderAbnormalReason = OrderAbnormalReason.get(borrowOrderResultType);

                    if (Objects.isNull(orderAbnormalReason)) {
                        orderBase.setRemark("未知状态");
                    } else {
                        orderBase.setRemark(orderAbnormalReason.getDescription());

                    }
                    String originCommand = orderBase.getCommand();
                    String commandRecord = orderBaseService.recordAbnormalReason(BoliweiCtrlAParam.CTRL_TYPE_BORROW, cabinetMac, offLineOrderDto.getDoorNO(), offLineOrderDto.getOrderResultStatus(), originCommand, true);
                    orderBase.setCommand(commandRecord);
                    orderBaseService.updateById(orderBase);
                    message = "柜子借订单离线缓存结果上报，" + orderBase.getOrderNo() + ",站点名称[" + cabinetDevcie.getName() + "]";
                    logOrdeNo = orderBase.getOrderNo();


                    /**
                     * 订单操作流程记录
                     */
                    OrderLogDto orderLogDto = new OrderLogDto();
                    orderLogDto.setCabinetMac(cabinetMac);
                    orderLogDto.setOrderNo(borrowOrderNo);
                    orderLogDto.setDoorNo(cabinetDoorNo);
                    orderLogDto.setBarCode(borrowBarCode);
                    orderLogDto.setResultType(borrowOrderResultType);
                    orderLogDto.setLogType("2代柜http扫码换电离线订单上报");
                    orderLogDto.setFrom(CabinetAndrProtocolFrom.CABINET.getType());
                    orderLogDto.setCabinetType(2);
                    orderLogDto.setUserId(orderBase.getUserId());
                    orderlogService.saveOrderLog(orderLogDto);

                    if (OrderAbnormalReason.SUCCESS_BORROW.getCode().equals(borrowOrderResultType) || OrderAbnormalReason.ERROR_BORROW_NOT_CLOSE_DOOR.getCode().equals(borrowOrderResultType)) {
                        /**
                         * 柜门快照更新
                         */
                        DeviceExtCabinetDoor deviceExtCabinetDoor = new DeviceExtCabinetDoor();
                        deviceExtCabinetDoor.setMac(cabinetMac);
                        deviceExtCabinetDoor.setSerial(cabinetDoorNo);
                        deviceExtCabinetDoor.setName(cabinetName);
                        deviceExtCabinetDoor.setBarSn("--");
                        deviceExtCabinetDoor.setBarsnOperation(BarsnOperation.BORROW_ORDER_SOURCE.getDesc());
                        deviceExtCabinetDoor.setElectricity(0);
                        deviceExtCabinetDoor.setIsDeleted(DeleteStatus.NOT_DELETED.getCode());
                        deviceExtCabinetDoorService.updateCabinetDoorBatteryInfo(deviceExtCabinetDoor);
                    }

                } else {
                    loggerOrder.error("借订单为null,柜子{}上报订单号{}数据异常", cabinetMac, offLineOrderDto.getOrderNo());
                    message = "柜子借订单离线缓存结果上报，借订单为null,上报订单号 " + offLineOrderDto.getOrderNo() + " 数据异常,站点名称[" + cabinetDevcie.getName() + "]";
                    logOrdeNo = offLineOrderDto.getOrderNo();
                }


//                orderlogService.savaCommandLog(logOrdeNo, CommandLogType.SCAN_OFFLINE_BORROW_RESULT.getDesc(), cabinetDevcie.getMac(), offLineOrderDto.getDoorNO(),
//                        offLineOrderDto.getBarCode(), Integer.valueOf(CommandLogType.SCAN_OFFLINE_BORROW_RESULT.getType()), true,offLineOrderDto.getOrderResultStatus().toString(), message, null,offLineOrderDto.getBarCode ());
            } else if (OrderInOrOutType.RETURN_ORDER.getType().equals(offLineOrderDto.getOrderInOrOutType())) {// 归还订单结果上报
                orderBase = boliweiCtrlService.getOrderFromCtrlNumber(offLineOrderDto.getOrderNo());

                if (Objects.nonNull(orderBase)) {

                    String returnOrderNo = orderBase.getOrderNo();
                    String returnBarCode = offLineOrderDto.getBarCode();
                    Integer cabinetDoorNo = offLineOrderDto.getDoorNO();
                    Integer returnOrderResultType = offLineOrderDto.getOrderResultStatus();

                    String barCode = offLineOrderDto.getBarCode();
                    if (Objects.nonNull(barCode) && !"null".equals(barCode)) {
                        if (Objects.nonNull(orderBase.getBatterySn()) && !"null".equals(orderBase.getBatterySn())) {
                            if (!orderBase.getBatterySn().equals(barCode)) {
                                orderBase.setBarSnReturn(barCode);
                            }
                        } else {
                            orderBase.setBatterySn(barCode);
                        }

                    }
                    orderBase.setReturnCabinetIndex(cabinetDoorNo);
                    orderBase.setReturnCabinetName(cabinetName);
                    orderBase.setReturnCabinetMac(cabinetMac);
                    orderBase.setAbnormalReason(returnOrderResultType);
                    OrderAbnormalReason orderAbnormalReason = OrderAbnormalReason.get(offLineOrderDto.getOrderResultStatus());

                    if (Objects.isNull(orderAbnormalReason)) {
                        orderBase.setRemark("未知状态");
                    } else {
                        orderBase.setRemark(orderAbnormalReason.getDescription());

                    }
                    String originCommand = orderBase.getCommand();
                    String commandRecord = orderBaseService.recordAbnormalReason(BoliweiCtrlAParam.CTRL_TYPE_REMAND, cabinetMac, offLineOrderDto.getDoorNO(), offLineOrderDto.getOrderResultStatus(), originCommand, true);
                    orderBase.setCommand(commandRecord);
                    orderBase.setUtime(nowDate);

                    if (OrderStatus.USING.getCode().equals(orderBase.getOrderStatus())) {
                        if (OrderAbnormalReason.SUCCESS_REMAND.getCode().equals(offLineOrderDto.getOrderResultStatus())) {
                            orderBase.setOrderStatus(OrderStatus.FINISH.getCode());

                            /**
                             * 柜门快照更新
                             */
                            DeviceExtCabinetDoor deviceExtCabinetDoor = new DeviceExtCabinetDoor();
                            deviceExtCabinetDoor.setMac(cabinetMac);
                            deviceExtCabinetDoor.setSerial(cabinetDoorNo);
                            deviceExtCabinetDoor.setName(cabinetName);
                            deviceExtCabinetDoor.setBarSn(returnBarCode);
                            deviceExtCabinetDoor.setBarsnOperation(BarsnOperation.RETURN_ORDER_SOURCE.getDesc());
                            deviceExtCabinetDoor.setElectricity(0);
                            deviceExtCabinetDoor.setIsDeleted(DeleteStatus.NOT_DELETED.getCode());
                            deviceExtCabinetDoorService.updateCabinetDoorBatteryInfo(deviceExtCabinetDoor);
                        }
                    }
                    orderBaseService.updateById(orderBase);

                    message = "柜子归还订单离线缓存结果上报，" + orderBase.getOrderNo() + ",站点名称[" + cabinetDevcie.getName() + "]";
                    logOrdeNo = orderBase.getOrderNo();

                    /**
                     * 订单操作流程记录
                     */
                    OrderLogDto orderLogDto = new OrderLogDto();
                    orderLogDto.setCabinetMac(cabinetMac);
                    orderLogDto.setOrderNo(returnOrderNo);
                    orderLogDto.setDoorNo(cabinetDoorNo);
                    orderLogDto.setBarCode(returnBarCode);
                    orderLogDto.setResultType(returnOrderResultType);
                    orderLogDto.setLogType(CommandLogType.SCAN_RETURN_ORDER_REPORT_OFFLINE.getDesc());
                    orderLogDto.setFrom(CabinetAndrProtocolFrom.CABINET.getType());
                    orderLogDto.setCabinetType(2);
                    orderLogDto.setUserId(orderBase.getUserId());
                    orderlogService.saveOrderLog(orderLogDto);

                } else {
                    loggerOrder.error("还订单为null,柜子{}上报订单号{}数据异常", cabinetMac, offLineOrderDto.getOrderNo());
                    message = "柜子归还订单离线缓存结果上报，还订单为null,上报订单号 " + offLineOrderDto.getOrderNo() + " 数据异常,站点名称[" + cabinetDevcie.getName() + "]";
                    logOrdeNo = offLineOrderDto.getOrderNo();
                }


//                orderlogService.savaCommandLog(logOrdeNo, CommandLogType.SCAN_OFFLINE_REMAND_RESULT.getDesc(), cabinetDevcie.getMac(), offLineOrderDto.getDoorNO(),
//                        offLineOrderDto.getBarCode(), Integer.valueOf(CommandLogType.SCAN_OFFLINE_REMAND_RESULT.getType()),true, offLineOrderDto.getOrderResultStatus().toString(), message, null,offLineOrderDto.getBarCode ());

            }

        });
    }


    /***
     * 二维码离线订单结果上报同步
     * @param qrCodeOrderListDto
     * @return
     */
    @Override
    public boolean syncOfflineQrCodeOrderForCabinet2(OfflineQrCodeOrderListDto qrCodeOrderListDto) {
        String cabinetMac = qrCodeOrderListDto.getCabinetMac().toLowerCase();
        if (StringUtils.isEmpty(cabinetMac)) {
            loggerOrder.error("柜子mac{}上报异常", cabinetMac);
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        Device device = deviceService.getDeviceByMac(cabinetMac);
        if (Objects.isNull(device)) {
            loggerOrder.error("柜子mac{}不存在", cabinetMac);
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }

        List<CabinetScanQrCodeResultData> qrCodeResultDataList = qrCodeOrderListDto.getQrCodeOrderList();
        loggerOrder.info("柜子{}开始上报二维码离线订单结果数量{}", cabinetMac, qrCodeResultDataList.size());
        for (int i = 0; i < qrCodeResultDataList.size(); i++) {
            CabinetScanQrCodeResultData offlineQrcodeOrder = qrCodeResultDataList.get(i);
            loggerOrder.info("离线二维码订单:{}", new Gson().toJson(offlineQrcodeOrder));
            String returnOrderNo = offlineQrcodeOrder.getReturnOrderNo();
            String returnOrderBarCode = offlineQrcodeOrder.getReturnBarCode();
            Integer returnDoorNo = offlineQrcodeOrder.getReturnDoorNo();
            Integer returnOrderResultType = offlineQrcodeOrder.getReturnType();

            Integer borrowOrderResultType = offlineQrcodeOrder.getBorrowType();
            Integer borrowDoorNo = offlineQrcodeOrder.getBorrowDoorNo();
            String borrowBarCode = offlineQrcodeOrder.getBorrowBarCode();

            long orderEndTimeLong = offlineQrcodeOrder.getOrder_ts();
            Date orderEndTimeDate = new Date(orderEndTimeLong);
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String orderEndTimeStr = simpleDateFormat.format(orderEndTimeDate);
            boolean isValidTime = offlineQrcodeOrder.isValidTime();

            CabinetPinOrder cabinetPinOrder = cabinetPinOrderService.getUserAlreadyUsedPinOrderByRetrunOrderNo(returnOrderNo);
            if (Objects.isNull(cabinetPinOrder)) {
                loggerOrder.error("柜子{}上报离线二维码结果错误，无此归还订单{}" + cabinetMac, returnOrderNo);
                continue;
            }

            if (!isValidTime) {
                cabinetPinOrder.setRemark("二维码超时失效");
                cabinetPinOrder.setPinStatus(DevicePinStatus.CONSUMED.getCode());
                cabinetPinOrderService.updateById(cabinetPinOrder);
                continue;
            }

            if (Objects.isNull(cabinetPinOrder)) {
                cabinetPinOrder = cabinetPinOrderService.getUserConsumedPinOrderByRetrunOrderNo(returnOrderNo);//根据用户归还的订单号获取用户已消费的二维码或者pin 码订单

            }

            cabinetPinOrder.setQrCodeType(offlineQrcodeOrder.getOpt_type());
            cabinetPinOrder.setIsOnline(false);
            cabinetPinOrder.setCabinetMac(cabinetMac);
            cabinetPinOrder.setCabinetName(device.getName());

            cabinetPinOrder.setInBarSn(returnOrderBarCode);//归还电池sn
            cabinetPinOrder.setInIdx(returnDoorNo);//归还电池仓门
            cabinetPinOrder.setInOrderStatus(returnOrderResultType);//归还状态
            cabinetPinOrder.setRemandOrderNo(returnOrderNo);//归还的订单号
            String pinOrderRemark;
            pinOrderRemark = "归还时间和结果:" + orderEndTimeStr + OrderAbnormalReason.orderAbnormalReasonDescription(returnOrderResultType);

            cabinetPinOrder.setOutOrderStatus(borrowOrderResultType);
            cabinetPinOrder.setOutIdx(borrowDoorNo);
            cabinetPinOrder.setOutBarSn(borrowBarCode);
            cabinetPinOrder.setUtime(new Date());
            pinOrderRemark = pinOrderRemark + "  借出时间和结果:" + orderEndTimeStr + OrderAbnormalReason.orderAbnormalReasonDescription(borrowOrderResultType);
            cabinetPinOrder.setRemark(pinOrderRemark);
            cabinetPinOrder.setPinStatus(DevicePinStatus.CONSUMED.getCode());
            cabinetPinOrderService.updateById(cabinetPinOrder);
        }

        return true;

    }

    /**
     * 运营人员结束订单的时候，小程序还在继续轮询订单状态，此时需要修改小程序轮询到的状态
     *
     * @param orderBase
     */
    @Override
    public void sysUserFinshOrderBaseForWidgetAppPollingStatus(OrderBase orderBase) {
        BoliweiCabinetProtocol boliweiCabinetProtocol = new BoliweiCabinetProtocol();
        BoliweiCtrlResponseParam boliweiCtrlResponseParam = new BoliweiCtrlResponseParam();
        boliweiCtrlResponseParam.setType(BoliweiCtrlStateType.SYS_USER_FINSH_ORDER.getType());
        boliweiCtrlResponseParam.setIndex(-1);
        boliweiCtrlResponseParam.setSn(orderBase.getBatterySn());
        boliweiCtrlResponseParam.setResult("end");
        String param = JSONObject.toJSON(boliweiCtrlResponseParam).toString();
        boliweiCabinetProtocol.setOp(BoliweiCabinetProtocol.OP_CTRL_RROCESS_A);
        boliweiCabinetProtocol.setParam(param);
        boliweiCabinetProtocol.setCtrl_number(orderBase.getOrderNo() + "abc");
        boliweiCtrlService.cacheCtrlStateForNewOrder(boliweiCabinetProtocol);

    }

    @Override
    public Page<DoorOrderListVo> getDoorOrderPage(Pageable<DoorOrderQueryDto> pageable) {
        DoorOrderQueryDto dto = pageable.getQuery();
        int size = pageable.getSize();
        int current = pageable.getCurrent();
        if (current == 1 || current <= 0) {
            dto.setBegin(0);
        } else {
            dto.setBegin((current - 1) * size);
        }
        dto.setSize(size);
        List<DoorOrderListDto> doorOrderList = orderBaseDao.getDoorOrderList(dto);
        ArrayList<DoorOrderListVo> voList = new ArrayList<>();
        if (!ParamUtil.isNullOrEmptyOrZero(doorOrderList)) {
            for (DoorOrderListDto dold : doorOrderList) {
                DoorOrderListVo vo = new DoorOrderListVo();
                vo.setOrderStatus(OrderStatus.getMsg(dold.getOrderStatus()));

                String cabinetMac = dold.getCabinetMac();
                Integer cabinetDoor = dold.getCabinetDoor();
                String cursn = dold.getCursn();
                Device cabinet = deviceService.getCabinetDeviceByMac(cabinetMac);
                StringBuffer cabinetAndDoor = new StringBuffer();
                if (Objects.nonNull(cabinet)) {
                    if (Objects.nonNull(cabinetDoor)) {
                        cabinetAndDoor = cabinetAndDoor.append(cabinet.getName()).append(":").append(cabinetDoor).append("号仓");
                    } else {
                        cabinetAndDoor = cabinetAndDoor.append(cabinet.getName()).append(":--- ").append("号仓");
                    }
                }
                dold.setCabinetAndDoor(cabinetAndDoor.toString());
                String orderType = dold.getOrderType();
                String errCode = dold.getErrCode();
                if (Objects.nonNull(errCode)) {
                    Integer code = Integer.valueOf(errCode);
                    if (OrderAbnormalReason.SUCCESS_BORROW.getCode().equals(code) || OrderAbnormalReason.SUCCESS_REMAND.getCode().equals(code)) { //租借成功、归还成功
                        dold.setResultType(1);
                    } else {
                        dold.setResultType(0);
                        //补全电池条码信息
                        cursn = cursn != null ? cursn : "---";
                        if (orderType.contains("失败")) {
                            cabinetAndDoor = cabinetAndDoor.append("插入电池条码:").append(cursn);
                        }
                        dold.setCabinetAndDoor(cabinetAndDoor.toString());
                    }
                    dold.setResult(OrderAbnormalReason.orderAbnormalReasonDescription(code));
                } else {
                    //丢失、手动结束、恢复 标识异常操作
                    if ("管理员恢复订单".equals(orderType) || "管理员结束订单".equals(orderType) || "管理员丢失订单".equals(orderType) || "系统自动结束".equals(orderType)) {
                        dold.setResultType(0);
                    } else {
                        dold.setResultType(1);
                    }
                    dold.setResult("操作成功");
                }
                if ("管理员恢复订单".equals(orderType) || "管理员结束订单".equals(orderType)) {
                    orderType = dold.getMessage();
                } else if ("管理员丢失订单".equals(orderType)) {
                    //取Message逗号前的一行话
                    String message = dold.getMessage();
                    orderType = StringUtils.substringBefore(message, "，");
                }
                dold.setOperationOrUnusual(orderType);
                BeanUtils.copyProperties(dold, vo);
                voList.add(vo);
            }
        }
        Page<DoorOrderListVo> page = new Page();
        page.setRecords(voList);
        page.setTotal(orderBaseDao.findDoorOrderList(dto));
        page.setSize(size);
        page.setCurrent(current);
        return page;
    }

    @Override
    public List<MeituanUserOrderResultDto> getMeiTuanUserOrderList(MeituanOrderQueryDto orderQueryDto) {
        String user_toke = orderQueryDto.getUser_token();
        User meituan_user = redisService.getAppUser(user_toke);

        if (Objects.isNull(meituan_user)) {
            LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
        }

        EntityWrapper<OrderBase> querWrapper = new EntityWrapper<>();
        if(orderQueryDto.getStatus().equals(OrderStatus.USING.getCode())){
            querWrapper.eq("order_status", OrderStatus.USING.getCode())
                    .eq("user_id", meituan_user.getId())
                    .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                    .orderBy("ctime", false)
                    .last(" limit 2");
        }else {
            querWrapper.eq("user_id", meituan_user.getId())
                    .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                    .orderBy("ctime", false)
                    .last(" limit 10");
        }

        List<OrderBase> orderBaseList = selectList(querWrapper);
        List<MeituanUserOrderResultDto> resultOrderList = new ArrayList<>();
        for (int i = 0; i < orderBaseList.size(); i++) {
            OrderBase usingOrder = orderBaseList.get(i);
            MeituanUserOrderResultDto userOrderResultDto = new MeituanUserOrderResultDto();
            userOrderResultDto.setOrder_no(usingOrder.getOrderNo());
            userOrderResultDto.setBattery_sn(usingOrder.getBatterySn());
            //租借站点名称
            Device RentalCabinet = deviceService.getDeviceByMac(usingOrder.getRentalCabinetMac());
            if(Objects.nonNull(RentalCabinet)){
                userOrderResultDto.setBorrow_site_name(RentalCabinet.getName());
            } else {
                userOrderResultDto.setBorrow_site_name(usingOrder.getRentalCabinetName());
            }
            //归还站点名称
            Device returnCabinet = deviceService.getDeviceByMac(usingOrder.getReturnCabinetMac());
            if(Objects.nonNull(returnCabinet)){
                userOrderResultDto.setReturn_site_name(returnCabinet.getName());
            } else {
                userOrderResultDto.setReturn_site_name(usingOrder.getReturnCabinetName());
            }

            userOrderResultDto.setBorrow_time(usingOrder.getRentalTime());
            userOrderResultDto.setReturn_time(usingOrder.getReturnTime());
            userOrderResultDto.setOrderStatus(usingOrder.getOrderStatus());
            userOrderResultDto.setSno(usingOrder.getSno());

            if(Objects.nonNull(usingOrder.getBatterySn())){
                //根据SN获取电池信息
                userOrderResultDto.setBattery_soc(deviceService.getBatterySocByBarCode(usingOrder.getBatterySn()));
            }
            if(Objects.nonNull(usingOrder.getAbnormalReason())){
                String order_status_desc = OrderAbnormalReason.get(usingOrder.getAbnormalReason()).getDescription();

                userOrderResultDto.setOrder_status_desc(order_status_desc);
            }

            if(Objects.nonNull(usingOrder.getBatterySn())){
                DmsBattery dmsBattery = dmsBatteryService.selectOne(new EntityWrapper<DmsBattery>().eq("bar_code",usingOrder.getBatterySn()));
                if(Objects.nonNull(dmsBattery)){
                    if(Objects.nonNull(dmsBattery.getLeaseholderName())){
                        if(dmsBattery.getLeaseholderName().equals("铁塔")){
                            userOrderResultDto.setBluetooth(true);
                        }else {
                            userOrderResultDto.setBluetooth(false);
                        }
                        //电池离线,电量 ---
                        if(Objects.nonNull(dmsBattery.getSecondType()) && dmsBattery.getSecondType() == 1){
                            if(DeviceOnlineStatus.OFFLINE.getCode().equals(dmsBattery.getOnlineStatus())){
                                userOrderResultDto.setBattery_soc("---");
                            }
                        } else {  // 2点电池，暂不处理

                        }

                    }else {
                        userOrderResultDto.setBluetooth(false);
                    }
                    userOrderResultDto.setBattery_mac(dmsBattery.getMac());
                }

                Integer earlyWarning = SysConfigUtils.get(CommonSystemConfig.class).getEarlyWarning();
                userOrderResultDto.setEarlyWarning(earlyWarning);

            }
            FeeStandard feeStandard = feeStandardService.selectOne(new EntityWrapper<FeeStandard>()
                    .eq("city",usingOrder.getServiceModeName()).eq("is_deleted",0));
            if(Objects.nonNull(feeStandard)){
                userOrderResultDto.setServiceType(feeStandard.getServiceType());

                if(i == 0){
                    userOrderResultDto.setOverdueFee(feeStandard.getBeOverdueFee());
                    //增加老数据押金不足额用户ID的过滤
                    UserWalletIgnore userWalletIgnore = userWalletIgnoreService.selectOne(new EntityWrapper<UserWalletIgnore>()
                            .eq("user_id", meituan_user.getId())
                            .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
                    if(Objects.isNull(userWalletIgnore)){
                        UserWallet userWallet = userWalletService.selectOne(new EntityWrapper<UserWallet>()
                                .eq("user_id", meituan_user.getId())
                                .eq("wallet_type", WalletEnum.DEPOSIT.getCode())
                                .gt("overdue_money", 0)
                                .last("LIMIT 1"));
                        if(Objects.nonNull(userWallet)){
                            userOrderResultDto.setIsOverdue(1);
                            userOrderResultDto.setOverdueMoney(new BigDecimal(userWallet.getOverdueMoney().toString()));
                            BigDecimal[] c = userOrderResultDto.getOverdueMoney().divideAndRemainder(userOrderResultDto.getOverdueFee());
                            BigDecimal d = c[0].add( new BigDecimal(1));
                            BigDecimal e = c[1].compareTo( new BigDecimal(0) ) == 0 ? c[0] : d ;
                            userOrderResultDto.setOverdueDay(e.intValue());
                            userOrderResultDto.setProvince(userWallet.getProvince());
                            userOrderResultDto.setCity(userWallet.getCity());
                        }
                    }
                }
            }

            resultOrderList.add(userOrderResultDto);

        }


        return resultOrderList;
    }

    @Override
    public MeituanUserOrderResultDto getMeiTuanUserUsingOrder(MeituanOrderQueryDto orderQueryDto) {
        String user_toke = orderQueryDto.getUser_token();
        User meituan_user = redisService.getAppUser(user_toke);

        if (Objects.isNull(meituan_user)) {
            LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
        }
        EntityWrapper<OrderBase> querWrapper = new EntityWrapper<>();
        querWrapper.eq("order_status", OrderStatus.USING.getCode())
                .eq("user_id", meituan_user.getId())
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                .orderBy("ctime", false)
                .last(" limit 1");
        OrderBase usingOrder = selectOne(querWrapper);

        MeituanUserOrderResultDto userOrderResultDto = new MeituanUserOrderResultDto();
        if(Objects.nonNull(usingOrder)){
            userOrderResultDto.setOrder_no(usingOrder.getOrderNo());
            userOrderResultDto.setBattery_sn(usingOrder.getBatterySn() );
            userOrderResultDto.setBorrow_site_name(usingOrder.getRentalCabinetName());
            userOrderResultDto.setBorrow_time(usingOrder.getRentalTime());
            userOrderResultDto.setReturn_site_name(usingOrder.getReturnCabinetName());
            userOrderResultDto.setReturn_time(usingOrder.getReturnTime());
            String order_status_desc = OrderAbnormalReason.get(usingOrder.getAbnormalReason()).getDescription();
            userOrderResultDto.setOrder_status_desc(order_status_desc);
            userOrderResultDto.setBattery_soc(deviceService.getBatterySocByBarCode(usingOrder.getBatterySn()));
            DmsBattery dmsBattery = dmsBatteryService.selectOne(new EntityWrapper<DmsBattery>().eq("bar_code",usingOrder.getBatterySn()));
            if(Objects.nonNull(dmsBattery.getLeaseholderName())){
                if(dmsBattery.getLeaseholderName().equals("铁塔")){
                    userOrderResultDto.setBluetooth(true);
                }else {
                    userOrderResultDto.setBluetooth(false);
                }
            }else {
                userOrderResultDto.setBluetooth(false);
            }
            Integer earlyWarning = SysConfigUtils.get(CommonSystemConfig.class).getEarlyWarning();
            userOrderResultDto.setEarlyWarning(earlyWarning);
            userOrderResultDto.setBattery_mac(dmsBattery.getMac());
        }

        return userOrderResultDto;
    }

    @Override
    public boolean addOrderBase(AddOrderBaseDto addOrderBaseDto) {
        Integer type = addOrderBaseDto.getType();
        Integer useId = addOrderBaseDto.getUserId();
        if(Objects.isNull(type)){
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        if(ParamUtil.isNullOrEmptyOrZero(useId)){
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }

        User user = userService.selectById(useId);
        if(Objects.isNull(user)){
            LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
        }
        String borrowBarSn = addOrderBaseDto.getBorrowBarSn();
        String returnBarSn = addOrderBaseDto.getReturnBarSn();
        String city = addOrderBaseDto.getCity();
        //操作类型 0 借电  1 换电  2 还电
        switch (type){
            case 0 :
                if(ParamUtil.isNullOrEmptyOrZero(borrowBarSn)){
                    LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
                }
                if(ParamUtil.isNullOrEmptyOrZero(city)){
                    LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
                }
                //执行租借
                addBorrowOrderBase(borrowBarSn, city, user);
                return true;
            case 1 :
                if(ParamUtil.isNullOrEmptyOrZero(borrowBarSn)){
                    LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
                }
                if(ParamUtil.isNullOrEmptyOrZero(returnBarSn)){
                    LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
                }
                //执行还
                addChangeOrderBase(borrowBarSn, returnBarSn, user);
                return true;
            case 2 :
                if(ParamUtil.isNullOrEmptyOrZero(returnBarSn)){
                    LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
                }
                //执行归还
                addReturnOrderBase(returnBarSn, user);
                return true;
            default :
                LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        return false;
    }

    public OrderBase addBorrowOrderBase(String borrowBarSn, String city, User user){
        loggerOrder.info("收到用户:{}手动【借】电业务操作请求,租借的电池：{}", user.getNickname(), borrowBarSn);
        //检测电池是否有未完成订单
        OrderBase base = orderBaseService.selectOne(new EntityWrapper<OrderBase>()
                .eq("bar_sn", borrowBarSn)
                .eq("order_status", OrderStatus.USING));
        if(Objects.nonNull(base)){
            LeaseException.throwSystemException(LeaseExceEnums.BATTERY_ON_USING_ORDER);
        }
        //通过城市构建手动添加订单的虚拟换电柜
        ChinaArea chinaArea = chinaAreaService.getAreaByName(city);
        if(Objects.isNull(chinaArea)){
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        SysUser sysUser = sysUserService.getCurrentUser();
        Date date = new Date();
        //查询deviceLaunchArea
        DeviceLaunchArea deviceLaunchArea = deviceLaunchAreaService.selectOne(new EntityWrapper<DeviceLaunchArea>()
                        .like("city", chinaArea.getName())
                        .like("name", chinaArea.getName() + "手动换电柜")
                        .eq("status", 1)
                        .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
        if(Objects.isNull(deviceLaunchArea)){
            deviceLaunchArea = new DeviceLaunchArea();
            deviceLaunchArea.setCtime(date);
            deviceLaunchArea.setUtime(date);
            deviceLaunchArea.setName(chinaArea.getName() + "手动换电柜");
            deviceLaunchArea.setProvince(chinaArea.getParentName());
            deviceLaunchArea.setCity(chinaArea.getName());
            deviceLaunchArea.setAddress("东方科技大厦");
            deviceLaunchArea.setSysUserId(sysUser.getId());
            deviceLaunchArea.setSysUserName(sysUser.getUsername());
            deviceLaunchArea.setLongitude("116.460000");
            deviceLaunchArea.setLatitude("39.920000");
            deviceLaunchArea.setPersonInCharge("初始化");
            deviceLaunchArea.setMobile("--");
            deviceLaunchArea.setStatus(1);
            deviceLaunchArea.setIsDelete(DeleteStatus.NOT_DELETED.getCode());
            deviceLaunchAreaService.insertOrUpdate(deviceLaunchArea);
        }
        Device device = deviceService.selectOne(new EntityWrapper<Device>()
                .like("name", chinaArea.getName() + "手动换电柜")
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
        if(Objects.isNull(device)){
            device = new Device();
            device.setSno(deviceService.getSno());
            device.setCtime(date);
            device.setUtime(date);
            device.setName(deviceLaunchArea.getCity() + "手动换电柜");
            device.setMac(deviceLaunchArea.getCity()+"--");
            device.setWorkStatus(1);
            device.setOnlineStatus(1);
            device.setStatus(2);
            device.setSysUserId(sysUser.getId());
            device.setType(1);
            device.setDoors(0);
            device.setShowInClient(false);
            device.setLaunchAreaId(deviceLaunchArea.getId());
            device.setCity(deviceLaunchArea.getCity());
            device.setProvince(deviceLaunchArea.getProvince());
            device.setProductId(1);
            deviceService.insertOrUpdate(device);
        }
        //检测用户单电，还是多电，是否有使用中的订单
        checkUserOrderUsingListForBorrowOrder(user, device);
        //检测用户状态
        userWalletService.checkValidDepositeAndTimePackageOrder(user, device);

        OrderBase orderBase = createOrderBase(device, user);
        orderBase.setOrderType(OrderType.ADD_BORROW.getCode());
        orderBase.setOrderStatus(OrderStatus.USING.getCode());

        orderBase.setAbnormalReason(OrderAbnormalReason.SUCCESS_BORROW.getCode());
        orderBase.setBatterySn(borrowBarSn);
        orderBase.setRentalCabinetIndex(0);
        orderBase.setRentalCabinetName(city + "手动换电柜");
        orderBase.setRemark(orderBase.getRentalCabinetIndex() + "号仓 手动租借成功");
        String commandRecord = orderBase.getCommand();
        commandRecord = orderBaseService.recordOrderAbnormalReason(device.getMac(), orderBase.getRentalCabinetIndex(), OrderAbnormalReason.SUCCESS_BORROW.getCode(), commandRecord);
        orderBase.setCommand(commandRecord);
        Date nowDate = new Date();
        orderBase.setRentalTime(nowDate);
        orderBase.setUtime(nowDate);
        orderBaseService.updateById(orderBase);

        OrderLogDto orderLogDto = new OrderLogDto();
        orderLogDto.setCabinetMac(orderBase.getRentalCabinetMac());
        orderLogDto.setOrderNo(orderBase.getOrderNo());
        orderLogDto.setDoorNo(orderBase.getRentalCabinetIndex());
        orderLogDto.setBarCode(borrowBarSn);
        orderLogDto.setResultType(OrderAbnormalReason.SUCCESS_BORROW.getCode());
        orderLogDto.setLogType("手动借电结果上报");
        orderLogDto.setFrom(CabinetAndrProtocolFrom.CABINET.getType());
        orderLogDto.setCabinetType(2);
        orderLogDto.setUserId(orderBase.getUserId());
        orderlogService.saveOrderLog(orderLogDto);

        return orderBase;
    }

    public OrderBase addChangeOrderBase(String borrowBarSn, String returnBarSn, User user){
        OrderBase orderBase = addReturnOrderBase(returnBarSn, user);
        OrderBase orderBaseNew = addBorrowOrderBase(borrowBarSn, orderBase.getServiceModeName(), user);
        orderBase.setRenewOrderNo(orderBaseNew.getOrderNo());
        orderBaseService.updateById(orderBase);
        return orderBaseNew;
    }

    public OrderBase addReturnOrderBase(String returnBarSn, User user){
        loggerOrder.info("收到用户:{}手动【还】电业务操作请求,归还的电池：{}", user.getNickname(), returnBarSn);
        EntityWrapper<OrderBase> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("order_status", OrderStatus.USING.getCode())
                .eq("user_id", user.getId())
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                .orderBy("ctime", false);
        OrderBase orderBase = null;
        List<OrderBase> orderBases = selectList(entityWrapper);
        if(orderBases.size()<1){
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
        }
        for(OrderBase orderBaseNew : orderBases){
            if(orderBaseNew.getBatterySn().equals(returnBarSn)){
                orderBase = orderBaseNew;
            }
        }
        if(Objects.isNull(orderBase)){
            LeaseException.throwSystemException(LeaseExceEnums.BATTERY_NOT_MATCH);
        }

        String city = orderBase.getServiceModeName();
        //通过城市构建手动添加订单的虚拟换电柜
        ChinaArea chinaArea = chinaAreaService.getAreaByName(city);
        if(Objects.isNull(chinaArea)){
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        SysUser sysUser = sysUserService.getCurrentUser();
        Date date = new Date();
        //查询deviceLaunchArea
        DeviceLaunchArea deviceLaunchArea = deviceLaunchAreaService.selectOne(new EntityWrapper<DeviceLaunchArea>()
                .like("city", chinaArea.getName())
                .like("name", chinaArea.getName() + "手动换电柜")
                .eq("status", 1)
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
        if(Objects.isNull(deviceLaunchArea)){
            deviceLaunchArea = new DeviceLaunchArea();
            deviceLaunchArea.setCtime(date);
            deviceLaunchArea.setUtime(date);
            deviceLaunchArea.setName(chinaArea.getName() + "手动换电柜");
            deviceLaunchArea.setProvince(chinaArea.getParentName());
            deviceLaunchArea.setCity(chinaArea.getName());
            deviceLaunchArea.setAddress("东方科技大厦");
            deviceLaunchArea.setSysUserId(sysUser.getId());
            deviceLaunchArea.setSysUserName(sysUser.getUsername());
            deviceLaunchArea.setLongitude("116.460000");
            deviceLaunchArea.setLatitude("39.920000");
            deviceLaunchArea.setPersonInCharge("初始化");
            deviceLaunchArea.setMobile("--");
            deviceLaunchArea.setStatus(1);
            deviceLaunchArea.setIsDelete(DeleteStatus.NOT_DELETED.getCode());
            deviceLaunchAreaService.insertOrUpdate(deviceLaunchArea);
        }
        Device device = deviceService.selectOne(new EntityWrapper<Device>()
                .like("name", chinaArea.getName() + "手动换电柜")
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
        if(Objects.isNull(device)){
            device = new Device();
            device.setSno(deviceService.getSno());
            device.setCtime(date);
            device.setUtime(date);
            device.setName(deviceLaunchArea.getCity() + "手动换电柜");
            device.setMac(deviceLaunchArea.getCity()+"--");
            device.setWorkStatus(1);
            device.setOnlineStatus(1);
            device.setStatus(2);
            device.setSysUserId(sysUser.getId());
            device.setType(1);
            device.setDoors(0);
            device.setShowInClient(false);
            device.setLaunchAreaId(deviceLaunchArea.getId());
            device.setCity(deviceLaunchArea.getCity());
            device.setProvince(deviceLaunchArea.getProvince());
            device.setProductId(1);
            deviceService.insertOrUpdate(device);
        }

        orderBase.setReturnCabinetIndex(0);
        orderBase.setReturnCabinetMac(device.getMac());
        orderBase.setReturnCabinetName(device.getName());

        orderBase.setAbnormalReason(OrderAbnormalReason.SUCCESS_REMAND.getCode());
        String remark = orderBase.getRentalCabinetIndex() + "号仓 手动归还成功";
        orderBase.setRemark(remark);
        Date nowDate = new Date();
        orderBase.setReturnTime(nowDate);
        orderBase.setUtime(nowDate);
        String commandRecord = orderBase.getCommand();
        commandRecord = orderBaseService.recordOrderAbnormalReason(device.getMac(), 0, OrderAbnormalReason.SUCCESS_REMAND.getCode(), commandRecord);
        orderBase.setCommand(commandRecord);
        orderBase.setOrderStatus(OrderStatus.FINISH.getCode());
        //set 租借时长
        double rentalDuration = boliweiCtrlService.getRentalDuration(orderBase);
        orderBase.setRentalDuration(rentalDuration);
        orderBaseService.updateById(orderBase);

        OrderLogDto orderLogDto = new OrderLogDto();
        orderLogDto.setCabinetMac(orderBase.getReturnCabinetMac());
        orderLogDto.setOrderNo(orderBase.getOrderNo());
        orderLogDto.setDoorNo(orderBase.getReturnCabinetIndex());
        orderLogDto.setBarCode(returnBarSn);
        orderLogDto.setResultType(OrderAbnormalReason.SUCCESS_REMAND.getCode());
        orderLogDto.setLogType("手动还电结果上报");
        orderLogDto.setFrom(CabinetAndrProtocolFrom.CABINET.getType());
        orderLogDto.setCabinetType(2);
        orderLogDto.setUserId(orderBase.getUserId());
        orderlogService.saveOrderLog(orderLogDto);
        return orderBase;
    }

    @Override
    public Integer getCityUseOrder(String city, Integer userId) {
        return orderBaseDao.getCityUseOrder(city, userId);
    }
}
