package com.gizwits.lease.leasecar.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.lease.leasecar.dto.GetLeaseCarSetMealDTO;
import com.gizwits.lease.leasecar.entity.LeaseCarModel;
import com.gizwits.lease.leasecar.vo.LeaseCarModelVO;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * 车电租赁车辆型号表
 *
 * @author Bruce
 * @email tiancaiboshuai@163.com
 * @date 2020-08-07 11:06:59
 */
public interface LeaseCarModelDao extends BaseMapper<LeaseCarModel> {

    /**
     * 获取当前城市在租车辆的最小租金 且是有库存的
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/08/07 14:56
     * @return java.math.BigDecimal
     **/
    BigDecimal queryMinRent(GetLeaseCarSetMealDTO dto);

    /**
     * 获取当前城市在租车辆的最大租金 且是有库存的
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/08/07 14:57
     * @return java.math.BigDecimal
     **/
    BigDecimal queryMaxRent(GetLeaseCarSetMealDTO dto);

    /**
     * 获取当前城市在租车辆列表 且是有库存的
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/08/07 16:23
     * @param dto
     * @return java.util.List<com.gizwits.lease.leasecar.vo.LeaseCarModelVO>
     **/
    List<LeaseCarModelVO> queryLeaseCarDetailsList(GetLeaseCarSetMealDTO dto);

    /**
     * 获取车辆详情
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/08/07 16:37
     * @param id
     * @return com.gizwits.lease.leasecar.vo.LeaseCarModelVO
     **/
    LeaseCarModelVO queryLeaseCarDetailsById(@Param("id") Integer id);


}
