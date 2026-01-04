package com.gizwits.lease.integral;

import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.integral.dto.RecordQueryDto;
import com.gizwits.lease.integral.entity.Record;

import java.util.List;

/**
 * 积分记录 业务类
 */
public interface RecordService extends IService<Record> {

    Page<Record> pageList(Pageable<RecordQueryDto> pageable);

    List<Record> list(RecordQueryDto recordQueryDto);

}
