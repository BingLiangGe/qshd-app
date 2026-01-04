package com.gizwits.lease.util;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.lease.company.entity.Company;
import com.gizwits.lease.company.entity.CompanyWallet;
import com.gizwits.lease.company.service.CompanyService;
import com.gizwits.lease.company.service.CompanyWalletService;
import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.constant.TimePackOrderFromType;
import com.gizwits.lease.constant.WalletEnum;
import com.gizwits.lease.coupon.entity.CouponData;
import com.gizwits.lease.coupon.service.CouponDataService;
import com.gizwits.lease.enums.CapitalFlowType;
import com.gizwits.lease.enums.CouponDataUsed;
import com.gizwits.lease.enums.CouponType;
import com.gizwits.lease.enums.TimePackageOrderActiveStatus;
import com.gizwits.lease.fee.entity.FeeStandard;
import com.gizwits.lease.fee.entity.FeeStandardPromotion;
import com.gizwits.lease.fee.service.FeeStandardPromotionService;
import com.gizwits.lease.fee.service.FeeStandardService;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.station.entity.StationUser;
import com.gizwits.lease.station.service.StationUserService;
import com.gizwits.lease.user.entity.CapitalFlow;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.service.CapitalFlowService;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.utils.NumberUtil;
import com.gizwits.lease.wallet.entity.UserWallet;
import com.gizwits.lease.wallet.service.UserWalletService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.List;
import java.util.Objects;


@Component
public class DateForFeeUtil {
    private static Logger logger = LoggerFactory.getLogger(DateForFeeUtil.class);

    private static FeeStandardService feeStandardService;

    private static FeeStandardPromotionService feeStandardPromotionService;

    private static TimePackageOrderService timePackageOrderService;

    private static UserWalletService userWalletService;

    private static CouponDataService couponDataService;

    private static UserService userService;

    private static CapitalFlowService capitalFlowService;

    private static CompanyService companyService;

    private static StationUserService stationUserService;

    private static CompanyWalletService companyWalletService;

    @Autowired(required = true)
    public void setFeeStandardService(FeeStandardService feeStandardService) {
        DateForFeeUtil.feeStandardService = feeStandardService;
    }

    @Autowired(required = true)
    public void setFeeStandardPromotionService(FeeStandardPromotionService feeStandardPromotionService) {
        DateForFeeUtil.feeStandardPromotionService = feeStandardPromotionService;
    }

    @Autowired(required = true)
    public void setTimePackageOrderService(TimePackageOrderService timePackageOrderService) {
        DateForFeeUtil.timePackageOrderService = timePackageOrderService;
    }

    @Autowired(required = true)
    public void setUserWalletService(UserWalletService userWalletService) {
        DateForFeeUtil.userWalletService = userWalletService;
    }

    @Autowired(required = true)
    public void setCouponDataService(CouponDataService couponDataService) {
        DateForFeeUtil.couponDataService = couponDataService;
    }

    @Autowired
    public void setUserService(UserService userService) {
        DateForFeeUtil.userService = userService;
    }

    @Autowired(required = true)
    public void setCapitalFlowService(CapitalFlowService capitalFlowService) {
        DateForFeeUtil.capitalFlowService = capitalFlowService;
    }

    @Autowired(required = true)
    public void setCompanyService(CompanyService companyService) {
        DateForFeeUtil.companyService = companyService;
    }

    @Autowired(required = true)
    public void setStationUserService(StationUserService stationUserService) {
        DateForFeeUtil.stationUserService = stationUserService;
    }

    @Autowired(required = true)
    public void setCompanyWalletService(CompanyWalletService companyWalletService) {
        DateForFeeUtil.companyWalletService = companyWalletService;
    }

    /**
     * 根据交租类型与所在城市 获取每天扣租金额
     * @param city
     * @return
     */
    public static BigDecimal dateFee(String city){
        //的到所在城市的月租租金
        FeeStandard feeStandard = feeStandardService.selectOne(new EntityWrapper<FeeStandard>().eq("city",city));
        Integer feeStandardId = feeStandard.getId();
        FeeStandardPromotion feeStandardPromotion = feeStandardPromotionService
                .selectOne(new EntityWrapper<FeeStandardPromotion>().eq("fee_standard_id",feeStandardId));
        // 如果未开放地区 默认配置
        if(Objects.isNull(feeStandardPromotion)){
            return new BigDecimal(12);
        }
        BigDecimal fee = feeStandardPromotion.getFee();
        Integer num = feeStandardPromotion.getNum();
        //每天金额
        BigDecimal dayFee = fee.divide(new BigDecimal(num), 1000, RoundingMode.HALF_UP);
        return dayFee;
    }


//    public BigDecimal refundFee(Integer type,Integer useDay){
//        if(type == 1){
//
//            if(useDay > 0 && useDay <= 3){
//
//            }else if(useDay <= 31 && useDay > 3 ){
//
//            }
//        }else if(type == 2){
//            if(useDay > 0 && useDay <= 3){
//
//            }else if(useDay <= 31 && useDay > 3 ){
//
//            }
//        }
//        return null;
//    }

