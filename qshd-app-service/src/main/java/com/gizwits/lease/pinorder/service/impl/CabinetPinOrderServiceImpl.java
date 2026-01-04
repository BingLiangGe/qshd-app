package com.gizwits.lease.pinorder.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.lease.app.utils.LeaseUtil;
import com.gizwits.lease.boliwei.qshd.BoliweiCtrlResponseParam;
import com.gizwits.lease.cabinet.enums.CabinetAndrProtocolFrom;
import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.constant.TradeOrderType;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.event.DevicePinStatus;
import com.gizwits.lease.device.service.BatteryLossRecordService;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.enums.CommandLogType;
import com.gizwits.lease.enums.OrderAbnormalReason;
import com.gizwits.lease.enums.OrderType;
import com.gizwits.lease.enums.PinKeyExChangeType;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.order.dto.OrderQueryDto;
import com.gizwits.lease.order.dto.WXOrderListDto;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.service.IOrderBaseCommandLogService;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.pinkey.entity.CabinetPinKey;
import com.gizwits.lease.pinkey.service.CabinetPinKeyService;
import com.gizwits.lease.pinorder.dao.CabinetPinOrderDao;
import com.gizwits.lease.pinorder.entity.CabinetPinOrder;
import com.gizwits.lease.pinorder.entity.dto.*;
import com.gizwits.lease.pinorder.service.CabinetPinOrderService;
import com.gizwits.lease.pinorder.service.CabinetPinOrderServiceAsync;
import com.gizwits.lease.redis.RedisService;
import com.google.gson.Gson;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.Date;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author micheal
 * @since 2018-12-05
 */
@Slf4j
@Service
public class CabinetPinOrderServiceImpl extends ServiceImpl<CabinetPinOrderDao, CabinetPinOrder> implements CabinetPinOrderService {

    Logger logger = LoggerFactory.getLogger(CabinetPinOrderServiceImpl.class);

    @Autowired
    private OrderBaseService orderBaseService;

    @Autowired
    private CabinetPinOrderDao cabinetPinOrderDao;

    @Autowired
    private RedisService redisService;

    @Autowired
    private CabinetPinKeyService cabinetPinKeyService;

    @Autowired
    DeviceService deviceService;

    @Autowired
    CabinetPinOrderServiceAsync cabinetPinOrderServiceAsync;

    @Autowired
    private BatteryLossRecordService batteryLossRecordService;
    @Autowired
    private IOrderBaseCommandLogService orderlogService;

    @Override
    public CheckPinOrderBarSnDto getCabinetPinOrderByMacAndKey(String cabinetMac, Integer pinKey) {
        cabinetMac = cabinetMac.toLowerCase();
        logger.info("Pin码换电，电池的sn码校验=cabinetMac=" + cabinetMac + "pinKey=" + pinKey);

        EntityWrapper<CabinetPinKey> wrapper = new EntityWrapper<>();
        wrapper.eq("cabinet_mac", cabinetMac).eq("pinkey", pinKey).orderBy("ctime", false).last("limit 1");
        CabinetPinKey cabinetPinKey = cabinetPinKeyService.selectOne(wrapper);
        //取用户id
        EntityWrapper<CabinetPinOrder> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("cabinet_mac",cabinetMac)
                .eq("pinkey", pinKey)
                .eq("pin_status", DevicePinStatus.ALREADYUSED.getCode())
                .last("limit 1");

        CabinetPinOrder currentCabinetPinOrder=  selectOne(entityWrapper);
        if(ParamUtil.isNullOrEmptyOrZero(currentCabinetPinOrder)){
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_CABINET_PIN_ORDER_NOT_FOUND);
        }
        if (Objects.nonNull( cabinetPinKey)){
            cabinetPinKey.setStatus(DevicePinStatus.CONSUMED.getCode());
            cabinetPinKey.setUtime(new Date ());
            cabinetPinKey.updateById();//更新为已消费
            boolean isok =redisService.deleteUserOrderPinKeyCache(cabinetPinKey.getCabinetMac(),currentCabinetPinOrder.getOrderNo(), cabinetPinKey.getUserId() + "");
            if(!isok) {
                //TODO 兼容双电删除失败的情况,可能为旧流程未删除
                redisService.deleteUserCabinetPinKeyCache(cabinetPinKey.getCabinetMac(), cabinetPinKey.getUserId() + "");
            }

            logger.info ("更新柜子:{}的pin 码:{}为已消费",cabinetMac,pinKey);
        }



