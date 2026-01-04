package com.gizwits.lease.leasecar.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.sys.entity.SysUserExt;
import com.gizwits.boot.sys.service.SysUserExtService;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.app.utils.LeaseUtil;
import com.gizwits.lease.company.entity.CompanyUser;
import com.gizwits.lease.company.service.CompanyUserService;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.*;
import com.gizwits.lease.enums.CapitalFlowType;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.fee.entity.FeeStandard;
import com.gizwits.lease.fee.entity.FeeStandardPromotion;
import com.gizwits.lease.fee.service.FeeStandardPromotionService;
import com.gizwits.lease.fee.service.FeeStandardService;
import com.gizwits.lease.flow.service.AgentBillDetailService;
import com.gizwits.lease.leasecar.dao.*;
import com.gizwits.lease.leasecar.dto.BindCarDTO;
import com.gizwits.lease.leasecar.dto.CreateLeaseCarOrderDTO;
import com.gizwits.lease.leasecar.dto.GetLeaseCarSetMealDTO;
import com.gizwits.lease.leasecar.entity.*;
import com.gizwits.lease.leasecar.service.LeaseCarService;
import com.gizwits.lease.leasecar.vo.LeaseCarContractVO;
import com.gizwits.lease.leasecar.vo.LeaseCarModelVO;
import com.gizwits.lease.leasecar.vo.LeaseCarShopSiteVO;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.product.entity.Product;
import com.gizwits.lease.product.service.ProductService;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.util.DateForFeeUtil;
import com.gizwits.lease.util.SpecialProduct;
import com.gizwits.lease.wallet.entity.UserWalletChargeOrder;
import com.gizwits.lease.wallet.entity.UserWalletUseRecord;
import com.gizwits.lease.wallet.service.UserWalletChargeOrderService;
import com.gizwits.lease.wallet.service.UserWalletUseRecordService;
import org.apache.commons.collections.CollectionUtils;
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
 * 车电租赁
 *
 * @author Bruce
 * @email tiancaiboshuai@163.com
 * @date 2020-08-07 11:06:59
 */
@Service
public class LeaseCarServiceImpl implements LeaseCarService {

    private Logger logger = LoggerFactory.getLogger(LeaseCarServiceImpl.class);

    @Autowired
    private LeaseCarContractDao leaseCarContractDao;

    @Autowired
    private LeaseCarModelDao leaseCarModelDao;

    @Autowired
    private LeaseCarOrderDao leaseCarOrderDao;

    @Autowired
    private LeaseCarShopDao leaseCarShopDao;

    @Autowired
    private LeaseCarShopSiteDao leaseCarShopSiteDao;

    @Autowired
    private LeaseCarStockDao leaseCarStockDao;

    @Autowired
    private UserService userService;

    @Autowired
    private CompanyUserService companyUserService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private FeeStandardService feeStandardService;

    @Autowired
    private FeeStandardPromotionService feeStandardPromotionService;

    @Autowired
    private UserWalletChargeOrderService userWalletChargeOrderService;

    @Autowired
    private ProductService productService;

    @Autowired
    private SysUserExtService sysUserExtService;

    @Autowired
    private UserWalletUseRecordService userWalletUseRecordService;

    @Autowired
    private AgentBillDetailService agentBillDetailService;

    @Autowired
    private TimePackageOrderService timePackageOrderService;

    /** 固定租一个月多少天 */
    private static final Integer days = 31;

    /**
     * 根据所属城市 获取车电套餐信息
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/08/07 15:05
     * @param dto
     * @return java.lang.String
     **/
    public String getLeaseCarSetMeal(GetLeaseCarSetMealDTO dto){
        String logPrefix = "###getLeaseCarSetMeal 根据所属城市 获取车电套餐信息 ";
        logger.info("{} 入参 dto = {}", logPrefix, JSONObject.toJSONString(dto));
        this.checkUser(logPrefix);

        String result = "";
        BigDecimal minRent = leaseCarModelDao.queryMinRent(dto);
        BigDecimal maxRent = leaseCarModelDao.queryMaxRent(dto);
        if( minRent.doubleValue() == maxRent.doubleValue() ){
            if(minRent.doubleValue() > 0){
                result = minRent.setScale(2, BigDecimal.ROUND_HALF_UP).toPlainString();
            }else{
                result = null;
            }
        }else{
            result = minRent.setScale(2, BigDecimal.ROUND_HALF_UP).toPlainString() +","+
                    maxRent.setScale(2, BigDecimal.ROUND_HALF_UP).toPlainString();
        }

        logger.info("{} 出参 result = {}", logPrefix, result);
        return result;
    }


    /**
     * 根据所属城市 获取车电套餐列表
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/08/07 16:07
     * @param dto
     * @return java.util.List<com.gizwits.lease.leasecar.vo.LeaseCarModelVO>
     **/
    public List<LeaseCarModelVO> queryLeaseCarDetailsList(GetLeaseCarSetMealDTO dto){
        String logPrefix = "###queryLeaseCarDetailsList 根据所属城市 获取车电套餐列表 ";
        logger.info("{} 入参 dto = {}", logPrefix, JSONObject.toJSONString(dto));
        this.checkUser(logPrefix);
        return leaseCarModelDao.queryLeaseCarDetailsList(dto);
    }


