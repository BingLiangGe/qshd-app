package com.gizwits.lease.dms.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.dms.device.dto.SupplierQueryDto;
import com.gizwits.lease.dms.device.entity.DmsSupplier;


/**
 * 供应商业务接口类
 */
public interface IDmsSupplierService extends IService<DmsSupplier> {

//    List<DmsSupplier> list();

    /**
     * 分页查询供应商
     * @param pageable
     * @return
     */
    Page<DmsSupplier> pageList(Pageable<SupplierQueryDto> pageable);
}