        currentCabinetPinOrder.setIsOnline(true);
        currentCabinetPinOrder.setUtime(new Date());
        int userId = currentCabinetPinOrder.getUserId();
        //取order_base的order_no、bar_sn
        CheckPinOrderBarSnDto deviceBatteryResDto = new CheckPinOrderBarSnDto();
        EntityWrapper<OrderBase> orderBaseEntityW = new EntityWrapper<>();
        orderBaseEntityW.eq("user_id",userId)
                .eq("order_status", OrderStatus.USING.getCode())
                .orderBy("ctime", true).last("limit 1");//修改为时间顺序查询
        if(Objects.nonNull(currentCabinetPinOrder.getBindOrderNo())){
            //如果绑定了指定订单号，则查询指定订单
            orderBaseEntityW.eq("order_no",currentCabinetPinOrder.getBindOrderNo());
            logger.warn("Pinkey绑定订单号为：{}",currentCabinetPinOrder.getBindOrderNo());
        }
        OrderBase  usingOrder =  orderBaseService.selectOne(orderBaseEntityW);
        if(ParamUtil.isNullOrEmptyOrZero(usingOrder)){
            logger.error("用户{}无使用中的订单",userId);
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
        }
        log.info("PIN码校验==》当前用户使用中的订单==》{}", JSONObject.toJSONString(usingOrder));
        //判断是否要下发不校验
        //从时间维度查询当前pinkey 之前的时间段是否存在已经领用且未冲销的pinkey 记录，
        //如果存在的时候在查询pinkey 的之前的时间是否存在已经冲销的pin 码记录
        Integer isCheck = PinKeyExChangeType.CHECK_PINKEY.getCode();
        EntityWrapper<CabinetPinOrder> cabinetPinKeyEntityWrapper = new EntityWrapper<>();
        cabinetPinKeyEntityWrapper.eq("user_id", userId)
                .isNotNull ("pinkey")
                .isNull ("qrcode_type")
                .lt("ctime", currentCabinetPinOrder.getCtime())
                .orderBy("ctime", false)
                .last("limit 1");
        CabinetPinOrder Last_PinOrder = selectOne(cabinetPinKeyEntityWrapper);//查询上一条pinOrder
        log.info("PIN码校验==》查询上一条PinOrder结果==》{}", JSONObject.toJSONString(Last_PinOrder));
//        // 0 离线 1 在线 用户扫码的柜子是一个离线的柜子则不需要进行校验电池sn
        if (Objects.nonNull(Last_PinOrder)) {
            if (DevicePinStatus.ALREADYUSED.getCode().equals (Last_PinOrder.getPinStatus())&&!Last_PinOrder.getIsOnline()) {
                isCheck = PinKeyExChangeType.UNCHECK_PINKEY.getCode();
            }else if ( Last_PinOrder.getCtime ().after (usingOrder.getCtime ())&&!Last_PinOrder.getIsOnline()){
                isCheck = PinKeyExChangeType.UNCHECK_PINKEY.getCode();
            }
        }

        deviceBatteryResDto.setOrderNo(usingOrder.getOrderNo());
        deviceBatteryResDto.setBarSn(usingOrder.getBatterySn());
        deviceBatteryResDto.setIsUncheck(isCheck);
        currentCabinetPinOrder.updateById();//更新pinOrder 记录为在线同步
        String message = "下发 PIN码校验结果：" + JSONObject.toJSONString(deviceBatteryResDto);
        orderlogService.savaCommandLog(usingOrder.getOrderNo(), CommandLogType.PIN_CHECKING.getDesc(), cabinetMac, null,
                usingOrder.getBatterySn(), Integer.valueOf(CommandLogType.PIN_CHECKING.getType()), null, message, JSONObject.toJSONString(deviceBatteryResDto),null,
                CabinetAndrProtocolFrom.SERVER.getType());


