package com.gizwits.lease.company.service;

import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.lease.company.dto.CompanyFinanceDepositDto;
import com.gizwits.lease.company.entity.CompanyWallet;
import com.baomidou.mybatisplus.service.IService;

/**
 * <p>
 * 企业钱包表 服务类
 * </p>
 *
 * @author fuzball
 * @since 2018-09-03
 */
public interface CompanyWalletService extends IService<CompanyWallet> {
    /**
     * 查询企业钱包   余额不分城市
     * @param companyId      企业ID
     * @param walletType     钱包类型
     * @return
     */
    CompanyWallet selectCompanyWallet(Integer companyId, Integer walletType);

    /**
     * 查询企业钱包    押金分城市
     * @param companyId      企业ID
     * @param walletType     钱包类型
     * @param province       省份
     * @param city            城市
     * @return
     */
    CompanyWallet selectCompanyWallet(Integer companyId, Integer walletType, String province, String city);

    /**
     * 更新企业钱包余额，兼容对于钱包充值单和消费订单的处理
     * @param userId
     * @param fee
     * @param discountMoney
     * @param operatorType
     * @param tradeNo
     * @return
     */
    CompanyWallet updateCompanyMoney(Integer userId, Double fee, Double discountMoney, Integer operatorType, String tradeNo);

    /**
     * 财务入口，财务人员操作租金、保证金
     * @param companyFinanceDepositDto
     * @return
     */
    boolean addMoney(CompanyFinanceDepositDto companyFinanceDepositDto, SysUser sysUser);

    /**
     * 撤销操作，包括撤销 租金、保证金
     * @return
     */
    boolean Revoke(String chargeOrderNo,SysUser sysUser);


}
