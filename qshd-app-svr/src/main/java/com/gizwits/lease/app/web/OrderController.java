package com.gizwits.lease.app.web;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.lease.boliwei.BoliweiCtrlService;
import com.gizwits.lease.common.version.DefaultVersion;
import com.gizwits.lease.common.version.Version;
import com.gizwits.lease.company.entity.CompanyUser;
import com.gizwits.lease.company.service.CompanyUserService;
import com.gizwits.lease.constant.WalletEnum;
import com.gizwits.lease.device.cabinet2.WidgetQrCodeDto;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.device.vo.DeviceUsingVo;
import com.gizwits.lease.enums.OrderBaseFromType;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.fee.entity.FeeStandard;
import com.gizwits.lease.fee.service.FeeStandardService;
import com.gizwits.lease.order.dao.OrderBaseDao;
import com.gizwits.lease.order.dto.*;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.entity.dto.EarlyEndDto;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.order.vo.AppOrderDetailVo;
import com.gizwits.lease.order.vo.AppOrderVo;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.pinkey.service.CabinetPinKeyService;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.user.dto.ChargeCardOrderDto;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.entity.UserChargeCardOrder;
import com.gizwits.lease.user.service.UserChargeCardOrderService;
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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * Created by GaGi on 2017/7/31.
 */
@EnableSwagger2
@Api(description = "提供用户订单接口包含创建订单，查看订单，删除订单")
@RestController
@RequestMapping("/app/order")
public class OrderController extends BaseController {

    Logger logger = LoggerFactory.getLogger(OrderController.class);

    @Autowired
    private OrderBaseDao orderBaseDao;
    @Autowired
    private OrderBaseService orderBaseService;

    @Autowired
    private UserWalletChargeOrderService userWalletChargeOrderService;
    @Autowired
    private UserChargeCardOrderService userChargeCardOrderService;

    @Autowired
    private UserService userService;

    @Autowired
    private BoliweiCtrlService boliweiCtrlService;

    @Autowired
    private TimePackageOrderService timePackageOrderService;

    @Autowired
    private FeeStandardService feeStandardService;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private CabinetPinKeyService cabinetPinKeyService;

    @Autowired
    private CompanyUserService companyUserService;

    @Autowired
    private UserWalletService userWalletService;

    @Autowired
    private UserDelayDepositRecordService userDelayDepositRecordService;




    @ApiOperation(value = "App请求pin码", notes = "App请求pin码")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/getPinKey", method = RequestMethod.POST)
    @DefaultVersion
    public
    @ResponseBody
    ResponseObject<String> getPinKey(@RequestBody @Valid RequestObject<AppUsingOrderDto> requestObject) {

        Integer pinKey = orderBaseService.getPinKey(requestObject.getData(), OrderBaseFromType.APPLET.getCode());
        return success(pinKey.toString());
    }




    @ApiOperation(value = "用户端创建消费订单", notes = "此接口主要用户端下单")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/consume/order", method = RequestMethod.POST)
    @DefaultVersion
    public
    @ResponseBody
    ResponseObject<AppOrderVo> consumeOrder(@RequestBody @Valid RequestObject<PayOrderDto> requestObject, HttpServletRequest request) {
        LeaseException.throwSystemException(LeaseExceEnums.UNSUPPORT_OPERATOIN);
        //AppOrderVo order = orderBaseService.createOrder(requestObject.getData(), BrowserUtil.getUserBrowserType(request));
        return success();
    }

    @Version(uri = "/consume/order", version = "boliwei")
    public ResponseObject<AppOrderVo> consumeOrderForBoliwei(@RequestBody @Valid RequestObject<PayOrderDto> requestObject, HttpServletRequest request) {

        String cabinetSno=requestObject.getData().getSno();
        User user = userService.getCurrentUser();
        Device device = deviceService.selectById(cabinetSno);

        AppOrderVo order= new AppOrderVo();

        if (Objects.nonNull(device.getHwVer())){
           if(!device.getHwVer().equals("v1")){
               LeaseException.throwSystemException(LeaseExceEnums.UNSUPPORT_OPERATOIN);
           }
        }

        String userIdStr = redisService.getcacheCabinetCtrlUser(device.getMac());
        if (Objects.isNull(userIdStr)){
            redisService.cacheCabinetCtrlUser(device.getMac(),user.getId());
        }else{
            if (!userIdStr.equals(user.getId()+"")){
                LeaseException.throwSystemException(LeaseExceEnums.QSHD_CABINET_USING);
            }
        }

        order=  orderBaseService.borrowBatteryOnCabinet (device,user, OrderBaseFromType.APPLET.getCode());

        return success(order);
    }