        return deviceBatteryResDto;
    }

    @Override
    public void reportPinOrderListResult(CabinetPinOrderListDto cabinetPinOrderListDto) {
//        String paramJson = AesCBCEncryptUtils.decrypt(AesCBCEncryptUtils.KEY, AesCBCEncryptUtils.INITVECTOR, data);
//        CabinetPinOrderListDto cabinetPinOrderListDto = JSONObject.parseObject(jsonObject.toString(), CabinetPinOrderListDto.class);
        if (Objects.isNull(cabinetPinOrderListDto)){
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_CABINET_POST_PARAM_ERROR);
        }

        Device cabinetDevice= deviceService.getDeviceByMac(cabinetPinOrderListDto.getCabinetMac().toLowerCase());
        if (Objects.isNull(cabinetDevice)){
            log.error("查询不到柜子设备cabinet mac="+cabinetPinOrderListDto.getCabinetMac());
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_CABINET_NOT_FOUND);
        }

        String cabinetMac = cabinetPinOrderListDto.getCabinetMac(); //得到柜子mac
        List<CabinetPinOrderDto> cabinetPinOrderDtoList = cabinetPinOrderListDto.getCabinetPinOrders();
        List<CabinetPinOrder> updatePinOrderList = new ArrayList<>();
        List<CabinetPinOrder> newPinOrderList = new ArrayList<>();
        List<CabinetPinKey> updatePinKeys = new ArrayList<>();
        for(CabinetPinOrderDto cabinetPinOrderDto : cabinetPinOrderDtoList){
            CabinetPinOrder cabinetPinOrder =getCabinetPinOrder(cabinetMac,cabinetPinOrderDto.getPinkey());

            if (Objects.isNull (cabinetPinOrder)){
                cabinetPinOrder=getCabinetPinOrderByOrderNo (cabinetMac,cabinetPinOrderDto.getOutOrderNo ());
            }

            if (Objects.isNull (cabinetPinOrder)){
                cabinetPinOrder  =getConsumedCabinetPinOrder (cabinetMac,cabinetPinOrderDto.getPinkey());
            }

            if (Objects.nonNull(cabinetPinOrder)){
                logger.info ("离线pin码换电操作记录cabinetPinOrderDto="+new Gson ().toJson (cabinetPinOrderDto));
                logger.info("更新pin码{}订单{},归还仓门{}归还电池{}归还状态{}", cabinetPinOrderDto.getPinkey(), cabinetPinOrder.getOrderNo(), cabinetPinOrderDto.getInIdx(), cabinetPinOrderDto.getInBarSn(), cabinetPinOrderDto.getInOrderStatus());
                logger.info ("更新pin码{}借出仓{}，借出电池条码{},借出状态{}",cabinetPinOrderDto.getPinkey(),cabinetPinOrderDto.getOutIdx(), cabinetPinOrderDto.getOutBarSn(), cabinetPinOrderDto.getOutOrderStatus());
                CabinetPinOrder updateCabinetPinOrder = new CabinetPinOrder();
                updateCabinetPinOrder.setId(cabinetPinOrder.getId());
                updateCabinetPinOrder.setUtime(new Date());
                updateCabinetPinOrder.setOrderNo(cabinetPinOrder.getOrderNo());
                updateCabinetPinOrder.setInBarSn(cabinetPinOrderDto.getInBarSn());
                updateCabinetPinOrder.setInIdx(cabinetPinOrderDto.getInIdx());
                updateCabinetPinOrder.setOutBarSn(cabinetPinOrderDto.getOutBarSn());
                updateCabinetPinOrder.setOutIdx(cabinetPinOrderDto.getOutIdx());
                updateCabinetPinOrder.setCabinetName(cabinetDevice.getName());
                updateCabinetPinOrder.setPinStatus(DevicePinStatus.CONSUMED.getCode());
                updateCabinetPinOrder.setInOrderStatus(cabinetPinOrderDto.getInOrderStatus());
                updateCabinetPinOrder.setOutOrderStatus(cabinetPinOrderDto.getOutOrderStatus());
                String returnRemark ="";
                if (Objects.nonNull(cabinetPinOrderDto.getInOrderStatus())){
                    if (0!=cabinetPinOrderDto.getInOrderStatus()){
                        returnRemark =OrderAbnormalReason.orderAbnormalReasonDescription(cabinetPinOrderDto.getInOrderStatus());
                    }

                }

                String borrowRemark = "";
                if (Objects.nonNull(cabinetPinOrderDto.getOutOrderStatus())){
                    if (0!=cabinetPinOrderDto.getOutOrderStatus()){
                        borrowRemark = OrderAbnormalReason.orderAbnormalReasonDescription(cabinetPinOrderDto.getOutOrderStatus());
                    }

                }


                updateCabinetPinOrder.setRemark(returnRemark);
                SimpleDateFormat sf=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                Date nowDate = new Date ();
                if (Objects.nonNull(cabinetPinOrderDto.getInOrderNo())&&!"null".equals(cabinetPinOrderDto.getInOrderNo())){
                    OrderBase orderbase = orderBaseService.getOrderBaseByOrderNo(cabinetPinOrderDto.getInOrderNo());
                    if (Objects.nonNull(orderbase)) {
                        OrderBase remandOrderBaseUpdate = new OrderBase();
                        remandOrderBaseUpdate.setOrderNo(orderbase.getOrderNo());
                        if (Objects.nonNull (cabinetPinOrderDto.getInBarSn())){
                            if (!cabinetPinOrderDto.getInBarSn().equals(orderbase.getBatterySn ())) {
                                remandOrderBaseUpdate.setBarSnReturn(cabinetPinOrderDto.getInBarSn());
                            }
                        }

                        remandOrderBaseUpdate.setReturnCabinetIndex(cabinetPinOrderDto.getInIdx());
                        remandOrderBaseUpdate.setReturnCabinetMac(cabinetMac);
                        remandOrderBaseUpdate.setReturnCabinetName (cabinetDevice.getName ());
                        if (Objects.nonNull(cabinetPinOrderDto.getInOrderStatus())) {
                            String orderBaseRemark = orderbase.getRemark();
                            remandOrderBaseUpdate.setRemark(orderBaseRemark + "--" + returnRemark);
                        }
                        if (OrderStatus.FINISH.getCode() != orderbase.getOrderStatus()) {
                            if (OrderAbnormalReason.SUCCESS_REMAND.getCode ().equals (cabinetPinOrderDto.getInOrderStatus ())){
                                remandOrderBaseUpdate.setOrderStatus(OrderStatus.FINISH.getCode());
                            }

                        }
                        updateCabinetPinOrder.setRemandOrderNo(cabinetPinOrderDto.getInOrderNo());

                        String commandProgress = orderbase.getCommand ();
                        String returnOrderAbnormalReasonStr="";
                        OrderAbnormalReason orderAbnormalReason =OrderAbnormalReason.get (cabinetPinOrderDto.getInOrderStatus ());
                        if (Objects.nonNull (orderAbnormalReason)){
                            returnOrderAbnormalReasonStr =  orderAbnormalReason.getDescription ();
                        }else{
                            returnOrderAbnormalReasonStr="柜子上报状态码错误:"+cabinetPinOrderDto.getInOrderStatus ();
                        }
                        String newCommandProgress =commandProgress+"--离线缓存pin码还结果:上报时间:"+sf.format (nowDate)+";站点:"+cabinetDevice.getMac ()+"条码:"+cabinetPinOrderDto.getInBarSn()+"仓门:"+cabinetPinOrderDto.getInIdx ()+"状态:"+returnOrderAbnormalReasonStr;

                        if (newCommandProgress.length()>=600){
                            newCommandProgress=  newCommandProgress.substring(newCommandProgress.length()-600,newCommandProgress.length());
                        }
                        remandOrderBaseUpdate.setCommand (newCommandProgress);

                        //还电池计算订单时长，set
                        Double rentalDuration = batteryLossRecordService.getRentalDuration(orderbase);
                        remandOrderBaseUpdate.setRentalDuration(rentalDuration);
                        remandOrderBaseUpdate.setUtime (new Date ());
                        orderBaseService.updateById(remandOrderBaseUpdate);
                        updateCabinetPinOrder.setIsOnline(false);


                    } else {
                        updateCabinetPinOrder.setIsOnline(false);
                    }
                }
                if (Objects.nonNull(cabinetPinOrderDto.getOutOrderNo())&&!"null".equals(cabinetPinOrderDto.getOutOrderNo())){
                    updateCabinetPinOrder.setOrderNo(cabinetPinOrderDto.getOutOrderNo());
                    OrderBase  orderbase= orderBaseService.getOrderBaseByOrderNo(cabinetPinOrderDto.getOutOrderNo());
                    if (Objects.nonNull(orderbase)){
                        OrderBase borrowOrderBaseUpdate = new OrderBase();
                            borrowOrderBaseUpdate.setOrderNo(orderbase.getOrderNo());
                            borrowOrderBaseUpdate.setBatterySn(cabinetPinOrderDto.getOutBarSn());
                            borrowOrderBaseUpdate.setRentalCabinetMac(cabinetMac);
                            borrowOrderBaseUpdate.setRentalCabinetIndex(cabinetPinOrderDto.getOutIdx());

                            borrowOrderBaseUpdate.setRemark(borrowRemark);

                        String commandProgress = orderbase.getCommand ();
                        String borrowOrderAbnormalReasonStr="";
                        OrderAbnormalReason orderAbnormalReason =OrderAbnormalReason.get (cabinetPinOrderDto.getOutOrderStatus ());
                        if (Objects.nonNull (orderAbnormalReason)){
                            borrowOrderAbnormalReasonStr =  orderAbnormalReason.getDescription ();
                        }else{
                            borrowOrderAbnormalReasonStr="柜子上报状态码错误:"+cabinetPinOrderDto.getOutOrderStatus ();
                        }

                        String newCommandProgress =commandProgress+"--离线缓存pin码借结果:上报时间:"+sf.format (nowDate)+";站点:"+cabinetDevice.getMac ()+";条码:"+cabinetPinOrderDto.getOutBarSn ()+";仓门:"+cabinetPinOrderDto.getOutIdx ()+";状态:"+borrowOrderAbnormalReasonStr;

                        if (newCommandProgress.length()>=600){
                            newCommandProgress=  newCommandProgress.substring(newCommandProgress.length()-600,newCommandProgress.length());
                        }
                        borrowOrderBaseUpdate.setCommand (newCommandProgress);

                            if (OrderStatus.FINISH.getCode()!=orderbase.getOrderStatus()){
                                borrowOrderBaseUpdate.setOrderStatus(OrderStatus.USING.getCode());
                            }
                            orderBaseService.updateById(borrowOrderBaseUpdate);
                    }else{
                        updateCabinetPinOrder.setIsOnline(false);
                    }
                }
                updateCabinetPinOrder.setIsOnline(false);
                updatePinOrderList.add(updateCabinetPinOrder);

            }else {

                CabinetPinOrder newCabinetPinOrder = new CabinetPinOrder();
                newCabinetPinOrder.setCtime(new Date());
                newCabinetPinOrder.setUtime(new Date());
                newCabinetPinOrder.setOrderNo(LeaseUtil.generateOrderNo(TradeOrderType.CONSUME.getCode()));
                newCabinetPinOrder.setInBarSn(cabinetPinOrderDto.getInBarSn());
                newCabinetPinOrder.setInIdx(cabinetPinOrderDto.getInIdx());
                newCabinetPinOrder.setOutBarSn(cabinetPinOrderDto.getOutBarSn());
                newCabinetPinOrder.setOutIdx(cabinetPinOrderDto.getOutIdx());
                newCabinetPinOrder.setPinkey(cabinetPinOrderDto.getPinkey());
                newCabinetPinOrder.setCabinetName(cabinetDevice.getName());
                newCabinetPinOrder.setInOrderStatus(cabinetPinOrderDto.getInOrderStatus());
                newCabinetPinOrder.setOutOrderStatus(cabinetPinOrderDto.getOutOrderStatus());
                newCabinetPinOrder.setPinStatus(DevicePinStatus.CONSUMED.getCode());
                newCabinetPinOrder.setIsOnline(false);
                String remark ="";
                if (Objects.nonNull(cabinetPinOrderDto.getInOrderStatus())){
                    remark =OrderAbnormalReason.orderAbnormalReasonDescription(cabinetPinOrderDto.getInOrderStatus());
                }

                if (Objects.nonNull(cabinetPinOrderDto.getOutOrderStatus())){
                    remark = remark +"--"+OrderAbnormalReason.orderAbnormalReasonDescription(cabinetPinOrderDto.getOutOrderStatus());
                }
                newCabinetPinOrder.setRemark(remark);
                newPinOrderList.add(newCabinetPinOrder);

            }



            CabinetPinKey cabinetPinKey = cabinetPinKeyService.getCabinetPinKey(cabinetDevice.getMac(),cabinetPinOrderDto.getPinkey());
            if (Objects.nonNull(cabinetPinKey)){
                CabinetPinKey updateCabinetPinKey = new CabinetPinKey();
                updateCabinetPinKey.setId(cabinetPinKey.getId());
                updateCabinetPinKey.setStatus(DevicePinStatus.CONSUMED.getCode());
                updatePinKeys.add(updateCabinetPinKey);


            }
        }

        if (updatePinOrderList.size()>0){
            updateBatchById(updatePinOrderList);
            log.info("更新pin订单状态成功");
        }

        if (newPinOrderList.size()>0){
            cabinetPinOrderServiceAsync.savePinOrderList(newPinOrderList);
            log.info("插入pin订单成功");
        }

        if (updatePinKeys.size()>0){
            cabinetPinKeyService.updateBatchById(updatePinKeys);
            log.info("修改pinKey码状态为【已消费】成功");
        }

    }


    @Override
    public CabinetPinOrder getCabinetPinOrder(String cabinetMac, Integer pinKey) {
        EntityWrapper<CabinetPinOrder> selectWrapper = new EntityWrapper<>();
        selectWrapper.eq("cabinet_mac",cabinetMac)
                    .eq("pinkey",pinKey)
                    .eq("pin_status", DevicePinStatus.ALREADYUSED.getCode())
                    .orderBy ("ctime",false);
        CabinetPinOrder cabinetPinOrder =   selectOne(selectWrapper);
        return cabinetPinOrder;
    }

    /**
     * 获取已经消费的pin 码订单记录
     * @param cabinetMac
     * @param pinKey
     * @return
     */
    @Override
    public CabinetPinOrder getConsumedCabinetPinOrder(String cabinetMac, Integer pinKey) {
        EntityWrapper<CabinetPinOrder> selectWrapper = new EntityWrapper<> ( );
        selectWrapper.eq ("cabinet_mac", cabinetMac)
                .eq ("pinkey", pinKey)
                .eq ("pin_status", DevicePinStatus.CONSUMED.getCode ( ))
                .orderBy ("ctime",false);
        CabinetPinOrder cabinetPinOrder = selectOne (selectWrapper);
        return cabinetPinOrder;
    }
    public CabinetPinOrder getCabinetPinOrderByOrderNo(String cabinetMac,String borrowNo) {
            EntityWrapper<CabinetPinOrder> selectWrapper = new EntityWrapper<>();
            selectWrapper.eq("cabinet_mac",cabinetMac)
                    .eq("order_no",borrowNo)
                    .orderBy ("ctime",false);
            CabinetPinOrder cabinetPinOrder =   selectOne(selectWrapper);
            return cabinetPinOrder;
    }

