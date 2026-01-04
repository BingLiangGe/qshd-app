package com.gizwits.lease.coupon.dto;


import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import java.util.Date;
import java.io.Serializable;

/**
 * <p>
 * 优惠券-兑换码
 * </p>
 *
 * @author fuzball
 * @since 2018-08-09
 */

public class CouponKeyDto {

    /**
     * 优惠券SN兑换码
     */
	private String couponKey;
    /**
     * 优惠券编号
     */
	private Integer couponId;
    /**
     * 有效期
     */
	private Date validTime;
    /**
     * 创建时间
     */
	private Date ctime;
    /**
     * 更新时间
     */
	private Date utime;
    /**
     * 用户id
     */
	private Integer userId;
    /**
     * 优惠券类型 1:兑换月卡 2:赠送余额
     */
	private Integer type;
    /**
     * 使用状态： 0：生成 1：已领取
     */
	private Integer status;

	private Boolean isDelete;
    /**
     * 适用城市
     */
	private String city;
    /**
     * 省份
     */
	private String province;
    /**
     * 单位
     */
	private String unit;
    /**
     * 数量
     */
	private Integer num;

	public String getCouponKey() {
		return couponKey;
	}

	public void setCouponKey(String couponKey) {
		this.couponKey = couponKey;
	}

	public Integer getCouponId() {
		return couponId;
	}

	public void setCouponId(Integer couponId) {
		this.couponId = couponId;
	}

	public Date getValidTime() {
		return validTime;
	}

	public void setValidTime(Date validTime) {
		this.validTime = validTime;
	}

	public Date getCtime() {
		return ctime;
	}

	public void setCtime(Date ctime) {
		this.ctime = ctime;
	}

	public Date getUtime() {
		return utime;
	}

	public void setUtime(Date utime) {
		this.utime = utime;
	}

	public Integer getUserId() {
		return userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
	}

	public Integer getType() {
		return type;
	}

	public void setType(Integer type) {
		this.type = type;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public Boolean isIsDelete() {
		return isDelete;
	}

	public void setIsDelete(Boolean isDelete) {
		this.isDelete = isDelete;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public String getProvince() {
		return province;
	}

	public void setProvince(String province) {
		this.province = province;
	}

	public String getUnit() {
		return unit;
	}

	public void setUnit(String unit) {
		this.unit = unit;
	}

	public Integer getNum() {
		return num;
	}

	public void setNum(Integer num) {
		this.num = num;
	}

}
