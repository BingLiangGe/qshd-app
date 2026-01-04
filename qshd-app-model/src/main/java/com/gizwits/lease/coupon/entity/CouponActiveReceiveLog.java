package com.gizwits.lease.coupon.entity;

import com.baomidou.mybatisplus.enums.IdType;
import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableName;
import java.io.Serializable;

/**
 * <p>
 * 通用城市活动参与记录
 * </p>
 *
 * @author fuzball
 * @since 2020-05-26
 */
@TableName("coupon_active_receive_log")
public class CouponActiveReceiveLog extends Model<CouponActiveReceiveLog> {

    private static final long serialVersionUID = 1L;

	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
	private Date ctime;
    /**
     * 用户ID
     */
	@TableField("user_id")
	private Integer userId;
    /**
     * 活动ID
     */
	@TableField("coupon_id")
	private Integer couponId;
    /**
     * 活动名称
     */
	@TableField("coupon_name")
	private String couponName;
    /**
     * 活动券类型
     */
	@TableField("coupon_type")
	private Integer couponType;
    /**
     * 省份
     */
	private String province;
    /**
     * 城市
     */
	private String city;
    /**
     * 用户类型  1 新用户   2老用户
     */
	@TableField("user_type")
	private Integer userType;
    /**
     * 买一送一活动ID
     */
	@TableField("buy_one_active_id")
	private Integer buyOneActiveId;
    /**
     * 支付订单号
     */
	@TableField("charge_order_no")
	private String chargeOrderNo;
    /**
     * 赠送订单号
     */
	@TableField("give_charge_order_no")
	private String giveChargeOrderNo;


	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Date getCtime() {
		return ctime;
	}

	public void setCtime(Date ctime) {
		this.ctime = ctime;
	}

	public Integer getUserId() {
		return userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
	}

	public Integer getCouponId() {
		return couponId;
	}

	public void setCouponId(Integer couponId) {
		this.couponId = couponId;
	}

	public String getCouponName() {
		return couponName;
	}

	public void setCouponName(String couponName) {
		this.couponName = couponName;
	}

	public Integer getCouponType() {
		return couponType;
	}

	public void setCouponType(Integer couponType) {
		this.couponType = couponType;
	}

	public String getProvince() {
		return province;
	}

	public void setProvince(String province) {
		this.province = province;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public Integer getUserType() {
		return userType;
	}

	public void setUserType(Integer userType) {
		this.userType = userType;
	}

	public Integer getBuyOneActiveId() {
		return buyOneActiveId;
	}

	public void setBuyOneActiveId(Integer buyOneActiveId) {
		this.buyOneActiveId = buyOneActiveId;
	}

	public String getChargeOrderNo() {
		return chargeOrderNo;
	}

	public void setChargeOrderNo(String chargeOrderNo) {
		this.chargeOrderNo = chargeOrderNo;
	}

	public String getGiveChargeOrderNo() {
		return giveChargeOrderNo;
	}

	public void setGiveChargeOrderNo(String giveChargeOrderNo) {
		this.giveChargeOrderNo = giveChargeOrderNo;
	}

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

}
