package com.gizwits.lease.packages.dto;

/**
 * @BelongsProject: model
 * @BelongsPackage: com.gizwits.lease.packages.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-01-28 10:51
 * @Description: ${Description}
 */
public class TimePackageChargeOrderAddDto {
	private Integer feeStandardId;
	private Integer num;
	private Integer promotionId;

	public Integer getFeeStandardId() {
		return feeStandardId;
	}

	public void setFeeStandardId(Integer feeStandardId) {
		this.feeStandardId = feeStandardId;
	}

	public Integer getNum() {
		return num;
	}

	public void setNum(Integer num) {
		this.num = num;
	}

	public Integer getPromotionId() {
		return promotionId;
	}

	public void setPromotionId(Integer promotionId) {
		this.promotionId = promotionId;
	}
}
