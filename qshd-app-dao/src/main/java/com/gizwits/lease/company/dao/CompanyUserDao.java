package com.gizwits.lease.company.dao;

import com.gizwits.lease.company.dto.CompanyUserDepositListDto;
import com.gizwits.lease.company.dto.CompanyUserDepositQueryDto;
import com.gizwits.lease.company.entity.CompanyUser;
import com.baomidou.mybatisplus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
  * 内测用户 Mapper 接口
 * </p>
 *
 * @author fuzball
 * @since 2018-09-03
 */
public interface CompanyUserDao extends BaseMapper<CompanyUser> {

    CompanyUser getCompanyUserByID(@Param("userId") Integer userId);

    Integer getCompanyUserNum(@Param("companyId") Integer companyId);

    Integer getCompanyUserDepositNum(@Param("companyId") Integer companyId);

    List<CompanyUserDepositListDto> companyUserListDeposit(CompanyUserDepositQueryDto depositQueryDto);

    Integer countNum(CompanyUserDepositQueryDto depositQueryDto);


    List<Integer> getUserIdByCompanyId(@Param("companyId")Integer companyId);

    Integer getCompanyUserNumByCityAndPlatform(@Param("city") String city,@Param("platform") Integer platform);


}