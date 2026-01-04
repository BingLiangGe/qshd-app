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
 * 线下 退款操作原始日志记录
 * </p>
 *
 * @author fuzball
 * @since 2020-04-14
 */
@TableName("meituan_refund_charge_order_log")
public class MeituanRefundChargeOrderLog extends Model<MeituanRefundChargeOrderLog> {

    private static final long serialVersionUID = 1L;

	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
    /**
     * 创建时间
     */
	private Date ctime;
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
     * 退款状态，SUCCESS/FAIL，注意：当状态为FAIL时，存在业务结果未明确的情况，所以如果状态为FAIL，请务必通过查询接口确认此次付款的结果（关注错误码err_code字段）。如果要继续进行这笔付款，请务必用原商户订单号和原参数来重入此接口。
     */
	@TableField("result_code")
	private String resultCode;
    /**
     * 错误码信息
     */
	@TableField("err_code_des")
	private String errCodeDes;
    /**
     * 退款金额
     */
	@TableField("refund_value")
	private BigDecimal refundValue;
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
     * 原始返回信息
     */
	private String info;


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

	public String getResultCode() {
		return resultCode;
	}

	public void setResultCode(String resultCode) {
		this.resultCode = resultCode;
	}

	public String getErrCodeDes() {
		return errCodeDes;
	}

	public void setErrCodeDes(String errCodeDes) {
		this.errCodeDes = errCodeDes;
	}

	public BigDecimal getRefundValue() {
		return refundValue;
	}

	public void setRefundValue(BigDecimal refundValue) {
		this.refundValue = refundValue;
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

	public String getInfo() {
		return info;
	}

	public void setInfo(String info) {
		this.info = info;
	}

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

}
