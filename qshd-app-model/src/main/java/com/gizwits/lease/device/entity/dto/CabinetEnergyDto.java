package com.gizwits.lease.device.entity.dto;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * <p>
 * 
 * </p>
 *
 * @author micheal
 * @since 2018-09-20
 */

public class CabinetEnergyDto implements Serializable {

    private static final long serialVersionUID = 1L;


	private Integer id;
    /**
     * 柜子的sno
     */
	private String sno;

	private String mac;

    /**
     * 1天所使用的电量
     */
	private BigDecimal dayuse;
    /**
     * 创建时间
     */
	private Date ctime;
    /**
     * 更新时间
     */
	private Date utime;

	private BigDecimal currentEnergy;

	private Double maxElectricity;

	private Double sumDayuse;

	private Integer pageSize;

	private Integer currentPage;

	private BigDecimal electricity;

	private Date startTime;

	private Date endTime;

	private String monthTime;

	private String dayTime;

	private String isSearch;

	private List<String> ids;


	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public void setSno(String sno) {
		this.sno = sno;
	}

	public String getSno() {
		return sno;
	}

	public String getMac() {
		return mac;
	}

	public void setMac(String mac) {
		this.mac = mac;
	}

	public BigDecimal getDayuse() {
		return dayuse;
	}

	public void setDayuse(BigDecimal dayuse) {
		this.dayuse = dayuse;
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

	protected Serializable pkVal() {
		return this.id;
	}

	public void setCurrentEnergy(BigDecimal currentEnergy) {
		this.currentEnergy = currentEnergy;
	}

	public BigDecimal getCurrentEnergy() {
		return currentEnergy;
	}

	public Double getMaxElectricity() {
		return maxElectricity;
	}

	public void setMaxElectricity(Double maxElectricity) {
		this.maxElectricity = maxElectricity;
	}

	public Double getSumDayuse() {
		return sumDayuse;
	}

	public void setSumDayuse(Double sumDayuse) {
		this.sumDayuse = sumDayuse;
	}

	public Integer getPageSize() {
		return pageSize;
	}

	public void setPageSize(Integer pageSize) {
		this.pageSize = pageSize;
	}

	public Integer getCurrentPage() {
		return currentPage;
	}

	public void setCurrentPage(Integer currentPage) {
		this.currentPage = currentPage;
	}

	public BigDecimal getElectricity() {
		return electricity;
	}

	public void setElectricity(BigDecimal electricity) {
		this.electricity = electricity;
	}

	public Date getStartTime() {
		return startTime;
	}

	public void setStartTime(Date startTime) {
		this.startTime = startTime;
	}

	public Date getEndTime() {
		return endTime;
	}

	public void setEndTime(Date endTime) {
		this.endTime = endTime;
	}

	public String getMonthTime() {
		return monthTime;
	}

	public void setMonthTime(String monthTime) {
		this.monthTime = monthTime;
	}

	public String getDayTime() {
		return dayTime;
	}

	public void setDayTime(String dayTime) {
		this.dayTime = dayTime;
	}

	public String getIsSearch() {
		return isSearch;
	}

	public void setIsSearch(String isSearch) {
		this.isSearch = isSearch;
	}

	public List<String> getIds() {
		return ids;
	}

	public void setIds(List<String> ids) {
		this.ids = ids;
	}
}
