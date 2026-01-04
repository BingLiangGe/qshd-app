package com.gizwits.lease.dms.service.impl;

import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.dms.dao.DmsProductMapper;
import com.gizwits.lease.dms.device.dto.ProductQueryDto;
import com.gizwits.lease.dms.device.entity.DmsProduct;
import com.gizwits.lease.dms.service.IDmsProductService;
import com.gizwits.lease.product.dto.ProductDto;
import com.gizwits.lease.util.PageUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * dms产品实现类
 */
@Service
public class DmsProductServiceImpl extends ServiceImpl<DmsProductMapper,DmsProduct> implements IDmsProductService {

    @Autowired
    private DmsProductMapper dmsProductMapper;

    @Override
    public Page<DmsProduct> pageList(Pageable<ProductQueryDto> pageable) {
        List<DmsProduct> list = dmsProductMapper.list();
        return PageUtil.buildPageData(pageable,list,list.size());
    }
}
