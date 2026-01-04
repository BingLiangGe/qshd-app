package com.gizwits.lease.packages.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 冻结月卡配置
 * </p>
 *
 * @author zsy
 * @since 2018-12-26
 */
@TableName("sys_conf_package")
public class SysConfPackage extends Model<SysConfPackage> {

    private static final long serialVersionUID = 1L;

	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
	/**
	 * 冻结月卡功能开启时间
	 */
	@TableField("function_open_time")
	private Date functionOpenTime;

	/**
	 * 冻结月卡功能结束时间
	 */
	@TableField("function_end_time")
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
	@TableField("city")
	private  String city;

	/**
	 * 活动状态 0 待开始 1 已结束 2进行中
	 */
	@TableField("stat")
	private  Integer stat;

	/**
	 * 是否删除  0 未删除  1 已删除
	 */
	@TableField("is_delete")
	private  Integer isDelete;

	private Date ctime;

	private Date utime;

	public Date getUtime() {
		return utime;
	}

	public void setUtime(Date utime) {
		this.utime = utime;
	}

	public Date getCtime() {
		return ctime;
	}

	public void setCtime(Date ctime) {
		this.ctime = ctime;
	}

	public Integer getStat() {
		return stat;
	}

	public void setStat(Integer stat) {
		this.stat = stat;
	}

	public Integer getIsDelete() {
		return isDelete;
	}

	public void setIsDelete(Integer isDelete) {
		this.isDelete = isDelete;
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

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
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

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

}