    @ApiOperation(value = "用户端创建钱包充值订单", notes = "此接口主要用户端下充值单")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/charge/order", method = RequestMethod.POST)
    public
    @ResponseBody
    ResponseObject chargeOrder(@RequestBody @Valid RequestObject<ChargeOrderDto> requestObject) {
        UserWalletChargeOrder userWalletChargeOrder = userWalletChargeOrderService.createRechargeOrder(requestObject.getData());
        return success(userWalletChargeOrder);
    }

    @ApiOperation(value = "用户端创建押金钱包订单", notes = "此接口主要用户端下押金单")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/deposit/order", method = RequestMethod.POST)
    @ResponseBody
    @DefaultVersion
    public ResponseObject depositOrder(@RequestBody @Valid RequestObject requestObject) {
        DepositOrderDto depositOrderDto = new DepositOrderDto();
        FeeStandard feeStandard = feeStandardService.getFeeStandard(depositOrderDto.getCity());
        Integer serviceType = 0;
        if(Objects.nonNull(feeStandard)){
            serviceType = feeStandard.getServiceType();
        }
        UserWalletChargeOrder userWalletChargeOrder = userWalletChargeOrderService.createDepositOrder(depositOrderDto, serviceType);
        return success(userWalletChargeOrder);
    }

    @Version(uri = "/deposit/order", version = "boliwei")
    public ResponseObject depositOrder2(@RequestBody @Valid RequestObject requestObject) {
        DepositOrderQuery depositOrderQuery = JSONObject.parseObject(JSONObject.toJSONString(requestObject.getData()), DepositOrderQuery.class);
        FeeStandard feeStandard = feeStandardService.selectById(depositOrderQuery.getFeeStandardId());
        DepositOrderDto depositOrderDto = new DepositOrderDto();
        depositOrderDto.setProvince(feeStandard.getProvince());
        depositOrderDto.setCity(feeStandard.getCity());
        depositOrderDto.setMoney(feeStandard.getDeposit());
        UserWalletChargeOrder userWalletChargeOrder = userWalletChargeOrderService.createDepositOrder(depositOrderDto, feeStandard.getServiceType());
        //2019-7-29 去除首次交押金送天数
        /*if (timePackageOrderService.isFirstUse(userService.getCurrentUser())) {
            Integer boliweiFirstGiveNum = SysConfigUtils.get(CommonSystemConfig.class).getBoliweiFirstGiveNum();
            if(boliweiFirstGiveNum>0) {
                userWalletChargeOrder.setFirstGiveNum(boliweiFirstGiveNum);
            }
        }*/
        return success(userWalletChargeOrder);
    }

    @ApiOperation(value = "用户端创建 免押金 钱包订单", notes = "此接口主要用户端下 免押金单")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/deposit/orderByFree", method = RequestMethod.POST)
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

    @ApiOperation(value = "用户端创建逾期补缴订单", notes = "用户端创建逾期补缴订单")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/overdue/order", method = RequestMethod.POST)
    @ResponseBody
    @DefaultVersion
    public ResponseObject overdueOrder(@RequestBody @Valid RequestObject<DepositOrderDto> requestObject) {
        return success(userWalletChargeOrderService.createOverdueOrder(requestObject.getData()));
    }

