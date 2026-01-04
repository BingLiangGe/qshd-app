package com.gizwits.lease.dms.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.dms.dao.DmsSupplierMapper;
import com.gizwits.lease.dms.device.dto.SupplierQueryDto;
import com.gizwits.lease.dms.device.entity.DmsSupplier;
import com.gizwits.lease.dms.service.IDmsSupplierService;
import com.gizwits.lease.util.PageUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 供应商业务实现类
 */
@Service
public class DmsSupplierServiceImpl extends ServiceImpl<DmsSupplierMapper,DmsSupplier> implements IDmsSupplierService {
    @Autowired
    DmsSupplierMapper dmsSupplierMapper;


    @Override
    public Page<DmsSupplier> pageList(Pageable<SupplierQueryDto> pageable) {
        List<DmsSupplier> list = dmsSupplierMapper.selectList(new EntityWrapper<DmsSupplier>()
                .orderBy("ctime",false));
        return PageUtil.buildPageData(pageable,list,list.size());
    }


}
