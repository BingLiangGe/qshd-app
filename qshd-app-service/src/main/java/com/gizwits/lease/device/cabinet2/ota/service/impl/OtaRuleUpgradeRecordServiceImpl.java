package com.gizwits.lease.device.cabinet2.ota.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.cabinet2ota.dao.OtaRuleUpgradeRecordDao;
import com.gizwits.lease.device.cabinet2.ota.dto.OtaRuleUpgradeRecordDto;
import com.gizwits.lease.device.cabinet2.ota.entity.OtaRuleUpgradeRecord;
import com.gizwits.lease.device.cabinet2.ota.service.OtaRuleUpgradeRecordService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Objects;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author zsy
 * @since 2020-05-08
 */
@Service
public class OtaRuleUpgradeRecordServiceImpl extends ServiceImpl<OtaRuleUpgradeRecordDao, OtaRuleUpgradeRecord> implements OtaRuleUpgradeRecordService {


    @Override
    public Page<OtaRuleUpgradeRecord> pageList(Pageable<OtaRuleUpgradeRecordDto> pageable) {
        OtaRuleUpgradeRecordDto query = pageable.getQuery();
        Date beginTime = query.getBeginTime();
        Date endTime = query.getEndTime();
        String ruleSno = query.getRuleSno();

        EntityWrapper<OtaRuleUpgradeRecord> wrapper = new EntityWrapper<> ();
        if(Objects.nonNull(beginTime)){
            wrapper.ge("ctime", beginTime);
        }
        if(Objects.nonNull(endTime)){
            wrapper.le("ctime", endTime);
        }
        if(Objects.nonNull(ruleSno)){
            wrapper.eq("rule_sno", ruleSno);
        }
        Page<OtaRuleUpgradeRecord> page = new Page<> ();
        page.setSize (pageable.getSize());
        page.setCurrent (pageable.getCurrent());
        Page<OtaRuleUpgradeRecord> recordPage = selectPage (page,wrapper);
        return recordPage;
    }
}
