package com.gizwits.lease.company.service.impl;


import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.exceptions.SystemException;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.lease.app.utils.LeaseUtil;
import com.gizwits.lease.company.dao.CompanyUserDao;
import com.gizwits.lease.company.dto.*;
import com.gizwits.lease.company.entity.Company;
import com.gizwits.lease.company.entity.CompanyUser;
import com.gizwits.lease.company.entity.CompanyWallet;
import com.gizwits.lease.company.entity.CompanyWalletChargeOrder;
import com.gizwits.lease.company.service.*;
import com.gizwits.lease.constant.*;
import com.gizwits.lease.enums.CapitalFlowType;
import com.gizwits.lease.enums.TimePackageOrderActiveStatus;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.fee.dto.FeeStandardDto;
import com.gizwits.lease.fee.dto.FeeStandardPromotionDto;
import com.gizwits.lease.fee.entity.FeeStandard;
import com.gizwits.lease.fee.service.FeeStandardService;
import com.gizwits.lease.flow.service.AgentBillDetailService;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.util.BoliweiUtil;
import com.gizwits.lease.util.DateForFeeUtil;
import com.gizwits.lease.util.HttpUtils;
import com.gizwits.lease.util.UrlConfig;
import com.gizwits.lease.utils.ObjectUtils;
import com.gizwits.lease.utils.TimeUtils;
import com.gizwits.lease.wallet.entity.UserWallet;
import com.gizwits.lease.wallet.entity.UserWalletChargeOrder;
import com.gizwits.lease.wallet.service.UserWalletService;
import org.apache.commons.lang.StringUtils;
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
 * 内测用户 服务实现类
 * </p>
 *
 * @author fuzball
 * @since 2018-09-03
 */

@Service
public class CompanyUserServiceImpl extends ServiceImpl<CompanyUserDao, CompanyUser> implements CompanyUserService {
    protected Logger logger = LoggerFactory.getLogger("COMPANY_USER_LOGGER");
    @Autowired
    private CompanyUserDao companyUserDao;
    @Autowired
    private CompanyService companyService;
    @Autowired
    private UserService userService;
    @Autowired
    private CompanyWalletService walletService;
    @Autowired
    private UserWalletService userWalletService;
    @Autowired
    private FeeStandardService feeStandardService;
    @Autowired
    private CompanyWalletUseRecordService companyWalletUseRecordService;
    @Autowired
    private CompanyWalletChargeOrderService chargeOrderService;
    @Autowired
    private OrderBaseService orderBaseService;
    @Autowired
    private SysUserService sysUserService;
    @Autowired
    private TimePackageOrderService timePackageOrderService;
    @Autowired
    private AgentBillDetailService agentBillDetailService;
    @Autowired
    private UrlConfig urlConfig;
    @Autowired
    private CompanyWalletChargeOrderService companyWalletChargeOrderService;

    /**
     * 获取企业免押用户信息
     *
     * @param userId
     * @return
     */
    @Override
    public CompanyUser getCompanyUser(Integer userId) {
        if (userId < 1) {
            return null;
        }

        CompanyUser companyUser = companyUserDao.getCompanyUserByID(userId);
        if (companyUser != null) return companyUser;
        return null;
    }

    /**
     * 获取企业免押用户信息
     *
     * @param nickname
     * @return
     */
    @Override
    public CompanyUser getCompanyUser(String nickname) {
        if (nickname == null) return null;
        for (CompanyUser companyUser : selectList(null)) {
            if (nickname.matches(companyUser.getNickname())) return companyUser;
        }
        return null;
    }

    /**
     * 获取企业用户总数
     *
     * @param companyID
     * @return
     */
    @Override
    public Integer getCompanyUserCont(Integer companyID) {

        return companyUserDao.getCompanyUserNum(companyID);
    }

    /**
     * 获取企业用户总数
     *
     * @param companyID
     * @return
     */
    @Override
    public Integer getCompanyUserDepositCont(Integer companyID) {

        return companyUserDao.getCompanyUserDepositNum(companyID);
    }

    public Page<CompanyUserDao> listPage(Page<CompanyUserDao> page) {
        return null;
    }

    /**
     * 添加企业员工
     *
     * @param addDto 企业ID
     * @return
     */
    @Override
    public boolean addCompanyUser(CompanyUserAddDto addDto) {
        if (ObjectUtils.isNullOrEmpty(addDto.getCompanyId())) {
            LeaseException.throwSystemException(LeaseExceEnums.COMPANY_NOT_EXIST);
        }

        if (!ObjectUtils.isNullOrEmpty(addDto.getUserId())) {//通过userID添加企业员工
            logger.info("开始添加员工：{}，userID:{}", addDto.getCompanyId(), addDto.getUserId());
            return this.addCompanyUser(addDto.getCompanyId(), addDto.getUserId(), addDto.getRemark());
        } else if (!ObjectUtils.isNullOrEmpty(addDto.getUserMobile())) {//通过 mobile 添加企业员工
            logger.info("开始添加员工：{}，mobile:{}", addDto.getCompanyId(), addDto.getUserMobile());
            return this.addCompanyUser(addDto.getCompanyId(), addDto.getUserMobile(), addDto.getRemark());
        }
        LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        return false;
    }
    /**
     * 添加企业员工
     *
     * @param companyId 企业ID
     * @param userId    用户ID
     * @param remark    备注
     * @return
     */
    @Override
    public boolean addCompanyUser(Integer companyId, Integer userId ,String remark) {
        logger.info("开始添加员工：{}，userID:{}", companyId, userId);
        Company company = companyService.selectById(companyId);
        if (company == null) {
            LeaseException.throwSystemException(LeaseExceEnums.COMPANY_NOT_EXIST);
        }
        User user = userService.selectById(userId + "");
        if (user == null) {//用户不存在
            LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
        }
        //添加员工的时候，补充未插入的城市押金数据
        UserWallet userWallet = userWalletService.selectUserWallet(user.getId(), WalletEnum.DEPOSIT.getCode(), company.getProvince(), company.getCity());

        //查询用户重复添加到企业员工
        CompanyUser companyUser = selectCompanyUser(user.getId());
        if (companyUser == null) {
            user.setCompanyId(company.getId());
            user.setCompanyName(company.getCompanyName());
            user.updateById();
            companyUser = new CompanyUser();
            Calendar c = Calendar.getInstance();
            c.set(Calendar.HOUR_OF_DAY, 0);
            c.set(Calendar.MINUTE, 0);
            c.set(Calendar.SECOND, 0);
            c.set(Calendar.MILLISECOND, 0);
            //TODO 设置单位计算使用有效期
            c.add(Calendar.DATE, 0);
            //c.add(Calendar.MONTH, 0);
            BigDecimal fee = BigDecimal.valueOf(0d);
            companyUser.setCompanyId(company.getId());
            companyUser.setCompanyName(company.getCompanyName());
            companyUser.setFee(fee);
            companyUser.setUserId(user.getId());
            companyUser.setNickname(user.getNickname());
            companyUser.setJoinTime(new Date());
            companyUser.setTimePackageValidTime(c.getTime());
            companyUser.setCtime(new Date());
            companyUser.setRemark(remark);
            companyUser.setCity(company.getCity());
            companyUser.setProvince(company.getProvince());
            companyUser.insert();
            logger.info("添加员工成功：{}", JSONObject.toJSONString(companyUser));
            return true;
        }
        LeaseException.throwSystemException(LeaseExceEnums.COMPANYUSER_AGAIN_ADD);
        return false;
    }

