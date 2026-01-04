package com.gizwits.lease.benefit.service;

import com.gizwits.lease.benefit.dto.ShareBenefitRuleModifyLimitDto;
import com.gizwits.lease.benefit.entity.ShareBenefitRuleModifyLimit;
import com.baomidou.mybatisplus.service.IService;

import java.util.Date;

/**
 * <p>
 * 分润规则修改次数限制 服务类
 * </p>
 *
 * @author 
 * @since 2017-12-15
 */
public interface ShareBenefitRuleModifyLimitService extends IService<ShareBenefitRuleModifyLimit> {

    /**
     * 设置分润规则修改次数限制
     * @param dto
     * @param sysUserId 厂商系统用户账号
     * @return
     */
	boolean saveRuleModifyLimit(ShareBenefitRuleModifyLimitDto dto, Integer sysUserId);

    /**
     * 查询分润规则修改次数限制
     */
    ShareBenefitRuleModifyLimitDto getRuleModifyLimitDetail(Integer sysUserId);

    /**
     * 是否可以修改分润规则
     * @param ruleId
     * @param sysUserId 修改者的系统用户账号
     * @param modifyTime
     * @return
     */
	boolean canModifyRule(String ruleId, Integer sysUserId, Date modifyTime);
}
