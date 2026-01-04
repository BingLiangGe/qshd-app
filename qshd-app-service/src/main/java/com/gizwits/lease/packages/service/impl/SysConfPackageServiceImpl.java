package com.gizwits.lease.packages.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.lease.constant.ActivityType;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.packages.dao.TimePackageOrderBlockedDao;
import com.gizwits.lease.packages.dao.TimePackageOrderDao;
import com.gizwits.lease.packages.dto.*;
import com.gizwits.lease.packages.entity.TimePackageBlocked;
import  com.gizwits.lease.packages.service.SysConfPackageService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;

import com.gizwits.lease.packages.dao.SysConfPackageDao;

import com.gizwits.lease.packages.entity.SysConfPackage;

import com.gizwits.lease.packages.service.TimePackageOrderBlockedService;
import com.gizwits.lease.util.AreaUtil;
import com.gizwits.lease.util.PageUtil;
import lombok.extern.slf4j.Slf4j;

import org.slf4j.Logger;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 冻结月卡配置 服务实现类
 * </p>
 *
 * @author zsy
 * @since 2018-12-26
 */
@Service
@Slf4j
public class SysConfPackageServiceImpl extends ServiceImpl<SysConfPackageDao, SysConfPackage> implements SysConfPackageService {

    @Autowired
    private SysConfPackageDao sysConfPackageDao;

    @Autowired
    private TimePackageOrderBlockedDao timePackageOrderBlockedDao;

    @Autowired
    private TimePackageOrderBlockedService timePackageOrderBlockedService;

    @Override
    public SysConfPackage getSysConfPackage(String city) {
        //先查话查地区任务进行中，没有的所有的任务进行中的   //需求变更，先取地区，没有的话取全部
        SysConfPackage sysConfPackage = selectOne(new EntityWrapper<SysConfPackage>()
                .like("city", city)
                .eq("stat", ActivityType.HAVE_IN_HAND.getCode())
                .orderBy("function_open_time", false)
                .eq("is_delete", DeleteStatus.NOT_DELETED.getCode())
                .last("limit 1")
        );
        if(ParamUtil.isNullOrEmptyOrZero(sysConfPackage)){
            sysConfPackage = selectOne(new EntityWrapper<SysConfPackage>()
                    .eq("city", "全地区")
                    .eq("stat", ActivityType.HAVE_IN_HAND.getCode())
                    .orderBy("function_open_time", false)
                    .eq("is_delete", DeleteStatus.NOT_DELETED.getCode())
                    .last("limit 1")
            );
            return  sysConfPackage;
        }
        return  sysConfPackage;
    }

    @Override
    public SysConfPackage getSysConfPackageByUser(Integer userId, String city) {
        //根据userId、city查询是否有冻结的月卡
        TimePackageBlocked timePackageBlocked = timePackageOrderBlockedService.getTimePackageBlocked(userId, city);
        //如果有，根据活动id查询冻结活动
        SysConfPackage sysConfPackage = new SysConfPackage();
        if(!ParamUtil.isNullOrEmptyOrZero(timePackageBlocked)){
            sysConfPackage.setId(timePackageBlocked.getActivityId());
            return sysConfPackage = selectById(sysConfPackage);
        }
        //如果没有，则查询冻结活动
        sysConfPackage =  getSysConfPackage(city);
        return sysConfPackage;
    }

    @Override
    public boolean addSysConfPackage(SysConfPackageDto sysConfPackage) {
        //判断是否有重复时段任务
        check(sysConfPackage.getCity(),sysConfPackage.getFunctionOpenTime());
        //检查最大冻结时间是否超过活动天数
        check(sysConfPackage.getFunctionOpenTime(),sysConfPackage.getFunctionEndTime(),sysConfPackage.getBlockedPackageTime());
        SysConfPackage sysConfPackage1 = new SysConfPackage();
        //判断任务状态
        if((sysConfPackage.getFunctionOpenTime().before(new Date()) && sysConfPackage.getFunctionEndTime().after(new Date())) ||
                sysConfPackage.getFunctionOpenTime().getTime() == new Date().getTime()){ //进行中
            sysConfPackage1.setStat(ActivityType.HAVE_IN_HAND.getCode());
        } else if(sysConfPackage.getFunctionOpenTime().after(new Date())) { //未开始
            sysConfPackage1.setStat(ActivityType.WAIT_FOR_THE_START.getCode());
        } else { //已结束
            sysConfPackage1.setStat(ActivityType.ALREADY_BEGUN.getCode());
        }
        sysConfPackage1.setBlockedCount(sysConfPackage.getBlockedCount());
        sysConfPackage1.setBlockedPackageTime(sysConfPackage.getBlockedPackageTime());
        sysConfPackage1.setFunctionEndTime(sysConfPackage.getFunctionEndTime());
        sysConfPackage1.setFunctionOpenTime(sysConfPackage.getFunctionOpenTime());
        sysConfPackage1.setCity(sysConfPackage.getCity());
        sysConfPackage1.setCtime(new Date());
        sysConfPackage1.setUtime(new Date());
        sysConfPackage1.setIsDelete(DeleteStatus.NOT_DELETED.getCode());
        return insert(sysConfPackage1);
    }

