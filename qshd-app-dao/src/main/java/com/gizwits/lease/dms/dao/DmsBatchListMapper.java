package com.gizwits.lease.dms.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.dms.device.dto.DmsBatchListDto;
import com.gizwits.lease.dms.device.entity.DmsBatchList;
import com.gizwits.lease.dms.dto.RecordDto;

import java.util.List;

/**
 * 批次列表Dao
 */
public interface DmsBatchListMapper extends BaseMapper<DmsBatchList> {

    /**
     * 批次电池记录
     * @param recordDto
     * @return
     */
    List<DmsBatchListDto> batchBatteryPage(RecordDto recordDto);


    /**
     * 退货电池记录
     * @param recordDto
     * @return
     */
    Page<DmsBatchListDto> retrunBatchBatteryPage(RecordDto recordDto);

}
