package com.gizwits.lease.electricvehicle.service;

import com.baomidou.mybatisplus.service.IService;
import com.gizwits.lease.electricvehicle.entity.Enterprise;

import java.util.List;

public interface EnterpriseService extends IService<Enterprise> {

    List<Enterprise> list(Enterprise queryPageable);

}
