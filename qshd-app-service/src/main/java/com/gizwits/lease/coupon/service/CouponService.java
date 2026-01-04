package com.gizwits.lease.coupon.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.coupon.dto.*;
import com.gizwits.lease.coupon.entity.Coupon;
import com.gizwits.lease.coupon.entity.CouponKey;

import java.util.Date;
import java.util.List;

/**
 * 优惠券模板业务实现接口
 */
public interface CouponService extends IService<Coupon> {

    void generateData(CouponDto coupon);

    /**
     * 电池找回，财务审批退回审批天数优惠券
     * @param cardRemandDto
     */
    CouponKey generateRemandCard(CouponCardRemandDto cardRemandDto);

    /**
     * 新增Coupon
     * @param dto
     */
    boolean addCoupon(ModifyCouponDto dto);

    /**
     * 根据优惠券类型和时间查询优惠券模板
     * @param grantCondition  条件
     * @param date
     * @return
     */
    List<Coupon> getCouponByTypeAndTime(Integer grantCondition, Date date, String province, String city);

    /**
     * 根据优惠券类型和时间查询  定制类型  模板
     * @param grantCondition  条件
     * @param date
     * @return
     */
    Coupon getCustomizedCouponByTypeAndTime(Integer grantCondition, Date date, String province, String city);

    /**
     * 发放优惠券，生成12位的优惠券CouponKey
     * @param coupon
     * @param userId
     */
    CouponKey generateDataLong(Coupon coupon, Integer userId);

    /**
     * 分页接口
     * @param pageable
     * @return
     */
    Page<CouponModelDto> getPage(Pageable<CouponQueryDto> pageable);

    /**
     * 优惠券发放
     * @param dto
     * @return
     */
    String grant(CouponGrantDto dto);

    /**
     * 取消/下架优惠券模板
     * @param dto
     * @return
     */
    boolean update(CouponUpdateDto dto);


    /**
     * 活动审批分页接口
     * @param pageable
     * @return
     */
    Page<CouponApprovalDto> getApprovalPage(Pageable<CouponQueryDto> pageable);

    /**
     * 财务审批优惠券模板  1 同意  2 拒绝
     * @param dto
     * @return
     */
    boolean updateApproval(CouponGrantDto dto);

    /** 详情 */
    CouponApprovalDto getApprovalDetail(Integer couponId);

}
