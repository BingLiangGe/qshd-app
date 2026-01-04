package com.gizwits.lease.meituan.vo;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 美团线下退款
 * </p>
 *
 * @author fuzball
 * @since 2020-03-24
 */
public class MeituanRefundChargeOrderVo{

    /**
     * 美团付款交易单号  meituan_wallet_charge_order表
     */

	private String tradeNo;

    /**
     * 生成的美团退款订单号
     */
	private String mtRefundNo;

    /**
     * 充值单号  user_wallet_charge_order表
     */
	private String chargeOrderNo;
	/**
	 * 审批状态  1待审核 ，2 已通过   3退款失败  4 已退款
	 */
	private String applyStatus;

	/**
	 * 退款结果
	 */
	private String reason;

	public String getTradeNo() {
		return tradeNo;
	}

	public void setTradeNo(String tradeNo) {
		this.tradeNo = tradeNo;
	}

	public String getMtRefundNo() {
		return mtRefundNo;
	}

	public void setMtRefundNo(String mtRefundNo) {
		this.mtRefundNo = mtRefundNo;
	}

	public String getChargeOrderNo() {
		return chargeOrderNo;
	}

	public void setChargeOrderNo(String chargeOrderNo) {
		this.chargeOrderNo = chargeOrderNo;
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}

	public String getApplyStatus() {
		return applyStatus;
	}

	public void setApplyStatus(String applyStatus) {
		this.applyStatus = applyStatus;
	}
}
