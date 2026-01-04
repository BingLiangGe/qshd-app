package com.gizwits.lease.company.service.impl;

import com.alibaba.druid.util.StringUtils;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.app.utils.LeaseUtil;
import com.gizwits.lease.company.dao.CompanyWalletUseRecordDao;
import com.gizwits.lease.company.dto.*;
import com.gizwits.lease.company.entity.Company;
import com.gizwits.lease.company.entity.CompanyWallet;
import com.gizwits.lease.company.entity.CompanyWalletChargeOrder;
import com.gizwits.lease.company.dao.CompanyWalletChargeOrderDao;
import com.gizwits.lease.company.entity.CompanyWalletUseRecord;
import com.gizwits.lease.company.service.CompanyService;
import com.gizwits.lease.company.service.CompanyWalletChargeOrderService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.company.service.CompanyWalletService;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.*;
import com.gizwits.lease.enums.DataType;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.util.PageUtil;
import com.gizwits.lease.wallet.entity.RechargeMoney;
import com.gizwits.lease.wallet.entity.UserWallet;
import com.gizwits.lease.wallet.entity.UserWalletChargeOrder;
import com.gizwits.lease.wallet.service.RechargeMoneyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 企业钱包充值提现表 服务实现类
 * </p>
 *
 * @author fuzball
 * @since 2018-09-03
 */
@Service
public class CompanyWalletChargeOrderServiceImpl extends ServiceImpl<CompanyWalletChargeOrderDao, CompanyWalletChargeOrder> implements CompanyWalletChargeOrderService {
    protected Logger logger = LoggerFactory.getLogger("COMPANY_CHARGEORDER_LOGGER");

    @Autowired
    private UserService userService;
    @Autowired
    private CompanyService companyService;
    @Autowired
    private RechargeMoneyService rechargeMoneyService;
    @Autowired
    private CompanyWalletService companyWalletService;
    @Autowired
    private CompanyWalletChargeOrderDao companyWalletChargeOrderDao;
    @Autowired
    private SysUserService sysUserService;
    /**
     * 创建企业充值订单
     *
     * @param dto
     * @return
     */
    @Override
    public CompanyWalletChargeOrder createCompanyRechargeOrder(CompanyChargeOrderDto dto) {
        CompanyWalletChargeOrder companyWalletChargeOrder = new CompanyWalletChargeOrder();
        Double fee = 0.0;
        if (!ParamUtil.isNullOrEmptyOrZero(companyWalletChargeOrder.getFee())) {
            fee = dto.getFee();
        }

        double discountMoney = 0;
        if (ParamUtil.isNullOrEmptyOrZero(dto.getRechargeId())) {
            LeaseException.throwSystemException(LeaseExceEnums.INPUT_FEE);
        }
        Company company =companyService.selectCompany(dto.getCompanyId());
        if(company == null){
            LeaseException.throwSystemException(LeaseExceEnums.COMPANY_NOT_EXIST);
        }
        RechargeMoney rechargeMoney = rechargeMoneyService.selectById(dto.getRechargeId());
        fee = rechargeMoney.getChargeMoney();
        discountMoney = rechargeMoney.getDiscountMoney();
        logger.info("创建充值单：fee={},,rechargeId={},企业：{}===》{}" , fee , dto.getRechargeId(),company.getId(),company.getCompanyName());
        companyWalletChargeOrder.setFee(fee);
        companyWalletChargeOrder.setChargeOrderNo(LeaseUtil.generateOrderNo(TradeOrderType.CHARGE.getCode()));
        companyWalletChargeOrder.setWalletType(WalletEnum.BALENCE.getCode());
        companyWalletChargeOrder.setWalletName(WalletEnum.BALENCE.getName());
        companyWalletChargeOrder.setCtime(new Date());
        companyWalletChargeOrder.setUtime(new Date());
        companyWalletChargeOrder.setDiscountMoney(discountMoney);
        //余额
        CompanyWallet balance = companyWalletService.selectCompanyWallet(dto.getCompanyId(), WalletEnum.BALENCE.getCode());
        companyWalletChargeOrder.setBalance(balance.getMoney() + fee);
        companyWalletChargeOrder.setUsername(company.getCompanyName());

        companyWalletChargeOrder.setStatus(UserWalletChargeOrderType.INIT.getCode());

        companyWalletChargeOrder.setPayTime(new Date());
        companyWalletChargeOrder.setPayType(CompanyUserPayType.BALANCE_COMPANY.getCode());
        companyWalletChargeOrder.setCompanyId(company.getId());
        insert(companyWalletChargeOrder);
        return companyWalletChargeOrder;

    }