    /**
     * 生成用户总流水
     */
    public void odUser(){
        List<TimePackageOrder> list = timePackageOrderService.selectList(new EntityWrapper<TimePackageOrder>()
                .eq("status", OrderStatus.PAYED.getCode())
                .eq("active_status", TimePackageOrderActiveStatus.ACTIVATION.getCode())
                .ne("form_type", TimePackOrderFromType.COUPON.getType()));
        forUserList(list);

    }


    public static CapitalFlow forUserList(List<TimePackageOrder> list){
        CapitalFlow capitalFlow = null;
        for(TimePackageOrder timePackageOrder : list){
            BigDecimal fee = new BigDecimal(0);
            BigDecimal countFee = new BigDecimal(0);
            //企业代缴
            if(!timePackageOrder.getFormType().equals(TimePackOrderFromType.COMPANYPAY.getType())){
                //到期时间
//              Date validTime = timePackageOrder.getValidTime();
                //激活时间
                Date activeTime = timePackageOrder.getActiveTime();
                //当前时间
                Date nowDate = new Date();

                int days = DateUtil.differentDays(activeTime,nowDate)+1;
                if(days > 31){
                    continue;
                }
                //去除冻结添加时间
                if(timePackageOrder.getIncreaseDay() != null && timePackageOrder.getIncreaseDay() > 0){
                    days = days - timePackageOrder.getIncreaseDay().intValue();
                }
                int num = 31 - days;
                fee = dateFee(timePackageOrder.getCity());
                //剩余余额
                countFee = fee.multiply(new BigDecimal(num)).setScale( 20, BigDecimal.ROUND_UP);

            }

            //加上押金余额
            UserWallet userWallet = userWalletService.selectOne(new EntityWrapper<UserWallet>()
                    .eq("user_id",timePackageOrder.getUserId())
                    .eq("wallet_type", WalletEnum.DEPOSIT.getCode())
                    .gt("money",0));
            //判断押金是否企业代缴
            if(Objects.nonNull(userWallet) && userWallet.getCompanyId() == null){
                if(Objects.nonNull(userWallet)){
                    countFee.add(new BigDecimal(userWallet.getMoney()));
                }
            }

            //获取已领取优惠卷
            List<CouponData> couponDatas = couponDataService.selectList(new EntityWrapper<CouponData>()
                    .eq("user_id",timePackageOrder.getUserId())
                    .eq("used",CouponDataUsed.NORMAL.getUsed())
                    .eq("is_delete",false));
            BigDecimal discount = new BigDecimal(0);
            //统计优惠卷金额
            for(CouponData couponData : couponDatas){
                if(couponData.getType().equals(CouponType.RETURN_POINT.getCode())){
                    discount.add(new BigDecimal(couponData.getFree()));
                }else if(couponData.getType().equals(CouponType.IMMEDIATE.getCode())){
                    discount.add(fee.multiply(new BigDecimal(couponData.getNum())));
                }else if(couponData.getType().equals(CouponType.ACTIVITY.getCode())){
                    discount.add(new BigDecimal(couponData.getFree()));
                }
            }

            //得到用户昵称
            User user = userService.selectById(timePackageOrder.getUserId());
            capitalFlow = new CapitalFlow();
            //保存记录
            if(Objects.nonNull(user)){
                capitalFlow.setCtime(new Date());
                capitalFlow.setUserId(timePackageOrder.getUserId());
                capitalFlow.setName(user.getNickname());
                capitalFlow.setType(CapitalFlowType.OLD_USER_BALANCE_STATISTICS.getCode());
                capitalFlow.setOldUsers(true);
                capitalFlow.setAccountBalance(countFee);
                capitalFlow.setPreferentialBalance(discount);
                capitalFlow.setStatus(1);

                capitalFlowService.insert(capitalFlow);
            }
        }
        return capitalFlow;
    }

    public static CapitalFlow odUser(Integer userId){
        List<TimePackageOrder> list = timePackageOrderService.selectList(new EntityWrapper<TimePackageOrder>()
                .eq("status", OrderStatus.PAYED.getCode())
                .eq("active_status", TimePackageOrderActiveStatus.ACTIVATION.getCode())
                .ne("form_type", TimePackOrderFromType.COUPON.getType())
                .eq("user_id",userId));
        return forUserList(list);
    }

