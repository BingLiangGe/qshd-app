package com.gizwits.lease.coupon.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.lease.coupon.entity.Coupon;
import org.apache.ibatis.annotations.Param;

import java.util.Date;

/**
 * 优惠券数据访问Dao
 */
public interface CouponDao extends BaseMapper<Coupon> {

    /**
     * 查询定制的老带新活动
     * @param grantCondition
     * @param date
     * @param province
     * @param city
     * @return
     */
    Coupon getCouponByCityAndDate(@Param("grantCondition")Integer grantCondition, @Param("date") Date date, @Param("province") String province, @Param("city") String city);

}
