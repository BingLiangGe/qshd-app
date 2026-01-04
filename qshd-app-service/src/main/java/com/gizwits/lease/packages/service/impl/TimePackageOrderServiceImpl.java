package com.gizwits.lease.packages.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.api.SmsApi;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.entity.SysUserExt;
import com.gizwits.boot.sys.service.SysUserExtService;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.app.utils.LeaseUtil;
import com.gizwits.lease.company.entity.Company;
import com.gizwits.lease.company.entity.CompanyUser;
import com.gizwits.lease.company.service.CompanyService;
import com.gizwits.lease.company.service.CompanyUserService;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.*;
import com.gizwits.lease.coupon.dao.CouponActiveBuyOneFreeOneDao;
import com.gizwits.lease.coupon.dto.CouponApprovalDto;
import com.gizwits.lease.coupon.dto.CouponBuyActivityDTO;
import com.gizwits.lease.coupon.dto.ReceiveCouponActiveDto;
import com.gizwits.lease.coupon.dto.ReceiveCouponActiveRegDto;
import com.gizwits.lease.coupon.entity.Coupon;
import com.gizwits.lease.coupon.entity.CouponActiveBuyOneFreeOne;
import com.gizwits.lease.coupon.entity.CouponData;
import com.gizwits.lease.coupon.entity.CouponKey;
import com.gizwits.lease.coupon.service.CouponActiveBuyOneFreeOneService;
import com.gizwits.lease.coupon.service.CouponBuyActivityService;
import com.gizwits.lease.coupon.service.CouponDataService;
import com.gizwits.lease.coupon.service.CouponService;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceLaunchArea;
import com.gizwits.lease.device.service.DeviceLaunchAreaService;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.enums.CouponType;
import com.gizwits.lease.enums.OrderServiceType;
import com.gizwits.lease.enums.SmsPlatform;
import com.gizwits.lease.enums.TimePackageOrderActiveStatus;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.fee.entity.FeeStandard;
import com.gizwits.lease.fee.entity.FeeStandardGive;
import com.gizwits.lease.fee.entity.FeeStandardPromotion;
import com.gizwits.lease.fee.service.FeeStandardGiveService;
import com.gizwits.lease.fee.service.FeeStandardPromotionService;
import com.gizwits.lease.fee.service.FeeStandardService;
import com.gizwits.lease.leasecar.service.LeaseCarService;
import com.gizwits.lease.manager.entity.Agent;
import com.gizwits.lease.manager.service.AgentService;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.packages.dao.TimePackageOrderDao;
import com.gizwits.lease.packages.dto.*;
import com.gizwits.lease.packages.entity.SysConfPackage;
import com.gizwits.lease.packages.entity.TimePackageBlocked;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.gizwits.lease.packages.service.SysConfPackageService;
import com.gizwits.lease.packages.service.TimePackageOrderBlockedService;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.product.entity.Product;
import com.gizwits.lease.product.service.ProductService;
import com.gizwits.lease.trade.service.TradeWeixinService;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.util.*;
import com.gizwits.lease.utils.TimeUtils;
import com.gizwits.lease.wallet.entity.UserWalletChargeOrder;
import com.gizwits.lease.wallet.service.UserWalletChargeOrderService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.map.HashedMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * <p>
 * 包时套餐订单 服务实现类
 * </p>
 *
 * @author Joke
 * @since 2018-05-16
 */
@Service
@Slf4j
public class TimePackageOrderServiceImpl extends ServiceImpl<TimePackageOrderDao, TimePackageOrder> implements TimePackageOrderService {

    private static Logger logger = LoggerFactory.getLogger(TimePackageOrderServiceImpl.class);
    @Autowired
    private UserService userService;
    @Autowired
    private FeeStandardService feeStandardService;
    @Autowired
    private FeeStandardPromotionService feeStandardPromotionService;
    @Autowired
    private FeeStandardGiveService feeStandardGiveService;
    @Autowired
    private ProductService productService;
    @Autowired
    private SysUserExtService sysUserExtService;
    @Autowired
    private OrderBaseService orderBaseService;
    @Autowired
    private CompanyUserService companyUserService;

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private AgentService agentService;

    @Autowired
    TimePackageOrderDao timePackageOrderDao;

    @Autowired
    DeviceService deviceService;

    @Autowired
    private SysConfPackageService sysConfPackageService;

    @Autowired
    private TimePackageOrderBlockedService timePackageOrderBlockedService;

    @Autowired
    private UserWalletChargeOrderService userWalletChargeOrderService;

    @Autowired
    private TradeWeixinService tradeWeixinService;

    @Autowired
    private CouponActiveBuyOneFreeOneService couponActiveBuyOneFreeOneService;

    @Autowired
    private TimePackageOrderBlockedService timePackageBlockedService;

    @Autowired
    private CouponDataService couponDataService;

    @Autowired
    private CouponService couponService;

    @Autowired
    private CouponBuyActivityService couponBuyActivityService;

    @Autowired
    CouponActiveBuyOneFreeOneDao couponActiveBuyOneFreeOneDao;

    @Autowired
    DeviceLaunchAreaService deviceLaunchAreaService;

    @Autowired
    private LeaseCarService leaseCarService;

    @Autowired
    CompanyService companyService;


