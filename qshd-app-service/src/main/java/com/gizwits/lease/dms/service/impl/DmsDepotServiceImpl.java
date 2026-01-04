package com.gizwits.lease.dms.service.impl;

import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.dms.dao.DmsDepotMapper;
import com.gizwits.lease.dms.device.dto.DepotDto;
import com.gizwits.lease.dms.device.entity.DmsDepot;
import com.gizwits.lease.dms.service.IDmsDepotService;
import com.gizwits.lease.util.PageUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 仓库业务实现类
 */
@Service
public class DmsDepotServiceImpl extends ServiceImpl<DmsDepotMapper,DmsDepot> implements IDmsDepotService {

    @Autowired
    private DmsDepotMapper dmsDepotMapper;

    @Override
    public Page<DmsDepot> list(Pageable<DepotDto> queryPageable) {
        DepotDto depotDto = queryPageable.getQuery();
        List<DmsDepot> list = dmsDepotMapper.list(depotDto);
        return PageUtil.buildPageData(queryPageable,list,list.size());
    }

    @Override
    public List<Integer> getDepotIdByAscriptionId(Integer ascriptionId, Integer type) {
        List<Integer> ids = dmsDepotMapper.getDepotById(ascriptionId, type);
        return ids;
    }
}
