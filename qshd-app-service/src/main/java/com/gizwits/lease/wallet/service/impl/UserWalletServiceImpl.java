package com.gizwits.lease.wallet.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.company.entity.CompanyUser;
import com.gizwits.lease.company.service.CompanyService;
import com.gizwits.lease.company.service.CompanyUserService;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.*;
import com.gizwits.lease.coupon.dao.CouponActiveBuyOneFreeOneDao;
import com.gizwits.lease.coupon.entity.CouponActiveBuyOneFreeOne;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.event.EventDeviceStatusTypeEnum;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.enums.CapitalFlowType;
import com.gizwits.lease.enums.StrategyKey;
import com.gizwits.lease.enums.TimePackageOrderActiveStatus;
import com.gizwits.lease.enums.UserLevernameEmums;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.fee.entity.FeeStandard;
import com.gizwits.lease.fee.service.FeeStandardService;
import com.gizwits.lease.integral.RecordService;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.packages.dto.TimePackageOrderList;
import com.gizwits.lease.packages.entity.SysConfPackage;
import com.gizwits.lease.packages.entity.TimePackageBlocked;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.gizwits.lease.packages.service.SysConfPackageService;
import com.gizwits.lease.packages.service.TimePackageOrderBlockedService;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.trade.entity.TradeBase;
import com.gizwits.lease.trade.service.TradeBaseService;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.service.TestUserService;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.util.AreaUtil;
import com.gizwits.lease.util.DateForFeeUtil;
import com.gizwits.lease.util.EventUtil;
import com.gizwits.lease.util.IntegralUtil;
import com.gizwits.lease.utils.TimeUtils;
import com.gizwits.lease.wallet.dao.UserDelayDepositRecordDao;
import com.gizwits.lease.wallet.dao.UserWalletDao;
import com.gizwits.lease.wallet.dto.WalletPayDto;
import com.gizwits.lease.wallet.entity.*;
import com.gizwits.lease.wallet.service.*;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;

/**
 * <p>
 * 用户钱包表 服务实现类
 * </p>
 *
 * @author yinhui
 * @since 2017-07-28
 */
@Service
public class UserWalletServiceImpl extends ServiceImpl<UserWalletDao, UserWallet> implements UserWalletService {

    protected final static Logger logger = LoggerFactory.getLogger("PAY_LOGGER");
    @Autowired
    private UserService userService;

    @Autowired
    private UserWalletUseRecordService userWalletUseRecordService;

    @Autowired
    private OrderBaseService orderBaseService;
    @Autowired
    private RechargeMoneyService rechargeMoneyService;
    @Autowired
    private TradeBaseService tradeBaseService;
    @Autowired
    private UserWalletChargeOrderService userWalletChargeOrderService;
    @Autowired
    private DeviceService deviceService;
    @Autowired
    private TestUserService testUserService;
    @Autowired
    private TimePackageOrderService timePackageOrderService;
    @Autowired
    private CompanyUserService companyUserService;

    @Autowired
    private EventUtil eventUtil;

    @Autowired
    private SysConfPackageService sysConfPackageService;

    @Autowired
    private TimePackageOrderBlockedService timePackageOrderBlockedService;

    @Autowired
    private RecordService recordService;

    @Autowired
    private FeeStandardService feeStandardService;

    @Autowired
    private UserWalletIgnoreService userWalletIgnoreService;

    @Autowired
    CouponActiveBuyOneFreeOneDao couponActiveBuyOneFreeOneDao;

    @Autowired
    private UserDelayDepositRecordDao userDelayDepositRecordDao;

    @Autowired
    private UserDelayDepositRecordService userDelayDepositRecordService;

    @Autowired
    private CompanyService companyService;

    @Override
    public UserWallet selectUserWallet(Integer userId, Integer walletType) {
        return selectUserWallet(userId, walletType, null, null);
    }

