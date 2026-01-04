package com.gizwits.lease.leasecar.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.lease.leasecar.entity.LeaseCarShopSite;
import com.gizwits.lease.leasecar.vo.LeaseCarShopSiteVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 车电租赁商家站点表
 *
 * @author Bruce
 * @email tiancaiboshuai@163.com
 * @date 2020-08-07 11:06:59
 */
public interface LeaseCarShopSiteDao extends BaseMapper<LeaseCarShopSite> {

    /**
     * 获取当前城市商家可用的提货点
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/08/07 17:01
     * @param shopId
     * @return java.util.List<com.gizwits.lease.leasecar.vo.LeaseCarShopSiteVO>
     **/
    List<LeaseCarShopSiteVO> queryShopSiteList(@Param("shopId")Integer shopId,
                                               @Param("province") String province, @Param("city") String city);


    /**
     * 根据站点ID获取站点详情
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/08/11 15:36
     * @param id
     * @return com.gizwits.lease.leasecar.vo.LeaseCarShopSiteVO
     **/
    LeaseCarShopSiteVO queryShopSiteById(@Param("id") Integer id);

}
