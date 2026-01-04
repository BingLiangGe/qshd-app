package com.gizwits.lease.device.web;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.boliwei.BoliweiCabinetProtocol;
import com.gizwits.lease.boliwei.BoliweiCtrlService;
import com.gizwits.lease.boliwei.qshd.BoliweiCtrlBrAParam;
import com.gizwits.lease.boliwei.qshd.BoliweiCtrlResponseParam;
import com.gizwits.lease.boliwei.qshd.PINCabinetProtocol;
import com.gizwits.lease.cabinet.dto.CabinetGoOnlineSyncDto;
import com.gizwits.lease.cabinet.dto.CabinetPasswordSyncDto;
import com.gizwits.lease.cabinet.enums.CabinetAndrProtocolFrom;
import com.gizwits.lease.cabinet.enums.CabinetAndrProtocolType;
import com.gizwits.lease.cabinet.enums.FromCabinetEventRouter;
import com.gizwits.lease.cabinet.service.CabinetPasswordService;
import com.gizwits.lease.cabinet2.log.dto.Cabinet2LogEvent;
import com.gizwits.lease.cabinet2warning.dto.CabinetWarningDto;
import com.gizwits.lease.cabinet2warning.service.Cabinet2WarningService;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.config.NettyConfig;
import com.gizwits.lease.device.cabinet2.CabinetExistDto;
import com.gizwits.lease.device.cabinet2.OfflineQrCodeOrderListDto;
import com.gizwits.lease.device.cabinet2.ota.dto.OtaPackageDownLoadDto;
import com.gizwits.lease.device.cabinet2.ota.service.OtaPackageService;
import com.gizwits.lease.device.cabinet2.pin.dto.PinOrderResultDto;
import com.gizwits.lease.device.cabinet2.protocol.CabinetAndrProtocol;
import com.gizwits.lease.device.cabinet2.protocol.FromCabinetEvent;
import com.gizwits.lease.device.dto.DevicePinListDto;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.dto.DeviceBatteryDto;
import com.gizwits.lease.device.service.DeviceExtCabinetDoorService;
import com.gizwits.lease.device.service.DeviceExtCabinetPasswordService;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.dms.device.entity.DmsBattery;
import com.gizwits.lease.dms.service.IDmsBatteryService;
import com.gizwits.lease.enums.CommandLogType;
import com.gizwits.lease.enums.OrderAbnormalReason;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.service.IOrderBaseCommandLogService;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.order.service.OrderExtCabinetService;
import com.gizwits.lease.pinkey.service.CabinetPinKeyService;
import com.gizwits.lease.pinorder.entity.dto.*;
import com.gizwits.lease.pinorder.service.CabinetPinOrderService;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.util.AesEncodeUtil;
import com.gizwits.lease.util.BatteryLogUtil;
import com.gizwits.lease.util.BoliweiUtil;
import com.gizwits.lease.util.DateUtil;
import com.gizwits.lease.utils.aes.AesCBCEncryptUtils;
import com.google.gson.Gson;
import io.netty.util.ReferenceCountUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Hex;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.swagger2.annotations.EnableSwagger2;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.text.SimpleDateFormat;
import java.util.*;

@Slf4j
@RestController
@EnableSwagger2
@Api(description = "电池柜")
@RequestMapping("/app/device/cabinet")
public class DeviceCabinetController extends BaseController {

    @Autowired
    private DeviceService deviceService;
    @Autowired
    private CabinetPinKeyService cabinetPinKeyService;

    @Autowired
    private CabinetPinOrderService cabinetPinOrderService;

    @Autowired
    private BatteryLogUtil batteryLogUtil;

    @Autowired
    private BoliweiCtrlService boliweiCtrlService;
    @Autowired
    private OrderExtCabinetService orderExtCabinetService;
    @Autowired
    private RedisService redisService;
    @Autowired
    private DeviceExtCabinetPasswordService cabinetPasswordService;//TODO 柜子扩展，密码服务类

