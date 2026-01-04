package com.gizwits.lease.dms.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.lease.dms.device.entity.DmsProduct;

import java.util.List;

public interface DmsProductMapper extends BaseMapper<DmsProduct> {

    List<DmsProduct> list();

}
