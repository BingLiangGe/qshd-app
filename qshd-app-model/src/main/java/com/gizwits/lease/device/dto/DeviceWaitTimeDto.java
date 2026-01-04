package com.gizwits.lease.device.dto;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 
 * </p>
 *
 * @author zsy
 * @since 2019-06-18
 */
public class DeviceWaitTimeDto {

    private static final long serialVersionUID = 1L;

	private Integer id;
    /**
     * 柜子sno
     */
	private String sno;
	/**
	 * 可借电池为0的时间
	 */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
	private Date startTime;
    /**
     * 可借电池>=1的时间
     */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
	private Date endTime;
    /**
     * 等待时间 秒
     */
	private String intervalLengthStr;
	/**
	 * 站点名称
	 */
	private String name;

	/** 等待时间 毫秒 */
	private Long intervalLength;

	/** 每个柜子的等待次数 */
	private Integer countTotal;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getSno() {
		return sno;
	}

	public void setSno(String sno) {
		this.sno = sno;
	}

	public Date getEndTime() {
		return endTime;
	}

	public void setEndTime(Date endTime) {
		this.endTime = endTime;
	}

	public Date getStartTime() {
		return startTime;
	}

	public void setStartTime(Date startTime) {
		this.startTime = startTime;
	}

	public String getIntervalLengthStr() {
		return intervalLengthStr;
	}

	public void setIntervalLengthStr(String intervalLengthStr) {
		this.intervalLengthStr = intervalLengthStr;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Long getIntervalLength() {
		return intervalLength;
	}

	public void setIntervalLength(Long intervalLength) {
		this.intervalLength = intervalLength;
	}

	public Integer getCountTotal() {
		return countTotal;
	}

	public void setCountTotal(Integer countTotal) {
		this.countTotal = countTotal;
	}
}