    /**
     * 创建企业押金订单
     *
     * @param dto
     * @return
     */
    @Override
    public CompanyWalletChargeOrder createCompanyDepositOrder(CompanyDepositOrderDto dto) {
        logger.info("创建企业押金订单：{}",JSONObject.toJSONString(dto));
        User user = userService.selectById(dto.getUserId());

        BigDecimal fee = dto.getMoney();
        if(fee == null) fee = new BigDecimal(SysConfigUtils.get(CommonSystemConfig.class).getDeposit());

        Company company =companyService.selectCompany(dto.getCompanyId());
        if(company == null){
            LeaseException.throwSystemException(LeaseExceEnums.COMPANY_NOT_EXIST);
        }
        CompanyWalletChargeOrder companyWalletChargeOrder = new CompanyWalletChargeOrder();
        companyWalletChargeOrder.setChargeOrderNo(LeaseUtil.generateOrderNo(TradeOrderType.CHARGE.getCode()));
        companyWalletChargeOrder.setWalletType(WalletEnum.DEPOSIT.getCode());
        companyWalletChargeOrder.setWalletName(WalletEnum.DEPOSIT.getName());
        companyWalletChargeOrder.setCtime(new Date());
        companyWalletChargeOrder.setUtime(new Date());
        companyWalletChargeOrder.setFee(fee.doubleValue());
        companyWalletChargeOrder.setUsername(user.getNickname());
        companyWalletChargeOrder.setUserId(user.getId());
        companyWalletChargeOrder.setStatus(UserWalletChargeOrderType.INIT.getCode());
        companyWalletChargeOrder.setProvince(dto.getProvince());
        companyWalletChargeOrder.setCity(dto.getCity());
        companyWalletChargeOrder.setCompanyId(company.getId());

        companyWalletChargeOrder.setPayTime(new Date());
        companyWalletChargeOrder.setPayType(CompanyUserPayType.DEPOSIT_COMPANY.getCode());

        insert(companyWalletChargeOrder);

        return companyWalletChargeOrder;
    }

    /**
     * 创建企业租金订单
     *
     * @param dto
     * @return
     */
    @Override
    public CompanyWalletChargeOrder createCompanyRentOrder(CompanyRentOrderDto dto,Integer type) {
        logger.info("创建企业租金订单：{}",JSONObject.toJSONString(dto));
        User user = userService.selectById(dto.getUserId());

        BigDecimal fee = dto.getFee();
        if(fee == null) fee = new BigDecimal(SysConfigUtils.get(CommonSystemConfig.class).getDeposit());

        Company company =companyService.selectCompany(dto.getCompanyId());
        if(company == null){
            LeaseException.throwSystemException(LeaseExceEnums.COMPANY_NOT_EXIST);
        }
        CompanyWalletChargeOrder companyWalletChargeOrder = new CompanyWalletChargeOrder();
        companyWalletChargeOrder.setChargeOrderNo(dto.getOrderNo());

        if(WalletEnum.BALENCE.getCode().equals(type)){ //余额
            companyWalletChargeOrder.setWalletType(WalletEnum.BALENCE.getCode());
            companyWalletChargeOrder.setWalletName(WalletEnum.BALENCE.getName());
        } else { // 不可退余额
            companyWalletChargeOrder.setWalletType(WalletEnum.IRREVERSIBLE.getCode());
            companyWalletChargeOrder.setWalletName(WalletEnum.IRREVERSIBLE.getName());
        }
        companyWalletChargeOrder.setCtime(new Date());
        companyWalletChargeOrder.setUtime(new Date());
        companyWalletChargeOrder.setFee(fee.doubleValue());
        companyWalletChargeOrder.setUsername(user.getNickname());
        companyWalletChargeOrder.setUserId(user.getId());
        companyWalletChargeOrder.setStatus(UserWalletChargeOrderType.INIT.getCode());
        companyWalletChargeOrder.setProvince(dto.getProvince());
        companyWalletChargeOrder.setCity(dto.getCity());

        companyWalletChargeOrder.setCompanyId(company.getId());

        companyWalletChargeOrder.setPayTime(new Date());
        companyWalletChargeOrder.setPayType(CompanyUserPayType.RENT_COMPANY.getCode());

        insert(companyWalletChargeOrder);

        return companyWalletChargeOrder;
    }
    /**
     * 更新订单状态流转
     *
     * @param chargeOrderNo
     * @param toStatus
     */
    @Override
    public void updateCompanyChargeOrderStatus(String chargeOrderNo, Integer toStatus) {
        if (StringUtils.isEmpty(chargeOrderNo)) {
            LeaseException.throwSystemException(LeaseExceEnums.CHARGE_ORDER_NOT_EXIST);
        }
        CompanyWalletChargeOrder chargeOrder = selectById(chargeOrderNo);
        updateCompanyChargeOrderStatus(chargeOrder, toStatus);
    }