    /**
     * 获取车辆详情
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/08/07 17:09
     * @param carId
     * @return com.gizwits.lease.leasecar.vo.LeaseCarModelVO
     **/
    public LeaseCarModelVO queryLeaseCarDetails(Integer carId){
        String logPrefix = "###queryLeaseCarDetails 根据所属城市 获取车电套餐列表 ";
        logger.info("{} 入参 id = {}", logPrefix, carId);
        this.checkUser(logPrefix);

        LeaseCarModelVO vo = leaseCarModelDao.queryLeaseCarDetailsById(carId);
        if(vo == null || vo.getStatus() != 0 ){
            LeaseException.throwSystemException(LeaseExceEnums.LEASE_CAR_BUSINESS_ERROR.getCode(), "车辆不存在或已下架");
        }

        //获取月卡价格
        BigDecimal timePackageAmount = this.getTimePackageAmount(vo.getCity());
        vo.setTimePackageAmount(timePackageAmount);

        //获取当前城市商家可用的提货点
        List<LeaseCarShopSiteVO> shopSiteList = leaseCarShopSiteDao.queryShopSiteList(vo.getShopId(), vo.getProvince(), vo.getCity());
        vo.setShopSiteList(shopSiteList);
        return vo;
    }


    /**
     * 获取我的租约信息
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/08/11 15:09
     * @return com.gizwits.lease.leasecar.vo.LeaseCarContractVO
     **/
    public LeaseCarContractVO getMyLeaseCarContract(){
        String logPrefix = "###getMyLeaseCarContract 获取我的租约信息 ";
        logger.info("{} 无参 ", logPrefix);
        this.checkUser(logPrefix);
        User currentUser = userService.getCurrentUser();

        LeaseCarContractVO vo = new LeaseCarContractVO();

        EntityWrapper<LeaseCarContract> contractEntityWrapper = new EntityWrapper<>();
        contractEntityWrapper.eq("user_id", currentUser.getId());
        contractEntityWrapper.eq("is_deleted", 0);
        contractEntityWrapper.orderBy("ctime", false);
        List<LeaseCarContract> leaseCarContractList = leaseCarContractDao.selectList(contractEntityWrapper);
        if(CollectionUtils.isNotEmpty(leaseCarContractList)){
            LeaseCarContract contract = leaseCarContractList.get(0);
            BeanUtils.copyProperties(contract, vo);

            //填充站点信息
            LeaseCarShopSiteVO leaseCarShopSiteVO = leaseCarShopSiteDao.queryShopSiteById(contract.getSiteId());
            vo.setSiteInfo(leaseCarShopSiteVO);

            //填充车辆详情
            LeaseCarModelVO leaseCarModelVO = leaseCarModelDao.queryLeaseCarDetailsById(contract.getCarId());
            //获取月卡价格
            BigDecimal timePackageAmount = this.getTimePackageAmount(leaseCarModelVO.getCity());
            leaseCarModelVO.setTimePackageAmount(timePackageAmount);

            //获取原订单中的租金
            LeaseCarOrder leaseCarOrder = leaseCarOrderDao.selectById(contract.getLastOrderNo());
            if(leaseCarOrder == null){
                LeaseException.throwSystemException(LeaseExceEnums.LEASE_CAR_BUSINESS_ERROR.getCode(), "续费时获取原订单信息失败、请重试");
            }
            //确保续费时必须使用原订单中的租金价格、其它可以不用变、因为续费时只需要关注租金的价格
            leaseCarModelVO.setRent(leaseCarOrder.getRent());

            vo.setCarModelInfo(leaseCarModelVO);

            if(StringUtils.isNotEmpty(vo.getStartDate())){
                StringBuffer startDate = new StringBuffer(vo.getStartDate());
                startDate.replace(4, 4, "-");
                startDate.replace(7, 7, "-");
                vo.setStartDate(startDate.toString());
            }
            if(StringUtils.isNotEmpty(vo.getEndDate())){
                StringBuffer endDate = new StringBuffer(vo.getEndDate());
                endDate.replace(4, 4, "-");
                endDate.replace(7, 7, "-");
                vo.setEndDate(endDate.toString());
            }

        }
        return vo;
    }

    /**
     * 检查当前用户的车电租赁状态
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/08/13 19:33
     * @return int 0=无车电租赁、1=有车电租赁、2=有车电租赁、且已逾期
     **/
    public int checkLeaseCarContractStatus(){
        String logPrefix = "###checkLeaseCarContractStatus 检查当前用户的车电租赁状态 ";
        logger.info("{} 无参 ", logPrefix);
        int result = 0;
        try {
            this.checkUser(logPrefix);
        } catch (Exception e) {
            //返回 -1 表示不能使用该服务
            return -1;
        }
        try {
            User currentUser = userService.getCurrentUser();

            EntityWrapper<LeaseCarContract> contractEntityWrapper = new EntityWrapper<>();
            contractEntityWrapper.eq("user_id", currentUser.getId());
            contractEntityWrapper.eq("is_deleted", 0);
            contractEntityWrapper.orderBy("ctime", false);
            List<LeaseCarContract> leaseCarContractList = leaseCarContractDao.selectList(contractEntityWrapper);
            if(CollectionUtils.isNotEmpty(leaseCarContractList)){
                LeaseCarContract contract = leaseCarContractList.get(0);

                //状态（0:待绑定车辆、 1:服务中、 2：租约结束、3、已退款）默认0
                if( contract.getStatus() == 0 || contract.getStatus() == 1 ){
                    //有租赁关系
                    result = 1;
                }

                if(result == 1 && contract.getOverdueDays() > 0){
                    //有租赁关系、且已逾期
                    result = 2;
                }
            }
        } catch (Exception e) {
            logger.error("{} 异常",logPrefix, e);
        }
        logger.info("{} 出参 result（0=无车电租赁、1=有车电租赁、2=有车电租赁、且已逾期） = {}", logPrefix, result);
        return result;
    }



