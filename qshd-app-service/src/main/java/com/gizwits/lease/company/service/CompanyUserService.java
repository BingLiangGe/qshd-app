package com.gizwits.lease.company.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.lease.company.dao.CompanyUserDao;
import com.gizwits.lease.company.dto.*;
import com.gizwits.lease.company.entity.Company;
import com.gizwits.lease.company.entity.CompanyUser;

/**
 * <p>
 * 内测用户 服务类
 * </p>
 *
 * @author fuzball
 * @since 2018-09-03
 */
public interface CompanyUserService extends IService<CompanyUser> {

    /**
     * 获取企业免押用户信息
     * @param userId
     * @return
     */
    CompanyUser getCompanyUser(Integer userId);

    /**
     * 获取企业免押用户信息
     * @param nickname
     * @return
     */
    CompanyUser getCompanyUser(String nickname);

    /**
     * 获取企业用户总数
     * @param companyID
     * @return
     */
    Integer getCompanyUserCont(Integer companyID);

    /**
     * 获取企业用户已缴押金总数
     *
     * @param companyID
     * @return
     */
    Integer getCompanyUserDepositCont(Integer companyID);

    Page<CompanyUserDao> listPage(Page<CompanyUserDao> page);

    /**
     * 添加企业员工
     *
     * @param companyUserAddDto
     * @return
     */
    boolean addCompanyUser(CompanyUserAddDto companyUserAddDto);

    /**
     * 添加企业员工
     * @param companyId    企业ID
     * @param userId       用户ID
     * @param remark       备注
     * @return
     */
    boolean addCompanyUser(Integer companyId,Integer userId ,String remark);

    /**
     * 添加企业员工
     * @param companyId    企业ID
     * @param mobile        用户手机号
     * @param remark       备注
     * @return
     */
    boolean addCompanyUser(Integer companyId,String mobile,String remark);

    /**
     * 代缴企业员工押金
     * @param companyUserId
     * @param company     企业信息
     * @param province
     * @param city
     * @return
     */
    CompanyDepositOrderDto payUserWallet(Integer companyUserId, Company company, String province, String city, SysUser sysUser);

    /**
     * 代缴企业员工租金
     * @param companyUserId
     * @param companyId
     * @param province
     * @param city
     * @param type 企业支付类型  1 余额代缴  2 不可退余额代缴
     * @return
     */
    CompanyRentOrderDto payuserWalletRent(Integer companyUserId, Integer companyId, String province, String city, SysUser sysUser,Integer type);
    /**
     * 剔除企业员工
     * @param companyUserId
     * @param companyId
     * @param province
     * @param city
     * @return
     */
    boolean delete(Integer companyUserId, Integer companyId, String province, String city, SysUser sysUser);

    /**
     * 退回企业员工部分月租
     * @param companyUserId  企业员工id
     */
    CompanyUser refundCompanyUserTimePackOrder(Integer companyUserId, SysUser sysUser);

    /**
     * 退回企业员工指定月租
     * @param companyUserId  企业员工id
     * @param charge_order_no  月租订单号
     */
    CompanyUser refundCompanyUserTimePackOrder(Integer companyUserId, SysUser sysUser, String charge_order_no);

    /**
     * 归还押金
     * @param companyId
     * @param chargeOrderNo
     * @return
     */
    boolean remand(Integer companyId, SysUser sysUser, String chargeOrderNo);
    /**
     * 更新企业员工信息
     * @param companyUserId
     * @param companyId
     * @return
     */
    CompanyUser updataCompanyUserWallet(Integer companyUserId, SysUser sysUser, Integer companyId);

    /**
     * 查询企业员工信息
     * @param companyUserId
     * @return
     */
    CompanyUser selectCompanyUser(Integer companyUserId);

    /**
     * 企业员工列表
     * @param pageable
     * @return
     */
    Page<CompanyUserDepositListDto> companyUserDespositList(Pageable<CompanyUserDepositQueryDto> pageable);

    /**
     * 根据 用户id,企业id查询企业用户
     * @param userId
     * @param companyId
     * @return
     */
    CompanyUser countCompanyUser(Integer userId, Integer companyId);

    void updateCompanyUserRemark(Integer companyUserId, Integer companyId, String remark);

    /**
     * 预删除企业用户
     * @param companyUserId
     * @param companyId
     * @param sysUser
     * @return
     */
    boolean preDelete(Integer companyUserId, Integer companyId, SysUser sysUser);

    /**
     * 归还成功后，处理预删除用户
     * @param ctrlNumber
     */
    void preDeleteUser(String ctrlNumber);

    /**
     * 检查是否预删除企业员工
     * @return
     */
    CompanyUser checkPreDeleteUser();
}
