package com.gizwits.lease.coupon.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.lease.coupon.entity.CouponActiveReceiveLog;
import com.gizwits.lease.coupon.dao.CouponActiveReceiveLogDao;
import com.gizwits.lease.coupon.service.CouponActiveReceiveLogService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.sql.Wrapper;

/**
 * <p>
 * 通用城市活动参与记录 服务实现类
 * </p>
 *
 * @author fuzball
 * @since 2020-05-21
 */
@Service
public class CouponActiveReceiveLogServiceImpl extends ServiceImpl<CouponActiveReceiveLogDao, CouponActiveReceiveLog> implements CouponActiveReceiveLogService {

    /**
     * 统计买一送一购买总数
     *
     * @param userId
     * @param buyActiveId
     * @return
     */
    @Override
    public Integer getBuyOneCount(Integer userId, Integer buyActiveId) {
        EntityWrapper<CouponActiveReceiveLog> wrapper=new EntityWrapper<>();
        wrapper.eq("user_id",userId);
        wrapper.eq("buy_one_active_id",buyActiveId);
        return selectCount(wrapper);
    }

    /**
     * 获取最后买一送一活动记录
     *
     * @param userId
     * @param buyActiveId
     * @return
     */
    @Override
    public CouponActiveReceiveLog getBuyOneReceiveLog(Integer userId, Integer buyActiveId) {
        EntityWrapper<CouponActiveReceiveLog> wrapper=new EntityWrapper<>();
        wrapper.eq("user_id",userId);
        wrapper.eq("buy_one_active_id",buyActiveId);
        wrapper.orderBy("id desc");
        wrapper.last("limit 1");
        return selectOne(wrapper);
    }
}
