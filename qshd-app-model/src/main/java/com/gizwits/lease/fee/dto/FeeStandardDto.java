package com.gizwits.lease.fee.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.gizwits.boot.base.Constants;
import com.gizwits.lease.fee.entity.FeeStandardGive;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

public class FeeStandardDto {
	private Integer id;
	private String name;
	private String province;
	private String city;
	private BigDecimal deposit;
	private BigDecimal price;
	private String unit;
	private Integer discountType;
	@JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
	private Date ctime;
	@JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
	private Date utime;
	private Integer deviceCount;

	private List<FeeStandardPromotionDto> promotionList;
	private List<FeeStandardGive> giveList;

	/**
	 * 逾期金额
	 */
	private BigDecimal beOverdueFee;

	/**
	 * 逾期天数
	 */
	private Integer beOverdueNub;

	/**
	 * 服务类型 0 单电  1 双电
	 */
	private Integer serviceType;

	/**
	 * 渠道 0 骑士换电 1 美团
	 */
	private Integer channel;

	/**
	 * 购买限制    张/人   0代表不限购
	 */
	private Integer purchaseLimit;

	/**
	 * 费用规则   （前台直接展示）
	 */
	private String costRule;

	/**
	 * 是否免押  0 不免押金  1 免押金
	 */
	private Integer free;

	/**
	 * 是否显示原价  0 不显示  1 显示
	 */
	private Integer isShowTotalPrice;

	/** 0 无活动；1 所有用户买一送一，2 新用户买一送一 */
	private Integer buyOneGivOne;

	/** 显示文案 */
	private String remark;

	/** 支付后是否分享弹窗 0 不弹窗，1弹窗 */
	private Integer popupType = 0;

	/** 分享url */
	private String url;

	/** 分享标题 */
	private String shareTitle;

	/** 分享内容 */
	private String shareContent;

	public Integer getDeviceCount() {
		return deviceCount;
	}

	public void setDeviceCount(Integer deviceCount) {
		this.deviceCount = deviceCount;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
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

	public BigDecimal getDeposit() {
		return deposit;
	}

	public void setDeposit(BigDecimal deposit) {
		this.deposit = deposit;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public void setPrice(BigDecimal price) {
		this.price = price;
	}

	public String getUnit() {
		return unit;
	}

	public void setUnit(String unit) {
		this.unit = unit;
	}

	public Integer getDiscountType() {
		return discountType;
	}

	public void setDiscountType(Integer discountType) {
		this.discountType = discountType;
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

	public List<FeeStandardPromotionDto> getPromotionList() {
		return promotionList;
	}

	public void setPromotionList(List<FeeStandardPromotionDto> promotionList) {
		this.promotionList = promotionList;
	}

	public List<FeeStandardGive> getGiveList() {
		return giveList;
	}

	public void setGiveList(List<FeeStandardGive> giveList) {
		this.giveList = giveList;
	}

	public BigDecimal getBeOverdueFee() {
		return beOverdueFee;
	}

	public void setBeOverdueFee(BigDecimal beOverdueFee) {
		this.beOverdueFee = beOverdueFee;
	}

	public Integer getBeOverdueNub() {
		return beOverdueNub;
	}

	public void setBeOverdueNub(Integer beOverdueNub) {
		this.beOverdueNub = beOverdueNub;
	}

	public Integer getServiceType() {
		return serviceType;
	}

	public void setServiceType(Integer serviceType) {
		this.serviceType = serviceType;
	}

	public Integer getChannel() {
		return channel;
	}

	public void setChannel(Integer channel) {
		this.channel = channel;
	}

	public Integer getPurchaseLimit() {
		return purchaseLimit;
	}

	public void setPurchaseLimit(Integer purchaseLimit) {
		this.purchaseLimit = purchaseLimit;
	}

	public String getCostRule() {
		return costRule;
	}

	public void setCostRule(String costRule) {
		this.costRule = costRule;
	}

	public Integer getFree() {
		return free;
	}

	public void setFree(Integer free) {
		this.free = free;
	}

	public Integer getIsShowTotalPrice() {
		return isShowTotalPrice;
	}

	public void setIsShowTotalPrice(Integer isShowTotalPrice) {
		this.isShowTotalPrice = isShowTotalPrice;
	}

	public Integer getBuyOneGivOne() {
		return buyOneGivOne;
	}

	public void setBuyOneGivOne(Integer buyOneGivOne) {
		this.buyOneGivOne = buyOneGivOne;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public Integer getPopupType() {
		return popupType;
	}

	public void setPopupType(Integer popupType) {
		this.popupType = popupType;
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