    @Override
    public String add(TimePackageChargeOrderAddDto dto) {

        //TODO 限制车电套餐用户直接购买月卡、只能通过车电套餐进行续费 add by 2020-08-14
        //创建月卡订单时、判断当前用户是否有车电套餐的存在
        int checkResult = leaseCarService.checkLeaseCarContractStatus();
        if(checkResult == 1 || checkResult == 2){
            //0=无车电租赁、1=有车电租赁、2=有车电租赁、且已逾期
            LeaseException.throwSystemException(LeaseExceEnums.LEASE_CAR_BUSINESS_ERROR.getCode(), "尊敬的骑士您好，您是车电套餐用户，请下载骑士换电APP进入车电套餐购买服务。");
        }

        User currentUser = userService.getCurrentUser();

        //判断月卡购买限购  2020-01-03
        FeeStandard feeStandardLimit = feeStandardService.selectById(dto.getFeeStandardId());
        if(Objects.nonNull(feeStandardLimit) && feeStandardLimit.getPurchaseLimit()>0){
            //统计购买月卡时间大于限购收费套餐创建时间的月卡数量
            Integer count = selectCount(new EntityWrapper<TimePackageOrder>().gt("ctime", feeStandardLimit.getCtime())
                    .eq("user_id", currentUser.getId())
                    .eq("province", feeStandardLimit.getProvince())
                    .eq("city", feeStandardLimit.getCity())
                    .eq("status", OrderStatus.PAYED.getCode())
                    .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
            if(count>=feeStandardLimit.getPurchaseLimit()){
                LeaseExceEnums leaseExceEnums = LeaseExceEnums.EXCEEDING_PURCHASE_LIMIT;
                leaseExceEnums.setMessage("当地月卡每人限购"+feeStandardLimit.getPurchaseLimit()+"张，您已超出限额。谢谢使用！");
                LeaseException.throwSystemException(leaseExceEnums);
            }
            logger.info("用户ID={}购买月卡未达到限购条件,purchaseLimit={},count={}", currentUser.getId(), feeStandardLimit.getPurchaseLimit(),count);
        }else{
            logger.info("用户ID={}购买月卡不限购,purchaseLimit={}", currentUser.getId(), feeStandardLimit.getPurchaseLimit());
        }

        //micheal add begin
        UserWalletChargeOrder userWalletChargeOrder = new UserWalletChargeOrder();
        userWalletChargeOrder.setChargeOrderNo(LeaseUtil.generateOrderNo(TradeOrderType.TIME_PACKAGE.getCode()));
        userWalletChargeOrder.setWalletType(WalletEnum.PACKAGE.getCode());
        userWalletChargeOrder.setWalletName(WalletEnum.PACKAGE.getName());
        userWalletChargeOrder.setCtime(new Date());

        userWalletChargeOrder.setUsername(currentUser.getNickname());
        userWalletChargeOrder.setUserId(currentUser.getId());
        userWalletChargeOrder.setStatus(UserWalletChargeOrderType.INIT.getCode());

        FeeStandard feeStandard;
        Integer num;
        if (dto.getPromotionId() != null) {
            // 促销
            FeeStandardPromotion feeStandardPromotion = feeStandardPromotionService.selectById(dto.getPromotionId());
            feeStandard = feeStandardService.selectById(feeStandardPromotion.getFeeStandardId());
            num = feeStandardPromotion.getNum();
            userWalletChargeOrder.setFee(feeStandardPromotion.getFee().doubleValue());
        } else {
            // 满赠
            feeStandard = feeStandardService.selectById(dto.getFeeStandardId());
            num = dto.getNum();
            userWalletChargeOrder.setFee(feeStandard.getPrice().multiply(new BigDecimal(num)).doubleValue());
            List<FeeStandardGive> giveList = feeStandardGiveService
                    .selectList(new EntityWrapper<FeeStandardGive>().eq("fee_standard_id", dto.getFeeStandardId()).orderBy("full_num", false));
            for (FeeStandardGive give : giveList) {
                if (num >= give.getFullNum()) {
                    num += give.getGiveNum();
                    break;
                }
            }
        }

        // 其它地区有使用中订单
        OrderBase orderBase = orderBaseService.selectOne(new EntityWrapper<OrderBase>().eq("user_id", currentUser.getId())
                .eq("order_status", OrderStatus.USING.getCode()));
        if(Objects.nonNull(orderBase)){
            // 查地区,不一致，弹出提示
            Device device = deviceService.getDeviceByMac(orderBase.getRentalCabinetMac());
            if(Objects.nonNull(device)){
                DeviceLaunchArea launchArea = deviceLaunchAreaService.selectById(device.getLaunchAreaId());
                if(Objects.nonNull(launchArea) && !Objects.equals(feeStandard.getCity(), launchArea.getCity())){
                    //尊敬的骑士，您在【%1$s】存在进行中的订单，请您及时处理
                    LeaseException.throwSystemException(LeaseExceEnums.EXIST_USE_ORDER, launchArea.getCity() + "存在进行中的订单，请您及时处理");
                }
            }
        }

        userWalletChargeOrder.setPackageNums(num);
        userWalletChargeOrder.setPackageUnit(feeStandard.getUnit());
        userWalletChargeOrder.setProvince(feeStandard.getProvince());
        userWalletChargeOrder.setCity(feeStandard.getCity());
        String DisenableCity = SysConfigUtils.get(CommonSystemConfig.class).getDisenableRefundStatusCity();
        String DisRefundCitys[] = null;
        if (DisenableCity.endsWith(",")) {//判断最后一位是不是逗号
            DisRefundCitys = DisenableCity.substring(0, DisenableCity.length() - 1).split(",");
        } else {
            DisRefundCitys = DisenableCity.split(",");
        }
        boolean isDisRefund = AreaUtil.cityLoop(DisRefundCitys, feeStandard.getCity());//匹配成功则返回true，匹配失败，则返回false

        boolean companyDisRefund = checkCompanyDisRefund(currentUser.getId());
        if(isDisRefund && companyDisRefund){
            userWalletChargeOrder.setIsrefund(false);
        }else {
            userWalletChargeOrder.setIsrefund(true);
        }
        //set  service_type
        userWalletChargeOrder.setServiceType(feeStandard.getServiceType());

        //买一送一活动，通过配置项读取相关数据，判断是否是当前活动范围内
        buyOneGivOne(userWalletChargeOrder);

        userWalletChargeOrderService.insert(userWalletChargeOrder);
        return userWalletChargeOrder.getChargeOrderNo();
    }


    @Override
    public ResponseObject<String> addOpenCity(OpenCityPackageAddDto dto) {
        logger.info("### APP发起创建活动订单  入参 = {}", JSONObject.toJSONString(dto));
        String orderNo = "";

        User currentUser = userService.getCurrentUser();

        String cityType = dto.getCityType();

        ResponseObject<String> result = new ResponseObject<>();

        //APP活动发起支付
        if(cityType.startsWith("buyCoupon")){
            String[] arr = cityType.split("_");
            if(arr == null || arr.length!=2){
                logger.error("###  APP发起创建活动订单  入参错误 = "+cityType);
                LeaseExceEnums leaseExceEnums = LeaseExceEnums.PARAMS_ERROR;
                LeaseException.throwSystemException(leaseExceEnums);
            }
            //获取互动id 即 优惠券活动ID
            Integer activeId = Integer.parseInt(arr[1]);

            CouponBuyActivityDTO createCouponBuyOrder = new CouponBuyActivityDTO();
            createCouponBuyOrder.setActiveId(activeId);

            result = couponBuyActivityService.createCouponBuyOrder(createCouponBuyOrder);
            if(result!=null && "0".equals(result.getCode())){
                result.setCode("200");
            }

        }else{
            /** 原开城活动逻辑 */

            // 取地区 ，判断是否有购买过该地区的卡
            OpenCityConfig cityConfig = userService.checkOpenCity(cityType);
            String city = cityConfig.getCity();

            Double packagePrice = cityConfig.getPackagePrice();
            Integer num = cityConfig.getNum();

            //统计月卡数量 , 活动没人限购一次
            ArrayList<Integer> list = new ArrayList<>();
            list.add(TimePackOrderFromType.COMPANYPAY.getType());
            list.add(TimePackOrderFromType.SELFPAY.getType());
            int count = selectCount(new EntityWrapper<TimePackageOrder>()
                    .eq("user_id", currentUser.getId())
                    .eq("city", city)
                    .in("form_type", list)
                    .eq("open_city_type", OpenCityType.IS_OPEN_CITY.getType()));
            if(count >= 1){
                LeaseExceEnums leaseExceEnums = LeaseExceEnums.EXCEEDING_PURCHASE_LIMIT;
                leaseExceEnums.setMessage("本活动仅能参与一次，谢谢使用！");
                LeaseException.throwSystemException(leaseExceEnums);
            }
            if(!city.equals("东莞市")){
                int neCount = selectCount(new EntityWrapper<TimePackageOrder>()
                        .eq("user_id", currentUser.getId())
                        .eq("city", city)
                        .in("form_type", list)
                        .ne("open_city_type", OpenCityType.IS_OPEN_CITY.getType()));
                if(neCount >= 1){
                    LeaseExceEnums leaseExceEnums = LeaseExceEnums.EXCEEDING_PURCHASE_LIMIT;
                    leaseExceEnums.setMessage("活动仅限新用户参与，谢谢使用！");
                    LeaseException.throwSystemException(leaseExceEnums);
                }
            }
            //micheal add begin
            UserWalletChargeOrder userWalletChargeOrder = new UserWalletChargeOrder();
            userWalletChargeOrder.setChargeOrderNo(LeaseUtil.generateOrderNo(TradeOrderType.INSTALL_FEE.getCode()));
            userWalletChargeOrder.setWalletType(WalletEnum.PACKAGE.getCode());
            userWalletChargeOrder.setWalletName(WalletEnum.PACKAGE.getName());
            userWalletChargeOrder.setCtime(new Date());

            userWalletChargeOrder.setUsername(currentUser.getNickname());
            userWalletChargeOrder.setUserId(currentUser.getId());
            userWalletChargeOrder.setStatus(UserWalletChargeOrderType.INIT.getCode());

            userWalletChargeOrder.setFee(packagePrice);
            FeeStandard feeStandard = feeStandardService.getFeeStandard(city);

            userWalletChargeOrder.setPackageNums(num);
            if(Objects.nonNull(feeStandard)){
                userWalletChargeOrder.setProvince(feeStandard.getProvince());
                userWalletChargeOrder.setServiceType(feeStandard.getServiceType());
                userWalletChargeOrder.setPackageUnit(feeStandard.getUnit());
                userWalletChargeOrder.setServiceType(feeStandard.getServiceType());

            }

            userWalletChargeOrder.setCity(city);
            userWalletChargeOrder.setIsrefund(false);
            userWalletChargeOrderService.insert(userWalletChargeOrder);

            orderNo = userWalletChargeOrder.getChargeOrderNo();
            result.setCode("200");
            result.setMessage("成功");
            result.setData(orderNo);
        }
        logger.info("### APP发起创建活动订单  出参   result = {}", JSONObject.toJSONString(result));
        return result;
    }

    /**
     * 通用活动买一送一创建订单
     * @param activeDto
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public String addBuyOneActiveChargeOrder(ReceiveCouponActiveDto activeDto, User user) {
        CouponActiveBuyOneFreeOne couponActiveBuyOneFreeOne = couponActiveBuyOneFreeOneService.findActiveBuyOne(activeDto.getBuyActiveId());
        ReceiveCouponActiveRegDto activeRegDto = new ReceiveCouponActiveRegDto();
        activeRegDto.setActiveId(activeDto.getActiveId());
        activeRegDto.setBuyActiveId(activeDto.getBuyActiveId());
        activeRegDto.setMobile(activeDto.getMobile());
        activeRegDto.setVerifySign(activeDto.getVerifySign());
        boolean isOK = couponActiveBuyOneFreeOneService.checkboolActiveBuyOne(couponActiveBuyOneFreeOne,activeRegDto,user);
        if (!isOK) {
            LeaseException.throwSystemException(LeaseExceEnums.ACTIVITY_CONFIG_END);
        }

        // 取地区 ，判断是否有购买过该地区的卡
        String city = couponActiveBuyOneFreeOne.getCity();
        Double packagePrice = couponActiveBuyOneFreeOne.getCardPrice().doubleValue();
        Integer num = couponActiveBuyOneFreeOne.getNum();
        FeeStandard feeStandard = feeStandardService.getFeeStandard(city);
        if(Objects.isNull(feeStandard)){
            LeaseException.throwSystemException(LeaseExceEnums.SERVICE_MODE_CONFIG_ERROR);
        }
        //统计月卡数量 , 活动没人限购一次
        ArrayList<Integer> list = new ArrayList<>();
        list.add(OrderStatus.FINISH.getCode());
        list.add(OrderStatus.REFUNDED.getCode());
        int count = userWalletChargeOrderService.selectCount(new EntityWrapper<UserWalletChargeOrder>()
                .eq("user_id",user.getId())
                .eq("city", city)
                .in("status", list)
                .eq("buy_one_active_id", couponActiveBuyOneFreeOne.getId()));
        if(count >= 1){
            LeaseExceEnums leaseExceEnums = LeaseExceEnums.EXCEEDING_PURCHASE_LIMIT;
            leaseExceEnums.setMessage("本活动仅能参与一次，谢谢使用！");
            LeaseException.throwSystemException(leaseExceEnums);
        }

        // 配置的地区，新用户才送月卡  7月活动
        boolean flag = false;
        Integer userType = couponActiveBuyOneFreeOne.getUserType();
        if(Objects.nonNull(userType) && userType.intValue() == 1){ // 仅仅新用户可用
            ArrayList<Integer> fromTypes = new ArrayList<>();
            fromTypes.add(TimePackOrderFromType.COMPANYPAY.getType());
            fromTypes.add(TimePackOrderFromType.SELFPAY.getType());
            int tpkCount = selectCount(new EntityWrapper<TimePackageOrder>()
                    .eq("user_id",user.getId())
                    .eq("city", city)
                    .in("form_type", fromTypes));
            if(tpkCount >= 1){  // 老用户
                LeaseException.throwSystemException(LeaseExceEnums.OLD_USER_ERROR);
            }
        }

        //micheal add begin
        UserWalletChargeOrder userWalletChargeOrder = new UserWalletChargeOrder();
        String chargeOrderNo =LeaseUtil.generateOrderNo(TradeOrderType.TIME_PACKAGE.getCode());
        String chargeOrderNoGive = LeaseUtil.generateOrderNo(TradeOrderType.TIME_PACKAGE.getCode());
        userWalletChargeOrder.setChargeOrderNo(chargeOrderNo);
        userWalletChargeOrder.setWalletType(WalletEnum.PACKAGE.getCode());
        userWalletChargeOrder.setWalletName(WalletEnum.PACKAGE.getName());
        userWalletChargeOrder.setCtime(new Date());
        userWalletChargeOrder.setPayType(PayType.WX_JSAPI.getCode());
        userWalletChargeOrder.setUsername(user.getNickname());
        userWalletChargeOrder.setUserId(user.getId());
        userWalletChargeOrder.setStatus(UserWalletChargeOrderType.INIT.getCode());
        userWalletChargeOrder.setFee(packagePrice);

        userWalletChargeOrder.setPackageNums(num);
        if(Objects.nonNull(feeStandard)){
            userWalletChargeOrder.setProvince(feeStandard.getProvince());
            userWalletChargeOrder.setServiceType(feeStandard.getServiceType());
            userWalletChargeOrder.setPackageUnit(feeStandard.getUnit());
            userWalletChargeOrder.setServiceType(feeStandard.getServiceType());

        }

        // set 活动id、赠送单号
        userWalletChargeOrder.setGiveChargeOrderNo(chargeOrderNoGive);
        userWalletChargeOrder.setBuyOneActiveId(couponActiveBuyOneFreeOne.getId());
        userWalletChargeOrder.setCity(city);
        userWalletChargeOrder.setIsrefund(false);
        userWalletChargeOrderService.insert(userWalletChargeOrder);

        //赠送订单
        UserWalletChargeOrder userWalletChargeOrderGive = new UserWalletChargeOrder();
        BeanUtils.copyProperties(userWalletChargeOrder,userWalletChargeOrderGive);
        userWalletChargeOrderGive.setChargeOrderNo(chargeOrderNoGive);
        userWalletChargeOrderGive.setBuyOneActiveId(null);
        userWalletChargeOrderGive.setFee(0d);
        userWalletChargeOrderGive.setPackageNums(couponActiveBuyOneFreeOne.getNum());
        userWalletChargeOrderService.insert(userWalletChargeOrderGive);

        //更新日志记录
        boolean isUplog = couponActiveBuyOneFreeOneService.updataCouponActiveRecoveLog(user.getId(),couponActiveBuyOneFreeOne.getId(),chargeOrderNo,chargeOrderNoGive);
        logger.warn("插入付款月卡成功：{}|赠送月卡={}|更新日志={}",chargeOrderNo,chargeOrderNoGive,isUplog);
        if(!isUplog){
            //如果日志更新失败,则回滚
            //回滚事务处理
            //TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            LeaseException.throwSystemException(LeaseExceEnums.CREATE_ORDER_ERROR);
        }
        return chargeOrderNo;
    }

    @Override
    public UserWalletChargeOrder add2(TimePackageChargeOrderAddDto dto) {

        //TODO 限制车电套餐用户直接购买月卡、只能通过车电套餐进行续费 add by 2020-08-14
        //创建月卡订单时、判断当前用户是否有车电套餐的存在
        int checkResult = leaseCarService.checkLeaseCarContractStatus();
        if(checkResult == 1 || checkResult == 2){
            //0=无车电租赁、1=有车电租赁、2=有车电租赁、且已逾期
            LeaseException.throwSystemException(LeaseExceEnums.LEASE_CAR_BUSINESS_ERROR.getCode(), "尊敬的骑士您好，您是车电套餐用户，请转至车电套餐购买服务。");
        }

        User currentUser = userService.getCurrentUser();

        //判断月卡购买限购  2020-01-03
        FeeStandard feeStandardLimit = feeStandardService.selectById(dto.getFeeStandardId());
        if(Objects.nonNull(feeStandardLimit) && feeStandardLimit.getPurchaseLimit()>0){
            //统计购买月卡时间大于限购收费套餐创建时间的月卡数量
            Integer count = selectCount(new EntityWrapper<TimePackageOrder>().gt("ctime", feeStandardLimit.getCtime())
                    .eq("user_id", currentUser.getId())
                    .eq("province", feeStandardLimit.getProvince())
                    .eq("city", feeStandardLimit.getCity())
                    .eq("status", OrderStatus.PAYED.getCode())
                    .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
            if(count>=feeStandardLimit.getPurchaseLimit()){
                LeaseExceEnums leaseExceEnums = LeaseExceEnums.EXCEEDING_PURCHASE_LIMIT;
                leaseExceEnums.setMessage("当地月卡每人限购"+feeStandardLimit.getPurchaseLimit()+"张，您已超出限额。谢谢使用！");
                LeaseException.throwSystemException(leaseExceEnums);
            }
            logger.info("用户ID={}购买月卡未达到限购条件,purchaseLimit={},count={}", currentUser.getId(), feeStandardLimit.getPurchaseLimit(),count);
        }else{
            logger.info("用户ID={}购买月卡不限购,purchaseLimit={}", currentUser.getId(), feeStandardLimit.getPurchaseLimit());
        }

        //micheal add begin
        Date nowDate = new Date();
        UserWalletChargeOrder userWalletChargeOrder = new UserWalletChargeOrder();
        userWalletChargeOrder.setChargeOrderNo(LeaseUtil.generateOrderNo(TradeOrderType.TIME_PACKAGE.getCode()));
        userWalletChargeOrder.setWalletType(WalletEnum.PACKAGE.getCode());
        userWalletChargeOrder.setWalletName(WalletEnum.PACKAGE.getName());
        userWalletChargeOrder.setCtime(nowDate);

        userWalletChargeOrder.setUsername(currentUser.getNickname());
        userWalletChargeOrder.setUserId(currentUser.getId());
        userWalletChargeOrder.setStatus(UserWalletChargeOrderType.INIT.getCode());

        FeeStandard feeStandard;
        Integer num;
        if (dto.getPromotionId() != null) {
            // 促销
            FeeStandardPromotion feeStandardPromotion = feeStandardPromotionService.selectById(dto.getPromotionId());
            feeStandard = feeStandardService.selectById(feeStandardPromotion.getFeeStandardId());
            num = feeStandardPromotion.getNum();
            userWalletChargeOrder.setFee(feeStandardPromotion.getFee().doubleValue());
        } else {
            // 满赠
            feeStandard = feeStandardService.selectById(dto.getFeeStandardId());
            num = dto.getNum();
            userWalletChargeOrder.setFee(feeStandard.getPrice().multiply(new BigDecimal(num)).doubleValue());
            List<FeeStandardGive> giveList = feeStandardGiveService
                    .selectList(new EntityWrapper<FeeStandardGive>().eq("fee_standard_id", dto.getFeeStandardId()).orderBy("full_num", false));
            for (FeeStandardGive give : giveList) {
                if (num >= give.getFullNum()) {
                    num += give.getGiveNum();
                    break;
                }
            }
        }

        // 其它地区有使用中订单
        OrderBase orderBase = orderBaseService.selectOne(new EntityWrapper<OrderBase>().eq("user_id", currentUser.getId())
                .eq("order_status", OrderStatus.USING.getCode()).last("limit 1"));
        if(Objects.nonNull(orderBase)){
            // 查地区,不一致，弹出提示
            Device device = deviceService.getDeviceByMac(orderBase.getRentalCabinetMac());
            if(Objects.nonNull(device)){
                DeviceLaunchArea launchArea = deviceLaunchAreaService.selectById(device.getLaunchAreaId());
                if(Objects.nonNull(launchArea) && !Objects.equals(feeStandard.getCity(), launchArea.getCity())){
                    //尊敬的骑士，您在【%1$s】存在进行中的订单，请您及时处理
                    LeaseException.throwSystemException(LeaseExceEnums.EXIST_USE_ORDER, launchArea.getCity() + "存在进行中的订单，请您及时处理");
                }
            }
        }


        userWalletChargeOrder.setPackageNums(num);
        userWalletChargeOrder.setPackageUnit(feeStandard.getUnit());
        userWalletChargeOrder.setProvince(feeStandard.getProvince());
        userWalletChargeOrder.setCity(feeStandard.getCity());
        String DisenableCity = SysConfigUtils.get(CommonSystemConfig.class).getDisenableRefundStatusCity();
        String DisRefundCitys[] = null;
        if (DisenableCity.endsWith(",")) {//判断最后一位是不是逗号
            DisRefundCitys = DisenableCity.substring(0, DisenableCity.length() - 1).split(",");
        } else {
            DisRefundCitys = DisenableCity.split(",");
        }
        boolean isDisRefund = AreaUtil.cityLoop(DisRefundCitys, feeStandard.getCity());//匹配成功则返回true，匹配失败，则返回false
        if(isDisRefund){
            userWalletChargeOrder.setIsrefund(false);
        }else {
            userWalletChargeOrder.setIsrefund(true);
        }

        //买一送一活动，通过配置项读取相关数据，判断是否是当前活动范围内
        buyOneGivOne(userWalletChargeOrder);

        userWalletChargeOrderService.insert(userWalletChargeOrder);
        return userWalletChargeOrder;
    }


    private void buyOneGivOne(UserWalletChargeOrder userWalletChargeOrder){
        String buyOneGetOneActivityIds = SysConfigUtils.get(CommonSystemConfig.class).getBuyOneGetOneActivityId();
//        String buyOneGetOneNewUserCitys = SysConfigUtils.get(CommonSystemConfig.class).getBuyOneGetOneNewUserCity();
        if(Objects.nonNull(buyOneGetOneActivityIds)){
            Date nowDate = new Date();
            String[] splits = buyOneGetOneActivityIds.split(",");
            if(Objects.nonNull(splits)){
                for(String split:splits){
                    try {
                        Integer activityId = Integer.valueOf(split);
                        CouponActiveBuyOneFreeOne couponActiveBuyOneFreeOne = new CouponActiveBuyOneFreeOne();
                        couponActiveBuyOneFreeOne.setId(activityId);
                        couponActiveBuyOneFreeOne = couponActiveBuyOneFreeOneDao.selectOne(couponActiveBuyOneFreeOne);
                        if(Objects.nonNull(couponActiveBuyOneFreeOne)){
                            String city = couponActiveBuyOneFreeOne.getCity();
                            Date statTime = couponActiveBuyOneFreeOne.getStatTime();
                            Date endTime = couponActiveBuyOneFreeOne.getEndTime();
                            Integer userType = couponActiveBuyOneFreeOne.getUserType();  // 用户类型  1 新用户   2老用户    0 不限制用户
                            if(Objects.equals(city, userWalletChargeOrder.getCity()) && nowDate.before(endTime) && nowDate.after(statTime)){
                                //统计月卡数量 , 活动没人限购一次
                                ArrayList<Integer> list = new ArrayList<>();
                                list.add(OrderStatus.FINISH.getCode());
                                list.add(OrderStatus.REFUNDED.getCode());
                                int count = userWalletChargeOrderService.selectCount(new EntityWrapper<UserWalletChargeOrder>()
                                        .eq("user_id",userWalletChargeOrder.getUserId())
                                        .eq("city", city)
                                        .in("status", list)
                                        .eq("buy_one_active_id", couponActiveBuyOneFreeOne.getId()));
                                if(count > 0){
                                    logger.info("####月卡购买###用户已参与买一送一，userId:{},chargeOrderNo:{}",userWalletChargeOrder.getUserId(), userWalletChargeOrder.getChargeOrderNo());
                                    break;
                                }

                                if(Objects.nonNull(userType) && userType.intValue() == 1){ // 仅仅新用户可用
                                    ArrayList<Integer> fromTypes = new ArrayList<>();
                                    fromTypes.add(TimePackOrderFromType.COMPANYPAY.getType());
                                    fromTypes.add(TimePackOrderFromType.SELFPAY.getType());
                                    int tpkCount = selectCount(new EntityWrapper<TimePackageOrder>()
                                            .eq("user_id",userWalletChargeOrder.getUserId())
                                            .eq("city", city)
                                            .in("form_type", fromTypes));
                                    if(tpkCount > 0){
                                        logger.info("####月卡购买###买一送一限制{}地区仅新用户参与，非老用户，不参与活动，userId:{},chargeOrderNo:{}",userWalletChargeOrder.getUserId(), userWalletChargeOrder.getChargeOrderNo());
                                        break;
                                    }
                                }

                                String chargeOrderNoGive =LeaseUtil.generateOrderNo(TradeOrderType.TIME_PACKAGE.getCode());
                                userWalletChargeOrder.setGiveChargeOrderNo(chargeOrderNoGive);
                                userWalletChargeOrder.setBuyOneActiveId(activityId);
                                userWalletChargeOrder.setIsrefund(false);

                                UserWalletChargeOrder userWalletChargeOrderGive = new UserWalletChargeOrder();
                                BeanUtils.copyProperties(userWalletChargeOrder,userWalletChargeOrderGive);
                                userWalletChargeOrderGive.setChargeOrderNo(chargeOrderNoGive);
                                userWalletChargeOrderGive.setBuyOneActiveId(null);
                                userWalletChargeOrderGive.setFee(0d);
                                userWalletChargeOrderGive.setPackageNums(couponActiveBuyOneFreeOne.getNum());
                                userWalletChargeOrderService.insert(userWalletChargeOrderGive);
                                logger.info("###月卡购买###买一送一，userId:{},chargeOrderNo:{},chargeOrderNoGive:{}",userWalletChargeOrder.getUserId(), userWalletChargeOrder.getChargeOrderNo(), chargeOrderNoGive);
                                break;
                            }
                        }
                    } catch (Exception e){
                        logger.error("月卡购买，下单接口买一送一活动异常:{}",e);
                    }
                }
            }


        }
    }

    /**
     * @return
     * @Author fuzball
     * @Description 双11活动专用
     * @Date 2019/11/4 20:18
     * @Param
     **/
    @Override
    public String add1111(String city,BigDecimal fee,Integer package_nums) {
        User currentUser = userService.getCurrentUser();
        boolean isRefund = false;
        UserWalletChargeOrder userWalletChargeOrder = new UserWalletChargeOrder();
        userWalletChargeOrder.setChargeOrderNo(LeaseUtil.generateOrderNo(TradeOrderType.TIME_PACKAGE.getCode()));
        userWalletChargeOrder.setWalletType(WalletEnum.PACKAGE.getCode());
        userWalletChargeOrder.setWalletName(WalletEnum.PACKAGE.getName());
        userWalletChargeOrder.setCtime(new Date());

        userWalletChargeOrder.setUsername(currentUser.getNickname());
        userWalletChargeOrder.setUserId(currentUser.getId());
        userWalletChargeOrder.setStatus(UserWalletChargeOrderType.INIT.getCode());

        FeeStandard feeStandard = feeStandardService.getFeeStandard(city);
        userWalletChargeOrder.setFee(fee.doubleValue());
        String orderUnit = Objects.isNull(feeStandard) ? "天" : feeStandard.getUnit();
        String orderProvince = Objects.isNull(feeStandard) ? "广东省" : feeStandard.getProvince();
        String orderCity = Objects.isNull(feeStandard) ? city : feeStandard.getCity();
        //查找已有绑定柜子
        EntityWrapper<TimePackageOrder> timePackageOrderEntityWrapper = new EntityWrapper<>();
        timePackageOrderEntityWrapper.eq("user_id", currentUser.getId()).eq("city",orderCity).isNotNull("cabinet_sno").orderBy("utime", false).last("limit 1");
        TimePackageOrder lastTimePackageOrder = selectOne(timePackageOrderEntityWrapper);
        if (Objects.isNull(lastTimePackageOrder)) {
            userWalletChargeOrder.setBindCabinetSno("10516020398981591568");
        } else {
            userWalletChargeOrder.setBindCabinetSno(lastTimePackageOrder.getCabinetSno());
        }

        userWalletChargeOrder.setIsrefund(isRefund);//设置不可退款
        userWalletChargeOrder.setPackageNums(package_nums);
        userWalletChargeOrder.setPackageUnit(orderUnit);
        userWalletChargeOrder.setProvince(orderProvince);
        userWalletChargeOrder.setCity(orderCity);
        userWalletChargeOrderService.insert(userWalletChargeOrder);
        return userWalletChargeOrder.getChargeOrderNo();
    }

    /**
     * 双11支付购买抵扣券
     *
     * @return
     */
    @Override
    public boolean generateCouponData(UserWalletChargeOrder userWalletChargeOrder, String reason) {
        Coupon coupon = couponService.selectById(userWalletChargeOrder.getCouponId());
        CouponKey couponKey = couponService.generateDataLong(coupon, userWalletChargeOrder.getUserId());
        boolean isCreatestatus = couponDataService.generateCouponData(couponKey, reason, "system");
        //更新钱包
        logger.info(reason + "购买抵扣券:{},{}",userWalletChargeOrder.getChargeOrderNo(),userWalletChargeOrder.getStatus());
        UserWalletChargeOrder walletChargeOrder = userWalletChargeOrderService.selectById(userWalletChargeOrder.getChargeOrderNo());
        walletChargeOrder.setCouponKey(couponKey.getCouponKey());
        userWalletChargeOrderService.updateById(walletChargeOrder);
        return isCreatestatus;
    }

    /**
     * 双11月卡活动统计
     * @return
     */
    @Override
    public Integer getTotal111(BigDecimal fee,Integer package_nums) {
        return userWalletChargeOrderService.selectCount(new EntityWrapper<UserWalletChargeOrder>()
                .eq("status",5)
                .eq("fee",fee)
                .eq("package_nums",package_nums));
    }
    /**
     * 双11月卡活动获取自己是否购买过订单
     * @return
     */
    @Override
    public UserWalletChargeOrder getUser1111(User user, BigDecimal fee,Integer package_nums, boolean iscoupon) {
        if(iscoupon){
            return userWalletChargeOrderService.selectOne(new EntityWrapper<UserWalletChargeOrder>()
                    .eq("user_id",user.getId())
                    .eq("wallet_type",WalletEnum.COUPON.getCode())
                    .ge("status",0)
                    .eq("is_refund",0)
                    .eq("fee",fee).last("limit 1"));
        }else{
            return userWalletChargeOrderService.selectOne(new EntityWrapper<UserWalletChargeOrder>()
                    .eq("user_id",user.getId())
                    .ge("status",0)
                    .eq("fee",fee)
                    .eq("is_refund",0)
                    .eq("package_nums",package_nums).last("limit 1"));
        }

    }
    /**
     * @Author fuzball
     * @Description 双11 ,购买抵扣券
     * @Date 2019/11/4 15:22
     * @Param couponId
     * @return 返回待付款订单号
     **/
    @Override
    public String addCoupon(CouponApprovalDto dto) {
        User currentUser = userService.getCurrentUser();

        //micheal add begin
        UserWalletChargeOrder userWalletChargeOrder = new UserWalletChargeOrder();
        userWalletChargeOrder.setChargeOrderNo(LeaseUtil.generateOrderNo(TradeOrderType.COUPON.getCode()));
        userWalletChargeOrder.setWalletType(WalletEnum.COUPON.getCode());
        userWalletChargeOrder.setWalletName(WalletEnum.COUPON.getName());
        userWalletChargeOrder.setCtime(new Date());

        userWalletChargeOrder.setUsername(currentUser.getNickname());
        userWalletChargeOrder.setUserId(currentUser.getId());
        userWalletChargeOrder.setStatus(UserWalletChargeOrderType.INIT.getCode());

        if(Objects.nonNull(dto)){
            userWalletChargeOrder.setIsrefund(dto.getIsrefund());
        }else {
            //不能退款
            userWalletChargeOrder.setIsrefund(false);
        }

        //抵扣券ID
        userWalletChargeOrder.setCouponId(dto.getCouponId());
        userWalletChargeOrder.setProvince(dto.getProvince());
        userWalletChargeOrder.setCity(dto.getCity());

        BigDecimal fee = SysConfigUtils.get(CommonSystemConfig.class).getDoubleOne99coupon();

        userWalletChargeOrder.setFee(fee.doubleValue());
        userWalletChargeOrderService.insert(userWalletChargeOrder);
        return userWalletChargeOrder.getChargeOrderNo();
    }
    /**
     * @Author fuzball
     * @Description
     * @Date 2019/11/4 16:55
     * @Param 双11 ,购买抵扣券预生成订单
     * @return
     **/
    @Override
    public Map<String, Object> prePayCoupon(String chargeOrderNo, Integer payType) {
        UserWalletChargeOrder userWalletChargeOrder = userWalletChargeOrderService.selectById(chargeOrderNo);

        if (userWalletChargeOrder == null) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
        }
        Product product = productService.selectOne(new EntityWrapper<Product>()
                .eq("gizwits_product_key", SpecialProduct.BOLIWEI_CABINET_PK)
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
        SysUserExt sysUserExt = sysUserExtService.selectById(product.getManufacturerId());
        sysUserExt.setWxPayBody("购买活动优惠券");
        Date nowTime = new Date();
        Date newTime=  SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayTime();
        if(nowTime.after(newTime)){
            String mchId = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchid();//商户ID
            String partnerSecret = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchSecret();//商户秘钥
            String wxCertPath = SysConfigUtils.get(CommonSystemConfig.class).getSZYDWxCertDirectoryPath();//证书路径
            sysUserExt.setWxParenterId(mchId);
            sysUserExt.setWxPartnerSecret(partnerSecret);
            sysUserExt.setWxCertPath(wxCertPath);
        }
        Map<String, Object> map = new HashMap<>();
        map.put("orderNo", userWalletChargeOrder.getChargeOrderNo());

        boolean isRefund = true;

        map.put("fee", userWalletChargeOrder.getFee());
        map.put("sysUserExt", sysUserExt);
        map.put("subject", TradeOrderType.TIME_PACKAGE.getName());
        map.put("body", userWalletChargeOrder.getPackageNums() + userWalletChargeOrder.getPackageUnit());

        UserWalletChargeOrder forUpdate = new UserWalletChargeOrder();
        forUpdate.setChargeOrderNo(userWalletChargeOrder.getChargeOrderNo());
        forUpdate.setPayType(payType);
        forUpdate.setStatus(OrderStatus.PAYING.getCode());
        forUpdate.setUtime(new Date());
        forUpdate.setPayType(PayType.WEIXINPAY.getCode());
        forUpdate.setIsrefund(isRefund);
        try {
            //双十一专属活动代码
            String format = "yyyy-MM-dd HH:mm:ss";
            String startTimestr = SysConfigUtils.get(CommonSystemConfig.class).getDoubleOneStattime();
            String endTimestr = SysConfigUtils.get(CommonSystemConfig.class).getDoubleOneEndtime();
            Date startTime = new SimpleDateFormat(format).parse(startTimestr);
            Date endTime = new SimpleDateFormat(format).parse(endTimestr);
            boolean isDouble1111 = DateUtil.isEffectiveDate(nowTime, startTime, endTime);
            if (isDouble1111) {
                //是否是双11活动
                forUpdate.setIsrefund(false);
            }
        } catch (Exception ex) {
            logger.error("双11活动异常：{}", ex);
        }
        forUpdate.setRemake("优惠券活动");
        userWalletChargeOrderService.updateById(forUpdate);

        return map;
    }

    @Override
    public Map<String, Object> prePayActivity(String chargeOrderNo, Integer payType) {
        UserWalletChargeOrder userWalletChargeOrder = userWalletChargeOrderService.selectById(chargeOrderNo);

        if (userWalletChargeOrder == null) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
        }
        Product product = productService.selectOne(new EntityWrapper<Product>()
                .eq("gizwits_product_key", SpecialProduct.BOLIWEI_CABINET_PK)
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
        SysUserExt sysUserExt = sysUserExtService.selectById(product.getManufacturerId());
        sysUserExt.setWxPayBody("购买开城活动买一送一月卡");
        Date nowTime = new Date();
        Date newTime=  SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayTime();
        if(nowTime.after(newTime)){
            String mchId = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchid();//商户ID
            String partnerSecret = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchSecret();//商户秘钥
            String wxCertPath = SysConfigUtils.get(CommonSystemConfig.class).getSZYDWxCertDirectoryPath();//证书路径
            sysUserExt.setWxParenterId(mchId);
            sysUserExt.setWxPartnerSecret(partnerSecret);
            sysUserExt.setWxCertPath(wxCertPath);
        }
        Map<String, Object> map = new HashMap<>();
        map.put("orderNo", userWalletChargeOrder.getChargeOrderNo());

        map.put("fee", userWalletChargeOrder.getFee());
        map.put("sysUserExt", sysUserExt);
        map.put("subject", TradeOrderType.TIME_PACKAGE.getName());
        map.put("body", userWalletChargeOrder.getPackageNums() + userWalletChargeOrder.getPackageUnit());

        UserWalletChargeOrder forUpdate = new UserWalletChargeOrder();
        forUpdate.setChargeOrderNo(userWalletChargeOrder.getChargeOrderNo());
        forUpdate.setPayType(payType);
        forUpdate.setStatus(OrderStatus.PAYING.getCode());
        forUpdate.setUtime(new Date());
        forUpdate.setRemake("开城活动");
        userWalletChargeOrderService.updateById(forUpdate);

        return map;
    }

    /**
     * 买一送一活动
     * @param chargeOrderNo
     * @param payType
     * @return
     */
    @Override
    public Map<String, Object> prePayBuyOneActivity(String chargeOrderNo, Integer payType) {
        UserWalletChargeOrder userWalletChargeOrder = userWalletChargeOrderService.selectById(chargeOrderNo);

        if (userWalletChargeOrder == null) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
        }
        Product product = productService.selectOne(new EntityWrapper<Product>()
                .eq("gizwits_product_key", SpecialProduct.BOLIWEI_CABINET_PK)
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
        SysUserExt sysUserExt = sysUserExtService.selectById(product.getManufacturerId());
        sysUserExt.setWxPayBody("套餐活动");
        Date nowTime = new Date();
        Date newTime=  SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayTime();
        if(nowTime.after(newTime)){
            String mchId = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchid();//商户ID
            String partnerSecret = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchSecret();//商户秘钥
            String wxCertPath = SysConfigUtils.get(CommonSystemConfig.class).getSZYDWxCertDirectoryPath();//证书路径
            sysUserExt.setWxParenterId(mchId);
            sysUserExt.setWxPartnerSecret(partnerSecret);
            sysUserExt.setWxCertPath(wxCertPath);
        }
        Map<String, Object> map = new HashMap<>();
        map.put("orderNo", userWalletChargeOrder.getChargeOrderNo());

        map.put("fee", userWalletChargeOrder.getFee());
        map.put("sysUserExt", sysUserExt);
        map.put("subject", TradeOrderType.TIME_PACKAGE.getName());
        map.put("body", userWalletChargeOrder.getPackageNums() + userWalletChargeOrder.getPackageUnit());

        UserWalletChargeOrder forUpdate = new UserWalletChargeOrder();
        forUpdate.setChargeOrderNo(userWalletChargeOrder.getChargeOrderNo());
        forUpdate.setPayType(payType);
        forUpdate.setStatus(OrderStatus.PAYING.getCode());
        forUpdate.setUtime(new Date());
        forUpdate.setRemake("套餐活动");
        userWalletChargeOrderService.updateById(forUpdate);

        return map;
    }

    @Override
    public Map<String, Object> prePayActivityOfficial(String chargeOrderNo, Integer payType) {
        UserWalletChargeOrder userWalletChargeOrder = userWalletChargeOrderService.selectById(chargeOrderNo);

        if (userWalletChargeOrder == null) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
        }
        Product product = productService.selectOne(new EntityWrapper<Product>()
                .eq("gizwits_product_key", SpecialProduct.BOLIWEI_CABINET_PK)
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
        SysUserExt sysUserExt = sysUserExtService.selectById(product.getManufacturerId());
        sysUserExt.setWxPayBody("购买开城活动买一送一月卡");
        Date nowTime = new Date();
        Date newTime=  SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayTime();
        if(nowTime.after(newTime)){
            String mchId = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchid();//商户ID
            String partnerSecret = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchSecret();//商户秘钥
            String wxCertPath = SysConfigUtils.get(CommonSystemConfig.class).getSZYDWxCertDirectoryPath();//证书路径
            sysUserExt.setWxParenterId(mchId);
            sysUserExt.setWxPartnerSecret(partnerSecret);
            sysUserExt.setWxCertPath(wxCertPath);
        }
        Map<String, Object> map = new HashMap<>();
        map.put("orderNo", userWalletChargeOrder.getChargeOrderNo());

        map.put("fee", userWalletChargeOrder.getFee());
        map.put("sysUserExt", sysUserExt);
        map.put("subject", TradeOrderType.TIME_PACKAGE.getName());
        map.put("body", userWalletChargeOrder.getPackageNums() + userWalletChargeOrder.getPackageUnit());

        UserWalletChargeOrder forUpdate = new UserWalletChargeOrder();
        forUpdate.setChargeOrderNo(userWalletChargeOrder.getChargeOrderNo());
        forUpdate.setPayType(payType);
        forUpdate.setStatus(OrderStatus.PAYING.getCode());
        forUpdate.setUtime(new Date());
        forUpdate.setRemake("开城活动");
        userWalletChargeOrderService.updateById(forUpdate);

        return map;
    }

    @Override
    public Map<String, Object> prePay(String chargeOrderNo, Integer payType, String cabinetSno,String couponKey) {
        UserWalletChargeOrder userWalletChargeOrder = userWalletChargeOrderService.selectById(chargeOrderNo);

        if (userWalletChargeOrder == null) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
        }
        Product product = productService.selectOne(new EntityWrapper<Product>()
                .eq("gizwits_product_key", SpecialProduct.BOLIWEI_CABINET_PK)
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
        SysUserExt sysUserExt = sysUserExtService.selectById(product.getManufacturerId());
        sysUserExt.setWxPayBody("套餐");
        Date nowTime = new Date();
        Date newTime=  SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayTime();
        if(nowTime.after(newTime)){
            String mchId = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchid();//商户ID
            String partnerSecret = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchSecret();//商户秘钥
            String wxCertPath = SysConfigUtils.get(CommonSystemConfig.class).getSZYDWxCertDirectoryPath();//证书路径
            sysUserExt.setWxParenterId(mchId);
            sysUserExt.setWxPartnerSecret(partnerSecret);
            sysUserExt.setWxCertPath(wxCertPath);
        }
        Map<String, Object> map = new HashMap<>();
        map.put("orderNo", userWalletChargeOrder.getChargeOrderNo());
        boolean isRefund = true;
        if (Objects.nonNull(userWalletChargeOrder.getIsrefund())) {
            isRefund = userWalletChargeOrder.getIsrefund();
        }

        //判断是否使用了抵扣优惠券
        if(couponKey != null){
            CouponData couponData = couponDataService.selectOne(new EntityWrapper<CouponData>()
                    .eq("coupon_key",couponKey).eq("user_id",userWalletChargeOrder.getUserId()));
            if(couponData != null){
                BigDecimal b1 = new BigDecimal(userWalletChargeOrder.getFee().toString());
                BigDecimal b2 = new BigDecimal(couponData.getFree().toString());
                Double fee = 0.0d;

                if(Objects.nonNull(userWalletChargeOrder.getCouponKey())){
                    fee = userWalletChargeOrder.getFee();
                }else {
                    fee = new Double(b1.subtract(b2).doubleValue());

                    //如果是满减卷，判断是否达到满减金额
                    Double freeFla = couponData.getFreeFlag();
                    if(Objects.nonNull(freeFla)){
                        double freeFlag = couponData.getFreeFlag();
                        double newFee = userWalletChargeOrder.getFee();
                        if(CouponType.ACTIVITY.getCode().equals(couponData.getType()) && freeFlag > newFee){
                            LeaseException.throwSystemException(LeaseExceEnums.NOT_COUPON_USE);
                        }
                    }
                }

                isRefund =couponData.getIsrefund();
                if(fee <= 0){
                    LeaseException.throwSystemException(LeaseExceEnums.NON_POSITIVE_INTEGER);
//                    fee = 0.0;
                }


                // 添加使用抵扣卷记录
                userWalletChargeOrder.setFee(fee);
                userWalletChargeOrder.setDiscountMoney(couponData.getFree());
                userWalletChargeOrder.setActivityName(couponData.getName());
                userWalletChargeOrder.setCouponKey(couponData.getCouponKey());
                userWalletChargeOrder.setIsrefund(isRefund);
                userWalletChargeOrderService.updateById(userWalletChargeOrder);

            }
        }



        map.put("fee", userWalletChargeOrder.getFee());
        map.put("sysUserExt", sysUserExt);
        map.put("subject", TradeOrderType.TIME_PACKAGE.getName());
        map.put("body", userWalletChargeOrder.getPackageNums() + userWalletChargeOrder.getPackageUnit());

        UserWalletChargeOrder forUpdate = new UserWalletChargeOrder();
        forUpdate.setChargeOrderNo(userWalletChargeOrder.getChargeOrderNo());
        forUpdate.setPayType(payType);
        forUpdate.setStatus(OrderStatus.PAYING.getCode());
        forUpdate.setUtime(new Date());
//        forUpdate.setPayType(PayType.WEIXINPAY.getCode());
        forUpdate.setBindCabinetSno(cabinetSno);
        forUpdate.setIsrefund(isRefund);
        /*try {
            //双十一专属活动代码
            String format = "yyyy-MM-dd HH:mm:ss";
            String startTimestr = SysConfigUtils.get(CommonSystemConfig.class).getDoubleOneStattime();
            String endTimestr = SysConfigUtils.get(CommonSystemConfig.class).getDoubleOneEndtime();
            Date startTime = new SimpleDateFormat(format).parse(startTimestr);
            Date endTime = new SimpleDateFormat(format).parse(endTimestr);
            boolean isDouble1111 = DateUtil.isEffectiveDate(nowTime, startTime, endTime);
            if (isDouble1111) {
                //是否是双11活动
                forUpdate.setIsrefund(false);
            }
        } catch (Exception ex) {
            logger.error("双11活动异常：{}", ex);
        }*/
        userWalletChargeOrderService.updateById(forUpdate);

        return map;
    }

    @Override
    public void finishPay(String orderNo) {
        Date now = new Date();

        TimePackageOrder forUpdate = new TimePackageOrder();
        forUpdate.setOrderNo(orderNo);
        forUpdate.setStatus(OrderStatus.PAYED.getCode());
        forUpdate.setPayTime(now);
        forUpdate.setUtime(now);
        if (updateById(forUpdate)) {
            // 先作废这个城市之前所有的有效订单
//            invalidateOrder(forUpdate.getUserId(), forUpdate.getProvince(), forUpdate.getCity());
        }
    }


    @Override
    public List<TimePackageOrder> getValidOrderList(Integer userId) {
        List<TimePackageOrder> validOrderList = selectList(new EntityWrapper<TimePackageOrder>()
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                .eq("user_id", userId)
                .eq("status", OrderStatus.PAYED.getCode())
                .gt("valid_time", new Date())
                .orderBy("valid_time"));
        if (validOrderList.isEmpty()) {

            //TODO 获取企业押金用户套餐
            TimePackageOrder companyUserValidOrder = getCompanyUserValidOrder(userId);
            if (companyUserValidOrder != null) {
                validOrderList.add(companyUserValidOrder);
            }
        }
        return validOrderList;
    }

    /**
     * 获取用户有效的月卡，包括激活使用和未使用的月卡,所有城市
     * @param userId
     * @return
     */
    @Override
    public List<TimePackageOrder> getUserValidOrderList(Integer userId) {
        EntityWrapper<TimePackageOrder>  timePackageOrderEntityWrapper= new EntityWrapper<TimePackageOrder>();
        List<Integer> list = new ArrayList<>();
        list.add(TimePackageOrderActiveStatus.ACTIVATION.getCode());
        list.add(TimePackageOrderActiveStatus.INACTIVATED.getCode());
        list.add(TimePackageOrderActiveStatus.FREEZE.getCode());
        timePackageOrderEntityWrapper.eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                .eq("user_id", userId)
                .eq("status",OrderStatus.PAYED.getCode())
                .in("active_status",list)
                .orderBy("valid_time");
        List<TimePackageOrder> validOrderList = selectList(timePackageOrderEntityWrapper);
        return validOrderList;
    }

    /**
     * 获取用户指定城市有效的月卡，包括激活使用和未使用的月卡.修改 ： 只查询该地区使用中月卡
     * @param userId
     * @param province
     * @param city
     * @return
     */
    @Override
    public List<TimePackageOrder> getUserValidOrderListByCity(Integer userId , String province, String city) {
        EntityWrapper<TimePackageOrder>  timePackageOrderEntityWrapper= new EntityWrapper<TimePackageOrder>();
//        List<Integer> list = new ArrayList<>();
//        list.add(TimePackageOrderActiveStatus.ACTIVATION.getCode());
//        list.add(TimePackageOrderActiveStatus.INACTIVATED.getCode());
//        list.add(TimePackageOrderActiveStatus.FREEZE.getCode());
        timePackageOrderEntityWrapper.eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                                    .eq("user_id", userId)
                                    .eq("status",OrderStatus.PAYED.getCode())
                                    .eq("active_status",TimePackageOrderActiveStatus.ACTIVATION.getCode())
                                    .orderBy("valid_time",true);
        AreaUtil.wrapLike(timePackageOrderEntityWrapper, province, city);
        List<TimePackageOrder> validOrderList = selectList(timePackageOrderEntityWrapper);
        return validOrderList;
    }

    /**
     * 获取用户指定多张月卡信息
     * @param chargeOrderNOS
     * @param userID
     * @return
     */
    @Override
    public List<TimePackageOrder> getTimePackOrderListTOorderNos(String[] chargeOrderNOS, Integer userID) {
        Wrapper<TimePackageOrder> packageOrderWrapper = new EntityWrapper<>();
        packageOrderWrapper.in("order_no", chargeOrderNOS)
                .eq("user_id", userID)
                .orderBy("valid_time", true).orderBy("pay_time", true);
        List<TimePackageOrder> timePackageOrderList = selectList(packageOrderWrapper);
        return timePackageOrderList;
    }

    @Override
    public TimePackageOrder getValidOrder(Integer userId, String province, String city) {
        TimePackageOrder timePackageOrder = getUsingTimePackageOrderByArea( userId,  province,  city);
        TimePackageOrder freezeTimePackageOrder = getFreezeTimePackageOrderByArea(userId, province, city);
        if (Objects.isNull(timePackageOrder) && Objects.isNull(freezeTimePackageOrder)){  //冻结月卡的逻辑加上
            timePackageOrder=getInActivatedOrderByArea(userId,  province,  city);
            if (Objects.nonNull(timePackageOrder)){
                Date nowDate = new Date();
                timePackageOrder.setActiveStatus(TimePackageOrderActiveStatus.ACTIVATION.getCode());
                timePackageOrder.setActiveTime(nowDate);
                timePackageOrder.setValidTime(TimeUtils.addDate(nowDate,timePackageOrder.getNum()));
                timePackageOrder.setUtime(new Date());
                updateById(timePackageOrder);
            }
            //同步旧数据的逻辑，目前生产已经没有旧数据，去掉该逻辑
            /*else {
                //查询旧数据，已失效的卡，修改为激活
                Wrapper<TimePackageOrder> inactivatedPackageCardWrapper = new EntityWrapper<TimePackageOrder>()
                        .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                        .eq("user_id", userId)
                        .eq("status", OrderStatus.PAYED.getCode())
                        .eq("active_status",TimePackageOrderActiveStatus.EXPIRED.getCode())
                        .gt("valid_time",new Date())
                        .orderBy("valid_time")
                        .last("limit 1");
                AreaUtil.wrapLike(inactivatedPackageCardWrapper, province, city);
                TimePackageOrder inactivatedPackageCard = selectOne(inactivatedPackageCardWrapper);
                if (Objects.nonNull(inactivatedPackageCard)) {
                    TimePackageOrder timePackageOrderUpdate = new TimePackageOrder();
                    timePackageOrderUpdate.setOrderNo(inactivatedPackageCard.getOrderNo());
                    timePackageOrderUpdate.setActiveStatus(TimePackageOrderActiveStatus.ACTIVATION.getCode());
                    Date nowDate = new Date();
                    timePackageOrderUpdate.setActiveTime(nowDate);
                    timePackageOrderUpdate.setValidTime(TimeUtils.addDate(nowDate, inactivatedPackageCard.getNum()));
                    timePackageOrderUpdate.setUtime(new Date());
                    updateById(timePackageOrderUpdate);
                }
            }*/
        }

        if (timePackageOrder == null) {
            //TODO 企业免押金
            timePackageOrder = getCompanyUserValidOrder(userId);
        }
        return timePackageOrder;
    }

    @Override
    public void invalidateOrder(Integer userId, String province, String city) {
        Wrapper<TimePackageOrder> wrapper = new EntityWrapper<TimePackageOrder>()
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                .eq("user_id", userId)
                .eq("status", OrderStatus.PAYED.getCode())
                .gt("valid_time", new Date());
        AreaUtil.wrapLike(wrapper, province, city);
        List<TimePackageOrder> forUpdate = new LinkedList<>();
        Date now = new Date();
        selectList(wrapper).forEach(validOrder -> {
            TimePackageOrder timePackageOrder = new TimePackageOrder();
            timePackageOrder.setOrderNo(validOrder.getOrderNo());
            timePackageOrder.setStatus(OrderStatus.EXPIRE.getCode());
            timePackageOrder.setUtime(now);
            forUpdate.add(timePackageOrder);
        });
        if (!forUpdate.isEmpty()) {
            updateBatchById(forUpdate);
        }
    }

    /**
     * 查询企业用户月租
     *
     * @param userId
     * @return
     */
    private TimePackageOrder getCompanyUserValidOrder(Integer userId) {
        User user = userService.selectById(userId);
        //TODO 企业用户月租套餐查询
        CompanyUser companyUser = companyUserService.getCompanyUser(user.getId());
        if (companyUser != null) {
            log.info("套餐查询，查找到{}企业用户：{}，企业月租有效期到{}", companyUser.getCompanyName(), user.getNickname(), companyUser.getTimePackageValidTime());
            if (companyUser.getTimePackageValidTime().after(new Date())) {
                TimePackageOrder validOrder = new TimePackageOrder();
                validOrder.setOrderNo("company_user:" + user.getNickname());
                validOrder.setValidTime(companyUser.getTimePackageValidTime());
                validOrder.setProvince(companyUser.getProvince());
                validOrder.setCity(companyUser.getCity());
                return validOrder;
            }
        }
        return null;
    }

    /*private TimePackageOrder getTestUserValidOrder(Integer userId) {
        User user = userService.selectById(userId);
        TestUser testUser = testUserService.getTestUser(user.getNickname());
        if (testUser != null) {
            log.info("套餐查询，查找到内测用户：{}，内测有效期到{}", user.getNickname(), testUser.getTimePackageValidTime());
            if (testUser.getTimePackageValidTime().after(new Date())) {
                TimePackageOrder validOrder = new TimePackageOrder();
                validOrder.setOrderNo("test_user:" + user.getNickname());
                validOrder.setValidTime(testUser.getTimePackageValidTime());
                validOrder.setProvince(testUser.getProvince());
                validOrder.setCity(testUser.getCity());
                return validOrder;
            }
        }
        return null;
    }*/

    @Override
    public void present(Integer userId, Integer days, String province, String city) {
        User user = userService.selectById(userId);
        if (!isFirstUse(user) || days <= 0) {
            return;
        }

        TimePackageOrder order = new TimePackageOrder();
        order.setOrderNo(LeaseUtil.generateOrderNo(TradeOrderType.TIME_PACKAGE.getCode()));
        order.setStatus(OrderStatus.PAYED.getCode());
        order.setUserId(user.getId());
        order.setFee(BigDecimal.ZERO);
        order.setNum(days);
        order.setUnit("天");
        order.setProvince(province);
        order.setCity(city);
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DATE, days);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        order.setValidTime(c.getTime());
        insert(order);
    }

