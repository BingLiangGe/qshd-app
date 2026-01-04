package com.gizwits.lease.device.entity;

import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serializable;

/**
 * <p>
 * 
 * </p>
 *
 * @author zsy
 * @since 2019-06-18
 */
@TableName("device_wait_time")
public class DeviceWaitTime extends Model<DeviceWaitTime> {

    private static final long serialVersionUID = 1L;

	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
    /**
     * 柜子sno
     */
	private String sno;
	/**
	 * 可借电池为0的时间
	 */
	@TableField("start_time")
	private Date startTime;
    /**
     * 可借电池>=1的时间
     */
	@TableField("end_time")
	private Date endTime;
    /**
     * 等待时间 毫秒
     */
	@TableField("interval_length")
	private Long intervalLength;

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

	public Long getIntervalLength() {
		return intervalLength;
	}

	public void setIntervalLength(Long intervalLength) {
		this.intervalLength = intervalLength;
	}

	public Date getStartTime() {
		return startTime;
	}

	public void setStartTime(Date startTime) {
		this.startTime = startTime;
	}

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

}