    @Autowired
    private DeviceExtCabinetDoorService deviceExtCabinetDoorService;
    @Autowired
    private IOrderBaseCommandLogService orderlogService;

    @Autowired
    OtaPackageService otaPackageService;

    @Autowired
    CabinetPasswordService newCabinetPasswordService;

    @Autowired
    Cabinet2WarningService cabinet2WarningService;

    @Autowired
    ApplicationEventPublisher applicationEventPublisher;

    @Autowired
    IDmsBatteryService dmsBatteryService;

    @Autowired
    OrderBaseService orderBaseService;

    Logger logger = LoggerFactory.getLogger(DeviceCabinetController.class);

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "APP测试临时使用", notes = "查询电池电量缓存信息", consumes = "application/json")
    @PostMapping("/getBattery")
    public ResponseObject getBattery(@RequestBody @Valid RequestObject<DevicePinListDto> requestObject) {
        Long beginTime = System.currentTimeMillis();
        /*Wrapper<DmsBattery> wrapper = new EntityWrapper<>();
        wrapper.orderBy("ctime desc");
        wrapper.last("limit 10");
        List<DmsBattery> list = dmsBatteryService.selectList(wrapper);
        for (DmsBattery battery : list) {
            log.info("11:{}",battery.getBarCode());
            batteryLogUtil.createDMSBatteryInfo(battery);
        }*/

        String productKey = "7245c275e5f445d8beb4d51175828561";
        JSONObject jsonObject = redisService.getDeviceCurrentStatus(productKey, requestObject.getData().getMac());
        if (jsonObject == null || jsonObject.toJSONString().equals("{}")) {
            log.info("======Device {} do not find in redis cache=====", requestObject.getData().getMac());
            LeaseException.throwSystemException(LeaseExceEnums.CONTACT_CUSTOMER_SERVICE2,"not find in redis cache:" + requestObject.getData().getMac());
        }
        try {
            String barCode = jsonObject.getString("sn");
            byte[] bytes = Hex.decodeHex(barCode.toCharArray());
            barCode = new String(bytes).trim();
            jsonObject.put("sn",barCode);
        } catch (Exception e) {
            log.error("电池预警：电池条码解析错误", e);
        }
        Long endTidme = System.currentTimeMillis();
//        String result = AesCBCEncryptUtils.encrypt(AesCBCEncryptUtils.KEY, AesCBCEncryptUtils.INITVECTOR,jsonObject.toJSONString());
        logger.info("getBattery获取电池耗时【{}】毫秒:", (endTidme - beginTime));
        return success(jsonObject);
    }


    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "柜子请求业务后台换电pin码集合", notes = "柜子请求业务后台换电pin码集合", consumes = "application/json")
    @PostMapping("/getPinList")
    public ResponseObject getPinList(@RequestBody @Valid RequestObject<DevicePinListDto> requestObject){
        Long beginTime = System.currentTimeMillis();
        HashSet<Integer> pinKeyHash = cabinetPinKeyService.getPinList(requestObject.getData());
        JSONArray json = new JSONArray();
        for(Integer pinkey : pinKeyHash){
            JSONObject jo = new JSONObject();
            jo.put("k", pinkey);
            json.add(jo);
        }
        String result = AesCBCEncryptUtils.encrypt(AesCBCEncryptUtils.KEY, AesCBCEncryptUtils.INITVECTOR,json.toString());
        Long endTidme = System.currentTimeMillis();
        logger.info("getPinList柜子获取pin码处理耗时【{}】毫秒:",(endTidme-beginTime));
        return success(result);
    }



    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "柜子同步服务器时间戳", notes = "柜子同步服务器时间戳", consumes = "application/json")
    @PostMapping("/getUtc")
    public ResponseObject<UtcDto> getUtc(@RequestBody @Valid RequestObject<String> requestObject){
        SimpleDateFormat simpleFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
        String cabinetMac = requestObject.getData();
        cabinetMac = cabinetMac.toLowerCase();
        logger.info("电柜:{}同步服务器utc 时间:{}",cabinetMac,simpleFormat.format(new Date()));

        if (Objects.isNull(cabinetMac)||"null".equals(cabinetMac)||"".equals(cabinetMac)){
//            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_CABINET_POST_PARAM_ERROR);

            UtcDto utcDto = new UtcDto();
            utcDto.setUtc(DateUtil.getSecondTimestampTwo(new Date()));
            String defaultSendTimeOutTimeStr = SysConfigUtils.get(CommonSystemConfig.class).getDefaultSendTimeOutTime();
            String getDefaultSyncUtcIntervalStr = SysConfigUtils.get(CommonSystemConfig.class).getDefaultSyncUtcInterval();
            utcDto.setDefaultSendTimeOut(Integer.valueOf(defaultSendTimeOutTimeStr));
            utcDto.setSyncUtcInterval(Integer.valueOf(getDefaultSyncUtcIntervalStr));

            return success(utcDto);

        }else{
            Device cabinetDevice= deviceService.getDeviceByMac(cabinetMac);
            if (Objects.isNull(cabinetDevice)){
                logger.error("getUtc--cabinet2 mac="+cabinetMac);
                LeaseException.throwSystemException(LeaseExceEnums.DEVICE_CABINET_NOT_FOUND);
            }

            int remainderPinkey = cabinetPinKeyService.getRemainderPinKey(cabinetMac);
            logger.info("电柜:{}同步服务器utc 时间:{},剩余pinkey:{}",cabinetMac,simpleFormat.format(new Date()),remainderPinkey);
            UtcDto utcDto = new UtcDto();
            utcDto.setRemainderPinKey(remainderPinkey);
            utcDto.setUtc(DateUtil.getSecondTimestampTwo(new Date()));
            String defaultSendTimeOutTimeStr = SysConfigUtils.get(CommonSystemConfig.class).getDefaultSendTimeOutTime();
            String getDefaultSyncUtcIntervalStr = SysConfigUtils.get(CommonSystemConfig.class).getDefaultSyncUtcInterval();
            utcDto.setDefaultSendTimeOut(Integer.valueOf(defaultSendTimeOutTimeStr));
            utcDto.setSyncUtcInterval(Integer.valueOf(getDefaultSyncUtcIntervalStr));
            return success(utcDto);
        }


    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "1.0柜子上报pin码离线换电结果", notes = "1.0柜子上报pin码离线换电结果", consumes = "application/json")
    @PostMapping("/PinOrderList")
    public ResponseObject reportPinOrderListResult(@RequestBody @Valid RequestObject<CabinetPinOrderListDto> requestObject) {
        logger.info("柜子上报pin码离线换电结果{}",new Gson ().toJson (requestObject.getData ()));
        Long beginTime = System.currentTimeMillis();
        cabinetPinOrderService.reportPinOrderListResult(requestObject.getData());
        Long endTidme = System.currentTimeMillis();
        logger.info("PinOrderList柜子上报离线pin 码结果处理耗时【{}】毫秒:",(endTidme-beginTime));
        return success();
    }


    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "Pin码换电，电池的sn码校验", notes = "Pin码换电，电池的sn码校验", consumes = "application/json")
    @PostMapping("/getUserBarSn")
    public ResponseObject<CheckPinOrderBarSnDto> getUserBarSn(@RequestBody @Valid RequestObject<DeviceBatteryDto> requestObject,
                                                              @RequestHeader("Content-Type") String headerContentType) {
        logger.info("requestHeader========>{}", headerContentType);
        Long beginTime = System.currentTimeMillis();
        DeviceBatteryDto deviceBatteryDto = requestObject.getData();
        CheckPinOrderBarSnDto deviceBatteryResDto = cabinetPinOrderService.getCabinetPinOrderByMacAndKey(deviceBatteryDto.getCabinetMac(),deviceBatteryDto.getPinKey());
        log.info("PIN码校验结果：{}", JSONObject.toJSONString(deviceBatteryResDto));
        Long endTidme = System.currentTimeMillis();
        logger.info("getUserBarSn柜子上报在线pin 码换校验处理耗时【{}】毫秒:",(endTidme-beginTime));
        return success(deviceBatteryResDto);
    }

