package com.gizwits.lease.company.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.company.dto.CompanyWalletUserRecordListDto;
import com.gizwits.lease.company.dto.CompanyWalletUserRecordQueryDto;
import com.gizwits.lease.company.entity.CompanyWallet;
import com.gizwits.lease.company.entity.CompanyWalletUseRecord;
import com.baomidou.mybatisplus.service.IService;

import java.util.Date;

/**
 * <p>
 * 企业钱包操作记录表 服务类
 * </p>
 *
 * @author fuzball
 * @since 2018-09-03
 */
public interface CompanyWalletUseRecordService extends IService<CompanyWalletUseRecord> {
    /**
     * 添加企业钱包操作记录
     * @param companyWallet
     * @param fee
     * @param opeartorType
     * @param tradeNo
     * @param userId
     * @param sysUserId
     * @param sysUserName
     * @param discountMoney
     * @return
     */
    boolean insertCompanyUserWalletUseRecord(CompanyWallet companyWallet, Double fee, Integer opeartorType, String tradeNo, Integer userId, Integer sysUserId, String sysUserName,Double discountMoney);

    /**
     * 企业钱包操作列表
     *
     * @param pageable
     * @return
     */
    Page<CompanyWalletUserRecordListDto> companyWalletUserRecordListPage(Pageable<CompanyWalletUserRecordQueryDto> pageable);

    /**
     * 财务 企业账户流水列表
     * @return
     */
    Page<CompanyWalletUserRecordListDto> financeCompanyRecordList(Pageable<CompanyWalletUserRecordQueryDto> pageable);

}
