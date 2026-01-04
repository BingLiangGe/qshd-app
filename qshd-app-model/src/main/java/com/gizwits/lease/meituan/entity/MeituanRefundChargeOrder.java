package com.gizwits.lease.meituan.entity;

import com.baomidou.mybatisplus.enums.IdType;
import java.math.BigDecimal;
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
 * @author fuzball
 * @since 2020-04-14
 */
@TableName("meituan_refund_charge_order")
public class MeituanRefundChargeOrder extends Model<MeituanRefundChargeOrder> {

    private static final long serialVersionUID = 1L;

    /**
     * 自增ID
     */
	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
    /**
     * 美团付款交易单号  meituan_wallet_charge_order表
     */
	@TableField("trade_no")
	private String tradeNo;
    /**
     * ⽀付单号
     */
	@TableField("payment_order_id")
	private String paymentOrderId;
    /**
     * 生成的美团退款订单号
     */
	@TableField("mt_refund_no")
	private String mtRefundNo;
    /**
     * 渠道名称
     */
	private String channel;
    /**
     * 1-线上退款，2-线下退款，默认线下
     */
	@TableField("is_online")
	private Integer isOnline;
    /**
     * 退款描述 1-线上退款，2-线下退款，默认线下
     */
	@TableField("is_online_desc")
	private String isOnlineDesc;
    /**
     * 充值单号  user_wallet_charge_order表
     */
	@TableField("charge_order_no")
	private String chargeOrderNo;
    /**
     * 系统接口调用生成线下企业付款单号
     */
	@TableField("refund_charge_order_no")
	private String refundChargeOrderNo;
    /**
     * 美团用户ID标识
     */
	@TableField("mt_driver_id")
	private String mtDriverId;
    /**
     * 骑士用户唯一ID标识
     */
	@TableField("user_id")
	private Integer userId;
    /**
     * 查询退款创建时间
     */
	private Date ctime;
    /**
     * 退款更新时间
     */
	private Date utime;
    /**
     * 退款类型         1 押⾦ 2 租⾦
     */
	@TableField("refund_type")
	private Integer refundType;
    /**
     * 退款类型描述   1 押⾦ 2 租⾦
     */
	@TableField("refund_type_desc")
	private String refundTypeDesc;
    /**
     * 是否可退 1可退 0不可退
     */
	private Integer refundable;
    /**
     * 是否可退描述 1可退 0不可退
     */
	@TableField("refundable_desc")
	private String refundableDesc;
    /**
     * 退款金额
     */
	@TableField("refund_value")
	private BigDecimal refundValue;
    /**
     * 是否全部退款1 全部退 0 部分退
     */
	@TableField("is_all")
	private Integer isAll;
    /**
     * 退款说明，解释
     */
	@TableField("refund_desc")
	private String refundDesc;
    /**
     * 10查询      60已发起  81丢失电池，已扣除，     98 线下退款失败，可重试 99 退款失败 100 退款成功
     */
	@TableField("refund_status")
	private Integer refundStatus;
    /**
     * 退款状态描述
     */
	@TableField("refund_status_desc")
	private String refundStatusDesc;
    /**
     * 省份
     */
	private String province;
    /**
     * 城市
     */
	private String city;
    /**
     * 回跳URL
     */
	@TableField("callback_url")
	private String callbackUrl;
    /**
     * 银行卡户名
     */
	@TableField("card_name")
	private String cardName;
    /**
     * 银行卡类别
     */
	@TableField("card_bank")
	private String cardBank;
    /**
     * 开户行省
     */
	@TableField("card_privnce")
	private String cardPrivnce;
    /**
     * 开户行市
     */
	@TableField("card_city")
	private String cardCity;
    /**
     * 开户行名称
     */
	@TableField("card_openbank")
	private String cardOpenbank;
    /**
     * 银行卡卡号
     */
	@TableField("card_num")
	private String cardNum;
    /**
     * 银行卡所在开户行编号
     */
	@TableField("bank_code")
	private String bankCode;
    /**
     * 退款结果
     */
	private String reason;
    /**
     * 备注
     */
	private String remake;
    /**
     * 用户昵称
     */
	@TableField("user_nickname")
	private String userNickname;
    /**
     * 用户手机号
     */
	@TableField("user_mobile")
	private String userMobile;
    /**
     * 审批时间
     */
	@TableField("apply_time")
	private Date applyTime;
    /**
     * 审批人ID
     */
	@TableField("sys_user_id")
	private Integer sysUserId;
    /**
     * 审批人账户
     */
	@TableField("sys_user_name")
	private String sysUserName;
    /**
     * 审批状态  1待审核 ，2 已通过   3审批失败    4 已退款
     */
	@TableField("apply_status")
	private Integer applyStatus;
    /**
     * 审批状态描述
     */
	@TableField("apply_status_desc")
	private String applyStatusDesc;
    /**
     * 微信企业付款单号,代付成功后，返回的内部业务单号
     */
	@TableField("payment_no")
	private String paymentNo;
    /**
     * 手续费金额 RMB：元
     */
	@TableField("cmms_amt")
	private BigDecimal cmmsAmt;
    /**
     * 扣除状态    0 未扣除  1  已扣除  避免重复扣除
     */
	@TableField("deduction_status")
	private Integer deductionStatus;
    /**
     * 是否已离职     0 未离职   1  已离职
     */
	@TableField("is_quit_job")
	private Integer isQuitJob;


	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getTradeNo() {
		return tradeNo;
	}

