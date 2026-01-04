package com.gizwits.lease.sharebenefit.entity;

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
 * @author jw
 * @since 2020-04-28
 */
@TableName("share_benefit_record")
public class ShareBenefitRecord extends Model<ShareBenefitRecord> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
    /**
     * 订单单号
     */
	@TableField("charge_order_no")
	private String chargeOrderNo;
    /**
     * 添加时间
     */
	private Date ctime;
    /**
     * 分润账单时间
     */
	@TableField("deal_time")
	private Date dealTime;
    /**
     * 实付金额
     */
	private Double fee;
    /**
     * 优惠金额
     */
	@TableField("discount_money")
	private Double discountMoney;
    /**
     * 订单类型 1 自费 2 企业代缴
     */
	@TableField("order_type")
	private Integer orderType;
    /**
     * 分润类型 0 未分润 1 已分润 2 退还分润
     */
	private Integer type;
    /**
     * 站长ID
     */
	@TableField("station_user_id")
	private Integer stationUserId;
    /**
     * 站长分润金额
     */
	@TableField("share_station_user")
	private Double shareStationUser;
    /**
     * 代理商ID
     */
	@TableField("agent_id")
	private Integer agentId;
    /**
     * 代理商分润金额
     */
	@TableField("share_agent")
	private Double shareAgent;
    /**
     * 备注
     */
	private String remark;
    /**
     * 订单类型ID
     */
	@TableField("wallet_type")
	private Integer walletType;
    /**
     * 订单类型名称
     */
	@TableField("wallet_name")
	private String walletName;
    /**
     * 支付类型
     */
	@TableField("pay_type")
	private Integer payType;
    /**
     * 用户id
     */
	@TableField("user_id")
	private Integer userId;
    /**
     * 用户名称
     */
	@TableField("user_name")
	private String userName;
    /**
     * 省
     */
	private String province;
    /**
     * 市
     */
	private String city;
    /**
     * 商户单号
     */
	@TableField("out_trade_no")
	private String outTradeNo;
    /**
     * 交易单号
     */
	@TableField("trade_no")
	private String tradeNo;
    /**
     * 优惠券SN兑换码
     */
	@TableField("coupon_key")
	private String couponKey;


	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getChargeOrderNo() {
		return chargeOrderNo;
	}

	public void setChargeOrderNo(String chargeOrderNo) {
		this.chargeOrderNo = chargeOrderNo;
	}

	public Date getCtime() {
		return ctime;
	}

	public void setCtime(Date ctime) {
		this.ctime = ctime;
	}

	public Date getDealTime() {
		return dealTime;
	}

	public void setDealTime(Date dealTime) {
		this.dealTime = dealTime;
	}

	public Double getFee() {
		return fee;
	}

	public void setFee(Double fee) {
		this.fee = fee;
	}

	public Double getDiscountMoney() {
		return discountMoney;
	}

	public void setDiscountMoney(Double discountMoney) {
		this.discountMoney = discountMoney;
	}

	public Integer getOrderType() {
		return orderType;
	}

	public void setOrderType(Integer orderType) {
		this.orderType = orderType;
	}

	public Integer getType() {
		return type;
	}

	public void setType(Integer type) {
		this.type = type;
	}

	public Integer getStationUserId() {
		return stationUserId;
	}

	public void setStationUserId(Integer stationUserId) {
		this.stationUserId = stationUserId;
	}

	public Double getShareStationUser() {
		return shareStationUser;
	}

	public void setShareStationUser(Double shareStationUser) {
		this.shareStationUser = shareStationUser;
	}

	public Integer getAgentId() {
		return agentId;
	}

	public void setAgentId(Integer agentId) {
		this.agentId = agentId;
	}

	public Double getShareAgent() {
		return shareAgent;
	}

	public void setShareAgent(Double shareAgent) {
		this.shareAgent = shareAgent;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public Integer getWalletType() {
		return walletType;
	}

	public void setWalletType(Integer walletType) {
		this.walletType = walletType;
	}

	public String getWalletName() {
		return walletName;
	}

	public void setWalletName(String walletName) {
		this.walletName = walletName;
	}

	public Integer getPayType() {
		return payType;
	}

	public void setPayType(Integer payType) {
		this.payType = payType;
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

	public String getOutTradeNo() {
		return outTradeNo;
	}

	public void setOutTradeNo(String outTradeNo) {
		this.outTradeNo = outTradeNo;
	}

	public String getTradeNo() {
		return tradeNo;
	}

	public void setTradeNo(String tradeNo) {
		this.tradeNo = tradeNo;
	}

	public String getCouponKey() {
		return couponKey;
	}

	public void setCouponKey(String couponKey) {
		this.couponKey = couponKey;
	}

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

}
