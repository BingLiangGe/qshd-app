package com.gizwits.lease.benefit.service;

import com.gizwits.lease.benefit.entity.ShareBenefitRuleModifyRecord;
import com.baomidou.mybatisplus.service.IService;

import java.util.Date;

/**
 * <p>
 * 分润规则修改记录 服务类
 * </p>
 *
 * @author 
 * @since 2017-12-15
 */
public interface ShareBenefitRuleModifyRecordService extends IService<ShareBenefitRuleModifyRecord> {

    /**
     * 查询分润规则修改次数
     * @param ruleId
     * @param startTime
     * @param endTime
     * @return
     */
    Integer countRuleModifyRecord(String ruleId, Date startTime, Date endTime);


    /**
     * 保存修改记录
     */
    boolean saveModifyRuleRecord(String ruleId, Integer sysUserId, Date modifyTime);
}