    /**
     * 添加企业员工
     *
     * @param companyId 企业ID
     * @param mobile    用户手机号
     * @return
     */
    @Override
    public boolean addCompanyUser(Integer companyId, String mobile,String remark) {

        logger.info("开始添加员工：{}，mobile:{}", companyId, mobile);
        Company company = companyService.selectCompany(companyId);
        if (company == null) {//企业不存在
            LeaseException.throwSystemException(LeaseExceEnums.COMPANY_NOT_EXIST);
        }
        User user = userService.findUserByMobile(mobile);
        if (user == null) {//用户不存在
            LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
        }
        //添加员工的时候，补充未插入的城市押金数据
        UserWallet userWallet = userWalletService.selectUserWallet(user.getId(), WalletEnum.DEPOSIT.getCode(), company.getProvince(), company.getCity());

        //查询用户重复添加到企业员工
        CompanyUser companyUser = selectCompanyUser(user.getId());
        if (companyUser == null) {
            user.setCompanyId(company.getId());
            user.setCompanyName(company.getCompanyName());
            user.updateById();
            companyUser = new CompanyUser();
            Calendar c = Calendar.getInstance();
            c.set(Calendar.HOUR_OF_DAY, 0);
            c.set(Calendar.MINUTE, 0);
            c.set(Calendar.SECOND, 0);
            c.set(Calendar.MILLISECOND, 0);
            //TODO 设置单位计算使用有效期
            c.add(Calendar.DATE, 0);
            //c.add(Calendar.MONTH, 0);
            BigDecimal fee = BigDecimal.valueOf(0d);
            companyUser.setCompanyId(company.getId());
            companyUser.setCompanyName(company.getCompanyName());
            companyUser.setFee(fee);
            companyUser.setUserId(user.getId());
            companyUser.setNickname(user.getNickname());
            companyUser.setJoinTime(new Date());
            companyUser.setTimePackageValidTime(c.getTime());
            companyUser.setCtime(new Date());
            companyUser.setRemark(remark);
            companyUser.setCity(company.getCity());
            companyUser.setProvince(company.getProvince());
            companyUser.insert();
            logger.info("添加员工成功：{}", JSONObject.toJSONString(companyUser));
            return true;
        }
        LeaseException.throwSystemException(LeaseExceEnums.COMPANYUSER_AGAIN_ADD);
        return false;
    }

    /**
     * 代缴企业员工押金
     *
     * @param companyUserId
     * @param company        企业信息
     * @param province
     * @param city
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public CompanyDepositOrderDto payUserWallet(Integer companyUserId, Company company, String province, String city, SysUser sysUser) {
        Integer companyId = company.getId();
        //查询企业员工
        CompanyUser companyUser = selectCompanyUser(companyUserId);
        if (companyUser == null) {
            LeaseException.throwSystemException(LeaseExceEnums.COMPANYUSER_NOT_EXIST);
        }
        if (!companyUser.getCompanyId().equals(companyId)) {
            LeaseException.throwSystemException(LeaseExceEnums.COMPANYUSER_NOT_COMPANY_ERROR);
        }

        logger.info("代缴企业员工押金：{},{}", companyUserId, companyUser.getNickname());
        //查询当前企业已缴纳员工总数
        Integer companyUserTotal = companyUserDao.getCompanyUserDepositNum(companyId);

        //查询押金
        CompanyWallet companyWalletDeposit = walletService.selectCompanyWallet(companyId, WalletEnum.DEPOSIT.getCode(), companyUser.getProvince(), companyUser.getCity());
        BigDecimal companyDeposit = new BigDecimal(companyWalletDeposit.getMoney());//冻结保证金
            /*  1、获取企业配置的押金
                2、判断企业实际可绑定员工总数
                4、插入支付记录
                5、更新企业员工押金
             */
        BigDecimal deposit = company.getDepositSingle();//城市押金
        //计算企业
        Integer companyUserTotalNow = companyDeposit.divide(deposit).intValue();
        logger.info("企业实际可绑定员工总数为：{}", companyUserTotalNow);
        if (companyUser.getFee().doubleValue() > 0d) {//重复代缴员工押金
            LeaseException.throwSystemException(LeaseExceEnums.COMPANYUSER_FEE_NOTNULL_ERROR);
        }
        logger.info("企业可用保证金：{},可绑定总数：{},当前绑定员工总数：{}，应缴城市：{}，{}，押金金额：{}", companyDeposit, companyUserTotalNow, companyUserTotal, companyUser.getProvince(), companyUser.getCity(), deposit);
        company.setDepositUserNum(companyUserTotalNow);
        company.updateById();
        if (companyUserTotalNow < companyUserTotal) {//企业实际可绑定人数 小于 企业当前实际已缴纳员工总数
            LeaseException.throwSystemException(LeaseExceEnums.COMPANYWALLET_NO_DEPOSIT);
        }

        CompanyDepositOrderDto depositOrderDto = new CompanyDepositOrderDto();
        depositOrderDto.setCity(companyUser.getCity());
        depositOrderDto.setProvince(companyUser.getProvince());
        depositOrderDto.setCompanyId(companyUser.getCompanyId());
        depositOrderDto.setMoney(deposit);
        depositOrderDto.setUserId(companyUser.getUserId());

        CompanyWalletChargeOrder chargeOrder = chargeOrderService.createCompanyDepositOrder(depositOrderDto);
        String trade_no = chargeOrder.getChargeOrderNo();
        //插入支付记录
        logger.info("=====>插入支付记录 fee：{}，类型：{},生成交易单号：{}", deposit.doubleValue(), CompanyUserPayType.DEPOSIT_COMPANY.getCode(), trade_no);
        companyWalletUseRecordService.insertCompanyUserWalletUseRecord(companyWalletDeposit, deposit.doubleValue(), CompanyUserPayType.DEPOSIT_COMPANY.getCode(), trade_no, companyUser.getUserId(), sysUser.getId(), sysUser.getUsername(),0d);
        logger.info("=====>更新企业员工押金 员工ID：{}", companyUserId);
        companyUser.setFee(deposit);
        if (companyUser.updateById()) {
            chargeOrder.setStatus(OrderStatus.USING.getCode());
            chargeOrder.setSysUserId(sysUser.getId());
            chargeOrder.setSysUserName(sysUser.getUsername());
            chargeOrder.setSysUtime(new Date());
            //set  service_type
            FeeStandard feeStandard = feeStandardService.getFeeStandard(company.getCity());
            if(Objects.nonNull(feeStandard)){
                chargeOrder.setServiceType(feeStandard.getServiceType());
            }
            chargeOrderService.updateCompanyChargeOrderStatus(chargeOrder, OrderStatus.FINISH.getCode());
            logger.info("=====>企业代缴员工押金成功 员工ID：{},金额：{}，剩余可绑定人数：{}", companyUserId, deposit, (companyUserTotal - companyUserTotalNow - 1));

            //操作处理user_wallet user_wallet 绑定押金 企业
            UserWallet userWallet = userWalletService.selectUserWallet(companyUser.getUserId(), WalletEnum.DEPOSIT.getCode(), companyUser.getProvince(), companyUser.getCity());
            userWallet.setCompanyId(companyUser.getCompanyId());
            userWallet.setCompanyName(companyUser.getCompanyName());
            userWallet.setUtime(new Date());
            //set  service_type
            if(Objects.nonNull(feeStandard)){
                chargeOrder.setServiceType(feeStandard.getServiceType());
            }

            userWalletService.updateById(userWallet);

            //添加流水记录  企业代缴押金不需要资金流水记录
//            DateForFeeUtil.createFlow(2,2,2,2,
//                    new BigDecimal(0),deposit,companyUserId,
//                    CapitalFlowType.ENTERPRISES_DEPOSITS_BEHALF_OTHERS.getCode(),false,1);

            return depositOrderDto;
        } else {
            chargeOrderService.updateCompanyChargeOrderStatus(trade_no, OrderStatus.FAIL.getCode());
            logger.warn("=====>企业代缴员工押金失败 员工ID：{},金额：{}，剩余可绑定人数：{}", companyUserId, (companyUserTotal - companyUserTotalNow - 1));
            LeaseException.throwSystemException(LeaseExceEnums.COMPANYWALLET_PAYUSERWALLET_ERROR);
        }

