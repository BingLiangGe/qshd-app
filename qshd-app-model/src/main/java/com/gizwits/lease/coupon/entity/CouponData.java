package com.gizwits.lease.coupon.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 优惠券-用户领取使用情况
 * </p>
 *
 * @author fuzball
 * @since 2018-08-12
 */
@TableName("coupon_data")
public class CouponData extends Model<CouponData> {

    private static final long serialVersionUID = 1L;

	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
    /**
     * 优惠券SN兑换码
     */
	@TableField("coupon_key")
	private String couponKey;
    /**
     * 优惠券编号
     */
	@TableField("coupon_id")
	private Integer couponId;
    /**
     * 有效期
     */
	@TableField("valid_time")
	@JsonFormat(pattern = "yyyy-MM-dd",timezone="GMT+8")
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
	@TableField("user_id")
	private Integer userId;
    /**
     * 优惠券类型 0:抵扣卷 1:兑换月卡 2:赠送余额
     */
	private Integer type;
    /**
     * 使用状态： 1：已领取  2:已使用   7 失效
     */
	private Integer used;
    /**
     * 状态 0 正常    1  已删除
     */
	@TableField("is_delete")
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

	/**
	 * 金额
	 */
	private Double free;

	/**
	 * 活动名称
	 */
	private String name;

	/** -1 表示永久有效  默认0*/
	@TableField("permanent_validity")
	private Integer permanentValidity;

	/** 下发优惠券的原因 */
	private String remarks;

	/** 满减的额度  满的金额  */
	private Double freeFlag;

	/** 操作人 */
	private String operator;

	/**
	 * 能否退款，默认为1 true 可退款，不可退款标识为 0 false
	 */
	@TableField("is_refund")
	private Boolean isrefund;

	/** 是否领取： 0 未赠送 ；1 已赠送 */
	@TableField("is_give")
	private Integer give;

	/** 适用用户类型  0 全部用户；1 新用户；2 活跃用户；3  非活跃用户；4 回流用户 */
	@TableField(exist = false)
	private Integer userType;

	/** 是否可用 0=可用， 1=不可用 */
	@TableField(exist = false)
	private Integer usable;


	public Boolean getIsrefund() {
		return isrefund;
	}

	public void setIsrefund(Boolean isrefund) {
		this.isrefund = isrefund;
	}


	public Double getFreeFlag() {
		return freeFlag;
	}

	public void setFreeFlag(Double freeFlag) {
		this.freeFlag = freeFlag;
	}

	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}

	public Boolean getDelete() {
		return isDelete;
	}

	public void setDelete(Boolean delete) {
		isDelete = delete;
	}

	public Integer getPermanentValidity() {
		return permanentValidity;
	}

	public void setPermanentValidity(Integer permanentValidity) {
		this.permanentValidity = permanentValidity;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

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

	public Integer getUsed() {
		return used;
	}

	public void setUsed(Integer used) {
		this.used = used;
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

	public Double getFree() {
		return free;
	}

	public void setFree(Double free) {
		this.free = free;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

	public String getOperator() {
		return operator;
	}

	public void setOperator(String operator) {
		this.operator = operator;
	}

	public Integer getGive() {
		return give;
	}

	public void setGive(Integer give) {
		this.give = give;
	}

	public Integer getUserType() {
		return userType;
	}

	public void setUserType(Integer userType) {
		this.userType = userType;
	}

	public Integer getUsable() {
		return usable;
	}

	public void setUsable(Integer usable) {
		this.usable = usable;
	}
}
