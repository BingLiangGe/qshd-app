package com.gizwits.lease.device.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.cabinet.enums.CabinetAndrProtocolFrom;
import com.gizwits.lease.company.entity.*;
import com.gizwits.lease.company.service.*;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.CompanyUserPayType;
import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.constant.TimePackOrderFromType;
import com.gizwits.lease.constant.WalletEnum;
import com.gizwits.lease.device.battery.dto.BatteryUpdateDto;
import com.gizwits.lease.device.battery.dto.CabinetReportBatDto;
import com.gizwits.lease.device.dao.BatteryLossRecordDao;
import com.gizwits.lease.device.entity.BatteryLossRecord;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceExtBattery;
import com.gizwits.lease.device.entity.DeviceLaunchArea;
import com.gizwits.lease.device.entity.dto.DeviceLoseQueryDto;
import com.gizwits.lease.device.service.BatteryLossRecordService;
import com.gizwits.lease.device.service.DeviceExtBatteryService;
import com.gizwits.lease.device.service.DeviceLaunchAreaService;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.device.vo.BatteryLossRecordVo;
import com.gizwits.lease.dms.enums.BatterySourceEnums;
import com.gizwits.lease.dms.enums.BatteryStatus;
import com.gizwits.lease.enums.*;
import com.gizwits.lease.dms.service.IDmsBatteryService;
import com.gizwits.lease.enums.CapitalFlowType;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.fee.service.FeeStandardService;
import com.gizwits.lease.integral.StrategyService;
import com.gizwits.lease.integral.entity.Strategy;
import com.gizwits.lease.meituan.dto.offline.RefundLossRecordDto;
import com.gizwits.lease.meituan.dto.offline.RefundOfflineResultFindDto;
import com.gizwits.lease.meituan.service.MeituanRefundChargeOrderService;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.entity.OrderExtCabinet;
import com.gizwits.lease.order.service.IOrderBaseCommandLogService;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.order.service.OrderExtCabinetService;
import com.gizwits.lease.order.vo.LoseOrderVo;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.util.DateForFeeUtil;
import com.gizwits.lease.util.DateUtil;
import com.gizwits.lease.util.IntegralUtil;
import com.gizwits.lease.util.PageUtil;
import com.gizwits.lease.utils.TimeUtils;
import com.gizwits.lease.wallet.entity.UserWallet;
import com.gizwits.lease.wallet.entity.UserWalletChargeOrder;
import com.gizwits.lease.wallet.service.UserWalletChargeOrderService;
import com.gizwits.lease.wallet.service.UserWalletService;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;

import static java.math.BigDecimal.ROUND_HALF_DOWN;
import static java.math.BigDecimal.ROUND_HALF_UP;


/**
 * 电池丢失记录业务逻辑实现类
 */
@Service
public class BatteryLossRecordServiceImpl extends ServiceImpl<BatteryLossRecordDao, BatteryLossRecord> implements BatteryLossRecordService {

    @Autowired
    private DeviceLaunchAreaService deviceLaunchAreaService;

    @Autowired
    private UserWalletChargeOrderService userWalletChargeOrderService;

    @Autowired
    private UserWalletService userWalletService;

    @Autowired
    private UserService userService;

    @Autowired
    private CompanyUserService companyUserService;

    @Autowired
    private TimePackageOrderService timePackageOrderService;

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private CompanyWalletChargeOrderService companyWalletChargeOrderService;

    @Autowired
    private CompanyWalletUseRecordService companyWalletUseRecordService;

    @Autowired
    private OrderBaseService orderBaseService;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private BatteryLossRecordDao batteryLossRecordDao;

    @Autowired
    private OrderExtCabinetService orderExtCabinetService;

    @Autowired
    private CompanyWalletService companyWalletService;

    @Autowired
    private DeviceExtBatteryService deviceExtBatteryService;

    @Autowired
    private CompanyService companyService;

    @Autowired
    private IDmsBatteryService batteryService;

    @Autowired
    private IOrderBaseCommandLogService orderlogService;

    @Autowired
    private StrategyService strategyService;

    @Autowired
    private MeituanRefundChargeOrderService meituanRefundChargeOrderService;

    Logger logger = LoggerFactory.getLogger("BatteryLossRecordServiceImpl");

