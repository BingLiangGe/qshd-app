package com.gizwits.lease.fee.dto;

import com.gizwits.lease.fee.entity.FeeStandardGive;
import com.gizwits.lease.fee.entity.FeeStandardPromotion;
import org.hibernate.validator.constraints.NotBlank;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

public class FeeStandardEditDto {
	@NotNull
	private Integer id;
	@NotBlank
	private String name;
	@NotBlank
	private String province;
	@NotBlank
	private String city;
	@NotNull
	private BigDecimal deposit;
	@NotNull
	private BigDecimal price;
	@NotNull
	private Integer discountType;

	private List<FeeStandardPromotion> promotionList;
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
	@NotNull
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

	public Integer getDiscountType() {
		return discountType;
	}

	public void setDiscountType(Integer discountType) {
		this.discountType = discountType;
	}

	public List<FeeStandardPromotion> getPromotionList() {
		return promotionList;
	}

	public void setPromotionList(List<FeeStandardPromotion> promotionList) {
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
}