    /**
     * 更新订单状态流转
     *
     * @param companyWalletChargeOrder
     * @param toStatus
     */
    @Override
    public void updateCompanyChargeOrderStatus(CompanyWalletChargeOrder companyWalletChargeOrder, Integer toStatus) {
        if (Objects.isNull(companyWalletChargeOrder) || Objects.isNull(toStatus)) {
            LeaseException.throwSystemException(LeaseExceEnums.CHARGE_ORDER_NOT_EXIST);
        }
        Boolean flag = false;
        UserChargeStatusMap map = new UserChargeStatusMap();
        List<Integer> statusList = map.get(companyWalletChargeOrder.getStatus());
        for (Integer status : statusList) {
            if (status.equals(toStatus)) {
                //记录订单状态流向
                logger.info("企业订单:" + companyWalletChargeOrder.getChargeOrderNo() + "从" + OrderStatus.getOrderStatus(companyWalletChargeOrder.getStatus()) + "修改成" + OrderStatus.getOrderStatus(status));
                companyWalletChargeOrder.setStatus(toStatus);
                companyWalletChargeOrder.setUtime(new Date());
                updateById(companyWalletChargeOrder);
                flag = true;
                break;
            }
        }
        if (!flag) {
            LeaseException.throwSystemException(LeaseExceEnums.CHARGE_ORDER_CHANGE_STATUS_FAIL);
        }
    }

    /**
     * 查询订单
     *
     * @param chargeOderNo
     * @return
     */
    @Override
    public CompanyWalletChargeOrder selectChargeOrder(String chargeOderNo) {
        EntityWrapper<CompanyWalletChargeOrder> wrapper = new EntityWrapper<>();
        wrapper.eq("charge_order_no",chargeOderNo);
        CompanyWalletChargeOrder chargeOrder = selectOne(wrapper);
        return chargeOrder;
    }

    /**
     * 企业钱包操作列表
     *
     * @param pageable
     * @return
     */
    @Override
    public Page<CompanyWalletChargeOrderListDto> companyWalletChargeOrderListPage(Pageable<CompanyWalletChargeOrderQueryDto> pageable) {
        SysUser sysUser = sysUserService.getCurrentUser();
        //SysUser sysUser = sysUserService.selectById(201145);
        Company company =companyService.selectCompanyBySysuserId(sysUser.getId());
        if(company == null){
            LeaseException.throwSystemException(LeaseExceEnums.COMPANY_NOT_BIND_SYSTEM_EXIST);
        }
        Integer companyId = company.getId();
        logger.info("ids:{}",companyId);
        CompanyWalletChargeOrderQueryDto queryDto = pageable.getQuery();
        if (queryDto == null) {
            queryDto = new CompanyWalletChargeOrderQueryDto();
        }
        if (!ParamUtil.isNullOrEmptyOrZero(companyId)) {
            queryDto.setCompanyId(companyId);
        }else {
            return new Page<>();
        }

        Page<CompanyWalletChargeOrderListDto> userChargeOrderListDtoPage = new Page<>();
        Integer pagesize = pageable.getSize();
        Integer current = pageable.getCurrent();
        Integer start = (current - 1) * pagesize;
        queryDto.setPagesize(pagesize);
        queryDto.setStart(start);

        logger.info("查询条件：{}",JSONObject.toJSONString(queryDto));
        List<CompanyWalletChargeOrderListDto> listDtos = companyWalletChargeOrderDao.companyWalletChargeOrderListPage(queryDto);
        for (CompanyWalletChargeOrderListDto listDto : listDtos) {

            if (!ParamUtil.isNullOrEmptyOrZero(listDto.getPayType())) {
                listDto.setPayType(CompanyUserPayType.getName(Integer.parseInt(listDto.getPayType())));
            }

        }
        BeanUtils.copyProperties(pageable, userChargeOrderListDtoPage);
        userChargeOrderListDtoPage.setRecords(listDtos);
        CompanyWalletChargeOrderQueryDto companyWalletChargeOrderQueryDto = new CompanyWalletChargeOrderQueryDto();
        companyWalletChargeOrderQueryDto.setCompanyId(companyId);
        int totalSize = getCompanyWalletChargeOrderListCount(companyWalletChargeOrderQueryDto);
        userChargeOrderListDtoPage.setTotal(totalSize);
        return userChargeOrderListDtoPage;
    }

