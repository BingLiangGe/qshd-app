package com.gizwits.lease.order.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.FieldStrategy;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 订单表
 * </p>
 *
 * @author rongmc
 * @since 2017-06-30
 */
@TableName("order_base")
public class OrderBase extends Model<OrderBase> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键,订单号,按照一定规则生成
     */
    @TableId("order_no")
	private String orderNo;
	/**
	 * 订单类型    0 默认为在线扫码换电，1 为PIN码换电   2为离线换电
	 */
	@TableField("order_type")
	private Integer orderType;
    /**
     * 添加时间
     */
	private Date ctime;
    /**
     * 更新时间
     */
	private Date utime;
    /**
     * 对应设备序列号
     */
	private String sno;
    /**
     * 对应设备MAC
     */
	private String mac;
    /**
     * 发货指令
     */
	private String command;
    /**
     * 服务方式ID
     */
	@TableField("service_mode_id")
	private Integer serviceModeId;
    /**
     * 服务方名称
     */
	@TableField("service_mode_name")
	private String serviceModeName;

	/**
	 * 具体的服务方式ID
     */
	@TableField("service_mode_detail_id")
	private Integer serviceModeDetailId;
    /**
     * 订单状态,0:创建 1:支付中 2:支付完成 3:服务中 4:订单完成 5:订单失败
     */
	@TableField("order_status")
	private Integer orderStatus;
    /**
     * 订单支付时间
     */
	@TableField("pay_time")
	private Date payTime;

	/**
	 * 支付类型:1,公众号支付;2,微信APP支付;3,支付宝支付;4,充值卡支付
     */
	@TableField("pay_type")
	private Integer payType;
	/**
	 * 支付订单号
	 */
	@TableField("trade_no")
	private String tradeNo;
	/**
	 * 支付系统生成的交易号,用于退款处理
	 */
	@TableField("transaction_id")
	private String transactionId;
    /**
     * 订单总价
     */
	private Double amount;

    /**
     * 用户ID
     */
	@TableField("user_id")
	private Integer userId;
    /**
     * 用户姓名
     */
	@TableField("user_name")
	private String userName;

	/**
	 * 订单所属的微信运营配置中的sys_user_id
     */
	@TableField("sys_user_id")
	private Integer sysUserId;

	/**
	 * 是否删除
	 */
	@TableField("is_deleted")
	private Integer isDeleted = 0;


	/**
	 * 归档
	 */
	@TableField("is_archive")
	private Integer isArchive;


	/**
	 * 支付方式为充值卡支付时的卡号
	 */
	@TableField("promotion_money")
	private Double promotionMoney;




	@TableField("pay_card_num")
	private String payCardNum;

	/**
	 * 提前结束订单：
	 * 是否提前结束
	 */
	@TableField("early_end")
	private Boolean earlyEnd;

	/**
	 * 提前结束订单：
	 * 提前结束时间
	 */
	@TableField("early_end_time")
	private Date earlyEndTime;

	/**
	 * 服务开始时间
	 */
	@TableField("service_start_time")
	private Date serviceStartTime;

	/**
	 * 服务结束时间（预计）
	 */
	@TableField("service_end_time")
	private Date serviceEndTime;

	/**
	 * 退款金额
	 */
	@TableField("refund")
	private BigDecimal refund;

	/**
	 * 退款版本号
	 */
	@TableField("refund_version")
	private Integer refundVersion;

	/**
	 * 异常原因
	 */
	@TableField("abnormal_reason")
	private Integer abnormalReason;

	/**
	 * 投放点id
	 */
	@TableField("launch_area_id")
	private Integer launchAreaId;

	/**
	 * 投放点名称
	 */
	@TableField("launch_area_name")
	private String launchAreaName;

	@TableField("remark")
	private String remark;

	@TableField("renew_order_no")
	private String renewOrderNo;

	@TableField("agent_id")
	private Integer agentId;

	@TableField("bar_sn")
	private String batterySn;

	@TableField("rental_cabinet_index")
	private Integer rentalCabinetIndex;

	@TableField("rental_cabinet_mac")
	private String rentalCabinetMac;

	@TableField("rental_cabinet_name")
	private String rentalCabinetName;

	@TableField("rental_time")
	private Date rentalTime;

	@TableField("return_cabinet_index")
	private Integer returnCabinetIndex;

	@TableField("return_cabinet_mac")
	private String returnCabinetMac;

	@TableField("return_cabinet_name")
	private String returnCabinetName;

	@TableField("return_time")
	private Date returnTime;

	@TableField("bar_sn_return")
	private String barSnReturn;

	/** 租借时长（分钟  归还时间 - 创建时间） */
	@TableField(value = "rental_duration",validate= FieldStrategy.IGNORED)
	private Double rentalDuration;

	/**
	 * 是否发送短信标识
	 * 0未发,1已发短信,2已发邮件
	 */
	@TableField("short_status")
	private Integer shortStatus;

	/**
	 * 订单(商品)原价，优惠前的价格
	 */
	@TableField("original_price")
	private BigDecimal originalPrice;

	/**
	 * 使用的卡券ID
	 */
	@TableField("card_id")
	private String cardId;

	/**
	 * 使用的卡券Code
	 */
	@TableField("card_code")
	private String cardCode;

	/**
	 * 卡券优惠金额
	 */
	@TableField("card_discount")
	private BigDecimal cardDiscount;

	/** (渠道)来源类型  0 小程序 1 app 2 美团 */
	@TableField("from_type")
	private Integer fromType;

	public Double getRentalDuration() {
		return rentalDuration;
	}

	public void setRentalDuration(Double rentalDuration) {
		this.rentalDuration = rentalDuration;
	}

	public void setAgentId(Integer agentId) {
		this.agentId = agentId;
	}

	public Integer getAgentId() {
		return agentId;
	}

	public Integer getLaunchAreaId() {
		return launchAreaId;
	}

	public void setLaunchAreaId(Integer launchAreaId) {
		this.launchAreaId = launchAreaId;
	}

	public String getLaunchAreaName() {
		return launchAreaName;
	}

	public void setLaunchAreaName(String launchAreaName) {
		this.launchAreaName = launchAreaName;
	}

	public Integer getAbnormalReason() {
		return abnormalReason;
	}

	public void setAbnormalReason(Integer abnormalReason) {
		this.abnormalReason = abnormalReason;
	}

	public Integer getServiceModeDetailId() {
		return serviceModeDetailId;
	}

	public void setServiceModeDetailId(Integer serviceModeDetailId) {
		this.serviceModeDetailId = serviceModeDetailId;
	}

	public Integer getPayType() {
		return payType;
	}

	public void setPayType(Integer payType) {
		this.payType = payType;
	}

	public Integer getSysUserId() {
		return sysUserId;
	}

	public void setSysUserId(Integer sysUserId) {
		this.sysUserId = sysUserId;
	}

	public String getOrderNo() {
		return orderNo;
	}

	public void setOrderNo(String orderNo) {
		this.orderNo = orderNo;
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

	public String getSno() {
		return sno;
	}

	public void setSno(String sno) {
		this.sno = sno;
	}

	public String getMac() {
		return mac;
	}

	public void setMac(String mac) {
		this.mac = mac;
	}

	public String getCommand() {
		return command;
	}

	public void setCommand(String command) {
		this.command = command;
	}

	public Integer getServiceModeId() {
		return serviceModeId;
	}

	public void setServiceModeId(Integer serviceModeId) {
		this.serviceModeId = serviceModeId;
	}

	public String getServiceModeName() {
		return serviceModeName;
	}

	public void setServiceModeName(String serviceModeName) {
		this.serviceModeName = serviceModeName;
	}

	public Integer getOrderStatus() {
		return orderStatus;
	}

	public void setOrderStatus(Integer orderStatus) {
		this.orderStatus = orderStatus;
	}

	public Date getPayTime() {
		return payTime;
	}

	public void setPayTime(Date payTime) {
		this.payTime = payTime;
	}

	public Double getAmount() {
		return amount;
	}

	public void setAmount(Double amount) {
		this.amount = amount;
	}

	public static long getSerialVersionUID() {
		return serialVersionUID;
	}

	public Integer getUserId() {
		return userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public Integer getIsDeleted() {return isDeleted;}

	public void setIsDeleted(Integer isDeleted) {this.isDeleted = isDeleted;}


	public Integer getIsArchive() {
		return isArchive;
	}

	public void setIsArchive(Integer isArchive) {
		this.isArchive = isArchive;
	}

	public Double getPromotionMoney() {return promotionMoney;}

	public void setPromotionMoney(Double promotionMoney) {this.promotionMoney = promotionMoney;}

	public String getPayCardNum() {
		return payCardNum;
	}

	public void setPayCardNum(String payCardNum) {
		this.payCardNum = payCardNum;
	}

	public Boolean getEarlyEnd() {
		return earlyEnd;
	}

	public void setEarlyEnd(Boolean earlyEnd) {
		this.earlyEnd = earlyEnd;
	}

	public Date getEarlyEndTime() {
		return earlyEndTime;
	}

	public void setEarlyEndTime(Date earlyEndTime) {
		this.earlyEndTime = earlyEndTime;
	}

	public Date getServiceStartTime() {
		return serviceStartTime;
	}

	public void setServiceStartTime(Date serviceStartTime) {
		this.serviceStartTime = serviceStartTime;
	}

	public Date getServiceEndTime() {
		return serviceEndTime;
	}

	public void setServiceEndTime(Date serviceEndTime) {
		this.serviceEndTime = serviceEndTime;
	}

	public BigDecimal getRefund() {
		return refund;
	}

	public void setRefund(BigDecimal refund) {
		this.refund = refund;
	}

	public Integer getRefundVersion() {
		return refundVersion;
	}

	public void setRefundVersion(Integer refundVersion) {
		this.refundVersion = refundVersion;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public BigDecimal getOriginalPrice() {
		return originalPrice;
	}

	public void setOriginalPrice(BigDecimal originalPrice) {
		this.originalPrice = originalPrice;
	}

	public String getCardId() {
		return cardId;
	}

	public void setCardId(String cardId) {
		this.cardId = cardId;
	}

	public String getCardCode() {
		return cardCode;
	}

	public void setCardCode(String cardCode) {
		this.cardCode = cardCode;
	}

	public BigDecimal getCardDiscount() {
		return cardDiscount;
	}

	public void setCardDiscount(BigDecimal cardDiscount) {
		this.cardDiscount = cardDiscount;
	}

	public String getRenewOrderNo() { return renewOrderNo; }

	public void setRenewOrderNo(String renewOrderNo) { this.renewOrderNo = renewOrderNo; }

	public void setBatterySn(String batterySn) {
		this.batterySn = batterySn;
	}

	public String getBatterySn() {
		return batterySn;
	}


	public void setRentalCabinetIndex(Integer rentalCabinetIndex) {
		this.rentalCabinetIndex = rentalCabinetIndex;
	}

	public void setRentalCabinetMac(String rentalCabinetMac) {
		this.rentalCabinetMac = rentalCabinetMac;
	}

	public void setRentalCabinetName(String rentalCabinetName) {
		this.rentalCabinetName = rentalCabinetName;
	}

	public void setRentalTime(Date rentalTime) {
		this.rentalTime = rentalTime;
	}

	public void setReturnCabinetIndex(Integer returnCabinetIndex) {
		this.returnCabinetIndex = returnCabinetIndex;
	}

	public void setReturnCabinetMac(String returnCabinetMac) {
		this.returnCabinetMac = returnCabinetMac;
	}

	public void setReturnCabinetName(String returnCabinetName) {
		this.returnCabinetName = returnCabinetName;
	}

	public void setReturnTime(Date returnTime) {
		this.returnTime = returnTime;
	}

	public Integer getRentalCabinetIndex() {
		return rentalCabinetIndex;
	}

	public String getRentalCabinetMac() {
		return rentalCabinetMac;
	}

	public String getRentalCabinetName() {
		return rentalCabinetName;
	}

	public Date getRentalTime() {
		return rentalTime;
	}

	public Integer getReturnCabinetIndex() {
		return returnCabinetIndex;
	}

	public String getReturnCabinetMac() {
		return returnCabinetMac;
	}

	public String getReturnCabinetName() {
		return returnCabinetName;
	}

	public Date getReturnTime() {
		return returnTime;
	}

	public void setBarSnReturn(String barSnReturn) {
		this.barSnReturn = barSnReturn;
	}

	public String getBarSnReturn() {
		return barSnReturn;
	}

	@Override
	protected Serializable pkVal() {
		return this.orderNo;
	}

	public Integer getOrderType() {
		return orderType;
	}

	public void setOrderType(Integer orderType) {
		this.orderType = orderType;
	}

	public String getTradeNo() {
		return tradeNo;
	}

	public void setTradeNo(String tradeNo) {
		this.tradeNo = tradeNo;
	}

	public String getTransactionId() {
		return transactionId;
	}

	public void setTransactionId(String transactionId) {
		this.transactionId = transactionId;
	}

	public Integer getShortStatus() {
		return shortStatus;
	}

	public void setShortStatus(Integer shortStatus) {
		this.shortStatus = shortStatus;
	}

	public Integer getFromType() {
		return fromType;
	}

	public void setFromType(Integer fromType) {
		this.fromType = fromType;
	}

	@Override
	public String toString() {
		return "OrderBase{" +
				"orderNo='" + orderNo + '\'' +
				", orderType=" + orderType +
				", ctime=" + ctime +
				", utime=" + utime +
				", sno='" + sno + '\'' +
				", mac='" + mac + '\'' +
				", command='" + command + '\'' +
				", serviceModeId=" + serviceModeId +
				", serviceModeName='" + serviceModeName + '\'' +
				", serviceModeDetailId=" + serviceModeDetailId +
				", orderStatus=" + orderStatus +
				", payTime=" + payTime +
				", payType=" + payType +
				", tradeNo='" + tradeNo + '\'' +
				", transactionId='" + transactionId + '\'' +
				", amount=" + amount +
				", userId=" + userId +
				", userName='" + userName + '\'' +
				", sysUserId=" + sysUserId +
				", isDeleted=" + isDeleted +
				", isArchive=" + isArchive +
				", promotionMoney=" + promotionMoney +
				", payCardNum='" + payCardNum + '\'' +
				", earlyEnd=" + earlyEnd +
				", earlyEndTime=" + earlyEndTime +
				", serviceStartTime=" + serviceStartTime +
				", serviceEndTime=" + serviceEndTime +
				", refund=" + refund +
				", refundVersion=" + refundVersion +
				", abnormalReason=" + abnormalReason +
				", launchAreaId=" + launchAreaId +
				", launchAreaName='" + launchAreaName + '\'' +
				", remark='" + remark + '\'' +
				", renewOrderNo='" + renewOrderNo + '\'' +
				", agentId=" + agentId +
				", batterySn='" + batterySn + '\'' +
				", rentalCabinetIndex=" + rentalCabinetIndex +
				", rentalCabinetMac='" + rentalCabinetMac + '\'' +
				", rentalCabinetName='" + rentalCabinetName + '\'' +
				", rentalTime=" + rentalTime +
				", returnCabinetIndex=" + returnCabinetIndex +
				", returnCabinetMac='" + returnCabinetMac + '\'' +
				", returnCabinetName='" + returnCabinetName + '\'' +
				", returnTime=" + returnTime +
				", barSnReturn='" + barSnReturn + '\'' +
				", rentalDuration=" + rentalDuration +
				", shortStatus=" + shortStatus +
				", originalPrice=" + originalPrice +
				", cardId='" + cardId + '\'' +
				", cardCode='" + cardCode + '\'' +
				", cardDiscount=" + cardDiscount +
				'}';
	}
}
