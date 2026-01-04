package com.gizwits.lease.packages.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 包时套餐订单
 * </p>
 *
 * @author Joke
 * @since 2018-05-16
 */
@TableName("time_package_order")
public class TimePackageOrder extends Model<TimePackageOrder> {

    private static final long serialVersionUID = 1L;

    @TableId("order_no")
	private String orderNo;
    /**
     * 状态（参考订单状态）
     */
	private Integer status;
    /**
     * 用户id
     */
	@TableField("user_id")
	private Integer userId;
    /**
     * 费用
     */
	private BigDecimal fee;
    /**
     * 天数
     */
	private Integer num;
    /**
     * 单位
     */
	private String unit;
	/**
	 * 省
	 */
	private String province;
	/**
	 * 适用城市
	 */
	private String city;
    /**
     * 有效期
     */
	@TableField("valid_time")
	private Date validTime;
    /**
     * 支付类型
     */
	@TableField("pay_type")
	private Integer payType;
    /**
     * 支付时间
     */
	@TableField("pay_time")
	private Date payTime;
    /**
     * 上一张订单id（续费时）
     */
	@TableField("pre_order_no")
	private String preOrderNo;
    /**
     * 上一张订单有效期（续费时）
     */
	@TableField("pre_valid_time")
	private Date preValidTime;
	private Date ctime;
	private Date utime;
	@TableField("is_deleted")
	private Boolean isDeleted;

	@TableField("cabinet_sno")
	private String cabinetSno;
	/**来源类型：0 自费 ，1 优惠券，2 企业代缴*/
    @TableField("form_type")
	private Integer formType;

	@TableField("refund_time")
	private Date refundTime;//退款时间
	@TableField("refund_fee")
	private BigDecimal refundFee;//退款金额

	/**
	 * 月卡激活状态     -1 已失效,0 未激活,1激活,2冻结
	 */
	@TableField("active_status")
	private Integer activeStatus;

	@TableField("active_time")
	private Date activeTime;

	/** 延期时间（天） */
	@TableField("increase_day")
	private Integer increaseDay;

	/** 来源名称，企业则填企业名称，优惠券则填活动名称 */
	@TableField("from_name")
	private String fromName;

	/**
	 * 能否退款，默认为1 true 可退款，不可退款标识为 0 false
	 */
	@TableField("is_refund")
	private Boolean isrefund;

	/**
	 * 服务类型 0 单电  1 双电
	 */
	@TableField("service_type")
	private Integer serviceType;

	/**
	 * 美团用户绑定
	 */
	@TableField("mt_driver_id")
	private String mtDriverId;

	/**
	 * 美团用户绑定支付订单
	 */
	@TableField("mt_trade_no")
	private String mtTradeNo;

	/**
	 * 开城活动  0 非开城活动  1 开城活动
	 */
	@TableField("open_city_type")
	private Integer openCityType;
	/**
	 * 买一送一活动ID
	 */
	@TableField("buy_one_active_id")
	private Integer buyOneActiveId;

	/**
	 * 活动赠送标识 0 非活动赠送 1 活动赠送
	 */
	@TableField("give_type")
	private Integer giveType;

	public Boolean getIsrefund() {
		return isrefund;
	}

	public void setIsrefund(Boolean isrefund) {
		this.isrefund = isrefund;
	}


	public String getFromName() {
		return fromName;
	}

	public void setFromName(String fromName) {
		this.fromName = fromName;
	}

	public Integer getIncreaseDay() {
		return increaseDay;
	}

	public void setIncreaseDay(Integer increaseDay) {
		this.increaseDay = increaseDay;
	}

	public Boolean getDeleted() {
		return isDeleted;
	}

	public void setDeleted(Boolean deleted) {
		isDeleted = deleted;
	}

	public String getProvince() {
		return province;
	}

	public void setProvince(String province) {
		this.province = province;
	}

	public String getOrderNo() {
		return orderNo;
	}

	public void setOrderNo(String orderNo) {
		this.orderNo = orderNo;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public Integer getUserId() {
		return userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
	}

	public Integer getNum() {
		return num;
	}

	public void setNum(Integer num) {
		this.num = num;
	}

	public String getUnit() {
		return unit;
	}

	public void setUnit(String unit) {
		this.unit = unit;
	}

	public BigDecimal getFee() {
		return fee;
	}

	public void setFee(BigDecimal fee) {
		this.fee = fee;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public Date getValidTime() {
		return validTime;
	}

	public void setValidTime(Date validTime) {
		this.validTime = validTime;
	}

	public Integer getPayType() {
		return payType;
	}

	public void setPayType(Integer payType) {
		this.payType = payType;
	}

	public Date getPayTime() {
		return payTime;
	}

	public void setPayTime(Date payTime) {
		this.payTime = payTime;
	}

	public String getPreOrderNo() {
		return preOrderNo;
	}

	public void setPreOrderNo(String preOrderNo) {
		this.preOrderNo = preOrderNo;
	}

	public Date getPreValidTime() {
		return preValidTime;
	}

	public void setPreValidTime(Date preValidTime) {
		this.preValidTime = preValidTime;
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

	public Boolean isIsDeleted() {
		return isDeleted;
	}

	public void setIsDeleted(Boolean isDeleted) {
		this.isDeleted = isDeleted;
	}

	@Override
	protected Serializable pkVal() {
		return this.orderNo;
	}

	public void setCabinetSno(String cabinetSno) {
		this.cabinetSno = cabinetSno;
	}

	public String getCabinetSno() {
		return cabinetSno;
	}

    public Integer getFormType() {
        return formType;
    }

    public void setFormType(Integer formType) {
        this.formType = formType;
    }

	public Date getRefundTime() {
		return refundTime;
	}

	public void setRefundTime(Date refundTime) {
		this.refundTime = refundTime;
	}

	public BigDecimal getRefundFee() {
		return refundFee;
	}

	public void setRefundFee(BigDecimal refundFee) {
		this.refundFee = refundFee;
	}

	public void setActiveStatus(Integer activeStatus) {
		this.activeStatus = activeStatus;
	}

	public void setActiveTime(Date activeTime) {
		this.activeTime = activeTime;
	}

	public Date getActiveTime() {
		return activeTime;
	}

	public Integer getActiveStatus() {
		return activeStatus;
	}

	public Integer getServiceType() {
		return serviceType;
	}

	public void setServiceType(Integer serviceType) {
		this.serviceType = serviceType;
	}

	public String getMtDriverId() {
		return mtDriverId;
	}

	public void setMtDriverId(String mtDriverId) {
		this.mtDriverId = mtDriverId;
	}

	public String getMtTradeNo() {
		return mtTradeNo;
	}

	public void setMtTradeNo(String mtTradeNo) {
		this.mtTradeNo = mtTradeNo;
	}

	public Integer getOpenCityType() {
		return openCityType;
	}

	public void setOpenCityType(Integer openCityType) {
		this.openCityType = openCityType;
	}

	public Integer getBuyOneActiveId() {
		return buyOneActiveId;
	}

	public void setBuyOneActiveId(Integer buyOneActiveId) {
		this.buyOneActiveId = buyOneActiveId;
	}

	public Integer getGiveType() {
		return giveType;
	}

	public void setGiveType(Integer giveType) {
		this.giveType = giveType;
	}
}
