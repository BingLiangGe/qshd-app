package com.gizwits.lease.coupon.service;

import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.lease.coupon.dao.CouponKeyDao;
import com.gizwits.lease.coupon.dto.CouponDataDto;
import com.gizwits.lease.coupon.entity.Coupon;
import com.gizwits.lease.coupon.entity.CouponKey;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.lease.coupon.vo.CouponKeyVo;
import com.gizwits.lease.user.dto.OpenCityActivityDto;
import com.gizwits.lease.user.dto.OpenCityCouponDto;
import com.gizwits.lease.user.dto.UserGiveMoneyDto;
import com.gizwits.lease.user.entity.User;

import java.io.IOException;
import java.io.Serializable;
import java.util.HashMap;
import java.util.List;

/**
 * <p>
 * 优惠券-兑换码 服务类
 * </p>
 *
 * @author fuzball
 * @since 2018-08-09
 */
public interface CouponKeyService extends IService<CouponKey> {

    //TODO 添加一个兑换码
    /**
     * 添加一个兑换码
     * @param couponKey
     */
	void add(CouponKey couponKey);

	//TODO 兑换key到优惠券

    /**
     * 兑换key到优惠券
     * @param couponKeyVo
     * @param user
     * @return
     */
    boolean ExchangeKey(CouponKeyVo couponKeyVo, User user);


    @Override
    List<CouponKey> selectBatchIds(List<? extends Serializable> idList);


    /**
     * 根据 用户id 省份 城市  查看是否有返点卷
     * @param couponDataDto
     * @return
     */
    Integer couponReturn(CouponDataDto couponDataDto) throws IOException;


    /**
     * 修改返点用户卷status为已领用
     * @param couponDataDto
     */
    boolean updateCouponReturn(CouponDataDto couponDataDto);

    /**
     *  单个coupon模板发放优惠券
     * @param coupon 优惠券模板
     * @param userIds 用户id
     * @param coupon 发放原因
     * @return
     */
    String grant(Coupon coupon,List<Integer> userIds,String reason);


    /**
     * 根据用户id领取优惠券
     * @param
     * @return
     */
    HashMap<String,Object> getCouponByUser();

    /**
     * 返回领取优惠券的状态
     * @return
     */
    boolean getCouponStatu();

    /**
     * 分享优惠券详情
     * @param couponDataId couponDate  id
     * @return
     */
    CouponDataDto getGiveCouponDetail(String couponDataId);

    /**
     * 领取红包（包括注册登录操作）
     * @return
     */
    Boolean getReceiveMoney(UserGiveMoneyDto dto);

    /**
     * 开仓钜惠，开城1重礼
     * @return
     */
    OpenCityCouponDto getOpenCityCoupon(OpenCityActivityDto dto);

    /**
     * 领取优惠券
     * @param coupon
     * @param user
     * @param reason
     * @return
     */
    boolean receiveCoupon(Coupon coupon,User user,String reason);

    /**
     * 检查优惠券活动是否有效
     * 是否在活动时间内
     * 是否状态符合预期
     * @param coupon
     * @param user
     * @return
     */
    boolean checkActiveCoupon(Coupon coupon,User user);



}