    /**
     * 根据订单号查询丢失恢复申请 实时计算的详细
     *
     * @param orderNo
     * @return
     */
    @Override
    public BatteryLossRecordVo selectBatteryLossRecordToOrderNo(String orderNo) {
        return batteryLossRecordDao.selectBatteryLossRecordToOrderNo(orderNo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoseOrderVo save(OrderBase o, SysUser sysUser, String reason) throws IOException {
        //TODO 判断是否美团用户 2020-3-4 11:15:11
        boolean isMtUser =false;
        List<RefundLossRecordDto> mtListResult= new ArrayList<>();

        Double money = 0.00; //清除的（保证金）金额
        double deductionFee = 0d; //清除的自费月卡金额
        double deductionFeeCompany = 0d; //清除的企业代缴月卡金额
        String orderNO = "";     //清除月卡的No
        String depositOrderNos = ""; //清除的押金订单号
        String depositComapanyOrderNos = ""; //清除的保证金押金流水号
        String strDate = "";     //清除月卡的时间
        Boolean isCompany = false; //是否企业用户
        Boolean isCompanyLose = false; //是否企业用户丢失
        Integer companyId = 0;//企业ID
        String companyName = "";//企业名称
        String lossRemake = reason;//丢失原因
        Company company = null;
        //投放地点id
        Integer launchAreaId = o.getLaunchAreaId();
        DeviceLaunchArea deviceLaunchArea = deviceLaunchAreaService.selectById(launchAreaId);
        //获得投放城市
        String city = deviceLaunchArea.getCity();
        String province = deviceLaunchArea.getProvince();
        User user = userService.selectById(o.getUserId());
        //判断是否企业用户
        CompanyUser companyUser = companyUserService.selectCompanyUser(user.getId());

        if(Objects.nonNull(user.getMtDriverId())){
            isMtUser =true;//美团用户
        }

        if (Objects.nonNull(companyUser)) {

            //取企业账号
            company = companyService.selectCompany(companyUser.getCompanyId());
            companyId = company.getId();
            companyName = company.getCompanyName();
            Integer userId = user.getId();
            //之前的逻辑查询的是企业有代缴了押金的才算是企业用户
            if(companyUser.getFee().doubleValue()>0) {
                isCompany = true;
                /** 最新的企业代缴的扣费规则，扣除企业用户 配置金额（默认399）,清空月卡 */
                //总月卡余额
                double totalBalance = 0d;
                List<TimePackageOrder> tpoList = timePackageOrderService.getUserValidOrderListByCity(userId,province,city);
                for (TimePackageOrder tpo : tpoList) {

                    Integer formType = tpo.getFormType();
                    Integer activeStatus = tpo.getActiveStatus();
                    Date activeTime = tpo.getActiveTime();
                    double fee = tpo.getFee().doubleValue();
                    double balance = 0d;
                    Date nowDate = new Date();

                    //取企业退月卡收费单价,12元/天
                    Double dailyPrice = company.getDailyPrice();
                    if (TimePackOrderFromType.COMPANYPAY.getType().equals(formType)) { //企业代缴
                        //月卡如果月卡代缴，按12元每天收费，计算剩余金额，补齐电池保证金；
                        if (TimePackageOrderActiveStatus.ACTIVATION.getCode().equals(activeStatus)) { //激活
                            int day = TimeUtils.dayDiff2(activeTime, nowDate); //使用时长
                            //使用金额
                            double useMoney = dailyPrice * day;
                            //余额
                            if (useMoney < fee) {
                                balance = fee - useMoney;
                                if(balance < 0){
                                    balance = 0.0d;
                                }
                            }
                        } else { //未激活
                            balance = fee;
                        }
                        deductionFeeCompany += balance;//待扣除的企业代缴月卡金额
                    } else if (TimePackOrderFromType.SELFPAY.getType().equals(formType)) { //自费
                        //月卡如果自费，1-3天内按10元/天收费，4-10天按12元/天收费，计算剩余金额，补齐电池保证金；
                        if (TimePackageOrderActiveStatus.ACTIVATION.getCode().equals(activeStatus)) { //激活
                            //退款阀值1
                            int flagDay = 10;
                            ////退款阀值2
                            int flagDay2 = 3;
                            //退款单价（月卡使用小于等于3天）
                            double unitPrice = SysConfigUtils.get(CommonSystemConfig.class).getUnitPrice();
                            //退款单价（月卡使用大于3天）
                            double unitPrice2 = SysConfigUtils.get(CommonSystemConfig.class).getUnitPrice2();
                            int day = TimeUtils.dayDiff2(activeTime, nowDate); //使用时长
                            double useMoney;
                            if(day > 3){ //大于10天扣全款,按12元每天计算,小于3天部分按10元每天计算
                                useMoney = unitPrice * flagDay2 + (unitPrice2 * (day-flagDay2));
                            } else {
                                useMoney = unitPrice * day;
                            }
                            balance = fee - useMoney;
                            if(balance < 0){
                                balance = 0.0d;
                            }
                        } else { //未激活
                            balance = fee;
                        }
                        deductionFee += balance;//待扣除的自费月卡金额
                    } else if (TimePackOrderFromType.COUPON.getType().equals(formType) || TimePackOrderFromType.COUPON_MONEY.getType().equals(formType)) { //优惠券 或者 抵扣券生成月卡
                        //标识月卡状态为丢失，余额取默认值0
                    }
                    //美团订单判断
                    if (Objects.nonNull(tpo.getMtTradeNo())) {
                        RefundLossRecordDto recordDto =new RefundLossRecordDto();
                        recordDto.setChargeOrderNo(tpo.getOrderNo());
                        recordDto.setTradeNo(tpo.getMtTradeNo());
                        recordDto.setProvince(tpo.getProvince());
                        recordDto.setCity(tpo.getCity());
                        recordDto.setFee(BigDecimal.valueOf(balance));
                        mtListResult.add(recordDto);
                    }

                    //总余额
                    totalBalance += balance;
                    //丢失月卡
                    tpo.setStatus(OrderStatus.LOSE.getCode());
                    //修改为已失效
                    tpo.setActiveStatus(TimePackageOrderActiveStatus.EXPIRED.getCode());
                    //加上2个退款时间和金额
                    orderNO += tpo.getOrderNo() + ",";
                    tpo.setRefundFee(BigDecimal.valueOf(0d));
                    tpo.setRefundTime(new Date());
                    tpo.updateById();
                    if (tpo.getFormType().equals(TimePackOrderFromType.COMPANYPAY.getType())) {
                        updateCompanyWalletChargeOrder(tpo.getOrderNo());
                    }
                }

                //清除企业押金记录
                companyUser.setFee(new BigDecimal(0.00).setScale(2));
                companyUserService.updateById(companyUser);

                //新订单流程-取企业账户保证金
                CompanyWallet companyWalletDeposit = companyWalletService.selectCompanyWallet(companyUser.getCompanyId(), WalletEnum.DEPOSIT.getCode());

                EntityWrapper<CompanyWalletChargeOrder> companyWalletChargeOrderEntityWrapper = new EntityWrapper<>();
                companyWalletChargeOrderEntityWrapper.eq("user_id", user.getId());
                companyWalletChargeOrderEntityWrapper.eq("wallet_type", WalletEnum.DEPOSIT.getCode());
                companyWalletChargeOrderEntityWrapper.eq("city", city);
                companyWalletChargeOrderEntityWrapper.eq("status", OrderStatus.FINISH.getCode());
                CompanyWalletChargeOrder companyWalletChargeOrder = companyWalletChargeOrderService.selectOne(companyWalletChargeOrderEntityWrapper);
                if (companyWalletChargeOrder != null) {

                    companyWalletChargeOrder.setStatus(OrderStatus.LOSE.getCode());
                    companyWalletChargeOrderService.updateById(companyWalletChargeOrder);

                    String userName = companyUser.getNickname();

                    String tradeNo = companyWalletChargeOrder.getChargeOrderNo();
                    depositComapanyOrderNos += tradeNo + ",";
                    /**
                     * 修改：
                     *  1、企业用户丢电池，减去企业账号配置的 Lose_deduction 金额
                     */

                    //取电池条码，判断电池类型 条码中：0Y，OY，KD，BC开头的为4814电池，其它为4818电池
                    //818电池扣deposit_lose_one_eight, 4814电池扣 deposit_lose_one_four
                    String batterySn = o.getBatterySn();
                    if (Objects.isNull(batterySn)) {
                        LeaseException.throwSystemException(LeaseExceEnums.ORDER_INVALID_BARSN_CODE);
                    }
                    double depositLose = company.getLoseDeduction().doubleValue();
                    if (companyWalletDeposit.getMoney() < depositLose) {
                        //当企业保证金不足以扣除时候，丢失失败
                        LeaseException.throwSystemException(LeaseExceEnums.COMPANYWALLET_NO_DEPOSIT_LOSE);
                    }
                    money = depositLose;   // 扣除企业保证金
                    //deductionFee = totalBalance;
                    //插入扣款流水记录
                    companyWalletUseRecordService.insertCompanyUserWalletUseRecord(companyWalletDeposit, depositLose, CompanyUserPayType.DEDUCT_THE_DEPOSIT.getCode(), tradeNo, companyUser.getUserId(), sysUser.getId(), sysUser.getUsername(), 0d);
                    //扣除保证金  账户余额 - 电池保证金 + 月卡月
                    companyWalletDeposit.setMoney(companyWalletDeposit.getMoney() - depositLose);
                    companyWalletService.updateById(companyWalletDeposit);

                    // 记录流水信息
                    DateForFeeUtil.createFlow(2, 2, 2, 2, new BigDecimal(0), new BigDecimal(money),
                            companyWalletDeposit.getCompanyId(), CapitalFlowType.DEDUCTION_DEPOSIT_ENTERPRISES.getCode(), false, 1);

                    //清理 user_wallet 绑定押金 企业
                    UserWallet userWallet = userWalletService.selectUserWallet(companyUser.getUserId(), WalletEnum.DEPOSIT.getCode(), companyUser.getProvince(), companyUser.getCity());
                    userWallet.setCompanyId(0);
                    userWallet.setCompanyName(" ");
                    userWallet.setUtime(new Date());
                    userWalletService.updateById(userWallet);
                    isCompanyLose = true;

                }
            }
        }

        //清除租用人钱包押金
        if (!isCompany) {

            EntityWrapper<UserWallet> entityWrapper = new EntityWrapper<>();
            entityWrapper.eq("user_id", user.getId());
            entityWrapper.eq("wallet_type", WalletEnum.DEPOSIT.getCode());
            entityWrapper.eq("city", city);
            UserWallet userWallet = userWalletService.selectOne(entityWrapper);
            money = userWallet.getMoney();
            userWallet.setMoney(0.00);
            userWalletService.updateById(userWallet);
            //清除充值记录
            EntityWrapper<UserWalletChargeOrder> userWalletChargeOrderEntityWrapper = new EntityWrapper<>();
            userWalletChargeOrderEntityWrapper.eq("status", OrderStatus.FINISH.getCode());
            userWalletChargeOrderEntityWrapper.eq("user_id", user.getId());
            userWalletChargeOrderEntityWrapper.eq("city", city);
            UserWalletChargeOrder userWalletChargeOrder = userWalletChargeOrderService.selectOne(userWalletChargeOrderEntityWrapper);
            if (userWalletChargeOrder != null) {
                if (Objects.nonNull(userWalletChargeOrder.getMtTradeNo())) {
                    RefundLossRecordDto recordDto =new RefundLossRecordDto();
                    recordDto.setChargeOrderNo(userWalletChargeOrder.getChargeOrderNo());
                    recordDto.setTradeNo(userWalletChargeOrder.getMtTradeNo());
                    recordDto.setProvince(userWalletChargeOrder.getProvince());
                    recordDto.setCity(userWalletChargeOrder.getCity());
                    recordDto.setFee(BigDecimal.valueOf(money));
                    mtListResult.add(recordDto);
                }
                userWalletChargeOrder.setStatus(OrderStatus.LOSE.getCode());
                userWalletChargeOrderService.updateById(userWalletChargeOrder);
                depositOrderNos += userWalletChargeOrder.getChargeOrderNo() + ",";

                // 记录流水信息
                DateForFeeUtil.createFlow(2,2,2,1,new BigDecimal(0),new BigDecimal(money),
                        userWallet.getUserId(), CapitalFlowType.USER_DEPOSIT_DEDUCTION.getCode(),true,1);


            }
        }


        //清除租用人月租卡

        if (!isCompanyLose) {
            //是否企业扣除过丢失保证金
            //查询冻结、激活、未激活月卡
            List<TimePackageOrder> tpoList = timePackageOrderService.getUserValidOrderListByCity(user.getId(),province,city);
            if (Objects.nonNull(tpoList)) {

                Integer userId = user.getId();
                for (TimePackageOrder tpo : tpoList) {

                    Integer formType = tpo.getFormType();
                    Integer activeStatus = tpo.getActiveStatus();
                    Date activeTime = tpo.getActiveTime();
                    double fee = tpo.getFee().doubleValue();
                    double balance = 0d;
                    Date nowDate = new Date();
                    Double dailyPrice = Double.valueOf(12);
                    if (TimePackOrderFromType.COMPANYPAY.getType().equals(formType)) { //企业代缴
                        //取企业账号
                        if(Objects.nonNull(company)){
                            //取企业退月卡收费单价,12元/天
                            dailyPrice = company.getDailyPrice();
                        }
                        //月卡如果月卡代缴，按12元每天收费，计算剩余金额，补齐电池保证金；
                        if (TimePackageOrderActiveStatus.ACTIVATION.getCode().equals(activeStatus)) { //激活
                            int day = TimeUtils.dayDiff2(activeTime, nowDate); //使用时长
                            //使用金额
                            double useMoney = dailyPrice * day;
                            //余额
                            if (useMoney < fee) {
                                balance = fee - useMoney;
                                if(balance < 0){
                                    balance = 0.0d;
                                }
                            }
                        } else { //未激活
                            balance = fee;
                        }
                        deductionFeeCompany += balance;//待扣除的企业代缴月卡金额
                    } else if (TimePackOrderFromType.SELFPAY.getType().equals(formType)) { //自费
                        //月卡如果自费，1-3天内按10元/天收费，4-10天按12元/天收费，计算剩余金额，补齐电池保证金；
                        if (TimePackageOrderActiveStatus.ACTIVATION.getCode().equals(activeStatus)) { //激活
                            //退款阀值1
                            int flagDay = 10;
                            ////退款阀值2
                            int flagDay2 = 3;
                            //退款单价（月卡使用小于等于3天）
                            double unitPrice = SysConfigUtils.get(CommonSystemConfig.class).getUnitPrice();
                            //退款单价（月卡使用大于3天）
                            double unitPrice2 = SysConfigUtils.get(CommonSystemConfig.class).getUnitPrice2();
                            int day = TimeUtils.dayDiff2(activeTime, nowDate); //使用时长
                            double useMoney;
                            if(day > 3){ //大于10天扣全款,按12元每天计算,小于3天部分按10元每天计算
                                useMoney = unitPrice * flagDay2 + (unitPrice2 * (day-flagDay2));
                            } else {
                                useMoney = unitPrice * day;
                            }
                            balance = fee - useMoney;
                            if(balance < 0){
                                balance = 0.0d;
                            }
                        } else { //未激活
                            balance = fee;
                        }
                        deductionFee += balance;//待扣除的自费月卡金额
                    } else if (TimePackOrderFromType.COUPON.getType().equals(formType) || TimePackOrderFromType.COUPON_MONEY.getType().equals(formType)) { //优惠券 或者 抵扣券生成月卡
                        //标识月卡状态为丢失，余额取默认值0
                    }
                    //美团订单判断
                    if (Objects.nonNull(tpo.getMtTradeNo())) {
                        RefundLossRecordDto recordDto =new RefundLossRecordDto();
                        recordDto.setChargeOrderNo(tpo.getOrderNo());
                        recordDto.setTradeNo(tpo.getMtTradeNo());
                        recordDto.setProvince(tpo.getProvince());
                        recordDto.setCity(tpo.getCity());
                        recordDto.setFee(BigDecimal.valueOf(balance));
                        mtListResult.add(recordDto);
                    }
                    //丢失月卡
                    tpo.setStatus(OrderStatus.LOSE.getCode());
                    //修改为已失效
                    tpo.setActiveStatus(TimePackageOrderActiveStatus.EXPIRED.getCode());
                    //加上2个退款时间和金额
                    orderNO += tpo.getOrderNo() + ",";
                    tpo.setRefundFee(BigDecimal.valueOf(0d));
                    tpo.setRefundTime(new Date());
                    if (tpo.getFormType().equals(TimePackOrderFromType.COMPANYPAY.getType())) {
                        updateCompanyWalletChargeOrder(tpo.getOrderNo());
                    }
                }

                if(tpoList.size()>0) {
                    timePackageOrderService.updateBatchById(tpoList);
                }
            }
        }

        BigDecimal feeDB = new BigDecimal(deductionFee).setScale(2, ROUND_HALF_UP);
        BigDecimal feeDBCompany = new BigDecimal(deductionFeeCompany).setScale(2, ROUND_HALF_UP);

        SysUser currentUser = sysUserService.getCurrentUser();
        BatteryLossRecord batteryLossRecord = new BatteryLossRecord();
        batteryLossRecord.setCtime(new Date());
        batteryLossRecord.setOrderNos(orderNO);
        batteryLossRecord.setOrderNo(o.getOrderNo());
        batteryLossRecord.setDepositOrderNos(depositOrderNos);//扣除押金单号
        batteryLossRecord.setDepositComapanyOrderNos(depositComapanyOrderNos);//扣除的企业保证金流水号
        if (companyId > 0) {
            batteryLossRecord.setCompanyName(companyName);//企业名称
            batteryLossRecord.setCompanyId(companyId);//企业ID
        }
        String batterySno = "";
        batterySno = o.getBatterySn();
        if (StringUtils.isEmpty(batterySno)) {
            OrderExtCabinet orderExtCabinet = orderExtCabinetService.selectById(o.getOrderNo());
            if (Objects.isNull(orderExtCabinet)) {
                logger.error("=========" + o.getBatterySn());
                DeviceExtBattery deviceExtBattery = deviceExtBatteryService.getDeviceExtBatteryByBarCode(orderExtCabinet.getBatteryBarCode());
                if (Objects.nonNull(deviceExtBattery)) {
                    batterySno = deviceExtBattery.getBarCode();

                } else {
                    if (StringUtils.isEmpty(batterySno)) {
                        LeaseException.throwSystemException(LeaseExceEnums.BATTERY_FREE_RECORDING);
                    }
                }

            } else {
                if(Objects.isNull(orderExtCabinet.getBatteryBarCode())){
                    DeviceExtBattery deviceExtBattery = deviceExtBatteryService.getDeviceExtBatteryByBarCode(orderExtCabinet.getBatteryBarCode());
                    if (Objects.nonNull(deviceExtBattery)) {
                        batterySno = deviceExtBattery.getBarCode();

                    } else {
                        if (StringUtils.isEmpty(batterySno)) {
                            LeaseException.throwSystemException(LeaseExceEnums.BATTERY_FREE_RECORDING);
                        }
                    }
                }else {
                    batterySno =orderExtCabinet.getBatteryBarCode();
                }
            }
        }

        // 清除积分 如果有配置 清除配置积分  如果配置为0 清除所有积分
        Integer availableIntegral =  user.getAvailableIntegral();
        Strategy strategy = strategyService.selectOne(new EntityWrapper<Strategy>().eq("strategy_key",StrategyKey.LOSE.getCode()));
        if(strategy.getScore() > 0){
            if(strategy.getScore() > availableIntegral){
                user.setAvailableIntegral(0);
                strategy.setScore(availableIntegral);
                IntegralUtil.createIntegralRecords(StrategyKey.LOSE.getCode(),user.getId(),null);
            }else {
                user.setAvailableIntegral(availableIntegral - strategy.getScore());
                IntegralUtil.createIntegralRecords(StrategyKey.LOSE.getCode(),user.getId(),null);
            }
        }else {
            IntegralUtil.createIntegralRecords(StrategyKey.LOSE.getCode(),user.getId(),availableIntegral);
            logger.error("丢失订单{},清楚用户积分:{}",orderNO,availableIntegral);
            user.setAvailableIntegral(0);
            userService.updateById(user);
        }

        // 生成积分记录
//                IntegralUtil.createRecord(user,strategy,9);

        batteryLossRecord.setSno(batterySno);
        batteryLossRecord.setSysUserId(currentUser.getId());
        batteryLossRecord.setUserId(user.getId());
        batteryLossRecord.setDeposit(money);
        batteryLossRecord.setDeductTime(strDate);
        batteryLossRecord.setCompany(isCompany);
        batteryLossRecord.setFee(feeDB.doubleValue());//扣除的自费代缴月卡金额
        batteryLossRecord.setCompanyFee(feeDBCompany.doubleValue());//扣除的企业代缴月卡金额
        batteryLossRecord.setLossRemake(lossRemake);//丢失原因
        batteryLossRecord.setDepositOrderNos(depositOrderNos);
        batteryLossRecord.setProvince(province);
        batteryLossRecord.setCity(city);
        batteryLossRecord.insert();

        BigDecimal LossSumFee = feeDB.add(feeDBCompany);

        LoseOrderVo loseOrderVo = new LoseOrderVo();
        loseOrderVo.setMoney(money);
        loseOrderVo.setFee(LossSumFee);
        // 记录扣除的租金总流水信息
        DateForFeeUtil.createFlow(2,2,2,1,new BigDecimal(0),LossSumFee,
                user.getId(), CapitalFlowType.USES_MONTHLY_RENT_DEDUCTION.getCode(),true,1);
        //更新订单状态
        OrderBase orderBase = orderBaseService.getOrderBaseByOrderNo(o.getOrderNo());
        orderBase.setOrderStatus(OrderStatus.LOSE.getCode());
        orderBase.setUtime(new Date());
        //计算订单时长 set
        Double rentalDuration = getRentalDuration(orderBase);
        orderBase.setRentalDuration(rentalDuration);
        orderBaseService.updateById(orderBase);

        orderBaseService.sysUserFinshOrderBaseForWidgetAppPollingStatus (orderBase);


        //更新电池在线状态
        Device device = deviceService.selectById(batterySno);
//        Device device = deviceService.selectById(orderExtCabinetService.selectById(o.getOrderNo()).getBatterySno());
        if (device != null) {
            device.setUtime(new Date());
            device.setActivateStatus(3);
            device.setLoseTime(new Date());
            deviceService.updateById(device);
        }

        String message = "管理员" + sysUser.getUsername() + "操作电池丢失，条码：" + o.getBatterySn()
                + " 扣除 押金：" + loseOrderVo.getMoney() + " 租金：" + loseOrderVo.getFee() + " 用户昵称：" + user.getNickname() + " 用户ID：" + user.getId() + " 手机号：" + user.getMobile();
        if (isCompany) {
            message += "企业：" + companyUser.getCompanyName() + " 员工加入时间：" + companyUser.getJoinTime();
        }
        orderlogService.savaCommandLog(o.getOrderNo(), CommandLogType.SYS_USER_LOSS_ORDER.getDesc(), o.getMac(), null,
                o.getBatterySn(), Integer.valueOf(CommandLogType.SYS_USER_LOSS_ORDER.getType()), null, message, null, null,
                CabinetAndrProtocolFrom.BACKEND_JS.getType());

        BatteryUpdateDto batteryUpdateDto = new BatteryUpdateDto();
        List<BatteryUpdateDto> mBatUpdateDtoList = new ArrayList<>();
        batteryUpdateDto.setCabinetIndex(o.getRentalCabinetIndex());
        batteryUpdateDto.setBarCode(o.getBatterySn());
        batteryUpdateDto.setOrderNo(o.getOrderNo());
        batteryUpdateDto.setBatteryStatus(BatteryStatus.LOSS.getCode());
        batteryUpdateDto.setRemark("电池丢失" + "操纵管理员:" + sysUser.getUsername());
        batteryUpdateDto.setSource(BatterySourceEnums.BACKEND.getCode());
        mBatUpdateDtoList.add(batteryUpdateDto);
        CabinetReportBatDto cabinetReportBatDto = new CabinetReportBatDto();
        cabinetReportBatDto.setCabinetMac(o.getRentalCabinetMac());
        cabinetReportBatDto.setBatteryUpdateDtoList(mBatUpdateDtoList);
        batteryService.updateBatteryStatus(cabinetReportBatDto);

        //TODO 处理美团用户推送 如果有美团扣除订单，则需要进行记录
        if(mtListResult.size()>0){
            //如果不存在，则无美团订单,不插入记录
            meituanRefundChargeOrderService.insertMtLossRecordrefundResult(user,mtListResult,isMtUser,message);
        }

        return loseOrderVo;
    }

    /**
     * 计算租借时长   归还时间 - 创建时间 = 租借时长
     *
     * @param orderBase
     * @return
     */
    @Override
    public Double getRentalDuration(OrderBase orderBase) {
        Date rentalTime = orderBase.getCtime();
        Date returnTime;
        if (Objects.nonNull(orderBase.getReturnTime())) {
            returnTime = orderBase.getReturnTime();
        } else {
            returnTime = new Date();
        }
        if (Objects.nonNull(rentalTime) && Objects.nonNull(returnTime)) {
            double rentalDuration = (double) returnTime.getTime() / 1000 / 60 - (double) rentalTime.getTime() / 1000 / 60;
            return rentalDuration;
        }
        return null;
    }


    public void updateCompanyWalletChargeOrder(String orderNo) {
        CompanyWalletChargeOrder companyWalletChargeOrder = companyWalletChargeOrderService.selectById(orderNo);
        if (companyWalletChargeOrder != null) {
            companyWalletChargeOrder.setStatus(OrderStatus.LOSE.getCode());
            companyWalletChargeOrderService.updateById(companyWalletChargeOrder);
        }
    }

    @Override
    public Page<BatteryLossRecordVo> getPage(Pageable<DeviceLoseQueryDto> pageable) {
        DeviceLoseQueryDto deviceLoseQueryDto = pageable.getQuery();
        Integer pagesize = pageable.getSize();
        Integer current = pageable.getCurrent();
        Integer start = (current - 1) * pagesize;
        deviceLoseQueryDto.setPageSize(pagesize);
        deviceLoseQueryDto.setStart(start);
        List<BatteryLossRecordVo> batteryLossRecords = batteryLossRecordDao.listPage(pageable, deviceLoseQueryDto);
        /*String[] orderNos = null;
        int remainderDay = 0;
        int card_day_selfpay = 0, card_day_companypay = 0, card_day_coupon = 0, card_day_blocked = 0;
        BigDecimal remainderCompanyMoney = new BigDecimal(0d);
        Map<String,Integer> cardDayInfo = new HashMap<>();
        //初始化天数 为0
        *//*ArrayList<LossApplyCardInfoDto> arrayList;*//*

        for (BatteryLossRecordVo vo : batteryLossRecords) {
            *//*arrayList =new ArrayList<>();*//*
            remainderDay = 0;
            remainderCompanyMoney = new BigDecimal(0d);
            card_day_selfpay = 0;//自费
            card_day_companypay = 0;//企业
            card_day_coupon = 0;//优惠券
            card_day_blocked = 0;//冻结返还
            if (Objects.nonNull(vo.getOrderNos())) {
                if (vo.getOrderNos().endsWith(",")) {//判断最后一位是不是逗号
                    orderNos = vo.getOrderNos().substring(0, vo.getOrderNos().length() - 1).split(",");
                } else {
                    orderNos = vo.getOrderNos().split(",");
                }
                logger.warn("orderNos:{}", orderNos);
                int auditstatus = Objects.isNull(vo.getAuditStatus()) ? 0:vo.getAuditStatus();

                //查询每一个月租订单号的的有效期以及计算剩余天数
                if (auditstatus<1) {
                    List<TimePackageOrder> timePackageOrderList = timePackageOrderService.getTimePackOrderListTOorderNos(orderNos, vo.getUserId());
                    for (TimePackageOrder timePackageOrder : timePackageOrderList) {
                        if (timePackageOrder.getFormType().equals(TimePackOrderFromType.COMPANYPAY.getType())) {
                            logger.warn("企业代缴：{}", timePackageOrder.getOrderNo());
                            //判断是否有激活到期时间，如果没有，则返回整数金额，和月卡天数
                            if (Objects.nonNull(timePackageOrder.getValidTime())) {
                                //月卡剩余有效天数
                                Integer Remainingday = TimeUtils.dayDiff(new Date(), timePackageOrder.getValidTime());
                                BigDecimal remain = new BigDecimal((timePackageOrder.getFee().doubleValue() - ((timePackageOrder.getNum() - Remainingday) * 12)));
                                remainderCompanyMoney = remainderCompanyMoney.add(remain.doubleValue() > 0 ? remain : new BigDecimal(0d));

                                card_day_companypay += Remainingday>0? 0:remainderDay;
                            } else {
                                //月卡剩余有效天数
                                BigDecimal remain = timePackageOrder.getFee();
                                remainderCompanyMoney = remainderCompanyMoney.add(remain.doubleValue() > 0 ? remain : new BigDecimal(0d));

                                card_day_companypay += timePackageOrder.getNum();
                            }

                        } else {
                            if (Objects.nonNull(timePackageOrder.getValidTime())) {
                                int t_num = TimeUtils.dayDiff(new Date(), timePackageOrder.getValidTime());
                                if (t_num > 0) {
                                    //月卡剩余有效天数
                                    remainderDay += t_num;

                                    if (timePackageOrder.getFormType().equals(TimePackOrderFromType.SELFPAY.getType())) {
                                        card_day_selfpay += t_num;
                                    } else if (timePackageOrder.getFormType().equals(TimePackOrderFromType.BLOCKED.getType())) {
                                        card_day_blocked += t_num;
                                    } else if (timePackageOrder.getFormType().equals(TimePackOrderFromType.COUPON.getType())) {
                                        card_day_coupon += t_num;
                                    }
                                }


                            } else {
                                //月卡剩余有效天数
                                remainderDay += timePackageOrder.getNum();

                                if (timePackageOrder.getFormType().equals(TimePackOrderFromType.SELFPAY.getType())) {
                                    card_day_selfpay += timePackageOrder.getNum();
                                } else if (timePackageOrder.getFormType().equals(TimePackOrderFromType.BLOCKED.getType())) {
                                    card_day_blocked += timePackageOrder.getNum();
                                } else if (timePackageOrder.getFormType().equals(TimePackOrderFromType.COUPON.getType())) {
                                    card_day_coupon += timePackageOrder.getNum();
                                }
                            }

                            remainderCompanyMoney.add(new BigDecimal(0d));
                        }
                        logger.warn("remainderCompanyMoney：{},remainderDay{}:", remainderCompanyMoney, remainderDay);

                    }
                }

                cardDayInfo.put(TimePackOrderFromType.SELFPAY.getTypeName(), card_day_selfpay);//个人自费
                cardDayInfo.put(TimePackOrderFromType.COMPANYPAY.getTypeName(), card_day_companypay);//企业代缴
                cardDayInfo.put(TimePackOrderFromType.COUPON.getTypeName(), card_day_coupon);//优惠券
                cardDayInfo.put(TimePackOrderFromType.BLOCKED.getTypeName(), card_day_blocked);//冻结月卡返卷

            *//*arrayList.add( new LossApplyCardInfoDto(TimePackOrderFromType.SELFPAY.getType(),TimePackOrderFromType.SELFPAY.getTypeName(),card_day_selfpay));//个人自费
            arrayList.add( new LossApplyCardInfoDto(TimePackOrderFromType.COMPANYPAY.getType(),TimePackOrderFromType.COMPANYPAY.getTypeName(),card_day_companypay));//企业代缴
            arrayList.add( new LossApplyCardInfoDto(TimePackOrderFromType.COUPON.getType(),TimePackOrderFromType.COUPON.getTypeName(),card_day_coupon));//优惠券
            arrayList.add( new LossApplyCardInfoDto(TimePackOrderFromType.BLOCKED.getType(),TimePackOrderFromType.BLOCKED.getTypeName(),card_day_blocked));//冻结月卡返卷
*//*
                vo.setRemainderDay(remainderDay);
                vo.setRemainderCompanyMoney(remainderCompanyMoney);
                vo.setRemainderDayInfo(JSONObject.toJSONString(cardDayInfo));
            }

        }*/
        Page<BatteryLossRecordVo> result = new Page<>();
        result.setRecords(batteryLossRecords);
        return PageUtil.buildPageData(pageable, batteryLossRecords, pageable.getTotal());
    }
}