    /**
     * 插入月租卡-企业代缴专用
     *
     * @param userId
     * @param days
     * @param province
     * @param city
     * @param unit     天，月，年
     */
    @Override
    public String presentToCompany(BigDecimal fee, Integer userId, Integer days, String province, String city, String unit) {
        return presentToCompany(fee, userId, days, province, city, unit, null);
    }

    /**
     * 更新月租卡-企业代缴专用
     *
     * @param userId
     * @param days
     * @param province
     * @param city
     * @param unit             天，月，年
     * @param oldTimePackOrder 旧订单
     */
    @Override
    public String presentToCompany(BigDecimal fee, Integer userId, Integer days, String province, String city, String unit, TimePackageOrder oldTimePackOrder) {
        User user = userService.selectById(userId);
        if (days <= 0) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        TimePackageOrder order = new TimePackageOrder();
        order.setOrderNo(LeaseUtil.generateOrderNo(TradeOrderType.TIME_PACKAGE.getCode()));
        order.setStatus(OrderStatus.PAYED.getCode());
        order.setUserId(user.getId());
        order.setFee(BigDecimal.ZERO);
        order.setNum(days);
        order.setPayType(1);
        order.setUnit(unit);
        order.setPayTime(new Date());
        order.setProvince(province);
        order.setCity(city);
        //新增来源区分企业代缴
        order.setFormType(TimePackOrderFromType.COMPANYPAY.getType());
        order.setFee(fee);

        Calendar c = Calendar.getInstance();
        if (oldTimePackOrder != null) {
            order.setPreOrderNo(oldTimePackOrder.getOrderNo());
            order.setPreValidTime(oldTimePackOrder.getValidTime());
            c.setTime(oldTimePackOrder.getValidTime());
        }
        switch (unit) {
            case "天":
                c.add(Calendar.DATE, days);
                break;
            case "月":
                c.add(Calendar.MONTH, days);
                break;
            case "年":
                c.add(Calendar.YEAR, days);
                break;
        }
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        order.setValidTime(c.getTime());

        log.info("优惠券使用，到期:" + sdf.format(c.getTime()));
        insert(order);
        return order.getOrderNo();
    }


