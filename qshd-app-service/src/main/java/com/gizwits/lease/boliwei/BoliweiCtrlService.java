package com.gizwits.lease.boliwei;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.boliwei.dto.BoliweiCtrlStateDto;
import com.gizwits.lease.boliwei.qshd.BoliweiCtrlBrAParam;
import com.gizwits.lease.boliwei.qshd.BoliweiCtrlBrRParam;
import com.gizwits.lease.boliwei.qshd.BoliweiCtrlResponseParam;
import com.gizwits.lease.cabinet.enums.CabinetAndrProtocolFrom;
import com.gizwits.lease.cabinet.enums.CabinetAndrProtocolType;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.OrderDataFlowRoute;
import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.constant.UserStatus;
import com.gizwits.lease.device.battery.dto.BatteryUpdateDto;
import com.gizwits.lease.device.battery.dto.CabinetReportBatDto;
import com.gizwits.lease.device.cabinet2.CabinetDoorConfig;
import com.gizwits.lease.device.cabinet2.CabinetInfoConfig;
import com.gizwits.lease.device.cabinet2.OperationAssistantOpenDoorDto;
import com.gizwits.lease.device.cabinet2.OrderCtrlData;
import com.gizwits.lease.device.cabinet2.ota.dto.OtaPackageUpgradeNoticeDto;
import com.gizwits.lease.device.cabinet2.ota.dto.RemoteControllerAndrCabinetDto;
import com.gizwits.lease.device.cabinet2.protocol.CabinetAndrProtocol;
import com.gizwits.lease.device.cabinet2.protocol.MeiTuanChangeEvent;
import com.gizwits.lease.device.cabinet2.protocol.MeiTuanExchangeDto;
import com.gizwits.lease.device.dao.DeviceExtBatteryDao;
import com.gizwits.lease.device.dto.*;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.dto.DeviceExtBatteryDto;
import com.gizwits.lease.device.service.DeviceExtBatteryService;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.dms.device.entity.DmsBatteryLifeRecord;
import com.gizwits.lease.dms.service.IDmsBatteryLifeRecordService;
import com.gizwits.lease.dms.service.IDmsBatteryService;
import com.gizwits.lease.enums.BoliweiCtrlStateType;
import com.gizwits.lease.enums.CommandLogType;
import com.gizwits.lease.enums.OrderAbnormalReason;
import com.gizwits.lease.enums.StrategyKey;
import com.gizwits.lease.event.RemoteControlEvent;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.integral.StrategyService;
import com.gizwits.lease.integral.entity.Strategy;
import com.gizwits.lease.order.dto.PayOrderDto;
import com.gizwits.lease.order.dto.SendCommadDto;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.entity.OrderExtCabinet;
import com.gizwits.lease.order.service.IOrderBaseCommandLogService;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.order.service.OrderDataFlowService;
import com.gizwits.lease.order.service.OrderExtCabinetService;
import com.gizwits.lease.order.vo.AppOrderVo;
import com.gizwits.lease.pinkey.service.CabinetPinKeyService;
import com.gizwits.lease.pinorder.service.CabinetPinOrderService;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.util.*;
import com.gizwits.lease.utils.aes.AesCBCEncryptUtils;
import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.ApplicationEventPublisherAware;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;

@Service
@Slf4j
public class BoliweiCtrlService implements ApplicationEventPublisherAware {

    private ApplicationEventPublisher applicationEventPublisher;

    @Autowired
    private RedisService redisService;
    @Autowired
    private OrderDataFlowService orderDataFlowService;
    @Autowired
    private OrderBaseService orderBaseService;
    @Autowired
    private UserService userService;
    @Autowired
    private DeviceService deviceService;
    @Autowired
    private OrderExtCabinetService orderExtCabinetService;
    @Autowired
    private DeviceExtBatteryDao deviceExtBatteryDao;
    @Autowired
    private DeviceExtBatteryService deviceExtBatteryService;
    @Autowired
    RestTemplate restTemplate;

    @Autowired
    IDmsBatteryService batteryService;
    @Autowired
    private IOrderBaseCommandLogService orderlogService;

    @Autowired
    CabinetPinOrderService cabinetPinOrderService;

    @Autowired
    CabinetPinKeyService cabinetPinKeyService;

    @Autowired
    IDmsBatteryLifeRecordService dmsBatteryLifeRecordService;

    @Autowired
    private StrategyService strategyService;

    @Autowired
    private CabinetControlLogUtil cabinetControlLogUtil;



    Logger logger = LoggerFactory.getLogger(BoliweiCtrlService.class);

    public void sendBySnoti(Device device, BoliweiCabinetProtocol protocol) {
        String data = JSONObject.toJSONString(protocol);
        log.info("【博力威】准备给设备{}发送{}", device.getMac(), data);
        RemoteControlEvent event = new RemoteControlEvent(this);
        event.setDevice(device);
        event.setRaw(data);
        applicationEventPublisher.publishEvent(event);
    }

    public void sendByEAPI(Device device, OrderBase orderBase, BoliweiCtrlAParam ctrlAParam) {
        BoliweiCabinetProtocol protocol = new BoliweiCabinetProtocol(BoliweiCabinetProtocol.OP_CTRL_A);
        protocol.setCtrl_number(BoliweiUtil.generatorCtrlNumber(orderBase.getOrderNo()));
        protocol.setParam(ctrlAParam);
        send(device, orderBase, protocol, false, System.currentTimeMillis(), 0);
    }

    private void send(Device device, OrderBase orderBase, BoliweiCabinetProtocol protocol, boolean bySnoti, long firstSendTime, int currentTryTimes) {
        String data = JSONObject.toJSONString(protocol);
        log.info("【博力威】准备给设备{}发送{}，当前重试次数{}", device.getMac(), data, currentTryTimes);
        if (orderBase != null) orderDataFlowService.saveSendCmdData(orderBase, data);
        if (bySnoti) {
            RemoteControlEvent event = new RemoteControlEvent(this);
            event.setDevice(device);
            event.setRaw(data);
            applicationEventPublisher.publishEvent(event);
        } else {
            SendCommadDto sendCommadDto = new SendCommadDto();
            sendCommadDto.setCabintMac(device.getMac());
            sendCommadDto.setOrderBase(orderBase);
            sendCommadDto.setOrderType("");
            if (!DeviceControlAPI.remoteControlRaw(SpecialProduct.BOLIWEI_CABINET_PK, device.getGizDid(), data, sendCommadDto)) {
                log.info("【博力威】给设备{}发送{}，云端返回失败！！！", device.getMac(), data);
                if (orderBase != null) orderDataFlowService.saveOtherData(orderBase, "Send by EAPI fail!");
                LeaseException.throwSystemException(LeaseExceEnums.SEND_CMD_FAIL);
            }
        }

        CommonSystemConfig commonSystemConfig = SysConfigUtils.get(CommonSystemConfig.class);
        int maxTryTimes = commonSystemConfig.getControlTryTimes();
        int controlTimeOut = commonSystemConfig.getControlTimeOut();
        for (int i = 0; i < controlTimeOut; i++) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            JSONObject ctrlReply = redisService.getBoliweiCabinetCtrlReply(device.getMac());
            if (ctrlReply == null) {
                log.info("【博力威】设备{}从未上报", device.getMac());
                continue;
            }
            Date status_time = ctrlReply.getDate("status_time");
            String replyJsonStr = ctrlReply.toJSONString();
            if (status_time == null || status_time.getTime() < firstSendTime) {
                log.info("【博力威】设备{}暂未上报，最后一次上报内容：{}", device.getMac(), replyJsonStr);
                continue;
            }
            BoliweiCabinetProtocol replyProtocol = ctrlReply.toJavaObject(BoliweiCabinetProtocol.class);
            if (!replyProtocol.getCtrl_number().equals(protocol.getCtrl_number())) {
                log.info("【博力威】设备{}回复的ctrl_number不对，发送的ctrl_number：{}，收到的内容：{}",
                        device.getMac(), protocol.getCtrl_number(), replyJsonStr);
                continue;
            }
            log.info("【博力威】收到设备{}的回复：{}，控制成功！！！", device.getMac(), replyJsonStr);
            if (orderBase != null) orderDataFlowService.saveOtherData(orderBase, replyJsonStr);
            return;
        }

        if (currentTryTimes >= maxTryTimes) {
            log.info("【博力威】给设备{}发送{}超过重发次数{}！！！", device.getMac(), data, maxTryTimes);
            if (orderBase != null) orderDataFlowService.saveOtherData(orderBase, "CMD timeout!!!");
            LeaseException.throwSystemException(LeaseExceEnums.SEND_CMD_TIMEOUT);
        }

