package com.gizwits.lease.company.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.lease.company.dto.CompanyAddDto;
import com.gizwits.lease.company.dto.CompanyDetailDto;
import com.gizwits.lease.company.entity.Company;
import com.gizwits.lease.company.dao.CompanyDao;
import com.gizwits.lease.company.entity.CompanyWallet;
import com.gizwits.lease.company.service.CompanyService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.company.service.CompanyUserService;
import com.gizwits.lease.company.service.CompanyWalletChargeOrderService;
import com.gizwits.lease.company.service.CompanyWalletService;
import com.gizwits.lease.constant.WalletEnum;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import io.swagger.models.auth.In;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author fuzball
 * @since 2018-09-03
 */
@Service
public class CompanyServiceImpl extends ServiceImpl<CompanyDao, Company> implements CompanyService {
    protected Logger logger = LoggerFactory.getLogger("COMPANY_LOGGER");

    @Autowired
    private CompanyWalletChargeOrderService chargeOrderService;
    @Autowired
    private CompanyWalletService walletService;
    @Autowired
    private CompanyUserService userService;
    @Autowired
    private CompanyDao companyDao;

    /**
     * 插入企业信息
     *
     * @param dto
     */
    @Override
    public void addCompanyinfo(CompanyAddDto dto) {
        EntityWrapper<Company> wrapper = new EntityWrapper<Company>();
        wrapper.eq("company_name", dto.getCompanyName()).eq("company_mobile", dto.getCompanyMobile()).eq("is_deleted", false);
        Company company = selectOne(wrapper);
        logger.info("查询企业是否存在：{}", JSONObject.toJSONString(company));
        boolean isInsertWallet = true;
        if (company == null) {
            company = new Company();
            logger.info("创建新企业信息");
            company.setCtime(new Date());
            company.setSysUserId(dto.getSysUserId());
            //插入企业钱包
            isInsertWallet = false;
        }
        company.setCompanyName(dto.getCompanyName());
        company.setCompanyUsername(dto.getCompanyUsername());
        company.setCompanyMobile(dto.getCompanyMobile());
        company.setCity(dto.getCity());
        company.setProvince(dto.getProvince());
        company.setUtime(new Date());
        company.setAddress(dto.getAddress());
        //2019-1-10 14:05:30 新增
        company.setDepositSingle(dto.getDepositSingle());//企业员工单人押金金额
        company.setLoseDeduction(dto.getLoseDeduction()); //电池丢失扣除的保证金金额
        company.setDepositMininum(dto.getDepositMininum());//最低保证金金额

        company.insertOrUpdate();
        if (!isInsertWallet) {
            walletService.selectCompanyWallet(company.getId(), WalletEnum.BALENCE.getCode());
            walletService.selectCompanyWallet(company.getId(), WalletEnum.DEPOSIT.getCode(), company.getProvince(), company.getCity());
            walletService.selectCompanyWallet(company.getId(), WalletEnum.IRREVERSIBLE.getCode()); //不可退余额
        }
    }

    /**
     * 编辑企业信息
     *
     * @param dto
     */
    @Override
    public void editCompanyinfo(CompanyAddDto dto) {
        EntityWrapper<Company> wrapper = new EntityWrapper<Company>();
        wrapper.eq("company_name", dto.getCompanyName()).eq("company_mobile", dto.getCompanyMobile()).eq("is_deleted", false);
        Company company = selectOne(wrapper);
        logger.info("查询企业是否存在：{}", JSONObject.toJSONString(company));
        if (company == null) {
            LeaseException.throwSystemException(LeaseExceEnums.COMPANY_NOT_EXIST);
        }
        company.setCompanyName(dto.getCompanyName());
        company.setCompanyUsername(dto.getCompanyUsername());
        company.setCompanyMobile(dto.getCompanyMobile());
        company.setCity(dto.getCity());
        company.setProvince(dto.getProvince());
        company.setUtime(new Date());
        company.setAddress(dto.getAddress());
        //2019-1-10 14:05:30 新增
        company.setDepositSingle(dto.getDepositSingle());//企业员工单人押金金额
        company.setLoseDeduction(dto.getLoseDeduction()); //电池丢失扣除的保证金金额
        company.setDepositMininum(dto.getDepositMininum());//最低保证金金额

        updateById(company);
    }

