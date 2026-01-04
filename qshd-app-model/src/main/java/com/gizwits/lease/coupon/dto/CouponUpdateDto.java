package com.gizwits.lease.coupon.dto;

import lombok.Data;


/**
 * 优惠券模板修改Dto
 */
@Data
public class CouponUpdateDto {
    //模板id
    private Integer couponId;
    // 状态 0, 进行中/正常 1, 待审核 2, 已结束 3, 已拒绝 4,待发布 5，已下架 6 已取消
    private Integer status;
}
