package com.gizwits.lease.fee.entity;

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
 * 收费模式
 * </p>
 *
 * @author Joke
 * @since 2018-07-04
 */
@TableName("fee_standard")
public class  FeeStandard extends Model<FeeStandard> {

    private static final long serialVersionUID = 1L;

	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
    /**
     * 收费名称
     */
	private String name;
    /**
     * 收费类型：1包天，2按次，3包月
     */
	private Integer type;
    /**
     * 省
     */
	private String province;
    /**
     * 市
     */
	private String city;
    /**
     * 押金金额
     */
	private BigDecimal deposit;
    /**
     * 单价
     */
	private BigDecimal price;
    /**
     * 单位
     */
	private String unit;
    /**
     * 优惠类型：0无，1促销，2满赠
     */
	@TableField("discount_type")
	private Integer discountType;
	@TableField("sys_user_id")
	private Integer sysUserId;
	private Date ctime;
	private Date utime;
	@TableField("is_deleted")
	private Boolean isDeleted;

	/**
	 * 逾期金额
	 */
	@TableField("be_overdue_fee")
	private BigDecimal beOverdueFee;

	/**
	 * 逾期天数
	 */
	@TableField("be_overdue_nub")
	private Integer beOverdueNub;

    /**
     * 服务类型 0 单电  1 双电
     */
    @TableField("service_type")
    private Integer serviceType;

	/**
	 * 渠道 0 骑士换电 1 美团
	 */
	private Integer channel;

	/**
	 * 购买限制    张/人   0代表不限购
	 */
	@TableField("purchase_limit")
	private Integer purchaseLimit;

	/**
	 * 费用规则   （前台直接展示）
	 */
	@TableField("cost_rule")
	private String costRule;

	/**
	 * 是否免押  0 不免押金  1 免押金
	 */
	private Integer free;

	/**
	 * 是否显示原价  0 不显示  1 显示
	 */
	@TableField("is_show_total_price")
	private Integer isShowTotalPrice;

	/**
	 * 押金类型  0  普通押金  1  梯度押金
	 */
	@TableField("deposit_type")
	private Integer depositType;

	/**
	 * 单个用户限制次数
	 */
	@TableField("user_limit_times")
	private Integer userLimitTimes;

	/**
	 * 限制总用户次数
	 */
	@TableField("limit_total_times")
	private Integer limitTotalTimes;

	/**
	 * 适用用户类型  0 全部用户；1 新用户；2 老用户
	 */
	@TableField("limit_user_type")
	private Integer limitUserType;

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

	public Integer getType() {
		return type;
	}

	public void setType(Integer type) {
		this.type = type;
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

	public String getUnit() {
		return unit;
	}

	public void setUnit(String unit) {
		this.unit = unit;
	}

	public Integer getDiscountType() {
		return discountType;
	}

	public void setDiscountType(Integer discountType) {
		this.discountType = discountType;
	}

	public Integer getSysUserId() {
		return sysUserId;
	}

	public void setSysUserId(Integer sysUserId) {
		this.sysUserId = sysUserId;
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

	public Boolean isIsDeleted() {
		return isDeleted;
	}

	public void setIsDeleted(Boolean isDeleted) {
		this.isDeleted = isDeleted;
	}

	@Override
	protected Serializable pkVal() {
		return this.id;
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

    public Boolean getDeleted() {
        return isDeleted;
    }

    public void setDeleted(Boolean deleted) {
        isDeleted = deleted;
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

	public Integer getDepositType() {
		return depositType;
	}

	public void setDepositType(Integer depositType) {
		this.depositType = depositType;
	}

	public Integer getUserLimitTimes() {
		return userLimitTimes;
	}

	public void setUserLimitTimes(Integer userLimitTimes) {
		this.userLimitTimes = userLimitTimes;
	}

	public Integer getLimitTotalTimes() {
		return limitTotalTimes;
	}

	public void setLimitTotalTimes(Integer limitTotalTimes) {
		this.limitTotalTimes = limitTotalTimes;
	}

	public Integer getLimitUserType() {
		return limitUserType;
	}

	public void setLimitUserType(Integer limitUserType) {
		this.limitUserType = limitUserType;
	}
}
