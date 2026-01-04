package com.gizwits.lease.meituan.web;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.lease.boliwei.BoliweiCtrlService;
import com.gizwits.lease.boliwei.dto.BoliweiCtrlStateDto;
import com.gizwits.lease.common.version.DefaultVersion;
import com.gizwits.lease.company.entity.CompanyUser;
import com.gizwits.lease.company.service.CompanyUserService;
import com.gizwits.lease.constant.DeviceOnlineStatus;
import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.constant.WalletEnum;
import com.gizwits.lease.device.cabinet2.WidgetQrCodeDto;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceLaunchArea;
import com.gizwits.lease.device.service.DeviceLaunchAreaService;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.enums.OrderAbnormalReason;
import com.gizwits.lease.enums.OrderBaseFromType;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.fee.entity.FeeStandard;
import com.gizwits.lease.fee.service.FeeStandardService;
import com.gizwits.lease.meituan.dto.PaymentInfoSyncDto;
import com.gizwits.lease.meituan.dto.PaymentInfoSyncResultQueryDto;
import com.gizwits.lease.meituan.service.MeituanWalletChargeOrderService;
import com.gizwits.lease.order.dto.*;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.entity.dto.OrderBaseOccupyDto;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.order.vo.AppOrderVo;
import com.gizwits.lease.packages.dto.OpenCityPackageAddDto;
import com.gizwits.lease.packages.dto.TimePackageChargeOrderAddDto;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.user.dto.MeiTuanUserDto;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.wallet.dto.DepositOrderQuery;
import com.gizwits.lease.wallet.entity.UserDelayDepositRecord;
import com.gizwits.lease.wallet.entity.UserWallet;
import com.gizwits.lease.wallet.entity.UserWalletChargeOrder;
import com.gizwits.lease.wallet.service.UserDelayDepositRecordService;
import com.gizwits.lease.wallet.service.UserWalletChargeOrderService;
import com.gizwits.lease.wallet.service.UserWalletService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.*;

/**
 * @Auther: Micheal.chen
 * @Date: 2019-09-18 16:39
 * @Description:
 */
@Slf4j
@RestController
@EnableSwagger2
@Api(description = "美团订单业务相关接口")
@RequestMapping("/meituan/order")
public class MeituanOrderController extends BaseController {

    Logger logger = LoggerFactory.getLogger(MeituanDeviceCabinetController.class);

    @Autowired
    OrderBaseService orderBaseService;

    @Autowired
    private UserService userService;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private BoliweiCtrlService boliweiCtrlService;

    @Autowired
    private UserWalletChargeOrderService userWalletChargeOrderService;

    @Autowired
    private FeeStandardService feeStandardService;

    @Autowired
    private TimePackageOrderService timePackageOrderService;

    @Autowired
    private MeituanWalletChargeOrderService meituanWalletChargeOrderService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private UserWalletService userWalletService;

    @Autowired
    private CompanyUserService companyUserService;