        return null;

    }

    /**
     * 代缴企业员工租金
     *
     * @param companyUserId
     * @param companyId
     * @param province
     * @param city
     * @param type  企业付款类型  1 余额代缴  2 不可退余额代缴
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public CompanyRentOrderDto payuserWalletRent(Integer companyUserId, Integer companyId, String province, String city, SysUser sysUser,Integer type) {

        //查询企业员工
        CompanyUser companyUser = selectCompanyUser(companyUserId);
        if (companyUser == null) {
            LeaseException.throwSystemException(LeaseExceEnums.COMPANYUSER_NOT_EXIST);
        }
        if (!companyUser.getCompanyId().equals(companyId)) {
            logger.error(LeaseExceEnums.COMPANYUSER_NOT_COMPANY_ERROR.getMessage() + "===" + companyUser.getCompanyId().toString());
            LeaseException.throwSystemException(LeaseExceEnums.COMPANYUSER_NOT_COMPANY_ERROR);
        }
        logger.info("代缴企业员工租金：{},{}", companyUserId, companyUser.getNickname());
        //查询余额，判断余额类型
        CompanyWallet companyWalletBalence = null;
        if(WalletEnum.BALENCE.getCode().equals(type)){ //余额
            companyWalletBalence = walletService.selectCompanyWallet(companyId, WalletEnum.BALENCE.getCode());
        } else { //不可退余额
            //查询企业是否存在
            EntityWrapper<CompanyWallet> entityWrapper = new EntityWrapper<>();
            entityWrapper.eq("company_id", companyId).eq("wallet_type", type);
            CompanyWallet companyWallet = walletService.selectOne(entityWrapper);
            if(Objects.isNull(companyWallet)){
                LeaseException.throwSystemException(LeaseExceEnums.COMPANY_BALANCE_ERROR);
            }
            companyWalletBalence = walletService.selectCompanyWallet(companyId, WalletEnum.IRREVERSIBLE.getCode());
        }
        double companyBalence = 0d;
        companyBalence = companyWalletBalence.getMoney();//可用余额


            /*  1、获取企业绑定城市，系统配置城市的租金
                2、判断企业可用金额能否支付
                3、减去可用余额
                4、插入支付记录
                5、更新企业员工租金
             */
        FeeStandardDto feeStandardDto = feeStandardService.detail(companyUser.getProvince(), companyUser.getCity());


        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        if (feeStandardDto == null) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_SERVICE_MODEL_DETAIL_NOT_EXIST);
        }
        BigDecimal retMoney = BigDecimal.valueOf(0d);
        Integer num = 31;//31天计算

        switch (feeStandardDto.getDiscountType()) {
            case 0://无优惠，按单价*天数
                retMoney = feeStandardDto.getPrice().multiply(new BigDecimal(num));
                break;
            case 1://促销
                List<FeeStandardPromotionDto> feeStandardPromotionList = feeStandardDto.getPromotionList();//城市租金
                //有促销  只取第1条，页面需改动后，再根据参数查对应的租金跟天数
                FeeStandardPromotionDto feeStandardPromotion = feeStandardPromotionList.get(0);
                retMoney = feeStandardPromotion.getFee();//租金
                num = feeStandardPromotion.getNum();//天数
                break;
            case 2://满赠  暂不支持
                LeaseException.throwSystemException(LeaseExceEnums.COMPANYWALLET_PAYRENT_NOTFULL_ERROR);
                break;
        }

        logger.info("企业可用余额：{}，应缴城市：{}，{}，租金金额：{}", companyBalence, companyUser.getProvince(), companyUser.getCity(), feeStandardDto.getDeposit());
        if (companyBalence < retMoney.doubleValue()) {
            LeaseException.throwSystemException(LeaseExceEnums.COMPANYWALLET_NO_BALANCE);
        }
        companyBalence = companyBalence - retMoney.doubleValue();
        logger.info("更新可用余额：{}", companyBalence);
        companyWalletBalence.setMoney(companyBalence);//更新可用余额
        logger.info("=====>插入企业员工租金 员工ID：{}", companyUser.getUserId());


        //TODO 查询有无该城市月卡订单，如没有月卡订单，则创建月卡，如果有月卡订单，则叠加计时
        logger.info("查询城市月卡：{}，省份：{}", companyUser.getCity(), companyUser.getProvince());