//    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
//    @ApiOperation(value = "换电码还或借结果上报", notes = "换电码还或借结果上报", consumes = "application/json")
//    @PostMapping("/reportPinkeyResult")
//    public ResponseObject<PinKeyResultResponseDto> reportPinkeyExChangeResult(@RequestBody @Valid RequestObject<PinKeyResultDto> requestObject) {
//        PinKeyResultDto pinKeyResultDto =requestObject.getData();
//        if (Objects.isNull(pinKeyResultDto)){
//            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_CABINET_POST_PARAM_ERROR);
//        }
//        return  success(cabinetPinOrderService.reportPinkeyExChangeResult(pinKeyResultDto));
//    }


    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "PIN通用上报", notes = "PIN通用上报", consumes = "application/json")
    @PostMapping("/handle")
    public ResponseObject handle(@RequestBody @Valid RequestObject<PINCabinetProtocol> requestObject) {
        long beginTime = System.currentTimeMillis();
        PINCabinetProtocol raw = requestObject.getData();
        Device device = deviceService.getDeviceByMac(raw.getMac().toLowerCase());

        if (device == null) {
            log.warn("Device not exist: " + raw.getMac());
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }

        BoliweiCabinetProtocol resProtocol = new BoliweiCabinetProtocol();

        JSONObject protocolJson = JSONObject.parseObject(JSONObject.toJSONString(raw));
        BoliweiCabinetProtocol protocol = protocolJson.toJavaObject(BoliweiCabinetProtocol.class);
        log.info("转换结果：{}", JSONObject.toJSONString(protocol));

        if (BoliweiCabinetProtocol.OP_CTRL_RPN_A.equals(protocol.getOp())) {
            log.warn("【骑士换电】OP_CTRL_RPN_A 柜子上报借或还结果"+protocol.toString());
            resProtocol = handleCtrlResponseA(device,protocol);
        }

        log.info("回应内容：{}", JSONObject.toJSONString(resProtocol));
        Long endTidme = System.currentTimeMillis();
        logger.info("handle柜子上报在线pin 码换电结果处理耗时【{}】毫秒:",(endTidme-beginTime));
        return success(resProtocol);
    }

    public BoliweiCabinetProtocol handleCtrlResponseA(Device cabinetDevice, BoliweiCabinetProtocol boliweiCabinetProtocol) {

        log.info("【PIN码换电】==mac->{} =在线换电pin 码柜子上报开始{}", cabinetDevice.getMac(), JSONObject.toJSONString(boliweiCabinetProtocol));
        BoliweiCtrlResponseParam param = JSONObject.parseObject(boliweiCabinetProtocol.getParam().toString(), BoliweiCtrlResponseParam.class);

        BoliweiCabinetProtocol resProtocol = new BoliweiCabinetProtocol();
        resProtocol.setPinkey(boliweiCabinetProtocol.getPinkey());
        String orderTypeName = null;
        String supplement = null;
        String message = null;
        String ctrlNumber = BoliweiUtil.generatorCtrlNumber(boliweiCabinetProtocol.getCtrl_number());
        log.info("订单号：" + ctrlNumber);
        if (Objects.isNull(param)) {
            log.error("【PIN码换电】=Param{}为空", JSONObject.toJSONString(param));
            return resProtocol;
        }


        OrderBase orderBase = new OrderBase();
        OrderBase borrowOrderBase = null;
        String borrowOrderNO = null;//默认借出订单号为空，在同步pinOrder时候，换-还成功，才更新pinOrder里的Order_no
        if (Objects.nonNull(param.getResult())) {
            log.info("【PIN码换电结果】柜子{}上报pinkey{} 的订单:{} 内容:{}", cabinetDevice.getMac(), boliweiCabinetProtocol.getPinkey(), boliweiCabinetProtocol.getCtrl_number(), JSONObject.toJSONString(param));
            switch (param.getResult()) {
                case BoliweiCtrlResponseParam.RESULT_BORROW_OK:
                    supplement = "PIN码" + CommandLogType.get(param.getResult()).getDesc() + ",站点名称[" + cabinetDevice.getName() + "]" + " pinkey:" + boliweiCabinetProtocol.getPinkey() + "电量：" + param.getBatSoc() + "%,errs:" + JSONObject.toJSONString(param.getErrs());
                    orderlogService.savaCommandLog(ctrlNumber, "PIN码" + CommandLogType.get(param.getResult()).getDesc(), cabinetDevice.getMac(), param.getIndex(),
                            param.getSn(), Integer.valueOf(CommandLogType.PIN_BORROW.getType()), false, param.getType(), supplement, JSONObject.toJSONString(boliweiCabinetProtocol),param.getCursn(), CabinetAndrProtocolFrom.CABINET.getType());

                    orderBaseService.borrowOrderSuccess(cabinetDevice, param, ctrlNumber);
                    break;
                case BoliweiCtrlResponseParam.RESULT_BORROW_FAILURE:
                    supplement = "PIN码" + CommandLogType.get(param.getResult()).getDesc() + ",站点名称[" + cabinetDevice.getName() + "]" + " pinkey:" + boliweiCabinetProtocol.getPinkey() + ",errs:" + JSONObject.toJSONString(param.getErrs());
                    orderlogService.savaCommandLog(ctrlNumber, "PIN码" + CommandLogType.get(param.getResult()).getDesc(), cabinetDevice.getMac(), param.getIndex(),
                            param.getSn(), Integer.valueOf(CommandLogType.PIN_BORROW.getType()), false, param.getType(), supplement, JSONObject.toJSONString(boliweiCabinetProtocol),param.getCursn(), CabinetAndrProtocolFrom.CABINET.getType());


                    boliweiCtrlService.borrowOrderFailure(cabinetDevice, param, ctrlNumber);
                    break;
                case BoliweiCtrlResponseParam.RESULT_REMAND_OK:
                    supplement = "PIN码" + CommandLogType.get(param.getResult()).getDesc() + ",站点名称[" + cabinetDevice.getName() + "]" + " pinkey:" + boliweiCabinetProtocol.getPinkey() + ",errs:" + JSONObject.toJSONString(param.getErrs());
                    orderlogService.savaCommandLog(ctrlNumber, "PIN码" + CommandLogType.get(param.getResult()).getDesc(), cabinetDevice.getMac(), param.getIndex(),
                            param.getSn(), Integer.valueOf(CommandLogType.PIN_REMAND.getType()), false, param.getType(), supplement, JSONObject.toJSONString(boliweiCabinetProtocol),param.getCursn(), CabinetAndrProtocolFrom.CABINET.getType());

                    orderBaseService.remandOrderSuccessPIN(cabinetDevice, param, ctrlNumber, false);
                    break;
                case BoliweiCtrlResponseParam.RESULT_REMAND_EX_OK:
                    supplement = "PIN码" + CommandLogType.get(param.getResult()).getDesc() + ",站点名称[" + cabinetDevice.getName() + "]" + " pinkey:" + boliweiCabinetProtocol.getPinkey() + ",errs:" + JSONObject.toJSONString(param.getErrs());
                    orderlogService.savaCommandLog(ctrlNumber, "PIN码" + CommandLogType.get(param.getResult()).getDesc(), cabinetDevice.getMac(), param.getIndex(),
                            param.getSn(), Integer.valueOf(CommandLogType.PIN_REMAND.getType()), false, param.getType(), supplement, JSONObject.toJSONString(boliweiCabinetProtocol),param.getCursn(), CabinetAndrProtocolFrom.CABINET.getType());

                    borrowOrderBase = orderBaseService.remandOrderSuccessPIN(cabinetDevice, param, ctrlNumber, true);
                    borrowOrderNO = Objects.nonNull(borrowOrderBase) ? borrowOrderBase.getOrderNo():null;//创建了借订单，更新pinOrder里的order_No
                    if(Objects.nonNull(borrowOrderBase)){
                        orderBase.setOrderNo(borrowOrderBase.getOrderNo());
                    }
                    break;
                case BoliweiCtrlResponseParam.RESULT_REMAND_FAILURE:
                    supplement = "PIN码" + CommandLogType.get(param.getResult()).getDesc() + ",站点名称[" + cabinetDevice.getName() + "]" + " pinkey:" +
                            boliweiCabinetProtocol.getPinkey() + " ,插入电池条码：" + param.getCursn() + ",errs:" + JSONObject.toJSONString(param.getErrs());
                case BoliweiCtrlResponseParam.RESULT_REMAND_EX_FAILURE:
                    if (Objects.isNull(supplement)) {
                        supplement = "PIN码" + CommandLogType.get(param.getResult()).getDesc() + ",站点名称[" + cabinetDevice.getName() + "]" + " pinkey:" +
                                boliweiCabinetProtocol.getPinkey() + " ,插入电池条码：" + param.getCursn() + ",errs:" + JSONObject.toJSONString(param.getErrs());
                    }
                    orderlogService.savaCommandLog(ctrlNumber, "PIN码" + CommandLogType.get(param.getResult()).getDesc(), cabinetDevice.getMac(), param.getIndex(),
                            param.getSn(), Integer.valueOf(CommandLogType.PIN_REMAND.getType()), false, param.getType(), supplement, JSONObject.toJSONString(boliweiCabinetProtocol),param.getCursn(), CabinetAndrProtocolFrom.CABINET.getType());


                    boliweiCtrlService.remandOrderFailure(cabinetDevice, param, ctrlNumber);
                    break;
                case BoliweiCtrlResponseParam.RESULT_REMAND_EX_UNCKECK_OK:
                    supplement = "PIN码" + CommandLogType.get(param.getResult()).getDesc() + ",站点名称[" + cabinetDevice.getName() + "]" + " pinkey:" +
                            boliweiCabinetProtocol.getPinkey() + " ,插入电池条码：" + param.getCursn() + ",errs:" + JSONObject.toJSONString(param.getErrs());
                    orderlogService.savaCommandLog(ctrlNumber, "PIN码" + CommandLogType.get(param.getResult()).getDesc(), cabinetDevice.getMac(), param.getIndex(),
                            param.getSn(), Integer.valueOf(CommandLogType.PIN_REMAND.getType()), false, param.getType(), supplement, JSONObject.toJSONString(boliweiCabinetProtocol),param.getCursn(), CabinetAndrProtocolFrom.CABINET.getType());


                    borrowOrderBase = orderBaseService.remandForUncheckBarSnOrderSuccessPIN(cabinetDevice, param, ctrlNumber);
                    borrowOrderNO = Objects.nonNull(borrowOrderBase) ? borrowOrderBase.getOrderNo():null;//创建了借订单，更新pinOrder里的order_No
                    if(Objects.nonNull(borrowOrderBase)){
                        orderBase.setOrderNo(borrowOrderBase.getOrderNo());
                    }
                    break;

                case BoliweiCtrlResponseParam.RESULT_REMAND_EX_UNCKECK_FAILURE:
                    supplement = "PIN码" + CommandLogType.get(param.getResult()).getDesc() + ",站点名称[" + cabinetDevice.getName() + "]" + " pinkey:" +
                            boliweiCabinetProtocol.getPinkey() + " ,插入电池条码：" + param.getCursn() + ",errs:" + JSONObject.toJSONString(param.getErrs());
                    orderlogService.savaCommandLog(ctrlNumber, "PIN码" + CommandLogType.get(param.getResult()).getDesc(), cabinetDevice.getMac(), param.getIndex(),
                            param.getSn(), Integer.valueOf(CommandLogType.PIN_REMAND.getType()), false, param.getType(), supplement, JSONObject.toJSONString(boliweiCabinetProtocol),param.getCursn(), CabinetAndrProtocolFrom.CABINET.getType());

                    boliweiCtrlService.remandUncheckOrderFailurePIN(cabinetDevice, param, ctrlNumber);
                    break;
            }
        }

        cabinetPinOrderService.UpdatePinOrderOnlineResult(cabinetDevice, resProtocol.getPinkey(), param, ctrlNumber, borrowOrderNO);//更新pin码在线结果

        BoliweiCabinetProtocol pinCabinetProtocol = new BoliweiCabinetProtocol(BoliweiCabinetProtocol.OP_CTRL_RPN_R);
        if (Objects.isNull(orderBase.getOrderNo())) {
            log.info("当前指令：" + pinCabinetProtocol.getOp());
            pinCabinetProtocol.setCtrl_number(boliweiCabinetProtocol.getCtrl_number());
        }else{
            pinCabinetProtocol = new BoliweiCabinetProtocol(BoliweiCabinetProtocol.OP_CTRL_BR_A);
            log.info("当前指令：" + pinCabinetProtocol.getOp());
            pinCabinetProtocol.setCtrl_number(orderBase.getOrderNo());
            BoliweiCtrlBrAParam brAParam = new BoliweiCtrlBrAParam(BoliweiCtrlBrAParam.CTRL_TYPE_BORROW);
            brAParam.setUtc(System.currentTimeMillis());
            pinCabinetProtocol.setParam(brAParam);
        }
        log.info("【PIN换电】准备下发指令：{}", JSONObject.toJSONString(pinCabinetProtocol));
        return pinCabinetProtocol;
    }


    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "2.0 柜子固件升级", notes = "2.0 的柜子下载apk 升级包 data 里面传参需要请求的版本号", consumes = "application/json" ,produces = "application/octet-stream")
    @RequestMapping(value = "/ota/download" ,method = RequestMethod.POST)
    public void otaPackageDownLoad(@RequestBody @Valid RequestObject<OtaPackageDownLoadDto> requestObject, HttpServletResponse response, @RequestHeader(required = false) String range) {
        OtaPackageDownLoadDto otaPackageDto = requestObject.getData ();
        logger.error ("请求下载升级包:{}",new Gson ().toJson (otaPackageDto));
        otaPackageService.downLoadOtaPackage (otaPackageDto,response,range);

    }


    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "2.0柜子在线离线PIN换电结果上报", notes = "2.0柜子PIN换电结果上报，orderInOrOutType：0 代表借订单 1代表归还订单 OrderInOrOutType.java", consumes = "application/json")
    @PostMapping("/syncPinCodeOrder")
    public ResponseObject syncPinCodeOrder(@RequestBody @Valid RequestObject<PinOrderResultDto> requestObject) {
        return  success (orderBaseService.pinCodeOrderSyncToCabinet2 (requestObject.getData ()));
    }


    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "2.0柜子离线二维码换电结果上报", notes = "2.0柜子离线二维码换电结果上报", consumes = "application/json")
    @PostMapping("/syncOffLineQrCodeOrder")
    public ResponseObject syncOfflineQrCodeOrder(@RequestBody @Valid RequestObject<OfflineQrCodeOrderListDto> requestObject) {
        return  success (orderBaseService.syncOfflineQrCodeOrderForCabinet2 (requestObject.getData ()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "柜子下载登陆密码", notes = "柜子下载登陆密码", consumes = "application/json")
    @PostMapping("/syncCabinetPassword")
    public ResponseObject syncCabinetPassword(@RequestBody @Valid RequestObject<CabinetPasswordSyncDto> requestObject) {
        Long beginTime = System.currentTimeMillis();
        HashSet<String> passwordHash = newCabinetPasswordService.getCabinetPasswordList (requestObject.getData());
        JSONArray json = new JSONArray();
        for(String password : passwordHash){
            JSONObject jo = new JSONObject();
            jo.put("p", password);
            json.add(jo);
        }
        String result = AesCBCEncryptUtils.encrypt(AesCBCEncryptUtils.KEY, AesCBCEncryptUtils.INITVECTOR,json.toString());
        Long endTidme = System.currentTimeMillis();
        logger.info("syncCabinetPassword柜子获取登陆密码列表处理耗时【{}】毫秒:",(endTidme-beginTime));
        return  success (result);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "柜子主动上线", notes = "柜子主动上线", consumes = "application/json")
    @PostMapping("/syncCabinetGoOnline")
    public ResponseObject syncCabinetGoOnline(@RequestBody @Valid RequestObject<CabinetGoOnlineSyncDto> requestObject) {
        Long beginTime = System.currentTimeMillis();
        String firstPassword = newCabinetPasswordService.firstCabinetGoOnline (requestObject.getData());

        Long endTidme = System.currentTimeMillis();
        logger.info("柜子主动上线处理耗时【{}】毫秒:",(endTidme-beginTime));
        return success (firstPassword);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "柜子netty上行信息http上报", notes = "柜子netty上行信息http上报", consumes = "application/json")
    @PostMapping("/cabinetMsgReport")
    public ResponseObject cabinetWarningReport(@RequestBody @Valid RequestObject<String> requestObject) {
        Long beginTime = System.currentTimeMillis();
        String data =requestObject.getData ();
        data = NettyConfig.isOpenCabinet2Encrype () ? AesCBCEncryptUtils.decrypt (AesCBCEncryptUtils.KEY, AesCBCEncryptUtils.INITVECTOR,data) : data;
        applicationEventPublisher.publishEvent (new Cabinet2LogEvent (data));
        String result="";
        try {

            CabinetAndrProtocol cabinetAndrProtocol =JSONObject.toJavaObject (JSONObject.parseObject (data),CabinetAndrProtocol.class);
            if (Objects.nonNull ( cabinetAndrProtocol)){


                if (CabinetAndrProtocolType.CABINET_EXIST_BACKEND.getType ().equals (cabinetAndrProtocol.getType ())){
                    CabinetExistDto cabinetExistDto = new CabinetExistDto ();
                    Device cabinetDevice =deviceService.getDeviceByMac (cabinetAndrProtocol.getMac ());
                    if (Objects.isNull (cabinetDevice)){
                        cabinetExistDto.setExist_backend (false);
                        cabinetExistDto.setShow_in_client (false);
                    }else{
                        cabinetExistDto.setExist_backend (true);
                        cabinetExistDto.setShow_in_client (cabinetDevice.getShowInClient ());
                    }


                    cabinetAndrProtocol.setData (cabinetExistDto);
                    cabinetAndrProtocol.setTs (System.currentTimeMillis ());
                    cabinetAndrProtocol.setFrom (CabinetAndrProtocolFrom.SERVER.getType ());
                    result = new Gson ().toJson (cabinetAndrProtocol);
                }


                String cabinetMac = cabinetAndrProtocol.getMac();
                redisService.cacheCabinet2HostAddress (cabinetMac,NettyConfig.nettyTomcatHostAddress);
                FromCabinetEvent fromCabinetEvent= new FromCabinetEvent(this);
                fromCabinetEvent.setCabinetAndrProtocol (cabinetAndrProtocol);
                fromCabinetEvent.setRouter (FromCabinetEventRouter.HTTP_APP.getType ());
                applicationEventPublisher.publishEvent(fromCabinetEvent);
            }
        } catch (com.alibaba.fastjson.JSONException exception){
            logger.error ("SONException="+data);
            exception.printStackTrace ();
        } catch(Exception cxception){
            logger.error ("Exception={}=",data);
            cxception.printStackTrace ();
        } finally{
            ReferenceCountUtil.release(data);
        }

        Long endTidme = System.currentTimeMillis();
        logger.info("柜子预警信息上报处理耗时【{}】毫秒:",(endTidme-beginTime));
        return  success (result);
    }


}
