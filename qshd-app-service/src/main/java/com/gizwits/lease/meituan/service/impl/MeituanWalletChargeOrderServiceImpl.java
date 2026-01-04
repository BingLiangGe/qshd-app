package com.gizwits.lease.meituan.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.app.utils.LeaseUtil;
import com.gizwits.lease.china.entity.ChinaArea;
import com.gizwits.lease.china.service.ChinaAreaService;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.*;
import com.gizwits.lease.device.cabinet2.protocol.MeiTuanChangeEvent;
import com.gizwits.lease.device.cabinet2.protocol.MeiTuanExchangeDto;
import com.gizwits.lease.enums.OrderAbnormalReason;
import com.gizwits.lease.fee.entity.FeeStandard;
import com.gizwits.lease.fee.entity.FeeStandardPromotion;
import com.gizwits.lease.fee.service.FeeStandardPromotionService;
import com.gizwits.lease.fee.service.FeeStandardService;
import com.gizwits.lease.meituan.dao.MeituanWalletChargeOrderDao;
import com.gizwits.lease.meituan.dto.*;
import com.gizwits.lease.meituan.entity.MeituanWalletChargeOrder;
import com.gizwits.lease.meituan.service.MeituanWalletChargeOrderService;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.util.AreaUtil;
import com.gizwits.lease.util.HttpUtils;
import com.gizwits.lease.utils.SHA1Util;
import com.gizwits.lease.wallet.entity.UserWallet;
import com.gizwits.lease.wallet.entity.UserWalletChargeOrder;
import com.gizwits.lease.wallet.service.UserWalletChargeOrderService;
import com.gizwits.lease.wallet.service.UserWalletService;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.math.BigDecimal;
import java.util.*;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author fuzball
 * @since 2019-12-26
 */
@Service
public class MeituanWalletChargeOrderServiceImpl extends ServiceImpl<MeituanWalletChargeOrderDao, MeituanWalletChargeOrder> implements MeituanWalletChargeOrderService {

    Logger logger = LoggerFactory.getLogger("ORDER_LOGGER");

    @Value("${spring.profiles}")
    public String runEnv ;

    @Autowired
    private UserService userService;

    @Autowired
    private UserWalletService userWalletService;

    @Autowired
    private FeeStandardService feeStandardService;

    @Autowired
    private FeeStandardPromotionService feeStandardPromotionService;

    @Autowired
    private ChinaAreaService chinaAreaService;

    @Autowired
    private UserWalletChargeOrderService userWalletChargeOrderService;

    @Autowired
    private TimePackageOrderService timePackageOrderService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private OrderBaseService orderBaseService;