	public void setTradeNo(String tradeNo) {
		this.tradeNo = tradeNo;
	}

	public String getPaymentOrderId() {
		return paymentOrderId;
	}

	public void setPaymentOrderId(String paymentOrderId) {
		this.paymentOrderId = paymentOrderId;
	}

	public String getMtRefundNo() {
		return mtRefundNo;
	}

	public void setMtRefundNo(String mtRefundNo) {
		this.mtRefundNo = mtRefundNo;
	}

	public String getChannel() {
		return channel;
	}

	public void setChannel(String channel) {
		this.channel = channel;
	}

	public Integer getIsOnline() {
		return isOnline;
	}

	public void setIsOnline(Integer isOnline) {
		this.isOnline = isOnline;
	}

	public String getIsOnlineDesc() {
		return isOnlineDesc;
	}

	public void setIsOnlineDesc(String isOnlineDesc) {
		this.isOnlineDesc = isOnlineDesc;
	}

	public String getChargeOrderNo() {
		return chargeOrderNo;
	}

	public void setChargeOrderNo(String chargeOrderNo) {
		this.chargeOrderNo = chargeOrderNo;
	}

	public String getRefundChargeOrderNo() {
		return refundChargeOrderNo;
	}

	public void setRefundChargeOrderNo(String refundChargeOrderNo) {
		this.refundChargeOrderNo = refundChargeOrderNo;
	}

	public String getMtDriverId() {
		return mtDriverId;
	}

	public void setMtDriverId(String mtDriverId) {
		this.mtDriverId = mtDriverId;
	}