    /**
     * 企业详情
     *
     * @param companyID
     * @return
     */
    @Override
    public CompanyDetailDto detail(Integer companyID) {
        EntityWrapper<Company> wrapper = new EntityWrapper<Company>();
        wrapper.eq("id", companyID);
        Company company = selectOne(wrapper);
        CompanyDetailDto detailDto = new CompanyDetailDto();
        List<CompanyWallet> wallet = walletService.selectList(new EntityWrapper<CompanyWallet>().eq("company_id", companyID));
        if (company != null) {
            wallet.forEach(item -> {
                Integer walletType = item.getWalletType();
                if (WalletEnum.DEPOSIT.getCode().equals(walletType)) {
                    //押金
                    //冻结余额 moneyfrozen;
                    detailDto.setMoneyfrozen(BigDecimal.valueOf(item.getMoney()));
                    BigDecimal companyDeposit = new BigDecimal(item.getMoney());//冻结保证金
                    BigDecimal deposit = company.getDepositSingle();//城市押金
                    //计算企业
                    Integer companyUserTotalNow = companyDeposit.divide(deposit).intValue();
                    logger.info("获取企业详情--》更新企业实际可绑定员工总数为：{}", companyUserTotalNow);
                    company.setDepositUserNum(companyUserTotalNow);
                } else if (WalletEnum.BALENCE.getCode().equals(walletType)) {
                    //余额
                    //可用余额 balance
                    detailDto.setBalance(BigDecimal.valueOf(item.getMoney()));
                } else if (WalletEnum.IRREVERSIBLE.getCode().equals(walletType)) {
                    //不可退余额
                    detailDto.setIrreversibleBalance(BigDecimal.valueOf(item.getMoney()));
                }
            });
            company.updateById();
            //账户总额 = 可用余额+冻结余额 moneytotal
            if (detailDto.getMoneyfrozen() == null) {
                detailDto.setMoneyfrozen(BigDecimal.valueOf(0));
            }
            if (detailDto.getBalance() == null) {
                detailDto.setBalance(BigDecimal.valueOf(0));
            }
            detailDto.setMoneytotal(detailDto.getBalance().add(detailDto.getMoneyfrozen()));
            Integer userNum = userService.getCompanyUserCont(companyID);
            Integer userDepositNum = userService.getCompanyUserDepositCont(companyID);

            detailDto.setCompanyMobile(company.getCompanyMobile());
            detailDto.setCompanyName(company.getCompanyName());
            detailDto.setCompanyUsername(company.getCompanyUsername());
            detailDto.setCity(company.getCity());
            detailDto.setProvince(company.getProvince());
            detailDto.setAddress(company.getAddress());
            detailDto.setCtime(company.getCtime());
            detailDto.setUsercount(userNum);//企业员工总数
            detailDto.setUserDepositcount(userDepositNum);//企业已缴押金总人数

            //2019-1-10 14:05:30 新增
            detailDto.setDepositSingle(company.getDepositSingle());//企业员工单人押金金额
            detailDto.setLoseDeduction(company.getLoseDeduction());
            detailDto.setDepositMininum(company.getDepositMininum());//最低保证金金额
            detailDto.setDepositUserNum(company.getDepositUserNum());//押金总人数
            if(Objects.isNull(detailDto.getIrreversibleBalance())){  //如果不可退余额是空，则set 0，方便前端显示
                detailDto.setIrreversibleBalance(BigDecimal.ZERO);
            }
        }

        logger.info("查询企业详情：{}", JSONObject.toJSONString(detailDto));
        return detailDto;
    }

    /**
     * 查询企业信息
     *
     * @param companyID
     * @return
     */
    @Override
    public Company selectCompany(Integer companyID) {
            EntityWrapper<Company> wrapper = new EntityWrapper<>();
            wrapper.eq("id", companyID).eq("is_deleted", false);
            Company company = selectOne(wrapper);
            logger.info("查询企业是否存在：{}", JSONObject.toJSONString(company));
            if (company == null) {
                LeaseException.throwSystemException(LeaseExceEnums.COMPANY_NOT_EXIST);
            }
            return company;

    }


    /**
     * 查询企业信息
     * @param sysUserId
     * @return
     */
    @Override
    public Company selectCompanyBySysuserId(Integer sysUserId){
        EntityWrapper<Company> wrapper = new EntityWrapper<>();
        wrapper.eq("sys_user_id", sysUserId).eq("is_deleted", false);
        Company company = selectOne(wrapper);
        logger.info("查询企业是否存在：{}", JSONObject.toJSONString(company));
        if (company == null) {
            LeaseException.throwSystemException(LeaseExceEnums.COMPANY_NOT_EXIST);
        }
        return company;
    }

    @Override
    public Integer selectCompanyTotal() {
        Integer total=companyDao.countNum();
        return total;
    }

    @Override
    public List<Integer> getCompanyIdList(String company) {
        List<Integer> companyIdList = companyDao.getCompanyIdByName(company);
        return companyIdList;
    }
}