//        EntityWrapper<TimePackageOrder> packageOrderEntityWrapper = new EntityWrapper<TimePackageOrder>();
//        packageOrderEntityWrapper.eq("user_id", companyUser.getUserId())
//                .eq("status", UserWalletChargeOrderType.PAYED.getCode())
//                .eq("city", companyUser.getCity())
//                .eq("province", companyUser.getProvince())
//                .gt("valid_time", new Date())
//                .orderBy("valid_time", false)
//                .last("limit 1");
//        //TODO 没有有效的月卡下，直接创建新的月卡订单
//        boolean isCreatetimepackOrder = true;
//
//        TimePackageOrder timePackageOrder = timePackageOrderService.selectOne(packageOrderEntityWrapper);
//        if (Objects.nonNull(timePackageOrder)) {
//            isCreatetimepackOrder = false;
//            logger.info("用户月卡情况 OrderNo:{},user_id:{}，ValidTime：{}", timePackageOrder.getOrderNo(), timePackageOrder.getUserId(), sdf.format(timePackageOrder.getValidTime()));
//        } else {
//            //没有月卡的情况下，判断企业用户月租到期
//            if (companyUser.getTimePackageValidTime().after(new Date())) {
//                logger.info("查到企业有效月租====》{}", sdf.format(companyUser.getTimePackageValidTime()));
//                isCreatetimepackOrder = false;
//                timePackageOrder = new TimePackageOrder();
//                timePackageOrder.setOrderNo("company_user:" + companyUser.getNickname());
//                timePackageOrder.setValidTime(companyUser.getTimePackageValidTime());
//                timePackageOrder.setProvince(companyUser.getProvince());
//                timePackageOrder.setCity(companyUser.getCity());
//            }
//        }
//
//        String orderNO = null;
//        if (isCreatetimepackOrder) {//新增
//            orderNO = timePackageOrderService.presentToCompany(retMoney, companyUser.getUserId(), num, companyUser.getProvince(), companyUser.getCity(), feeStandardDto.getUnit());
//        } else {
//            //续费月租
//            orderNO = timePackageOrderService.presentToCompany(retMoney, companyUser.getUserId(), num, companyUser.getProvince(), companyUser.getCity(), feeStandardDto.getUnit(), timePackageOrder);
//        }

        CompanyRentOrderDto rentOrderDto = new CompanyRentOrderDto();
        rentOrderDto.setCity(companyUser.getCity());
        rentOrderDto.setProvince(companyUser.getProvince());
        rentOrderDto.setCompanyId(companyUser.getCompanyId());
        rentOrderDto.setFee(retMoney);
        rentOrderDto.setUserId(companyUser.getUserId());
        rentOrderDto.setOrderNo(LeaseUtil.generateOrderNo(TradeOrderType.TIME_PACKAGE.getCode()));
        logger.info("创建企业租金==== 订单:{}",  JSONObject.toJSONString(rentOrderDto));
        CompanyWalletChargeOrder chargeOrder = chargeOrderService.createCompanyRentOrder(rentOrderDto,type);

        //插入支付记录
        logger.info("=====>插入支付记录 fee：{}，类型：{},生成交易单号：{}", retMoney, CompanyUserPayType.RENT_COMPANY.getCode(), chargeOrder.getChargeOrderNo());
        companyWalletUseRecordService.insertCompanyUserWalletUseRecord(companyWalletBalence, retMoney.doubleValue(), CompanyUserPayType.RENT_COMPANY.getCode(), chargeOrder.getChargeOrderNo(), companyUser.getUserId(), sysUser.getId(), sysUser.getUsername(),0d);

        if (companyWalletBalence.updateById()) {
            chargeOrder.setStatus(OrderStatus.USING.getCode());
            chargeOrder.setSysUserId(sysUser.getId());
            chargeOrder.setSysUserName(sysUser.getUsername());
            chargeOrder.setSysUtime(new Date());
            chargeOrder.setServiceType(feeStandardDto.getServiceType());
            chargeOrderService.updateCompanyChargeOrderStatus(chargeOrder, OrderStatus.FINISH.getCode());

            logger.info("=====>企业代缴员工租金成功 员工ID：{},金额：{}，可用余额：{}", companyUserId, retMoney, companyBalence);

            TimePackageOrder timePackageOrder =timePackageOrderService.createNewTimePackageCard(rentOrderDto.getOrderNo(),companyUser.getUserId()
                    ,"--",retMoney
                    ,num,feeStandardDto.getUnit(),companyUser.getProvince()
                    , companyUser.getCity(), PayType.WX_JSAPI.getCode(), TimePackOrderFromType.COMPANYPAY.getType(), companyUser.getCompanyName(),
                    true, OpenCityType.NOT_OPEN_CITY.getType(),null,TimePackOrderGiveType.NOT_GIVE.getType());
            //2019-11-5 17:31:24 企业配置可退月卡
            timePackageOrder.setFromName(companyUser.getCompanyName());
            timePackageOrder.updateById();

            //添加流水记录
            DateForFeeUtil.createFlow(2,1,1,2,
                    new BigDecimal(0),timePackageOrder.getFee().negate(),companyWalletBalence.getCompanyId(),
                    CapitalFlowType.ENTERPRISE_PAYMENT_RENT.getCode(),true,1);

            //封装UserWalletChargeOrder
            UserWalletChargeOrder userWalletChargeOrder = new UserWalletChargeOrder();
            userWalletChargeOrder.setCity(chargeOrder.getCity());
            userWalletChargeOrder.setProvince(chargeOrder.getProvince());
            userWalletChargeOrder.setUserId(chargeOrder.getUserId());
            userWalletChargeOrder.setUsername(chargeOrder.getUsername());
            userWalletChargeOrder.setChargeOrderNo(timePackageOrder.getOrderNo());
            userWalletChargeOrder.setFee(retMoney.doubleValue());
            userWalletChargeOrder.setStatus(timePackageOrder.getStatus());
            userWalletChargeOrder.setServiceType(feeStandardDto.getServiceType());
            //记录代理商账单
            agentBillDetailService.addAgentBill(userWalletChargeOrder);

        return rentOrderDto;
        } else {
            chargeOrderService.updateCompanyChargeOrderStatus(chargeOrder.getChargeOrderNo(), OrderStatus.FAIL.getCode());
            logger.warn("=====>企业代缴员工租金失败 员工ID：{},金额：{}，可用余额：{}", companyUserId, retMoney, companyBalence);
            LeaseException.throwSystemException(LeaseExceEnums.COMPANYWALLET_PAYUSERWALLET_ERROR);
        }
        return null;
    }

    /**
     * 剔除企业员工
     *
     * @param companyUserId
     * @param companyId
     * @param province
     * @param city          剔除企业员工用户的时候需要把用户的租金清理掉这里算法为:
     *                      计算企业用户使用的月卡天数，根据1天10元钱，超过十天的时候全部扣除，从企业用户里面扣除掉对应的金额
     *                      把用户的月卡使用有效期更新为当天
     *                      生成对应的流水号
     *                      删除员工
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean delete(Integer companyUserId, Integer companyId, String province, String city, SysUser sysUser) {
        CompanyUser companyUser = selectCompanyUser(companyUserId);
        logger.info("剔除企业员工：{}", JSONObject.toJSONString(companyUser));
        if (companyUser == null) {
            LeaseException.throwSystemException(LeaseExceEnums.COMPANYUSER_NOT_EXIST);
        }
        if (!companyUser.getCompanyId().equals(companyId)) {
            LeaseException.throwSystemException(LeaseExceEnums.COMPANYUSER_NOT_COMPANY_ERROR);
        }
        if (!companyUser.getProvince().equals(province) || !companyUser.getCity().equals(city)) {
            LeaseException.throwSystemException(LeaseExceEnums.COMPANYUSER_CTIY_ERROR, (companyUser.getProvince() + "-" + companyUser.getCity()));
        }
        if (companyUser.getFee().doubleValue() > 0d) {
            LeaseException.throwSystemException(LeaseExceEnums.COMPANYUSER_FEE_NOTCLEAN_ERROR);
        }

        //查询是否有企业代缴的卡（激活、未激活、冻结），没有的话，如果没有代缴月卡、月租，直接剔除用户
        EntityWrapper<TimePackageOrder> wrapper = new EntityWrapper<>();
        ArrayList<Integer> list = new ArrayList<>();
        list.add(TimePackageOrderActiveStatus.ACTIVATION.getCode());
        list.add(TimePackageOrderActiveStatus.INACTIVATED.getCode());
        list.add(TimePackageOrderActiveStatus.FREEZE.getCode());
        wrapper.eq("user_id",companyUserId).in("active_status",list).eq("form_type",TimePackOrderFromType.COMPANYPAY.getType()).last("limit 1");
        TimePackageOrder timePackageOrder = timePackageOrderService.selectOne(wrapper);
        if(Objects.nonNull(timePackageOrder)){
            //执行月租退款
            try {
                refundCompanyUserTimePackOrder(companyUserId, sysUser);
            } catch (SystemException ex) {
                if (ex.getCode().equals(LeaseExceEnums.COMPANYWALLET_NULL_RENT_ERROR.getCode())) {
                    logger.warn("删除员工异常捕获：{}", ex.getMessage());
                } else {
                    logger.error("删除员工错误：{}", ex.getMessage());
                    throw new SystemException(ex.getCode(), ex.getMessage());
                }
            }
        }

        companyUser.setIsDeleted(true);
        //清理user 绑定企业
        User user = userService.getUserByUserId(companyUser.getUserId());
        user.setCompanyId(0);
        user.setCompanyName(" ");
        user.setUtime(new Date());
        userService.updateById(user);

        logger.info("剔除企业员工成功：{},操作人：{}", companyUser.getUserId(), sysUser.getUsername());
        return updateById(companyUser);

    }

    /**
     * 退回企业员工月租
     *
     * @param companyUserId 企业员工id
     */
    @Override
    public CompanyUser refundCompanyUserTimePackOrder(Integer companyUserId, SysUser sysUser) {
        return refundCompanyUserTimePackOrder(companyUserId, sysUser, null);
    }

    /**
     * 退回企业员工指定月租
     * <p>
     * 退回月租逻辑
     * 1、判断是否有指定月租订单退款
     * 2、查找用户所有有效月租（查询条件：当天还有效且 status=2，from_type=2，如有指定月租订单，增加条件，订单号）
     * 3、查询企业退款配置
     * 4、循环计算，用户有效月租是否满足退款配置要求。满足，计算退款金额，更新月租订单状态为7，退款时间，退款金额 ，且新插入企业操作流水，不满足，扣除全款，更新月租订单状态为7，退款时间，退款金额0
     * 5、更新企业钱包余额
     *
     * @param companyUserId   企业员工id
     * @param charge_order_no 月租订单号
     */
    @Override
    @Transactional(rollbackFor =Exception.class)
    public CompanyUser refundCompanyUserTimePackOrder(Integer companyUserId, SysUser sysUser, String charge_order_no) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        CompanyUser companyUser = selectCompanyUser(companyUserId);
        if (companyUser == null) {
            LeaseException.throwSystemException(LeaseExceEnums.COMPANYUSER_NOT_EXIST);
        }
//        if (companyUser.getFee().doubleValue() == 0d) {
            //查询用户是否有订单问题
            OrderBase orderBaseToErr = orderBaseService.getDeviceLastErrOrder(companyUser.getUserId());
            if (orderBaseToErr != null) {
                logger.info("查询企业员工异常：{}", JSONObject.toJSONString(orderBaseToErr));
                LeaseException.throwSystemException(LeaseExceEnums.COMPANYUSER_ISORDER_ERROR);
            }