	public Integer getUserId() {
		return userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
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

	public Integer getRefundType() {
		return refundType;
	}

	public void setRefundType(Integer refundType) {
		this.refundType = refundType;
	}

	public String getRefundTypeDesc() {
		return refundTypeDesc;
	}

	public void setRefundTypeDesc(String refundTypeDesc) {
		this.refundTypeDesc = refundTypeDesc;
	}

	public Integer getRefundable() {
		return refundable;
	}

	public void setRefundable(Integer refundable) {
		this.refundable = refundable;
	}

	public String getRefundableDesc() {
		return refundableDesc;
	}

	public void setRefundableDesc(String refundableDesc) {
		this.refundableDesc = refundableDesc;
	}

	public BigDecimal getRefundValue() {
		return refundValue;
	}

	public void setRefundValue(BigDecimal refundValue) {
		this.refundValue = refundValue;
	}

	public Integer getIsAll() {
		return isAll;
	}

	public void setIsAll(Integer isAll) {
		this.isAll = isAll;
	}

	public String getRefundDesc() {
		return refundDesc;
	}

	public void setRefundDesc(String refundDesc) {
		this.refundDesc = refundDesc;
	}

	public Integer getRefundStatus() {
		return refundStatus;
	}

	public void setRefundStatus(Integer refundStatus) {
		this.refundStatus = refundStatus;
	}

	public String getRefundStatusDesc() {
		return refundStatusDesc;
	}

	public void setRefundStatusDesc(String refundStatusDesc) {
		this.refundStatusDesc = refundStatusDesc;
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

	public String getCallbackUrl() {
		return callbackUrl;
	}

	public void setCallbackUrl(String callbackUrl) {
		this.callbackUrl = callbackUrl;
	}

	public String getCardName() {
		return cardName;
	}

	public void setCardName(String cardName) {
		this.cardName = cardName;
	}

	public String getCardBank() {
		return cardBank;
	}

	public void setCardBank(String cardBank) {
		this.cardBank = cardBank;
	}

	public String getCardPrivnce() {
		return cardPrivnce;
	}

	public void setCardPrivnce(String cardPrivnce) {
		this.cardPrivnce = cardPrivnce;
	}

	public String getCardCity() {
		return cardCity;
	}

	public void setCardCity(String cardCity) {
		this.cardCity = cardCity;
	}

	public String getCardOpenbank() {
		return cardOpenbank;
	}

	public void setCardOpenbank(String cardOpenbank) {
		this.cardOpenbank = cardOpenbank;
	}

	public String getCardNum() {
		return cardNum;
	}

	public void setCardNum(String cardNum) {
		this.cardNum = cardNum;
	}

	public String getBankCode() {
		return bankCode;
	}

	public void setBankCode(String bankCode) {
		this.bankCode = bankCode;
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}

	public String getRemake() {
		return remake;
	}

	public void setRemake(String remake) {
		this.remake = remake;
	}

	public String getUserNickname() {
		return userNickname;
	}

	public void setUserNickname(String userNickname) {
		this.userNickname = userNickname;
	}

	public String getUserMobile() {
		return userMobile;
	}

	public void setUserMobile(String userMobile) {
		this.userMobile = userMobile;
	}

	public Date getApplyTime() {
		return applyTime;
	}

	public void setApplyTime(Date applyTime) {
		this.applyTime = applyTime;
	}

	public Integer getSysUserId() {
		return sysUserId;
	}

	public void setSysUserId(Integer sysUserId) {
		this.sysUserId = sysUserId;
	}

	public String getSysUserName() {
		return sysUserName;
	}

	public void setSysUserName(String sysUserName) {
		this.sysUserName = sysUserName;
	}

	public Integer getApplyStatus() {
		return applyStatus;
	}

	public void setApplyStatus(Integer applyStatus) {
		this.applyStatus = applyStatus;
	}

	public String getApplyStatusDesc() {
		return applyStatusDesc;
	}

	public void setApplyStatusDesc(String applyStatusDesc) {
		this.applyStatusDesc = applyStatusDesc;
	}

	public String getPaymentNo() {
		return paymentNo;
	}

	public void setPaymentNo(String paymentNo) {
		this.paymentNo = paymentNo;
	}

	public BigDecimal getCmmsAmt() {
		return cmmsAmt;
	}

	public void setCmmsAmt(BigDecimal cmmsAmt) {
		this.cmmsAmt = cmmsAmt;
	}

	public Integer getDeductionStatus() {
		return deductionStatus;
	}

	public void setDeductionStatus(Integer deductionStatus) {
		this.deductionStatus = deductionStatus;
	}

	public Integer getIsQuitJob() {
		return isQuitJob;
	}

	public void setIsQuitJob(Integer isQuitJob) {
		this.isQuitJob = isQuitJob;
	}

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

}
