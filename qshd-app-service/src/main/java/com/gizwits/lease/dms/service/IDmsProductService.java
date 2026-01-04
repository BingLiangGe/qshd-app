package com.gizwits.lease.dms.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.dms.device.dto.ProductQueryDto;
import com.gizwits.lease.dms.device.entity.DmsProduct;

/**
 * dms产品业务接口类
 */
public interface IDmsProductService extends IService<DmsProduct> {

    Page<DmsProduct> pageList(Pageable<ProductQueryDto> pageable);

}
