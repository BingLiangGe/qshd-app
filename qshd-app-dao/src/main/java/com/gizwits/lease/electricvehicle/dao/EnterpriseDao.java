package com.gizwits.lease.electricvehicle.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.lease.electricvehicle.entity.Enterprise;

import java.util.List;

public interface EnterpriseDao extends BaseMapper<Enterprise> {

     /**
      * 根据商户名获取商户信息
      * @param name
      * @return
      */
     Enterprise selectByName(String name);

     /**
      * 商户集合
      * @param enterprise
      * @return
      */
     List<Enterprise> list(Enterprise enterprise);

}