    /**
     * 插入月租卡-优惠券专用
     *
     * @param userId
     * @param days
     * @param province
     * @param city
     * @param unit     天，月，年
     */
    @Override
    public String presentToCoupon(Integer userId, Integer days, String province, String city, String unit) {
        return presentToCoupon(userId, days, province, city, unit, null);
    }

    /**
     * 更新月租卡-优惠券专用
     *
     * @param userId
     * @param days
     * @param province
     * @param city
     * @param unit             天，月，年
     * @param oldTimePackOrder 旧订单
     */
    @Override
    public String presentToCoupon(Integer userId, Integer days, String province, String city, String unit, TimePackageOrder oldTimePackOrder) {
        User user = userService.selectById(userId);
        if (days <= 0) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        TimePackageOrder order = new TimePackageOrder();
        order.setOrderNo(LeaseUtil.generateOrderNo(TradeOrderType.TIME_PACKAGE.getCode()));
        order.setStatus(OrderStatus.PAYED.getCode());
        order.setUserId(user.getId());
        order.setFee(BigDecimal.ZERO);
        order.setNum(days);
        order.setPayTime(new Date());
        order.setPayType(PayType.WEIXINPAY.getCode());
        order.setUnit(unit);
        order.setProvince(province);
        order.setCity(city);
        //新增来源区分优惠券赠送
        order.setFormType(TimePackOrderFromType.COUPON.getType());
        Calendar c = Calendar.getInstance();
        if (oldTimePackOrder != null) {
            order.setPreOrderNo(oldTimePackOrder.getOrderNo());
            order.setPreValidTime(oldTimePackOrder.getValidTime());
            c.setTime(oldTimePackOrder.getValidTime());
        }
        switch (unit) {
            case "天":
                c.add(Calendar.DATE, days);
                break;
            case "月":
                c.add(Calendar.MONTH, days);
                break;
            case "年":
                c.add(Calendar.YEAR, days);
                break;
        }
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        order.setValidTime(c.getTime());
        log.info("优惠券使用，到期:" + sdf.format(c.getTime()));
        insert(order);
        return order.getOrderNo();
    }