    @Override
    public UserWallet selectUserWallet(Integer userId, Integer walletType, String province, String city) {
        if (Objects.isNull(userId) || Objects.isNull(walletType)) {
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        logger.info("查询钱包：用户id=" + userId + "，钱包类型=" + walletType);
        EntityWrapper<UserWallet> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("user_id", userId).eq("wallet_type", walletType);
        AreaUtil.wrapLike(entityWrapper, province, city);
        UserWallet userWallet = selectOne(entityWrapper);
        if (Objects.isNull(userWallet)) {
            userWallet = create(userId, walletType, province, city);
        }
        return userWallet;
    }

    /**
     * 更新钱包余额，兼容对于钱包充值单和消费订单的处理
     *
     * @param userId
     * @param fee
     * @param discountMoney
     * @param operatorType
     * @param tradeNo
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserWallet updateMoney(Integer userId, Double fee, Double discountMoney, Integer operatorType, String tradeNo) {
        logger.info("钱包操作：类型=" + operatorType + ",金额=" + fee + "，赠送金额=" + discountMoney + "，用户id=" + userId);
        logger.info("交易号=" + tradeNo);
        TradeBase tradeBase = tradeBaseService.selectByTradeNo(tradeNo);
        if (Objects.isNull(tradeBase)) {
            LeaseException.throwSystemException(LeaseExceEnums.ENTITY_NOT_EXISTS);
        }
        UserWalletChargeOrder chargeOrder = userWalletChargeOrderService.selectById(tradeBase.getOrderNo());

        //押金单
        if (Objects.nonNull(chargeOrder) && chargeOrder.getWalletType().equals(WalletEnum.DEPOSIT.getCode()) && Objects.equals(UserWalletUseEnum.RECHARGE.getCode(), operatorType)) {
            logger.info("押金充值成功，更新钱包余额 ，userId ：" + userId);
            // 如果充值单包含了城市信息，代表是专门为这个城市充值的，钱包里也要记录城市信息
            UserWallet userWallet = addMoney(userId, WalletEnum.DEPOSIT.getCode(), chargeOrder.getFee(), chargeOrder.getProvince(), chargeOrder.getCity());
            userWalletUseRecordService.insertUserWalletUseRecord(userWallet, fee, UserWalletUseEnum.DEPOSIT.getCode(), tradeNo);
            return userWallet;
        }

        //充值或消费单
        UserWallet userWallet = selectUserWallet(userId, WalletEnum.BALENCE.getCode());
        UserWallet discountWallet = null;
        if (Objects.nonNull(discountMoney) && discountMoney > 0) {
            discountWallet = selectUserWallet(userId, WalletEnum.DISCOUNT.getCode());
        }

        //充值
        if (Objects.equals(UserWalletUseEnum.RECHARGE.getCode(), operatorType)) {
            if (Objects.nonNull(discountWallet)) {
                discountWallet.setMoney(discountWallet.getMoney() + discountMoney);
                discountWallet.setUtime(new Date());
                updateById(discountWallet);
                userWalletUseRecordService.insertUserWalletUseRecord(discountWallet, fee, operatorType, tradeNo);
            } else {
                userWallet.setMoney(userWallet.getMoney() + fee);
                userWallet.setUtime(new Date());
                updateById(userWallet);
                userWalletUseRecordService.insertUserWalletUseRecord(userWallet, fee, operatorType, tradeNo);
            }

            //支付 优先使用优惠金额
        } else if (Objects.equals(UserWalletUseEnum.PAY.getCode(), operatorType)) {
            if (Objects.isNull(discountWallet)) {
                userWallet.setMoney(userWallet.getMoney() - fee);
                userWallet.setUtime(new Date());
                userWalletUseRecordService.insertUserWalletUseRecord(userWallet, fee, operatorType, tradeNo);
                updateById(userWallet);
            } else {
                Double surpls = fee - discountWallet.getMoney();
                if (surpls <= 0) {
                    //优惠金额足以支付
                    discountWallet.setMoney(discountWallet.getMoney() - fee);
                    userWalletUseRecordService.insertUserWalletUseRecord(discountWallet, fee, operatorType, tradeNo);
                    userWalletUseRecordService.insertUserWalletUseRecord(userWallet, 0.0, operatorType, tradeNo);
                } else {
                    //扣除优惠金额 一部分余额
                    Double momey = discountWallet.getMoney();
                    discountWallet.setMoney(0.0);
                    userWalletUseRecordService.insertUserWalletUseRecord(discountWallet, momey, operatorType, tradeNo);
                    userWallet.setMoney(userWallet.getMoney() - surpls);
                    userWalletUseRecordService.insertUserWalletUseRecord(userWallet, surpls, operatorType, tradeNo);
                    userWallet.setUtime(new Date());
                    discountWallet.setUtime(new Date());
                }
                updateById(userWallet);
                updateById(discountWallet);
            }
        } else if (Objects.nonNull(chargeOrder) && Objects.equals(UserWalletUseEnum.REFUND.getCode(), operatorType)) {//押金退款
            UserWallet deposit = selectUserWallet(userId, WalletEnum.DEPOSIT.getCode(), chargeOrder.getProvince(), chargeOrder.getCity());
            double setfee = fee;
            //判断退款金额等同于订单金额，否则为部分退款
            if(fee.compareTo(chargeOrder.getFee())== -1){// fee<chargeOrder.getFee()
                deposit.setMoney(deposit.getMoney() - fee);
            }
            if(fee.compareTo(chargeOrder.getFee())>= 0){// fee>chargeOrder.getFee() //==0金额相同
                deposit.setMoney(deposit.getMoney() - chargeOrder.getFee());
                setfee = chargeOrder.getFee();
            }

            Double refundFee = chargeOrder.getRefundFee();
            if(deposit.getOverdueMoney()>0){
                if(Objects.isNull(refundFee)){
                    refundFee = 0d;
                }
                Double overdueMoney = chargeOrder.getFee() - refundFee;
                if(deposit.getOverdueMoney()>=overdueMoney){
                    deposit.setOverdueMoney(deposit.getOverdueMoney()-overdueMoney);
                }else{
                    deposit.setOverdueMoney(0d);
                }

                DateForFeeUtil.createFlow(2, 1, 1, 1,
                        new BigDecimal(0), new BigDecimal(overdueMoney), deposit.getUserId(),
                        CapitalFlowType.OVERDUE_MONEY_DEPOSIT_PAY.getCode(), false, 1, deposit.getCity());

            }

            deposit.setUtime(new Date());
            updateById(deposit);
            userWalletUseRecordService.insertUserWalletUseRecord(deposit, fee, operatorType, tradeNo);

            // 记录流水
            DateForFeeUtil.createFlow(2,2,2,1,
                    new BigDecimal(0),new BigDecimal(refundFee),deposit.getUserId(),
                    CapitalFlowType.DEPOSIT_REFUND.getCode(),false,1);

            // 如果 不是 丢失归还 那么进行积分扣除
//            Record record = recordService.selectOne(new EntityWrapper<Record>().eq("user_id",userId).orderBy("ctime",false));
            if(!chargeOrder.getStatus().equals(OrderStatus.LOSE_REMAND.getCode())){
                // 押金退款扣除积分
                try {
                    IntegralUtil.createIntegralRecords(StrategyKey.RETIREMENT.getCode(),userId,-chargeOrder.getFee().intValue());
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

        }
        return userWallet;
    }

    /**
     * 美团操作退款，更新钱包余额
     * 更新钱包余额，兼容对于钱包充值单和消费订单的处理
     *
     * @param userId
     * @param fee
     * @param discountMoney
     * @param operatorType
     * @param chargeOrderNo
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserWallet updateMeituanMoney(Integer userId, Double fee, Double discountMoney, Integer operatorType,String chargeOrderNo) {
        logger.info("美团申请退款-钱包操作：类型=" + operatorType + ",金额=" + fee + "，赠送金额=" + discountMoney + "，用户id=" + userId+",订单号="+chargeOrderNo);

        UserWalletChargeOrder chargeOrder = userWalletChargeOrderService.selectById(chargeOrderNo);
        //充值或消费单
        UserWallet userWallet = selectUserWallet(userId, WalletEnum.BALENCE.getCode());
        UserWallet discountWallet = null;
        if (Objects.nonNull(discountMoney) && discountMoney > 0) {
            discountWallet = selectUserWallet(userId, WalletEnum.DISCOUNT.getCode());
        }

        if (Objects.nonNull(chargeOrder) && Objects.equals(UserWalletUseEnum.REFUND.getCode(), operatorType)) {//押金退款
            UserWallet deposit = selectUserWallet(userId, WalletEnum.DEPOSIT.getCode(), chargeOrder.getProvince(), chargeOrder.getCity());
            double setfee = fee;
            //判断退款金额等同于订单金额，否则为部分退款
            if(fee.compareTo(chargeOrder.getFee())== -1){// fee<chargeOrder.getFee()
                deposit.setMoney(deposit.getMoney() - fee);
            }
            if(fee.compareTo(chargeOrder.getFee())>= 0){// fee>chargeOrder.getFee() //==0金额相同
                deposit.setMoney(deposit.getMoney() - chargeOrder.getFee());
                setfee = chargeOrder.getFee();
            }
            deposit.setUtime(new Date());
            updateById(deposit);
            userWalletUseRecordService.insertUserWalletUseRecord(deposit, setfee, operatorType, null);

        }
        return userWallet;
    }

    private UserWallet create(Integer userId, Integer walletType, String province, String city) {
        UserWallet userWallet = new UserWallet();
        userWallet.setCtime(new Date());
        userWallet.setUtime(new Date());
        userWallet.setProvince(province);
        userWallet.setCity(city);
        User user = userService.getUserByIdOrOpenidOrMobile(userId + "");
        if (!ParamUtil.isNullOrEmptyOrZero(user)) {
            userWallet.setUsername(user.getNickname());
            userWallet.setUserId(userId);
        }

        userWallet.setWalletType(walletType);
        String wallet = WalletEnum.getWalletEnumm(walletType).getName();
        userWallet.setWalletName(wallet);
        userWallet.setMoney(0.00);
        userWallet.setCompanyId(0);
        userWallet.setDepositType(0);//押金类型（0=自费，1=代缴，2=延押）
        insert(userWallet);
        return userWallet;
    }

    private UserWallet addMoney(Integer userId, Integer walletType, Double money, String province, String city) {
        logger.info("userId :{},walletType :{},更新余额 money :{},province :{},city :{}", userId, walletType, money, province, city);
        UserWallet userWallet = selectUserWallet(userId, walletType, province, city);
        userWallet.setMoney(userWallet.getMoney() + money);
        userWallet.setDepositType(0);
        FeeStandard feeStandard = feeStandardService.getFeeStandard(city);
        if(Objects.nonNull(feeStandard)){
            userWallet.setServiceType(feeStandard.getServiceType());
        }
        updateById(userWallet);
        return userWallet;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void pay(WalletPayDto data) {
        User user = userService.getCurrentUser();
        if (Objects.isNull(user)) {
            LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
        }
       /* //判断该用户是否有使用中的订单
        List<OrderBase> unfinishOrderList = orderBaseService.findByUserIdAndStatus(user.getId(), OrderStatus.USING.getCode());
        if (unfinishOrderList != null && unfinishOrderList.size() > 0) {
            LeaseException.throwSystemException(LeaseExceEnums.HAS_UNFINISH_ORDER);
        }
*/
        //根据openid和orderNo获取订单信息
        UserWallet userWallet = selectUserWallet(user.getId(), WalletEnum.BALENCE.getCode());
        UserWallet discountWallet = selectUserWallet(user.getId(), WalletEnum.DISCOUNT.getCode());
        OrderBase orderBase = orderBaseService.getOrderBaseByOrderNo(data.getOrderNo());
        if (Objects.isNull(orderBase) || orderBase.getIsDeleted().equals(1)) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
        }
        //1.钱包里面的钱要比订单的钱要多才能支付
        if (orderBase.getAmount().compareTo(userWallet.getMoney() + discountWallet.getMoney()) > 0) {
            LeaseException.throwSystemException(LeaseExceEnums.BALANCE_NOT_ENOUGH);
        }
        // 获取设备当前订单
        boolean canRenew = false;
        OrderBase oldBase = orderBaseService.getDeviceLastUsingOrder(orderBase.getSno());
        // 如果是本人正在用，允许续费，否则报错设备非空闲
        if (oldBase != null && oldBase.getUserId().equals(user.getId())) {
            canRenew = true;
        }
        //判断设备是否可用租赁
        deviceService.checkDeviceIsRenting(orderBase.getSno(), canRenew);