        send(device, orderBase, protocol, bySnoti, firstSendTime, ++currentTryTimes);
    }


    public AppOrderVo readyToBorrowNextBattery(Device device, OrderBase preOrder) {
        PayOrderDto payOrderDto = new PayOrderDto();
        payOrderDto.setSno(device.getSno());
        AppOrderVo newOrder = orderBaseService.createOrderForBoliwei(payOrderDto);
        log.info("根据原订单{}创建新的换电订单{}", preOrder.getOrderNo(), newOrder.getOrderNo());
        OrderBase forUpdate = new OrderBase();
        forUpdate.setOrderNo(newOrder.getOrderNo());
        // 利用续费订单字段记录换电池时新旧订单对应的关系
        forUpdate.setRenewOrderNo(preOrder.getOrderNo());
        Integer id = device.getAgentId();
        if (Objects.nonNull(id)) {
            forUpdate.setAgentId(id);
        }
        orderBaseService.updateById(forUpdate);
        return newOrder;
    }

    public BoliweiCtrlStateDto ctrlState(String orderNo) {
        BoliweiCtrlStateDto dto = new BoliweiCtrlStateDto();
        JSONObject ctrlState = redisService.getBoliweiCabinetCtrlState(orderNo);
        User currentUser = userService.getCurrentUser();
        if (Objects.nonNull(ctrlState)) {
            logger.info("用户:{}轮询操作{}流程状态:{}", currentUser.getNickname(),orderNo, ctrlState.toJSONString());
        } else {
            logger.info("用户:{}轮询操作{}流程状态ctrlState为null:{} 等待设备响应", currentUser.getNickname(),orderNo, ctrlState);
        }

        if (ctrlState == null) {
            dto.setState(-1);
            dto.setMsg("等待设备响应");
            dto.setNext(true);
            return dto;
        }
        return ctrlState.toJavaObject(BoliweiCtrlStateDto.class);
    }

    private void updateOrderBorrowInfo(Device device, OrderBase orderBase, BoliweiCabinetProtocol protocol) {
        String sn;
        if (protocol.getParam() instanceof BoliweiCtrlRParam) {
            BoliweiCtrlRParam param = (BoliweiCtrlRParam) protocol.getParam();
            sn = param.getSn();
        } else if (protocol.getParam() instanceof BoliweiCtrlStateRParam) {
            BoliweiCtrlStateRParam param = (BoliweiCtrlStateRParam) protocol.getParam();
            sn = param.getSn();
        } else {
            return;
        }
        if (BoliweiUtil.isBlankOrNull(sn)) {
            log.error("电池条码有误：{}", sn);
            return;
        }
        List<DeviceExtBatteryDto> batteryList = deviceExtBatteryDao.getByBarCode(sn);
        if (batteryList.size() > 1) {
            log.error("电池{}在数据库中的数量为{}，无法确定唯一", sn, batteryList.size());
            return;
        }
        String sno;
        if (batteryList.size() == 1) {
            sno = batteryList.get(0).getSno();
        } else {
            sno = deviceExtBatteryService.saveBarCode(sn).getSno();
        }

        log.warn("更新订单{}的租借信息，柜子：{}，电池：{}", orderBase.getOrderNo(), device.getMac(), sn);
        OrderExtCabinet orderExtCabinet = new OrderExtCabinet();
        orderExtCabinet.setOrderNo(orderBase.getOrderNo());
        orderExtCabinet.setBatterySno(sno);
        orderExtCabinet.setBatteryBarCode(sn);
        orderExtCabinet.setRentalTime(new Date());
        orderExtCabinet.setRentalCabinetSno(device.getSno());
        orderExtCabinetService.insert(orderExtCabinet);
    }

    private void updateOrderRemandInfo(Device device, OrderBase orderBase) {
        log.warn("更新订单{}的归还信息，柜子：{}", orderBase.getOrderNo(), device.getMac());
        OrderExtCabinet returnCabinet = new OrderExtCabinet();
        returnCabinet.setOrderNo(orderBase.getOrderNo());
        returnCabinet.setReturnCabinetSno(device.getSno());
        returnCabinet.setReturnTime(new Date());
        orderExtCabinetService.updateById(returnCabinet);
    }

    @Async
    //TODO 借成功后调用，记录借的信息，将订单状态变为使用中
    public void usingOrder(Device device, BoliweiCabinetProtocol protocol) {

        redisService.lock(BoliweiCabinetProtocol.class, protocol.getCtrl_number(), () -> {
            OrderBase orderBase = getOrderFromCtrlNumber(protocol.getCtrl_number());
            if (orderBase.getOrderStatus().equals(OrderStatus.USING.getCode()) || orderBase.getOrderStatus().equals(OrderStatus.ABNORMAL.getCode())) {
                log.warn("借电池订单状态{},返回为null", orderBase.getOrderStatus());
                return null;
            }
            //更新租借信息
            updateOrderBorrowInfo(device, orderBase, protocol);
            //保存订单流转状态记录
            orderDataFlowService.saveUsingData(orderBase, JSONObject.toJSONString(protocol));
            //订单变更为使用中
            orderBaseService.updateOrderStatusAndHandle(orderBase, OrderStatus.USING.getCode());
            //缓存指令
            cacheCtrlState(protocol);
            return null;
        });
    }

    @Async
    //TODO 还成功后调用，记录还的信息，将订单状态变为已完成
    public void finishOrder(Device device, BoliweiCabinetProtocol protocol) {
        redisService.lock(BoliweiCabinetProtocol.class, protocol.getCtrl_number(), () -> {
            OrderBase orderBase = getOrderFromCtrlNumber(protocol.getCtrl_number());
            if (orderBase.getOrderStatus().equals(OrderStatus.FINISH.getCode())) return null;
            updateOrderRemandInfo(device, orderBase);
            orderDataFlowService.saveFinishData(orderBase, JSONObject.toJSONString(protocol));
            orderBaseService.updateOrderStatusAndHandle(orderBase, OrderStatus.FINISH.getCode());
            cacheCtrlState(protocol);
            return null;
        });
    }

    @Async
    //TODO 换成功后调用，记录旧订单还的信息，将旧订单状态变为已完成，，记录新订单借的信息，将新订单状态变为使用中
    public void exchangeOrder(Device device, BoliweiCabinetProtocol protocol) {
        redisService.lock(BoliweiCabinetProtocol.class, protocol.getCtrl_number(), () -> {
            // 结束旧订单
            OrderBase preOrder = getOrderFromCtrlNumber(protocol.getCtrl_number());
            if (preOrder.getOrderStatus().equals(OrderStatus.FINISH.getCode())) {
                log.warn("换成功后调用订单状态{},返回为null", preOrder.getOrderStatus());
                return null;
            }
            updateOrderRemandInfo(device, preOrder);
            orderDataFlowService.saveFinishData(preOrder, JSONObject.toJSONString(protocol));
            orderBaseService.updateOrderStatusAndHandle(preOrder, OrderStatus.FINISH.getCode());

            // 开始新订单
            //            OrderBase nextOrder = orderBaseService.selectOne(new EntityWrapper<OrderBase>()
            //                    .eq("renew_order_no", preOrder.getOrderNo())
            //                    .eq("amount", 0d).orderBy("ctime", false).last("limit 1"));
            //修改旧流程，当未找到订单时，创建一个换成功订单使流程进行闭合 2018-12-15 01:16:31  fzr
            User user = userService.getUserByUserId(preOrder.getUserId());
            OrderBase nextOrder = orderBaseService.getNextBorrowCreateOrder(preOrder.getOrderNo(), user);
            if (nextOrder == null) {
                nextOrder = orderBaseService.createOrderBase(device, user);
            }

            if (nextOrder != null) {
                log.info("【博力威】1.换电池成功，上一张订单{},下一张订单{}", preOrder.getOrderNo(), nextOrder.getOrderNo());
                orderBaseService.updateOrderStatusAndHandle(nextOrder, OrderStatus.PAYING.getCode());
                log.info("【博力威】2.更新订单状态成功，上一张订单状态{},下一张订单状态{}", nextOrder.getOrderStatus(), OrderStatus.PAYING.getCode());
                nextOrder.setPayTime(new Date());
                log.info("【博力威】3.设置支付时间");
                orderBaseService.updateOrderStatusAndHandle(nextOrder, OrderStatus.PAYED.getCode());
                log.info("【博力威】4.更新订单状态成功，上一张订单状态{},下一张订单状态{}", nextOrder.getOrderStatus(), OrderStatus.PAYED.getCode());
                updateOrderBorrowInfo(device, nextOrder, protocol);
                log.info("【博力威】5.更新订单租借信息成功，上一张订单状态{},下一张订单状态{}", nextOrder.getOrderStatus(), OrderStatus.PAYED.getCode());
                orderDataFlowService.saveUsingData(preOrder, JSONObject.toJSONString(protocol));
                log.info("【博力威】6.保存订单指令跟踪，{}", JSONObject.toJSONString(protocol));
                orderBaseService.updateOrderStatusAndHandle(nextOrder, OrderStatus.USING.getCode());
                log.info("【博力威】7.最后更新订单为使用中成功，上一张订单状态{},下一张订单状态{}", nextOrder.getOrderStatus(), OrderStatus.USING.getCode());
            } else {
                log.warn("旧流程：没有下一个订单，上一个订单 {}", preOrder.getOrderNo());
            }
            cacheCtrlState(protocol);
            return null;
        });
    }

    @Async
    //TODO 借电池，因为设备的原因失败，将订单变为异常，并退款
    public void abnormalOrderCauseDevice(BoliweiCabinetProtocol protocol, String reason) {
        redisService.lock(BoliweiCabinetProtocol.class, protocol.getCtrl_number(), () -> {
            OrderBase orderBase = getOrderFromCtrlNumber(protocol.getCtrl_number());
            log.warn("借电池失败，订单变为异常并退款");
            if (orderBase.getOrderStatus().equals(OrderStatus.ABNORMAL.getCode())) return null;
            //保存设备到业务云上报信息
            orderDataFlowService.saveAbnormalData(orderBase, OrderDataFlowRoute.DEVICE_TO_SERVER, JSONObject.toJSONString(protocol), reason);
            //云端下发指令失败
            orderBaseService.handleAbnormalOrder(orderBase, OrderAbnormalReason.SEND_COMMAND_FAIL);
            //refundApplyService.refund(orderBase);
            cacheCtrlState(protocol);
            return null;
        });
    }

    @Async
    //TODO 借或换电池，因为用户的误操作失败，将订单变为异常，并列入黑名单
    public void abnormalOrderCauseUser(BoliweiCabinetProtocol protocol, String reason) {
        redisService.lock(BoliweiCabinetProtocol.class, protocol.getCtrl_number(), () -> {
            OrderBase orderBase = getOrderFromCtrlNumber(protocol.getCtrl_number());
            if (orderBase.getOrderStatus().equals(OrderStatus.ABNORMAL.getCode())) return null;
            orderDataFlowService.saveAbnormalData(orderBase, OrderDataFlowRoute.DEVICE_TO_SERVER, JSONObject.toJSONString(protocol), reason);
            orderBaseService.handleAbnormalOrder(orderBase, OrderAbnormalReason.SEND_COMMAND_FAIL);
            // 锁定用户
            Date now = new Date();
            User user = userService.selectById(orderBase.getUserId());
            user.setStatus(UserStatus.BLACK.getCode());
            user.setMoveInBlackTime(now);
            user.setMoveOutBlackTime(null);
            user.setUtime(now);
            userService.updateAllColumnById(user);

            // 根据配置扣除积分
//            Integer availableIntegral = user.getAvailableIntegral();
            Strategy strategy = strategyService.selectOne(new EntityWrapper<Strategy>().eq("strategy_key", StrategyKey.BLACKLIST.getCode()));
            if (strategy.getScore() > 0) {
//                if (availableIntegral > strategy.getScore()) {
//                    user.setAvailableIntegral(availableIntegral - strategy.getScore());
                IntegralUtil.createIntegralRecords(StrategyKey.BLACKLIST.getCode(),user.getId(), strategy.getScore());
//                }
            }

            cacheCtrlState(protocol);
            return null;
        });
    }

    public void cacheCtrlStateForNewOrder(BoliweiCabinetProtocol protocol) {
        //        log.info ("骑士换电=====cacheCtrlStateForNewOrder="+protocol.toString());
        BoliweiCtrlResponseParam boliweiCtrlResponseParam = (BoliweiCtrlResponseParam) JSONObject.parseObject(protocol.getParam().toString(), BoliweiCtrlResponseParam.class);
        if (Objects.nonNull(boliweiCtrlResponseParam)) {
            BoliweiCtrlStateType boliweiCtrlStateType = BoliweiCtrlStateType.getByType(boliweiCtrlResponseParam.getType());
            BoliweiCtrlStateDto boliweiCtrlStateDto = new BoliweiCtrlStateDto();
            boliweiCtrlStateDto.setNext(false);
            if (Objects.isNull(boliweiCtrlResponseParam.getResult())) {
                BoliweiCtrlBrRParam boliweiCtrlBrRParam = (BoliweiCtrlBrRParam) JSONObject.parseObject(protocol.getParam().toString(), BoliweiCtrlBrRParam.class);
                if (Objects.nonNull(boliweiCtrlBrRParam)) {
                    boliweiCtrlStateType = BoliweiCtrlStateType.getByType(boliweiCtrlBrRParam.getRet().toString());
                    if (boliweiCtrlBrRParam.getRet().equals(BoliweiCtrlBrRParam.RET_SUCCESS)) {
                        boliweiCtrlStateDto.setNext(true);
                    }

                }

            } else {
                if (BoliweiCtrlResponseParam.RESULT_PROCESS.equals(boliweiCtrlResponseParam.getResult())) {
                    boliweiCtrlStateDto.setNext(true);
                }

                boliweiCtrlStateType = BoliweiCtrlStateType.getByType(boliweiCtrlResponseParam.getType());
            }

            if (boliweiCtrlStateType == null) {
                boliweiCtrlStateDto.setState(Integer.parseInt(boliweiCtrlResponseParam.getType()));
                boliweiCtrlStateDto.setMsg("未知状态");
            } else {
                boliweiCtrlStateDto.setState(Integer.parseInt(boliweiCtrlStateType.getType()));
                boliweiCtrlStateDto.setMsg(boliweiCtrlStateType.getMsg());
            }

            JSONObject jsonObjectResult = (JSONObject) JSONObject.toJSON(boliweiCtrlStateDto);

            log.info("缓存柜子上报订单流程状态用于小程序轮询===jsonObjectResult=" + jsonObjectResult.toJSONString());
            redisService.cacheBoliweiCabinetCtrlState(BoliweiUtil.parseCtrlNumber(protocol.getCtrl_number()), jsonObjectResult);

            // 添加美团推送
            meiTuanPush(boliweiCtrlStateDto, BoliweiUtil.parseCtrlNumber(protocol.getCtrl_number()), boliweiCtrlResponseParam.getSn());
        }
    }

    public void cacheCtrlState(BoliweiCabinetProtocol protocol) {
        if (!(protocol.getParam() instanceof BoliweiCtrlStateRParam)) {
            return;
        }
        BoliweiCtrlStateRParam param = (BoliweiCtrlStateRParam) protocol.getParam();
        BoliweiCtrlStateType type = BoliweiCtrlStateType.getByType(param.getType());
        BoliweiCtrlStateDto dto = new BoliweiCtrlStateDto();
        if (type == null) {
            dto.setState(Integer.parseInt(param.getType()));
            dto.setMsg("未知状态");
        } else {
            dto.setState(Integer.parseInt(type.getType()));
            dto.setMsg(type.getMsg());
        }
        log.error("骑士换电=====cacheCtrlState===param.getResult()=" + param.getResult());
        dto.setNext(!param.getResult().equals(BoliweiCtrlStateRParam.RESULT_SUCCESS) && !param.getResult().equals(BoliweiCtrlStateRParam.RESULT_FAILURE));
        redisService.cacheBoliweiCabinetCtrlState(BoliweiUtil.parseCtrlNumber(protocol.getCtrl_number()), (JSONObject) JSONObject.toJSON(dto));
    }

    public OrderBase getOrderFromCtrlNumber(String ctrlNumber) {
        String orderNo =ctrlNumber;
        logger.info("截取订单号：{},长度：{}",ctrlNumber,ctrlNumber.length());
        if(ctrlNumber.length()>19) {//临时解决订单被固定截取掉后3位bug
            orderNo = BoliweiUtil.parseCtrlNumber(ctrlNumber);
        }
        OrderBase orderBase = orderBaseService.selectById(orderNo);
        if (orderBase == null) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
        }
        return orderBase;
    }

    @Override
    public void setApplicationEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }

    /**
     * 下借订单开仓指令
     *
     * @param deviceCabinet
     * @param orderBase
     * @return
     */
    public boolean remoteControllerForBorrow(Device deviceCabinet, OrderBase orderBase) {
        BoliweiCabinetProtocol protocol = new BoliweiCabinetProtocol(BoliweiCabinetProtocol.OP_CTRL_BR_A);
        protocol.setCtrl_number(BoliweiUtil.generatorCtrlNumber(orderBase.getOrderNo()));
        BoliweiCtrlBrAParam param = new BoliweiCtrlBrAParam(BoliweiCtrlBrAParam.CTRL_TYPE_BORROW);
        param.setUtc(System.currentTimeMillis());
        protocol.setParam(param);
        String data = JSONObject.toJSONString(protocol);
        String supplement = CommandLogType.get(param.getCtrl_type()).getDesc() + ",站点名称[" + deviceCabinet.getName() + "]" + " 指令";
        orderlogService.savaCommandLog(orderBase.getOrderNo(), CommandLogType.get(param.getCtrl_type()).getDesc(), deviceCabinet.getMac(), null,
                null, 1, false, null, supplement, JSONObject.toJSONString(protocol), null, CabinetAndrProtocolFrom.WX_APP.getType());

        boolean success = true;//默认是true 是因为有时候存在给机智云下发指令，机智云返回为null 异常且机智云成功发了借指令给柜子了
        try {
            SendCommadDto sendCommadDto = new SendCommadDto();
            sendCommadDto.setCabintMac(deviceCabinet.getMac());
            sendCommadDto.setOrderBase(orderBase);
            sendCommadDto.setOrderType(SendCommadDto.BORROW_ORDER);
            success = DeviceControlAPI.remoteControlRaw(SpecialProduct.BOLIWEI_CABINET_PK, deviceCabinet.getGizDid(), data, sendCommadDto);
            log.info("【骑士换电】===用户userid:{}给柜子{}下发【借】订单:{}指令success: {}", orderBase.getUserId(), deviceCabinet.getMac(), orderBase.getOrderNo(), success);
        } catch (Exception exception) {
            log.error("默认是true 是因为有时候存在给机智云下发指令，机智云返回为null 异常且机智云成功发了借指令给柜子了{}", exception.getMessage());
            exception.printStackTrace();
        }

        return success;
    }


    /**
     * 还订单开空仓指令
     *
     * @param deviceCabinet
     * @param orderBase
     * @return
     */
    public boolean remoteControllerForRemand(Device deviceCabinet, OrderBase orderBase) {
        BoliweiCabinetProtocol protocol = new BoliweiCabinetProtocol(BoliweiCabinetProtocol.OP_CTRL_BR_A);
        protocol.setCtrl_number(BoliweiUtil.generatorCtrlNumber(orderBase.getOrderNo()));
        BoliweiCtrlBrAParam param = new BoliweiCtrlBrAParam(BoliweiCtrlBrAParam.CTRL_TYPE_REMAND);
        param.setSn(orderBase.getBatterySn());
        param.setUtc(System.currentTimeMillis());
        protocol.setParam(param);
        String data = JSONObject.toJSONString(protocol);

        String supplement = CommandLogType.get(param.getCtrl_type()).getDesc() + ",站点名称[" + deviceCabinet.getName() + "]" + "电池：" + orderBase.getBatterySn() + " 指令";
        orderlogService.savaCommandLog(orderBase.getOrderNo(), CommandLogType.get(param.getCtrl_type()).getDesc(), deviceCabinet.getMac(), null,
                param.getSn(), 2, false, null, supplement, JSONObject.toJSONString(protocol), null, CabinetAndrProtocolFrom.WX_APP.getType());
        SendCommadDto sendCommadDto = new SendCommadDto();
        sendCommadDto.setCabintMac(deviceCabinet.getMac());
        sendCommadDto.setOrderBase(orderBase);
        sendCommadDto.setOrderType(SendCommadDto.RETURN_ORDER);
        boolean success = DeviceControlAPI.remoteControlRaw(SpecialProduct.BOLIWEI_CABINET_PK, deviceCabinet.getGizDid(), data, sendCommadDto);
        log.info("【骑士换电】===用户userid:{}给柜子{}下发【还】指令success: {}", orderBase.getUserId(), deviceCabinet.getMac(), success);
        return success;
    }

    /**
     * 换流程中的还订单开空仓指令
     *
     * @param deviceCabinet
     * @param orderBase
     * @return
     */
    public boolean remoteControllerForRemandChange(Device deviceCabinet, OrderBase orderBase) {
        BoliweiCabinetProtocol protocol = new BoliweiCabinetProtocol(BoliweiCabinetProtocol.OP_CTRL_BR_A);
        protocol.setCtrl_number(BoliweiUtil.generatorCtrlNumber(orderBase.getOrderNo()));
        BoliweiCtrlBrAParam param = new BoliweiCtrlBrAParam(BoliweiCtrlBrAParam.CTRL_TYPE_REMAND_EX);
        param.setSn(orderBase.getBatterySn());
        param.setUtc(System.currentTimeMillis());
        protocol.setParam(param);
        String data = JSONObject.toJSONString(protocol);
        String supplement = CommandLogType.get(param.getCtrl_type()).getDesc() + ",站点名称[" + deviceCabinet.getName() + "]" + "电池：" + orderBase.getBatterySn() + " 指令";
        orderlogService.savaCommandLog(orderBase.getOrderNo(), CommandLogType.get(param.getCtrl_type()).getDesc(), deviceCabinet.getMac(), null,
                param.getSn(), 2, false, null, supplement, JSONObject.toJSONString(protocol), null, CabinetAndrProtocolFrom.WX_APP.getType());
        SendCommadDto sendCommadDto = new SendCommadDto();
        sendCommadDto.setCabintMac(deviceCabinet.getMac());
        sendCommadDto.setOrderBase(orderBase);
        sendCommadDto.setOrderType(SendCommadDto.RETURN_ORDER);
        boolean success = DeviceControlAPI.remoteControlRaw(SpecialProduct.BOLIWEI_CABINET_PK, deviceCabinet.getGizDid(), data, sendCommadDto);
        log.info("【骑士换电】===用户userid:{}给柜子{}下发【换-还】指令success: {}", orderBase.getUserId(), deviceCabinet.getMac(), success);
        return success;
    }

    /**
     * 换流程中，用户使用存在pin 码换电记录，
     * 且有未冲销的订单则在扫码在线换电的时候下发还指令的时候告诉柜子不用校验电池sn
     *
     * @param deviceCabinet
     * @param orderBase
     * @return
     */
    public boolean remoteControllerForRemandChangeUnCheck(Device deviceCabinet, OrderBase orderBase) {
        BoliweiCabinetProtocol protocol = new BoliweiCabinetProtocol(BoliweiCabinetProtocol.OP_CTRL_BR_A);
        protocol.setCtrl_number(BoliweiUtil.generatorCtrlNumber(orderBase.getOrderNo()));
        BoliweiCtrlBrAParam param = new BoliweiCtrlBrAParam(BoliweiCtrlBrAParam.CTRL_TYPE_REMAND_EX_UNCHECK);
        param.setSn(orderBase.getBatterySn());
        param.setUtc(System.currentTimeMillis());
        protocol.setParam(param);
        String data = JSONObject.toJSONString(protocol);
        String supplement = CommandLogType.get(param.getCtrl_type()).getDesc() + ",站点名称[" + deviceCabinet.getName() + "]" + "电池：" + orderBase.getBatterySn() + " 指令";
        orderlogService.savaCommandLog(orderBase.getOrderNo(), CommandLogType.get(param.getCtrl_type()).getDesc(), deviceCabinet.getMac(), null,
                param.getSn(), 2, false, null, supplement, JSONObject.toJSONString(protocol), null,  CabinetAndrProtocolFrom.WX_APP.getType());
        SendCommadDto sendCommadDto = new SendCommadDto();
        sendCommadDto.setCabintMac(deviceCabinet.getMac());
        sendCommadDto.setOrderBase(orderBase);
        sendCommadDto.setOrderType(SendCommadDto.RETURN_ORDER);
        boolean success = DeviceControlAPI.remoteControlRaw(SpecialProduct.BOLIWEI_CABINET_PK, deviceCabinet.getGizDid(), data, sendCommadDto);
        log.info("【骑士换电】===用户userid:{}给柜子{}下发【换-还-不校验电池sn】指令success: {}", orderBase.getUserId(), deviceCabinet.getMac(), success);
        return success;
    }


    /**
     * 2.0 的柜子统一远程调用接口封装
     *
     * @param deviceCabinet
     * @param remoteControllerAndrCabinetDto
     * @return
     */
    public boolean remoteControllerAndrCabinet(Device deviceCabinet, RemoteControllerAndrCabinetDto remoteControllerAndrCabinetDto) {

        boolean success = false;
        OrderBase orderBase = remoteControllerAndrCabinetDto.getOrderBase(); //订单号
        int cabinetAndrProtocolType = remoteControllerAndrCabinetDto.getCabinetAndrProtocolType(); //cabinetAndrProtocolType  枚举柜子控制类型
        boolean isReturnCheck = remoteControllerAndrCabinetDto.isReturnCheck(); //订单归还电池是否进行校验
        boolean isEx = remoteControllerAndrCabinetDto.isEx(); //是否是换电池的操作的流程
        CabinetDoorConfig cabinetDoorConfig = remoteControllerAndrCabinetDto.getCabinetDoorConfig(); //柜门配置相关类，包括柜门编号，柜子的禁用启用与否
        OtaPackageUpgradeNoticeDto otaPackageUpgradeNoticeDto = remoteControllerAndrCabinetDto.getOtaPackageUpgradeNoticeDto();
        DmsBatteryLifeRecord dmsBatteryLifeRecord = remoteControllerAndrCabinetDto.getBatteryLifeRecord();
        RequestObject<CabinetAndrProtocol> requestObject = new RequestObject<CabinetAndrProtocol>();
        CabinetAndrProtocol cabinetAndrProtocol = new CabinetAndrProtocol();
        cabinetAndrProtocol.setMac(deviceCabinet.getMac());
        cabinetAndrProtocol.setType(remoteControllerAndrCabinetDto.getCabinetAndrProtocolType());
        cabinetAndrProtocol.setFrom(remoteControllerAndrCabinetDto.getCabinetAndrProtocolFrom());
        long ts = System.currentTimeMillis();
        cabinetAndrProtocol.setTs(ts);


        switch (CabinetAndrProtocolType.get(cabinetAndrProtocolType)) {
            case REQUEST_QR_CODE:
                cabinetAndrProtocol.setFrom(CabinetAndrProtocolFrom.BACKEND_JS.getType());
                break;
            case SEND_BORROW://订单操作下发借指令
                OrderCtrlData orderCtrlDataBorrow = new OrderCtrlData();
                orderCtrlDataBorrow.setOrder_no(BoliweiUtil.generatorCtrlNumber(orderBase.getOrderNo()));
                orderCtrlDataBorrow.setIf_change_battery_process(false);
                orderCtrlDataBorrow.setUser_id(orderBase.getUserId());

                Gson gsonBorrow = new Gson();
                String borrowStr = gsonBorrow.toJson(orderCtrlDataBorrow);
                cabinetAndrProtocol.setData(borrowStr);
                cabinetAndrProtocol.setFrom(CabinetAndrProtocolFrom.WX_APP.getType());


                break;
            case SEND_RETURN:   //订单操作下发还指令
                OrderCtrlData orderCtrlDataReturn = new OrderCtrlData();
                orderCtrlDataReturn.setOrder_no(BoliweiUtil.generatorCtrlNumber(orderBase.getOrderNo()));
                orderCtrlDataReturn.setIs_return_check(isReturnCheck);
                orderCtrlDataReturn.setIf_change_battery_process(isEx);
                orderCtrlDataReturn.setSn(orderBase.getBatterySn());
                orderCtrlDataReturn.setUser_id(orderBase.getUserId());


                Gson gsonReturn = new Gson();
                String returnStr = gsonReturn.toJson(orderCtrlDataReturn);
                cabinetAndrProtocol.setData(returnStr);
                cabinetAndrProtocol.setFrom(CabinetAndrProtocolFrom.WX_APP.getType());
                break;

            case REPORT_ALL_STATUS: //整柜状态查询
                cabinetAndrProtocol.setFrom(CabinetAndrProtocolFrom.BACKEND_JS.getType());
                break;

            case SEND_DOOR_DISABLE_ENABLE://设置禁用或者启用仓门

                cabinetAndrProtocol.setData(cabinetDoorConfig);
                break;
            case SEND_DEVICE_REBOOT://重启柜子
                cabinetAndrProtocol.setFrom(CabinetAndrProtocolFrom.BACKEND_JS.getType());
                cabinetAndrProtocol.setData(remoteControllerAndrCabinetDto.getRebootTypeDto());
                break;

            case SEND_DOOR_OPEN://开仓门

                cabinetAndrProtocol.setFrom(CabinetAndrProtocolFrom.BACKEND_JS.getType());
                cabinetAndrProtocol.setData(cabinetDoorConfig.getDoor_no());
                break;

            case PUSH_OTA://OTA 升级

                cabinetAndrProtocol.setFrom(CabinetAndrProtocolFrom.BACKEND_JS.getType());
                String otaResult = new Gson().toJson(otaPackageUpgradeNoticeDto);
                cabinetAndrProtocol.setData(otaResult);
                break;

            case CABINET_SIMCARD_ICCID://查询流量卡的iccid 信息
                cabinetAndrProtocol.setFrom(CabinetAndrProtocolFrom.BACKEND_JS.getType());
                break;

            case SEND_CABINET_SYNC:
                cabinetAndrProtocol.setFrom(CabinetAndrProtocolFrom.BACKEND_JS.getType());
                cabinetAndrProtocol.setData(remoteControllerAndrCabinetDto.getSync());
                break;

            case CABINET_EXIST_BACKEND: //柜子是否被导入到了后台
                cabinetAndrProtocol.setFrom(CabinetAndrProtocolFrom.BACKEND_JS.getType());
                cabinetAndrProtocol.setData(remoteControllerAndrCabinetDto.getCabinetExistDto());
                break;

            case MANAGER_OPEN_DOOR: //运营人员通过运营助手操作，取出或者放入电池
                cabinetAndrProtocol.setFrom(CabinetAndrProtocolFrom.OPERATION_ASSISTANT.getType());
                cabinetAndrProtocol.setData(remoteControllerAndrCabinetDto.getOperationAssistantOpenDoorDto());
                break;

            case OUT_BATTERY_THRESHOLD:
                cabinetAndrProtocol.setFrom(CabinetAndrProtocolFrom.BACKEND_JS.getType());
                cabinetAndrProtocol.setData(remoteControllerAndrCabinetDto.getCabinetInfoConfig());
                break;
            case WIFI_SWITCH:
                cabinetAndrProtocol.setFrom(CabinetAndrProtocolFrom.BACKEND_JS.getType());
                cabinetAndrProtocol.setData(remoteControllerAndrCabinetDto.getWifiSwitchDto());
                break;

        }

        requestObject.setData(cabinetAndrProtocol);
        requestObject.setAppKey("cabinet2");
        requestObject.setVersion("qshd");

        HttpHeaders requestHeaders = new HttpHeaders();
//        requestHeaders.add("Authorization", user.getRemark ());
        requestHeaders.add("Version", "qshd");
        requestHeaders.add("content-type", "application/json; charset=utf-8");

        String requestParam = new Gson().toJson(requestObject);
        HttpEntity<String> requestEntity = new HttpEntity<String>(requestParam, requestHeaders);
        logger.error("request:{}",requestParam);

        String hostAddress = null;
        try {

            if(CabinetAndrProtocolType.PUSH_OTA.getType() == cabinetAndrProtocolType
                    && OtaPackageUpgradeNoticeDto.TYPE_UPGRADENOTICE == otaPackageUpgradeNoticeDto.getOta_type() ) {   // 推送升级通知给所有netty
                List list = redisService.getAllCabinet2HostAddress();
                if(Objects.isNull(list)){
                    return success;
                }

                //去重
                HashSet<String> set = new HashSet<>();
                for(int i = 0;i<list.size();i++){

                    String urlStr = (String)list.get(i);
                    if (!set.contains(urlStr)){
                        set.add(urlStr);

                        hostAddress = urlStr;
                        hostAddress = "http://" + hostAddress + "/app/android/remoteCtrl?tid=" + MDC.get("tid");
                        //hostAddress = "http://" + "47.106.10.215:8087" + "/app/android/remoteCtrl";//micehal add 临时测试使用
                        ResponseEntity<String> responseObject = restTemplate.exchange(hostAddress, HttpMethod.POST, requestEntity, String.class);
                        success = (responseObject.getStatusCodeValue() == 200);

                        if (success) {
                            if (!checkSendCommandAck(cabinetAndrProtocol, orderBase, dmsBatteryLifeRecord)) {
                                if (!CabinetAndrProtocolType.SEND_DEVICE_REBOOT.getType().equals(cabinetAndrProtocol.getType())) {
                                    LeaseException.throwSystemException(LeaseExceEnums.SEND_CMD_NO_ACK);
                                }

                            }

                        } else {
                            logger.error("hostAddress={}====statusCode={}======body={}", hostAddress, responseObject.getStatusCode(), responseObject.getBody());
                        }
                    }

                }

            } else {
                hostAddress = redisService.getCabinet2HostAddress(deviceCabinet.getMac());

                if (StringUtils.isNotEmpty(hostAddress)) {
                    hostAddress = "http://" + hostAddress + "/app/android/remoteCtrl?tid=" + MDC.get("tid");
                    //hostAddress = "http://" + "47.106.10.215:8087" + "/app/android/remoteCtrl";//micehal add 临时测试使用
                    ResponseEntity<String> responseObject = restTemplate.exchange(hostAddress, HttpMethod.POST, requestEntity, String.class);
                    success = (responseObject.getStatusCodeValue() == 200);

                    if (success) {
                        if (!checkSendCommandAck(cabinetAndrProtocol, orderBase, dmsBatteryLifeRecord)) {
                            if (!CabinetAndrProtocolType.SEND_DEVICE_REBOOT.getType().equals(cabinetAndrProtocol.getType())) {
                                LeaseException.throwSystemException(LeaseExceEnums.SEND_CMD_NO_ACK);
                            }

                        }

                    } else {
                        logger.error("hostAddress={}====statusCode={}======body={}", hostAddress, responseObject.getStatusCode(), responseObject.getBody());
                    }
                } else {
                    if (Objects.nonNull(orderBase)) {
                        orderBase.setRemark("柜子离线");

                        if(CabinetAndrProtocolType.SEND_BORROW.getType().equals(cabinetAndrProtocol.getType())){

                            Date rentalTime = orderBase.getCtime();
                            Date returnTime = new Date();
                            if (Objects.nonNull(rentalTime) && Objects.nonNull(returnTime)) {
                                double rentalDuration = (double) returnTime.getTime() / 1000 / 60 - (double) rentalTime.getTime() / 1000 / 60;
                                orderBase.setRentalDuration(rentalDuration);
                            }

                            orderBase.setOrderStatus(OrderStatus.SYS_FINISH.getCode());
                        }

                        orderBaseService.updateById(orderBase);
                    }
                    logger.error("hostAddress:{} 获取不到,2.0柜子netty 所在服务器的ip,柜子未上线", hostAddress);
                    LeaseException.throwSystemException(LeaseExceEnums.DEVICE_OFFLINE);
                }

            }

        } catch (ResourceAccessException resourceAccessException) {
            logger.error("访问失败，请重试" + hostAddress + "  " + resourceAccessException.toString());
            if (Objects.nonNull(orderBase)) {
                orderBase.setRemark("访问失败，请重试");
                orderBaseService.updateById(orderBase);
            }

            LeaseException.throwSystemException(LeaseExceEnums.UNKNOWNHOSTEXCEPTION);
        } catch (RestClientException restClientException) {
            logger.error("业务后台返回的数据格式框架无法解析" + restClientException.toString());
            if (Objects.nonNull(orderBase)) {
                orderBase.setRemark("业务后台返回的数据格式框架无法解析");
                orderBaseService.updateById(orderBase);
            }

            LeaseException.throwSystemException(LeaseExceEnums.RESTCLIENTEXCEPTION);

        }


        return success;
    }

    /**
     * 借,还指令发送到柜子之后，这里阻塞等待柜子的ack 应答
     *
     * @param cabinetAndrProtocol
     * @param orderBase
     */
    public boolean checkSendCommandAck(CabinetAndrProtocol cabinetAndrProtocol, OrderBase orderBase, DmsBatteryLifeRecord dmsBatteryLifeRecord) {
        long startTime = System.currentTimeMillis();
        int cabinetAndrProtocolType = cabinetAndrProtocol.getType(); //cabinetAndrProtocolType  枚举柜子控制类型
        long ts = cabinetAndrProtocol.getTs();
        boolean isAck = false;
        String enableAckStrategy = SysConfigUtils.get(CommonSystemConfig.class).getEnableAckStrategy();
        boolean isDoorEnaleAck = false;

        if (CabinetAndrProtocolType.SEND_DOOR_DISABLE_ENABLE.getType().equals(cabinetAndrProtocolType)) {
            boolean doorEnableStatusOpt = false;
            for (int i = 0; i < 3; i++) {
                try {
                    Thread.currentThread().sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                Object cabinetDoorConfigObj = cabinetAndrProtocol.getData(); //柜门配置相关类，包括柜门编号，柜子的禁用启用与否
                if (cabinetDoorConfigObj instanceof CabinetDoorConfig) {

                    Integer ctrlFrom = ((CabinetDoorConfig) cabinetDoorConfigObj).getCtrlFrom();
                    log.warn("ctrlFrom-->"+ctrlFrom);
                    Integer doorNo = ((CabinetDoorConfig) cabinetDoorConfigObj).getDoor_no();
                    doorEnableStatusOpt = ((CabinetDoorConfig) cabinetDoorConfigObj).isForbidden_door();
                    log.warn("2.0禁用仓门返回数据：{}，ctrlFrom-->{}，doorEnableStatusOpt-->{}",cabinetDoorConfigObj.toString(),ctrlFrom,doorEnableStatusOpt);
                    if (1 == ctrlFrom) {
                        Integer ctrlType = redisService.getFaultDoorOpConfigRCommand(cabinetAndrProtocol.getMac(), doorNo);  //禁用状态 0 = 启用 1 = 禁用
                        log.warn("ctrlType----->"+ctrlType);
                        if (doorEnableStatusOpt) {//禁用
                            //if (DeviceCabinetDoorEnableStatus.DISABLE.getCode().equals(ctrlType)) {
                                redisService.cacheFaultDoorOpConfigRCommand(cabinetAndrProtocol.getMac(), doorNo,1);
                                isDoorEnaleAck = true;
                                break;
                            //}
                        } else { //启用
                            //if (DeviceCabinetDoorEnableStatus.ENABLE.getCode().equals(ctrlType)) {
                                redisService.cacheFaultDoorOpConfigRCommand(cabinetAndrProtocol.getMac(), doorNo,0);
                                isDoorEnaleAck = true;
                                break;
                            //}
                        }
                    }
                }

            }
            if (!isDoorEnaleAck) {
                if (doorEnableStatusOpt) {
                    LeaseException.throwSystemException(LeaseExceEnums.CABINET_DOOR_ENABLE_OPT_FAIL);
                } else {
                    LeaseException.throwSystemException(LeaseExceEnums.CABINET_DOOR_DISABLE_OPT_FAIL);
                }

            }

        }


        if ("true".equals(enableAckStrategy)) {
            if (CabinetAndrProtocolType.SEND_BORROW.getType().equals(cabinetAndrProtocolType)
                    || CabinetAndrProtocolType.SEND_RETURN.getType().equals(cabinetAndrProtocolType)
                    || CabinetAndrProtocolType.MANAGER_OPEN_DOOR.getType().equals(cabinetAndrProtocolType)
                    || CabinetAndrProtocolType.SEND_DEVICE_REBOOT.getType().equals(cabinetAndrProtocolType)
            ) {

                for (int i = 0; i < 10; i++) {
                    try {
                        Thread.currentThread().sleep(1000);
                        String tsStr = String.valueOf(ts);
                        String typeStr = String.valueOf(cabinetAndrProtocolType);
                        String result = redisService.getCacheCommandAck(cabinetAndrProtocol.getMac(), tsStr, typeStr);
                        if ("true".equals(result)) {
                            isAck = true;
                            break;
                        } else if ("false".equals(result)) {
                            logger.error("");
                            if (Objects.nonNull(dmsBatteryLifeRecord)) {
                                Object obj = cabinetAndrProtocol.getData();
                                if (obj instanceof OperationAssistantOpenDoorDto) {
                                    Integer ctrl_type = ((OperationAssistantOpenDoorDto) obj).getCtrl_type();
                                    logger.info("运营助手开空仓提醒返回ctrl_type=" + ctrl_type);
                                    if (1 == ctrl_type) {//1 放入电池 2 取出电池
                                        LeaseException.throwSystemException(LeaseExceEnums.SELECT_EMPTY_DOOR);
                                    } else if (2 == ctrl_type) {
                                        LeaseException.throwSystemException(LeaseExceEnums.SELECT_HAVE_BATTERY_DOOR);
                                    }
                                }
                            }
                            break;
                        }
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
                if (!isAck) {
                    if (Objects.nonNull(orderBase)) {
                        String dateTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
                        orderBase.setRemark(OrderAbnormalReason.SEND_CMD_NO_ACK.getDescription());
                        orderBase.setAbnormalReason(OrderAbnormalReason.SEND_CMD_NO_ACK.getCode());
                        String originCommand = orderBase.getCommand();
                        String cmdType = "";
                        if (CabinetAndrProtocolType.SEND_BORROW.getType().equals(cabinetAndrProtocolType)) {
                            cmdType = "借电";
                        } else if (CabinetAndrProtocolType.SEND_RETURN.getType().equals(cabinetAndrProtocolType)) {
                            cmdType = "还电";
                        }
                        String commandRecord = originCommand + "--" + dateTime + ":" + cmdType + ";" + cabinetAndrProtocol.getMac() + ";" + OrderAbnormalReason.SEND_CMD_NO_ACK.getDescription();
                        if (commandRecord.length() >= 600) {
                            commandRecord = commandRecord.substring(commandRecord.length() - 600, commandRecord.length());
                        }
                        orderBase.setCommand(commandRecord);
                        orderBaseService.updateById(orderBase);
                    }

                    if (Objects.nonNull(dmsBatteryLifeRecord)) {
                        dmsBatteryLifeRecord.setRemark(OrderAbnormalReason.SEND_CMD_NO_ACK.getDescription());
                        dmsBatteryLifeRecordService.updateById(dmsBatteryLifeRecord);
                    }

                }
            } else {
                isAck = true;//启动了ack 机制的情况下，不需要开启ack 机制的指令
            }
        } else {
            isAck = true;//代表没有启动ack 机制，所以这里不需要进行ack 的异常抛出判断
        }
        long costTime = System.currentTimeMillis() - startTime;
        if(costTime > 99) {
            logger.info("Ack应答数据处理时间大于100毫秒===>{}", costTime);
        }
        return isAck;
    }

    public void borrowCommandAckSuccess(String ctrlNumber, BoliweiCtrlBrRParam boliweiCtrlBrRParam) {
        OrderBase orderBase = getOrderFromCtrlNumber(ctrlNumber);
        OrderBase orderBaseUpdate = new OrderBase();
        orderBaseUpdate.setOrderNo(orderBase.getOrderNo());
        if (Objects.nonNull(boliweiCtrlBrRParam.getSn()) && !"null".equals(boliweiCtrlBrRParam.getSn())) {
            if (Objects.isNull(orderBase.getBatterySn()) || "null".equals(orderBase.getBatterySn()) || "".equals(orderBase.getBatterySn())) {
                orderBaseUpdate.setBatterySn(boliweiCtrlBrRParam.getSn());
            }

        }
        orderBaseUpdate.setRentalTime(new Date());
        orderBaseService.updateById(orderBaseUpdate);
    }


    public void remandCommandAckSuccess(String ctrlNumber, BoliweiCtrlBrRParam boliweiCtrlBrRParam) {
        OrderBase orderBase = getOrderFromCtrlNumber(ctrlNumber);
        OrderBase orderBaseUpdate = new OrderBase();
        orderBaseUpdate.setOrderNo(orderBase.getOrderNo());
        if (Objects.nonNull(boliweiCtrlBrRParam.getSn()) && !"null".equals(boliweiCtrlBrRParam.getSn())) {
            if (Objects.isNull(orderBase.getBatterySn()) || "null".equals(orderBase.getBatterySn()) || "".equals(orderBase.getBatterySn())) {
                orderBaseUpdate.setBarSnReturn(boliweiCtrlBrRParam.getSn());
            }
        }

        orderBaseService.updateById(orderBaseUpdate);
    }


    public void borrowCommandAckBusy(String ctrlNumber, BoliweiCtrlBrRParam boliweiCtrlBrRParam) {
        OrderBase orderBase = getOrderFromCtrlNumber(ctrlNumber);
        orderBase.setRemark("柜子在处理别的订单，无法响应借电池");
        orderBase.updateById();
    }

    public void remandCommandAckBusy(String ctrlNumber, BoliweiCtrlBrRParam boliweiCtrlBrRParam) {
        OrderBase orderBase = getOrderFromCtrlNumber(ctrlNumber);
        OrderBase orderBaseUpdate = new OrderBase();
        orderBaseUpdate.setOrderNo(orderBase.getOrderNo());
        String remarkStr = orderBase.getRemark();
        orderBaseUpdate.setRemark(remarkStr + "--柜子在处理别的订单，无法响应归还电池");
        orderBaseService.updateById(orderBaseUpdate);
    }


    public void borrowOrderFailure(Device device, BoliweiCtrlResponseParam boliweiCtrlResponseParam, String ctrlNumber) {
        log.info("【换电】== 借出失败 上报处理流程，设备：{},站点：{}，订单号：{},param==>{}", device.getMac(), device.getName(), ctrlNumber, JSONObject.toJSONString(boliweiCtrlResponseParam));
        OrderBase orderBase = getOrderFromCtrlNumber(ctrlNumber);
        if (Objects.isNull(orderBase)) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);

        }
        Integer cabinetIndex = boliweiCtrlResponseParam.getIndex();
        String resultTypeStr = boliweiCtrlResponseParam.getType();
        Integer resultType = Integer.valueOf(resultTypeStr);
        OrderBase updateOrderBase = new OrderBase();
        updateOrderBase.setOrderNo(orderBase.getOrderNo());

        if (OrderAbnormalReason.FAILURE_BORROW_BATTERY_OUT.getCode().equals(resultType)) {
            logger.info("订单{}超时未取走电池", ctrlNumber);
        } else if (OrderAbnormalReason.FAILURE_BORROW_OPEN_B_LOCK.getCode().equals(resultType)) {
            logger.info("订单{}电池锁打开失败", ctrlNumber);
        } else if (OrderAbnormalReason.ERROR_BORROW_CHECK_DOOR_EXCEP.getCode().equals(resultType)) {
            logger.info("订单{}检测仓门时通讯异常", ctrlNumber);
        } else if (OrderAbnormalReason.ERROR_BORROW_CHECK_BATTERY_LOCK_EXCEP.getCode().equals(resultType)) {
            logger.info("订单{}检测电池锁时通讯异常", ctrlNumber);
        } else if (OrderAbnormalReason.ERROR_BORROW_CHECK_BATTERY_EXIST_EXCEP.getCode().equals(resultType)) {
            logger.info("订单{}检测电池是否取走时通讯异常", ctrlNumber);
        } else {
            updateOrderBase.setOrderStatus(OrderStatus.SYS_FINISH.getCode());
            String supplement = CommandLogType.SYS_AUTO_CLOSE_ORDER.getDesc() + ",站点名称[" + device.getName() + "] ";
            orderlogService.savaCommandLog(orderBase.getOrderNo(), CommandLogType.SYS_AUTO_CLOSE_ORDER.getDesc(), device.getMac(), boliweiCtrlResponseParam.getIndex(),
                    boliweiCtrlResponseParam.getSn(), 1, false, boliweiCtrlResponseParam.getType(), supplement, JSONObject.toJSONString(boliweiCtrlResponseParam), boliweiCtrlResponseParam.getCursn(),CabinetAndrProtocolFrom.CABINET.getType());
        }

        updateOrderBase.setAbnormalReason(resultType);
        String remark = "";
        if (OrderAbnormalReason.COMMAND_TIME_OUT.getCode().equals(resultType)) {
            remark = cabinetIndex + "号仓 " + OrderAbnormalReason.orderAbnormalReasonDescription(resultType);
        } else {
            remark = cabinetIndex + "号仓 " + OrderAbnormalReason.orderAbnormalReasonDescription(resultType) + ",条码：" + boliweiCtrlResponseParam.getSn();
        }
        updateOrderBase.setRemark(remark);
        if (Objects.isNull(boliweiCtrlResponseParam.getSn())) {
            updateOrderBase.setBatterySn("--");
        } else {
            updateOrderBase.setBatterySn(boliweiCtrlResponseParam.getSn());
        }
        updateOrderBase.setRentalCabinetIndex(cabinetIndex);
        updateOrderBase.setRentalCabinetMac(device.getMac());
        updateOrderBase.setRentalCabinetName(device.getName());
        updateOrderBase.setRentalTime(new Date());
        updateOrderBase.setUtime(new Date());
        String originCommand = orderBase.getCommand();
        String commandRecord = orderBaseService.recordAbnormalReason(BoliweiCtrlAParam.CTRL_TYPE_BORROW, device.getMac(), cabinetIndex, resultType, originCommand, false);
        updateOrderBase.setCommand(commandRecord);
        if (OrderStatus.SYS_FINISH.getCode().equals(updateOrderBase.getOrderStatus())) {
            //方便调用getRentalDuration 方法，set归还时间
            orderBase.setReturnTime(new Date());
            //计算订单时间
            Double rentalDuration = getRentalDuration(orderBase);
            updateOrderBase.setRentalDuration(rentalDuration);
        }
        orderBaseService.updateById(updateOrderBase);
        if (resultType.equals(OrderAbnormalReason.FAILURE_BORROW_BATTERY_OUT.getCode())) {
            Date now = new Date();
            User user = userService.selectById(orderBase.getUserId());
            user.setStatus(UserStatus.BLACK.getCode());
            user.setMoveInBlackTime(now);
            user.setMoveOutBlackTime(null);
            user.setUtime(now);
            log.info("【换电】==借出失败 用户进入黑名单：{}，{},{}", user.getId(), user.getNickname(), user.getMobile());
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
                try {
                    IntegralUtil.createIntegralRecords(StrategyKey.BLACKLIST.getCode(),user.getId(), strategy.getScore());
                } catch (IOException e) {
                    e.printStackTrace();
                }
//                }
            }

        }
        redisService.deleteCacheCabinetCtrlUser(device.getMac());
        log.info("【换电】== 借出失败 上报处理流程==end");
    }


    /**
     * 计算已完成租借时长   归还时间 - 创建时间 = 租借时长
     *
     * @param orderBase
     * @return
     */
    public Double getRentalDuration(OrderBase orderBase) {
        Date rentalTime = orderBase.getCtime();
        Date returnTime = orderBase.getReturnTime();

        if (Objects.nonNull(rentalTime) && Objects.nonNull(returnTime)) {
            double rentalDuration = (double) returnTime.getTime() / 1000 / 60 - (double) rentalTime.getTime() / 1000 / 60;
            return rentalDuration;
        }
        return null;
    }


    public void remandOrderFailure(Device device, BoliweiCtrlResponseParam boliweiCtrlResponseParam, String ctrlNumber) {
        log.info("【换电】== 归还失败 上报处理流程，设备：{},站点：{}，订单号：{},param==>{}", device.getMac(), device.getName(), ctrlNumber, JSONObject.toJSONString(boliweiCtrlResponseParam));
        OrderBase orderBase = getOrderFromCtrlNumber(ctrlNumber);
        log.info("【换电】==归还失败  订单更新之前==>{}", JSONObject.toJSONString(orderBase));
        if (Objects.isNull(orderBase)) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);

        }
        OrderBase updateOrderBase = new OrderBase();
        updateOrderBase.setOrderNo(orderBase.getOrderNo());
        String batterySn = boliweiCtrlResponseParam.getSn();
        String batteryCurSn = boliweiCtrlResponseParam.getCursn();
        log.info("归还失败 ==>当前读取到的电池条码：{},需归还电池条码：{}", batteryCurSn, batterySn);
        if (Objects.nonNull(batterySn) && !"null".equals(batterySn)) {
            if (Objects.nonNull(orderBase.getBatterySn())) {
                if (!orderBase.getBatterySn().equals(batterySn)) {
                    updateOrderBase.setBarSnReturn(batterySn);
                }
            }

        }
        Integer cabinetIndex = boliweiCtrlResponseParam.getIndex();
        String resultType = boliweiCtrlResponseParam.getType();
        updateOrderBase.setAbnormalReason(Integer.valueOf(resultType));
        String remark = cabinetIndex + "号仓" + OrderAbnormalReason.orderAbnormalReasonDescription(Integer.valueOf(resultType)) + " 插入电池条码：" + batteryCurSn;
        updateOrderBase.setRemark(remark);
        updateOrderBase.setReturnCabinetIndex(cabinetIndex);
        updateOrderBase.setReturnCabinetMac(device.getMac());
        updateOrderBase.setReturnCabinetName(device.getName());
        updateOrderBase.setReturnTime(new Date());
        updateOrderBase.setUtime(new Date());
        String originCommand = orderBase.getCommand();
        String commandRecord = orderBaseService.recordAbnormalReason(BoliweiCtrlAParam.CTRL_TYPE_REMAND, device.getMac(), cabinetIndex, Integer.valueOf(resultType), originCommand, false);
        updateOrderBase.setCommand(commandRecord);
        log.info("【换电】==归还失败 订单更新内容：{}", JSONObject.toJSONString(orderBase));

        /**
         * return换订单还过程中，如果用户手中的电池和实际订单电池条码不一致的时候，由业务后台判定是否需要退电池给柜子，
         * 如果用户归还的电池是别人订单中的电池，且别人的月卡已经到期的情况下需要吞掉电池否则退回电池给用户告知用户电池条码认证失败
         * 需要讨论，暂时注释掉此部分逻辑
         */