    /**
     *  冻结月卡返月卡卷
     * @param userId
     * @param days
     * @param province
     * @param city
     * @param unit    天，月，年
     * @param oldTimePackOrder 旧订单
     * @return
     */
    @Override
    public String presentToBlocked(Integer userId, Integer days, String province, String city, String unit, TimePackageOrder oldTimePackOrder) {
        User user = userService.selectById(userId);
        if (days <= 0) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        TimePackageOrder order = new TimePackageOrder();
        order.setOrderNo(LeaseUtil.generateOrderNo(TradeOrderType.TIME_PACKAGE.getCode()));
        order.setStatus(OrderStatus.PAYED.getCode());
        order.setUserId(user.getId());
        order.setFee(BigDecimal.ZERO);
        order.setNum(days);
        order.setPayTime(new Date());
        order.setPayType(1);
        order.setUnit(unit);
        order.setProvince(province);
        order.setCity(city);
        //新增来源区分优惠券赠送
        order.setFormType(TimePackOrderFromType.BLOCKED.getType());
        Calendar c = Calendar.getInstance();
        if (oldTimePackOrder != null) {
            order.setPreOrderNo(oldTimePackOrder.getOrderNo());
            order.setPreValidTime(oldTimePackOrder.getValidTime());
            c.setTime(oldTimePackOrder.getValidTime());
        }
        switch (unit) {
            case "天":
                c.add(Calendar.DATE, days);
                break;
            case "月":
                c.add(Calendar.MONTH, days);
                break;
            case "年":
                c.add(Calendar.YEAR, days);
                break;
        }
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        order.setValidTime(c.getTime());
        log.info("优惠券使用，到期:" + sdf.format(c.getTime()));
        insert(order);
        return order.getOrderNo();
    }


    @Override
    public boolean isFirstUse(User user) {
        int timePackageOrderCount = selectCount(new EntityWrapper<TimePackageOrder>()
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                .eq("user_id", user.getId())
                .isNotNull("pay_time"));
        if (timePackageOrderCount > 0) {
            log.info("用户{}购买过套餐，不是第一次使用", user.getNickname());
            return false;
        }
        int orderCount = orderBaseService.selectCount(new EntityWrapper<OrderBase>()
                .eq("user_id", user.getId()));
        if (orderCount > 0) {
            log.info("用户{}租借过电池，不是第一次使用", user.getNickname());
            return false;
        }

        //TODO 企业免押用户 2018-9-3 14:24:05 fzr
        CompanyUser companyUser = companyUserService.getCompanyUser(user.getId());
        if (companyUser != null) {
            log.warn("用户{}是{}企业用户，不是第一次使用", user.getNickname(), companyUser.getCompanyName());
            return false;
        }
        return true;
    }

