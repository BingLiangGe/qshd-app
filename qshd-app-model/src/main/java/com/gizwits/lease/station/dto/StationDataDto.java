package com.gizwits.lease.station.dto;

import java.math.BigDecimal;

/**
 * <p>
 * 站长数据
 * </p>
 *
 * @author zsy
 * @since 2019-05-25
 */
public class StationDataDto {

	/** 站长数 */
	private Integer stationNumber;

	/** 返利总额 */
	private BigDecimal rebateTotal;

	/** 返利人数 */
	private Integer stationPeopleNumber;

	/** 返利转化率 */
	private String returnRate;

	public Integer getStationNumber() {
		return stationNumber;
	}

	public void setStationNumber(Integer stationNumber) {
		this.stationNumber = stationNumber;
	}

	public BigDecimal getRebateTotal() {
		return rebateTotal;
	}

	public void setRebateTotal(BigDecimal rebateTotal) {
		this.rebateTotal = rebateTotal;
	}

	public Integer getStationPeopleNumber() {
		return stationPeopleNumber;
	}

	public void setStationPeopleNumber(Integer stationPeopleNumber) {
		this.stationPeopleNumber = stationPeopleNumber;
	}

	public String getReturnRate() {
		return returnRate;
	}

	public void setReturnRate(String returnRate) {
		this.returnRate = returnRate;
	}
}
