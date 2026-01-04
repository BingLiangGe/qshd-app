package com.gizwits.lease.device.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.device.entity.OperationRecord;
import com.gizwits.lease.device.entity.dto.OperationRecordDto;
import com.gizwits.lease.device.entity.dto.OperationRecordResultDto;


/**
 * 故障仓操作记录
 */
public interface IOperationRecordService extends IService<OperationRecord> {

    /**
     * 分页查询
     * @return
     */
    Page<OperationRecordResultDto> listPage(Pageable<OperationRecordDto> pageable);

    /**
     * 每天故障电池数
     * @param time
     * @return
     */
    Integer getFault(String time);

}