    /**
     * 生成企业用户总流水
     */
    public void odCompany(){
        //获得所有企业的余额
//        List<Company> list = companyService.selectList(new EntityWrapper<Company>());
        List<CompanyWallet> companyWallets = companyWalletService.selectList(new EntityWrapper<CompanyWallet>().eq("wallet_type",1));
        forCompanyList(companyWallets);
    }

    public static CapitalFlow forCompanyList(List<CompanyWallet> list){
        CapitalFlow capitalFlow = null;
        for(CompanyWallet companyWallet : list){
            //得到企业余额
            BigDecimal depositMininum = new BigDecimal(companyWallet.getMoney());
            //保存记录
            capitalFlow = new CapitalFlow();
            capitalFlow.setType(CapitalFlowType.OLD_ENTERPRISE_BALANCE.getCode());
            capitalFlow.setCtime(new Date());
            capitalFlow.setName(companyWallet.getUsername());
            capitalFlow.setOldUsers(true);
            capitalFlow.setEnterpriseId(companyWallet.getCompanyId());
            capitalFlow.setAccountBalance(depositMininum);
            capitalFlow.setStatus(1);

            capitalFlowService.insert(capitalFlow);
        }
        return capitalFlow;
    }

    public static CapitalFlow odCompany(Integer userId){
        //获得所有企业
        List<CompanyWallet> companyWallets = companyWalletService.selectList(new EntityWrapper<CompanyWallet>()
                .eq("wallet_type",1).eq("company_id",userId));
        return forCompanyList(companyWallets);
    }

    /**
     * 生成站长流水总记录
     */
    public void odStation(){
        List<StationUser> list = stationUserService.selectList(new EntityWrapper<StationUser>());
        forStationList(list);
    }

    public static CapitalFlow forStationList(List<StationUser> list){
        CapitalFlow capitalFlow = null;
        for(StationUser stationUser : list){
            //得到站长用户活动未提取金额
            BigDecimal rebate = stationUser.getRebate();

            //保存记录
            capitalFlow = new CapitalFlow();
            capitalFlow.setType(CapitalFlowType.OLD_STATION_USER.getCode());
            capitalFlow.setCtime(new Date());
            capitalFlow.setName(stationUser.getName());
            capitalFlow.setOldUsers(true);
            capitalFlow.setStationUserId(stationUser.getId());
            capitalFlow.setAccountBalance(rebate);
            capitalFlow.setStatus(1);
            capitalFlowService.insert(capitalFlow);
        }
        return capitalFlow;
    }

    public static CapitalFlow odStation(Integer userId){
        List<StationUser> list = stationUserService.selectList(new EntityWrapper<StationUser>().eq("id",userId));
        return forStationList(list);
    }

    /**
     * 生成流水通用方法
     * @param flowType 流水类型 1优惠卷 2余额 3通用
     * @param opType 余额操作类型 1 充值 2 扣费
     * @param preType 优惠操作类型 1充值 2 扣费
     * @param userType 用户类型 1 个人 2企业 3站长
     * @param preFee 优惠金额
     * @param balFee 账户金额
     * @param type 保存类型
     * @param status 是否成功 1是 2否
     * @param isTrue 预留企业代缴押金不同查询条件  现在默认都是true  因为当前企业代缴押金不扣除企业押金 只是做了记录
     */
    public static void createFlow(Integer flowType,Integer opType,Integer preType,Integer userType,BigDecimal preFee,
                                  BigDecimal balFee,Integer userId,Integer type,boolean isTrue,Integer status){
        createFlowExtract(flowType, opType, preType, userType, preFee, balFee, userId, type, isTrue, status, null);

    }


    /**
     * 生成流水通用方法
     * @param flowType 流水类型 1优惠卷 2余额 3通用
     * @param opType 余额操作类型 1 充值 2 扣费
     * @param preType 优惠操作类型 1充值 2 扣费
     * @param userType 用户类型 1 个人 2企业 3站长
     * @param preFee 优惠金额
     * @param balFee 账户金额
     * @param type 保存类型
     * @param status 是否成功 1是 2否
     * @param isTrue 预留企业代缴押金不同查询条件  现在默认都是true  因为当前企业代缴押金不扣除企业押金 只是做了记录
     * @param city 地区
     */
    public static CapitalFlow createFlow(Integer flowType,Integer opType,Integer preType,Integer userType,BigDecimal preFee,
                                  BigDecimal balFee,Integer userId,Integer type,boolean isTrue,Integer status, String city){

        CapitalFlow capitalFlow = createFlowExtract(flowType, opType, preType, userType, preFee, balFee, userId, type, isTrue, status, city);
        return capitalFlow;
    }


