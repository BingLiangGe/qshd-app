package com.gizwits.lease.company.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.company.dto.CompanyFinanceDepositDto;
import com.gizwits.lease.company.dto.CompanyFinancialRentOrderDto;
import com.gizwits.lease.company.entity.Company;
import com.gizwits.lease.company.entity.CompanyWallet;
import com.gizwits.lease.company.dao.CompanyWalletDao;
import com.gizwits.lease.company.entity.CompanyWalletChargeOrder;
import com.gizwits.lease.company.service.*;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.CompanyUserPayType;
import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.constant.WalletEnum;
import com.gizwits.lease.enums.CapitalFlowType;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.user.entity.CapitalFlow;
import com.gizwits.lease.util.AreaUtil;
import com.gizwits.lease.util.DateForFeeUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

/**
 * <p>
 * 企业钱包表 服务实现类
 * </p>
 *
 * @author fuzball
 * @since 2018-09-03
 */
@Service
public class CompanyWalletServiceImpl extends ServiceImpl<CompanyWalletDao, CompanyWallet> implements CompanyWalletService {
    protected Logger logger = LoggerFactory.getLogger("COMPANY_WALLET_LOGGER");
    @Autowired
    private CompanyUserService userService;
    @Autowired
    private CompanyService companyService;
    @Autowired
    private CompanyWalletChargeOrderService chargeOrderService;
    @Autowired
    private CompanyWalletUseRecordService companyWalletUseRecordService;
    @Autowired
    private SysUserService sysUserService;

    /**
     * 查询企业钱包   余额不分城市
     *
     * @param companyId  企业ID
     * @param walletType 钱包类型
     * @return
     */
    @Override
    public CompanyWallet selectCompanyWallet(Integer companyId, Integer walletType) {
        return selectCompanyWallet(companyId, walletType, null, null);
    }

