package com.gizwits.lease.company.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.lease.company.dto.CompanyWalletUserRecordListDto;
import com.gizwits.lease.company.dto.CompanyWalletUserRecordQueryDto;
import com.gizwits.lease.company.entity.Company;
import com.gizwits.lease.company.entity.CompanyWallet;
import com.gizwits.lease.company.entity.CompanyWalletUseRecord;
import com.gizwits.lease.company.dao.CompanyWalletUseRecordDao;
import com.gizwits.lease.company.service.CompanyService;
import com.gizwits.lease.company.service.CompanyWalletUseRecordService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.constant.CompanyUserPayType;
import com.gizwits.lease.constant.WalletEnum;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 企业钱包操作记录表 服务实现类
 * </p>
 *
 * @author fuzball
 * @since 2018-09-03
 */
@Service
public class CompanyWalletUseRecordServiceImpl extends ServiceImpl<CompanyWalletUseRecordDao, CompanyWalletUseRecord> implements CompanyWalletUseRecordService {
    protected final static Logger logger = LoggerFactory.getLogger("PAY_LOGGER");
    @Autowired
    private CompanyWalletUseRecordDao companyWalletUseRecordDao;
    @Autowired
    private CompanyService companyService;
    @Autowired
    private SysUserService sysUserService;
    /**
     * 添加企业钱包操作记录
     *
     * @param companyWallet
     * @param fee
     * @param opeartorType  操作类型：0,无押金，1,自费,2,押金代缴 3,押金退还,4,租金代缴 5,账户充值,6 租金退还 ...
     * @param tradeNo
     */
    @Override
    public boolean insertCompanyUserWalletUseRecord(CompanyWallet companyWallet, Double fee, Integer opeartorType, String tradeNo, Integer userId, Integer sysUserId, String sysUserName,Double discountMoney) {
        logger.info("添加企业钱包使用记录：企业id="+companyWallet.getId()+"所属用户："+companyWallet.getUsername()+"，金额="+fee+"，操作类型="+opeartorType+"，交易号="+tradeNo);
        CompanyWalletUseRecord record = new CompanyWalletUseRecord();
        Date time = new Date();
        record.setCtime(time);
        record.setUtime(time);
        record.setUsername(companyWallet.getUsername());
        record.setCompanyId(companyWallet.getCompanyId());
        record.setWalletType(companyWallet.getWalletType());
        record.setWalletName(companyWallet.getWalletName());
        record.setOperationType(opeartorType);
        record.setUserId(userId);
        record.setTradeNo(tradeNo);
        record.setFee(fee);
        record.setBalance(companyWallet.getMoney());
        record.setSysUserId(sysUserId);
        record.setSysUserName(sysUserName);
        record.setSysUtime(time);
        record.setDiscountMoney(discountMoney);
        return insert(record);
    }

    /**
     * 企业钱包操作列表
     *
     * @param pageable
     * @return
     */
    @Override
    public Page<CompanyWalletUserRecordListDto> companyWalletUserRecordListPage(Pageable<CompanyWalletUserRecordQueryDto> pageable) {
        SysUser sysUser = sysUserService.getCurrentUser();
        Company company = companyService.selectCompanyBySysuserId(sysUser.getId());
        if (company == null) {
            LeaseException.throwSystemException(LeaseExceEnums.COMPANY_NOT_BIND_SYSTEM_EXIST);
        }
        Integer companyId = company.getId();
        logger.info("ids:{}", companyId);
        CompanyWalletUserRecordQueryDto queryDto = pageable.getQuery();
        if (queryDto == null) {
            queryDto = new CompanyWalletUserRecordQueryDto();
        }
        if (!ParamUtil.isNullOrEmptyOrZero(companyId)) {
            queryDto.setCompanyId(companyId);
        } else {
            return new Page<>();
        }

        Page<CompanyWalletUserRecordListDto> userRecordListDtoPage = new Page<>();
        Integer pagesize = pageable.getSize();
        Integer current = pageable.getCurrent();
        Integer start = (current - 1) * pagesize;
        queryDto.setPagesize(pagesize);
        queryDto.setStart(start);
        queryDto.setWalletType(WalletEnum.DEPOSIT.getCode());
        logger.info("查询条件：{}", JSONObject.toJSONString(queryDto));
        int totalSize = companyWalletUseRecordDao.companyWalletUserRecordListCount(queryDto);
        List<CompanyWalletUserRecordListDto> listDtos = companyWalletUseRecordDao.companyWalletUserRecordListPage(queryDto);
        handleList(listDtos);
        BeanUtils.copyProperties(pageable, userRecordListDtoPage);
        userRecordListDtoPage.setRecords(listDtos);
        userRecordListDtoPage.setTotal(totalSize);

        return userRecordListDtoPage;
    }

    @Override
    public Page<CompanyWalletUserRecordListDto> financeCompanyRecordList(Pageable<CompanyWalletUserRecordQueryDto> pageable) {

        CompanyWalletUserRecordQueryDto queryDto = pageable.getQuery();
        if (queryDto == null) {
            queryDto = new CompanyWalletUserRecordQueryDto();
        }
        String companyName = queryDto.getCompanyName();
        if(Objects.nonNull(companyName)){
            //兼容模糊查询，返回企业id的列表
            List<Integer> companyIds = companyService.getCompanyIdList(companyName);
            queryDto.setCompanyIds(companyIds);
        }

        Page<CompanyWalletUserRecordListDto> userRecordListDtoPage = new Page<>();
        Integer pagesize = pageable.getSize();
        Integer current = pageable.getCurrent();
        Integer start = (current - 1) * pagesize;
        queryDto.setPagesize(pagesize);
        queryDto.setStart(start);
        queryDto.setWalletType(WalletEnum.DEPOSIT.getCode());
        logger.info("查询条件：{}", JSONObject.toJSONString(queryDto));
        int totalSize = companyWalletUseRecordDao.companyWalletUserRecordListCount(queryDto);
        List<CompanyWalletUserRecordListDto> listDtos = companyWalletUseRecordDao.companyWalletUserRecordPage(queryDto);
        handleList(listDtos);
        BeanUtils.copyProperties(pageable, userRecordListDtoPage);
        userRecordListDtoPage.setRecords(listDtos);
        userRecordListDtoPage.setTotal(totalSize);

        return userRecordListDtoPage;
    }

    private void handleList( List<CompanyWalletUserRecordListDto> listDtos){
        for (CompanyWalletUserRecordListDto listDto : listDtos) {

            if (!ParamUtil.isNullOrEmptyOrZero(listDto.getOperationType())) {
                listDto.setOperationTypeName(CompanyUserPayType.getName(listDto.getOperationType()));
            }

            int walletType = listDto.getOperationType().intValue();
            //下面都是方便前端展示
            if(walletType == 8 || walletType == 10 ){  //方便前端显示，吧企业名称set到nickname，前端统一取nickname
                listDto.setNickName(listDto.getWalletName());
            }

            Double money = (Double)listDto.getMoney();
            Double discountMoney = (Double)listDto.getDiscountMoney();
            if(walletType == 7 || walletType == 3 || walletType == 4 ||  walletType == 10 || walletType == 11){
                if(money > 0){
                    listDto.setMoney("-" + money );
                }
                if(discountMoney > 0){
                    listDto.setDiscountMoney("-" + discountMoney );
                }
            } else {
                if(money > 0){
                    listDto.setMoney("+" + money);
                }
                if(discountMoney > 0){
                    listDto.setDiscountMoney("+" + discountMoney);
                }

            }

        }

    }


}