//        }

        Integer companyId = companyUser.getCompanyId();
        //查询企业信息
        Company company = companyService.selectCompany(companyId);
        //3、查询企业退款配置
        double dailyPrice = company.getDailyPrice();//企业退款配置》日使用单价
        int dayflag = company.getDayFlag();//企业退款配置》按天收费的阈值，如果企业押金、租金，不取；自费押金，企业租金，取

        if (Objects.isNull(dailyPrice)) {
            LeaseException.throwSystemException(LeaseExceEnums.COMPANYWALLET_DAILY_PRICE_NULL_ERROR);
        }
        //判断日期条件
        if (dayflag < 0 || dayflag >= 30) {
            LeaseException.throwSystemException(LeaseExceEnums.COMPANYWALLET_DAILY_FLAG_ERROR);
        }
        logger.info("开始执行退用户：{} 的月租", companyUser.getNickname());
        //退款月卡的状态，如果月卡状态为激活，则为true
        boolean activeStatusFlag = false;
        CompanyWallet companyWallet = null;
        //判断是否指定订单
        if (charge_order_no == null) {

            //2、查找用户所有有效月租（查询条件：当天还有效且 status=2，from_type=2，如有指定月租订单，增加条件，订单号）
            List<TimePackageOrder> timePackageOrders = timePackageOrderService.getCompanyUserValidTPOrderByUserId(companyUserId);
            if(ParamUtil.isNullOrEmptyOrZero(timePackageOrders)){
                LeaseException.throwSystemException(LeaseExceEnums.COMPANYWALLET_NULL_RENT_ERROR);
            }
            //4、循环计算，用户有效月租是否满足退款配置要求。满足，计算退款金额，更新月租订单状态为7，退款时间，退款金额 ，且新插入企业操作流水，不满足，跳过
            /**
             * 月卡代缴，押金自费,10天内归还电池可退；按12元/天计算；
             * 月卡代缴，押金代缴,归还电池随时可退款，按每天12元计算（最高全扣除）；
             */
            //1、判断押金是自费还是代缴
            BigDecimal companyFee = companyUser.getFee();
            int fee;
            if(Objects.nonNull(companyFee)){
                fee = companyFee.intValue();
            } else {
                fee = 0;
            }
            boolean isCompany = fee != 0;
            if(isCompany){ //押金企业代缴
                for (TimePackageOrder timePackageOrder : timePackageOrders) {
                    //判断激活类型，如果已激活，这算时间，如果未激活，退全款
                    int remainderDay = 0;
                    int costDay = 0;
                    BigDecimal walletBalence = new BigDecimal(0);
                    String orderNo = timePackageOrder.getOrderNo();
                    Integer userId = timePackageOrder.getUserId();
                    CompanyWalletChargeOrder chargeOrderStand = chargeOrderService.selectChargeOrder(orderNo);
                    //查询企业钱包余额
                    companyWallet = walletService.selectCompanyWallet(companyId, chargeOrderStand.getWalletType());
                    double companyBalence = companyWallet.getMoney();//企业用户钱包余额
                    if(TimePackageOrderActiveStatus.ACTIVATION.getCode().equals(timePackageOrder.getActiveStatus())) {
                        //判断月租能否满足退款
                        remainderDay = TimeUtils.dayDiff(new Date(), timePackageOrder.getValidTime());//月卡剩余有效天数
                        costDay = timePackageOrder.getNum() - remainderDay;//月卡使用天数
                        logger.info("月卡到期时间：{},月卡剩余有效天数：{}，月卡使用天数：{},订单号：{}", sdf.format(timePackageOrder.getValidTime()), remainderDay, costDay, timePackageOrder.getOrderNo());
                        if (costDay <= 0) {
                            costDay = 1;
                        }
                        logger.info("可退月卡订单：{}，月卡到期时间：{},月卡剩余有效天数：{}，", timePackageOrder.getOrderNo(), sdf.format(timePackageOrder.getValidTime()), remainderDay);
                        // 月卡使用天数小于配置，属于可退月卡
                        BigDecimal remandFeeStand = timePackageOrder.getFee();//月租金额
                        BigDecimal deductFee = BigDecimal.valueOf(costDay * dailyPrice);//计算扣除金额
                        walletBalence = remandFeeStand.subtract(deductFee);//需退回金额  月租金额 - 扣除金额
                        if (walletBalence.doubleValue() < 0) { //如果退款扣除金额大于月卡总额，则设置退回金额为0
                            walletBalence = BigDecimal.ZERO;
                        }
                        //如果是激活的卡，则设置true
                        activeStatusFlag = true;
                    } else if (TimePackageOrderActiveStatus.INACTIVATED.getCode().equals(timePackageOrder.getActiveStatus()) /*&& Objects.isNull(timePackageOrder.getValidTime())*/) {  //未激活
                        walletBalence = timePackageOrder.getFee();
                        remainderDay = timePackageOrder.getNum();
                    }

                    timePackageOrder.setStatus(OrderStatus.REFUNDED.getCode());
                    timePackageOrder.setActiveStatus(TimePackageOrderActiveStatus.EXPIRED.getCode());
                    timePackageOrder.setRefundTime(new Date());
                    timePackageOrder.setRefundFee(walletBalence);
                    //timePackageOrder
                    //先更新月租，最后更新钱包
                    if (timePackageOrder.updateById()) {
                        logger.info("更新月卡成功，{}，开始设置钱包", JSONObject.toJSONString(timePackageOrder));
                        if (chargeOrderStand == null) {
                            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
                        }
                        if (!chargeOrderStand.getStatus().equals(OrderStatus.FINISH.getCode())) {//订单是否完成订单状态修改失败
                            LeaseException.throwSystemException(LeaseExceEnums.ORDER_STATUS_ERROR);
                        }
                        chargeOrderStand.setSysUserId(sysUser.getId());
                        chargeOrderStand.setSysUserName(sysUser.getUsername());
                        chargeOrderStand.setSysUtime(new Date());
                        chargeOrderStand.setStatus(OrderStatus.REFUNDING.getCode());
                        //更新企业月租订单状态流转
                        chargeOrderService.updateCompanyChargeOrderStatus(chargeOrderStand, OrderStatus.REFUNDED.getCode());
                        //插入企业钱包操作记录
                        companyWalletUseRecordService.insertCompanyUserWalletUseRecord(companyWallet, walletBalence.doubleValue(), CompanyUserPayType.RENT_COMPANY_REFUND.getCode(), orderNo, userId, sysUser.getId(), sysUser.getUsername(),0d);
                        //更新企业钱包余额
                        companyBalence = companyBalence + walletBalence.doubleValue();
                        logger.info("退回月租金额：{},企业剩余余额：{}，订单号：{}", walletBalence, companyBalence, orderNo);
                        companyWallet.setMoney(companyBalence);
                        companyWallet.updateById();

                        //资金流水
                        DateForFeeUtil.createFlow(2,1,1,2,new BigDecimal(0),walletBalence,companyId, CapitalFlowType.ENTERPRISES_RETURN_MONTHLY_RENT.getCode(),true,1);

                        //封装UserWalletChargeOrder
                        UserWalletChargeOrder userWalletChargeOrder = new UserWalletChargeOrder();
                        userWalletChargeOrder.setCity(timePackageOrder.getCity());
                        userWalletChargeOrder.setProvince(timePackageOrder.getProvince());
                        userWalletChargeOrder.setUserId(timePackageOrder.getUserId());
                        userWalletChargeOrder.setUsername(chargeOrderStand.getUsername());
                        userWalletChargeOrder.setChargeOrderNo(timePackageOrder.getOrderNo());
                        userWalletChargeOrder.setFee(timePackageOrder.getRefundFee().doubleValue());
                        userWalletChargeOrder.setStatus(timePackageOrder.getStatus());
                        //记录代理商账单
                        agentBillDetailService.addAgentBill(userWalletChargeOrder);

                        //插入新的分润记录
                        JSONObject jsonObject = new JSONObject();
                        jsonObject.put("appKey", "backend");
                        jsonObject.put("version", "1.0");
                        jsonObject.put("data", chargeOrderStand.getChargeOrderNo());
                        try {
                            HttpUtils.sendPost(urlConfig.getShareBenefitUrl()+"/sharebenefit/returnShareBenefit", jsonObject.toJSONString());
                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                    } else {
                        logger.info("剔除企业员工月租失败，订单号：{}", timePackageOrder.getOrderNo());
                        continue;
                    }
                }
            } else { //押金自费
                for (TimePackageOrder timePackageOrder : timePackageOrders) {
                    //判断激活类型，如果已激活，这算时间，如果未激活，退全款
                    int remainderDay = 0;
                    int costDay = 0;
                    BigDecimal walletBalence = new BigDecimal(0);
                    String orderNo = timePackageOrder.getOrderNo();
                    Integer userId = timePackageOrder.getUserId();
                    CompanyWalletChargeOrder chargeOrderStand = chargeOrderService.selectChargeOrder(orderNo);
                    //查询企业钱包余额
                    companyWallet = walletService.selectCompanyWallet(companyId, chargeOrderStand.getWalletType());
                    double companyBalence = companyWallet.getMoney();//企业用户钱包余额
                    if(TimePackageOrderActiveStatus.ACTIVATION.getCode().equals(timePackageOrder.getActiveStatus())) {
                        //判断月租能否满足退款
                        remainderDay = TimeUtils.dayDiff(new Date(), timePackageOrder.getValidTime());//月卡剩余有效天数
                        costDay = timePackageOrder.getNum() - remainderDay;//月卡使用天数
                        logger.info("月卡到期时间：{},月卡剩余有效天数：{}，月卡使用天数：{},订单号：{}", sdf.format(timePackageOrder.getValidTime()), remainderDay, costDay, timePackageOrder.getOrderNo());
                        if (costDay <= 0) {
                            costDay = 1;
                        }
                        logger.info("可退月卡订单：{}，月卡到期时间：{},月卡剩余有效天数：{}，", timePackageOrder.getOrderNo(), sdf.format(timePackageOrder.getValidTime()), remainderDay);
                        // 月卡使用天数小于配置，属于可退月卡
                        BigDecimal remandFeeStand = timePackageOrder.getFee();//月租金额
                        BigDecimal deductFee = BigDecimal.valueOf(costDay * dailyPrice);//计算扣除金额
                        if (costDay > dayflag) {//月卡使用天数超出配置，不可退
                            LeaseException.throwSystemException(LeaseExceEnums.COMPANY_REFUND_SUPERMARKET);
                        }
                        walletBalence = remandFeeStand.subtract(deductFee);//需退回金额  月租金额 - 扣除金额
                        if (walletBalence.doubleValue() < 0) { //如果退款扣除金额大于月卡总额，则设置退回金额为0
                            walletBalence = BigDecimal.ZERO;
                        }
                        //如果是激活的卡，则设置true
                        activeStatusFlag = true;
                    } else if (TimePackageOrderActiveStatus.INACTIVATED.getCode().equals(timePackageOrder.getActiveStatus()) /*&& Objects.isNull(timePackageOrder.getValidTime())*/) {  //未激活
                        walletBalence = timePackageOrder.getFee();
                        remainderDay = timePackageOrder.getNum();
                    }

                    timePackageOrder.setStatus(OrderStatus.REFUNDED.getCode());
                    timePackageOrder.setActiveStatus(TimePackageOrderActiveStatus.EXPIRED.getCode());
                    timePackageOrder.setRefundTime(new Date());
                    timePackageOrder.setRefundFee(walletBalence);
                    //timePackageOrder
                    //先更新月租，最后更新钱包
                    if (timePackageOrder.updateById()) {
                        logger.info("更新月卡成功，{}，开始设置钱包", JSONObject.toJSONString(timePackageOrder));
                        if (chargeOrderStand == null) {
                            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
                        }
                        if (!chargeOrderStand.getStatus().equals(OrderStatus.FINISH.getCode())) {//订单是否完成订单状态修改失败
                            LeaseException.throwSystemException(LeaseExceEnums.ORDER_STATUS_ERROR);
                        }
                        chargeOrderStand.setSysUserId(sysUser.getId());
                        chargeOrderStand.setSysUserName(sysUser.getUsername());
                        chargeOrderStand.setSysUtime(new Date());
                        chargeOrderStand.setStatus(OrderStatus.REFUNDING.getCode());
                        //更新企业月租订单状态流转
                        chargeOrderService.updateCompanyChargeOrderStatus(chargeOrderStand, OrderStatus.REFUNDED.getCode());
                        //插入企业钱包操作记录
                        companyWalletUseRecordService.insertCompanyUserWalletUseRecord(companyWallet, walletBalence.doubleValue(), CompanyUserPayType.RENT_COMPANY_REFUND.getCode(), orderNo, userId, sysUser.getId(), sysUser.getUsername(),0d);
                        //更新企业钱包余额
                        companyBalence = companyBalence + walletBalence.doubleValue();
                        logger.info("退回月租金额：{},企业剩余余额：{}，订单号：{}", walletBalence, companyBalence, orderNo);
                        companyWallet.setMoney(companyBalence);
                        companyWallet.updateById();

                        //资金流水
                        DateForFeeUtil.createFlow(2,1,1,2,new BigDecimal(0),walletBalence,companyId, CapitalFlowType.ENTERPRISES_RETURN_MONTHLY_RENT.getCode(),true,1);

                        //封装UserWalletChargeOrder
                        UserWalletChargeOrder userWalletChargeOrder = new UserWalletChargeOrder();
                        userWalletChargeOrder.setCity(timePackageOrder.getCity());
                        userWalletChargeOrder.setProvince(timePackageOrder.getProvince());
                        userWalletChargeOrder.setUserId(timePackageOrder.getUserId());
                        userWalletChargeOrder.setUsername(chargeOrderStand.getUsername());
                        userWalletChargeOrder.setChargeOrderNo(timePackageOrder.getOrderNo());
                        userWalletChargeOrder.setFee(timePackageOrder.getRefundFee().doubleValue());
                        userWalletChargeOrder.setStatus(timePackageOrder.getStatus());
                        //记录代理商账单
                        agentBillDetailService.addAgentBill(userWalletChargeOrder);

                        //插入新的分润记录
                        JSONObject jsonObject = new JSONObject();
                        jsonObject.put("appKey", "backend");
                        jsonObject.put("version", "1.0");
                        jsonObject.put("data", chargeOrderStand.getChargeOrderNo());
                        try {
                            HttpUtils.sendPost(urlConfig.getShareBenefitUrl()+"/sharebenefit/returnShareBenefit", jsonObject.toJSONString());
                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                    } else {
                        logger.info("剔除企业员工月租失败，订单号：{}", timePackageOrder.getOrderNo());
                        continue;
                    }
                }
            }
            //如果退款的是已激活的月卡，有未激活的卡，激活月卡
            if (activeStatusFlag) {
                TimePackageOrder timePackageOrder = timePackageOrders.get(0);
                timePackageOrderService.activationTimePackageOrder(timePackageOrder.getUserId(), timePackageOrder.getProvince(), timePackageOrder.getCity());
            }

        } else {
            //查询用户月卡
            TimePackageOrder timePackageOrder = timePackageOrderService.getCompanyUserValidTPOrderToOrderNo(charge_order_no);// 订单号查询月卡
            if (Objects.nonNull(timePackageOrder)) {
                BigDecimal walletBalence = new BigDecimal(0);
                String orderNo = timePackageOrder.getOrderNo();
                Integer userId = timePackageOrder.getUserId();
                int remainderDay = 0;
                int costDay = 0;
                BigDecimal companyFee = companyUser.getFee();
                int fee;
                if(Objects.nonNull(companyFee)){
                    fee = companyFee.intValue();
                } else {
                    fee = 0;
                }
                boolean isCompany = fee != 0;

                CompanyWalletChargeOrder chargeOrderStand = chargeOrderService.selectChargeOrder(orderNo);
                //查询企业钱包余额
                companyWallet = walletService.selectCompanyWallet(companyId, chargeOrderStand.getWalletType());
                double companyBalence = companyWallet.getMoney();//企业用户钱包余额
                if(isCompany) { //押金企业代缴
                    //判断激活类型，如果已激活，这算时间，如果未激活，退全款
                    if (TimePackageOrderActiveStatus.ACTIVATION.getCode().equals(timePackageOrder.getActiveStatus())) {
                        //判断月租能否满足退款
                        remainderDay = TimeUtils.dayDiff(new Date(), timePackageOrder.getValidTime());//月卡剩余有效天数
                        costDay = timePackageOrder.getNum() - remainderDay;//月卡使用天数
                        logger.info("月卡到期时间：{},月卡剩余有效天数：{}，月卡使用天数：{},订单号：{}", sdf.format(timePackageOrder.getValidTime()), remainderDay, costDay, timePackageOrder.getOrderNo());
                        if (costDay <= 0) {
                            costDay = 1;
                        }
                        logger.info("可退月卡订单：{}，月卡到期时间：{},月卡剩余有效天数：{}，", timePackageOrder.getOrderNo(), sdf.format(timePackageOrder.getValidTime()), remainderDay);
                        // 月卡使用天数小于配置，属于可退月卡
                        BigDecimal remandFeeStand = timePackageOrder.getFee();//月租金额
                        BigDecimal deductFee = BigDecimal.valueOf(costDay * dailyPrice);//计算扣除金额
                        walletBalence = remandFeeStand.subtract(deductFee);//需退回金额  月租金额 - 扣除金额
                        if (walletBalence.doubleValue() < 0) { //如果退款扣除金额大于月卡总额，则设置退回金额为0
                            walletBalence = BigDecimal.ZERO;
                        }
                        //如果是激活的卡，则设置true
                        activeStatusFlag = true;
                    } else if (TimePackageOrderActiveStatus.INACTIVATED.getCode().equals(timePackageOrder.getActiveStatus()) /*&& Objects.isNull(timePackageOrder.getValidTime())*/) {  //未激活
                        walletBalence = timePackageOrder.getFee();
                        remainderDay = timePackageOrder.getNum();
                    }
                } else {  //押金自费
                    if(TimePackageOrderActiveStatus.ACTIVATION.getCode().equals(timePackageOrder.getActiveStatus())) {
                        //判断月租能否满足退款
                        remainderDay = TimeUtils.dayDiff(new Date(), timePackageOrder.getValidTime());//月卡剩余有效天数
                        costDay = timePackageOrder.getNum() - remainderDay;//月卡使用天数
                        logger.info("月卡到期时间：{},月卡剩余有效天数：{}，月卡使用天数：{},订单号：{}", sdf.format(timePackageOrder.getValidTime()), remainderDay, costDay, timePackageOrder.getOrderNo());
                        if (costDay <= 0) {
                            costDay = 1;
                        }
                        logger.info("可退月卡订单：{}，月卡到期时间：{},月卡剩余有效天数：{}，", timePackageOrder.getOrderNo(), sdf.format(timePackageOrder.getValidTime()), remainderDay);
                        // 月卡使用天数小于配置，属于可退月卡
                        BigDecimal remandFeeStand = timePackageOrder.getFee();//月租金额
                        BigDecimal deductFee = BigDecimal.valueOf(costDay * dailyPrice);//计算扣除金额
                        if (costDay > dayflag) {//月卡使用天数超出配置，不可退
                            LeaseException.throwSystemException("150041","用户" + companyUser.getNickname() + "月卡使用超过"+ dayflag +"天，不可退月租！");
                        }
                        walletBalence = remandFeeStand.subtract(deductFee);//需退回金额  月租金额 - 扣除金额
                        if (walletBalence.doubleValue() < 0) { //如果退款扣除金额大于月卡总额，则设置退回金额为0
                            walletBalence = BigDecimal.ZERO;
                        }
                        //如果是激活的卡，则设置true
                        activeStatusFlag = true;
                    } else if (TimePackageOrderActiveStatus.INACTIVATED.getCode().equals(timePackageOrder.getActiveStatus()) /*&& Objects.isNull(timePackageOrder.getValidTime())*/) {  //未激活
                        walletBalence = timePackageOrder.getFee();
                        remainderDay = timePackageOrder.getNum();
                    }
                }

                timePackageOrder.setStatus(OrderStatus.REFUNDED.getCode());
                timePackageOrder.setActiveStatus(TimePackageOrderActiveStatus.EXPIRED.getCode());
                timePackageOrder.setRefundTime(new Date());
                timePackageOrder.setRefundFee(walletBalence);
                if (timePackageOrder.updateById()) {
                    logger.info("更新月卡成功，{}，开始设置钱包", JSONObject.toJSONString(timePackageOrder));
                    if (chargeOrderStand == null) {
                        LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
                    }
                    if (!chargeOrderStand.getStatus().equals(OrderStatus.FINISH.getCode())) {//订单是否完成订单状态修改失败
                        LeaseException.throwSystemException(LeaseExceEnums.ORDER_STATUS_ERROR);
                    }
                    chargeOrderStand.setStatus(OrderStatus.REFUNDING.getCode());
                    chargeOrderStand.setSysUserId(sysUser.getId());
                    chargeOrderStand.setSysUserName(sysUser.getUsername());
                    chargeOrderStand.setSysUtime(new Date());

                    //更新企业月租订单状态流转
                    chargeOrderService.updateCompanyChargeOrderStatus(chargeOrderStand, OrderStatus.REFUNDED.getCode());
                    //插入企业钱包操作记录
                    companyWalletUseRecordService.insertCompanyUserWalletUseRecord(companyWallet, walletBalence.doubleValue(), CompanyUserPayType.RENT_COMPANY_REFUND.getCode(), orderNo, userId, sysUser.getId(), sysUser.getUsername(),0d);
                    //更新企业钱包余额
                    companyBalence = companyBalence + walletBalence.doubleValue();
                    logger.info("退回月租金额：{},企业剩余余额：{}，订单号：{}", walletBalence, companyBalence, orderNo);
                    companyWallet.setMoney(companyBalence);

                    //插入新的分润记录
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("appKey", "backend");
                    jsonObject.put("version", "1.0");
                    jsonObject.put("data", chargeOrderStand.getChargeOrderNo());
                    try {
                        HttpUtils.sendPost(urlConfig.getShareBenefitUrl()+"/sharebenefit/returnShareBenefit", jsonObject.toJSONString());
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    logger.info("剔除企业员工月租失败，订单号：{}", timePackageOrder.getOrderNo());
                    LeaseException.throwSystemException(LeaseExceEnums.COMPANY_NOT_EXIST, timePackageOrder.getOrderNo());
                    return companyUser;
                }
            }
            companyWallet.updateById();
        }
        logger.info("剔除企业员工月租成功：{}", companyUser.getUserId());
        return companyUser;
    }


    /**
     * 归还押金
     *
     * @param companyId
     * @param chargeOrderNo
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean remand(Integer companyId, SysUser sysUser, String chargeOrderNo) {

        CompanyWalletChargeOrder chargeOrder = chargeOrderService.selectChargeOrder(chargeOrderNo);
        if (chargeOrder == null) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
        }
        if (!chargeOrder.getStatus().equals(OrderStatus.FINISH.getCode())) {//订单是否完成
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_STATUS_ERROR);
        }

        CompanyUser companyUser = selectCompanyUser(chargeOrder.getUserId());
        logger.info("归还企业员工押金：{}", JSONObject.toJSONString(companyUser));
        if (companyUser == null) {
            LeaseException.throwSystemException(LeaseExceEnums.COMPANYUSER_NOT_EXIST);
        }
        if (!companyUser.getCompanyId().equals(companyId)) {
            LeaseException.throwSystemException(LeaseExceEnums.COMPANYUSER_NOT_COMPANY_ERROR);
        }
        if (companyUser.getFee().doubleValue() == 0d) {
            LeaseException.throwSystemException(LeaseExceEnums.COMPANYUSER_FEE_CLEAN_ERROR);
        }
        BigDecimal remandFee = companyUser.getFee();//归还金额

        //查询用户是否有订单问题
        OrderBase orderBaseToErr = orderBaseService.getDeviceLastErrOrder(companyUser.getUserId());
        if (orderBaseToErr != null) {
            logger.info("查询企业员工异常：{}", JSONObject.toJSONString(orderBaseToErr));
            LeaseException.throwSystemException(LeaseExceEnums.COMPANYUSER_DEPOSIT_ERROR);
        }
        //设置员工押金为0
        companyUser.setFee(BigDecimal.valueOf(0d));
        //查询余额
        CompanyWallet companyWalletBalence = walletService.selectCompanyWallet(companyId, WalletEnum.BALENCE.getCode());
        double companyBalence = companyWalletBalence.getMoney();//可用余额

        String trade_no = chargeOrder.getChargeOrderNo();
        chargeOrderService.updateCompanyChargeOrderStatus(trade_no, OrderStatus.REFUNDING.getCode());
        //插入操作记录
        logger.info("=====>插入退还企业员工押金记录 fee：{}，类型：{},生成交易单号：{}", remandFee.doubleValue(), CompanyUserPayType.DEPOSIT_REFUND.getCode(), trade_no);
        companyWalletUseRecordService.insertCompanyUserWalletUseRecord(companyWalletBalence, remandFee.doubleValue(), CompanyUserPayType.DEPOSIT_REFUND.getCode(), trade_no, companyUser.getUserId(), sysUser.getId(), sysUser.getUsername(),0d);

        if (companyUser.updateById() && companyWalletBalence.updateById()) {
            chargeOrder.setStatus(OrderStatus.REFUNDING.getCode());
            chargeOrder.setSysUserId(sysUser.getId());
            chargeOrder.setSysUserName(sysUser.getUsername());
            chargeOrder.setSysUtime(new Date());
            chargeOrderService.updateCompanyChargeOrderStatus(chargeOrder, OrderStatus.REFUNDED.getCode());
            logger.info("=====>归还企业员工押金成功 员工ID：{},金额：{}，可用余额：{}", companyUser.getUserId(), remandFee, companyBalence);

            //清理 user_wallet 绑定押金 企业
            UserWallet userWallet = userWalletService.selectUserWallet(companyUser.getUserId(), WalletEnum.DEPOSIT.getCode(), companyUser.getProvince(), companyUser.getCity());
            userWallet.setCompanyId(0);
            userWallet.setCompanyName(" ");
            userWallet.setUtime(new Date());
            userWalletService.updateById(userWallet);

            return true;
        } else {
            chargeOrderService.updateCompanyChargeOrderStatus(trade_no, OrderStatus.REFUND_FAIL.getCode());
            logger.warn("=====>归还企业员工押金失败 员工ID：{},金额：{}，可用余额：{}", companyUser.getUserId(), remandFee, companyBalence);
            LeaseException.throwSystemException(LeaseExceEnums.COMPANYWALLET_PAYUSERWALLET_ERROR);
        }

        return false;
    }

    @Override
    public CompanyUser updataCompanyUserWallet(Integer companyUserId, SysUser sysUser, Integer companyId) {
        return null;
    }

    /**
     * 查询企业员工信息
     *
     * @param companyUserId
     * @return
     */
    @Override
    public CompanyUser selectCompanyUser(Integer companyUserId) {
        EntityWrapper<CompanyUser> wrapper = new EntityWrapper<CompanyUser>();
        wrapper.eq("user_id", companyUserId).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());
        CompanyUser companyUser = selectOne(wrapper);
        return companyUser;
    }

    /**
     * 企业员工列表
     *
     * @param pageable
     * @return
     */
    @Override
    public Page<CompanyUserDepositListDto> companyUserDespositList(Pageable<CompanyUserDepositQueryDto> pageable) {

        CompanyUserDepositQueryDto queryDto = pageable.getQuery();
        if (queryDto == null) {
            queryDto = new CompanyUserDepositQueryDto();
        }
        if (ParamUtil.isNullOrEmptyOrZero(queryDto.getCompanyId())) {
            SysUser sysUser = sysUserService.getCurrentUser();
            //SysUser sysUser = sysUserService.selectById(201145);
            Company company = companyService.selectCompanyBySysuserId(sysUser.getId());
            if (company == null) {
                LeaseException.throwSystemException(LeaseExceEnums.COMPANY_NOT_BIND_SYSTEM_EXIST);
            }
            Integer companyId = company.getId();

            queryDto.setCompanyId(companyId);
        }
        logger.info("ids:{}", queryDto.getCompanyId());
        /*
        company_user
        user  取昵称，取电话
        判断fee 是自费还是代缴
        */

        Page<CompanyUserDepositListDto> depositListDtoPage = new Page<>();
        Integer pagesize = pageable.getSize();
        Integer current = pageable.getCurrent();
        Integer start = (current - 1) * pagesize;

        queryDto.setPagesize(pagesize);
        queryDto.setStart(start);
        queryDto.setWalletType(WalletEnum.DEPOSIT.getCode());

        logger.info("查询条件：{}", JSONObject.toJSONString(queryDto));
        List<CompanyUserDepositListDto> listDtos = companyUserDao.companyUserListDeposit(queryDto);

        Integer total = companyUserDao.countNum(queryDto);
        //logger.info("查询员工列表：{}", JSONObject.toJSONString(listDtos));
        for (CompanyUserDepositListDto listDto : listDtos) {
            if (listDto.getMoney() > 0d) {//代缴
                listDto.setPayType(CompanyUserPayType.DEPOSIT_COMPANY.getName());
                listDto.setStatus(CompanyUserPayType.DEPOSIT_COMPANY.getCode());
            } else if (!ParamUtil.isNullOrEmptyOrZero(listDto.getUserWalletMoney()) ) {//自费
                listDto.setPayType(CompanyUserPayType.DEPOSIT_SELF.getName());
                listDto.setStatus(CompanyUserPayType.DEPOSIT_SELF.getCode());
            } else {
                listDto.setPayType(CompanyUserPayType.DEPOSIT_NO.getName());
                listDto.setStatus(CompanyUserPayType.DEPOSIT_NO.getCode());
            }
            /*if (!ParamUtil.isNullOrEmptyOrZero(listDto.getPayType())) {

            }*/

        }
        BeanUtils.copyProperties(pageable, depositListDtoPage);
        depositListDtoPage.setRecords(listDtos);
        depositListDtoPage.setTotal(total);


        return depositListDtoPage;
    }

    @Override
    public CompanyUser countCompanyUser(Integer userId, Integer companyId) {
        CompanyUser companyUser = selectOne(new EntityWrapper<CompanyUser>()
                .eq("user_id", userId)
                .eq("company_id", companyId)
                .eq("is_deleted", 0)
                .gt("fee", 0));

        return companyUser;
    }

    @Override
    public void updateCompanyUserRemark(Integer companyUserId, Integer companyId, String remark) {
        if(StringUtils.isEmpty(remark)){
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        CompanyUser companyUser = selectCompanyUser(companyUserId);
        logger.info("更新企业员工备注：{}", JSONObject.toJSONString(companyUser));
        if (companyUser == null) {
            LeaseException.throwSystemException(LeaseExceEnums.COMPANYUSER_NOT_EXIST);
        }
        if (!companyUser.getCompanyId().equals(companyId)) {
            LeaseException.throwSystemException(LeaseExceEnums.COMPANYUSER_NOT_COMPANY_ERROR);
        }
        companyUser.setRemark(remark);
        updateById(companyUser);
    }

    @Override
    public boolean preDelete(Integer companyUserId, Integer companyId, SysUser sysUser) {
        CompanyUser companyUser = selectCompanyUser(companyUserId);
        logger.info("预删除企业员工：{}", JSONObject.toJSONString(companyUser));
        if (companyUser == null) {
            LeaseException.throwSystemException(LeaseExceEnums.COMPANYUSER_NOT_EXIST);
        }
        if (!companyUser.getCompanyId().equals(companyId)) {
            LeaseException.throwSystemException(LeaseExceEnums.COMPANYUSER_NOT_COMPANY_ERROR);
        }
        //查询用户是否有订单问题
        OrderBase orderBaseToErr = orderBaseService.getDeviceLastErrOrder(companyUser.getUserId());
        if (orderBaseToErr == null) {
            logger.info("查询企业员工无进行中订单，可以使用剔除企业用户功能");
            LeaseException.throwSystemException(LeaseExceEnums.COMPANYUSER_ORDER_ERROR);
        }
        if(companyUser.getPreDeleted()==1){
            logger.info("查询企业员工已经预删除，请勿重复操作");
            LeaseException.throwSystemException(LeaseExceEnums.COMPANYUSER_IS_PREDELETED);
        }
        companyUser.setPreDeleted(1);
        if(StringUtils.isNotEmpty(companyUser.getRemark())){
            StringBuilder stringBuilder = new StringBuilder(companyUser.getRemark());
            companyUser.setRemark(stringBuilder.append("---剔除企业员工成功,操作人ID："+sysUser.getId()+",操作人："+sysUser.getUsername()).toString());
        }else{
            companyUser.setRemark("---剔除企业员工成功,操作人ID："+sysUser.getId()+",操作人："+sysUser.getUsername());
        }
        updateById(companyUser);
        logger.info("剔除企业员工成功：{},操作人：{}", companyUser.getUserId(), sysUser.getUsername());
        return false;
    }

    @Override
    public void preDeleteUser(String ctrlNumber) {
        logger.info("截取订单号：{},长度：{}",ctrlNumber,ctrlNumber.length());
        if(ctrlNumber.length()>19) {//临时解决订单被固定截取掉后3位bug
            ctrlNumber = BoliweiUtil.parseCtrlNumber(ctrlNumber);
        }
        OrderBase orderBase = orderBaseService.selectById(ctrlNumber);
        if (Objects.isNull(orderBase)) {
            return;
        }
        CompanyUser companyUser = selectOne(new EntityWrapper<CompanyUser>()
                .eq("user_id", orderBase.getUserId())
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                .eq("pre_deleted", 1));
        if (Objects.isNull(companyUser)) {
            return;
        }

        SysUser sysUser = new SysUser();
        sysUser.setId(1);
        sysUser.setUsername("系统自动");

        CompanyWalletChargeOrder companyWalletChargeOrder = companyWalletChargeOrderService.selectOne(new EntityWrapper<CompanyWalletChargeOrder>()
                .eq("wallet_type", 2)
                .eq("status", 5)
                .eq("user_id", companyUser.getUserId()));
        if(Objects.nonNull(companyWalletChargeOrder)){
            //归还押金
            try {
                remand(companyUser.getCompanyId(), sysUser, companyWalletChargeOrder.getChargeOrderNo());
            }catch (SystemException e){
                logger.info("归还企业员工押金报错：{},{}", e.getCode(), e.getMessage());
            }
        }
        //剔除企业员工
        try {
            delete(companyUser.getUserId(), companyUser.getCompanyId(), companyUser.getProvince(), companyUser.getCity(), sysUser);
        }catch (SystemException e){
            logger.info("剔除企业员工报错：{},{}", e.getCode(), e.getMessage());
        }

    }

    @Override
    public CompanyUser checkPreDeleteUser() {
        User currentUser = userService.getCurrentUser();
        CompanyUser companyUser = selectOne(new EntityWrapper<CompanyUser>()
                .eq("user_id", currentUser.getId())
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                .eq("pre_deleted", 1));
        if(Objects.nonNull(companyUser)){
            return companyUser;
        }
        return null;
    }
}
