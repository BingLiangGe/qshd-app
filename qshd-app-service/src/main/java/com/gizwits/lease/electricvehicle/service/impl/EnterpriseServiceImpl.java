package com.gizwits.lease.electricvehicle.service.impl;

import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.electricvehicle.dao.EnterpriseDao;
import com.gizwits.lease.electricvehicle.entity.ElectricVehicle;
import com.gizwits.lease.electricvehicle.entity.Enterprise;
import com.gizwits.lease.electricvehicle.service.EnterpriseService;
import com.gizwits.lease.util.PageUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EnterpriseServiceImpl extends ServiceImpl<EnterpriseDao, Enterprise> implements EnterpriseService {

    @Autowired
    private EnterpriseDao enterpriseDao;

    @Override
    public List<Enterprise> list(Enterprise enterprise) {
        List<Enterprise> list = enterpriseDao.list(enterprise);
        return list;
    }
}
