package com.gizwits.lease.dms.service.impl;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.dms.dao.DmsBatteryLifeRecordMapper;
import com.gizwits.lease.dms.device.entity.DmsBatteryLifeRecord;
import com.gizwits.lease.dms.dto.RecordDto;
import com.gizwits.lease.dms.enums.BatteryStatus;
import com.gizwits.lease.dms.service.IDmsBatteryLifeRecordService;
import com.gizwits.lease.util.PageUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-01-16
 */
@Service
public class DmsBatteryLifeRecordServiceImpl extends ServiceImpl<DmsBatteryLifeRecordMapper, DmsBatteryLifeRecord> implements IDmsBatteryLifeRecordService {

    @Autowired
    DmsBatteryLifeRecordMapper dmsBatteryLifeRecordMapper;

    @Override
    public Page<RecordDto> page(Pageable<RecordDto> pageable) {
        RecordDto queryDto = pageable.getQuery();
        if (pageable.getCurrent() < 1) {
            pageable.setCurrent(1);
        }

        List<RecordDto> listCount = dmsBatteryLifeRecordMapper.pageRecor(queryDto);
        pageable.setTotal(listCount.size());

        queryDto.setBegin((pageable.getCurrent() - 1) * pageable.getSize());
        queryDto.setPageSize(pageable.getSize());


        List<RecordDto> list = dmsBatteryLifeRecordMapper.pageRecor(queryDto);
        Page<RecordDto> page = new Page<>();
        page.setSize(pageable.getSize());
        page.setCurrent(pageable.getCurrent());
        page.setTotal(pageable.getTotal());
        page.setRecords(list);
//        Page<RecordDto> page = PageUtil.buildPageData(pageable,list,pageable.getTotal());
        return page;
    }

    @Override
    public Page<DmsBatteryLifeRecord> batchBatteryPage(Pageable<RecordDto> pageable) {
        RecordDto recordDto = pageable.getQuery();
        List<DmsBatteryLifeRecord> lifeRecords = dmsBatteryLifeRecordMapper
                .selectList(new EntityWrapper<DmsBatteryLifeRecord>().eq("batch",recordDto.getBatch()));
        return PageUtil.buildPageData(pageable,lifeRecords,lifeRecords.size());
    }
}
