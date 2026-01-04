package com.gizwits.lease.coupon.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.coupon.dto.CouponDataDetailDto;
import com.gizwits.lease.coupon.dto.CouponDataDto;
import com.gizwits.lease.coupon.dto.CouponDataQueryDto;
import com.gizwits.lease.coupon.dto.CouponRecord;
import com.gizwits.lease.coupon.entity.CouponData;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.lease.coupon.entity.CouponKey;


import java.util.HashMap;
import java.util.List;

/**
 * <p>
 * 优惠券-用户领取使用情况 服务类
 * </p>
 *
 * @author fuzball
 * @since 2018-08-09
 */
public interface CouponDataService extends IService<CouponData> {
    /**
     * 获取我的优惠券列表
     * @param pageable
     * @return
     */
    Page<CouponDataDto> listPage(Pageable<CouponDataDto> pageable);

    /**
     * 通过openId查询我的优惠券
     * @param pageable
     * @param used    使用状态
     * @return
     */
    Page<CouponDataDto> listPage(Pageable<CouponDataDto> pageable, Integer used);

    /**
     * 使用优惠券
     * @param couponDataDto
     * @return
     */
    boolean used (CouponDataDto couponDataDto);

    /**
     * 当前用户返点卷总数
     * @param couponDataDto
     * @return
     */
    Integer couponRtrunCount(CouponDataDto couponDataDto);

    /**
     * 当前用户返点卷列表
     * @param couponDataDto
     * @return
     */
    HashMap<String, Object> couponReturnList(CouponDataDto couponDataDto);

    /**
     * 发放优惠券，插入couponData
     * @param couponKey
     * @return
     */
    boolean generateCouponData(CouponKey couponKey, String reason, String userName);


    /**
     * 查询一模板对于一个人创建优惠券的数量
     * @param couponId 优惠券模板id
     * @param userId 用户id
     * @return
     */
    Integer getCouponCount(Integer couponId,Integer userId);

    /**
     * 查询一个优惠券模板创建的优惠券数量
     * @param couponId
     * @return
     */
    Integer getTypeCount(Integer couponId);

    /**
     * 分页接口
     * @param pageable
     * @return
     */
    Page<CouponDataDetailDto> getDetailPage(Pageable<CouponDataQueryDto> pageable);

    /**
     * 获取 模板详情财务记录
     * @param couponId
     * @return
     */
    CouponRecord getCouponRecord(Integer couponId);

    /**
     * 移动端当前用户返点卷列表
     * @param couponDataDto
     * @return
     */
    List<CouponData> appCouponReturnList(CouponDataDto couponDataDto);


    /**
     * 判断优惠券是否可用
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/06/03 19:53
     * @param couponData
     * @return java.lang.Integer
     **/
    Integer checkCouponIsUsable(CouponData couponData);

    /**
     * 插入couponData,返回couponData
     * @param couponKey
     * @return
     */
    CouponData insertCouponData(CouponKey couponKey, String reason, String userName);

}