    /**
     * 创建租车订单【返回订单号】
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/08/10 11:01
     * @param dto
     * @return java.lang.String
     **/
    @Transactional(rollbackFor = Exception.class)
    public String createLeaseCarOrder(CreateLeaseCarOrderDTO dto){
        String logPrefix = "###createLeaseCarOrder 创建租车订单 ";
        logger.info("{} 入参 dto = {}", logPrefix, JSONObject.toJSONString(dto));
        this.checkUser(logPrefix);
        User currentUser = userService.getCurrentUser();

        //订单类型（0=首租、1=续租）
        if(dto.getOrderType() != 0 && dto.getOrderType() != 1){
            LeaseException.throwSystemException(LeaseExceEnums.LEASE_CAR_BUSINESS_ERROR.getCode(), "订单类型错误");
        }

        if(dto.getOrderType() == 1){
            if(StringUtils.isEmpty(dto.getCarNo())){
                LeaseException.throwSystemException(LeaseExceEnums.LEASE_CAR_BUSINESS_ERROR.getCode(), "续租时、车架号不能为空");
            }
        }

        //加锁
        String lockId = redisService.generateLockId(CreateLeaseCarOrderDTO.class, currentUser.getId());
        boolean isLock = redisService.lock(lockId,true,3,1);
        if(!isLock) {
            logger.error("{} 创建订单时  操作过快，获取锁失败 redisId = {}", logPrefix, lockId);
            LeaseException.throwSystemException(LeaseExceEnums.LEASE_CAR_BUSINESS_ERROR.getCode(), "操作过快、请稍后重试");
        }

        //续租时、必须存在之前的租赁合同
        LeaseCarContract contract = null;

        EntityWrapper<LeaseCarContract> contractEntityWrapper = new EntityWrapper<>();
        contractEntityWrapper.eq("user_id", currentUser.getId());
        //状态（0:待绑定车辆、 1:服务中、 2：租约结束、3、已退款）默认0
        contractEntityWrapper.in("status", new Integer[]{0, 1});
        contractEntityWrapper.eq("is_deleted", 0);
        contractEntityWrapper.orderBy("ctime", false);
        List<LeaseCarContract> leaseCarContractList = leaseCarContractDao.selectList(contractEntityWrapper);
        if(CollectionUtils.isNotEmpty(leaseCarContractList)){
            //已存在租约
            LeaseCarContract leaseCarContract = leaseCarContractList.get(0);
            //订单类型（0=首租、1=续租）
            if(dto.getOrderType() == 0){
                //首租不可存在 服务中 的租约
                LeaseException.throwSystemException(LeaseExceEnums.LEASE_CAR_BUSINESS_ERROR.getCode(), "当前用户已存在车电租约、不可下单");
            }else{
                //续费
                if( !dto.getCarNo().equals(leaseCarContract.getCarNo()) ){
                    LeaseException.throwSystemException(LeaseExceEnums.LEASE_CAR_BUSINESS_ERROR.getCode(), "续费订单的车架号与租约不符");
                }
                contract = leaseCarContract;
                if(leaseCarContract.getStatus() != 1){
                    LeaseException.throwSystemException(LeaseExceEnums.LEASE_CAR_BUSINESS_ERROR.getCode(), "订单续费时、必须先绑定车辆");
                }
            }
        }else{
            if(dto.getOrderType() == 1){
                LeaseException.throwSystemException(LeaseExceEnums.LEASE_CAR_BUSINESS_ERROR.getCode(), "租赁合同不存在、不可续费");
            }
        }

        //校验商户
        LeaseCarShop leaseCarShop = leaseCarShopDao.selectById(dto.getShopId());
        if(leaseCarShop == null || leaseCarShop.getIsDeleted() != 0){
            LeaseException.throwSystemException(LeaseExceEnums.LEASE_CAR_BUSINESS_ERROR.getCode(), "当前商户不存在、请重新选择商户");
        }

        //校验站点
        LeaseCarShopSite leaseCarShopSite = leaseCarShopSiteDao.selectById(dto.getSiteId());
        if(leaseCarShopSite == null || leaseCarShopSite.getIsDeleted() != 0){
            LeaseException.throwSystemException(LeaseExceEnums.LEASE_CAR_BUSINESS_ERROR.getCode(), "所选站点不存在、请重新选择站点");
        }
        if( !leaseCarShopSite.getShopId().equals(dto.getShopId()) ){
            LeaseException.throwSystemException(LeaseExceEnums.LEASE_CAR_BUSINESS_ERROR.getCode(), "所选站点不属于当前商户、请重新选择站点");
        }

        //校验车辆型号
        LeaseCarModel leaseCarModel = leaseCarModelDao.selectById(dto.getCarId());
        if(leaseCarModel == null || leaseCarModel.getIsDeleted() != 0){
            LeaseException.throwSystemException(LeaseExceEnums.LEASE_CAR_BUSINESS_ERROR.getCode(), "所选车辆不存在、请重新选择");
        }
        if(!leaseCarModel.getCity().startsWith(dto.getCity())){
            LeaseException.throwSystemException(LeaseExceEnums.LEASE_CAR_BUSINESS_ERROR.getCode(), "所选商家车辆并没有开通"+dto.getCity()+"业务");
        }

        //租金
        BigDecimal rent;

        //逾期金额
        BigDecimal overdueAmount = BigDecimal.ZERO;
        //逾期天数
        Integer overdueDays = 0;

        //押金
        BigDecimal deposit = BigDecimal.ZERO;

        if(dto.getOrderType() == 0){
            /** 首租订单 */

            if(leaseCarShop.getStatus() != 0){
                //商户已注销
                LeaseException.throwSystemException(LeaseExceEnums.LEASE_CAR_BUSINESS_ERROR.getCode(), "当前商户已注销、请重新选择");
            }

            if(leaseCarShopSite.getStatus() != 0){
                //站点已注销
                LeaseException.throwSystemException(LeaseExceEnums.LEASE_CAR_BUSINESS_ERROR.getCode(), "所选站点已注销、请重新选择");
            }

            if(leaseCarModel.getStatus() != 0){
                //车辆已下架
                LeaseException.throwSystemException(LeaseExceEnums.LEASE_CAR_BUSINESS_ERROR.getCode(), "所选车辆已下架、请重新选择");
            }

            //检查车辆库存
            EntityWrapper<LeaseCarStock> leaseCarStockWrapper = new EntityWrapper<>();
            leaseCarStockWrapper.eq("car_id", dto.getCarId());
            //状态（0=在库，1=已租，2=已售, 3=下架）默认0
            leaseCarStockWrapper.eq("status", 0);
            leaseCarStockWrapper.eq("is_deleted", 0);
            Integer stockCount = leaseCarStockDao.selectCount(leaseCarStockWrapper);
            if(stockCount < 1){
                LeaseException.throwSystemException(LeaseExceEnums.LEASE_CAR_BUSINESS_ERROR.getCode(), "所选车辆库存不足、请选择其它车辆");
            }

            //租金
            rent = leaseCarModel.getRent();

            //押金
            deposit = leaseCarModel.getDeposit();

        }else{
            /** 续费订单 */

            if(contract.getOverdueDays()!=null && contract.getOverdueDays().doubleValue() > 0){
                //有逾期金额
                overdueDays = contract.getOverdueDays();
                overdueAmount = contract.getOverdueAmount();
            }

            //续费时、使用原订单中的租金
            LeaseCarOrder leaseCarOrder = leaseCarOrderDao.selectById(contract.getLastOrderNo());
            if(leaseCarOrder == null){
                LeaseException.throwSystemException(LeaseExceEnums.LEASE_CAR_BUSINESS_ERROR.getCode(), "续费时获取原订单信息失败、请重试");
            }

            //租金
            rent = leaseCarOrder.getRent();

        }

        //月卡金额
        BigDecimal timePackageAmount = this.getTimePackageAmount(dto.getCity());

        //订单总价（租金 + 押金 + 月卡 + 逾期金额）
        BigDecimal payAmount = rent.add(deposit).add(timePackageAmount).add(overdueAmount);

        //创建 钱包充值 订单
        UserWalletChargeOrder userWalletChargeOrder = new UserWalletChargeOrder();
        //TODO 该订单号会同时作为 lease_car_order、time_package_order 的订单号
        String userWalletChargeOrderNo = LeaseUtil.generateOrderNo(TradeOrderType.LEASE_CAR.getCode());
        userWalletChargeOrder.setChargeOrderNo(userWalletChargeOrderNo);
        userWalletChargeOrder.setWalletType(WalletEnum.LEASECAR_SERVICE.getCode());
        userWalletChargeOrder.setWalletName(WalletEnum.LEASECAR_SERVICE.getName());
        userWalletChargeOrder.setCtime(new Date());
        userWalletChargeOrder.setUsername(currentUser.getNickname());
        userWalletChargeOrder.setUserId(currentUser.getId());
        userWalletChargeOrder.setStatus(UserWalletChargeOrderType.INIT.getCode());//创建订单
        userWalletChargeOrder.setFee(payAmount.doubleValue());//支付金额
        userWalletChargeOrder.setProvince(dto.getProvince());
        userWalletChargeOrder.setCity(dto.getCity());
        //能否退款，默认为1 true 可退款，不可退款标识为 0 false
        userWalletChargeOrder.setIsrefund(false);

        //保存充值订单
        boolean insert = userWalletChargeOrder.insert();
        if(!insert){
            LeaseException.throwSystemException(LeaseExceEnums.LEASE_CAR_BUSINESS_ERROR.getCode(), "创建钱包充值订单失败，请稍后重试");
        }

        //生成车电订单
        LeaseCarOrder order  = new LeaseCarOrder();
        order.setOrderNo(userWalletChargeOrderNo);
        order.setOrderType(dto.getOrderType());
        order.setShopId(dto.getShopId());
        order.setSiteId(dto.getSiteId());
        order.setCarId(dto.getCarId());
        order.setUserId(currentUser.getId());
        order.setPayAmount(payAmount);
        order.setRent(rent);
        order.setDeposit(deposit);
        order.setOverdueDays(overdueDays);
        order.setOverdueAmount(overdueAmount);
        order.setTimePackageAmount(timePackageAmount);
        order.setProvince(dto.getProvince());
        order.setCity(dto.getCity());
        order.setLeaseNum(dto.getLeaseNum());
        order.setDays( dto.getLeaseNum() * days );
        //暂时只有自提
        order.setDeliveryType(dto.getDeliveryType());
        order.setCtime(new Date());
        order.setUtime(new Date());
        //状态（0:创建 1:支付中 2:支付成功 3:支付失败 4:已退款）默认0
        order.setStatus(0);
        order.setIsDeleted(0);

        Integer insertOrder = leaseCarOrderDao.insert(order);
        if(insertOrder < 1){
            LeaseException.throwSystemException(LeaseExceEnums.LEASE_CAR_BUSINESS_ERROR.getCode(), "创建车电租赁订单失败，请稍后重试");
        }

        logger.info("{} 出参 userWalletChargeOrderNo = {}", logPrefix, userWalletChargeOrderNo);
        return userWalletChargeOrderNo;
    }


