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
 * 
 * </p>
 *
 * @author zsy
 * @since 2020-03-15
 */
@TableName("coupon_give_record")
public class CouponGiveRecord extends Model<CouponGiveRecord> {

    private static final long serialVersionUID = 1L;

	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
    /**
     * 赠送人id
     */
	@TableField("give_user_id")
	private Integer giveUserId;
    /**
     * 领取人id
     */
	@TableField("receiver_user_id")
	private Integer receiverUserId;
    /**
     * 赠送红包的coupon_key
     */
	@TableField("coupon_key")
	private String couponKey;
    /**
     * 创建时间
     */
	private Date ctime;
    /**
     * 面额
     */
	private Double free;
    /**
     * 单位
     */
	private String unit;


	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Integer getGiveUserId() {
		return giveUserId;
	}

	public void setGiveUserId(Integer giveUserId) {
		this.giveUserId = giveUserId;
	}

	public Integer getReceiverUserId() {
		return receiverUserId;
	}

	public void setReceiverUserId(Integer receiverUserId) {
		this.receiverUserId = receiverUserId;
	}

	public String getCouponKey() {
		return couponKey;
	}

	public void setCouponKey(String couponKey) {
		this.couponKey = couponKey;
	}

	public Date getCtime() {
		return ctime;
	}

	public void setCtime(Date ctime) {
		this.ctime = ctime;
	}

	public Double getFree() {
		return free;
	}

	public void setFree(Double free) {
		this.free = free;
	}

	public String getUnit() {
		return unit;
	}

	public void setUnit(String unit) {
		this.unit = unit;
	}

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

}
