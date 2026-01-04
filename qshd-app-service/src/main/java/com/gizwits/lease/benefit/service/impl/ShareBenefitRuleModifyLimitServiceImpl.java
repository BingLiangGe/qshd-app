package com.gizwits.lease.benefit.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.boot.utils.DateKit;
import com.gizwits.lease.benefit.dao.ShareBenefitRuleModifyLimitDao;
import com.gizwits.lease.benefit.dto.ShareBenefitRuleModifyLimitDto;
import com.gizwits.lease.benefit.entity.ShareBenefitRuleModifyLimit;
import com.gizwits.lease.benefit.entity.ShareBenefitSheet;
import com.gizwits.lease.benefit.service.ShareBenefitRuleModifyLimitService;
import com.gizwits.lease.benefit.service.ShareBenefitRuleModifyRecordService;
import com.gizwits.lease.benefit.service.ShareBenefitSheetService;
import com.gizwits.lease.enums.PeriodUnit;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.manager.entity.Manufacturer;
import com.gizwits.lease.manager.service.ManufacturerService;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 分润规则修改次数限制 服务实现类
 * </p>
 *
 * @author 
 * @since 2017-12-15
 */
@Service
public class ShareBenefitRuleModifyLimitServiceImpl extends ServiceImpl<ShareBenefitRuleModifyLimitDao, ShareBenefitRuleModifyLimit> implements ShareBenefitRuleModifyLimitService {

    @Autowired
    private ShareBenefitSheetService shareBenefitSheetService;

    @Autowired
    private ShareBenefitRuleModifyRecordService shareBenefitRuleModifyRecordService;

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private ManufacturerService manufacturerService;

    @Override
    public boolean saveRuleModifyLimit(ShareBenefitRuleModifyLimitDto dto, Integer sysUserId) {
        ShareBenefitRuleModifyLimit ruleModifyLimit = new ShareBenefitRuleModifyLimit();
        BeanUtils.copyProperties(dto, ruleModifyLimit);
        if (dto.getStartTime() == null) {
            Date startTime = DateKit.formatString2Date("00:00:00", "HH:mm:ss");
            ruleModifyLimit.setStartTime(startTime);
        }
        if (dto.getEndTime() == null) {
            Date endTime = DateKit.formatString2Date("23:59:59", "HH:mm:ss");
            ruleModifyLimit.setEndTime(endTime);
        }
        ruleModifyLimit.setWeekdays(StringUtils.join(dto.getWeekdayList(), ","));
        ruleModifyLimit.setSysUserId(sysUserId);
        ruleModifyLimit.setCtime(new Date());
        baseMapper.insertOrUpdate(ruleModifyLimit);
        return true;
    }

    @Override
    public ShareBenefitRuleModifyLimitDto getRuleModifyLimitDetail(Integer sysUserId) {
        ShareBenefitRuleModifyLimit ruleModifyLimit = selectOne(new EntityWrapper<ShareBenefitRuleModifyLimit>().eq("sys_user_id", sysUserId));
        ShareBenefitRuleModifyLimitDto dto = new ShareBenefitRuleModifyLimitDto();
        if (ruleModifyLimit == null) {
            return dto;
        }
        BeanUtils.copyProperties(ruleModifyLimit, dto);
        List<String> weekdaysList = Arrays.asList(StringUtils.splitByWholeSeparator(ruleModifyLimit.getWeekdays(), ","));
        List<Integer> weekdays = weekdaysList.stream().map(Integer::new).collect(Collectors.toList());
        dto.setWeekdayList(weekdays);
        return dto;
    }

    @Override
    public boolean canModifyRule(String ruleId, Integer sysUserId, Date modifyTime) {
        ShareBenefitRuleModifyLimit ruleModifyLimit = getManufacturerRuleModifyLimit(sysUserId);
        if (ruleModifyLimit == null) {
            return true;
        }

        // 可允许修改时段 时间限制
        if (!isModifyTimeAvailable(modifyTime, ruleModifyLimit.getStartTime(), ruleModifyLimit.getEndTime())) {
            return false;
        }

        // 可允许修改时段 星期几限制
        if (!isWeekdayAvailable(modifyTime, ruleModifyLimit)) {
            return false;
        }


        Date firstBillTime = getFistBillTimeForRule(ruleId);
        if (firstBillTime == null) {
            // 首次账单生成前可修改次数限制
            Integer modifyTimes = shareBenefitRuleModifyRecordService.countRuleModifyRecord(ruleId, null, null);
            if (modifyTimes >= ruleModifyLimit.getBeforeBillLimit()) {
                return false;
            }
        } else {
            // 周期内可修改次数限制
            Integer modifyTimes = countModifyRecordByPeriod(ruleId, ruleModifyLimit, modifyTime, firstBillTime);
            if (modifyTimes >= ruleModifyLimit.getPeriodLimit()) {
                return false;
            }
        }

        return true;
    }