    @ApiOperation(value = "用户端卡订单创建", notes = "此接口主要用户端下卡单")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/card/order", method = RequestMethod.POST)
    public
    @ResponseBody
    ResponseObject chargeCardOrder(@RequestBody @Valid RequestObject<ChargeCardOrderDto> requestObject) {
        UserChargeCardOrder userChargeCardOrder=userChargeCardOrderService.createChargeCardOrder(requestObject.getData());
        return success(userChargeCardOrder);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "分页列表", notes = "分页列表", consumes = "application/json")
    @RequestMapping(value = "/list", method = RequestMethod.POST)
    public ResponseObject<Page<WXOrderListDto>> list(@RequestBody @Valid RequestObject<Pageable<WXOrderQueryDto>> requestObject) {
        return success(orderBaseService.getWXOrderListPage(requestObject.getData()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "查询待支付订单", notes = "待支付", consumes = "application/json")
    @RequestMapping(value = "/paying", method = RequestMethod.POST)
    public ResponseObject<WXOrderListDto> paying(@RequestBody @Valid RequestObject<String> requestObject) {
        return success(orderBaseService.getWxPayingOrder(requestObject.getData()));
    }

    @Deprecated
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "批量删除订单", notes = "删除", consumes = "application/json")
    @RequestMapping(value = "/delete", method = RequestMethod.POST)
    public ResponseObject delete(@RequestBody @Valid RequestObject<List<String>> requestObject) {
        orderBaseService.deleteUserShowOrder(requestObject.getData());
        return success();
    }

    @ApiOperation(value = "用户端查询单个使用中订单", notes = "查询当前openid使用中的订单")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/using/order", method = RequestMethod.POST)
    public
    @ResponseBody
    ResponseObject<AppOrderVo> getUsingOrder(@RequestBody @Valid RequestObject<AppUsingOrderDto> requestObject) {
        AppOrderVo order = orderBaseService.getForAppOrder(requestObject.getData());
        return success(order);
    }

    @ApiOperation(value = "用户端查询多个使用中订单列表", notes = "查询当前openid使用中的订单")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/using/order/list", method = RequestMethod.POST)
    public
    @ResponseBody
    ResponseObject<List<AppOrderVo>> getUsingOrderList(@RequestBody @Valid RequestObject requestObject) {
        User user = userService.getCurrentUser();
        AppOrderListDto appOrderListDto = new AppOrderListDto(user);
        List<AppOrderVo> order = orderBaseService.getForAppOrderList(appOrderListDto);
        return success(order);
    }


    @ApiOperation(value = "用户端查询使用中设备", notes = "查询当前openid使用中的设备")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/using/device", method = RequestMethod.POST)
    public
    @ResponseBody
    ResponseObject<List<DeviceUsingVo>> getUsingDevice(@RequestBody @Valid RequestObject<String> requestObject) {
        return success(orderBaseService.getUsingDeviceList(requestObject.getData()));
    }

    @ApiOperation(value = "用户端查询使用中订单", notes = "查询当前openid使用中的订单")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/detail", method = RequestMethod.POST)
    public
    @ResponseBody
    ResponseObject<AppOrderDetailVo> getOrderDetail(@RequestBody @Valid RequestObject<String> requestObject) {
        return success(orderBaseService.getOrderDetailForApp(requestObject.getData()));

    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "App端订单列表", consumes = "application/json" ,notes = "暂时不使用")
    @PostMapping("/appOrderList")
    public ResponseObject<PageOrderAppList<OrderListDto>> appList(@RequestBody RequestObject<OrderQueryDto> requestObject) {
        return success(orderBaseService.getOrderAppListDtoPage(requestObject.getData()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "App端订单列表", consumes = "application/json" ,notes = "获取手机app 端的订单列表")
    @PostMapping("/getAppOrderList")
    @Version(uri = "/getAppOrderList",version = "boliwei")
    public ResponseObject<Page<OrderListDto>> getappOrderList(@RequestBody RequestObject<OrderQueryDto> requestObject) {
        return success(orderBaseService.getOrderListDtoPage(requestObject.getData()));
    }

    @ApiImplicitParam(paramType = "header",name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "App端订单详情",notes = "订单详情",consumes = "application/json")
    @RequestMapping(value = "/orderAppDetail",method = RequestMethod.POST)
    public ResponseObject orderAppDetail(@RequestBody @Valid ResponseObject<String> responseObject){
        OrderBase orderBase = orderBaseService.getOrderBaseByOrderNo(responseObject.getData());
        return  success(orderBaseService.orderAppDetail(orderBase));

    }

    @ApiOperation(value = "提前结束订单")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "earlyEnd", method = RequestMethod.POST)
    public ResponseObject<AppOrderVo> earlyEnd(@RequestBody @Valid RequestObject<EarlyEndDto> requestObject) {
        EarlyEndDto earlyEndDto = requestObject.getData();
        orderBaseService.earlyEnd(earlyEndDto);
        return success();
    }

    @ApiOperation(value = "博力威还电池")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "returnBattery", method = RequestMethod.POST)
    public ResponseObject returnBattery(@RequestBody @Valid RequestObject<AppUsingOrderDto> requestObject) {
        AppUsingOrderDto dto=requestObject.getData();
        String cabinetSno =dto.getSno();
        Device device = deviceService.selectById(cabinetSno);

        if (Objects.nonNull(device.getHwVer())){
            if(!device.getHwVer().equals("v1")){
                LeaseException.throwSystemException(LeaseExceEnums.UNSUPPORT_OPERATOIN);
            }
        }

        User user = userService.getCurrentUser();

        orderBaseService.remandBatteryFinshOrder(device,user,dto.getOrderNo());//新的订单流程

        return success();
    }

    @ApiOperation(value = "博力威换电池")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "changeBattery", method = RequestMethod.POST)
    public ResponseObject changeBattery(@RequestBody @Valid RequestObject<AppUsingOrderDto> requestObject) {
        AppUsingOrderDto dto=requestObject.getData();
        String cabinetSno =dto.getSno();
        Device device = deviceService.selectById(cabinetSno);
        AppOrderVo appOrderVo = null;

        if (Objects.nonNull(device.getHwVer())){
            if(!device.getHwVer().equals("v1")){
                LeaseException.throwSystemException(LeaseExceEnums.UNSUPPORT_OPERATOIN);
            }
        }

        User user = userService.getCurrentUser();

        //判断用户是否为预删除的企业用户,是的就把换电请求更改为还电请求    2020-04-17
        CompanyUser companyUser = companyUserService.selectOne(new EntityWrapper<CompanyUser>()
                .eq("user_id", user.getId())
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                .eq("pre_deleted", 1));
        if(Objects.nonNull(companyUser)){
            logger.info("查询到用户{}为企业预删除用户，换电请求更改为还电请求", user.getId());
            orderBaseService.remandBatteryFinshOrder(device,user,dto.getOrderNo());//新的订单流程

            return success(appOrderVo);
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
                        orderBaseService.remandBatteryFinshOrder(device,user,dto.getOrderNo());
                        return success(appOrderVo);
                    }
                }else{
                    logger.info("用户没有延押记录,换电请求更改为还电请求,用户id={}", user.getId());
                    orderBaseService.remandBatteryFinshOrder(device,user,dto.getOrderNo());
                    return success(appOrderVo);
                }

            }
        }

        appOrderVo= orderBaseService.changeBatteryOnCabinet (device,user,dto.getOrderNo(), OrderBaseFromType.APPLET.getCode());

        return success(appOrderVo);
    }

    @ApiOperation(value = "获取博力威控制流程状态")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "ctrlState", method = RequestMethod.POST)
    public ResponseObject ctrlState(@RequestBody @Valid RequestObject<String> requestObject) {
        return success(boliweiCtrlService.ctrlState(requestObject.getData()));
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


    @ApiOperation(value = "2.0用户端创建借订单", notes = "此接口主要2.0用户端下单借电池")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/borrowBattery/cabinet2", method = RequestMethod.POST)
    @DefaultVersion
    @ResponseBody
    public ResponseObject<AppOrderVo> createBorrowOrderOnCabinet2(@RequestBody @Valid RequestObject<PayOrderDto> requestObject) {

        User user = userService.getCurrentUser();
        Device device = deviceService.selectById(requestObject.getData().getSno());
        AppOrderVo order= orderBaseService.borrowOrderOnCabinet2 (device,user,OrderBaseFromType.APPLET.getCode());
        return success(order);
    }

    @ApiOperation(value = "2.0骑士换电-换-电池")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/changeBattery/cabinet2", method = RequestMethod.POST)
    public ResponseObject changeBatteryOnCabinet2(@RequestBody @Valid RequestObject<AppUsingOrderDto> requestObject) {
        AppUsingOrderDto dto=requestObject.getData();
        String cabinetSno =dto.getSno();
        Device device = deviceService.selectById(cabinetSno);
        User user = userService.getCurrentUser();

        //判断用户是否为预删除的企业用户,是的就把换电请求更改为还电请求    2020-04-17
        CompanyUser companyUser = companyUserService.selectOne(new EntityWrapper<CompanyUser>()
                .eq("user_id", user.getId())
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                .eq("pre_deleted", 1));
        if(Objects.nonNull(companyUser)){
            logger.info("查询到用户{}为企业预删除用户，换电请求更改为还电请求", user.getId());
            AppOrderVo  appOrderVo= orderBaseService.returnBatteryOnCabinet2 (device,user,dto.getOrderNo());
            return success(appOrderVo);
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
                        AppOrderVo  appOrderVo= orderBaseService.returnBatteryOnCabinet2 (device,user,dto.getOrderNo());
                        return success(appOrderVo);
                    }
                }else{
                    logger.info("用户没有延押记录,换电请求更改为还电请求,用户id={}", user.getId());
                    AppOrderVo  appOrderVo= orderBaseService.returnBatteryOnCabinet2 (device,user,dto.getOrderNo());
                    return success(appOrderVo);
                }

            }
        }

        AppOrderVo appOrderVo = orderBaseService.changeBatteryOnCabinet2 (device,user,dto.getOrderNo(), OrderBaseFromType.APPLET.getCode());
        return success(appOrderVo);
    }

    @ApiOperation(value = "2.0骑士换电-还-电池")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/returnBattery/cabinet2", method = RequestMethod.POST)
    public ResponseObject returnBatteryOnCabinet2(@RequestBody @Valid RequestObject<AppUsingOrderDto> requestObject) {
        AppUsingOrderDto dto=requestObject.getData();
        String cabinetSno =dto.getSno();
        Device device = deviceService.selectById(cabinetSno);
        User user = userService.getCurrentUser();
        AppOrderVo  appOrderVo= orderBaseService.returnBatteryOnCabinet2 (device,user,dto.getOrderNo());
        return success(appOrderVo);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "检查是否预删除企业员工", notes = "检查是否预删除企业员工", consumes = "application/json")
    @RequestMapping(value = "/checkPreDeleteUser", method = RequestMethod.POST)
    public ResponseObject checkPreDeleteUser(){
        return success(companyUserService.checkPreDeleteUser());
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