    @Override
    public Page<TimePackageOrderDto> list(Pageable<TimePackageOrderQueryDto> pageable) {
        SysUser SystemUser = sysUserService.getCurrentUser();
        Agent agent = agentService.getAgentBySysAccountId(SystemUser.getId());
        List<TimePackageOrderDto> list = new ArrayList<>();

        if (Objects.isNull(agent)) {
            list = baseMapper.list(pageable, pageable.getQuery());
        } else {
            TimePackageOrderQueryDto queryDto = pageable.getQuery();
            if (Objects.isNull(queryDto)) {
                queryDto = new TimePackageOrderQueryDto();
            }
            queryDto.setAgent_id(agent.getId());
            //改成地区绑定
//            queryDto.setProvince(agent.getProvince());
//            queryDto.setCity(agent.getCity());
            Date ctime = agent.getCtime();
            Date startTime = queryDto.getStartTime();
            if(Objects.isNull(startTime)){
                queryDto.setStartTime(ctime);
            } else {
                if(startTime.before(ctime)){
                    queryDto.setStartTime(ctime);
                }
            }
            list = baseMapper.getAgentTimePkgOrderList(pageable, queryDto);

        }

        for (TimePackageOrderDto timePackageOrderDto : list) {
            timePackageOrderDto.setStatusDesc(OrderStatus.getMsg(timePackageOrderDto.getStatus()));
            timePackageOrderDto.setPayTypeDesc(PayType.getName(timePackageOrderDto.getPayType()));
            timePackageOrderDto.setCity(timePackageOrderDto.getProvince() + "/" + timePackageOrderDto.getCity() );
            timePackageOrderDto.setNum(timePackageOrderDto.getNum() + timePackageOrderDto.getUnit());
            timePackageOrderDto.setServiceType(OrderServiceType.getName((Integer) timePackageOrderDto.getServiceTypeInt()));
        }
        Page<TimePackageOrderDto> page = new Page<>();
        BeanUtils.copyProperties(pageable, page);
        page.setRecords(list);

        return page;
    }

    @Override
    public Page<TimePackageOrderDto> getAgentTimePackageOrderList(Pageable<TimePackageOrderQueryDto> pageable) {

        List<TimePackageOrderDto> list = baseMapper.getAgentTimePkgOrderList(pageable, pageable.getQuery());

        for (TimePackageOrderDto timePackageOrderDto : list) {
            timePackageOrderDto.setStatusDesc(OrderStatus.getMsg(timePackageOrderDto.getStatus()));
            timePackageOrderDto.setPayTypeDesc(PayType.getName(timePackageOrderDto.getPayType()));
        }
        Page<TimePackageOrderDto> page = new Page<>();
        BeanUtils.copyProperties(pageable, page);
        page.setRecords(list);
        return page;
    }

    @Override
    public List<TimePackageOrder> getCompanyUserValidTPOrderByUserId(Integer userId) {

        EntityWrapper<TimePackageOrder> packageOrderEntityWrapper = new EntityWrapper<>();
        /*packageOrderEntityWrapper
                .eq("user_id", userId)
                .eq("form_type", TimePackageOrderFromType.COMPANYPAY.getType())
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                .eq("status", OrderStatus.PAYED.getCode())
                .gt("valid_time", new Date());
*/
        List<Integer> list = new ArrayList<>();
        list.add(TimePackageOrderActiveStatus.ACTIVATION.getCode());
        list.add(TimePackageOrderActiveStatus.INACTIVATED.getCode());
//        list.add(TimePackageOrderActiveStatus.FREEZE.getCode());
        packageOrderEntityWrapper.eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                .eq("user_id", userId)
                .eq("form_type", TimePackOrderFromType.COMPANYPAY.getType())
                .eq("status",OrderStatus.PAYED.getCode())
                .in("active_status",list);
        List<TimePackageOrder> lists = selectList(packageOrderEntityWrapper);

        if (lists.isEmpty()) {
            //TODO 获取企业押金用户套餐
            TimePackageOrder companyUserValidOrder = getCompanyUserValidOrder(userId);
            if (companyUserValidOrder != null) {
                lists.add(companyUserValidOrder);
            }
        }

        return lists;
    }

    @Override
    public TimePackageOrder getCompanyUserValidTPOrderForFirst(Integer userId) {
        EntityWrapper<TimePackageOrder> wrapper = new EntityWrapper<TimePackageOrder>();
        wrapper.eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                .eq("user_id", userId)
                .eq("status", OrderStatus.PAYED.getCode())
                .eq("form_type", TimePackOrderFromType.COMPANYPAY.getType())
                .gt("valid_time", new Date())
                .orderBy("valid_time", true)
                .last("limit 1");
        TimePackageOrder timePackageOrder = selectOne(wrapper);
        return timePackageOrder;
    }

    /**
     * 获取企业用户指定月租订单数据
     *
     * @param orderNo
     * @return
     */
    @Override
    public TimePackageOrder getCompanyUserValidTPOrderToOrderNo(String orderNo) {
        EntityWrapper<TimePackageOrder> wrapper = new EntityWrapper<TimePackageOrder>();
        wrapper.eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                .eq("order_no", orderNo)
                .eq("status", OrderStatus.PAYED.getCode())
                .eq("form_type", TimePackOrderFromType.COMPANYPAY.getType())
                .gt("valid_time", new Date())
                .orderBy("valid_time", false)
                .last("limit 1");
        TimePackageOrder timePackageOrder = selectOne(wrapper);
        return timePackageOrder;
    }

    @Override
    public Integer getTotalRent() {
        return timePackageOrderDao.getTotalRent();
    }

    @Override
    public Integer getRentIncreaseToday() {
        return timePackageOrderDao.getRentIncreaseToday();
    }

    @Override
    public List<Integer> selectCount() {
        List<Integer> list = timePackageOrderDao.getTimePackageOrderCount();
        return list;
    }

    /**
     * 冻结 ，解冻正在使用  2020-2-6 备注
     * @param userId
     * @return
     */
    @Override
    public List<TimePackageOrder> getTimePackageOrderList(Integer userId) {
        EntityWrapper<TimePackageOrder> wrapper = new EntityWrapper<TimePackageOrder>();
        List<Double> list = new ArrayList<>();
        list.add(0.00);
        list.add(0.01);
        wrapper.eq("user_id", userId)
                .notIn("fee", list)
                .eq("status", OrderStatus.PAYED.getCode())
                .orderBy("valid_time", true);
        return selectList(wrapper);
    }

    @Override
    public List<Integer> getUserId() {
        return timePackageOrderDao.getUserId();
    }

    @Override
    public TimePackageOrder getTimePackageOrder(String orderNo) {
        EntityWrapper<TimePackageOrder> wrapper = new EntityWrapper<TimePackageOrder>();
        wrapper.eq("order_no", orderNo);
        return selectOne(wrapper);
    }

    @Override
    public Page<ContinuityUserPackageDto> getContinuousUserList(Pageable<ContinuityUserPackageQueryDto> pageable) {
        //判断用户月两个月卡之间的间隔时间 < n (n可配置) 则为连续用户
        //可配置的月卡间隔天数
        int intervalDay = SysConfigUtils.get(CommonSystemConfig.class).getIntervalDay();
        //根据月卡数，倒序取所有有月卡的用户id、电话、月卡数等信息
        List<ContinuityUserPackageDto> userCountUse = timePackageOrderDao.getUserCountUse(pageable, pageable.getQuery());
        if (!ParamUtil.isNullOrEmptyOrZero(userCountUse)) {
            int day = 0;
            boolean flag = true;
            //非连续月卡用户list
            List<ContinuityUserPackageDto> discontinuousPackageUser = new ArrayList<>();
            for (ContinuityUserPackageDto userPackageDto : userCountUse) {
                //根据用户id取
                List<TimePackageOrder> timePackageOrderList = getTimePackageOrderList(userPackageDto.getUserId());
                if (!ParamUtil.isNullOrEmptyOrZero(timePackageOrderList) && timePackageOrderList.size() > 1) {
                    //遍历相邻月卡
                    for (int i = 0; i <= timePackageOrderList.size() - 2; i++) {
                        //最近一次月卡创建时间
                        Date xCtime = timePackageOrderList.get(timePackageOrderList.size() - i - 1).getCtime();
                        //前一次的月卡有效时间
                        Date sValidTime = timePackageOrderList.get(timePackageOrderList.size() - i - 2).getValidTime();
                        //判断是否间隔5天
                        if (TimeUtils.dayDiffX(sValidTime, xCtime) > intervalDay) {
                            //删除元素，退位
//                            timePackageOrderList.remove(timePackageOrderList.get(i));
//                            i--;
                            flag = false;
                            break;
                        }
                        //间隔天数，向上取整
                        day += (int) Math.ceil(TimeUtils.dayDiffX(sValidTime, xCtime));
                    }
                }
                if (flag) {
                    // 当前时间 + 相邻月卡间隙天数总和  (目的：加上月卡间隔时间，使计算更精确)
                    Date date = TimeUtils.addDay(new Date(), day);
                    //计算第一张月卡到 date 相隔多少月
                    int month = TimeUtils.calDiffMonth(timePackageOrderList.get(0).getCtime(), date);
                    //判断用户月卡数 < 开始购买月卡到现在的间隔月数
                    if (userPackageDto.getPackageCountUse() < month) {
                        //非连续用户，存入list
                        discontinuousPackageUser.add(userPackageDto);
                    }
                } else {
                    //存入不连续月卡用户list，遍历完后删除
                    discontinuousPackageUser.add(userPackageDto);
                }
            }
            //删除非连续月卡list
            userCountUse.removeAll(discontinuousPackageUser);
        }
        Page<ContinuityUserPackageDto> page = new Page<>();
        BeanUtils.copyProperties(pageable, page);
        page.setRecords(userCountUse);
        return page;
    }

    @Override
    public String setFrozenOrThaw(Integer isBlocked, String province, String city) {
        //获取当前用户
        User currentUser = userService.getCurrentUser();
        //操作返回
        String ru = null;
        Date nowDate = new Date();
        //查询活动
        SysConfPackage sysConfPackage = sysConfPackageService.getSysConfPackage(city);
            if (PackageBlockedType.BLOCKED.getCode().equals(isBlocked)) {  //设置冻结
                //查询最新月卡（激活的月卡）
                Wrapper<TimePackageOrder> wrapper = new EntityWrapper<>();
                wrapper.eq("user_id", currentUser.getId())
                        .eq("status", OrderStatus.PAYED.getCode())
                        .eq("active_status",TimePackageOrderActiveStatus.ACTIVATION.getCode())
                        .orderBy("valid_time")
                        .last("limit 1");
                wrapper = AreaUtil.wrapLike(wrapper,province,city);
                TimePackageOrder timePackageOrder = selectOne(wrapper);
                if(Objects.isNull(timePackageOrder)){
                    LeaseException.throwSystemException(LeaseExceEnums.NOT_TIME_PACKAGE);
                }
                log.info("【冻结月卡】当前操作为冻结月卡，用户id：{}", currentUser.getId());
                //非自费月卡不能冻结   取消企业代缴的限制 2020-01-17
                if(!(TimePackOrderFromType.SELFPAY.getType().equals(timePackageOrder.getFormType())||TimePackOrderFromType.COMPANYPAY.getType().equals(timePackageOrder.getFormType()))){
                    LeaseException.throwSystemException(LeaseExceEnums.NOT_SELFPAY);
                }

                //判断用户是否有使用中订单
                /*OrderBase usingPreOrder = orderBaseService.selectOne(new EntityWrapper<OrderBase>().eq("order_status", OrderStatus.USING.getCode())
                        .eq("user_id", currentUser.getId()).last("limit 1"));
                if (!ParamUtil.isNullOrEmptyOrZero(usingPreOrder)) {
                    log.warn("【冻结月卡】查询使用中订单不为null，用户id：{}", currentUser.getId());
                    LeaseException.throwSystemException(LeaseExceEnums.EXISTENCE_USEING_ORDER);
                }*/
                if (timePackageOrder.getValidTime().before(nowDate)) {
                    LeaseException.throwSystemException(LeaseExceEnums.TIME_PACKAGE_OVERDUE);
                }

                //剩余天数不足一天，不能冻结
                int i = TimeUtils.dayDiff(new Date(), timePackageOrder.getValidTime());
                if(i < 1){
                    LeaseException.throwSystemException(LeaseExceEnums.REMAINING_DAY_ERROR);
                }

                /**
                 * 冻结月卡次数
                 */
                //配置的功能开始时间
                Date start = sysConfPackage.getFunctionOpenTime();
                //配置的功能结束时间
                Date end = sysConfPackage.getFunctionEndTime();
                //配置的功能开启时间内的冻结次数
                int count = sysConfPackage.getBlockedCount();
                //查询当前人、任务、当前区域对应的所有冻结月卡记录
                int currentCount = timePackageOrderBlockedService.getCount(currentUser.getId(), sysConfPackage.getId(), city);
                //如果冻结月卡次数大于配置次数，则抛异常
                if(currentCount >= count){
                    LeaseException.throwSystemException(LeaseExceEnums.EXCEED_BLOCKED_USE);
                }
                //插入冻结记录
                TimePackageBlocked timepb = new TimePackageBlocked();
                timepb.setCtime(nowDate);
                timepb.setUtime(nowDate);
                timepb.setActivityId(sysConfPackage.getId());
                timepb.setUserId(currentUser.getId());
                timepb.setUserName(currentUser.getNickname());
                timepb.setOrderNo(timePackageOrder.getOrderNo());
                timepb.setIsBlocked(PackageBlockedType.BLOCKED.getCode());
                timepb.setStartBlockedTime(nowDate);
                timepb.setCity(city);
                timepb.setProvince(province);
                timepb.setThawtType(PackageThawType.UNTHAWED.getCode());
                timePackageOrderBlockedService.insert(timepb);
                //修改月卡状态为冻结
                timePackageOrder.setActiveStatus(TimePackageOrderActiveStatus.FREEZE.getCode());
                timePackageOrder.setUtime(nowDate);
                updateById(timePackageOrder);

                //返回
                ru = PackageBlockedType.BLOCKED.getCode() + "";
            } else { //解除冻结
                log.info("【解除冻结月卡】当前操作为解冻月卡，用户id：{}", currentUser.getId());
                //解冻根据活动id查出对应的活动
                TimePackageBlocked timePackageBlocked = timePackageOrderBlockedService.getTimePackageBlocked(currentUser.getId(), city);
                sysConfPackage = sysConfPackageService.selectById(timePackageBlocked.getActivityId());
                //系统配置的冻结天数
                int blockedDay = sysConfPackage.getBlockedPackageTime();
                //冻结月卡开始时间
                Date startBlockedTime = timePackageBlocked.getStartBlockedTime();
                /*
                 * 1、间隔时间不足1天，不新建月卡，冻结时间大于一天，才返回卡；
                 * 2、解冻时修改有效时间，记录冻结延续时间
                 */
                //冻结开始到结束时间(天)
                double n = (double) nowDate.getTime() / 1000 / 60 / 60 / 24;
                double s = (double)startBlockedTime.getTime() / 1000 / 60 / 60 / 24;
                int day = (int)(n -s);
//                log.info("new Date().getTime() long: {}" , new Date().getTime() );
//                log.info("startBlockedTime.getTime() long: {}" ,startBlockedTime.getTime() );
//                log.info("day + {}",day);

                //查询当前月卡
                TimePackageOrder timePackageOrder = selectOne(new EntityWrapper<TimePackageOrder>().eq("order_no", timePackageBlocked.getOrderNo()));
                if(day > 0){ //day大于0天，才延续月卡时间
                    //day如果大于blockedDay,则取blockedDay，反之取day
                    if (day > blockedDay) {
                        day = blockedDay;
                    }
                    //计算月卡有效期
                    Calendar c = Calendar.getInstance();
                    c.setTime(timePackageOrder.getValidTime());
                    c.add(Calendar.DATE, day);
                    c.set(Calendar.HOUR_OF_DAY, 0);
                    c.set(Calendar.MINUTE, 0);
                    c.set(Calendar.SECOND, 0);
                    c.set(Calendar.MILLISECOND, 0);
                    timePackageOrder.setValidTime(c.getTime());
                    //同一张月卡多次冻结，延续时间累加
                    if(Objects.nonNull(timePackageOrder.getIncreaseDay())){
                        day = day + timePackageOrder.getIncreaseDay();
                    }
                    timePackageOrder.setIncreaseDay(day);

                }
                if (Objects.isNull(timePackageOrder.getIncreaseDay())) {
                    timePackageOrder.setIncreaseDay(0);
                }
                //如果有效时间在当前时间之前，状态为失效，反之，为激活
                if (timePackageOrder.getValidTime().before(nowDate)) {
                    timePackageOrder.setActiveStatus(TimePackageOrderActiveStatus.EXPIRED.getCode());
                } else {
                    timePackageOrder.setActiveStatus(TimePackageOrderActiveStatus.ACTIVATION.getCode());
                }
                timePackageOrder.setUtime(nowDate);
                updateById(timePackageOrder);

                //解冻日期
                timePackageBlocked.setThawtTime(nowDate);
                timePackageBlocked.setIsBlocked(PackageBlockedType.NORMAL.getCode());
                timePackageBlocked.setUtime(nowDate);
                timePackageBlocked.setThawtType(PackageThawType.MANUAL_THAW.getCode());
                timePackageOrderBlockedService.updateById(timePackageBlocked);
                ru = PackageBlockedType.NORMAL.getCode() + "";

                //不存在这种场景
               /* //如果设置解冻后月卡为过期，则查询是否有未激活月卡，有，则激活
                if(TimePackageOrderActiveStatus.EXPIRED.getCode().equals(timePackageOrder.getActiveStatus())){
                    //查询未激活月卡
                    TimePackageOrder inActivatedOrderByArea = getInActivatedOrderByArea(currentUser.getId(), province, city);
                    if(Objects.nonNull(inActivatedOrderByArea)){
                        inActivatedOrderByArea.setActiveStatus(TimePackageOrderActiveStatus.ACTIVATION.getCode());

                        inActivatedOrderByArea.setActiveTime(nowDate);
                        Calendar c = Calendar.getInstance();
                        c.setTime(TimeUtils.addDate(nowDate,inActivatedOrderByArea.getNum()));
                        c.set(Calendar.HOUR_OF_DAY, 0);
                        c.set(Calendar.MINUTE, 0);
                        c.set(Calendar.SECOND, 0);
                        c.set(Calendar.MILLISECOND, 0);
                        inActivatedOrderByArea.setValidTime(c.getTime());
                        updateById(inActivatedOrderByArea);
                    }
                }*/

            }
        return ru;
    }

