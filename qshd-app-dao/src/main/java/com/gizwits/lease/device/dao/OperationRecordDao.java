package com.gizwits.lease.device.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.lease.device.entity.OperationRecord;
import com.gizwits.lease.device.entity.dto.OperationRecordDto;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface OperationRecordDao extends BaseMapper<OperationRecord> {

    /**
     * 故障仓操作记录分页查询
     * @param operationRecord
     * @return
     */
    List<OperationRecord> listPage(OperationRecordDto operationRecord);

    Integer getListCount(OperationRecordDto depositQueryDto);

    List<OperationRecord> getFault(@Param("time")String time);

}
