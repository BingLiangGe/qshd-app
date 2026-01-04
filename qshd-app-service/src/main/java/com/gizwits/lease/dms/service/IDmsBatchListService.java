package com.gizwits.lease.dms.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.dms.device.dto.DmsBatchListDto;
import com.gizwits.lease.dms.device.entity.DmsBatchList;
import com.gizwits.lease.dms.dto.RecordDto;

/**
 * 批次列表业务接口
 */
public interface IDmsBatchListService extends IService<DmsBatchList> {
    /**
     * 批次电池记录
     * @param pageable
     * @return
     */
    Page<DmsBatchListDto> batchBatteryPage(Pageable<RecordDto> pageable);

    /**
     * 撤销
     * @param dmsBatchList
     * @return
     */
    boolean revoke(DmsBatchList dmsBatchList);

    /**
     * 退货电池记录
     * @param pageable
     * @return
     */
    Page<DmsBatchListDto> retrunBatchBatteryPage(Pageable<RecordDto> pageable);

}