    @Override
    public int getCompanyWalletChargeOrderListCount(CompanyWalletChargeOrderQueryDto companyWalletChargeOrderQueryDto) {
        int size=0;
        size = companyWalletChargeOrderDao.getCompanyWalletChargeOrderListCount(companyWalletChargeOrderQueryDto);
        return size;
    }

    @Override
    public Integer getCompanyWalletChargeOrderListAllCount() {
        return companyWalletChargeOrderDao.getCompanyWalletChargeOrderListAllCount();
    }

    @Override
    public Integer getThereIsNoRent() {
        return companyWalletChargeOrderDao.getThereIsNoRent();
    }

    @Override
    public Integer getNewDepositUsersToday() {
        return companyWalletChargeOrderDao.getNewDepositUsersToday();
    }

    @Override
    public Integer getUserRefundToday() {
        return companyWalletChargeOrderDao.getUserRefundToday();
    }

    /**
     * 创建财务租金充值订单
     * @param dto
     * @return
     */
    @Override
    public CompanyWalletChargeOrder createFinancialRentOrder(CompanyFinancialRentOrderDto dto,Integer payType) {
        logger.info("创建财务充值订单：{},类型：{}",JSONObject.toJSONString(dto),payType);
        SysUser sysUser = dto.getSysUser();
        double fee = dto.getFee();
        Company company =companyService.selectCompany(dto.getCompanyId());
        if(company == null){
            LeaseException.throwSystemException(LeaseExceEnums.COMPANY_NOT_EXIST);
        }
        CompanyWalletChargeOrder companyWalletChargeOrder = new CompanyWalletChargeOrder();
        /**
         * 构建实体
         */
        if(CompanyUserPayType.FINANCIAL_RENT.getCode().equals(payType)){ //租金
            companyWalletChargeOrder.setPayType(CompanyUserPayType.FINANCIAL_RENT.getCode());
            Integer walletType = dto.getWalletType();
            if(WalletEnum.BALENCE.getCode().equals(walletType)){ //余额
                companyWalletChargeOrder.setWalletType(WalletEnum.BALENCE.getCode());
                companyWalletChargeOrder.setWalletName(WalletEnum.BALENCE.getName());
            } else { //不可退余额
                companyWalletChargeOrder.setWalletType(WalletEnum.IRREVERSIBLE.getCode());
                companyWalletChargeOrder.setWalletName(WalletEnum.IRREVERSIBLE.getName());
                companyWalletChargeOrder.setDiscountMoney(dto.getDiscountMoney());
            }
        } else if (CompanyUserPayType.FINANCIAL_MARGIN.getCode().equals(payType)) { //保证金
            companyWalletChargeOrder.setPayType(CompanyUserPayType.FINANCIAL_MARGIN.getCode());
            companyWalletChargeOrder.setWalletType(WalletEnum.DEPOSIT.getCode());
            companyWalletChargeOrder.setWalletName(WalletEnum.DEPOSIT.getName());
        }
        companyWalletChargeOrder.setChargeOrderNo(LeaseUtil.generateOrderNo(TradeOrderType.CHARGE.getCode()));
        companyWalletChargeOrder.setCtime(new Date());
        companyWalletChargeOrder.setUtime(new Date());
        companyWalletChargeOrder.setFee(fee);
        companyWalletChargeOrder.setUsername(company.getCompanyName());
        companyWalletChargeOrder.setStatus(UserWalletChargeOrderType.INIT.getCode());
        companyWalletChargeOrder.setProvince(dto.getProvince());
        companyWalletChargeOrder.setCity(dto.getCity());
        companyWalletChargeOrder.setCompanyId(company.getId());
        companyWalletChargeOrder.setPayTime(new Date());
        companyWalletChargeOrder.setSysUserId(sysUser.getId());
        companyWalletChargeOrder.setSysUserName(sysUser.getUsername());
        companyWalletChargeOrder.setSysUtime(new Date());
        insert(companyWalletChargeOrder);
        return companyWalletChargeOrder;
    }

    @Override
    public Page<FinancialRecordsDto> recordPage(Pageable<FinancialRecordsQueryDto> pageable) {
        SysUser currentUserOwner = sysUserService.getCurrentUser();
        FinancialRecordsQueryDto query = pageable.getQuery();
//        query.setSysUserId(currentUserOwner.getId());
        List<FinancialRecordsDto> financialRecordsDtos = companyWalletChargeOrderDao.recordPage(pageable, query);
        return PageUtil.buildPageData(pageable,financialRecordsDtos,pageable.getTotal());
    }
}