    @Override
    public Map<String, Integer> getNumber(String city) {
        Map<String,Integer> map = new HashMap<>();
        //获取当前用户
        User currentUser = userService.getCurrentUser();
        //查询活动
        SysConfPackage sysConfPackage = sysConfPackageService.getSysConfPackage(city);
        if(Objects.isNull(sysConfPackage)){
            //解冻根据活动id查出对应的活动
            TimePackageBlocked timePackageBlocked = timePackageOrderBlockedService.getTimePackageBlocked(currentUser.getId(), city);
            if(Objects.nonNull(timePackageBlocked)){
                SysConfPackage sysConfPackage1 = new SysConfPackage();
                sysConfPackage1.setId(timePackageBlocked.getActivityId());
                sysConfPackage = sysConfPackageService.selectById(sysConfPackage1);
            }
        }
        if(Objects.nonNull(sysConfPackage)){
            //配置的功能开启时间内的冻结次数
            int count = sysConfPackage.getBlockedCount();
            //查询当前人、任务、当前区域对应的所有冻结月卡记录
            int currentCount = timePackageOrderBlockedService.getCount(currentUser.getId(), sysConfPackage.getId(), city);
            count = count - currentCount;
            //活动冻结天数
            map.put("blockedPackageTime",sysConfPackage.getBlockedPackageTime());
            //剩余次数
            map.put("count",count);
        }

        return map;
    }

    @Override
    public boolean retreatTimePackage(String orderNo) {
//        User currentUser = userService.getCurrentUser();
        boolean b = tradeWeixinService.retreatTimePackage(orderNo);
        return b;
    }

    @Override
    public Map<String, Object> retreatTimePackageInfo(String orderNo) {

        TimePackageOrder timePackageOrder = getTimePackageOrder(orderNo);
        Map<String, Object> map = new HashMap<>();
        //退款金额
        BigDecimal reFee = new BigDecimal(0);
        BigDecimal fee = timePackageOrder.getFee();
        //月卡剩余有效天数
        int remainderDay = 0;
        if (TimePackageOrderActiveStatus.ACTIVATION.getCode().equals(timePackageOrder.getActiveStatus())) { //当前月卡为使用中的月卡
            //有效时间
            Date validTime = timePackageOrder.getValidTime();
            //月卡总天数
            int num = timePackageOrder.getNum();
            reFee = countMomey(validTime, num, fee);
            remainderDay = TimeUtils.dayDiff(new Date(), timePackageOrder.getValidTime());
        } else if (TimePackageOrderActiveStatus.INACTIVATED.getCode().equals(timePackageOrder.getActiveStatus())) { //当前//未激活的月卡
            reFee = fee;
            remainderDay = timePackageOrder.getNum();
        }
        map.put("reFee",reFee);
        map.put("remainderDay",remainderDay);
        return map;
    }
    /**
     * 查询月卡有效期天数
     * @param orderNo
     * @return
     */
    @Override
    public Integer findTimePackageremainderDay(String orderNo) {

        TimePackageOrder timePackageOrder = getTimePackageOrder(orderNo);
        //月卡剩余有效天数
        int remainderDay = 0;
        if (TimePackageOrderActiveStatus.ACTIVATION.getCode().equals(timePackageOrder.getActiveStatus())) { //当前月卡为使用中的月卡
            remainderDay = TimeUtils.dayDiff(new Date(), timePackageOrder.getValidTime());
        } else if (TimePackageOrderActiveStatus.INACTIVATED.getCode().equals(timePackageOrder.getActiveStatus())) { //当前//未激活的月卡
            remainderDay = timePackageOrder.getNum();
        }else if(TimePackageOrderActiveStatus.FREEZE.getCode().equals(timePackageOrder.getActiveStatus())){//冻结过的卡
            remainderDay = TimeUtils.dayDiff(new Date(), timePackageOrder.getValidTime());
        }
        return remainderDay;
    }

    /**
     * 美团退租月卡
     *
     * @param orderNo
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean refundMeituan(String orderNo,BigDecimal refundValue,String desc) {
        TimePackageOrder timePackageOrder = selectById(orderNo);
        UserWalletChargeOrder userWalletChargeOrder = userWalletChargeOrderService.selectById(orderNo);
        if(Objects.isNull(timePackageOrder)){
            return false;
        }
        if(timePackageOrder.getActiveStatus().equals(TimePackageOrderActiveStatus.EXPIRED.getCode()) ||timePackageOrder.getActiveStatus().equals(TimePackageOrderActiveStatus.FREEZE.getCode())){
            logger.error("美团退租月卡={},美团单号={}，该月卡状态={}，不可退款",timePackageOrder.getOrderNo(),timePackageOrder.getMtTradeNo(),timePackageOrder.getActiveStatus());
            return false;
        }
        if(Objects.isNull(userWalletChargeOrder)){
            logger.error("美团退租月卡={},美团单号={}，钱包订单不存在",timePackageOrder.getOrderNo(),timePackageOrder.getMtTradeNo());
            return false;
        }
        userWalletChargeOrder.setStatus(OrderStatus.REFUNDED.getCode());
        userWalletChargeOrder.setRemake(desc);
        userWalletChargeOrder.setRefundTime(new Date());
        userWalletChargeOrder.updateById();

        timePackageOrder.setActiveStatus(TimePackageOrderActiveStatus.EXPIRED.getCode());
        timePackageOrder.setStatus(OrderStatus.REFUNDED.getCode());
        timePackageOrder.setRefundFee(refundValue);
        timePackageOrder.setRefundTime(new Date());
        timePackageOrder.setPreOrderNo(desc);
        boolean isOk= timePackageOrder.updateById();
        Integer userId = timePackageOrder.getUserId();
        String province = timePackageOrder.getProvince();
        String city = timePackageOrder.getCity();

        //退款之后，检测是否有激活的卡
        EntityWrapper<TimePackageOrder> timePackageOrderEntityWrapper = new EntityWrapper<>();
        timePackageOrderEntityWrapper.eq("status",OrderStatus.PAYED.getCode())
                .gt("valid_time", new Date())
                .eq("active_status", TimePackageOrderActiveStatus.ACTIVATION.getCode())
                .eq("user_id",userId)
                .eq("is_deleted",DeleteStatus.NOT_DELETED.getCode());
        AreaUtil.wrapLike(timePackageOrderEntityWrapper, province, city);
        TimePackageOrder activeCard=  selectOne(timePackageOrderEntityWrapper);
        if(Objects.isNull(activeCard)){
            //查询是否有冻结的月卡
            EntityWrapper<TimePackageOrder> entityWrapper = new EntityWrapper<>();
            entityWrapper.eq("status",OrderStatus.PAYED.getCode())
                    .gt("valid_time", new Date())
                    .eq("active_status", TimePackageOrderActiveStatus.FREEZE.getCode())
                    .eq("user_id",userId)
                    .eq("is_deleted",DeleteStatus.NOT_DELETED.getCode());
            AreaUtil.wrapLike(entityWrapper, province, city);
            activeCard = selectOne(entityWrapper);
            if(Objects.nonNull(activeCard)){
                return isOk;
            }
            //退款之后，检测无激活卡，无冻结月卡，检查是否有下一张未激活月卡，有则进行激活
            activationTimePackageOrder(timePackageOrder.getUserId(), timePackageOrder.getProvince(), timePackageOrder.getCity());
        }
        return isOk;
    }

    /**
     * 计算一张已使用月卡退款价格
     * @param validTime 月卡有效时间
     * @param num 月卡天数
     * @param fee 月卡费用
     * @return
     */
    @Override
    public BigDecimal countMomey(Date validTime, int num, BigDecimal fee) {
        //退款阀值1
        int flagDay = 10;
        ////退款阀值2
        int flagDay2 = 3;

        //退款单价（月卡使用小于等于3天）
        double unitPrice = SysConfigUtils.get(CommonSystemConfig.class).getUnitPrice();
        //退款单价（月卡使用大于3天）
        double unitPrice2 = SysConfigUtils.get(CommonSystemConfig.class).getUnitPrice2();

        int remainderDay = TimeUtils.dayDiff(new Date(), validTime);//月卡剩余有效天数
        int costDay = num - remainderDay;//月卡使用天数
        if (costDay <= 0) {
            costDay = 1;
        }
        //判断月租能否满足退款要求
        if(costDay >flagDay){
            LeaseException.throwSystemException(LeaseExceEnums.TIME_PACKAGE_TEN_DAY);
        }
        //退款金额
        BigDecimal reFee = fee;
        if(costDay > flagDay2){ //使用天数大于3天
            //1-3天内按10元/天收费 //4-10天按12元/天收费
            reFee =BigDecimal.valueOf(unitPrice*flagDay2).add(BigDecimal.valueOf((costDay-flagDay2) * unitPrice2));

        } else { //小于3天
            reFee = BigDecimal.valueOf(costDay * unitPrice);
        }
        reFee = fee.subtract(reFee);//需退回金额  月租金额 - 扣除金额
        if (reFee.doubleValue() <= 0) {
            LeaseException.throwSystemException(LeaseExceEnums.MONEY_ERR);
        }
        return reFee;
    }

    @Override
    public Page<TimePackageRetiredDto> retiredTimePackageOrder(Pageable<TimePackageRetiredQueryDto> pageable) {
        List<TimePackageRetiredDto> timePackageRetiredDtos = timePackageOrderDao.retiredTimePackageOrderPage(pageable, pageable.getQuery());
        for(TimePackageRetiredDto tprd : timePackageRetiredDtos){
            if(Objects.equals(tprd.getFee(),tprd.getRefundFee())){
                tprd.setRemainderDay(tprd.getNum());
                continue;
            }
            //兼容旧数据，如果没有退款时间，则设置剩余时间为0
            if(Objects.isNull(tprd.getRefundTime())){
                tprd.setRemainderDay(0);
                continue;
            }
            int remainderDay = TimeUtils.dayDiff(tprd.getRefundTime(), tprd.getValidTime());
            tprd.setRemainderDay(remainderDay);

        }
        return PageUtil.buildPageData(pageable,timePackageRetiredDtos,pageable.getTotal());
    }



    @Override
    public void sendThawTimePackage(String mobileNum,String userName,Date blockedValidTime) {
        String apiKey = SysConfigUtils.get(CommonSystemConfig.class).getMessageApiKey();
        SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String thawText = "尊敬的"+ userName +"用户：您的月卡冻结已于"+ sdf2.format(blockedValidTime) +"自动解冻，月卡将继续计时，感谢您对骑士换电的支持。";
        Map<String, String> params = new HashedMap();
        String msgPlatform = SysConfigUtils.get(CommonSystemConfig.class).getMessagePlatform();
        if (SmsPlatform.YUNPIAN.getCode().equals(msgPlatform)){
            thawText = "【骑士换电】" + thawText;
            SmsApi.sendSms(apiKey, thawText,mobileNum,params);
        }else if (SmsPlatform.HONELIAN.getCode().equals(msgPlatform)){
            SmsUtils.sendSms(apiKey, thawText,mobileNum,params);
        }else if (SmsPlatform.YUNXIN.getCode().equals(msgPlatform)){
            YunXinSmsUtils.sendSms(thawText, mobileNum, params);
        }else if (SmsPlatform.RUOFENG.getCode().equals(msgPlatform)){
            RuoFengSmsUtils.sendSms(thawText, mobileNum, params);
        }
    }