    @Autowired
    private UserDelayDepositRecordService userDelayDepositRecordService;

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "美团-查询用户订单列表", consumes = "application/json")
    @PostMapping("/list")
    public ResponseObject<List<MeituanUserOrderResultDto>> getMeituanUserOrderList(@RequestBody @Valid RequestObject<MeituanOrderQueryDto> requestObject) {
        if(requestObject.getAppKey().equals("meituan")){
            return success(orderBaseService.getMeiTuanUserOrderList(requestObject.getData()));
        }
        LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        return success();
    }


    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "美团-查询用户进行中的订单", consumes = "application/json")
    @PostMapping("/using")
    public ResponseObject getMeituanUserUsingOrder(@RequestBody @Valid RequestObject<MeituanOrderQueryDto> requestObject) {
        if(Objects.nonNull(requestObject.getData().getTid())){
            logger.info("tid:{}",requestObject.getData().getTid());
        }
        if(requestObject.getAppKey().equals("meituan")){
            MeituanOrderQueryDto meituanOrderQueryDto = requestObject.getData();
            meituanOrderQueryDto.setStatus(OrderStatus.USING.getCode());
            return success(orderBaseService.getMeiTuanUserOrderList(requestObject.getData()));
        }
        LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        return success();
    }

    @ApiOperation(value = "APP用户端创建借订单", notes = "此接口主要用户端下单借电池")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/borrowBattery2", method = RequestMethod.POST)
    @DefaultVersion
    @ResponseBody
    public ResponseObject<AppOrderVo> createBorrowOrderOnCabinet2(@RequestBody @Valid RequestObject<PayOrderDto> requestObject) {
        User user = userService.getCurrentUser();
        Device device = deviceService.selectById(requestObject.getData().getSno());
        AppOrderVo order= null;
        if(Objects.isNull(device)){
            LeaseException.throwSystemException(LeaseExceEnums.CABINET__DO_NOT_EXIS);
        }
        if(device.getHwVer().equals("v2")){
            order = orderBaseService.borrowOrderOnCabinet2 (device,user,OrderBaseFromType.QSHD_APP.getCode());
        }else {
            order = orderBaseService.borrowBatteryOnCabinet(device,user, OrderBaseFromType.QSHD_APP.getCode());
        }
        return success(order);
    }

    @ApiOperation(value = "APP骑士换电-换-电池")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/changeBattery2", method = RequestMethod.POST)
    public ResponseObject changeBatteryOnCabinet2(@RequestBody @Valid RequestObject<AppUsingOrderDto> requestObject) {
        AppUsingOrderDto dto=requestObject.getData();
        String cabinetSno =dto.getSno();
        Device device = deviceService.selectById(cabinetSno);

        if(Objects.isNull(device)){
            LeaseException.throwSystemException(LeaseExceEnums.CABINET__DO_NOT_EXIS);
        }
        User user = userService.getCurrentUser();
        AppOrderVo appOrderVo = null;

        //判断用户是否为预删除的企业用户,是的就把换电请求更改为还电请求    2020-04-17
        OrderBase orderBase = null;
        CompanyUser companyUser = companyUserService.selectOne(new EntityWrapper<CompanyUser>()
                .eq("user_id", user.getId())
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                .eq("pre_deleted", 1));
        if(Objects.nonNull(companyUser)){
            logger.info("查询到用户{}为企业预删除用户，换电请求更改为还电请求", user.getId());
            if(device.getHwVer().equals("v2")){
                appOrderVo  = orderBaseService.returnBatteryOnCabinet2 (device,user,dto.getOrderNo());
            }else {
                orderBase  = orderBaseService.remandBatteryFinshOrder (device,user,dto.getOrderNo());
            }

            return success(appOrderVo == null?orderBase:appOrderVo);
        }

        //判断延押用户是否过期,是的就把换电请求更改为还电请求    2020-06-28
        UserWallet depositWallet = userWalletService.selectUserWallet(user.getId(), WalletEnum.DEPOSIT.getCode(), device.getProvince(), device.getCity());
        if (Objects.nonNull(depositWallet)) {
            if(depositWallet.getDepositType() == 2){
                //查询用户延押记录
                EntityWrapper<UserDelayDepositRecord> userDelayDepositRecordWrapper = new EntityWrapper<>();
                userDelayDepositRecordWrapper.eq("user_id", user.getId());
                userDelayDepositRecordWrapper.eq("is_deleted", 0);
                //按延押结束日期降序
                userDelayDepositRecordWrapper.orderBy("end_time", false);
                UserDelayDepositRecord userDelayDepositRecord = userDelayDepositRecordService.selectOne(userDelayDepositRecordWrapper);
                if(Objects.nonNull(userDelayDepositRecord)){
                    if(userDelayDepositRecord.getEndTime().before(new Date())){
                        //延押已过期
                        logger.info("用户延押已过期,换电请求更改为还电请求,用户id={}", user.getId());
                        if(device.getHwVer().equals("v2")){
                            appOrderVo  = orderBaseService.returnBatteryOnCabinet2 (device,user,dto.getOrderNo());
                        }else {
                            orderBase  = orderBaseService.remandBatteryFinshOrder (device,user,dto.getOrderNo());
                        }

                        return success(appOrderVo == null?orderBase:appOrderVo);
                    }
                }else{
                    logger.info("用户没有延押记录,换电请求更改为还电请求,用户id={}", user.getId());
                    if(device.getHwVer().equals("v2")){
                        appOrderVo  = orderBaseService.returnBatteryOnCabinet2 (device,user,dto.getOrderNo());
                    }else {
                        orderBase  = orderBaseService.remandBatteryFinshOrder (device,user,dto.getOrderNo());
                    }

                    return success(appOrderVo == null?orderBase:appOrderVo);
                }

            }
        }

        if(device.getHwVer().equals("v2")){
            appOrderVo = orderBaseService.changeBatteryOnCabinet2 (device,user,dto.getOrderNo(),OrderBaseFromType.QSHD_APP.getCode());
        }else {
            appOrderVo = orderBaseService.changeBatteryOnCabinet(device,user,dto.getOrderNo(),OrderBaseFromType.QSHD_APP.getCode());
        }

        return success(appOrderVo);
    }

    @ApiOperation(value = "APP骑士换电-还-电池")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/returnBattery2", method = RequestMethod.POST)
    public ResponseObject returnBatteryOnCabinet2(@RequestBody @Valid RequestObject<AppUsingOrderDto> requestObject) {
        AppUsingOrderDto dto=requestObject.getData();
        String cabinetSno =dto.getSno();
        Device device = deviceService.selectById(cabinetSno);
        if(Objects.isNull(device)){
            LeaseException.throwSystemException(LeaseExceEnums.CABINET__DO_NOT_EXIS);
        }

        User user = userService.getCurrentUser();
        AppOrderVo  appOrderVo = null;
        OrderBase orderBase = null;
        if(device.getHwVer().equals("v2")){
            appOrderVo  = orderBaseService.returnBatteryOnCabinet2 (device,user,dto.getOrderNo());
        }else {
            orderBase  = orderBaseService.remandBatteryFinshOrder (device,user,dto.getOrderNo());
        }

        return success(appOrderVo == null?orderBase:appOrderVo);
    }

    @ApiOperation(value = "获取博力威控制流程状态")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/ctrlState", method = RequestMethod.POST)
    public ResponseObject ctrlState(@RequestBody @Valid RequestObject<OrderBaseOccupyDto> requestObject) {
        return success(boliweiCtrlService.ctrlState(requestObject.getData().getOrderNo()));
    }

    @ApiOperation(value = "App请求pin码", notes = "App请求pin码")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/getPinKey", method = RequestMethod.POST)
    @DefaultVersion
    public
    @ResponseBody
    ResponseObject<String> getPinKey(@RequestBody @Valid RequestObject<AppUsingOrderDto> requestObject) {
        Integer pinKey = orderBaseService.getPinKey(requestObject.getData(), OrderBaseFromType.QSHD_APP.getCode());
        return success(pinKey.toString());
    }

    /**
     * option getQrCode 代表获取二维码字符串，getSanQrCodeResult 代表获取用户扫码成功与否的结果
     * @param requestObject
     * @param
     * @return
     */
    @ApiOperation(value = "获取小程序换电二维码",notes = "body 传参描述0:代表借电,1:代表还电,2:代表换电  /qrCodeOrder/getQrCode获取二维码   /qrCodeOrder/getSanQrCodeResult 获取二维码结果 -1 代表无此码，2代表已经领用，3 代表已经消费4 代表已失效" )
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/qrCodeOrder/{option}", method = RequestMethod.POST)
    public ResponseObject qrCodeOrder(@RequestBody @Valid RequestObject<WidgetQrCodeDto> requestObject, @PathVariable("option") String option) {
        return success(orderBaseService.qrCodeOrder (requestObject.getData (),option));
    }

    @ApiOperation(value = "用户端获取充值类型值", notes = "获取后台配置的充值金额")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/getBalanceType", method = RequestMethod.POST)
    public
    @ResponseBody
    ResponseObject getBalanceType(@RequestBody @Valid RequestObject requestObject) {
        return success(userWalletService.getBalanceType());
    }

    @ApiOperation(value = "用户端创建钱包充值订单", notes = "此接口主要用户端下充值单")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/balance", method = RequestMethod.POST)
    public
    @ResponseBody
    ResponseObject chargeOrder(@RequestBody @Valid RequestObject<ChargeOrderDto> requestObject) {
        UserWalletChargeOrder userWalletChargeOrder = userWalletChargeOrderService.createRechargeOrder(requestObject.getData());
        return success(userWalletChargeOrder);
    }

    @ApiOperation(value = "用户端创建押金钱包订单", notes = "此接口主要用户端下押金单")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/deposit", method = RequestMethod.POST)
    @ResponseBody
    @DefaultVersion
    public ResponseObject depositOrder(@RequestBody @Valid RequestObject requestObject) {
        DepositOrderQuery depositOrderQuery = JSONObject.parseObject(JSONObject.toJSONString(requestObject.getData()), DepositOrderQuery.class);
        FeeStandard feeStandard = feeStandardService.selectById(depositOrderQuery.getFeeStandardId());
        DepositOrderDto depositOrderDto = new DepositOrderDto();
        depositOrderDto.setProvince(feeStandard.getProvince());
        depositOrderDto.setCity(feeStandard.getCity());
        depositOrderDto.setMoney(feeStandard.getDeposit());

        UserWalletChargeOrder userWalletChargeOrder = userWalletChargeOrderService.createDepositOrder(depositOrderDto,feeStandard.getServiceType() );
        return success(userWalletChargeOrder);
    }

    @ApiOperation(value = "用户端创建 免押金 钱包订单", notes = "此接口主要用户端下 免押金单")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/depositByFree", method = RequestMethod.POST)
    @ResponseBody
    @DefaultVersion
    public ResponseObject depositOrderByFree(@RequestBody @Valid RequestObject requestObject) {
        DepositOrderQuery depositOrderQuery = JSONObject.parseObject(JSONObject.toJSONString(requestObject.getData()), DepositOrderQuery.class);
        FeeStandard feeStandard = feeStandardService.selectById(depositOrderQuery.getFeeStandardId());
        DepositOrderDto depositOrderDto = new DepositOrderDto();
        depositOrderDto.setProvince(feeStandard.getProvince());
        depositOrderDto.setCity(feeStandard.getCity());
        //免押，订单金额为0
        BigDecimal bigDecimal = new BigDecimal(0);
        depositOrderDto.setMoney(bigDecimal);
        UserWalletChargeOrder userWalletChargeOrder = userWalletChargeOrderService.createDepositOrderByFree(depositOrderDto, feeStandard.getServiceType());
        return success();
    }

    @ApiOperation(value = "查询逾期费用", notes = "查询逾期费用")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/queryOverdue", method = RequestMethod.POST)
    public ResponseObject queryOverdue() {
        return success(userWalletChargeOrderService.queryOverdue());
    }

    @ApiOperation(value = "用户端创建逾期补缴订单", notes = "用户端创建逾期补缴订单")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/overdue", method = RequestMethod.POST)
    @ResponseBody
    @DefaultVersion
    public ResponseObject overdueOrder(@RequestBody @Valid RequestObject<DepositOrderDto> requestObject) {
        return success(userWalletChargeOrderService.createOverdueOrder(requestObject.getData()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "用户端创建租金钱包订单", notes = "用户端创建租金钱包订单", consumes = "application/json")
    @PostMapping(value = "/add")
    public ResponseObject add(@RequestBody @Valid RequestObject<TimePackageChargeOrderAddDto> requestObject) {
        return success(timePackageOrderService.add2(requestObject.getData()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "返回活动剩余次数，活动天数", notes = "返回活动剩余次数，活动天数", consumes = "application")
    @PostMapping(value = "/remind")
    public ResponseObject remind(@RequestBody @Valid RequestObject<String> requestObject) {
        String data = requestObject.getData();
        Map<String, Integer> map = timePackageOrderService.getNumber(data);
        return success(map);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "⽤户缴费信息推送", notes = "⽤户缴费信息推送", consumes = "application/json")
    @RequestMapping(value = "/paymentinfosync", method = RequestMethod.POST)
    @ResponseBody
    public ResponseObject paymentInfoSync(@RequestBody @Valid RequestObject<PaymentInfoSyncDto> requestObject) {
        return meituanWalletChargeOrderService.paymentInfoSync(requestObject.getData());
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "缴费信息结果查询", notes = "查询缴费信息处理结果", consumes = "application/json")
    @RequestMapping(value = "/paymentinfosyncresultquery", method = RequestMethod.POST)
    @ResponseBody
    public ResponseObject paymentInfoSyncResultQuery(@RequestBody @Valid RequestObject<PaymentInfoSyncResultQueryDto> requestObject) {
        return meituanWalletChargeOrderService.paymentInfoSyncResultQuery(requestObject.getData());
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "查询⽤户已购买押⾦/租⾦订单列表", notes = "查询⽤户已购买押⾦/租⾦列表，只返回待⽣效和已⽣效记录", consumes = "application/json")
    @RequestMapping(value = "/queryTradeOrderList", method = RequestMethod.POST)
    @ResponseBody
    public ResponseObject queryTradeOrderList(@RequestBody @Valid RequestObject<JSONObject> requestObject) {
        return meituanWalletChargeOrderService.queryTradeOrderList(requestObject.getData());
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "提交扫码换电申请", notes = "提交扫码换电申请", consumes = "application/json")
    @RequestMapping(value = "/batteryexchangeapply", method = RequestMethod.POST)
    public ResponseObject batteryexchangeapply(@RequestBody @Valid RequestObject<MeiTuanUserDto> requestObject,ResponseObject responseObject) {


        MeiTuanUserDto meiTuanUserDto = requestObject.getData();
        logger.info("美团提交扫码换电申请tid:{}",meiTuanUserDto.getTid());
       //return redisService.lock(MeiTuanUserDto.class, meiTuanUserDto.getScanOrderId(), () -> {
            // 换电类型 业务类型 0 借/换 1 借 2 换 3 还    传0时，供应商需按照骑⼿⽬前持有电池状态，判断是借还是换电池）
            Integer type = meiTuanUserDto.getBusinessType();
            // 美团用户标识
            String mtDriverId = meiTuanUserDto.getMtDriverId();

            String scanOrderId = meiTuanUserDto.getScanOrderId();
            //查找设备
            String qrccode = meiTuanUserDto.getQrCode();
            logger.info("扫码换电-设备qrcode=" + qrccode);
            Wrapper<Device> deviceWrapper = new EntityWrapper<>();
            deviceWrapper.eq("content_url", qrccode);
            Device device = deviceService.selectOne(deviceWrapper);
            if (Objects.isNull(device)) {
                LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DEVICEEXTCABINET_SNO_NOT_EXIST);
            }
            // 柜子sno
            String sno = device.getSno();

            // 得到用户
            User user = userService.selectOne(new EntityWrapper<User>().eq("mt_driver_id", mtDriverId));
            if (Objects.isNull(user)) {
                LeaseException.throwSystemException(LeaseExceEnums.MEITUAN_NOT_BIND_ID_ERROR);
            }

            OrderBase orderBase = null;

            orderBase = orderBaseService.selectOne(new EntityWrapper<OrderBase>()
                    .eq("order_status", OrderStatus.USING.getCode()).eq("user_id", user.getId()).last("limit 1"));

            Integer pinKey = null;

            if (user.getAuthenticationType() == 0) {
                LeaseException.throwSystemException(LeaseExceEnums.NO_REAL_NAME_AUTHENTICATION);
            }

            AppOrderVo appOrderVo = null;

            // 如果柜子离线 进行离线换电请求
            if (!device.getOnlineStatus().equals(DeviceOnlineStatus.ONLINE.getCode())) {
                // 如果用户手中无订单 不能进行离线换电
                if (Objects.isNull(orderBase)) {
                    responseObject.setCode("3000");
                    responseObject.setMessage("柜子离线,无订单,不能进行离线换电");
                    return responseObject;
                }
                AppUsingOrderDto orderDto = new AppUsingOrderDto();
                orderDto.setSno(sno);
                orderDto.setOrderNo(orderBase.getOrderNo());
                pinKey = orderBaseService.getPinKey(orderDto, OrderBaseFromType.MEITUAN.getCode());
                type = 2;
            } else {
                switch (type) {
                    case 0:
                        // 如果有订单在手中 进行换操作 否则进行借
                        if (Objects.nonNull(orderBase)) {
                            if (device.getHwVer().equals("v2")) {
                                appOrderVo = orderBaseService.changeBatteryOnCabinet2(device, user, orderBase.getOrderNo(), OrderBaseFromType.MEITUAN.getCode());
                            } else {
                                appOrderVo = orderBaseService.changeBatteryOnCabinet(device, user, orderBase.getOrderNo(), OrderBaseFromType.MEITUAN.getCode());
                            }
                            type = 2;
                        } else {
                            if (device.getHwVer().equals("v2")) {
                                appOrderVo = orderBaseService.borrowOrderOnCabinet2(device, user,OrderBaseFromType.MEITUAN.getCode());
                            } else {
                                appOrderVo = orderBaseService.borrowBatteryOnCabinet(device, user,OrderBaseFromType.MEITUAN.getCode());
                            }
                            type = 1;
                        }
                        break;
                    case 1:
                        if (device.getHwVer().equals("v2")) {
                            appOrderVo = orderBaseService.borrowOrderOnCabinet2(device, user, OrderBaseFromType.MEITUAN.getCode());
                        } else {
                            appOrderVo = orderBaseService.borrowBatteryOnCabinet(device, user, OrderBaseFromType.MEITUAN.getCode());
                        }
                        break;
                    case 2:
                        if (device.getHwVer().equals("v2")) {
                            appOrderVo = orderBaseService.changeBatteryOnCabinet2(device, user, orderBase.getOrderNo(), OrderBaseFromType.MEITUAN.getCode());
                        } else {
                            appOrderVo = orderBaseService.changeBatteryOnCabinet(device, user, orderBase.getOrderNo(), OrderBaseFromType.MEITUAN.getCode());
                        }
                        break;
                    case 3:
                        if (device.getHwVer().equals("v2")) {
                            appOrderVo = orderBaseService.returnBatteryOnCabinet2(device, user, orderBase.getOrderNo());
                        } else {
                            orderBaseService.remandBatteryFinshOrder(device, user, orderBase.getOrderNo());
                        }
                        break;
                }
            }

            //缓存 美团订单号scanOrderId 与订单关系
            JSONObject object = new JSONObject();
            if(Objects.nonNull(orderBase)){
                object.put("oldOrderNo",orderBase.getOrderNo());
            }else{
                object.put("oldOrderNo",null);
            }

            if (Objects.nonNull(appOrderVo)) {
                object.put("orderNo", appOrderVo.getOrderNo());
            } else {
                object.put("orderNo", orderBase.getOrderNo());
            }
            if (type.equals(0)) {
                if (Objects.nonNull(orderBase)) {
                    object.put("type", 2);
                } else {
                    object.put("type", 1);
                }
            } else {
                object.put("type", type);
            }
            redisService.cacheMeiTuanChangeStatus(scanOrderId, object.toString(), 24);  //存一个24小时缓存


            // 缓存orderNO 与 美团订单 scanOrderId 对应关系,推送结果使用
            object = new JSONObject();
            object.put("type", type);
            object.put("scanOrderId", scanOrderId);
            object.put("cabinetSno", sno);
            String orderNo = null;
            if (Objects.nonNull(appOrderVo)) {
                orderNo = appOrderVo.getOrderNo();
            } else {
                orderNo = orderBase.getOrderNo();
            }
            redisService.cacheMeiTuanOrder(orderNo, object.toString());
            if(Objects.nonNull(orderBase)){
                redisService.cacheMeiTuanOrder(orderBase.getOrderNo(),object.toString());
            }

            Map<String, Object> map = new HashMap<>();
            map.put("businessType", type);
            map.put("exchangeOnline", device.getOnlineStatus() == 2 ? 0 : 1);
            map.put("offlineCode", pinKey);
            return success(map);
        //});
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "美团查询换电结果", notes = "美团查询换电结果", consumes = "application/json")
    @RequestMapping(value = "/exchangeresultquery", method = RequestMethod.POST)
    public ResponseObject exchangeresultquery(@RequestBody @Valid RequestObject<MeiTuanUserDto> requestObject) {
        MeiTuanUserDto meiTuanUserDto = requestObject.getData();
        // 美团用户标识
        String mtDriverId = meiTuanUserDto.getMtDriverId();

        String scanOrderId = meiTuanUserDto.getScanOrderId();
        String meiTuanChangeStatus = redisService.getMeiTuanChangeStatus(scanOrderId);
        JSONObject changeStatus = JSONObject.parseObject(meiTuanChangeStatus);
        Object type = null;
        String orderNo = null;
        String oldOrderNo=null;
        if(Objects.nonNull(changeStatus)){
            orderNo = changeStatus.get("orderNo")+"";
            type = changeStatus.get("type");
            if(changeStatus.containsKey("oldOrderNo")){
                oldOrderNo = changeStatus.getString("oldOrderNo");
            }

        }
        logger.info("美团查询换电结果tid:{}",meiTuanUserDto.getTid());
        OrderBase orderBase = null;
        OrderBase batteryReturnOrderBase = null;
        Map<String,Object> map = new HashMap<>();
        if(type != null && (Objects.equals(type,1) || Objects.equals(type,3) )){  //借电
            orderBase = orderBaseService.selectOne(new EntityWrapper<OrderBase>()
                   .eq("order_no",orderNo).last("limit 1"));
        } else if (type != null && (Objects.equals(type,2))) { // 换
            // 借出订单
            orderBase = orderBaseService.selectById(orderNo);
            // 还订单
            //batteryReturnOrderBase = orderBaseService.selectOne(new EntityWrapper<OrderBase>().eq("renew_order_no", orderBase.getRenewOrderNo()));
            if(Objects.nonNull(oldOrderNo)) {
                batteryReturnOrderBase = orderBaseService.selectById(oldOrderNo);
            }
        }

        if(Objects.isNull(orderBase)){
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
        }

        map.put("scanOrderId",scanOrderId);
        BoliweiCtrlStateDto boliweiCtrlStateDto = boliweiCtrlService.ctrlState(orderBase.getOrderNo());
        logger.warn("美团订单轮询缓存|orderNo={}|cacheState={}",orderBase.getOrderNo(),JSONObject.toJSONString(boliweiCtrlStateDto));
        System.out.println("=========="+(boliweiCtrlStateDto.getState().equals(-1)));
        if(Objects.nonNull(batteryReturnOrderBase) && boliweiCtrlStateDto.getState().equals(-1)){
            boliweiCtrlStateDto = boliweiCtrlService.ctrlState(batteryReturnOrderBase.getOrderNo());
            logger.warn("美团订单轮询归还缓存|oldOrderNo={}|cacheState={}",batteryReturnOrderBase.getOrderNo(),JSONObject.toJSONString(boliweiCtrlStateDto));
        }

        int state = boliweiCtrlStateDto.getState().intValue();
//        SUCCESS_BORROW("1104", "租借成功"),//借成功
//                SUCCESS_REMAND("2105", "归还成功"),//还成功
//                SUCCESS_EXCHANGE("204", "换电成功"),//换成功

        /*switch (boliweiCtrlStateDto.getState()) {
            case -1:
                if (orderBase.getBatterySn() != null){
                    map.put("status", 100);
                    break;
                }
                map.put("status", boliweiCtrlStateDto.getState());
                break;
            case 1104:
            case 2105:
            case 204:
            *//*case 7100://门锁打开失败
            case 7101://电池锁打开失败*//*
            case 7102:
            case 7103:
                map.put("status", 100);
                break;
            default:
                map.put("status", 500);
                break;

        }*/

        if( state == 1104 || state == 2105 || state == 204 || state==7102 || state==7101 || state==7103 ){
            map.put("status", 100);
        } else if(state == -1 && orderBase.getBatterySn() != null){
            map.put("status", 100);
        } else if(OrderAbnormalReason.FAILURE_BORROW_OPEN_D_LOCK.getCode().equals(state) || OrderAbnormalReason.FAILURE_BORROW_OPEN_B_LOCK.getCode().equals(state) ||
                OrderAbnormalReason.FAILURE_BORROW_BATTERY_OUT.getCode().equals(state) || OrderAbnormalReason.ERROR_BORROW_CHECK_DOOR_EXCEP.getCode().equals(state) ||
                OrderAbnormalReason.ERROR_BORROW_CHECK_BATTERY_LOCK_EXCEP.getCode().equals(state) || OrderAbnormalReason.ERROR_BORROW_CHECK_BATTERY_EXIST_EXCEP.getCode().equals(state) ||
                OrderAbnormalReason.FAILURE_REMAND_OPEN_D_LOCK.getCode().equals(state) || OrderAbnormalReason.FAILURE_REMAND_OPEN_B_LOCK.getCode().equals(state) ||
                OrderAbnormalReason.FAILURE_REMAND_BATTERY_IN.getCode().equals(state) || OrderAbnormalReason.FAILURE_REMAND_BATTERY_CHECK.getCode().equals(state) ||
                OrderAbnormalReason.RETURN_BATTERY_SUCCESS_NOT_CLOSE_DOOR.getCode().equals(state) || OrderAbnormalReason.RROR_REMAND_NOT_BATTERY_LOCK.getCode().equals(state) ||
                OrderAbnormalReason.RROR_REMAND_NOT_QSHD_BATTERY.getCode().equals(state) || OrderAbnormalReason.RROR_REMAND_NO_BATTERY_BORROW.getCode().equals(state) ||
                OrderAbnormalReason.RETURN_BATTERY_FAIL_NOT_CLOSE_DOOR.getCode().equals(state) || OrderAbnormalReason.ERROR_REMAND_CHECK_BATTERY_LOCK_EXCEP.getCode().equals(state) ||
                OrderAbnormalReason.ERROR_REMAND_CHECK_DOOR_EXCEP.getCode().equals(state) || OrderAbnormalReason.ERROR_REMAND_CHECK_BATTERY_EXIST_EXCEP.getCode().equals(state) ||
                OrderAbnormalReason.ERROR_REMAND_CHECK_BATTERY_EXCEP.getCode().equals(state) || OrderAbnormalReason.ERROR_REMAND_CHECK_CLOSE_BATTERY_EXCEP.getCode().equals(state) ||
                OrderAbnormalReason.ERROR_REMAND_CHECK_CLOSE_DOOR_EXCEP.getCode().equals(state) || OrderAbnormalReason.FAILURE_EXCHANGE_RETURN_OPEN_D_LOCK.getCode().equals(state) ||
                OrderAbnormalReason.FAILURE_EXCHANGE_RETURN_OPEN_B_LOCK.getCode().equals(state) || OrderAbnormalReason.FAILURE_EXCHANGE_RETURN_BATTERY_OUT.getCode().equals(state) ||
                OrderAbnormalReason.FAILURE_EXCHANGE_RETURN_DONE.getCode().equals(state) || OrderAbnormalReason.COMMAND_TIME_OUT.getCode().equals(state) ||
                OrderAbnormalReason.NO_BATTERY_BORROW.getCode().equals(state) || OrderAbnormalReason.RROR_REMAND_NOT_BATTERY_LOCK.getCode().equals(state)){
            map.put("status", 500);   // 失败
        } else {
            map.put("status", state);
        }

        map.put("cabinetSn",orderBase.getSno());
        map.put("mtDriverId",mtDriverId);
        map.put("businessType",type);
        map.put("borrowBatterySn",orderBase.getBatterySn());
        Date rentaltime = orderBase.getRentalTime();
        if(Objects.nonNull(rentaltime)){
            map.put("borrowTime",rentaltime.getTime()/1000 + "");
        }else{
            rentaltime = orderBase.getCtime();
            map.put("borrowTime",rentaltime.getTime()/1000 + "");
        }

        if (Objects.equals(1,type)){
            map.put("returnBatterySn",null);
            map.put("returnTime",null);
        } else if (Objects.equals(2,type)){
            if(Objects.nonNull(batteryReturnOrderBase)){
                map.put("returnBatterySn",batteryReturnOrderBase.getBatterySn());
                Date returnTime = batteryReturnOrderBase.getReturnTime();
                if(Objects.nonNull(returnTime)){
                    map.put("returnTime",returnTime.getTime()/1000);
                }
            } else {
                map.put("returnBatterySn",null);
                map.put("returnTime",null);
            }
        } else if (Objects.equals(3,type)){
            if(Objects.nonNull(orderBase)){
                map.put("returnBatterySn",orderBase.getBatterySn());
                Date returnTime = orderBase.getReturnTime();
                if(Objects.nonNull(returnTime)){
                    map.put("returnTime",returnTime.getTime()/1000);
                }
            } else {
                map.put("returnBatterySn",null);
                map.put("returnTime",null);
            }
        }

        return success(map);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "检查是否预删除企业员工", notes = "检查是否预删除企业员工", consumes = "application/json")
    @RequestMapping(value = "/checkPreDeleteUser", method = RequestMethod.POST)
    public ResponseObject checkPreDeleteUser(){
        return success(companyUserService.checkPreDeleteUser());
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "开城活动下单", notes = "开城活动下单", consumes = "application/json")
    @PostMapping(value = "/addOpenCity")
    public ResponseObject addOpenCity(@RequestBody @Valid RequestObject<OpenCityPackageAddDto> requestObject) {
        return timePackageOrderService.addOpenCity(requestObject.getData());
    }

    @ApiOperation(value = "用户端创建延缴押金服务费订单", notes = "用户端创建延缴押金服务费订单")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/delayDepositService", method = RequestMethod.POST)
    @ResponseBody
    @DefaultVersion
    public ResponseObject delayDepositService(@RequestBody @Valid RequestObject<DepositOrderQuery> requestObject) {
        return success(userWalletChargeOrderService.delayDepositService(requestObject.getData()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "检查是否延押过期", notes = "检查是否延押过期", consumes = "application/json")
    @RequestMapping(value = "/checkUserDelayDeposit", method = RequestMethod.POST)
    public ResponseObject checkUserDelayDeposit(@RequestBody @Valid RequestObject<String> requestObject){
        String cabinetSno =requestObject.getData();
        Device device = deviceService.selectById(cabinetSno);
        User user = userService.getCurrentUser();

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("type", 0);

        //判断延押用户是否过期    2020-06-28
        UserWallet depositWallet = userWalletService.selectUserWallet(user.getId(), WalletEnum.DEPOSIT.getCode(), device.getProvince(), device.getCity());
        if (Objects.nonNull(depositWallet)) {
            if(depositWallet.getDepositType() == 2){
                //查询用户延押记录
                EntityWrapper<UserDelayDepositRecord> userDelayDepositRecordWrapper = new EntityWrapper<>();
                userDelayDepositRecordWrapper.eq("user_id", user.getId());
                userDelayDepositRecordWrapper.eq("is_deleted", 0);
                //按延押结束日期降序
                userDelayDepositRecordWrapper.orderBy("end_time", false);
                UserDelayDepositRecord userDelayDepositRecord = userDelayDepositRecordService.selectOne(userDelayDepositRecordWrapper);
                if(Objects.nonNull(userDelayDepositRecord)){
                    if(userDelayDepositRecord.getEndTime().before(new Date())){
                        //延押已过期
                        logger.info("用户延押已过期,用户id={}", user.getId());
                        jsonObject.put("type", 1);
                        jsonObject.put("message", "您的延押已到期，请及时缴纳押金");
                    }
                }else{
                    logger.info("用户没有延押记录,用户id={}", user.getId());
                    jsonObject.put("type", 1);
                    jsonObject.put("message", "您的延押已到期，请及时缴纳押金");
                }

            }
        }
        return success(jsonObject);
    }

}


