package com.gizwits.lease.packages.dto;

import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.Date;

/**
 * <p>
 * 冻结月卡配置
 * </p>
 *
 * @author zsy
 * @since 2018-12-26
 */
public class SysConfPackageUpdateDto {

    private static final long serialVersionUID = 1L;

    private Integer id;
	/**
	 * 冻结月卡功能开启时间
	 */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
	private Date functionOpenTime;

	/**
	 * 冻结月卡功能结束时间
	 */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
	private Date functionEndTime;

	/**
	 * 冻结月卡最大天数
	 */
	@TableField("blocked_package_time")
	private Integer blockedPackageTime;

	/**
     * 可进行冻结月卡次数
	 */
	@TableField("blocked_count")
	private Integer blockedCount;

	/**
	 * 市
	 */
	private  String city;

	/**
	 * 活动状态 0 待开始 1 已开始 2进行中
	 */
	private  Integer stat;

	public Integer getStat() {
		return stat;
	}

	public void setStat(Integer stat) {
		this.stat = stat;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public Integer getBlockedCount() {
		return blockedCount;
	}

	public void setBlockedCount(Integer blockedCount) {
		this.blockedCount = blockedCount;
	}

	public Date getFunctionOpenTime() {
		return functionOpenTime;
	}

	public void setFunctionOpenTime(Date functionOpenTime) {
		this.functionOpenTime = functionOpenTime;
	}

	public Date getFunctionEndTime() {
		return functionEndTime;
	}

	public void setFunctionEndTime(Date functionEndTime) {
		this.functionEndTime = functionEndTime;
	}

	public Integer getBlockedPackageTime() {
		return blockedPackageTime;
	}

	public void setBlockedPackageTime(Integer blockedPackageTime) {
		this.blockedPackageTime = blockedPackageTime;
	}

}
