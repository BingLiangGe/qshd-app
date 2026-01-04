package com.gizwits.lease.integral.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.integral.RecordService;
import com.gizwits.lease.integral.dao.RecordDao;
import com.gizwits.lease.integral.dto.RecordQueryDto;
import com.gizwits.lease.integral.entity.Record;
import com.gizwits.lease.util.PageUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class RecordServiceImpl extends ServiceImpl<RecordDao,Record> implements RecordService {

    @Autowired
    private RecordDao recordDao;

    @Override
    public Page<Record> pageList(Pageable<RecordQueryDto> pageable) {
        EntityWrapper entityWrapper =  new EntityWrapper();
        RecordQueryDto recordQueryDto = pageable.getQuery();
        if(Objects.nonNull(recordQueryDto.getUserId())){
            entityWrapper.eq("user_id",recordQueryDto.getUserId());
        }
        if(Objects.nonNull(recordQueryDto.getUserName())){
            entityWrapper.like("user_name",recordQueryDto.getUserName());
        }
        if(Objects.nonNull(recordQueryDto.getStrategyKey())){
            entityWrapper.eq("strategy_key",recordQueryDto.getStrategyKey());
        }
        if(Objects.nonNull(recordQueryDto.getStartTime())){
            entityWrapper.ge("ctime",recordQueryDto.getStartTime());
        }
        if(Objects.nonNull(recordQueryDto.getEndTime())){
            entityWrapper.le("ctime",recordQueryDto.getEndTime());
        }
        Page<Record> recordPage = new Page<>();
        recordPage.setSize(pageable.getSize());
        recordPage.setCurrent(pageable.getCurrent());
        recordPage.setOrderByField("ctime");
        recordPage.setAsc(false);
        recordPage = selectPage(recordPage, entityWrapper);
        return recordPage;
    }

    @Override
    public List<Record> list(RecordQueryDto recordQueryDto) {
        EntityWrapper entityWrapper = new EntityWrapper();
        entityWrapper.eq("user_id",recordQueryDto.getUserId());
        entityWrapper.orderBy("ctime",false);
        entityWrapper.last("limit 10");
        return recordDao.selectList(entityWrapper);
    }
}
