package com.gizwits.lease.company.dao;

import com.gizwits.lease.company.dto.CompanyWalletUserRecordListDto;
import com.gizwits.lease.company.dto.CompanyWalletUserRecordQueryDto;
import com.gizwits.lease.company.entity.CompanyWalletUseRecord;
import com.baomidou.mybatisplus.mapper.BaseMapper;

import java.util.List;

/**
 * <p>
  * 企业钱包操作记录表 Mapper 接口
 * </p>
 *
 * @author fuzball
 * @since 2018-09-03
 */
public interface CompanyWalletUseRecordDao extends BaseMapper<CompanyWalletUseRecord> {

    List<CompanyWalletUserRecordListDto> companyWalletUserRecordListPage(CompanyWalletUserRecordQueryDto recordQueryDto);

    Integer companyWalletUserRecordListCount(CompanyWalletUserRecordQueryDto recordQueryDto);

    List<CompanyWalletUserRecordListDto> companyWalletUserRecordPage(CompanyWalletUserRecordQueryDto recordQueryDto);
}