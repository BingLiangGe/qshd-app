package com.gizwits.lease.company.dao;

import com.gizwits.lease.company.dto.CompanyUserDepositQueryDto;
import com.gizwits.lease.company.entity.Company;
import com.baomidou.mybatisplus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
  *  Mapper 接口
 * </p>
 *
 * @author fuzball
 * @since 2018-09-03
 */
public interface CompanyDao extends BaseMapper<Company> {
    Integer countNum();

    List<Integer> getCompanyIdByName(@Param("companyName")String companyName);
}