    public static CapitalFlow createFlowExtract(Integer flowType,Integer opType,Integer preType,Integer userType,BigDecimal preFee,
                                  BigDecimal balFee,Integer userId,Integer type,boolean isTrue,Integer status, String city){
        logger.info("用户：{}，插入资金流水开始",userId);
        CapitalFlow capitalFlow = null;

        //的到对应最后一条数据  取对应余额与优惠余额
        if(userType.equals(1)){
            capitalFlow = capitalFlowService.selectOne(new EntityWrapper<CapitalFlow>().eq("user_id",userId)
                    .orderBy("id",false).last("limit 1"));
            if(Objects.isNull(capitalFlow)){
                capitalFlow = odUser(userId);
            }
        }else if(userType.equals(2)){
            if(isTrue){
                capitalFlow = capitalFlowService.selectOne(new EntityWrapper<CapitalFlow>()
                        .eq("enterprise_id",userId)
//                        .eq("type",CapitalFlowType.OLD_ENTERPRISE_BALANCE.getCode())
                        .orderBy("id",false).last("limit 1"));
            }else{
                capitalFlow = capitalFlowService.selectOne(new EntityWrapper<CapitalFlow>()
                        .eq("enterprise_id",userId)
                        .eq("type",CapitalFlowType.OLD_COMPANY.getCode())
                        .orderBy("ctime",false).last("limit 1"));
            }
            if(Objects.isNull(capitalFlow)){
                capitalFlow = odCompany(userId);
            }

        }else if(userType.equals(3)){
            capitalFlow = capitalFlowService.selectOne(new EntityWrapper<CapitalFlow>().eq("station_user_id",userId)
                    .orderBy("ctime",false).last("limit 1"));
            if(Objects.isNull(capitalFlow)){
                capitalFlow = odStation(userId);
            }
        }
        //如果catitaFlow为空抛出异常

        //账户余额
        BigDecimal accountBalance = Objects.isNull(capitalFlow)? new BigDecimal(0d):capitalFlow.getAccountBalance();
        //优惠余额
        BigDecimal preferentialBalance = Objects.isNull(capitalFlow)? new BigDecimal(0d):capitalFlow.getPreferentialBalance();

        if(flowType.equals(1)){
            if(preType.equals(1)){
                preferentialBalance = preferentialBalance.add(preFee);
            }else{
                preferentialBalance = preferentialBalance.subtract(preFee);
            }
        }else if(flowType.equals(2)){
            if(opType.equals(1)){
                logger.info("用户：{}，账户余额添加{},原本余额为{}",userId,balFee,accountBalance);
                accountBalance = accountBalance.add(balFee);
            }else {
                logger.info("用户：{}，账户余额减去{},原本余额为{}",userId,balFee,accountBalance);
                accountBalance = accountBalance.subtract(balFee);
            }
        }else if(flowType.equals(3)){
            if(preType.equals(1)){
                preferentialBalance = preferentialBalance.add(preFee);
            }else{
                preferentialBalance = preferentialBalance.subtract(preFee);
            }
            if(opType.equals(1)){
                accountBalance = accountBalance.add(balFee);
            }else {
                accountBalance = accountBalance.subtract(balFee);
            }
        }

        //添加流水
        CapitalFlow flow = new CapitalFlow();
        if(Objects.nonNull(capitalFlow)){BeanUtils.copyProperties(capitalFlow,flow);}
        if(userType.equals(1)){
            if(Objects.isNull(flow.getName())){
                flow.setName(userService.selectById(userId).getNickname());
            }
            flow.setUserId(userId);
        }

        flow.setCtime(new Date());
        flow.setPreferentialBalance(preferentialBalance);
        flow.setAccountBalance(accountBalance);
        flow.setType(type);
        if(opType.equals(1)){
            flow.setCurrentAmount(balFee);
        }else{
            flow.setCurrentAmount(balFee.negate());
        }
        if(preType.equals(1)){
            flow.setMobilePeferences(preFee);
        }else {
            flow.setMobilePeferences(preFee.negate());
        }
        flow.setOldUsers(false);
        flow.setId(null);
        flow.setStatus(status);
        flow.setCity(city);
        capitalFlowService.insert(flow);
        logger.info("用户：{}，插入资金流水结束",userId);
        return flow;

    }

}
