package com.gizwits.lease.coupon.dao;

import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.coupon.dto.CouponDataDetailDto;
import com.gizwits.lease.coupon.dto.CouponDataDto;
import com.gizwits.lease.coupon.dto.CouponDataQueryDto;
import com.gizwits.lease.coupon.dto.CouponDataUpDto;
import com.gizwits.lease.coupon.entity.CouponData;
import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.lease.wallet.dto.UserWalletUseRecordDto;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
  * 优惠券-用户领取使用情况 Mapper 接口
 * </p>
 *
 * @author fuzball
 * @since 2018-08-09
 */
public interface CouponDataDao extends BaseMapper<CouponData> {

    List<CouponDataDto> listCouponDataPage(Pageable pageable, @Param("userId") Integer userId, @Param("used") Integer type);

    List<CouponDataUpDto> getDetailPage(Pageable<CouponDataQueryDto> pageable, CouponDataQueryDto couponDataQueryDto);

    List<CouponData> getCouponData(@Param("couponDataDto")CouponDataDto couponDataDto);

    Integer getCouponDataCount(@Param("couponDataDto")CouponDataDto couponDataDto);

     Integer getCouponCount(Integer couponId);

}