    @Override
    public boolean updateSysConfPackage(SysConfPackageUpdateDto sysConfPackageDto) {
        //判断是否有重复时段任务
        check(sysConfPackageDto.getCity(),sysConfPackageDto.getFunctionOpenTime());
        //检查最大冻结时间是否超过活动天数
        check(sysConfPackageDto.getFunctionOpenTime(),sysConfPackageDto.getFunctionEndTime(),sysConfPackageDto.getBlockedPackageTime());
        SysConfPackage sysConfPackage = new SysConfPackage();
        sysConfPackage.setId(sysConfPackageDto.getId());
        sysConfPackage.setCity(sysConfPackageDto.getCity());
        sysConfPackage.setFunctionOpenTime(sysConfPackageDto.getFunctionOpenTime());
        sysConfPackage.setFunctionEndTime(sysConfPackageDto.getFunctionEndTime());
        sysConfPackage.setBlockedPackageTime(sysConfPackageDto.getBlockedPackageTime());
        sysConfPackage.setBlockedCount(sysConfPackageDto.getBlockedCount());
        sysConfPackage.setUtime(new Date());
        if((sysConfPackageDto.getFunctionOpenTime().before(new Date()) && sysConfPackageDto.getFunctionEndTime().after(new Date())) ||
                sysConfPackage.getFunctionOpenTime().getTime() == new Date().getTime()){ //进行中
            sysConfPackage.setStat(ActivityType.HAVE_IN_HAND.getCode());
        } else if(sysConfPackageDto.getFunctionOpenTime().after(new Date())) { //未开始
            sysConfPackage.setStat(ActivityType.WAIT_FOR_THE_START.getCode());
        } else { //已结束
            sysConfPackage.setStat(ActivityType.ALREADY_BEGUN.getCode());
        }
        return updateById(sysConfPackage);
    }

    @Override
    public boolean deleteSysConfPackage(Integer id) {
        SysConfPackage sysConfPackage = new SysConfPackage();
        sysConfPackage.setId(id);
        sysConfPackage.setIsDelete(DeleteStatus.DELETED.getCode());
        return updateById(sysConfPackage);
    }

    @Override
    public Page<SysConfPackageUpdateDto> pageList(Pageable<SysConfPackageQueryDto> pageable) {
        List<SysConfPackageUpdateDto> orderBaseListDtos = sysConfPackageDao.pageList(pageable,pageable.getQuery());
        return PageUtil.buildPageData(pageable,orderBaseListDtos,pageable.getTotal());
    }

    @Override
    public Page<SysConfPackageDetailDto> detailPageList(Pageable<SysConfPackageDetailQueryDto> pageable ) {
        List<SysConfPackageDetailDto> orderBaseListDtos = timePackageOrderBlockedDao.detailPageList(pageable,pageable.getQuery());
        return PageUtil.buildPageData(pageable,orderBaseListDtos,pageable.getTotal());
    }

    /**
     * 检查活动时间是否重复
     * @return
     */
    private void check(String city,Date functionOpenTime){
        //根据城市查询
        List<SysConfPackage> list = selectList(new EntityWrapper<SysConfPackage>()
                .eq("city", city)
                .eq("is_delete", DeleteStatus.NOT_DELETED.getCode())
        );
        //判断有没有重复时段的任务
        if(!ParamUtil.isNullOrEmptyOrZero(list)){
            for (SysConfPackage scp : list){
                //判断新增数据开始时间小于结束时间，即为重复
                if(functionOpenTime.before(scp.getFunctionEndTime())){
                    LeaseException.throwSystemException(LeaseExceEnums.TIME_REPETITION);
                }
            }
        }
    }

    /**
     * 检查最大冻结时间是否超过活动天数
     * @param functionOpenTime
     * @param functionEndTime
     * @param blockedPackageTime
     */
    private void check(Date functionOpenTime,Date functionEndTime,Integer blockedPackageTime){
        long n = functionEndTime.getTime() / 1000 / 60 / 60 / 24;
        long s = functionOpenTime.getTime() / 1000 / 60 / 60 / 24;
        int day = (int)(n - s);
        if(blockedPackageTime > day){
            LeaseException.throwSystemException(LeaseExceEnums.MORE_THAN_TOTAL_TIME);
        }


    }


}
