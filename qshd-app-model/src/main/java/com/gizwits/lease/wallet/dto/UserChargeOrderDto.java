package com.gizwits.lease.wallet.dto;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 用户活动缴费记录dto
 * </p>
 */
@Data
public class UserChargeOrderDto {

    /**
     * 主键,充值单号
     */
	private String chargeOrderNo;
    /**
     * 充值时间
     */
	private Date ctime;
    /**
     * 更新时间
     */
	private Date utime;
    /**
	 * 钱包ID
     */
	@TableField("wallet_type")
	private Integer walletType;
    /**
     * 操作金额
     */
	private Double fee;
    /**
     *  余额
     */
	private Double balance;
    /**
	 * 充值状态：1：创建，2：支付中，3：支付完成，4：支付失败，5：订单完成，6：订单失败
     */
	private Integer status;
    /**
     * 所属用户
     */
	private String username;
	@TableField("wallet_name")
	private String walletName;
	@TableField("pay_time")
	private Date payTime;
	@TableField("pay_type")
	private Integer payType;
	/**
	 * 用户的充值赠送金额,此部分的金额说明money中有多少金额是优惠金额
	 */
	@TableField("discount_money")
	private Double discountMoney;
	/**
	 * 用户id
	 */
	@TableField("user_id")
	private Integer userId;
	/**
	 * 省
	 */
	private String province;
	/**
	 * 市
	 */
	private String city;
	/**
	 * 月卡天数
	 */
	@TableField("package_nums")
	private Integer packageNums;
	/**
	 * 月卡单位
	 */
	@TableField("package_unit")
	private String packageUnit;
	/**
	 * 绑定的柜子
	 */
	@TableField("bind_cabinet_sno")
	private String bindCabinetSno;
	/**
	 * 活动名称
	 */
	@TableField("activity_name")
	private String activityName;
	/**
	 * 优惠券SN兑换码
	 */
	@TableField("coupon_key")
	private String couponKey;
	/**
	 * 退款成功或失败原因
	 */
	private String remake;
	/**
	 * 退款状态code:SUCCESS/FAIL
	 */
	@TableField("result_code")
	private String resultCode;
	/**
	 * 退款理由
	 */
	private String reason;
	/**
	 * 第一次使用赠送的天数（博力威对第一次使用的用户会有赠送优惠，需要返回这个字段让前端提示）
	 */
	@TableField(exist = false)
	private Integer firstGiveNum;

	/** 退款时间 */
	private Date refundTime;

}
