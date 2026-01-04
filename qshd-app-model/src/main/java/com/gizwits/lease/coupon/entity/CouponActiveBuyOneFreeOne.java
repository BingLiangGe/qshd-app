package com.gizwits.lease.coupon.entity;

import java.math.BigDecimal;
import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableName;
import java.io.Serializable;

/**
 * <p>
 * 买一送一活动
 * </p>
 *
 * @author fuzball
 * @since 2020-05-27
 */
@TableName("coupon_active_buy_one_free_one")
public class CouponActiveBuyOneFreeOne extends Model<CouponActiveBuyOneFreeOne> {

    private static final long serialVersionUID = 1L;

	private Integer id;
    /**
     * 活动类型  0为优惠券  1为买一送一   2 优惠券和买一送一
     */
	private Integer type;
    /**
     * 省份
     */
	private String province;
    /**
     * 城市
     */
	private String city;
    /**
     * 优惠券ID
     */
	@TableField("coupon_id")
	private Integer couponId;
    /**
     * 优惠券活动名称
     */
	@TableField("coupon_name")
	private String couponName;
    /**
     * 开始时间
     */
	@TableField("stat_time")
	private Date statTime;
    /**
     * 结束时间
     */
	@TableField("end_time")
	private Date endTime;
    /**
     * 月卡购买金额
     */
	@TableField("card_price")
	private BigDecimal cardPrice;
    /**
     * 优惠券购买金额
     */
	@TableField("coupon_price")
	private BigDecimal couponPrice;
    /**
     * 天数
     */
	private Integer num;
    /**
     * 用户类型  1 新用户   2老用户    0 不限制用户
     */
	@TableField("user_type")
	private Integer userType;
    /**
     * 是否删除     0 未删除   1 已删除
     */
	@TableField("is_deleted")
	private Integer isDeleted;

	/** 活动url */
	private String url;

	/** 分享标题 */
    @TableField("share_title")
    private String shareTitle;

	/** 分享内容 */
    @TableField("share_content")
    private String shareContent;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Integer getType() {
		return type;
	}

	public void setType(Integer type) {
		this.type = type;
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

	public Date getStatTime() {
		return statTime;
	}

	public void setStatTime(Date statTime) {
		this.statTime = statTime;
	}

	public Date getEndTime() {
		return endTime;
	}

	public void setEndTime(Date endTime) {
		this.endTime = endTime;
	}

	public BigDecimal getCardPrice() {
		return cardPrice;
	}

	public void setCardPrice(BigDecimal cardPrice) {
		this.cardPrice = cardPrice;
	}

	public BigDecimal getCouponPrice() {
		return couponPrice;
	}

	public void setCouponPrice(BigDecimal couponPrice) {
		this.couponPrice = couponPrice;
	}

	public Integer getNum() {
		return num;
	}

	public void setNum(Integer num) {
		this.num = num;
	}

	public Integer getUserType() {
		return userType;
	}

	public void setUserType(Integer userType) {
		this.userType = userType;
	}

	public Integer getIsDeleted() {
		return isDeleted;
	}

	public void setIsDeleted(Integer isDeleted) {
		this.isDeleted = isDeleted;
	}

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

    public String getShareTitle() {
        return shareTitle;
    }

    public void setShareTitle(String shareTitle) {
        this.shareTitle = shareTitle;
    }

    public String getShareContent() {
        return shareContent;
    }

    public void setShareContent(String shareContent) {
        this.shareContent = shareContent;
    }
}
