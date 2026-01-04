package com.gizwits.lease.station.dto;

/**
 * <p>
 * 财务操作导入dto
 * </p>
 *
 * @author zsy
 * @since 2020-02-05
 */
public class ImportExtractHandleDto {

    /**
     * 提现id
     */
	private Integer id;
	/**
	 * 站长id
	 */
	private Integer stationId;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Integer getStationId() {
		return stationId;
	}

	public void setStationId(Integer stationId) {
		this.stationId = stationId;
	}
}