    /**
     * 获取分润规则修改限制
     * @param sysUserId
     */
    private ShareBenefitRuleModifyLimit getManufacturerRuleModifyLimit(Integer sysUserId) {
        SysUser manufacturer = getManufacturer(sysUserId);
        if (manufacturer == null) {
            LeaseException.throwSystemException(LeaseExceEnums.MANUFACTURER_NOT_EXIST);
        }
        return selectOne(new EntityWrapper<ShareBenefitRuleModifyLimit>().eq("sys_user_id", manufacturer.getId()));
    }

    /**
     * 查找厂商账号
     * @param sysUserId
     * @return
     */
    private SysUser getManufacturer(Integer sysUserId) {
        SysUser sysUser = sysUserService.selectById(sysUserId);
        if (sysUser == null) {
            return null;
        }
        List<Manufacturer> manufacturers = manufacturerService.selectList(new EntityWrapper<Manufacturer>().eq("sys_user_id", sysUserId).eq("is_deleted", 0));
        if (CollectionUtils.isNotEmpty(manufacturers)) {
            return sysUser;
        }
        if (sysUserId.equals(sysUser.getSysUserId())) {
            return null;
        }
        return getManufacturer(sysUser.getSysUserId());
    }

    /**
     * 查询分润账单首次生成时间
     * @param ruleId
     * @return
     */
    private Date getFistBillTimeForRule(String ruleId) {
        Wrapper<ShareBenefitSheet> wrapper = new EntityWrapper<>();
        wrapper.eq("rule_id", ruleId).orderBy("ctime");
        List<ShareBenefitSheet> shareBenefitSheetList = shareBenefitSheetService.selectList(wrapper);
        if (shareBenefitSheetList.size() > 0) {
            return shareBenefitSheetList.get(0).getCtime();
        } else {
            return null;
        }
    }

    /**
     * 查询所在周期内分润规则修改次数
     */
    private Integer countModifyRecordByPeriod(String ruleId, ShareBenefitRuleModifyLimit ruleModifyLimit, Date modifyTime, Date firstBillTime) {
        Date startTime = firstBillTime;
        if (modifyTime.compareTo(startTime) >= 0) {
            Date endTime = getPeriodEndTime(startTime, ruleModifyLimit);
            while (modifyTime.compareTo(endTime) >= 0) {
                startTime = endTime;
                endTime = getPeriodEndTime(startTime, ruleModifyLimit);
            }
            // startTime <= modifyTime < endTime
            return shareBenefitRuleModifyRecordService.countRuleModifyRecord(ruleId, startTime, endTime);
        } else {
            return 0;
        }
    }

    private Date getPeriodEndTime(Date startTime, ShareBenefitRuleModifyLimit ruleModifyLimit) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(startTime);
        if (ruleModifyLimit.getPeriodUnit().equals(PeriodUnit.YEAR.getCode())) {
            calendar.add(Calendar.YEAR, 1);
        } else if (ruleModifyLimit.getPeriodUnit().equals(PeriodUnit.MONTH.getCode())) {
            calendar.add(Calendar.MONTH, 1);
        } else {
            calendar.add(Calendar.YEAR, 1);
        }
        return calendar.getTime();
    }

    private boolean isModifyTimeAvailable(Date modifyTime, Date startTime, Date endTime) {
        LocalTime modifyLocalTime = LocalDateTime.ofInstant(modifyTime.toInstant(), ZoneId.systemDefault()).toLocalTime();
        LocalTime startLocalTime = LocalDateTime.ofInstant(startTime.toInstant(), ZoneId.systemDefault()).toLocalTime();
        LocalTime endLocalTime = LocalDateTime.ofInstant(endTime.toInstant(), ZoneId.systemDefault()).toLocalTime();
        return (modifyLocalTime.compareTo(startLocalTime) >= 0) && (modifyLocalTime.compareTo(endLocalTime) <= 0);
    }

    private boolean isWeekdayAvailable(Date modifyTime, ShareBenefitRuleModifyLimit ruleModifyLimit) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(modifyTime);
        boolean isFirstSunday = (calendar.getFirstDayOfWeek() == Calendar.SUNDAY);
        Integer weekday = calendar.get(Calendar.DAY_OF_WEEK);
        if(isFirstSunday){
            weekday = weekday - 1;
            if(weekday == 0){
                weekday = 7;
            }
        }
        List<String> availableWeekdays = Arrays.asList(StringUtils.splitByWholeSeparator(ruleModifyLimit.getWeekdays(), ","));
        return availableWeekdays.contains(weekday.toString());
    }
}