//        if (OrderAbnormalReason.FAILURE_REMAND_BATTERY_CHECK.getCode ().equals (resultType)){
//            if (StringUtils.isNotEmpty (batteryCurSn)){
//                if (batteryCurSn.length ()>10){
//                    EntityWrapper<OrderBase> entityWrapper = new EntityWrapper<> ();
//                    entityWrapper.eq ("bar_sn",batteryCurSn)
//                            .eq ("order_status",OrderStatus.USING.getCode ())
//                            .orderBy ("ctime",false);
//                    OrderBase otherOrderBase = orderBaseService.selectOne (entityWrapper);
//                    if (Objects.nonNull (otherOrderBase)){
//                        Integer userId =  otherOrderBase.getUserId ();
//                        EntityWrapper<TimePackageOrder> timePackageOrderEntityWrapper = new EntityWrapper<> ();
//                        timePackageOrderEntityWrapper.eq ("status",OrderStatus.PAYED.getCode ())
//                                .eq ("user_id",userId)
//                                .eq ("active_status", TimePackageOrderActiveStatus.ACTIVATION.getCode ())
//                                .orderBy ("ctime",false);
//                        if (timePackageOrderEntityWrapper)
//                    }
//
//                }
//            }
//        }

        orderBaseService.updateById(updateOrderBase);


        redisService.deleteCacheCabinetCtrlUser(device.getMac());
        log.info("【换电】== 归还失败 上报处理流程==end");
    }


    public void remandUncheckOrderFailure(Device device, BoliweiCtrlResponseParam boliweiCtrlResponseParam, String ctrlNumber) {
        log.info("【骑士换电】换-还-不校验-订单{}站点{}归还电池失败", ctrlNumber, device.getName());
        OrderBase orderBase = getOrderFromCtrlNumber(ctrlNumber);
        if (Objects.isNull(orderBase)) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);

        }
        OrderBase updateOrderBase = new OrderBase();
        updateOrderBase.setOrderNo(orderBase.getOrderNo());
        String batterySn = boliweiCtrlResponseParam.getSn();
        String batteryCurSn = boliweiCtrlResponseParam.getCursn();
        log.info("归还不校验失败 ==>当前读取到的电池条码：{},需归还电池条码：{}", batteryCurSn, batterySn);
        if (Objects.nonNull(batterySn) && !"null".equals(batterySn)) {
            if (Objects.nonNull(orderBase.getBatterySn())) {
                if (!orderBase.getBatterySn().equals(batterySn)) {
                    updateOrderBase.setBarSnReturn(batterySn);
                }
            }

        }
        Integer cabinetIndex = boliweiCtrlResponseParam.getIndex();
        String resultType = boliweiCtrlResponseParam.getType();
        updateOrderBase.setAbnormalReason(Integer.valueOf(resultType));
        String remark = cabinetIndex + "号仓" + OrderAbnormalReason.orderAbnormalReasonDescription(Integer.valueOf(resultType)) + " 插入电池条码：" + batteryCurSn;
        updateOrderBase.setRemark(remark);
        updateOrderBase.setReturnCabinetIndex(cabinetIndex);
        updateOrderBase.setReturnCabinetMac(device.getMac());
        updateOrderBase.setReturnCabinetName(device.getName());
        updateOrderBase.setReturnTime(new Date());
        updateOrderBase.setUtime(new Date());
        String originCommand = orderBase.getCommand();
        String commandRecord = orderBaseService.recordAbnormalReason(BoliweiCtrlAParam.CTRL_TYPE_REMAND, device.getMac(), cabinetIndex, Integer.valueOf(resultType), originCommand, false);
        updateOrderBase.setCommand(commandRecord);
        orderBaseService.updateById(updateOrderBase);
        redisService.deleteCacheCabinetCtrlUser(device.getMac());
        log.info("【骑士换电】换-还-不校验-用户{}的订单{}在站点{}归还电池失败:{}", orderBase.getUserId() + ":" + orderBase.getUserName(), orderBase.getOrderNo(), device.getName(), remark);
    }

    public void remandUncheckOrderFailurePIN(Device device, BoliweiCtrlResponseParam boliweiCtrlResponseParam, String ctrlNumber) {
        log.info("【Pin码换电】== 还》不校验失败 上报处理流程，设备：{},站点：{}，订单号：{},param==>{}", device.getMac(), device.getName(), ctrlNumber, JSONObject.toJSONString(boliweiCtrlResponseParam));
        OrderBase orderBase = getOrderFromCtrlNumber(ctrlNumber);
        log.info("【Pin码换电】==还》不校验 失败  订单更新之前==>{}", JSONObject.toJSONString(orderBase));
        if (Objects.isNull(orderBase)) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);

        }
        OrderBase updateOrderBase = new OrderBase();
        updateOrderBase.setOrderNo(orderBase.getOrderNo());
        String batterySn = boliweiCtrlResponseParam.getSn();
        String batteryCurSn = boliweiCtrlResponseParam.getCursn();
        log.info("【Pin码换电】归还不校验失败 ==>当前读取到的电池条码：{},需归还电池条码：{}", batteryCurSn, batterySn);
        if (Objects.nonNull(batterySn) && !"null".equals(batterySn)) {
            if (Objects.nonNull(orderBase.getBatterySn())) {
                if (!orderBase.getBatterySn().equals(batterySn)) {
                    orderBase.setBarSnReturn(batterySn);
                }
            }

        }
        Integer cabinetIndex = boliweiCtrlResponseParam.getIndex();
        String resultType = boliweiCtrlResponseParam.getType();
        updateOrderBase.setAbnormalReason(Integer.valueOf(resultType));
        String remark = cabinetIndex + "号仓门 " + OrderAbnormalReason.orderAbnormalReasonDescription(Integer.valueOf(resultType)) + " 插入电池条码：" + batteryCurSn;
        updateOrderBase.setRemark(remark);
        updateOrderBase.setReturnCabinetIndex(cabinetIndex);
        updateOrderBase.setReturnCabinetMac(device.getMac());
        updateOrderBase.setReturnCabinetName(device.getName());
        updateOrderBase.setReturnTime(new Date());
        updateOrderBase.setUtime(new Date());
        String originCommand = orderBase.getCommand();
        String commandRecord = orderBaseService.recordAbnormalReason(BoliweiCtrlAParam.CTRL_TYPE_REMAND, device.getMac(), cabinetIndex, Integer.valueOf(resultType), originCommand, false);
        updateOrderBase.setCommand(commandRecord);
        log.info("【Pin码换电】==还》不校验 失败  订单更新内容==>{}", JSONObject.toJSONString(orderBase));
        orderBaseService.updateById(updateOrderBase);
        //redisService.deleteCacheCabinetCtrlUser(device.getMac());

    }

    public CabinetReportBatDto initCabinetReportBatteryDto(String orderNo, String cabinetMac, Integer cabinetIndex, String barCode, Integer batteryStatus, String remark) {
        BatteryUpdateDto batteryUpdateDto = new BatteryUpdateDto();
        List<BatteryUpdateDto> mBatUpdateDtoList = new ArrayList<>();
        batteryUpdateDto.setCabinetIndex(cabinetIndex);
        batteryUpdateDto.setBarCode(barCode);
        batteryUpdateDto.setOrderNo(orderNo);
        batteryUpdateDto.setBatteryStatus(batteryStatus);
        batteryUpdateDto.setRemark(remark);
        mBatUpdateDtoList.add(batteryUpdateDto);
        CabinetReportBatDto cabinetReportBatDto = new CabinetReportBatDto();
        cabinetReportBatDto.setCabinetMac(cabinetMac);
        cabinetReportBatDto.setBatteryUpdateDtoList(mBatUpdateDtoList);

        return cabinetReportBatDto;
    }

    @Async(value = "threadPoolTaskExecutor")
    public void commintBatteryWarehouse(CabinetReportBatDto cabinetReportBatDto) {
        List<BatteryUpdateDto> batteryUpdateDtoList = cabinetReportBatDto.getBatteryUpdateDtoList();
        logger.info("restTemplatePost=batteryUpdateDtoList.size=begin=" + batteryUpdateDtoList.size());

        if (batteryUpdateDtoList.size() == 0) {
            return;
        }
        batteryService.updateBatteryStatus(cabinetReportBatDto);

    }


    /**
     * 控制柜子单元仓的充电和停止充电的功能
     * Micheal.chen add 2019-06-26
     *
     * @param cabinetDevice
     */
    public boolean controlCabinetDoorStopCharging(Device cabinetDevice, CtrlDoorChargeParam ctrlDoorChargeParam) {
        BoliweiCabinetProtocol protocol = new BoliweiCabinetProtocol(BoliweiCabinetProtocol.OP_CONFIG_A);
        String data = new Gson().toJson(ctrlDoorChargeParam);
        logger.warn("禁充电：{}", data);
        String encryptdatarParamStr = AesCBCEncryptUtils.encrypt(AesCBCEncryptUtils.KEY, AesCBCEncryptUtils.INITVECTOR, data);
        protocol.setCrypt_conent(encryptdatarParamStr);
        protocol.setTs(System.currentTimeMillis() + "");
        data = new Gson().toJson(protocol);
        logger.warn("控制充电指令下发：{}", data);
        boolean success = DeviceControlAPI.remoteControlRaw(SpecialProduct.BOLIWEI_CABINET_PK, cabinetDevice.getGizDid(), data, null);

        return success;
    }

    /**
     * 下发禁用仓门
     * fuzball add 2019-7-4
     *
     * @param device
     */
    public boolean sendDisenbleCabinetDoors(Device device, BoliweiCtrlDoorStateRParam boliweiCtrlDoorStateRParam) {
        BoliweiCabinetProtocol protocol = new BoliweiCabinetProtocol(BoliweiCabinetProtocol.OP_CONFIG_A);
        String data = JSONObject.toJSONString(boliweiCtrlDoorStateRParam);
        logger.warn("禁仓：{}", data);
        String encryptdatarParamStr = AesCBCEncryptUtils.encrypt(AesCBCEncryptUtils.KEY, AesCBCEncryptUtils.INITVECTOR, data);
        protocol.setCrypt_conent(encryptdatarParamStr);
        protocol.setTs(System.currentTimeMillis() + "");
        data = new Gson().toJson(protocol);
        logger.warn("控制禁用仓门指令下发：{}", data);
        boolean success = DeviceControlAPI.remoteControlRaw(SpecialProduct.BOLIWEI_CABINET_PK, device.getGizDid(), data, null);
        return success;
    }

    /**
     * 整柜指令下发查询
     * fuzball add 2019-7-4
     *
     * @param device
     */
    public void sendFindCabinetDoors(Device device) {
        BoliweiCabinetProtocol protocol = new BoliweiCabinetProtocol(BoliweiCabinetProtocol.OP_STATE_A);
        long sendTime = System.currentTimeMillis();
        protocol.setTs(Long.toString(sendTime));
        String data = JSONObject.toJSONString(protocol);
        log.info("【预警】给设备{}发送{},查询整柜情况", device.getMac(), data);
        if (!DeviceControlAPI.remoteControlRaw(SpecialProduct.BOLIWEI_CABINET_PK, device.getGizDid(), data, null)) {
            log.info("【预警】给设备{}发送{}，云端返回失败！！！", device.getMac(), data);
            LeaseException.throwSystemException(LeaseExceEnums.SEND_CMD_FAIL);
        }
    }

    /**
     * 控制柜子出电池电量的阀值
     * Micheal.chen add 2019-07-02
     *
     * @param cabinetBorrowBatteryValue
     */
    public ConfigBorrowBatteryValueResult configCabinetBorrowBatteryValue(CabinetBorrowBatteryValue cabinetBorrowBatteryValue) {

        ConfigBorrowBatteryValueResult configBorrowBatteryValueResult = new ConfigBorrowBatteryValueResult();
        List<BorrowBatteryValueDto> resultList = new ArrayList<>();

        List<String> cabinetMacList = cabinetBorrowBatteryValue.getCabinetMacList();

        CtrlDeviceCabinetOutBatteryParam cabinetOutBatteryParam = cabinetBorrowBatteryValue.getCabinetOutBatteryParam();
        Integer out_bar_value = cabinetOutBatteryParam.getValue();
        String data = new Gson().toJson(cabinetOutBatteryParam);
        BoliweiCabinetProtocol protocol = new BoliweiCabinetProtocol(BoliweiCabinetProtocol.OP_CONFIG_A);
        String encryptdatarParamStr = AesCBCEncryptUtils.encrypt(AesCBCEncryptUtils.KEY, AesCBCEncryptUtils.INITVECTOR, data);
        protocol.setCrypt_conent(encryptdatarParamStr);
        protocol.setTs(System.currentTimeMillis() + "");
        data = new Gson().toJson(protocol);
        if (Objects.isNull(cabinetMacList)) {
            List<Device> cabinetList = deviceService.getAllOnLineCabinetDevice();
            String finalData = data;
            cabinetList.forEach(device -> {
                BorrowBatteryValueDto borrowBatteryValueDto = new BorrowBatteryValueDto();
                if (Objects.nonNull(device.getBorrowBarValue())) {
                    if (device.getBorrowBarValue().equals(out_bar_value)) {
                        borrowBatteryValueDto.setMac(device.getMac());
                        borrowBatteryValueDto.setResultDesc("请勿重复设置");
                        resultList.add(borrowBatteryValueDto);
                        return;
                    }
                }

                if (device.getVersion().contains("android")) {
                    RemoteControllerAndrCabinetDto remoteControllerAndrCabinetDto = new RemoteControllerAndrCabinetDto();
                    remoteControllerAndrCabinetDto.setCabinetAndrProtocolType(CabinetAndrProtocolType.OUT_BATTERY_THRESHOLD.getType());
                    remoteControllerAndrCabinetDto.setCabinetAndrProtocolFrom(CabinetAndrProtocolFrom.BACKEND_JS.getType());
                    CabinetInfoConfig cabinetInfoConfig = new CabinetInfoConfig();
                    cabinetInfoConfig.setOut_battery_threshold(out_bar_value);
                    cabinetInfoConfig.setIs_config_out_bar_value(true);
                    remoteControllerAndrCabinetDto.setCabinetInfoConfig(cabinetInfoConfig);

                    boolean result = remoteControllerAndrCabinet(device, remoteControllerAndrCabinetDto);
                    if (result) {
                        borrowBatteryValueDto.setMac(device.getMac());
                        borrowBatteryValueDto.setResultDesc("设置成功");
                        resultList.add(borrowBatteryValueDto);
                    } else {
                        borrowBatteryValueDto.setMac(device.getMac());
                        borrowBatteryValueDto.setResultDesc("设置失败");
                        resultList.add(borrowBatteryValueDto);
                    }

                } else {
                    boolean result = DeviceControlAPI.remoteControlRaw(SpecialProduct.BOLIWEI_CABINET_PK, device.getGizDid(), finalData, null);
                    if (result) {
                        borrowBatteryValueDto.setMac(device.getMac());
                        borrowBatteryValueDto.setResultDesc("设置成功");
                        resultList.add(borrowBatteryValueDto);
                    } else {
                        borrowBatteryValueDto.setMac(device.getMac());
                        borrowBatteryValueDto.setResultDesc("设置失败");
                        resultList.add(borrowBatteryValueDto);
                    }

                    DeviceCommandLogDto log = new DeviceCommandLogDto();
                    Date nowDate = new Date();
                    log.setCabinetMac(device.getMac());
                    log.setCtime(nowDate);
                    log.setCabinetType(1);
                    log.setFrom(CabinetAndrProtocolFrom.BACKEND_JS.getType());
                    log.setOrderType("下发电池电量阀值");
                    log.setDataInfo(finalData);
                    cabinetControlLogUtil.cabinetControlLog(log);

                }
            });


        } else {
            for (int i = 0; i < cabinetMacList.size(); i++) {
                String mac = cabinetMacList.get(i);
                Device device = deviceService.getDeviceByMac(mac);
                BorrowBatteryValueDto borrowBatteryValueDto = new BorrowBatteryValueDto();

                if (Objects.nonNull(device.getBorrowBarValue())) {
                    if (device.getBorrowBarValue().equals(out_bar_value)) {
                        borrowBatteryValueDto.setMac(device.getMac());
                        borrowBatteryValueDto.setResultDesc("请勿重复设置");
                        resultList.add(borrowBatteryValueDto);
                        continue;
                    }
                }

                if (device.getVersion().contains("android")) {
                    RemoteControllerAndrCabinetDto remoteControllerAndrCabinetDto = new RemoteControllerAndrCabinetDto();
                    remoteControllerAndrCabinetDto.setCabinetAndrProtocolType(CabinetAndrProtocolType.OUT_BATTERY_THRESHOLD.getType());
                    remoteControllerAndrCabinetDto.setCabinetAndrProtocolFrom(CabinetAndrProtocolFrom.BACKEND_JS.getType());
                    CabinetInfoConfig cabinetInfoConfig = new CabinetInfoConfig();
                    cabinetInfoConfig.setOut_battery_threshold(out_bar_value);
                    cabinetInfoConfig.setIs_config_out_bar_value(true);
                    remoteControllerAndrCabinetDto.setCabinetInfoConfig(cabinetInfoConfig);
                    boolean result = remoteControllerAndrCabinet(device, remoteControllerAndrCabinetDto);
                    if (result) {
                        borrowBatteryValueDto.setMac(device.getMac());
                        borrowBatteryValueDto.setResultDesc("设置成功");
                        resultList.add(borrowBatteryValueDto);
                    } else {
                        borrowBatteryValueDto.setMac(device.getMac());
                        borrowBatteryValueDto.setResultDesc("设置失败");
                        resultList.add(borrowBatteryValueDto);
                    }
                } else {
                    boolean result = DeviceControlAPI.remoteControlRaw(SpecialProduct.BOLIWEI_CABINET_PK, device.getGizDid(), data, null);
                    if (result) {
                        borrowBatteryValueDto.setMac(device.getMac());
                        borrowBatteryValueDto.setResultDesc("设置成功");
                        resultList.add(borrowBatteryValueDto);
                    } else {
                        borrowBatteryValueDto.setMac(device.getMac());
                        borrowBatteryValueDto.setResultDesc("设置失败");
                        resultList.add(borrowBatteryValueDto);
                    }
                }

            }
        }
        configBorrowBatteryValueResult.setResultList(resultList);
        return configBorrowBatteryValueResult;
    }

    /**
     * 封装美团换电成功监听
     * @param boliweiCtrlStateDto
     * @param orderNo
     */
    public void meiTuanPush(BoliweiCtrlStateDto boliweiCtrlStateDto,String orderNo, String batterySn){
        if(!boliweiCtrlStateDto.getNext()){
            logger.info("-------------美团回调1---------");
            MeiTuanExchangeDto meiTuanExchangeDto = new MeiTuanExchangeDto();
            meiTuanExchangeDto.setOrderNo(orderNo);
            meiTuanExchangeDto.setNext(boliweiCtrlStateDto.getNext());
            meiTuanExchangeDto.setState(boliweiCtrlStateDto.getState());
            meiTuanExchangeDto.setMsg(boliweiCtrlStateDto.getMsg());
            meiTuanExchangeDto.setBatterySn(batterySn);
            MeiTuanChangeEvent meiTuanChangeEvent = new MeiTuanChangeEvent(meiTuanExchangeDto);
            applicationEventPublisher.publishEvent(meiTuanChangeEvent);
        }
    }



}
