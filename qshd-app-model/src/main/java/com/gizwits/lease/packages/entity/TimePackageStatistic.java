package com.gizwits.lease.packages.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 包时套餐订单
 * </p>
 *
 * @author zsy
 * @since 2018-12-17
 */
@TableName("time_package_statistic")
public class TimePackageStatistic extends Model<TimePackageStatistic> {

    private static final long serialVersionUID = 1L;

	@TableId(value = "id", type = IdType.AUTO)
	private String id;

	private Date ctime;
	/**
	 * 使用月卡1个月人数
	 */
	@TableField("use_one")
	private  Integer useOne;
	/**
	 * 使用月卡2个月人数
	 */
	@TableField("use_two")
	private  Integer useTwo;
	/**
	 * 使用月卡3个月人数
	 */
	@TableField("use_three")
	private  Integer useThree;
	/**
	 * 使用月卡6个月人数
	 */
	@TableField("use_six")
	private  Integer useSix;
	/**
	 * 使用月卡1年人数
	 */
	@TableField("use_year")
	private  Integer useYear;
	/**
	 * 使用月卡1年以上人数
	 */
	@TableField("use_long")
	private  Integer useLong;

	/**
	 * 使用月卡1个月百分比
	 */
	@TableField("use_one_percentage")
	private  Double useOnePercentage;
	/**
	 * 使用月卡2个月百分比
	 */
	@TableField("use_two_percentage")
	private  Double useTwoPercentage;
	/**
	 * 使用月卡3个月百分比
	 */
	@TableField("use_three_percentage")
	private  Double useThreePercentage;
	/**
	 * 使用月卡6个月百分比
	 */
	@TableField("use_six_percentage")
	private  Double useSixPercentage;
	/**
	 * 使用月卡1年百分比
	 */
	@TableField("use_year_percentage")
	private  Double useYearPercentage;
	/**
	 * 使用月卡1年以上百分比
	 */
	@TableField("use_long_percentage")
	private  Double useLongPercentage;
	/**
	 * 购买月卡间隔0天
	 */
	@TableField("interval_zero")
	private  Integer intervalZero;
	/**
	 * 购买月卡间隔1-2天
	 */
	@TableField("interval_one")
	private  Integer intervalOne;
	/**
	 * 购买月卡间隔3-5天
	 */
	@TableField("interval_three")
	private  Integer intervalThree;
	/**
	 * 购买月卡间隔5-10天
	 */
	@TableField("interval_five")
	private  Integer intervalFive;
	/**
	 * 购买月卡间隔10天以上
	 */
	@TableField("interval_ten")
	private  Integer intervalTen;

	public static long getSerialVersionUID() {
		return serialVersionUID;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public Date getCtime() {
		return ctime;
	}

	public void setCtime(Date ctime) {
		this.ctime = ctime;
	}

	public Integer getUseOne() {
		return useOne;
	}

	public void setUseOne(Integer useOne) {
		this.useOne = useOne;
	}

	public Integer getUseTwo() {
		return useTwo;
	}

	public void setUseTwo(Integer useTwo) {
		this.useTwo = useTwo;
	}

	public Integer getUseThree() {
		return useThree;
	}

	public void setUseThree(Integer useThree) {
		this.useThree = useThree;
	}

	public Integer getUseSix() {
		return useSix;
	}

	public void setUseSix(Integer useSix) {
		this.useSix = useSix;
	}

	public Integer getUseYear() {
		return useYear;
	}

	public void setUseYear(Integer useYear) {
		this.useYear = useYear;
	}

	public Integer getUseLong() {
		return useLong;
	}

	public void setUseLong(Integer useLong) {
		this.useLong = useLong;
	}

	public Double getUseOnePercentage() {
		return useOnePercentage;
	}

	public void setUseOnePercentage(Double useOnePercentage) {
		this.useOnePercentage = useOnePercentage;
	}

	public Double getUseTwoPercentage() {
		return useTwoPercentage;
	}

	public void setUseTwoPercentage(Double useTwoPercentage) {
		this.useTwoPercentage = useTwoPercentage;
	}

	public Double getUseThreePercentage() {
		return useThreePercentage;
	}

	public void setUseThreePercentage(Double useThreePercentage) {
		this.useThreePercentage = useThreePercentage;
	}

	public Double getUseSixPercentage() {
		return useSixPercentage;
	}

	public void setUseSixPercentage(Double useSixPercentage) {
		this.useSixPercentage = useSixPercentage;
	}

	public Double getUseYearPercentage() {
		return useYearPercentage;
	}

	public void setUseYearPercentage(Double useYearPercentage) {
		this.useYearPercentage = useYearPercentage;
	}

	public Double getUseLongPercentage() {
		return useLongPercentage;
	}

	public void setUseLongPercentage(Double useLongPercentage) {
		this.useLongPercentage = useLongPercentage;
	}

	public Integer getIntervalZero() {
		return intervalZero;
	}

	public void setIntervalZero(Integer intervalZero) {
		this.intervalZero = intervalZero;
	}

	public Integer getIntervalOne() {
		return intervalOne;
	}

	public void setIntervalOne(Integer intervalOne) {
		this.intervalOne = intervalOne;
	}

	public Integer getIntervalThree() {
		return intervalThree;
	}

	public void setIntervalThree(Integer intervalThree) {
		this.intervalThree = intervalThree;
	}

	public Integer getIntervalFive() {
		return intervalFive;
	}

	public void setIntervalFive(Integer intervalFive) {
		this.intervalFive = intervalFive;
	}

	public Integer getIntervalTen() {
		return intervalTen;
	}

	public void setIntervalTen(Integer intervalTen) {
		this.intervalTen = intervalTen;
	}

	@Override
	protected Serializable pkVal() {
		return this.id;
	}


}
