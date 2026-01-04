package com.gizwits.lease.device.cabinet2.ota.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.device.cabinet2.ota.dto.OtaRuleUpgradeRecordDto;
import com.gizwits.lease.device.cabinet2.ota.entity.OtaRuleUpgradeRecord;
import com.baomidou.mybatisplus.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author zsy
 * @since 2020-05-08
 */
public interface OtaRuleUpgradeRecordService extends IService<OtaRuleUpgradeRecord> {

    Page<OtaRuleUpgradeRecord> pageList(Pageable<OtaRuleUpgradeRecordDto> pageable);

}