    /**
     * 查询企业钱包    押金分城市
     *
     * @param companyId  企业ID
     * @param walletType 钱包类型
     * @param province   省份
     * @param city       城市
     * @return
     */
    @Override
    public CompanyWallet selectCompanyWallet(Integer companyId, Integer walletType, String province, String city) {
        logger.info("查询企业钱包：{},类型：{}", companyId, walletType);
        if (Objects.isNull(companyId) || Objects.isNull(walletType)) {
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        EntityWrapper<CompanyWallet> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("company_id", companyId).eq("wallet_type", walletType);
        AreaUtil.wrapLike(entityWrapper, province, city);
        CompanyWallet companyWallet = selectOne(entityWrapper);
        if (Objects.isNull(companyWallet)) {
            logger.info("新增企业钱包：{},类型：{}", companyId, walletType);
            companyWallet = createCompanyWallet(companyId, walletType, province, city);
        }
        logger.info("查询企业钱包结果：{}", JSONObject.toJSONString(companyWallet));
        return companyWallet;

    }

    /**
     * 更新企业钱包余额，兼容对于钱包充值单和消费订单的处理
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
    public CompanyWallet updateCompanyMoney(Integer userId, Double fee, Double discountMoney, Integer operatorType, String tradeNo) {
        logger.info("企业钱包操作：类型=" + operatorType + ",金额=" + fee + "，赠送金额=" + discountMoney + "，用户id=" + userId);
        logger.info("交易号=" + tradeNo);


        return null;
    }

    private CompanyWallet createCompanyWallet(Integer companyId, Integer walletType, String province, String city) {
        CompanyWallet companyWallet = new CompanyWallet();
        companyWallet.setCtime(new Date());
        companyWallet.setUtime(new Date());
        companyWallet.setProvince(province);
        companyWallet.setCity(city);
        Company company = companyService.selectCompany(companyId);
        if (!ParamUtil.isNullOrEmptyOrZero(company)) {
            companyWallet.setUsername(company.getCompanyName());
            companyWallet.setCompanyId(company.getId());
        }
        companyWallet.setWalletType(walletType);
        String wallet = WalletEnum.getWalletEnumm(walletType).getName();
        companyWallet.setWalletName(wallet);
        companyWallet.setMoney(0.00);
        insert(companyWallet);
        return companyWallet;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addMoney(CompanyFinanceDepositDto companyFinanceDepositDto, SysUser sysUser) {

        if (Objects.isNull(companyFinanceDepositDto) || Objects.isNull(companyFinanceDepositDto.getType()) || Objects.isNull(companyFinanceDepositDto.getCompanyId()) || Objects.isNull(companyFinanceDepositDto.getFee())){
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        if(companyFinanceDepositDto.getFee() == 0){
            LeaseException.throwSystemException(LeaseExceEnums.MONEY_DONT_ZERO);
        }


        /**
         * 1、判断是租金（余额）还是保证金（押金） 1 租金   2 保证金
         * 2、修改企业钱包表，修改该金额
         * 3、插入change_order 订单记录
         * 4、插入use_record 记录
         */
        boolean flag = false;
        Integer type = companyFinanceDepositDto.getType();
        int companyId = companyFinanceDepositDto.getCompanyId();
        if(CompanyFinanceDepositDto.BALANCE.equals(type)){ //余额
            //根据类型查询钱包
            CompanyWallet companyWallet = selectCompanyWallet(companyId, WalletEnum.BALENCE.getCode());
            //账户中的钱
            double money = companyWallet.getMoney();
            //操作金额
            double fee = companyFinanceDepositDto.getFee();
            //加上操作金额
            companyWallet.setMoney(money + fee);
            //构建CompanyFinancialRentOrderDto
            CompanyFinancialRentOrderDto companyFinancialRentOrderDto = new CompanyFinancialRentOrderDto();
            companyFinancialRentOrderDto.setCity(companyWallet.getCity());
            companyFinancialRentOrderDto.setCompanyId(companyFinanceDepositDto.getCompanyId());
            companyFinancialRentOrderDto.setFee(companyFinanceDepositDto.getFee());
            companyFinancialRentOrderDto.setProvince(companyWallet.getProvince());
            companyFinancialRentOrderDto.setSysUser(sysUser);
            companyFinancialRentOrderDto.setWalletType(WalletEnum.BALENCE.getCode());
            //创建order_change记录
            CompanyWalletChargeOrder chargeOrder = chargeOrderService.createFinancialRentOrder(companyFinancialRentOrderDto,CompanyUserPayType.FINANCIAL_RENT.getCode());
            //余额
            chargeOrder.setBalance(money + fee);
            flag = companyWallet.updateById();
            if(flag){
                //更新订单状态
                chargeOrder.setStatus(OrderStatus.USING.getCode());
                chargeOrderService.updateCompanyChargeOrderStatus(chargeOrder, OrderStatus.FINISH.getCode());
                String orderNo = chargeOrder.getChargeOrderNo();
                //插入支付记录
                logger.info("=====>插入财务余额充值记录 fee：{}，类型：{},生成交易单号：{}", fee, CompanyUserPayType.FINANCIAL_RENT.getCode(), orderNo);
                flag = companyWalletUseRecordService.insertCompanyUserWalletUseRecord(companyWallet, fee, CompanyUserPayType.FINANCIAL_RENT.getCode(), orderNo,null, sysUser.getId(), sysUser.getUsername(),0d);
                logger.info("=====>财务余额充值成功 fee：{}，类型：{},生成交易单号：{}", fee, CompanyUserPayType.FINANCIAL_RENT.getCode(), orderNo);
            }
        } else if(CompanyFinanceDepositDto.BOND.equals(type)){ //保证金
            //查询钱包
            CompanyWallet companyWallet = selectCompanyWallet(companyId, WalletEnum.DEPOSIT.getCode());
            //账户中的钱
            double money = companyWallet.getMoney();
            //操作金额
            double fee = companyFinanceDepositDto.getFee();
            //加上操作金额
            companyWallet.setMoney(money + fee);
            //构建CompanyFinancialRentOrderDto
            CompanyFinancialRentOrderDto companyFinancialRentOrderDto = new CompanyFinancialRentOrderDto();
            companyFinancialRentOrderDto.setCity(companyWallet.getCity());
            companyFinancialRentOrderDto.setCompanyId(companyFinanceDepositDto.getCompanyId());
            companyFinancialRentOrderDto.setFee(companyFinanceDepositDto.getFee());
            companyFinancialRentOrderDto.setProvince(companyWallet.getProvince());
            companyFinancialRentOrderDto.setSysUser(sysUser);
            //创建order_change记录
            CompanyWalletChargeOrder chargeOrder = chargeOrderService.createFinancialRentOrder(companyFinancialRentOrderDto,CompanyUserPayType.FINANCIAL_MARGIN.getCode());
            //余额
            chargeOrder.setBalance(money + fee);
            flag = companyWallet.updateById();
            if(flag){
                //更新订单状态
                chargeOrder.setStatus(OrderStatus.USING.getCode());
                chargeOrderService.updateCompanyChargeOrderStatus(chargeOrder, OrderStatus.FINISH.getCode());
                String orderNo = chargeOrder.getChargeOrderNo();
                //插入支付记录
                logger.info("=====>插入财务保证金充值记录 fee：{}，类型：{},生成交易单号：{}", fee, CompanyUserPayType.FINANCIAL_MARGIN.getCode(), orderNo);
                flag = companyWalletUseRecordService.insertCompanyUserWalletUseRecord(companyWallet, fee, CompanyUserPayType.FINANCIAL_MARGIN.getCode(), orderNo, null, sysUser.getId(), sysUser.getUsername(),0d);
                logger.info("=====>财务保证金充值成功 fee：{}，类型：{},生成交易单号：{}", fee, CompanyUserPayType.FINANCIAL_MARGIN.getCode(), orderNo);

                //添加保证金流水记录
                DateForFeeUtil.createFlow(2,1,1,2,new BigDecimal(0),
                        new BigDecimal(fee),companyId, CapitalFlowType.MARGIN_RECHARGE.getCode(),false,1);
            }
        } else if (CompanyFinanceDepositDto.IRREVERSIBLE_BALANCE.equals(type)){ //不可退余额
            CompanyWallet companyWallet = selectCompanyWallet(companyId, WalletEnum.IRREVERSIBLE.getCode());
            //账户中的钱
            double money = companyWallet.getMoney();
            //操作金额
            double fee = companyFinanceDepositDto.getFee();
            //判断是否是优惠或者不优惠
            double giftMoney = 0d;
            if(CompanyFinanceDepositDto.DISCOUNT.equals(companyFinanceDepositDto.getDiscountType())){
                // 不可退余额充值，每满xxx元赠送xxx元
                Double companyFull = SysConfigUtils.get(CommonSystemConfig.class).getCompanyFull(); //满
                Double companyGift = SysConfigUtils.get(CommonSystemConfig.class).getCompanyGift(); //赠
                //计算赠送金额
                if(fee >= companyFull){
                    giftMoney =  (int)(fee / companyFull) * companyGift;
//                    fee += giftMoney; //加上赠送金额
                }
            }
            //加上操作金额 + 赠送金额
            companyWallet.setMoney(money + fee + giftMoney);
            //构建CompanyFinancialRentOrderDto
            CompanyFinancialRentOrderDto companyFinancialRentOrderDto = new CompanyFinancialRentOrderDto();
            companyFinancialRentOrderDto.setCity(companyWallet.getCity());
            companyFinancialRentOrderDto.setCompanyId(companyFinanceDepositDto.getCompanyId());
            companyFinancialRentOrderDto.setFee(companyFinanceDepositDto.getFee());
            companyFinancialRentOrderDto.setProvince(companyWallet.getProvince());
            companyFinancialRentOrderDto.setSysUser(sysUser);
            companyFinancialRentOrderDto.setDiscountMoney(giftMoney); //优惠金额
            companyFinancialRentOrderDto.setWalletType(WalletEnum.IRREVERSIBLE.getCode());
            //创建order_change记录
            CompanyWalletChargeOrder chargeOrder = chargeOrderService.createFinancialRentOrder(companyFinancialRentOrderDto,CompanyUserPayType.FINANCIAL_RENT.getCode());
            //余额
            chargeOrder.setBalance(money + fee);
            flag = companyWallet.updateById();
            if(flag){
                //更新订单状态
                chargeOrder.setStatus(OrderStatus.USING.getCode());
                chargeOrderService.updateCompanyChargeOrderStatus(chargeOrder, OrderStatus.FINISH.getCode());
                String orderNo = chargeOrder.getChargeOrderNo();
                //插入支付记录
                logger.info("=====>插入财务不可退余额充值记录 fee：{}，赠送：{}，类型：{},生成交易单号：{}", fee,giftMoney ,CompanyUserPayType.FINANCIAL_RENT.getCode(), orderNo);
                flag = companyWalletUseRecordService.insertCompanyUserWalletUseRecord(companyWallet, fee, CompanyUserPayType.FINANCIAL_RENT.getCode(), orderNo,null, sysUser.getId(), sysUser.getUsername(),giftMoney);
                logger.info("=====>财务不可退余额充值成功 fee：{},赠送：{}，类型：{},生成交易单号：{}", fee, giftMoney, CompanyUserPayType.FINANCIAL_RENT.getCode(), orderNo);
                DateForFeeUtil.createFlow(2,1,1,2,new BigDecimal(0),new BigDecimal(fee),companyId, CapitalFlowType.MARGIN_RECHARGE.getCode(),false,1);
            }
        } else if (CompanyFinanceDepositDto.IRREVERSIBLE_BALANCE.equals(type)) { //不可退余额
            CompanyWallet companyWallet = selectCompanyWallet(companyId, WalletEnum.IRREVERSIBLE.getCode());
            //账户中的钱
            double money = companyWallet.getMoney();
            //操作金额
            double fee = companyFinanceDepositDto.getFee();
            //判断是否是优惠或者不优惠
            double giftMoney = 0d;
            if (CompanyFinanceDepositDto.DISCOUNT.equals(companyFinanceDepositDto.getDiscountType())) {
                // 不可退余额充值，每满xxx元赠送xxx元
                Double companyFull = SysConfigUtils.get(CommonSystemConfig.class).getCompanyFull(); //满
                Double companyGift = SysConfigUtils.get(CommonSystemConfig.class).getCompanyGift(); //赠
                //计算赠送金额
                if (fee >= companyFull) {
                    giftMoney = (int) (fee / companyFull) * companyGift;
//                    fee += giftMoney; //加上赠送金额
                }
            }
            //加上操作金额 + 赠送金额
            companyWallet.setMoney(money + fee + giftMoney);
            //构建CompanyFinancialRentOrderDto
            CompanyFinancialRentOrderDto companyFinancialRentOrderDto = new CompanyFinancialRentOrderDto();
            companyFinancialRentOrderDto.setCity(companyWallet.getCity());
            companyFinancialRentOrderDto.setCompanyId(companyFinanceDepositDto.getCompanyId());
            companyFinancialRentOrderDto.setFee(companyFinanceDepositDto.getFee());
            companyFinancialRentOrderDto.setProvince(companyWallet.getProvince());
            companyFinancialRentOrderDto.setSysUser(sysUser);
            companyFinancialRentOrderDto.setDiscountMoney(giftMoney); //优惠金额
            companyFinancialRentOrderDto.setWalletType(WalletEnum.IRREVERSIBLE.getCode());
            //创建order_change记录
            CompanyWalletChargeOrder chargeOrder = chargeOrderService.createFinancialRentOrder(companyFinancialRentOrderDto, CompanyUserPayType.FINANCIAL_RENT.getCode());
            //余额
            chargeOrder.setBalance(money + fee);
            flag = companyWallet.updateById();
            if (flag) {
                //更新订单状态
                chargeOrder.setStatus(OrderStatus.USING.getCode());
                chargeOrderService.updateCompanyChargeOrderStatus(chargeOrder, OrderStatus.FINISH.getCode());
                String orderNo = chargeOrder.getChargeOrderNo();
                //插入支付记录
                logger.info("=====>插入财务不可退余额充值记录 fee：{}，赠送：{}，类型：{},生成交易单号：{}", fee, giftMoney, CompanyUserPayType.FINANCIAL_RENT.getCode(), orderNo);
                flag = companyWalletUseRecordService.insertCompanyUserWalletUseRecord(companyWallet, fee, CompanyUserPayType.FINANCIAL_RENT.getCode(), orderNo, null, sysUser.getId(), sysUser.getUsername(), giftMoney);
                logger.info("=====>财务不可退余额充值成功 fee：{},赠送：{}，类型：{},生成交易单号：{}", fee, giftMoney, CompanyUserPayType.FINANCIAL_RENT.getCode(), orderNo);
            }
        } else if (CompanyFinanceDepositDto.IRREVERSIBLE_BALANCE.equals(type)) { //不可退余额
            CompanyWallet companyWallet = selectCompanyWallet(companyId, WalletEnum.IRREVERSIBLE.getCode());
            //账户中的钱
            double money = companyWallet.getMoney();
            //操作金额
            double fee = companyFinanceDepositDto.getFee();
            //判断是否是优惠或者不优惠
            double giftMoney = 0d;
            if (CompanyFinanceDepositDto.DISCOUNT.equals(companyFinanceDepositDto.getDiscountType())) {
                // 不可退余额充值，每满xxx元赠送xxx元
                Double companyFull = SysConfigUtils.get(CommonSystemConfig.class).getCompanyFull(); //满
                Double companyGift = SysConfigUtils.get(CommonSystemConfig.class).getCompanyGift(); //赠
                //计算赠送金额
                if (fee >= companyFull) {
                    giftMoney = (int) (fee / companyFull) * companyGift;
//                    fee += giftMoney; //加上赠送金额
                }
            }
            //加上操作金额 + 赠送金额
            companyWallet.setMoney(money + fee + giftMoney);
            //构建CompanyFinancialRentOrderDto
            CompanyFinancialRentOrderDto companyFinancialRentOrderDto = new CompanyFinancialRentOrderDto();
            companyFinancialRentOrderDto.setCity(companyWallet.getCity());
            companyFinancialRentOrderDto.setCompanyId(companyFinanceDepositDto.getCompanyId());
            companyFinancialRentOrderDto.setFee(companyFinanceDepositDto.getFee());
            companyFinancialRentOrderDto.setProvince(companyWallet.getProvince());
            companyFinancialRentOrderDto.setSysUser(sysUser);
            companyFinancialRentOrderDto.setDiscountMoney(giftMoney); //优惠金额
            companyFinancialRentOrderDto.setWalletType(WalletEnum.IRREVERSIBLE.getCode());
            //创建order_change记录
            CompanyWalletChargeOrder chargeOrder = chargeOrderService.createFinancialRentOrder(companyFinancialRentOrderDto, CompanyUserPayType.FINANCIAL_RENT.getCode());
            //余额
            chargeOrder.setBalance(money + fee);
            flag = companyWallet.updateById();
            if (flag) {
                //更新订单状态
                chargeOrder.setStatus(OrderStatus.USING.getCode());
                chargeOrderService.updateCompanyChargeOrderStatus(chargeOrder, OrderStatus.FINISH.getCode());
                String orderNo = chargeOrder.getChargeOrderNo();
                //插入支付记录
                logger.info("=====>插入财务不可退余额充值记录 fee：{}，赠送：{}，类型：{},生成交易单号：{}", fee, giftMoney, CompanyUserPayType.FINANCIAL_RENT.getCode(), orderNo);
                flag = companyWalletUseRecordService.insertCompanyUserWalletUseRecord(companyWallet, fee, CompanyUserPayType.FINANCIAL_RENT.getCode(), orderNo, null, sysUser.getId(), sysUser.getUsername(), giftMoney);
                logger.info("=====>财务不可退余额充值成功 fee：{},赠送：{}，类型：{},生成交易单号：{}", fee, giftMoney, CompanyUserPayType.FINANCIAL_RENT.getCode(), orderNo);
            }
        }
        return flag;
    }

