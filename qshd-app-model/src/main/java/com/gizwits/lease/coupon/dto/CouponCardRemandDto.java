package com.gizwits.lease.coupon.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 优惠券-电池找回退回指定城市，天数的优惠券给用户
 * </p>
 *
 * @author fuzball
 * @since 2019-7-27
 */
@Data
public class CouponCardRemandDto implements Serializable{
	private Integer couponId;
	private Integer userId;
	private String province;
	private String city;
	private Integer num;
}
