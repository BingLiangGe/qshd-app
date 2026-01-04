package com.gizwits.lease.dms.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.dms.device.entity.DmsBatteryLifeRecord;
import com.gizwits.lease.dms.dto.RecordDto;
import com.baomidou.mybatisplus.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-01-16
 */
public interface IDmsBatteryLifeRecordService extends IService<DmsBatteryLifeRecord> {

    /**
     * 流转记录分页
     * @param pageable
     * @return
     */
    Page<RecordDto> page(Pageable<RecordDto> pageable);

    /**
     * 批次电池记录
     * @param pageable
     * @return
     */
    Page<DmsBatteryLifeRecord> batchBatteryPage(Pageable<RecordDto> pageable);

}