    /**
     * 创建新的月卡
     *
     * @param chargeOrderNo            月卡订单号
     * @param userId                   用户id
     * @param bindCabinetSno           绑定站点
     * @param fee                      费用
     * @param dayNums                  天数
     * @param unit                     单位
     * @param province                 省
     * @param city                     城市
     * @param payType                  支付类型
     * @param timePackageOrderFromType 支付来源，自费，企业代缴，优惠券，抵扣券
     * @param timePackageOrderFromName 支付来源名称，自费，企业代缴，优惠券, 抵扣券
     * @param isRefund
     * @param openCityType 开城活动
     * @param buyOneActiveId 买一送一活动ID
     * @param giveType 赠送类型 0 非赠送 1 赠送
     */
    @Override
    public TimePackageOrder createNewTimePackageCard(String chargeOrderNo, Integer userId, String bindCabinetSno,BigDecimal fee,Integer dayNums,String unit,
                                                     String province,String city,Integer payType,Integer timePackageOrderFromType,String timePackageOrderFromName,
                                                     boolean isRefund, Integer openCityType,Integer buyOneActiveId, Integer giveType){
        Date nowDate = new Date();
        TimePackageOrder timePackageOrder = new TimePackageOrder();
        timePackageOrder.setOrderNo(chargeOrderNo);
        timePackageOrder.setUserId(userId);
        timePackageOrder.setCabinetSno(bindCabinetSno);
        timePackageOrder.setFee(fee);
        timePackageOrder.setNum(dayNums);
        timePackageOrder.setUnit(unit);
        timePackageOrder.setCity(city);
        timePackageOrder.setProvince(province);
        timePackageOrder.setPayType(payType);
        timePackageOrder.setStatus(OrderStatus.PAYED.getCode());
        timePackageOrder.setFormType(timePackageOrderFromType);
        timePackageOrder.setFromName(timePackageOrderFromName);//设置form_name
        timePackageOrder.setPayTime(nowDate);
        timePackageOrder.setUtime(nowDate);
        timePackageOrder.setCtime(nowDate);
        timePackageOrder.setOpenCityType(openCityType);
        timePackageOrder.setIsrefund(isRefund);
        timePackageOrder.setBuyOneActiveId(buyOneActiveId);
        timePackageOrder.setGiveType(giveType);

         ////判断用户是否有使用中的月卡或者未激活月卡，如果存在使则新创建的月卡状态为未激活
        TimePackageOrder usingTimePackageOrder = getTimePackageOrder(userId, province,city);
        if (Objects.isNull(usingTimePackageOrder)) {
            timePackageOrder.setActiveStatus(TimePackageOrderActiveStatus.ACTIVATION.getCode());
            timePackageOrder.setActiveTime(nowDate);
            Calendar c = Calendar.getInstance();
            c.setTime(TimeUtils.addDate(nowDate,dayNums));
            c.set(Calendar.HOUR_OF_DAY, 0);
            c.set(Calendar.MINUTE, 0);
            c.set(Calendar.SECOND, 0);
            c.set(Calendar.MILLISECOND, 0);
            timePackageOrder.setValidTime(c.getTime());
        }else{
            timePackageOrder.setActiveStatus(TimePackageOrderActiveStatus.INACTIVATED.getCode());
        }

        //填充服务类型
        FeeStandard feeStandard = feeStandardService.getFeeStandard(city);
        if(Objects.nonNull(feeStandard)){
            timePackageOrder.setServiceType(feeStandard.getServiceType());
        }

        insert(timePackageOrder);
        //如果有使用抵扣卷 修改使用抵扣卷的使用状态

        return  timePackageOrder;
    }

    @Override
    public List<TimePackageOrder> getAllInActivatedTimePackageOrder() {
        EntityWrapper<TimePackageOrder> timePackageOrderEntityWrapper = new EntityWrapper<>();
        timePackageOrderEntityWrapper.eq("status",OrderStatus.PAYED.getCode())
                .eq("active_status",TimePackageOrderActiveStatus.INACTIVATED.getCode())
                .eq("is_deleted",DeleteStatus.NOT_DELETED.getCode())
                .groupBy("user_id")
                .groupBy("city")
                .orderBy("pay_time");
        return selectList(timePackageOrderEntityWrapper);
    }

    @Override
    public TimePackageOrder getUsingTimePackageOrderByArea(Integer userId, String province, String city) {
        EntityWrapper<TimePackageOrder> timePackageOrderEntityWrapper = new EntityWrapper<>();
        timePackageOrderEntityWrapper.eq("status",OrderStatus.PAYED.getCode())
                .gt("valid_time", new Date())
                .eq("active_status", TimePackageOrderActiveStatus.ACTIVATION.getCode())
                                    .eq("user_id",userId)
                                    .eq("is_deleted",DeleteStatus.NOT_DELETED.getCode());
                                    AreaUtil.wrapLike(timePackageOrderEntityWrapper, province, city);
        TimePackageOrder timePackageOrder=  selectOne(timePackageOrderEntityWrapper);

        if(Objects.isNull(timePackageOrder)){
            EntityWrapper<TimePackageOrder> entityWrapper = new EntityWrapper<>();
            entityWrapper.eq("status",OrderStatus.PAYED.getCode())
                    .gt("valid_time", new Date())
                    .eq("active_status", TimePackageOrderActiveStatus.FREEZE.getCode())
                    .eq("user_id",userId)
                    .eq("is_deleted",DeleteStatus.NOT_DELETED.getCode());
            AreaUtil.wrapLike(entityWrapper, province, city);
           timePackageOrder = selectOne(entityWrapper);
           if(Objects.nonNull(timePackageOrder)){
               LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_PLEASE_THAW);
           }
        }

        return timePackageOrder;
    }

    @Override
    public TimePackageOrder getInActivatedOrderByArea(Integer userId, String province, String city) {
        Wrapper<TimePackageOrder> inactivatedPackageCardWrapper = new EntityWrapper<TimePackageOrder>()
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                .eq("user_id", userId)
                .eq("status", OrderStatus.PAYED.getCode())
                .eq("active_status",TimePackageOrderActiveStatus.INACTIVATED.getCode())
                .orderBy("pay_time")
                .last("limit 1");
        AreaUtil.wrapLike(inactivatedPackageCardWrapper, province, city);
        TimePackageOrder inactivatedPackageCard = selectOne(inactivatedPackageCardWrapper);

        return inactivatedPackageCard;
    }

    @Override
    public List<TimePackageOrderList> getTimePackageOrderList(String city) {
        //取用户
        User currentUser = userService.getCurrentUser();
        //有效月卡
        List<TimePackageOrderList> timePackageOrderList = timePackageOrderDao.getValidTimePackageOrderList(currentUser.getId(), city);
        //无效月卡
        List<TimePackageOrderList> timePackageOrderInvalid = timePackageOrderDao.getInvalidTimePackageOrderList(currentUser.getId(), city);
        timePackageOrderList.addAll(timePackageOrderInvalid);

        //2019-10-30 14:07:12新需求，广州区域个人缴费租金一经缴费不予退款，企业用户保持原有不变。
        String DisenableCity = SysConfigUtils.get(CommonSystemConfig.class).getDisenableRefundStatusCity();
        String DisRefundCitys[] = null;
        if (DisenableCity.endsWith(",")) {//判断最后一位是不是逗号
            DisRefundCitys = DisenableCity.substring(0, DisenableCity.length() - 1).split(",");
        } else {
            DisRefundCitys = DisenableCity.split(",");
        }
        boolean isDisRefund = AreaUtil.cityLoop(DisRefundCitys, city);//匹配成功则返回true，匹配失败，则返回false
        logger.warn("当前{}地区允许退款情况：{}", city, isDisRefund ? "禁止" : "允许");

        for (TimePackageOrderList packageOrder : timePackageOrderList){
            // 拼月卡标题
            packageOrder.setTitle(packageOrder.getTitle() + "换电服务");

            //使用时间大于10天
            int costDay = 0;
            if(Objects.nonNull(packageOrder.getValidTime())){
                int remainderDay = TimeUtils.dayDiff(new Date(), packageOrder.getValidTime());//月卡剩余有效天数
                costDay = packageOrder.getNum() - remainderDay;//月卡使用天数
            }

            // 冻结过的月卡
            Integer activeStatus = packageOrder.getActiveStatus();
            TimePackageBlocked timePackageBlocked = timePackageBlockedService.selectOne(new EntityWrapper<TimePackageBlocked>()
                    .eq("order_no", packageOrder.getOrderNo()).last("limit 1"));
            if(Objects.isNull(timePackageBlocked) && costDay <= 10 && TimePackOrderFromType.SELFPAY.getType() == packageOrder.getFormType() &&
                    (TimePackageOrderActiveStatus.INACTIVATED.getCode() == activeStatus || TimePackageOrderActiveStatus.ACTIVATION.getCode() == activeStatus) ){ //如果未冻结过、使用天数小于10、非自费、激活或者未激活，标识退款状态true
                packageOrder.setRefundStatus(true);
            } else {
                packageOrder.setRefundStatus(false);
            }

            boolean companyDisRefund = checkCompanyDisRefund(currentUser.getId());
            if (isDisRefund && companyDisRefund) {//配置项地区，禁用退款
                packageOrder.setRefundStatus(false);
            } else if (packageOrder.isIsrefund()==false) {
                //月卡不可退款的则不显示退款
                packageOrder.setRefundStatus(false);
            }

            //失效月卡细分，如果是 已退款 7  已使用  3  （丢失电池）已清零 9
            Integer status = packageOrder.getStatus();
            if(TimePackageOrderActiveStatus.EXPIRED.getCode() == activeStatus){   //失效
                if(OrderStatus.REFUNDED.getCode() == status){  //已退款
                    activeStatus = OrderStatus.REFUNDED.getCode();
                }
                if(OrderStatus.PAYED.getCode() == status){  //已使用
                    activeStatus = 3;
                }
                if(OrderStatus.LOSE.getCode() == status){  //丢失电池 ，已清零 9
                    activeStatus = OrderStatus.LOSE.getCode();
                }
                packageOrder.setActiveStatus(activeStatus);
            }

        }
        return timePackageOrderList;
    }

    @Override
    public TimePackageOrder getFreezeTimePackageOrderByArea(Integer userId, String province, String city) {
        EntityWrapper<TimePackageOrder> timePackageOrderEntityWrapper = new EntityWrapper<>();
        timePackageOrderEntityWrapper.eq("status", OrderStatus.PAYED.getCode())
//                .gt("valid_time", new Date())
                .eq("active_status", TimePackageOrderActiveStatus.FREEZE.getCode())
                .eq("user_id", userId)
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());
        AreaUtil.wrapLike(timePackageOrderEntityWrapper, province, city);
        TimePackageOrder timePackageOrder = selectOne(timePackageOrderEntityWrapper);

        return timePackageOrder;
    }

    @Override
    public Boolean activationTimePackageOrder(Integer userId, String province, String city) {
        //查询未激活月卡
        TimePackageOrder inActivatedOrderByArea = getInActivatedOrderByArea(userId, province, city);
        if (Objects.nonNull(inActivatedOrderByArea)) {
            inActivatedOrderByArea.setActiveStatus(TimePackageOrderActiveStatus.ACTIVATION.getCode());

            inActivatedOrderByArea.setActiveTime(new Date());
            Calendar c = Calendar.getInstance();
            c.setTime(TimeUtils.addDate(new Date(), inActivatedOrderByArea.getNum()));
            c.set(Calendar.HOUR_OF_DAY, 0);
            c.set(Calendar.MINUTE, 0);
            c.set(Calendar.SECOND, 0);
            c.set(Calendar.MILLISECOND, 0);
            inActivatedOrderByArea.setValidTime(c.getTime());
            return updateById(inActivatedOrderByArea);
        }
        return false;
    }

    @Override
    public List<TimePackageOrder> getTimePackageOrderAll(Integer userId) {
        EntityWrapper<TimePackageOrder> wrapper = new EntityWrapper<>();
        wrapper.eq("user_id",userId);
        List<Integer> list = new ArrayList<>();
        list.add(TimePackOrderFromType.SELFPAY.getType());
        list.add(TimePackOrderFromType.COMPANYPAY.getType());
        wrapper.in("form_type",list);
        List<TimePackageOrder> timePackageOrders = selectList(wrapper);
        return timePackageOrders;
    }

    @Override
    public TimePackageOrder getNewTimePackageOrder(Integer userId) {
        EntityWrapper<TimePackageOrder> wrapper = new EntityWrapper<>();

        wrapper.eq("user_id",userId);
        wrapper.orderBy("pay_time",false);
        wrapper.last("limit 1");
        return selectOne(wrapper);
    }

    @Override
    public List<Integer> getUserIdByCity(String city,String province){
        return timePackageOrderDao.getUserIdByCity(city,province);
    }

    /**
     * 去用户冻结、激活月卡
     * @return
     */
    @Override
    public TimePackageOrder getTimePackageOrder(Integer userId, String province, String city){
        EntityWrapper<TimePackageOrder> wrapper = new EntityWrapper<>();
        wrapper.eq("user_id",userId).in("active_status",new Integer[]{TimePackageOrderActiveStatus.ACTIVATION.getCode(),TimePackageOrderActiveStatus.FREEZE.getCode()});
        AreaUtil.wrapLike(wrapper, province, city);
        wrapper.last("limit 1");
        return selectOne(wrapper);
    }

    /**
     * 月卡是否可退校验
     * @param userId
     * @return
     */
    public boolean checkCompanyDisRefund(Integer userId) {
        // 判断是否是企业用户，企业用户配置可退
        Boolean companyDisRefund = true;
        CompanyUser companyUser = companyUserService.selectOne(new EntityWrapper<CompanyUser>()
                .eq("user_id", userId)
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
        if(Objects.nonNull(companyUser)){
            Company company = companyService.selectById(companyUser.getCompanyId());
            if(Objects.nonNull(company)){
                Integer refundType = company.getRefundType();
                if(refundType == 1){
                    companyDisRefund = false;
                }
            }
        }

        return companyDisRefund;
    }
}