    /**
     * 撤销操作，包括撤销 租金、保证金
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean Revoke(String chargeOrderNo,SysUser sysUser) {
        /**
         * 1、change_order订单状态变为-1
         * 2、修改企业钱包金额
         * 3、插入一条记录
         */
        //查询财务充值订单
        CompanyWalletChargeOrder companyWalletChargeOrder = chargeOrderService.selectChargeOrder(chargeOrderNo);
        if(Objects.isNull(companyWalletChargeOrder)){
            //没有充值单
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
        }
        if(OrderStatus.EXPIRE.getCode().equals(companyWalletChargeOrder.getStatus())){
            //订单已撤销，不能再撤销
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_NOT_CURRENT_USER);
        }
        //查询企业钱包
        CompanyWallet companyWallet = selectCompanyWallet(companyWalletChargeOrder.getCompanyId(), companyWalletChargeOrder.getWalletType());
        //账户余额
        double money = companyWallet.getMoney();
        //操作金额
        double fee = companyWalletChargeOrder.getFee();
        //满赠金额
        Double discountMoney = companyWalletChargeOrder.getDiscountMoney();
        if(Objects.isNull(discountMoney)){
            discountMoney = 0d;
        }
        //剩余金额 = 账户金额 - 用户操作金额 - 满赠金额
        money = money - fee - discountMoney;
        if (money < 0) { //金额小于0，不能撤销
            LeaseException.throwSystemException(LeaseExceEnums.CHANGE_MONEY);
        }
        companyWallet.setMoney(money);
        boolean a = companyWallet.updateById();
        logger.info("===>财务撤销1，订单号：{}，类型：{}，金额{}，状态：{}",companyWalletChargeOrder.getChargeOrderNo(),companyWalletChargeOrder.getWalletType(),
                companyWalletChargeOrder.getFee(),a);
        //修改订单状态为-1
        companyWalletChargeOrder.setStatus(OrderStatus.EXPIRE.getCode());

        boolean b = companyWalletChargeOrder.updateById();
        logger.info("===>财务撤销2，修改change_order，状态：{}",b);

        //插入流水记录
        //判断是租金单还是保证金单
        boolean c = false;
        if(CompanyUserPayType.FINANCIAL_RENT.getCode().equals(companyWalletChargeOrder.getPayType())){ //租金
            // 插入财务租金撤回记录
            c = companyWalletUseRecordService.insertCompanyUserWalletUseRecord(companyWallet, fee, CompanyUserPayType.FINANCIAL_REVOCATION_RENT.getCode(), companyWalletChargeOrder.getChargeOrderNo(),null, sysUser.getId(), sysUser.getUsername(),discountMoney);
            logger.info("===>财务撤销3，插入租金记录，状态：{}",c);
        } else { //保证金
            // 插入财务租金撤回记录
            c = companyWalletUseRecordService.insertCompanyUserWalletUseRecord(companyWallet, fee, CompanyUserPayType.FINANCIAL_REVOCATION_DEPOSIT.getCode(), companyWalletChargeOrder.getChargeOrderNo(),null, sysUser.getId(), sysUser.getUsername(),discountMoney);
            logger.info("===>财务撤销4，插入保证金记录，状态：{}",c);
        }
        return a && b && c;
    }
}
