package com.gizwits.lease.benefit.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.gizwits.lease.benefit.entity.ShareBenefitRuleModifyRecord;
import com.gizwits.lease.benefit.dao.ShareBenefitRuleModifyRecordDao;
import com.gizwits.lease.benefit.service.ShareBenefitRuleModifyRecordService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * <p>
 * 分润规则修改记录 服务实现类
 * </p>
 *
 * @author 
 * @since 2017-12-15
 */
@Service
public class ShareBenefitRuleModifyRecordServiceImpl extends ServiceImpl<ShareBenefitRuleModifyRecordDao, ShareBenefitRuleModifyRecord> implements ShareBenefitRuleModifyRecordService {

    @Override
    public Integer countRuleModifyRecord(String ruleId, Date startTime, Date endTime) {
        Wrapper<ShareBenefitRuleModifyRecord> wrapper = new EntityWrapper<>();
        wrapper.eq("rule_id", ruleId);
        if (startTime != null) {
            wrapper.ge("ctime", startTime);
        }
        if (endTime != null) {
            wrapper.lt("ctime", endTime);
        }
        return selectCount(wrapper);
    }

    @Override
    public boolean saveModifyRuleRecord(String ruleId, Integer sysUserId, Date modifyTime) {
        ShareBenefitRuleModifyRecord record = new ShareBenefitRuleModifyRecord();
        record.setCtime(modifyTime);
        record.setRuleId(ruleId);
        record.setSysUserId(sysUserId);
        return insert(record);
    }
}