    /**
     * 第三方预支付 by 微信 支付宝
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/08/11 09:53
     * @param userWalletChargeOrderNo
     * @param payType
     * @return java.util.Map<java.lang.String,java.lang.Object>
     **/
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> prePay(String userWalletChargeOrderNo, Integer payType) {
        String logPrefix = "###prePay 车电租赁 第三方预支付 by 微信 支付宝 ";
        logger.info("{} 入参 userWalletChargeOrderNo = {}, payType = {}", logPrefix, userWalletChargeOrderNo, payType);

        //加锁
        String lockId= redisService.generateLockId(LeaseCarOrder.class,userWalletChargeOrderNo + "_" + payType);
        boolean isLock = redisService.lock(lockId,true,3,1);
        if(!isLock) {
            logger.error("{}  操作过快，获取锁失败：{}", logPrefix, lockId);
            LeaseException.throwSystemException(LeaseExceEnums.LEASE_CAR_BUSINESS_ERROR.getCode(), "操作过快，请稍后重试");
        }

        UserWalletChargeOrder userWalletChargeOrder = userWalletChargeOrderService.selectById(userWalletChargeOrderNo);

        if (userWalletChargeOrder == null) {
            LeaseException.throwSystemException(LeaseExceEnums.LEASE_CAR_BUSINESS_ERROR.getCode(), "订单不存在");
        }

        Product product = productService.selectOne(new EntityWrapper<Product>()
                .eq("gizwits_product_key", SpecialProduct.BOLIWEI_CABINET_PK)
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
        SysUserExt sysUserExt = sysUserExtService.selectById(product.getManufacturerId());
        sysUserExt.setWxPayBody("车电租赁");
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
        map.put("subject", TradeOrderType.LEASE_CAR.getName());
        map.put("body", "骑士换电-车电租赁");

        //更新 用户充值订单
        UserWalletChargeOrder forUpdate = new UserWalletChargeOrder();
        forUpdate.setChargeOrderNo(userWalletChargeOrder.getChargeOrderNo());
        forUpdate.setPayType(payType);
        forUpdate.setStatus(OrderStatus.PAYING.getCode());
        forUpdate.setUtime(new Date());
        forUpdate.setIsrefund(userWalletChargeOrder.getIsrefund());
        forUpdate.setRemake("车电租赁");
        boolean updateChargeOrderResult = userWalletChargeOrderService.updateById(forUpdate);
        if(!updateChargeOrderResult){
            LeaseException.throwSystemException(LeaseExceEnums.LEASE_CAR_BUSINESS_ERROR.getCode(), "更新用户充值订单状态失败，请稍后重试");
        }

        //更新 车电订单
        LeaseCarOrder leaseCarOrder = leaseCarOrderDao.selectById(userWalletChargeOrderNo);
        if(leaseCarOrder == null){
            LeaseException.throwSystemException(LeaseExceEnums.LEASE_CAR_BUSINESS_ERROR.getCode(), "车电租赁订单不存在，请稍后重试");
        }
        //状态（0:创建 1:支付中 2:支付成功 3:支付失败 4:已退款）默认0
        leaseCarOrder.setStatus(1);
        leaseCarOrder.setUtime(new Date());
        Integer updateLeaseCarOrderResult = leaseCarOrderDao.updateById(leaseCarOrder);
        if(updateLeaseCarOrderResult < 1){
            LeaseException.throwSystemException(LeaseExceEnums.LEASE_CAR_BUSINESS_ERROR.getCode(), "更新车电租赁订单状态失败，请稍后重试");
        }

        logger.info("{} 出参 map = {}", logPrefix, JSONObject.toJSONString(map));
        return map;
    }


    /**
     * 车电租赁 第三方支付回调通知
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/08/11 11:05
     * @param userWalletChargeOrderNo
     * @param tradeNo
     * @param notifySource
     * @return boolean
     **/
    public boolean payNotify(String userWalletChargeOrderNo, String tradeNo, String notifySource){
        String logPrefix = "###payNotify 车电租赁 第三方支付回调通知 by 微信 支付宝 ";
        logger.info("{} 入参 userWalletChargeOrderNo = {}, tradeNo = {}, notifySource = {}", logPrefix, userWalletChargeOrderNo, tradeNo, notifySource);

        //加锁  防止重复通知
        String lockId= redisService.generateLockId(LeaseCarOrder.class,userWalletChargeOrderNo + "_" + notifySource);
        boolean isLock = redisService.lock(lockId,true,1,1);
        if(!isLock) {
            logger.error("{}  重复通知，获取锁失败：{}", logPrefix, lockId);
            return Boolean.FALSE;
        }

        //更新 用户充值订单
        UserWalletChargeOrder userWalletChargeOrder = userWalletChargeOrderService.selectById(userWalletChargeOrderNo);
        if(userWalletChargeOrder == null) {
            logger.error("{}  用户充值订单不存在  userWalletChargeOrderNo = {}", logPrefix, userWalletChargeOrderNo);
            return Boolean.FALSE;
        }
        UserWalletChargeOrder userWalletChargeOrderUpdate = new UserWalletChargeOrder();
        userWalletChargeOrderUpdate.setChargeOrderNo(userWalletChargeOrder.getChargeOrderNo());
        userWalletChargeOrderUpdate.setStatus(UserWalletChargeOrderType.FINISH.getCode());
        userWalletChargeOrderUpdate.setPayTime(new Date());
        userWalletChargeOrderUpdate.setUtime(new Date());
        boolean updateChargeOrderResult =  userWalletChargeOrderService.updateById(userWalletChargeOrderUpdate);
        if(!updateChargeOrderResult){
            logger.error("{} 更新用户充值订单失败  userWalletChargeOrderNo = {}", logPrefix, userWalletChargeOrderNo);
            return Boolean.FALSE;
        }

        //插入 用户钱包操作记录
        UserWalletUseRecord userWalletUseRecord = new UserWalletUseRecord();
        userWalletUseRecord.setCtime(new Date());
        userWalletUseRecord.setUtime(new Date());
        userWalletUseRecord.setUsername(userWalletChargeOrder.getUsername());
        userWalletUseRecord.setUserId(userWalletChargeOrder.getUserId());
        userWalletUseRecord.setWalletType(WalletEnum.LEASECAR_SERVICE.getCode());
        userWalletUseRecord.setWalletName(WalletEnum.LEASECAR_SERVICE.getName());
        userWalletUseRecord.setOperationType(UserWalletUseEnum.LEASECAR_SERVICE.getCode());
        userWalletUseRecord.setTradeNo(tradeNo);
        userWalletUseRecord.setFee(userWalletChargeOrder.getFee());
        userWalletUseRecord.setBalance(0d);
        boolean addUserWalletUseRecordResult = userWalletUseRecordService.insert(userWalletUseRecord);
        if(!addUserWalletUseRecordResult){
            logger.error("{} 插入用户钱包操作记录失败  userWalletChargeOrderNo = {}", logPrefix, userWalletChargeOrderNo);
            return Boolean.FALSE;
        }

        //更新 车电租赁 订单
        LeaseCarOrder leaseCarOrder = leaseCarOrderDao.selectById(userWalletChargeOrderNo);
        if(leaseCarOrder == null){
            logger.error("{} 车电租赁订单状态不存在  userWalletChargeOrderNo = {}", logPrefix, userWalletChargeOrderNo);
            return Boolean.FALSE;
        }
        //状态（0:创建 1:支付中 2:支付成功 3:支付失败 4:已退款）默认0
        leaseCarOrder.setStatus(2);
        leaseCarOrder.setUtime(new Date());
        Integer updateLeaseCarOrderResult = leaseCarOrderDao.updateById(leaseCarOrder);
        if(updateLeaseCarOrderResult < 1){
            logger.error("{} 更新车电租赁订单状态失败  userWalletChargeOrderNo = {}", logPrefix, userWalletChargeOrderNo);
            return Boolean.FALSE;
        }

        try {
            //添加流水记录
            DateForFeeUtil.createFlow(2,1,1,1,
                    new BigDecimal(0),new BigDecimal(userWalletChargeOrder.getFee()),userWalletChargeOrder.getUserId(),
                    CapitalFlowType.LEASECAR_SERVICE.getCode(),false,1);
        } catch (Exception e) {
            logger.error(logPrefix + " 添加流水记录异常  userWalletChargeOrderNo = "+userWalletChargeOrderNo, e);
        }

        try {
            //如果是代理商用户，添加一条账单记录（月卡购买，退款，都会添加）
            agentBillDetailService.addAgentBill(userWalletChargeOrder);
        } catch (Exception e) {
            logger.error(logPrefix + " 添加代理商账单异常  userWalletChargeOrderNo = "+userWalletChargeOrderNo, e);
        }


        //管理租约合同
        LeaseCarContract contract = new LeaseCarContract();

        //租赁时长
        Integer leaseDays = leaseCarOrder.getLeaseNum() * days;

        //订单类型（0=首租、1=续租）
        if(leaseCarOrder.getOrderType() == 1){
            /** 续费订单 */

            //创建月卡
            this.createTimePackageOrder(
                    userWalletChargeOrder, leaseCarOrder.getTimePackageAmount(), leaseDays);

            //获取已有合约（必须是已绑定车辆的、正常情况 未绑定车辆的续费订单是进不来这里的）
            contract.setUserId(leaseCarOrder.getUserId());
            contract.setShopId(leaseCarOrder.getShopId());
            //状态（0:待绑定车辆、 1:服务中、 2：租约结束、3、已退款）默认0
            contract.setStatus(1);
            contract = leaseCarContractDao.selectOne(contract);
            if(contract == null){
                logger.error("{} 租约合同不存在、或已结束租赁关系  userid = {}， ShopId = {}",
                        logPrefix, leaseCarOrder.getUserId(), leaseCarOrder.getShopId());
                return Boolean.FALSE;
            }

            //延长合约时限
            String endDate8 = contract.getEndDate();
            //逾期天数
            int overdueDays = contract.getOverdueDays();
            if(StringUtils.isNotEmpty(endDate8)){
                try {
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
                    Date endDate = sdf.parse(endDate8);
                    Calendar calendar = Calendar.getInstance();
                    calendar.setTime(endDate);
                    //续费天数 + 已逾期天数 = 新的结束日期
                    calendar.add(Calendar.DATE, (leaseDays + overdueDays));
                    //新的结束日期
                    String newEndDate8 = sdf.format(calendar.getTime());
                    contract.setEndDate(newEndDate8);
                } catch (Exception e) {
                    logger.error("{} 延长合约时限时、转换时间异常  contractNo = {}",
                            logPrefix, contract.getContractNo());
                    return Boolean.FALSE;
                }
            }
            //记录最后一笔订单ID
            contract.setLastOrderNo(userWalletChargeOrderNo);
            //增加租约天数
            contract.setLeaseNum(contract.getLeaseNum() + leaseCarOrder.getLeaseNum());
            contract.setDays(contract.getDays() + leaseDays + overdueDays);
            //清空逾期
            contract.setOverdueDays(0);
            contract.setOverdueAmount(BigDecimal.ZERO);
            contract.setUtime(new Date());

            //更新合同
            leaseCarContractDao.updateById(contract);

        }else{
            /** 首租订单 */

            //创建合同
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmssSSS");
            int random4 = (int) (Math.random() * 9000.0D) + 1000;
            String contractNo = sdf.format(new Date()) + "" + random4;
            contract.setContractNo(contractNo);
            contract.setUserId(leaseCarOrder.getUserId());
            contract.setShopId(leaseCarOrder.getShopId());
            contract.setSiteId(leaseCarOrder.getSiteId());
            contract.setCarId(leaseCarOrder.getCarId());
            contract.setLeaseNum(leaseCarOrder.getLeaseNum());
            contract.setDays(leaseDays);
            contract.setOverdueDays(0);
            contract.setOverdueAmount(BigDecimal.ZERO);
            //记录最后一笔订单ID
            contract.setLastOrderNo(userWalletChargeOrderNo);
            contract.setCtime(new Date());
            contract.setUtime(new Date());
            //状态（0:待绑定车辆、 1:服务中、 2：租约结束、3、已退款）默认0
            contract.setStatus(0);
            contract.setIsDeleted(0);

            //插入合同
            leaseCarContractDao.insert(contract);

            //TODO 月卡、首租的放在绑定车辆时创建
        }

        return Boolean.TRUE;
    }


    /**
     * 绑定车辆（临时过渡接口）
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/08/11 16:00
     * @param dto
     * @return java.lang.String
     **/
    @Transactional(rollbackFor = Exception.class)
    public String bindCar(BindCarDTO dto){
        String logPrefix = "###bindCar 绑定车辆（临时过渡接口） ";
        logger.info("{} 入参 dto = {}", logPrefix, JSONObject.toJSONString(dto));

        //生成系统密码
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        Date curDatTime = new Date();
        String curDate = sdf.format(curDatTime);
        String sysPwd = "qshd@"+curDate;

        if(!dto.getPwd().equals(sysPwd)){
            LeaseException.throwSystemException(LeaseExceEnums.LEASE_CAR_BUSINESS_ERROR.getCode(), "密码错误");
        }

        if(StringUtils.isNotEmpty(dto.getContractFiles())){
            if(dto.getContractFiles().indexOf("，") > -1){
                LeaseException.throwSystemException(LeaseExceEnums.LEASE_CAR_BUSINESS_ERROR.getCode(), "合同附件url中包含了中文逗号");
            }
        }

        //加锁
        String lockId= redisService.generateLockId(BindCarDTO.class,dto.getUserId());
        boolean isLock = redisService.lock(lockId,true,5,1);
        if(!isLock) {
            LeaseException.throwSystemException(LeaseExceEnums.LEASE_CAR_BUSINESS_ERROR.getCode(), "操作太快、请稍后重试");
        }

        //获取合同
        EntityWrapper<LeaseCarContract> leaseCarContractWrapper = new EntityWrapper<>();
        leaseCarContractWrapper.eq("user_id", dto.getUserId());
        leaseCarContractWrapper.eq("status", 0);
        List<LeaseCarContract> contractList = leaseCarContractDao.selectList(leaseCarContractWrapper);
        if(CollectionUtils.isEmpty(contractList)){
            LeaseException.throwSystemException(LeaseExceEnums.LEASE_CAR_BUSINESS_ERROR.getCode(), "当前用户不存在“待绑定车辆”的租赁合同、请检查用户ID是否正确");
        }
        if(contractList.size() > 1){
            LeaseException.throwSystemException(LeaseExceEnums.LEASE_CAR_BUSINESS_ERROR.getCode(), "当前用户存在多个未绑定的合同、请处理");
        }
        LeaseCarContract contract = contractList.get(0);

        //获取车辆库存信息
        LeaseCarStock stock = new LeaseCarStock();
        stock.setCarId(contract.getCarId());
        stock.setCarNo(dto.getCarNo());
        stock = leaseCarStockDao.selectOne(stock);
        if(stock == null){
            LeaseException.throwSystemException(LeaseExceEnums.LEASE_CAR_BUSINESS_ERROR.getCode(), "车辆不存在");
        }
        //状态（0=在库，1=已租，2=已售, 3=下架）默认0
        if(stock.getStatus() != 0){
            LeaseException.throwSystemException(LeaseExceEnums.LEASE_CAR_BUSINESS_ERROR.getCode(), "车辆状态为非“在库”状态");
        }

        //更新库存
        stock.setStatus(1);
        stock.setUtime(new Date());
        stock.setUserId(contract.getUserId());
        Integer updateStockResult = leaseCarStockDao.updateById(stock);
        if(updateStockResult < 1){
            LeaseException.throwSystemException(LeaseExceEnums.LEASE_CAR_BUSINESS_ERROR.getCode(), "更新库存失败");
        }

        //计算合同结束日期
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(curDatTime);
        calendar.add(Calendar.DATE, (contract.getDays() - 1));

        contract.setStartDate(curDate);
        contract.setEndDate(sdf.format(calendar.getTime()));
        contract.setCarNo(dto.getCarNo());
        contract.setCarLicense(dto.getCarLicense());
        contract.setContractFiles(dto.getContractFiles());
        contract.setUtime(new Date());
        contract.setStatus(1);

        //更新合同
        Integer updateContractResult = leaseCarContractDao.updateById(contract);
        if(updateContractResult < 1){
            LeaseException.throwSystemException(LeaseExceEnums.LEASE_CAR_BUSINESS_ERROR.getCode(), "更新租赁合同失败");
        }

        //获取用户充值订单
        UserWalletChargeOrder userWalletChargeOrder = userWalletChargeOrderService.selectById(contract.getLastOrderNo());
        if(userWalletChargeOrder == null) {
            LeaseException.throwSystemException(LeaseExceEnums.LEASE_CAR_BUSINESS_ERROR.getCode(), "用户充值订单不存在");
        }
        //获取租赁订单
        LeaseCarOrder leaseCarOrder = leaseCarOrderDao.selectById(contract.getLastOrderNo());
        if(leaseCarOrder == null) {
            LeaseException.throwSystemException(LeaseExceEnums.LEASE_CAR_BUSINESS_ERROR.getCode(), "租赁订单不存在");
        }

        //创建月卡
        TimePackageOrder timePackageOrder = this.createTimePackageOrder(userWalletChargeOrder, leaseCarOrder.getTimePackageAmount(), leaseCarOrder.getDays());
        if(timePackageOrder==null){
            LeaseException.throwSystemException(LeaseExceEnums.LEASE_CAR_BUSINESS_ERROR.getCode(), "创建月卡失败");
        }
        logger.info("{} 绑定成功", logPrefix);
        return "绑定成功";
    }


    /**
     * 创建月卡
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/08/11 13:56
     * @param userWalletChargeOrder
     * @return void
     **/
    private TimePackageOrder createTimePackageOrder(UserWalletChargeOrder userWalletChargeOrder, BigDecimal timePackageFee, Integer packageNums){
        String logPrefix = "###createTimePackageOrder 创建月卡 ";
        TimePackageOrder timePackageOrder = null;
        try {
            logger.info("{} 入参 userWalletChargeOrderNo = {}, timePackageFee = {}, packageNums = {}",
                    logPrefix, userWalletChargeOrder.getChargeOrderNo(), timePackageFee.doubleValue(), packageNums);
            timePackageOrder = timePackageOrderService.createNewTimePackageCard(
                    userWalletChargeOrder.getChargeOrderNo(),
                    userWalletChargeOrder.getUserId(),
                    null,
                    timePackageFee,
                    packageNums,
                    "天",
                    userWalletChargeOrder.getProvince(),
                    userWalletChargeOrder.getCity(),
                    userWalletChargeOrder.getPayType(),
                    TimePackOrderFromType.SELFPAY.getType(),
                    "自费-车电租赁套餐",
                    userWalletChargeOrder.getIsrefund(),
                    OpenCityType.NOT_OPEN_CITY.getType(),
                    null,
                    TimePackOrderGiveType.NOT_GIVE.getType());

        } catch (Exception e) {
            logger.error(logPrefix+" 异常", e);
        }
        logger.info("{} 出参 timePackageOrder = {}", logPrefix, JSONObject.toJSONString(timePackageOrder));
        return timePackageOrder;
    }


    /**
     * 获取 当前城市 31天月卡金额
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/08/12 14:35
     * @param city
     * @return java.math.BigDecimal
     **/
    private BigDecimal getTimePackageAmount(String city){
        //月卡金额、获取当前城市的月卡配置
        FeeStandard feeStandard = feeStandardService.getFeeStandard(city);
        if(feeStandard==null){
            LeaseException.throwSystemException(LeaseExceEnums.LEASE_CAR_BUSINESS_ERROR.getCode(), "当前城市暂未开通车电业务");
        }
        //获取为31的月卡
        EntityWrapper<FeeStandardPromotion> feeStandardPromotionWrapper = new EntityWrapper<>();
        feeStandardPromotionWrapper.eq("fee_standard_id", feeStandard.getId());
        feeStandardPromotionWrapper.eq("num", 31);
        FeeStandardPromotion feeStandardPromotion = feeStandardPromotionService.selectOne(feeStandardPromotionWrapper);
        if(feeStandardPromotion == null || feeStandardPromotion.getFee() == null ){
            LeaseException.throwSystemException(LeaseExceEnums.LEASE_CAR_BUSINESS_ERROR.getCode(), "当前城市暂未配置月卡收费模式");
        }
        return feeStandardPromotion.getFee();
    }


    /**
     * 判断用户类型是否可用车电服务
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/08/07 16:26
     * @return void
     **/
    private void checkUser(String logPrefix){
        //是否开放所有用户使用车电业务(Y = 是， N = 否、只对企业用户开放)
        String openAllUser = SysConfigUtils.get(CommonSystemConfig.class).getLeaseCarOpenAllUser();
        if( !"Y".equals(openAllUser) ){
            //必须得是企业用户
            User currentUser = userService.getCurrentUser();

            EntityWrapper<CompanyUser> entityWrapper = new EntityWrapper<>();
            entityWrapper.eq("user_id", currentUser.getId());
            entityWrapper.eq("is_deleted", 0);
            int count = companyUserService.selectCount(entityWrapper);
            if( count == 0 ){
                logger.error("{} 此渠道只对企业用户开放  userId = {}", logPrefix, currentUser.getId());
                LeaseException.throwSystemException(LeaseExceEnums.LEASE_CAR_BUSINESS_ERROR.getCode(), "");
            }
        }
    }







}