        //兼容支付中的订单
        if (orderBase.getOrderStatus().equals(OrderStatus.PAYING.getCode())) {
            orderBase.setOrderStatus(OrderStatus.INIT.getCode());
        }
        //创建tradeBase
        TradeBase tradeBase = tradeBaseService.createTrade(orderBase.getOrderNo(), orderBase.getAmount(), "", PayType.BALANCE.getCode(), TradeOrderType.CONSUME.getCode());
        //先将订单状态更改为支付中
        orderBaseService.updateOrderStatusAndHandle(orderBase, OrderStatus.PAYING.getCode());
        //支付金额
        updateMoney(user.getId(), orderBase.getAmount(), orderBase.getPromotionMoney(), UserWalletUseEnum.PAY.getCode(), tradeBase.getTradeNo());
        orderBase.setPayTime(new Date());
        orderBase.setPayType(PayType.BALANCE.getCode());
        //2.更新订单状态
        orderBaseService.updateOrderStatusAndHandle(orderBase, OrderStatus.PAYED.getCode());
        //记录订单状态
        eventUtil.publish(orderBase, OrderStatus.PAYED.getCode(), EventDeviceStatusTypeEnum.USER_OPERATION, "支付完成的订单");
    }

    @Override
    public void refund(OrderBase orderBase, TradeBase tradeBase) {
        User user = userService.selectById(orderBase.getUserId());
        if (user == null) LeaseException.throwSystemException(LeaseExceEnums.ENTITY_NOT_EXISTS);
        UserWallet userWallet = selectUserWallet(user.getId(), WalletEnum.BALENCE.getCode());
        if (userWallet == null) LeaseException.throwSystemException(LeaseExceEnums.ENTITY_NOT_EXISTS);
        UserWallet forUpdate = new UserWallet();
        forUpdate.setId(userWallet.getId());
        forUpdate.setMoney(userWallet.getMoney() + orderBase.getAmount());
        updateById(forUpdate);
    }

    @Override
    public List<UserWallet> getAllWallet() {
        User user = userService.getCurrentUser();
        List<UserWallet> list = new ArrayList<>();
        list.add(selectUserWallet(user.getId(), WalletEnum.BALENCE.getCode()));
        UserWallet deposit = selectUserWallet(user.getId(), WalletEnum.DEPOSIT.getCode());
        // 博力威体验用户
        if (deposit.getMoney() == 0d) {
            logger.info("开始检查企业免押用户：{}", user.getId());
            //TODO 企业免押用户 2018-9-3 14:24:05 fzr
            CompanyUser companyUser = companyUserService.getCompanyUser(user.getId());
            if (companyUser != null) {
                logger.info("押金查询，查找到{}企业用户：{}，套餐有效期到{}", companyUser.getCompanyName(), user.getNickname(), companyUser.getTimePackageValidTime());
                deposit.setMoney(companyUser.getFee().doubleValue());
            }
        }
        list.add(deposit);
        return list;
    }

    @Override
    public Collection<UserWalletAreaInfo> groupByArea() {
        User currentUser = userService.getCurrentUser();
        Map<String, UserWalletAreaInfo> map = new HashMap<>();
        EntityWrapper<UserWallet> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("user_id", currentUser.getId()).eq("wallet_type", WalletEnum.DEPOSIT.getCode()).gt("money", 0);
        List<UserWallet> depositList = selectList(entityWrapper);

        String userleverName = UserLevernameEmums.USER.getName();

        //自费押金
        depositList.forEach(depositWallet -> {
            UserWalletAreaInfo areaInfo = getAreaInfo(map, depositWallet.getProvince(), depositWallet.getCity());
            if (areaInfo != null) {
                areaInfo.setOwnDeposit(depositWallet.getMoney());
                areaInfo.setOverdueMoney(depositWallet.getOverdueMoney());
                //是否免押  2020-02-08
                areaInfo.setFree(depositWallet.getFree());

              //  areaInfo.setPayType();

                //查询订单
                ArrayList<Integer> list = new ArrayList<>();
                list.add(UserWalletChargeOrderType.FINISH.getCode());
                list.add(UserWalletChargeOrderType.REFUNDING.getCode());
                list.add(UserWalletChargeOrderType.REFUND_FAIL.getCode());


                EntityWrapper<UserWalletChargeOrder> wrapper =new EntityWrapper<>();
                wrapper.eq("user_id",currentUser.getId());
                wrapper.eq("province",depositWallet.getProvince());
                wrapper.eq("city",depositWallet.getCity());
                wrapper.eq("wallet_type",WalletEnum.DEPOSIT.getCode());
                wrapper.in("status",list);
                wrapper.orderBy("pay_time desc");
                wrapper.last("limit 1");
                UserWalletChargeOrder userWalletChargeOrder=userWalletChargeOrderService.selectOne(wrapper);

                //计算年限
                if(Objects.nonNull(userWalletChargeOrder)){
                    areaInfo.setCtime(userWalletChargeOrder.getPayTime());
                    if(Objects.nonNull(userWalletChargeOrder.getPayTime())) {
                        int year = TimeUtils.getDiffYear(userWalletChargeOrder.getPayTime(), new Date());
                        areaInfo.setDepositPayYear(year);
                        //支付状态 2020-07-10
                        areaInfo.setPayType(userWalletChargeOrder.getPayType());
                    }
                    //返回押金订单的状态
                    areaInfo.setOrderStatus(userWalletChargeOrder.getStatus());
                }

            }
        });

        //TODO 企业免押用户 2018-9-3 14:24:05 fzr
        CompanyUser companyUser = companyUserService.getCompanyUser(currentUser.getId());
        if (companyUser != null) {
            logger.warn("钱包查询，查找到{}企业用户：{}，内测有效期到{}", companyUser.getCompanyName(), currentUser.getNickname(), companyUser.getTimePackageValidTime());
            //去掉企业用户延缴押金的记录
            if(companyUser.getDepositType()!=2){
                UserWallet uw = new UserWallet();
                uw.setMoney(companyUser.getFee().doubleValue());
                uw.setOverdueMoney(0d);
                uw.setProvince(companyUser.getProvince());
                uw.setCity(companyUser.getCity());
                uw.setCompanyId(companyUser.getCompanyId());
                uw.setCompanyName(companyUser.getCompanyName());
                uw.setCtime(companyUser.getCtime());
                depositList.add(uw);
            }
        }

        depositList.forEach(depositWallet -> {
            UserWalletAreaInfo areaInfo = getAreaInfo(map, depositWallet.getProvince(), depositWallet.getCity());
            if (areaInfo != null) {
                areaInfo.setDeposit(new BigDecimal(depositWallet.getMoney()).subtract(new BigDecimal(depositWallet.getOverdueMoney())));
                areaInfo.setCompanyId(depositWallet.getCompanyId());
                areaInfo.setCompanyName(depositWallet.getCompanyName());
                //修改为押金订单的支付时间
//                areaInfo.setCtime(depositWallet.getCtime());
                areaInfo.setServiceType(depositWallet.getServiceType());
            }
        });

        //月卡的有效时间
        List<TimePackageOrder> validPackageList = timePackageOrderService.getUserValidOrderList(currentUser.getId());
        int miniDay = 0;
        for(TimePackageOrder validPackage : validPackageList){
            UserWalletAreaInfo areaInfo = getAreaInfo(map, validPackage.getProvince(), validPackage.getCity());
            if (areaInfo != null) {
                //月卡有效期
                if(Objects.nonNull(validPackage.getValidTime())){
                    areaInfo.setPackageValidTime(validPackage.getValidTime());
                }

                //月卡的剩余天数
                if (TimePackageOrderActiveStatus.INACTIVATED.getCode().equals(validPackage.getActiveStatus())) {
                    //未激活的卡，增加月卡天数
                    if(Objects.nonNull(areaInfo.getDay())){
                        areaInfo.setDay(areaInfo.getDay() + validPackage.getNum());
                    } else {
                        areaInfo.setDay(validPackage.getNum());
                    }

                    //统计有效月卡数
                    if(Objects.isNull(areaInfo.getCard())){
                        areaInfo.setCard(1);
                    } else {
                        areaInfo.setCard(areaInfo.getCard() + 1);
                    }

                } else if(TimePackageOrderActiveStatus.ACTIVATION.getCode().equals(validPackage.getActiveStatus()) || TimePackageOrderActiveStatus.FREEZE.getCode().equals(validPackage.getActiveStatus()) ) {
                    //冻结或者 激活的卡，计算剩余时间
                    miniDay = TimeUtils.dayDiff(new Date(), validPackage.getValidTime());
                    if (miniDay >= 0 && validPackage.getValidTime().after(new Date())) {
                        if (Objects.nonNull(areaInfo.getDay())) {
                            areaInfo.setDay(areaInfo.getDay() + miniDay);
                        } else {
                            areaInfo.setDay(miniDay);
                        }
                        //计算剩余时、分
                        String minuteAndHour = TimeUtils.getMinuteAndHour(new Date(), validPackage.getValidTime());
                        areaInfo.setHourAndMinute(minuteAndHour);

                        //统计有效月卡数
                        if (!TimePackageOrderActiveStatus.FREEZE.getCode().equals(validPackage.getActiveStatus())) {  //排除冻结月卡
                            if (Objects.isNull(areaInfo.getCard())) {
                                areaInfo.setCard(1);
                            } else {
                                areaInfo.setCard(areaInfo.getCard() + 1);
                            }
                        }
                    }
                }
            }
        }
        //遍历map的key，set 冻结月卡功能是否开启、地区月卡列表、月卡是否冻结
        Date nowDate = new Date();
        String buyOneGetOneActivityIds = SysConfigUtils.get(CommonSystemConfig.class).getBuyOneGetOneActivityId();
//        String buyOneGetOneNewUserCitys = SysConfigUtils.get(CommonSystemConfig.class).getBuyOneGetOneNewUserCity();
        for (String key : map.keySet()) {
            UserWalletAreaInfo userWalletAreaInfo = map.get(key);

            //返回同一地区的月卡列表
            List<TimePackageOrderList> timePackageOrderLists = timePackageOrderService.getTimePackageOrderList(userWalletAreaInfo.getCity());
            userWalletAreaInfo.setUserTimePackageOrderList(timePackageOrderLists);

            //查询当前用户所在地区已冻结的月卡记录
            TimePackageBlocked blocked = timePackageOrderBlockedService.getBlocked(currentUser.getId(),userWalletAreaInfo.getProvince(),userWalletAreaInfo.getCity());
            if(!ParamUtil.isNullOrEmptyOrZero(blocked)){
                String province = AreaUtil.cutSuffix(blocked.getProvince());
                String city = AreaUtil.cutSuffix(blocked.getCity());
                String key1 = province + city;
                if(key.equals(key1)){
                    userWalletAreaInfo.setIsBlocked(blocked.getIsBlocked());
                }
            } else { //默认给小程序返回0
                userWalletAreaInfo.setIsBlocked(0);
            }

            //冻结月卡功能是否开启
            SysConfPackage sysConfPackage = sysConfPackageService.getSysConfPackageByUser(currentUser.getId(),userWalletAreaInfo.getCity());
            boolean flag = false;
            if(!ParamUtil.isNullOrEmptyOrZero(sysConfPackage)){ //有冻结活动
                if (sysConfPackage.getFunctionOpenTime().before(new Date()) && sysConfPackage.getFunctionEndTime().after(new Date())) {
                    flag = true;
                }
            }
            userWalletAreaInfo.setFlag(flag);

            // 买一送一标识
            if(Objects.nonNull(buyOneGetOneActivityIds)){
                String[] splits = buyOneGetOneActivityIds.split(",");
                if(Objects.nonNull(splits)){
                    for(String split:splits){
                        try {
                            Integer activityId = Integer.valueOf(split);
                            CouponActiveBuyOneFreeOne couponActiveBuyOneFreeOne = new CouponActiveBuyOneFreeOne();
                            couponActiveBuyOneFreeOne.setId(activityId);
                            couponActiveBuyOneFreeOne = couponActiveBuyOneFreeOneDao.selectOne(couponActiveBuyOneFreeOne);
                            String city = couponActiveBuyOneFreeOne.getCity();
                            Date statTime = couponActiveBuyOneFreeOne.getStatTime();
                            Date endTime = couponActiveBuyOneFreeOne.getEndTime();
                            Integer userType = couponActiveBuyOneFreeOne.getUserType();
                            if(Objects.equals(city, userWalletAreaInfo.getCity()) && nowDate.before(endTime) && nowDate.after(statTime)){
                                // 新用户活动判断
                                if(Objects.nonNull(userType)){
                                    if(userType.intValue() == 1){
                                        userWalletAreaInfo.setBuyOneGivOne(2);
                                    } else if(userType.intValue() == 2){
                                        userWalletAreaInfo.setBuyOneGivOne(1);
                                    } else if (userType.intValue() == 0){
                                        userWalletAreaInfo.setBuyOneGivOne(1);
                                    }
                                } else {
                                    userWalletAreaInfo.setBuyOneGivOne(0);
                                }
                                break;
                            } else {
                                userWalletAreaInfo.setBuyOneGivOne(0);
                            }
                        } catch (Exception e) {
                            logger.error("买一送一标识异常 e：{}", e);
                        }
                    }
                }
            } else {
                userWalletAreaInfo.setBuyOneGivOne(0);
            }

            // 是否有使用中订单
            int count = orderBaseService.getCityUseOrder(userWalletAreaInfo.getCity(), currentUser.getId());
            if(count > 0){
                userWalletAreaInfo.setOrderCount(1);
            } else {
                userWalletAreaInfo.setOrderCount(0);
            }

        }
        return map.values();
    }

    @Override
    public JSONArray getDelayDepositInfo() {
        User currentUser = userService.getCurrentUser();
        EntityWrapper<UserWallet> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("user_id", currentUser.getId());
        entityWrapper.eq("wallet_type", WalletEnum.DEPOSIT.getCode());
        entityWrapper.eq("deposit_type", 2);
        List<UserWallet> depositList = selectList(entityWrapper);
        JSONArray jsonArray = new JSONArray();
        for(UserWallet userWallet:depositList){
            //查询用户延押记录
            EntityWrapper<UserDelayDepositRecord> userDelayDepositRecordWrapper = new EntityWrapper<>();
            userDelayDepositRecordWrapper.eq("user_id", currentUser.getId());
            userDelayDepositRecordWrapper.eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());
            userDelayDepositRecordWrapper.eq("city", userWallet.getCity());
            //按延押结束日期降序
            userDelayDepositRecordWrapper.orderBy("end_time", false);
            userDelayDepositRecordWrapper.last("LIMIT 1");
            UserDelayDepositRecord userDelayDepositRecord = userDelayDepositRecordService.selectOne(userDelayDepositRecordWrapper);
            if(Objects.nonNull(userDelayDepositRecord)){
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("province", userWallet.getProvince());
                jsonObject.put("city", userWallet.getCity());
                jsonObject.put("companyId", userDelayDepositRecord.getCompanyId());
                jsonObject.put("companyName", userDelayDepositRecord.getCompanyName());
                jsonObject.put("deposit", 0);
                jsonObject.put("ctime", userDelayDepositRecord.getStartTime());
                jsonObject.put("endTime", userDelayDepositRecord.getEndTime());

                BigDecimal deposit = new BigDecimal("399");
                FeeStandard feeStandard = feeStandardService.getFeeStandard(userWallet.getCity());
                if(Objects.nonNull(feeStandard)){
                    deposit = feeStandard.getDeposit();
                }

                // 使用中订单
                int count = orderBaseService.getCityUseOrder(userWallet.getCity(), currentUser.getId());
                if(count > 0){
                    jsonObject.put("orderCount", 1);
                } else {
                    jsonObject.put("orderCount", 0);
                }

                jsonObject.put("remark", "本记录为延期缴纳押金账单，用户需要在延押期至后缴纳本账单押金金额￥"+deposit.doubleValue());
                jsonArray.add(jsonObject);
            }
        }
        return jsonArray;
    }

    @Override
    public boolean checkValidDepositeAndTimePackageOrder(User user, Device deviceCabinet) {
        String logPrefix = "###checkValidDepositeAndTimePackageOrder 扫码借电、检查押金和月卡 ";
        boolean flag = true;
        // 检查城市  检查对应城市押金
        UserWallet depositWallet = selectUserWallet(user.getId(), WalletEnum.DEPOSIT.getCode(), deviceCabinet.getProvince(), deviceCabinet.getCity());

        if (Objects.nonNull(depositWallet)) {
            //查询对应城市套餐押金金额，不足额，不能借    2020-04-30
            boolean result;

            BigDecimal overdueFee = new BigDecimal("8");
            BigDecimal deposit = new BigDecimal("399");
            //增加老数据押金不足额用户ID的过滤   2020-05-08
            UserWalletIgnore userWalletIgnore = userWalletIgnoreService.selectOne(new EntityWrapper<UserWalletIgnore>()
                    .eq("user_id", user.getId())
                    .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
            if(Objects.nonNull(userWalletIgnore)){
                result = depositWallet.getMoney() <= 0d;
            }else{
                FeeStandard feeStandard = feeStandardService.getFeeStandard(deviceCabinet.getCity());
                if(Objects.nonNull(feeStandard)){
                    overdueFee = feeStandard.getBeOverdueFee();
                    deposit = feeStandard.getDeposit();
                    BigDecimal  feeStandardDeposit = feeStandard.getDeposit();
                    result = depositWallet.getMoney() < feeStandardDeposit.doubleValue();
                }else{
                    result = depositWallet.getMoney() <= 0d;
                }
            }

            if(result){
                /**
                 * 押金不足的用户
                 **/

                //是否企业用户
                EntityWrapper<CompanyUser> wrapper = new EntityWrapper<>();
                wrapper.eq("user_id", user.getId());
                wrapper.eq("is_deleted", 0);
                AreaUtil.wrapLike(wrapper, deviceCabinet.getProvince(), deviceCabinet.getCity());
                wrapper.last("limit 1");
                CompanyUser companyUser = companyUserService.selectOne(wrapper);
                if (companyUser != null) {
                    //是企业用户
                    logger.info("{} 是企业用户  企业名称={}, 用户id={}", logPrefix, companyUser.getCompanyName(), user.getId());

//                    if (!deviceCabinet.getProvince().startsWith(AreaUtil.cutSuffix(companyUser.getProvince())) ||
//                            !deviceCabinet.getCity().startsWith(AreaUtil.cutSuffix(companyUser.getCity())) ) {
//                        flag = false;
//                        logger.info("{} 是企业用户   柜子所在城市与企业用户所在城市不同  企业名称={}, 用户id={}", logPrefix, companyUser.getCompanyName(), user.getId());
//                        LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_DEPOSIT, deviceCabinet.getCity());
//                    }

                    //押金类型（0=自费，1=代缴，2=延押）
                    if(depositWallet.getDepositType() == 2){
                        /** 是企业 延押*/

                        //查询用户延押记录
                        EntityWrapper<UserDelayDepositRecord> userDelayDepositRecordWrapper = new EntityWrapper<>();
                        userDelayDepositRecordWrapper.eq("user_id", user.getId());
//                        userDelayDepositRecordWrapper.eq("company_id", companyUser.getCompanyId());
                        userDelayDepositRecordWrapper.eq("is_deleted", 0);
                        AreaUtil.wrapLike(userDelayDepositRecordWrapper, deviceCabinet.getProvince(), deviceCabinet.getCity());
                        //按延押结束日期降序
                        userDelayDepositRecordWrapper.orderBy("end_time", false);
                        List<UserDelayDepositRecord> userDelayDepositRecordList = userDelayDepositRecordDao.selectList(userDelayDepositRecordWrapper);
                        if(CollectionUtils.isNotEmpty(userDelayDepositRecordList)){
                            //企业用户只可延押一次
                            UserDelayDepositRecord userDelayDepositRecord = userDelayDepositRecordList.get(0);
                            if(userDelayDepositRecord.getEndTime().before(new Date())){
                                //延押已过期
                                logger.info("{} 是企业用户延押  延押已过期  企业名称={}, 用户id={}", logPrefix, companyUser.getCompanyName(), user.getId());
                                LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_DEPOSIT, deviceCabinet.getCity());
                            }
                        }else{
                            logger.info("{} 是企业用户延押 但是没有延押记录  企业名称={}, 用户id={}", logPrefix, companyUser.getCompanyName(), user.getId());
                            LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_DEPOSIT, deviceCabinet.getCity());
                        }

                    }else{
                        //企业用的fee只要是大于0就不用判断押金了
                        if(companyUser.getFee().doubleValue() <= 0d){
                            logger.info("{} 是企业用户  但非企业代缴  企业名称={}, 用户id={}", logPrefix, companyUser.getCompanyName(), user.getId());
                            if(depositWallet.getMoney() <= 0d){
                                LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_DEPOSIT, deviceCabinet.getCity());
                            }else{
                                LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_DEPOSIT1);
                            }
                        }
                    }

                } else {
                    //非企业用户
                    if(depositWallet.getDepositType() == 2){
                        /** 是自费 延押*/

                        //查询用户延押记录
                        EntityWrapper<UserDelayDepositRecord> userDelayDepositRecordWrapper = new EntityWrapper<>();
                        userDelayDepositRecordWrapper.eq("user_id", user.getId());
                        userDelayDepositRecordWrapper.eq("is_deleted", 0);
                        AreaUtil.wrapLike(userDelayDepositRecordWrapper, deviceCabinet.getProvince(), deviceCabinet.getCity());
                        //按延押结束日期降序
                        userDelayDepositRecordWrapper.orderBy("end_time", false);
                        UserDelayDepositRecord userDelayDepositRecord = userDelayDepositRecordService.selectOne(userDelayDepositRecordWrapper);
                        if(Objects.nonNull(userDelayDepositRecord)){
                            if(userDelayDepositRecord.getEndTime().before(new Date())){
                                //延押已过期
                                logger.info("{} 是用户自费延押  延押已过期, 用户id={}", logPrefix, user.getId());
                                LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_DEPOSIT, deviceCabinet.getCity());
                            }
                        }else{
                            logger.info("{} 是用户自费延押 但是没有延押记录, 用户id={}", logPrefix, user.getId());
                            LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_DEPOSIT, deviceCabinet.getCity());
                        }

                    }else{
                        flag = false;
                        if(depositWallet.getMoney() <= 0d){
                            LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_DEPOSIT, deviceCabinet.getCity());
                        }else{
                            LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_DEPOSIT1);
                        }
                    }
                }
            }else{
                if(Objects.nonNull(userWalletIgnore)){
                    //逾期金额大于0
                    if(depositWallet.getOverdueMoney()>=deposit.doubleValue()){
                        BigDecimal overdueMoney = new BigDecimal(depositWallet.getOverdueMoney().toString());
                        BigDecimal[] c = overdueMoney.divideAndRemainder(overdueFee);
                        BigDecimal d = c[0].add( new BigDecimal(1));
                        BigDecimal e = c[1].compareTo( new BigDecimal(0) ) == 0 ? c[0] : d ;
                        LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_OVERDUE, "由于您月卡过期后未及时归还电池，产生逾期"+ e.intValue() +"天，逾期费用"+ overdueMoney +"元。请缴纳逾期费用，继续使用！");
                    }
                }else{
                    //逾期金额大于0
                    if(depositWallet.getOverdueMoney()>0d){
                        BigDecimal overdueMoney = new BigDecimal(depositWallet.getOverdueMoney().toString());
                        BigDecimal[] c = overdueMoney.divideAndRemainder(overdueFee);
                        BigDecimal d = c[0].add( new BigDecimal(1));
                        BigDecimal e = c[1].compareTo( new BigDecimal(0) ) == 0 ? c[0] : d ;
                        LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_OVERDUE, "由于您月卡过期后未及时归还电池，产生逾期"+ e.intValue() +"天，逾期费用"+ overdueMoney +"元。请缴纳逾期费用，继续使用！");
                    }
                }
            }
        }else{
            flag = false;
            LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_DEPOSIT, deviceCabinet.getCity());
        }
        TimePackageOrder validOrderByArea = timePackageOrderService.getValidOrder(user.getId(), deviceCabinet.getProvince(), deviceCabinet.getCity());
        if (validOrderByArea == null) {
            flag = false;
            LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_PACKAGE, deviceCabinet.getCity());
        }else{
            if (validOrderByArea.getValidTime().before(new Date())){
                TimePackageOrder updateTimePackageOrder = new TimePackageOrder();
                updateTimePackageOrder.setActiveStatus(TimePackageOrderActiveStatus.EXPIRED.getCode());
                updateTimePackageOrder.setOrderNo(validOrderByArea.getOrderNo());
                updateTimePackageOrder.setUtime(new Date());
                timePackageOrderService.updateById(updateTimePackageOrder);
                LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_PACKAGE, deviceCabinet.getCity());
            }

        }
        logger.info("用户{}包月有效期至{}", user.getId(), validOrderByArea.getValidTime());
        return flag;
    }

    @Override
    public boolean checkValidDepositeAndTimePackageOrderByUser(User user, String province,String city ) {
        String logPrefix = "###checkValidDepositeAndTimePackageOrder 扫码借电、检查押金和月卡 ";
        boolean flag = true;
        // 检查城市  检查对应城市押金
        UserWallet depositWallet = selectUserWallet(user.getId(), WalletEnum.DEPOSIT.getCode(), province, city);

        if (Objects.nonNull(depositWallet)) {
            //查询对应城市套餐押金金额，不足额，不能借    2020-04-30
            boolean result;

            BigDecimal overdueFee = new BigDecimal("8");
            BigDecimal deposit = new BigDecimal("399");
            //增加老数据押金不足额用户ID的过滤   2020-05-08
            UserWalletIgnore userWalletIgnore = userWalletIgnoreService.selectOne(new EntityWrapper<UserWalletIgnore>()
                    .eq("user_id", user.getId())
                    .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
            if(Objects.nonNull(userWalletIgnore)){
                result = depositWallet.getMoney() <= 0d;
            }else{
                FeeStandard feeStandard = feeStandardService.getFeeStandard(city);
                if(Objects.nonNull(feeStandard)){
                    overdueFee = feeStandard.getBeOverdueFee();
                    deposit = feeStandard.getDeposit();
                    BigDecimal  feeStandardDeposit = feeStandard.getDeposit();
                    result = depositWallet.getMoney() < feeStandardDeposit.doubleValue();
                }else{
                    result = depositWallet.getMoney() <= 0d;
                }
            }

            if(result){
                /**
                 * 押金不足的用户
                 **/

                //是否企业用户
                EntityWrapper<CompanyUser> wrapper = new EntityWrapper<>();
                wrapper.eq("user_id", user.getId());
                wrapper.eq("is_deleted", 0);
                AreaUtil.wrapLike(wrapper, province, city);
                wrapper.last("limit 1");
                CompanyUser companyUser = companyUserService.selectOne(wrapper);
                if (companyUser != null) {
                    //是企业用户
                    logger.info("{} 是企业用户  企业名称={}, 用户id={}", logPrefix, companyUser.getCompanyName(), user.getId());

//                    if (!deviceCabinet.getProvince().startsWith(AreaUtil.cutSuffix(companyUser.getProvince())) ||
//                            !deviceCabinet.getCity().startsWith(AreaUtil.cutSuffix(companyUser.getCity())) ) {
//                        flag = false;
//                        logger.info("{} 是企业用户   柜子所在城市与企业用户所在城市不同  企业名称={}, 用户id={}", logPrefix, companyUser.getCompanyName(), user.getId());
//                        LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_DEPOSIT, deviceCabinet.getCity());
//                    }

                    //押金类型（0=自费，1=代缴，2=延押）
                    if(depositWallet.getDepositType() == 2){
                        /** 是企业 延押*/

                        //查询用户延押记录
                        EntityWrapper<UserDelayDepositRecord> userDelayDepositRecordWrapper = new EntityWrapper<>();
                        userDelayDepositRecordWrapper.eq("user_id", user.getId());
//                        userDelayDepositRecordWrapper.eq("company_id", companyUser.getCompanyId());
                        userDelayDepositRecordWrapper.eq("is_deleted", 0);
                        AreaUtil.wrapLike(userDelayDepositRecordWrapper, province, city);
                        //按延押结束日期降序
                        userDelayDepositRecordWrapper.orderBy("end_time", false);
                        List<UserDelayDepositRecord> userDelayDepositRecordList = userDelayDepositRecordDao.selectList(userDelayDepositRecordWrapper);
                        if(CollectionUtils.isNotEmpty(userDelayDepositRecordList)){
                            //企业用户只可延押一次
                            UserDelayDepositRecord userDelayDepositRecord = userDelayDepositRecordList.get(0);
                            if(userDelayDepositRecord.getEndTime().before(new Date())){
                                //延押已过期
                                logger.info("{} 是企业用户延押  延押已过期  企业名称={}, 用户id={}", logPrefix, companyUser.getCompanyName(), user.getId());
                                LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_DEPOSIT, city);
                            }
                        }else{
                            logger.info("{} 是企业用户延押 但是没有延押记录  企业名称={}, 用户id={}", logPrefix, companyUser.getCompanyName(), user.getId());
                            LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_DEPOSIT, city);
                        }

                    }else{
                        //企业用的fee只要是大于0就不用判断押金了
                        if(companyUser.getFee().doubleValue() <= 0d){
                            logger.info("{} 是企业用户  但非企业代缴  企业名称={}, 用户id={}", logPrefix, companyUser.getCompanyName(), user.getId());
                            if(depositWallet.getMoney() <= 0d){
                                LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_DEPOSIT, city);
                            }else{
                                LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_DEPOSIT1);
                            }
                        }
                    }

                } else {
                    //非企业用户
                    if(depositWallet.getDepositType() == 2){
                        /** 是自费 延押*/

                        //查询用户延押记录
                        EntityWrapper<UserDelayDepositRecord> userDelayDepositRecordWrapper = new EntityWrapper<>();
                        userDelayDepositRecordWrapper.eq("user_id", user.getId());
                        userDelayDepositRecordWrapper.eq("is_deleted", 0);
                        AreaUtil.wrapLike(userDelayDepositRecordWrapper, province, city);
                        //按延押结束日期降序
                        userDelayDepositRecordWrapper.orderBy("end_time", false);
                        UserDelayDepositRecord userDelayDepositRecord = userDelayDepositRecordService.selectOne(userDelayDepositRecordWrapper);
                        if(Objects.nonNull(userDelayDepositRecord)){
                            if(userDelayDepositRecord.getEndTime().before(new Date())){
                                //延押已过期
                                logger.info("{} 是用户自费延押  延押已过期, 用户id={}", logPrefix, user.getId());
                                LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_DEPOSIT, city);
                            }
                        }else{
                            logger.info("{} 是用户自费延押 但是没有延押记录, 用户id={}", logPrefix, user.getId());
                            LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_DEPOSIT, city);
                        }

                    }else{
                        flag = false;
                        if(depositWallet.getMoney() <= 0d){
                            LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_DEPOSIT, city);
                        }else{
                            LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_DEPOSIT1);
                        }
                    }
                }
            }else{
                if(Objects.nonNull(userWalletIgnore)){
                    //逾期金额大于0
                    if(depositWallet.getOverdueMoney()>=deposit.doubleValue()){
                        BigDecimal overdueMoney = new BigDecimal(depositWallet.getOverdueMoney().toString());
                        BigDecimal[] c = overdueMoney.divideAndRemainder(overdueFee);
                        BigDecimal d = c[0].add( new BigDecimal(1));
                        BigDecimal e = c[1].compareTo( new BigDecimal(0) ) == 0 ? c[0] : d ;
                        LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_OVERDUE, "由于您月卡过期后未及时归还电池，产生逾期"+ e.intValue() +"天，逾期费用"+ overdueMoney +"元。请缴纳逾期费用，继续使用！");
                    }
                }else{
                    //逾期金额大于0
                    if(depositWallet.getOverdueMoney()>0d){
                        BigDecimal overdueMoney = new BigDecimal(depositWallet.getOverdueMoney().toString());
                        BigDecimal[] c = overdueMoney.divideAndRemainder(overdueFee);
                        BigDecimal d = c[0].add( new BigDecimal(1));
                        BigDecimal e = c[1].compareTo( new BigDecimal(0) ) == 0 ? c[0] : d ;
                        LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_OVERDUE, "由于您月卡过期后未及时归还电池，产生逾期"+ e.intValue() +"天，逾期费用"+ overdueMoney +"元。请缴纳逾期费用，继续使用！");
                    }
                }
            }
        }else{
            flag = false;
            LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_DEPOSIT, city);
        }
        TimePackageOrder validOrderByArea = timePackageOrderService.getValidOrder(user.getId(),province, city);
        if (validOrderByArea == null) {
            flag = false;
            LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_PACKAGE, city);
        }else{
            if (validOrderByArea.getValidTime().before(new Date())){
                TimePackageOrder updateTimePackageOrder = new TimePackageOrder();
                updateTimePackageOrder.setActiveStatus(TimePackageOrderActiveStatus.EXPIRED.getCode());
                updateTimePackageOrder.setOrderNo(validOrderByArea.getOrderNo());
                updateTimePackageOrder.setUtime(new Date());
                timePackageOrderService.updateById(updateTimePackageOrder);
                LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_PACKAGE, city);
            }

        }
        logger.info("用户{}包月有效期至{}", user.getId(), validOrderByArea.getValidTime());
        return flag;
    }

    @Override
    public List<UserWallet> getUserDeposit() {
        User currentUser = userService.getCurrentUser();
        List<UserWallet> list = selectList(new EntityWrapper<UserWallet>().eq("user_id",currentUser.getId())
                .eq("wallet_type",WalletEnum.DEPOSIT.getCode()).gt("money",0));
        return list;
    }

    @Override
    public List<RechargeMoney> getBalanceType() {
        List<RechargeMoney> rechargeMoneys = rechargeMoneyService.selectList(new EntityWrapper<RechargeMoney>().orderBy("sort", true));
        return rechargeMoneys;
    }

    /**
     * @param user
     * @param mtTradeNo
     * @return
     * @Author fuzball
     * @Description 查询美团缴费的押金或者租金
     * @Date 2019/12/27 11:27
     * @Param 押金订单号，租金订单号
     */
    @Override
    public UserWalletChargeOrder findValidRefundMeituanDeposit(User user, String mtTradeNo) {
        EntityWrapper<UserWalletChargeOrder> mtTradeChargeOrder =new EntityWrapper<>();
        mtTradeChargeOrder.eq("mt_trade_no",mtTradeNo);
        mtTradeChargeOrder.eq("user_id",user.getId());
        UserWalletChargeOrder chargeOrder =userWalletChargeOrderService.selectOne(mtTradeChargeOrder);
        return chargeOrder;
    }


    private UserWalletAreaInfo getAreaInfo(Map<String, UserWalletAreaInfo> map, String province, String city) {
        if (StringUtils.isBlank(province) || StringUtils.isBlank(city)) return null;
        //province = AreaUtil.cutSuffix(province);
        //city = AreaUtil.cutSuffix(city);
        String key = province + city;
        UserWalletAreaInfo info = map.get(key);
        if (info == null) {
            info = new UserWalletAreaInfo();
            info.setProvince(province);
            info.setCity(city);
            map.put(key, info);
        }
        return info;
    }
}