//    @Override
//    public CabinetPinOrder getUserLastCabinetPinOrderByUserId(Integer user_id) {
//
//            EntityWrapper<CabinetPinOrder> wrapper = new EntityWrapper<>();
//            wrapper.eq("user_id",user_id)
//                    .eq("pin_status",DevicePinStatus.ALREADYUSED.getCode())
//                    .orderBy("id",false)
//                    .last( "limit 1");
//        CabinetPinOrder cabinetPinOrder = selectOne(wrapper);
//
//        return cabinetPinOrder;
//    }


    /**
     * orderType; //0 pin 码，1 二维码
     * @param pageable
     * @return
     */
    @Override
    public Page<PinOrderListPageDto> getPinOrderListPage(Pageable<PinOrderQueryDto> pageable) {
        PinOrderQueryDto pinOrderQueryDto =pageable.getQuery();
        if (pageable.getCurrent() < 1) {
            pageable.setCurrent(1);
        }


        pinOrderQueryDto.setBegin((pageable.getCurrent() - 1) * pageable.getSize());
        pinOrderQueryDto.setEnd(pageable.getCurrent() * pageable.getSize());
        pinOrderQueryDto.setPagesize(pageable.getSize());
        pinOrderQueryDto.setCurrentPage(pageable.getCurrent());

        Page<PinOrderListPageDto> result = new Page<>();
         List<PinOrderListPageDto>listPage =   cabinetPinOrderDao.listPage(pinOrderQueryDto);

        for (int i = 0; i < listPage.size(); i++) {
            PinOrderListPageDto pinOrderListPageDto = listPage.get(i);

            if (Objects.nonNull(pinOrderListPageDto.getInOrderStatus())&&!"null".equals(pinOrderListPageDto.getInOrderStatus())){
                String doorTipRemand = "";
                if (pinOrderListPageDto.getInOrderStatus().equals(OrderAbnormalReason.RETURN_BATTERY_SUCCESS_NOT_CLOSE_DOOR.getCode())) {
                    doorTipRemand = pinOrderListPageDto.getInIdx() + "号";
                }
                String remarkRemand = doorTipRemand + OrderAbnormalReason.orderAbnormalReasonDescription(pinOrderListPageDto.getInOrderStatus());
                pinOrderListPageDto.setInOrderStatusStr(remarkRemand);
            }

            if (Objects.nonNull(pinOrderListPageDto.getOutOrderStatus())&&!"null".equals(pinOrderListPageDto.getOutOrderStatus())){
                String  doorTipBorrow="";
                if (pinOrderListPageDto.getOutOrderStatus().equals(OrderAbnormalReason.ERROR_BORROW_NOT_CLOSE_DOOR.getCode())){
                    doorTipBorrow =pinOrderListPageDto.getOutIdx()+"号";
                }
                String  remarkBorrow =doorTipBorrow+OrderAbnormalReason.orderAbnormalReasonDescription(pinOrderListPageDto.getOutOrderStatus());
                pinOrderListPageDto.setOutOrderStatusStr(remarkBorrow);
            }


            if (Objects.nonNull (pinOrderListPageDto.getQrCodeType ())){// 二维码
                if (pinOrderListPageDto.getQrCodeType ()==2){
                    if (pinOrderListPageDto.isOnline ()){
                        pinOrderListPageDto.setOrderTypeDesc (OrderType.QRCODE_ONLINE.getDesc ());
                    }else{
                        pinOrderListPageDto.setOrderTypeDesc (OrderType.QRCODE_OFFLINE.getDesc ());
                    }
                }
            }else{
                if (pinOrderListPageDto.isOnline ()){
                    pinOrderListPageDto.setOrderTypeDesc (OrderType.PIN_ONLINE.getDesc ());
                }else{
                    pinOrderListPageDto.setOrderTypeDesc (OrderType.PIN_OFFLINE.getDesc ());
                }
            }

        }

         result.setRecords(listPage);
        result.setTotal(cabinetPinOrderDao.getPinkeyOrderTotalSize(pinOrderQueryDto));
        result.setCurrent(pageable.getCurrent());
        return result;
    }


    /**
     * 在线PIN码换电，更新订单结果和已消费
     */
    @Override
    public void UpdatePinOrderOnlineResult(Device device, Integer pinkey, BoliweiCtrlResponseParam param, String remandOrderNo, String borrowOrderNO) {
        log.info("【更新PinOrder在线结果】=={},pinkey=>{},mac=>{},param=>{} ,归还订单号：{}，借出订单号：{}",param.getResult(), pinkey, device.getMac(), param.toString(), remandOrderNo, borrowOrderNO);
        EntityWrapper<CabinetPinKey> wrapper = new EntityWrapper<>();
        wrapper.eq("cabinet_mac", device.getMac()).eq("pinkey", pinkey).orderBy("ctime", false).last("limit 1");
        CabinetPinKey cabinetPinKey = cabinetPinKeyService.selectOne(wrapper);
        if (cabinetPinKey == null) {
            //查询为空
            log.warn("未查询到pinkey: " + pinkey);
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_CABINET_PIN_ORDER_NOT_FOUND);
        }
        //查询pinOrder   根据pin码ID 查询
        EntityWrapper<CabinetPinOrder> selectWrapper = new EntityWrapper<>();
        selectWrapper.eq("cabinet_mac", device.getMac()).eq("pin_id", cabinetPinKey.getId());
        CabinetPinOrder cabinetPinOrder = selectOne(selectWrapper);
        Date updata = new Date();
        if (cabinetPinOrder == null) {
            log.warn("未查询到pinOrder: " + pinkey);
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_CABINET_PIN_ORDER_NOT_FOUND, "未查询到pinOrder: " + pinkey);
            //case pin码生产，但是用户未领用过，误打误撞填对，则创建一个pin码订单记录
            /*cabinetPinOrder = new CabinetPinOrder();
            cabinetPinOrder.setPinId(cabinetPinKey.getId());
            cabinetPinOrder.setPinStatus(DevicePasswordStatus.ALREADYUSED.getCode());
            cabinetPinOrder.setCtime(updata);
            cabinetPinOrder.setUtime(updata);
            cabinetPinOrder.setPinkey(cabinetPinKey.getPinkey());
            cabinetPinOrder.setCabinetMac(device.getMac());
            cabinetPinOrder.setCabinetName(device.getName());*/
        }
        log.info("【更新PinOrder在线结果】 订单更新之前==>{}", JSONObject.toJSONString(cabinetPinOrder));
        String remark = "";

        switch (param.getResult()) {
            case BoliweiCtrlResponseParam.RESULT_BORROW_OK:

                cabinetPinOrder.setOutBarSn(param.getSn());//借出电池sn
                cabinetPinOrder.setOutIdx(param.getIndex());//借出电池仓门
                cabinetPinOrder.setOutOrderStatus(Integer.valueOf(param.getType()));//借出状态
                if (Objects.nonNull(param.getType())) {
                    remark = remark + "--" + OrderAbnormalReason.orderAbnormalReasonDescription(Integer.valueOf(param.getType()));
                }
                break;
            case BoliweiCtrlResponseParam.RESULT_BORROW_FAILURE:
                //更新pin码在线结果
                cabinetPinOrder.setOutBarSn(param.getSn());//借出电池sn
                cabinetPinOrder.setOutIdx(param.getIndex());//借出电池仓门
                cabinetPinOrder.setOutOrderStatus(Integer.valueOf(param.getType()));//借出状态
                if (Objects.nonNull(param.getType())) {
                    remark = remark + "--" + OrderAbnormalReason.orderAbnormalReasonDescription(Integer.valueOf(param.getType()));
                }
                break;
            case BoliweiCtrlResponseParam.RESULT_REMAND_OK:
                cabinetPinOrder.setInBarSn(param.getSn());//归还电池sn
                cabinetPinOrder.setInIdx(param.getIndex());//归还电池仓门
                cabinetPinOrder.setInOrderStatus(Integer.valueOf(param.getType()));//归还状态
                cabinetPinOrder.setRemandOrderNo(remandOrderNo);//归还的订单号
                if (Objects.nonNull(param.getType())) {
                    remark = OrderAbnormalReason.orderAbnormalReasonDescription(Integer.valueOf(param.getType()));
                }
                break;
            case BoliweiCtrlResponseParam.RESULT_REMAND_EX_OK:
//                if (cabinetPinKey.getStatus().equals(DevicePinStatus.CONSUMED.getCode())) {//已消费过了
//                    log.warn("已被消费pinkey: {},{}", cabinetPinKey.getPinkey(), BoliweiCtrlResponseParam.RESULT_REMAND_EX_OK);
//                    LeaseException.throwSystemException(LeaseExceEnums.DEVICE_CABINET_PIN_ORDER_NOT_FOUND, "已被消费pinkey: " + cabinetPinKey.getPinkey());
//                }
                cabinetPinOrder.setInBarSn(param.getSn());//归还电池sn
                cabinetPinOrder.setInIdx(param.getIndex());//归还电池仓门
                cabinetPinOrder.setInOrderStatus(Integer.valueOf(param.getType()));//归还状态
                cabinetPinOrder.setRemandOrderNo(remandOrderNo);//归还的订单号

                cabinetPinOrder.setOrderNo(borrowOrderNO);//更新创建的借出的订单号

                if (Objects.nonNull(param.getType())) {
                    remark = OrderAbnormalReason.orderAbnormalReasonDescription(Integer.valueOf(param.getType()));
                }
                break;
            case BoliweiCtrlResponseParam.RESULT_REMAND_EX_UNCKECK_OK:
                cabinetPinOrder.setInBarSn(param.getSn());//归还电池sn
                cabinetPinOrder.setInIdx(param.getIndex());//归还电池仓门
                cabinetPinOrder.setInOrderStatus(Integer.valueOf(param.getType()));//归还状态
                cabinetPinOrder.setRemandOrderNo(remandOrderNo);//归还的订单号

                cabinetPinOrder.setOrderNo(borrowOrderNO);//更新创建的借出的订单号

                if (Objects.nonNull(param.getType())) {
                    remark = OrderAbnormalReason.orderAbnormalReasonDescription(Integer.valueOf(param.getType()));
                }
                break;
            case BoliweiCtrlResponseParam.RESULT_REMAND_FAILURE:
//                if (cabinetPinKey.getStatus().equals(DevicePinStatus.CONSUMED.getCode())) {//已消费过了
//                    log.warn("已被消费pinkey: {},{}", cabinetPinKey.getPinkey(), BoliweiCtrlResponseParam.RESULT_REMAND_FAILURE);
//                    LeaseException.throwSystemException(LeaseExceEnums.DEVICE_CABINET_PIN_ORDER_NOT_FOUND, "已被消费pinkey: " + cabinetPinKey.getPinkey());
//                }
                cabinetPinOrder.setInBarSn(param.getSn());//归还电池sn
                cabinetPinOrder.setInIdx(param.getIndex());//归还电池仓门
                cabinetPinOrder.setInOrderStatus(Integer.valueOf(param.getType()));//归还状态
                cabinetPinOrder.setRemandOrderNo(remandOrderNo);//归还的订单号
                if (Objects.nonNull(param.getType())) {
                    remark = OrderAbnormalReason.orderAbnormalReasonDescription(Integer.valueOf(param.getType()));
                }
                break;
            case BoliweiCtrlResponseParam.RESULT_REMAND_EX_FAILURE:
//                if (cabinetPinKey.getStatus().equals(DevicePinStatus.CONSUMED.getCode())) {//已消费过了
//                    log.warn("已被消费pinkey: {},{}", cabinetPinKey.getPinkey(), BoliweiCtrlResponseParam.RESULT_REMAND_EX_FAILURE);
//                    LeaseException.throwSystemException(LeaseExceEnums.DEVICE_CABINET_PIN_ORDER_NOT_FOUND, "已被消费pinkey: " + cabinetPinKey.getPinkey());
//                }
                cabinetPinOrder.setInBarSn(param.getSn());//归还电池sn
                cabinetPinOrder.setInIdx(param.getIndex());//归还电池仓门
                cabinetPinOrder.setInOrderStatus(Integer.valueOf(param.getType()));//归还状态
                cabinetPinOrder.setRemandOrderNo(remandOrderNo);//归还的订单号
                if (Objects.nonNull(param.getType())) {
                    remark = OrderAbnormalReason.orderAbnormalReasonDescription(Integer.valueOf(param.getType()));
                }
                break;
        }
        cabinetPinOrder.setIsOnline(true);//在线同步
        cabinetPinOrder.setRemark(remark);
        cabinetPinOrder.setPinStatus(DevicePinStatus.CONSUMED.getCode());//设置为已消费
        cabinetPinOrder.setUtime(updata);

        log.warn("【更新PinOrder在线结果】 更新 pinOrder表 信息：{}", JSONObject.toJSONString(cabinetPinOrder));
        cabinetPinOrder.updateById();
    }


    /**
     * 根据用户id获取用户最后一个pin 码和或者二维码的领用记录
     * @param user_id
     * @return
     */
    @Override
    public CabinetPinOrder getUserAlreadyUsedLastCabinetPinOrderByUserId(Integer user_id) {

        EntityWrapper<CabinetPinOrder> wrapper = new EntityWrapper<>();
        wrapper.eq("user_id",user_id)
                .eq("pin_status",DevicePinStatus.ALREADYUSED.getCode())
                .orderBy("id",false)
                .last( "limit 1");
        CabinetPinOrder cabinetPinOrder = selectOne(wrapper);

        return cabinetPinOrder;
    }

    /**
     * 根据用户id获取用户最后一个pin 码的领用记录
     * 用户用户换电过程的时候调用是否需要校验电池条码
     * @param user_id
     * @return
     */
    @Override
    public CabinetPinOrder getUserAlreadyUsedLastCabinetPinCodeOrderByUserId(Integer user_id) {

        EntityWrapper<CabinetPinOrder> wrapper = new EntityWrapper<>();
        wrapper.eq("user_id",user_id)
                .eq("pin_status",DevicePinStatus.ALREADYUSED.getCode())
                .isNotNull ("pinkey")
                .isNull ("qrcode_type")
                .orderBy("id",false)
                .last( "limit 1");
        CabinetPinOrder cabinetPinOrder = selectOne(wrapper);

        return cabinetPinOrder;
    }


    /**
     * 根据用户归还的订单号获取用户已经领用的二维码或者pin 码订单
     * @param returnOrderNo
     * @return
     */
    @Override
    public CabinetPinOrder getUserAlreadyUsedPinOrderByRetrunOrderNo(String returnOrderNo) {

        EntityWrapper<CabinetPinOrder> wrapper = new EntityWrapper<> ( );
        wrapper.eq ("remand_order_no", returnOrderNo)
                .orderBy ("id", false)
                .last ("limit 1");
        CabinetPinOrder cabinetPinOrder = selectOne (wrapper);

        return cabinetPinOrder;

    }

    /**
     * 根据归还的订单号获取已经消费的二维码
     * @param returnOrderNo
     * @return
     */
    @Override
    public CabinetPinOrder getUserConsumedPinOrderByRetrunOrderNo(String returnOrderNo) {

        EntityWrapper<CabinetPinOrder> wrapper = new EntityWrapper<> ( );
        wrapper.eq ("remand_order_no", returnOrderNo)
                .eq ("pin_status", DevicePinStatus.CONSUMED.getCode ( ))
                .orderBy ("id", false)
                .last ("limit 1");
        CabinetPinOrder cabinetPinOrder = selectOne (wrapper);

        return cabinetPinOrder;

    }

    @Override
    public CabinetPinOrder getPinOrderByRetrunOrderNo(String returnOrderNo, Integer userId) {
        EntityWrapper<CabinetPinOrder> wrapper = new EntityWrapper<> ( );
        wrapper.eq ("remand_order_no", returnOrderNo)
                .eq ("user_id", userId)
                .orderBy ("id", false)
                .last ("limit 1");
        CabinetPinOrder cabinetPinOrder = selectOne (wrapper);

        return cabinetPinOrder;
    }

    @Override
    public CabinetPinOrder getPinCodeOrderByPinCodeId(Integer pinCodeId) {
        EntityWrapper<CabinetPinOrder> cabinetPinOrderEntityWrapper = new EntityWrapper<> ();
        cabinetPinOrderEntityWrapper.eq ("pin_id",pinCodeId)
                .orderBy ("ctime",false)
                .last ("limit 1");

        return selectOne (cabinetPinOrderEntityWrapper);
    }
}
