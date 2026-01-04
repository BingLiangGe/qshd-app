package com.gizwits.lease.company.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.company.dto.*;
import com.gizwits.lease.company.entity.CompanyWallet;
import com.gizwits.lease.company.entity.CompanyWalletChargeOrder;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.lease.wallet.entity.UserWalletChargeOrder;

/**
 * <p>
 * 企业钱包充值提现表 服务类
 * </p>
 *
 * @author fuzball
 * @since 2018-09-03
 */
public interface CompanyWalletChargeOrderService extends IService<CompanyWalletChargeOrder> {
    /**
     * 创建企业充值订单
     * @param dto
     * @return
     */
    CompanyWalletChargeOrder createCompanyRechargeOrder(CompanyChargeOrderDto dto);

    /**
     * 创建企业租金订单
     * @param dto
     * @param type 企业付款类型  1 余额代缴  2 不可退余额代缴
     * @return
     */
    CompanyWalletChargeOrder createCompanyRentOrder(CompanyRentOrderDto dto,Integer type);
    /**
     * 创建企业押金订单
     * @param dto
     * @return
     */
    CompanyWalletChargeOrder createCompanyDepositOrder(CompanyDepositOrderDto dto);

    /**
     * 更新订单状态流转
     * @param chargeOrderNo
     * @param toStatus
     */
    void updateCompanyChargeOrderStatus(String chargeOrderNo, Integer toStatus);

    /**
     * 更新订单状态流转
     * @param companyWalletChargeOrder
     * @param toStatus
     */
    void updateCompanyChargeOrderStatus(CompanyWalletChargeOrder companyWalletChargeOrder, Integer toStatus);

    /**
     * 查询订单
     * @param chargeOderNo
     * @return
     */
    CompanyWalletChargeOrder selectChargeOrder(String chargeOderNo);

    /**
     * 企业钱包操作列表
     * @param pageable
     * @return
     */
    Page<CompanyWalletChargeOrderListDto> companyWalletChargeOrderListPage(Pageable<CompanyWalletChargeOrderQueryDto> pageable);


    int getCompanyWalletChargeOrderListCount(CompanyWalletChargeOrderQueryDto companyWalletChargeOrderQueryDto);

    /**
     * 所有企业押金用户数
     * @return
     */
    Integer getCompanyWalletChargeOrderListAllCount();

    /**
     *
     * @return
     */
    Integer getThereIsNoRent();

    /**
     *
     * @return
     */
    Integer getNewDepositUsersToday();

    /**
     *
     * @return
     */
    Integer getUserRefundToday();

    /**
     * 创建财务租金充值订单
     * @param dto
     * @return
     */
    CompanyWalletChargeOrder createFinancialRentOrder(CompanyFinancialRentOrderDto dto,Integer payType);

    /**
     * 财务记录分页
     * @param pageable
     * @return
     */
    Page<FinancialRecordsDto> recordPage(Pageable<FinancialRecordsQueryDto> pageable);

}