    @Transactional
    @Override
    public ResponseObject paymentInfoSync(PaymentInfoSyncDto paymentInfoSyncDto) {
        /*String lockId= redisService.generateLockId(PaymentInfoSyncDto.class,paymentInfoSyncDto.getMtDriverId());
        boolean islock = redisService.lock(lockId,true);
        if(!islock) {
            logger.error("【Redis】 获取锁失败：{}", lockId);
            //如果拿锁失败，循环1秒，轮询取缓存内容
            for (int i=0;i<20; i++) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }

        }*/
        ResponseObject responseObject = new ResponseObject();
        //通过美团唯一标识判断用户是否存在
        User userMt = userService.selectOne(new EntityWrapper<User>().eq("mt_driver_id", paymentInfoSyncDto.getMtDriverId()).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
        if(!Objects.isNull(userMt)){
            //检测城市是否可退
            String DisenableCity = SysConfigUtils.get(CommonSystemConfig.class).getDisenableRefundStatusCity();

            List<TradeOrderInfoDto> tradeOrderInfoDtoList1 = JSONObject.parseArray(paymentInfoSyncDto.getTradeList(), TradeOrderInfoDto.class);
            List<TradeOrderInfoDto> tradeOrderInfoDtoList = new ArrayList<TradeOrderInfoDto>();
            //把押金记录排在list前面
            for(TradeOrderInfoDto tradeOrderInfoDto:tradeOrderInfoDtoList1){
                if(tradeOrderInfoDto.getType()==1){
                    tradeOrderInfoDtoList.add(tradeOrderInfoDto);
                }
            }
            for(TradeOrderInfoDto tradeOrderInfoDto:tradeOrderInfoDtoList1){
                if(tradeOrderInfoDto.getType()!=1){
                    tradeOrderInfoDtoList.add(tradeOrderInfoDto);
                }
            }
            for(TradeOrderInfoDto tradeOrderInfoDto:tradeOrderInfoDtoList){
                MeituanWalletChargeOrder meituanWalletChargeOrder = selectOne(new EntityWrapper<MeituanWalletChargeOrder>().eq("trade_no", tradeOrderInfoDto.getTradeNo()));
                if(Objects.isNull(meituanWalletChargeOrder)){
                    BigDecimal fee = BigDecimal.valueOf(tradeOrderInfoDto.getPrice());
                    meituanWalletChargeOrder = new MeituanWalletChargeOrder();
                    meituanWalletChargeOrder.setTradeNo(tradeOrderInfoDto.getTradeNo());
                    meituanWalletChargeOrder.setPaymentOrderId(tradeOrderInfoDto.getPaymentOrderId());
                    meituanWalletChargeOrder.setPackageId(tradeOrderInfoDto.getPackageId());
                    meituanWalletChargeOrder.setPrice(fee);
                    meituanWalletChargeOrder.setPayTime(tradeOrderInfoDto.getPayTime());
                    meituanWalletChargeOrder.setType(tradeOrderInfoDto.getType());
                    meituanWalletChargeOrder.setCityId(tradeOrderInfoDto.getCityId());
                    meituanWalletChargeOrder.setMtDriverId(paymentInfoSyncDto.getMtDriverId());
                    meituanWalletChargeOrder.setUserId(userMt.getId());
                    Date date = new Date();
                    meituanWalletChargeOrder.setCtime(date);
                    meituanWalletChargeOrder.setUtime(date);

                    //获取订单类型 1 押⾦ 2 租⾦
                    int type = meituanWalletChargeOrder.getType();

                    //通过PackageId查询省和市
                    StringBuffer province = new StringBuffer();
                    StringBuffer city = new StringBuffer();
                    if(type==1){
                        FeeStandard feeStandard = feeStandardService.selectOne(new EntityWrapper<FeeStandard>().eq("id", tradeOrderInfoDto.getPackageId()).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
                        if(!Objects.isNull(feeStandard)){
                            if(feeStandard.getDeposit().compareTo(fee) != 0){
                                logger.info("通过PackageId查询到押金金额与订单押金金额不匹配,不增加userWalletChargeOrder和userWallet记录|tid={}", paymentInfoSyncDto.getTid());
                                responseObject.setCode("1");
                                responseObject.setMessage("押金金额与应缴费押金金额不匹配");

                                // 缴费信息推送回调的数据
                                List<PaymentNotifyResultDto> paymentNotifyResultList =  paymentNotifyResultList(paymentInfoSyncDto);
                                JSONObject result = new JSONObject();
                                result.put("mtDriverId", paymentInfoSyncDto.getMtDriverId());
                                result.put("paymentNotifyResultList", tradeOrderInfoDtoList1);
                                responseObject.setData(result);
                                //回滚事务处理
                                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                                return responseObject;
                            }
                            province.append(feeStandard.getProvince());
                            city.append(feeStandard.getCity());
                        }else{
                            logger.warn("缴费信息同步，未开通押金城市ID：{},{}",tradeOrderInfoDto.getPackageId(),tradeOrderInfoDto.toString());
                            responseObject.setCode("1");
                            responseObject.setMessage("该城市未开通");

                            // 缴费信息推送回调的数据
                            List<PaymentNotifyResultDto> paymentNotifyResultList =  paymentNotifyResultList(paymentInfoSyncDto);
                            JSONObject result = new JSONObject();
                            result.put("mtDriverId", paymentInfoSyncDto.getMtDriverId());
                            result.put("paymentNotifyResultList", tradeOrderInfoDtoList1);
                            responseObject.setData(result);
                            //回滚事务处理
                            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                            return responseObject;

                        }
                    }else{
                        FeeStandardPromotion feeStandardPromotion = feeStandardPromotionService.selectOne(new EntityWrapper<FeeStandardPromotion>().eq("id", tradeOrderInfoDto.getPackageId()));
                        if(!Objects.isNull(feeStandardPromotion)){
                            FeeStandard feeStandard = feeStandardService.selectOne(new EntityWrapper<FeeStandard>().eq("id", feeStandardPromotion.getFeeStandardId()).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
                            if(!Objects.isNull(feeStandard)){
                                BigDecimal cardFee = feeStandardPromotion.getFee().subtract(new BigDecimal(30));
                                if(cardFee.compareTo(fee) != 0){
                                    logger.info("通过PackageId查询到租金金额与订单租金金额不匹配,不增加userWalletChargeOrder记录|tid={}", paymentInfoSyncDto.getTid());
                                    responseObject.setCode("1");
                                    responseObject.setMessage("租金金额与应缴费租金金额不匹配");

                                    // 缴费信息推送回调的数据
                                    List<PaymentNotifyResultDto> paymentNotifyResultList =  paymentNotifyResultList(paymentInfoSyncDto);
                                    JSONObject result = new JSONObject();
                                    result.put("mtDriverId", paymentInfoSyncDto.getMtDriverId());
                                    result.put("paymentNotifyResultList", tradeOrderInfoDtoList1);
                                    responseObject.setData(result);
                                    //回滚事务处理
                                    TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                                    return responseObject;
                                }
                                province.append(feeStandard.getProvince());
                                city.append(feeStandard.getCity());
                            }else{
                                logger.warn("缴费信息同步，未开通租金城市ID：{},{},租金城市：{}",feeStandardPromotion.getFeeStandardId(),tradeOrderInfoDto.toString(),JSONObject.toJSONString(feeStandardPromotion));
                                responseObject.setCode("1");
                                responseObject.setMessage("该城市未开通");

                                // 缴费信息推送回调的数据
                                List<PaymentNotifyResultDto> paymentNotifyResultList =  paymentNotifyResultList(paymentInfoSyncDto);
                                JSONObject result = new JSONObject();
                                result.put("mtDriverId", paymentInfoSyncDto.getMtDriverId());
                                result.put("paymentNotifyResultList", tradeOrderInfoDtoList1);
                                responseObject.setData(result);
                                //回滚事务处理
                                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                                return responseObject;
                            }
                        }else{
                            logger.warn("缴费信息同步，未开通租金城市ID：{},{}",tradeOrderInfoDto.getPackageId(),tradeOrderInfoDto.toString());
                            responseObject.setCode("1");
                            responseObject.setMessage("该城市未开通");

                            // 缴费信息推送回调的数据
                            List<PaymentNotifyResultDto> paymentNotifyResultList =  paymentNotifyResultList(paymentInfoSyncDto);
                            JSONObject result = new JSONObject();
                            result.put("mtDriverId", paymentInfoSyncDto.getMtDriverId());
                            result.put("paymentNotifyResultList", tradeOrderInfoDtoList1);
                            responseObject.setData(result);
                            //回滚事务处理
                            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                            return responseObject;
                        }
                    }

                    //增加UserWalletChargeOrder记录
                    boolean insertUserWalletChargeOrder = true;
                    UserWalletChargeOrder userWalletChargeOrder = new UserWalletChargeOrder();
                    userWalletChargeOrder.setCtime(date);
                    userWalletChargeOrder.setUtime(date);
                    userWalletChargeOrder.setStatus(UserWalletChargeOrderType.FINISH.getCode());
                    userWalletChargeOrder.setUsername(userMt.getUsername());
                    userWalletChargeOrder.setPayTime(date);
                    userWalletChargeOrder.setPayType(PayType.MEITUAN.getCode());
                    userWalletChargeOrder.setUserId(userMt.getId());
                    userWalletChargeOrder.setProvince(province.toString());
                    userWalletChargeOrder.setCity(city.toString());
                    userWalletChargeOrder.setMtTradeNo(meituanWalletChargeOrder.getTradeNo());

                    //设置是否可退
                    String DisRefundCitys[] = null;
                    if (DisenableCity.endsWith(",")) {//判断最后一位是不是逗号
                        DisRefundCitys = DisenableCity.substring(0, DisenableCity.length() - 1).split(",");
                    } else {
                        DisRefundCitys = DisenableCity.split(",");
                    }
                    boolean isDisRefund = AreaUtil.cityLoop(DisRefundCitys, city.toString());//匹配成功则返回true，匹配失败，则返回false

                    if(type==1){
                        //通过PackageId查询FeeStandard中押金金额
                        FeeStandard feeStandard = feeStandardService.selectOne(new EntityWrapper<FeeStandard>().eq("id", tradeOrderInfoDto.getPackageId()).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
                        BigDecimal feeStandardBigDecimal = null;
                        if(!Objects.isNull(feeStandard)){
                            feeStandardBigDecimal = feeStandard.getDeposit();
                            if(feeStandardBigDecimal.compareTo(meituanWalletChargeOrder.getPrice()) == 0){
                                userWalletChargeOrder.setChargeOrderNo(LeaseUtil.generateOrderNo(TradeOrderType.CHARGE.getCode()));
                                userWalletChargeOrder.setWalletType(WalletEnum.DEPOSIT.getCode());
                                userWalletChargeOrder.setFee(fee.doubleValue());
                                userWalletChargeOrder.setWalletName(WalletEnum.DEPOSIT.getName());

                                UserWallet userWallet = userWalletService.selectUserWallet(userMt.getId(), WalletEnum.DEPOSIT.getCode(), province.toString(), city.toString());
                                userWallet.setMtDriverId(paymentInfoSyncDto.getMtDriverId());

                                //BigDecimal data1 = new BigDecimal(userWallet.getMoney());
                                //BigDecimal data2 = new BigDecimal("0.00");
                                if(userWallet.getMoney()>0){
                                    //检测到已经交过押金,标记缴费订单重复支付,其他记录不新增
                                    insertUserWalletChargeOrder = false;
                                    meituanWalletChargeOrder.setIsRepeatPayment(1);
                                    logger.info("美团订单已经标记为重复支付="+meituanWalletChargeOrder+"|tid={}", paymentInfoSyncDto.getTid());
                                }else{
                                    userWallet.setUtime(date);
                                    BigDecimal userWalletMoneyBigDecimal = new BigDecimal(userWallet.getMoney());
                                    userWallet.setMoney(userWalletMoneyBigDecimal.add(fee).doubleValue());
                                    userWallet.setDepositType(0);
                                }
                                userWalletService.updateById(userWallet);
                                logger.info("userWallet已添加或更新="+userWallet+"|tid={}", paymentInfoSyncDto.getTid());
                            }else{
                                insertUserWalletChargeOrder = false;
                                logger.info("通过PackageId查询到押金金额与订单押金金额不匹配,不增加userWalletChargeOrder和userWallet记录|tid={}", paymentInfoSyncDto.getTid());
                            }
                        }else{
                            insertUserWalletChargeOrder = false;
                            logger.info("不能通过PackageId查询到押金金额,不增加userWalletChargeOrder和userWallet记录|tid={}", paymentInfoSyncDto.getTid());
                        }
                    }else if(type==2){
                        //判断同一个支付单号是否有重复支付，同一个支付单号的所有交易单号都设置成重复支付
                        MeituanWalletChargeOrder meituanWalletChargeOrder1 = selectOne(new EntityWrapper<MeituanWalletChargeOrder>().eq("payment_order_id", meituanWalletChargeOrder.getPaymentOrderId()).eq("is_repeat_payment", 1));
                        if(Objects.isNull(meituanWalletChargeOrder1)){
                            //通过PackageId查询FeeStandardPromotion中查询月卡金额和天数
                            FeeStandardPromotion feeStandardPromotion = feeStandardPromotionService.selectOne(new EntityWrapper<FeeStandardPromotion>().eq("id", tradeOrderInfoDto.getPackageId()));
                            if(!Objects.isNull(feeStandardPromotion)){

                                userWalletChargeOrder.setChargeOrderNo(LeaseUtil.generateOrderNo(TradeOrderType.TIME_PACKAGE.getCode()));
                                userWalletChargeOrder.setWalletType(WalletEnum.PACKAGE.getCode());
                                userWalletChargeOrder.setFee(fee.doubleValue());
                                userWalletChargeOrder.setWalletName(WalletEnum.PACKAGE.getName());
                                userWalletChargeOrder.setPackageNums(feeStandardPromotion.getNum());
                                userWalletChargeOrder.setPackageUnit("天");

                                if(isDisRefund){
                                    userWalletChargeOrder.setIsrefund(false);
                                }else {
                                    userWalletChargeOrder.setIsrefund(true);
                                }

                                //添加月卡timePackageOrder
                                TimePackageOrder timePackageOrder = timePackageOrderService.createNewTimePackageCard(
                                        userWalletChargeOrder.getChargeOrderNo(),
                                        userMt.getId(),
                                        null,
                                        fee,
                                        feeStandardPromotion.getNum(),
                                        "天",
                                        province.toString(),
                                        city.toString(),
                                        PayType.MEITUAN.getCode(),
                                        TimePackOrderFromType.SELFPAY.getType(),
                                        TimePackOrderFromType.SELFPAY.getTypeName()+"-美团支付",
                                        !isDisRefund,
                                        OpenCityType.NOT_OPEN_CITY.getType(),
                                        null,
                                        TimePackOrderGiveType.NOT_GIVE.getType()
                                );
                                timePackageOrder.setMtDriverId(paymentInfoSyncDto.getMtDriverId());
                                timePackageOrder.setMtTradeNo(meituanWalletChargeOrder.getTradeNo());
                                timePackageOrderService.updateById(timePackageOrder);
                                logger.info("增加timePackageOrder成功="+timePackageOrder+"|tid={}", paymentInfoSyncDto.getTid());
                            }else{
                                insertUserWalletChargeOrder = false;
                                logger.info("不能通过PackageId查询到月卡金额和天数,不增加userWalletChargeOrder和timePackageOrder记录|tid={}", paymentInfoSyncDto.getTid());
                            }
                        }else{
                            insertUserWalletChargeOrder = false;
                            meituanWalletChargeOrder.setIsRepeatPayment(1);
                            logger.info("同一支付单号存在重复支付="+meituanWalletChargeOrder1+"|tid={}", paymentInfoSyncDto.getTid());
                        }
                    }else{
                        logger.info("订单类型错误，不做处理"+tradeOrderInfoDto+"|tid={}", paymentInfoSyncDto.getTid());
                    }

                    if(insertUserWalletChargeOrder){
                        userWalletChargeOrderService.insert(userWalletChargeOrder);
                        logger.info("增加userWalletChargeOrder成功="+userWalletChargeOrder+"|tid={}", paymentInfoSyncDto.getTid());
                    }

                    insert(meituanWalletChargeOrder);
                    logger.info("增加meituanWalletChargeOrder成功="+meituanWalletChargeOrder+"|tid={}", paymentInfoSyncDto.getTid());
                }else{
                    logger.info("美团交易订单号重复"+tradeOrderInfoDto+"|tid={}", paymentInfoSyncDto.getTid());
                    meituanWalletChargeOrder.setUtime(new Date());
                    updateById(meituanWalletChargeOrder);
                    logger.info("重复订单更新时间更新="+meituanWalletChargeOrder+"|tid={}", paymentInfoSyncDto.getTid());
                }
            }
            logger.info("缴费推送成功="+paymentInfoSyncDto+"|tid={}", paymentInfoSyncDto.getTid());
            responseObject.setCode("0");
            responseObject.setMessage("缴费推送成功");

            // 缴费信息推送回调的数据
            JSONObject result = new JSONObject();
            result.put("mtDriverId", paymentInfoSyncDto.getMtDriverId());
            StringBuffer tradeNos = new StringBuffer();
            for(int i=0;i<tradeOrderInfoDtoList.size();i++){
                if(i!=0){
                    tradeNos.append(",");
                }
                tradeNos.append(tradeOrderInfoDtoList.get(i).getTradeNo());
            }
            PaymentInfoSyncResultQueryDto paymentInfoSyncResultQueryDto = new PaymentInfoSyncResultQueryDto();
            paymentInfoSyncResultQueryDto.setMtDriverId(paymentInfoSyncDto.getMtDriverId());
            paymentInfoSyncResultQueryDto.setTradeNos(tradeNos.toString());
            paymentInfoSyncResultQueryDto.setTid(paymentInfoSyncDto.getTid());
            ResponseObject resultQuery = paymentInfoSyncResultQuery(paymentInfoSyncResultQueryDto);
            JSONObject paymentNotifyResultList = (JSONObject) JSONObject.toJSON(resultQuery.getData());
            result.put("paymentNotifyResultList", paymentNotifyResultList.get("paymentNotifyResultList"));

            responseObject.setData(result);
        }else{
            logger.info("缴费推送失败,美团唯一标识不存在="+paymentInfoSyncDto+"|tid={}", paymentInfoSyncDto.getTid());
            responseObject.setCode("1");
            responseObject.setMessage("美团骑手不存在");

            // 缴费信息推送回调的数据
            List<PaymentNotifyResultDto> paymentNotifyResultList = paymentNotifyResultList(paymentInfoSyncDto);
            JSONObject result = new JSONObject();
            result.put("mtDriverId", paymentInfoSyncDto.getMtDriverId());
            result.put("paymentNotifyResultList", paymentNotifyResultList);

            responseObject.setData(result);
            //回滚事务处理
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
        }
        return responseObject;
    }
    private List<PaymentNotifyResultDto> paymentNotifyResultList(PaymentInfoSyncDto paymentInfoSyncDto){
        /*ResponseObject responseObject = new ResponseObject();
        responseObject.setCode("0");
        responseObject.setMessage("缴费信息推送有异常");
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("mtDriverId",paymentInfoSyncDto.getMtDriverId());*/
        String mtDriverId =paymentInfoSyncDto.getMtDriverId();
        List<TradeOrderInfoDto> tradeOrderInfoDtoList1 = JSONObject.parseArray(paymentInfoSyncDto.getTradeList(), TradeOrderInfoDto.class);
        List<PaymentNotifyResultDto> paymentNotifyResultDtos = new ArrayList<PaymentNotifyResultDto>();

        for(TradeOrderInfoDto tradeOrderInfoDto:tradeOrderInfoDtoList1){
            PaymentNotifyResultDto paymentNotifyResultDto = new PaymentNotifyResultDto();
            paymentNotifyResultDto.setMtDriverId(mtDriverId);
            paymentNotifyResultDto.setTradeNo(tradeOrderInfoDto.getTradeNo());
            paymentNotifyResultDto.setType(tradeOrderInfoDto.getType());
            //是否重复⽀付 1 是 0 不是，异常订单，暂时都这样处理返回，后续新协议在修改
            paymentNotifyResultDto.setIsRepeatPayment(1);
            paymentNotifyResultDto.setCityId(tradeOrderInfoDto.getCityId());
            paymentNotifyResultDto.setRentExpire(Long.valueOf(0));

            paymentNotifyResultDtos.add(paymentNotifyResultDto);
        }
        /*jsonObject.put("paymentNotifyResultList", paymentNotifyResultDtos);
        responseObject.setData(jsonObject);*/
        return paymentNotifyResultDtos;
    }
    @Override
    public ResponseObject paymentInfoSyncResultQuery(PaymentInfoSyncResultQueryDto paymentInfoSyncResultQueryDto) {
        ResponseObject responseObject = new ResponseObject();
        //通过美团唯一标识判断用户是否存在
        User userMt = userService.selectOne(new EntityWrapper<User>().eq("mt_driver_id", paymentInfoSyncResultQueryDto.getMtDriverId()).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
        if(!Objects.isNull(userMt)){
            List<PaymentNotifyResultDto> paymentNotifyResultDtos = new ArrayList<PaymentNotifyResultDto>();

            String tradeNosString = paymentInfoSyncResultQueryDto.getTradeNos();
            String[] tradeNos = tradeNosString.split(",");
            for(String tradeNo:tradeNos){
                MeituanWalletChargeOrder meituanWalletChargeOrder = selectOne(new EntityWrapper<MeituanWalletChargeOrder>().eq("trade_no", tradeNo));
                if(!Objects.isNull(meituanWalletChargeOrder)){
                    PaymentNotifyResultDto paymentNotifyResultDto = new PaymentNotifyResultDto();
                    paymentNotifyResultDto.setMtDriverId(meituanWalletChargeOrder.getMtDriverId());
                    paymentNotifyResultDto.setTradeNo(meituanWalletChargeOrder.getTradeNo());
                    int type = meituanWalletChargeOrder.getType();
                    paymentNotifyResultDto.setType(type);
                    paymentNotifyResultDto.setIsRepeatPayment(meituanWalletChargeOrder.getIsRepeatPayment());
                    paymentNotifyResultDto.setCityId(meituanWalletChargeOrder.getCityId());
                    if(type==2){
                        TimePackageOrder timePackageOrder = timePackageOrderService.selectOne(new EntityWrapper<TimePackageOrder>().eq("mt_driver_id", meituanWalletChargeOrder.getMtDriverId()).eq("mt_trade_no", meituanWalletChargeOrder.getTradeNo()));
                        if(!Objects.isNull(timePackageOrder) && !Objects.isNull(timePackageOrder.getValidTime())){
                            Calendar calendar = Calendar.getInstance();
                            calendar.setTime(timePackageOrder.getValidTime());
                            paymentNotifyResultDto.setRentExpire(calendar.getTimeInMillis()/1000);
                        }else{
                            logger.info("timePackageOrder记录不存在或租金到期时间为NULL"+tradeNo+"|tid={}", paymentInfoSyncResultQueryDto.getTid());
                        }
                    }
                    paymentNotifyResultDtos.add(paymentNotifyResultDto);
                    logger.info("缴费信息结果查询成功="+paymentNotifyResultDto+"|tid={}", paymentInfoSyncResultQueryDto.getTid());
                }else{
                    logger.info("缴费信息结果查询失败,美团交易单号不存在="+tradeNo+"|tid={}", paymentInfoSyncResultQueryDto.getTid());
                }
            }
            responseObject.setCode("0");
            responseObject.setMessage("缴费信息结果查询成功");
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("mtDriverId",userMt.getMtDriverId());
            jsonObject.put("paymentNotifyResultList", paymentNotifyResultDtos);
            responseObject.setData(jsonObject);
        }else{
            logger.info("缴费信息结果查询失败,美团唯一标识不存在="+paymentInfoSyncResultQueryDto+"|tid={}", paymentInfoSyncResultQueryDto.getTid());
            responseObject.setCode("1");
            responseObject.setMessage("美团骑手不存在");
        }

        return responseObject;
    }

    @Override
    public ResponseObject queryTradeOrderList(JSONObject requestJsonObject) {
        ResponseObject responseObject = new ResponseObject();
        String mtDriverId = requestJsonObject.getString("mtDriverId");
        String tid = requestJsonObject.getString("tid");

        List<TradeOrderInfoQueryDto> tradeOrderInfoQueryDtos = new ArrayList<TradeOrderInfoQueryDto>();

        //通过美团唯一标识判断用户是否存在
        User userMt = userService.selectOne(new EntityWrapper<User>().eq("mt_driver_id", mtDriverId).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
        if(!Objects.isNull(userMt)) {
            //查询押金已缴费
            EntityWrapper<UserWallet> walletEntityWrapper = new EntityWrapper<>();
            walletEntityWrapper.eq("user_id", userMt.getId()).eq("wallet_type", WalletEnum.DEPOSIT.getCode()).gt("money", 0);
            List<UserWallet> depositList = userWalletService.selectList(walletEntityWrapper);

            Wrapper<UserWalletChargeOrder> chargeOrderWrapper = new EntityWrapper<UserWalletChargeOrder>().eq("user_id", userMt.getId())
                    .eq("wallet_type", WalletEnum.DEPOSIT.getCode()).in("status",
                            Arrays.asList(OrderStatus.FINISH.getCode(), OrderStatus.REFUNDING.getCode(),
                                    OrderStatus.REFUND_FAIL.getCode()));

            List<UserWalletChargeOrder> userWalletChargeOrders = userWalletChargeOrderService.selectList(chargeOrderWrapper);
            //记录押金情况
            for (UserWalletChargeOrder userWalletChargeOrder : userWalletChargeOrders) {
                TradeOrderInfoQueryDto tradeOrderInfoQueryDto = new TradeOrderInfoQueryDto();
                long cardCtime =  userWalletChargeOrder.getCtime().getTime()/1000;
                tradeOrderInfoQueryDto.setCtime(cardCtime);
                tradeOrderInfoQueryDto.setFromType(StringUtils.isEmpty(userWalletChargeOrder.getMtTradeNo()) ? 2 : 1);
                tradeOrderInfoQueryDto.setTradeNo(tradeOrderInfoQueryDto.getFromType() == 2 ? null : userWalletChargeOrder.getMtTradeNo());
                FeeStandard feeStandard = feeStandardService.selectOne(new EntityWrapper<FeeStandard>().eq("province", userWalletChargeOrder.getProvince()).eq("city", userWalletChargeOrder.getCity()));
                tradeOrderInfoQueryDto.setPackageName(Objects.isNull(feeStandard) ? "" : feeStandard.getCity() + userWalletChargeOrder.getWalletName());
                tradeOrderInfoQueryDto.setPackageDesc(Objects.isNull(feeStandard) ? "" : feeStandard.getCostRule());
                tradeOrderInfoQueryDto.setPrice(tradeOrderInfoQueryDto.getFromType() == 2 ? -1 : userWalletChargeOrder.getFee());
                tradeOrderInfoQueryDto.setRefundable(userWalletChargeOrder.getIsrefund() ? 1 : 0);
                ChinaArea chinaArea = chinaAreaService.getAreaByName(userWalletChargeOrder.getCity());
                tradeOrderInfoQueryDto.setCityId(Objects.isNull(chinaArea) ? null : chinaArea.getCode());
                tradeOrderInfoQueryDto.setCityName(userWalletChargeOrder.getCity());
                if (userWalletChargeOrder.getWalletType().equals(WalletEnum.DEPOSIT.getCode())) {
                    tradeOrderInfoQueryDto.setType(1);
                    tradeOrderInfoQueryDto.setStatus(1);
                    tradeOrderInfoQueryDto.setRentValue(0);
                    tradeOrderInfoQueryDto.setUnit(1);
                    tradeOrderInfoQueryDtos.add(tradeOrderInfoQueryDto);
                }
            }
            //记录有效月卡
            List<TimePackageOrder> packageOrderList = timePackageOrderService.getUserValidOrderList(userMt.getId());
            for (TimePackageOrder timePackageOrder:packageOrderList) {
                TradeOrderInfoQueryDto tradeOrderInfoQueryDto = new TradeOrderInfoQueryDto();
                long cardCtime =  timePackageOrder.getCtime().getTime()/1000;
                tradeOrderInfoQueryDto.setCtime(cardCtime);
                tradeOrderInfoQueryDto.setFromType(StringUtils.isEmpty(timePackageOrder.getMtTradeNo()) ? 2 : 1);
                tradeOrderInfoQueryDto.setTradeNo(tradeOrderInfoQueryDto.getFromType() == 2 ? null : timePackageOrder.getMtTradeNo());
                FeeStandard feeStandard = feeStandardService.selectOne(new EntityWrapper<FeeStandard>().eq("province", timePackageOrder.getProvince()).eq("city", timePackageOrder.getCity()));
                tradeOrderInfoQueryDto.setPackageName(Objects.isNull(feeStandard) ? "" : feeStandard.getCity() + "租金");
                tradeOrderInfoQueryDto.setPackageDesc(Objects.isNull(feeStandard) ? "" : feeStandard.getCostRule());
                tradeOrderInfoQueryDto.setPrice(tradeOrderInfoQueryDto.getFromType() == 2 ? -1 : timePackageOrder.getFee().doubleValue());
                tradeOrderInfoQueryDto.setRefundable(timePackageOrder.getIsrefund() ? 1 : 0);
                ChinaArea chinaArea = chinaAreaService.getAreaByName(timePackageOrder.getCity());
                tradeOrderInfoQueryDto.setCityId(Objects.isNull(chinaArea) ? null : chinaArea.getCode());
                tradeOrderInfoQueryDto.setCityName(timePackageOrder.getCity());
                tradeOrderInfoQueryDto.setType(2);
                int activeStatus = timePackageOrder.getActiveStatus();
                if (activeStatus == 0 || activeStatus == 1 || activeStatus == 2) {
                    tradeOrderInfoQueryDto.setStatus(activeStatus);
                    try {
                        Integer remainderDay = timePackageOrderService.findTimePackageremainderDay(timePackageOrder.getOrderNo());

                        if(timePackageOrder.getIsrefund()){
                            if(timePackageOrder.getNum()-remainderDay >10){
                                //月卡使用时间10天以上，不可退
                                tradeOrderInfoQueryDto.setRefundable(0);
                            }else{
                                tradeOrderInfoQueryDto.setRefundable(1);
                            }
                        }else{
                            tradeOrderInfoQueryDto.setRefundable(0);
                        }

                        tradeOrderInfoQueryDto.setRentValue(remainderDay);
                        tradeOrderInfoQueryDto.setUnit(1);
                        tradeOrderInfoQueryDtos.add(tradeOrderInfoQueryDto);
                    } catch (Exception ex) {
                        logger.error("查询套餐错误：{}", ex.getMessage());
                    }
                }
            }
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("mtDriverId", mtDriverId);
            jsonObject.put("tradeOrderList", tradeOrderInfoQueryDtos);
            logger.info("查询⽤户已购买押⾦/租⾦订单列表成功="+jsonObject.toJSONString()+"|tid={}", tid);
            responseObject.setCode("0");
            responseObject.setData(jsonObject);
            responseObject.setMessage("查询⽤户已购买押⾦/租⾦订单列表成功");
        }else{
            logger.info("查询⽤户已购买押⾦/租⾦订单列表失败,美团唯一标识不存在="+mtDriverId+"|tid={}", tid);
            responseObject.setCode("1");
            responseObject.setMessage("美团骑手不存在");
        }
        return responseObject;
    }

    @EventListener
    public void meiTuanExchangeResultsPush(MeiTuanChangeEvent event){
        MeiTuanExchangeDto dto = event.getMeiTuanExchangeDto();

        String newOrderNo = dto.getOrderNo();
        String batterySn = dto.getBatterySn(); // 相关电池条码

        logger.info("-----------------美团回调2------实体orderNo:{}",newOrderNo);
        Integer state = dto.getState();
        String meiTuan = redisService.getMeiTuanOrder(newOrderNo);
        logger.info("打印缓存信息:{}",meiTuan);
        if(Objects.nonNull(meiTuan) && !dto.getNext()){ //存在，根据 next 回调
            redisService.deleteMeiTuanOrder(newOrderNo);
            MeiTuanOrderDto meiTuanOrderDto = JSONObject.parseObject(meiTuan, MeiTuanOrderDto.class);
            Integer type = meiTuanOrderDto.getType();
            String scanOrderId = meiTuanOrderDto.getScanOrderId();

            OrderBase orderBase = null;
            OrderBase batteryReturnOrderBase = null;
            Map<String,String> map = new HashMap<>();
            User user = null;
            if(Objects.equals(type,1)){  //借电
                orderBase = orderBaseService.selectOne(new EntityWrapper<OrderBase>().eq("order_no",newOrderNo));
                if(Objects.nonNull(batterySn)){
                    map.put("borrowBatterySn",batterySn);
                }

            } else if ((Objects.equals(type,2))) { // 换
                // 借出订单
                orderBase = orderBaseService.selectOne(new EntityWrapper<OrderBase>().eq("order_no",newOrderNo));
                // 还订单
                batteryReturnOrderBase = orderBaseService.selectOne(new EntityWrapper<OrderBase>().eq("order_no", orderBase.getRenewOrderNo()));
                if(Objects.nonNull(batterySn)){
                    map.put("borrowBatterySn",batterySn);
                }

            }else if ((Objects.equals(type,3))) { // 还
                // 归还订单
                orderBase = orderBaseService.selectOne(new EntityWrapper<OrderBase>().eq("order_no",newOrderNo));
                if(Objects.nonNull(orderBase.getBatterySn())){
                    map.put("borrowBatterySn",orderBase.getBatterySn());
                    if(Objects.nonNull(batterySn)){
                        map.put("returnBatterySn",batterySn);
                    }
                    map.put("returnTime",System.currentTimeMillis()/1000 + "");
                }
            }

            if(Objects.isNull(orderBase)){
                logger.info("美团回调，订单不存在orderNo：{}",newOrderNo);
                return;
            }
            user = userService.getUserByUserId(orderBase.getUserId());

            String cabinetSno = orderBase.getSno();
            if(Objects.nonNull(meiTuanOrderDto.getCabinetSno())) {
                cabinetSno = meiTuanOrderDto.getCabinetSno();
            }
            map.put("scanOrderId",scanOrderId);

//        SUCCESS_BORROW("1104", "租借成功"),//借成功
//                SUCCESS_REMAND("2105", "归还成功"),//还成功
//                SUCCESS_EXCHANGE("204", "换电成功"),//换成功

            if( state == 1104 || state == 2105 || state == 204 || state==7102 || state==7101 || state==7103 ){
                map.put("status", 100 + "");
            } else if(state == -1 && orderBase.getBatterySn() != null){
                map.put("status", 100 + "");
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
                map.put("status", 500+"");   // 失败
            } else {
                map.put("status", state + "");
            }

            /*if( state == 1104 || state == 2105 || state == 204 || state==7102 || state==7101 || state==7103){
                map.put("status", 100 + "");
            } else {
                map.put("status", state + "");
            }*/
            /*switch (state) {
                case -1:
                    if (orderBase.getBatterySn() != null){
                        map.put("status", 100+"");
                        break;
                    }
                    map.put("status", 500+"");
                    break;
                case 1104:
                case 2105:
                case 204:
            *//*case 7100://门锁打开失败
            case 7101://电池锁打开失败*//*
                case 7102:
                case 7103:
                    map.put("status", 100+"");
                    break;
                default:
                    map.put("status", 500+"");
                    break;

            }*/
            map.put("cabinetSn",cabinetSno);

            map.put("mtDriverId",user.getMtDriverId());
            map.put("businessType",type + "");
            Date rentaltime = orderBase.getRentalTime();
            if(Objects.nonNull(rentaltime)){
                map.put("borrowTime",rentaltime.getTime()/1000 + "");
            }else{
                rentaltime = orderBase.getCtime();
                map.put("borrowTime",rentaltime.getTime()/1000 + "");
            }

            if (Objects.equals(2,type)){
                if(Objects.nonNull(batteryReturnOrderBase)){
                    if(Objects.nonNull(batteryReturnOrderBase.getBatterySn())){
                        map.put("returnBatterySn",batteryReturnOrderBase.getBatterySn());
                    }
                    Date returnTime = batteryReturnOrderBase.getReturnTime();
                    if(Objects.nonNull(returnTime)){
                        map.put("returnTime",returnTime.getTime()/1000 + "");
                    }
                }
            }

            //调用美团回调接口
            String meiTuanUrl = getMeiTuanUrl();
            try {
                SHA1Util.getSign(map);
                logger.info("推送美团接口url：{},参数:{}",meiTuanUrl+"/cabinet/scandealresultcallback",JSONObject.toJSONString(map));
                String s = HttpUtils.sendPostMeituan(meiTuanUrl + "/cabinet/scandealresultcallback", map);
                logger.info("推送美团换电结果返回:{}", s);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }else{
            //换电未成功，查询归还结果，然后推送
            //String oldOrderMeituan = redisService.getMeiTuanChangeStatus()
        }
        if(!dto.getNext()){
            OrderBase orderBase = orderBaseService.selectOne(new EntityWrapper<OrderBase>().eq("order_no",newOrderNo));
            if(Objects.nonNull(orderBase)){
                User user = userService.getUserByUserId(orderBase.getUserId());
                if(Objects.nonNull(user)){
                    if(StringUtils.isNotEmpty(user.getMtDriverId())){
                        if(Objects.equals(1104,state)||Objects.equals(2105,state)){
                            //美团推送用户持有电池信息数据   2020-01-16
                            JSONArray jsonArray = new JSONArray();
                            if(Objects.equals(1104,state)){
                                Date returnTime = orderBase.getReturnTime();
                                long batteryTime = System.currentTimeMillis()/1000;
                                JSONObject jsonObject = new JSONObject();
                                jsonObject.put("batterySno", batterySn);
                                jsonObject.put("batteryTime", batteryTime);
                                jsonObject.put("battyModelDesc", "48V");
                                jsonObject.put("cabinetSn", orderBase.getSno());
                                jsonArray.add(jsonObject);
                            }
                            Map<String,String> paramMap = new HashMap<>();
                            paramMap.put("mtDriverId", user.getMtDriverId());
                            paramMap.put("brrowBatteryInfos", jsonArray.toJSONString());
                            //调用美团回调接口 2020-01-16
                            String meiTuanUrl = getMeiTuanUrl();
                            try {
                                SHA1Util.getSign(paramMap);
                                logger.info("推送美团用户持有电池接口url：{},参数:{}",meiTuanUrl+"/cabinet/mybatterycallback",JSONObject.toJSONString(paramMap));
                                String s = HttpUtils.sendPostMeituan(meiTuanUrl + "/cabinet/mybatterycallback", paramMap);
                                logger.info("推送美团用户持有电池返回:{}", s);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    }
                }
            }
        }

    }

    public String getMeiTuanUrl (){
        String url = null;
        if ("dev".equals (runEnv)){
            url = "http://deliveryopenapi.test.meituan.com";
        }else if ("uat".equals (runEnv)){
            url = "https://deliveryopenapi.st.meituan.com";
        }else if ("prod".equals (runEnv)){
            url = "https://deliveryopenapi.meituan.com";
        }
        return url;
    }


}
