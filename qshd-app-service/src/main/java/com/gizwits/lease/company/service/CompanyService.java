package com.gizwits.lease.company.service;

import com.gizwits.lease.company.dto.CompanyAddDto;
import com.gizwits.lease.company.dto.CompanyDetailDto;
import com.gizwits.lease.company.entity.Company;
import com.baomidou.mybatisplus.service.IService;

import java.util.List;
import java.util.Map;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author fuzball
 * @since 2018-09-03
 */
public interface CompanyService extends IService<Company> {
    /**
     * 插入企业信息
     * @param dto
     */
	void addCompanyinfo(CompanyAddDto dto);

    /**
     * 编辑企业信息
     * @param dto
     */
	void editCompanyinfo(CompanyAddDto dto);

    /**
     * 企业详情
     * @param companyID
     * @return
     */
     CompanyDetailDto detail(Integer companyID);

    /**
     * 查询企业信息
     * @param companyID
     * @return
     */
    Company selectCompany(Integer companyID);

    /***
     *查询企业信息
     * @param sysUserId
     * @return
     */
    Company selectCompanyBySysuserId(Integer sysUserId);

    /**
     * 查询企业总数
     * @return
     */
    Integer selectCompanyTotal();

    /**
     * 返回企业id列表
     * @return
     */
    List<Integer> getCompanyIdList(String company);
}
