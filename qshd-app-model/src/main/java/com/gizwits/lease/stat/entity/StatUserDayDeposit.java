package com.gizwits.lease.stat.entity;

import com.baomidou.mybatisplus.enums.IdType;
import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableName;
import java.io.Serializable;

/**
 * <p>
 * 用户每日/周押金租金统计
 * </p>
 *
 * @author fuzball
 * @since 2018-10-22
 */
@TableName("stat_user_day_deposit")
public class StatUserDayDeposit extends Model<StatUserDayDeposit> {

    private static final long serialVersionUID = 1L;

	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
    /**
     * 添加时间
     */
	private Date ctime;
    /**
     * 省份
     */
	private String province;
    /**
     * 城市
     */
	private String city;
    /**
     * 押金统计数量
     */
	@TableField("deposit_count")
	private Integer depositCount;
    /**
     * 净新增押金用户统计
     */
	@TableField("deposit_net_new_count")
	private Integer depositNetNewCount;
    /**
     * 新增押金用户统计
     */
	@TableField("deposit_new_count")
	private Integer depositNewCount;
    /**
     * 流失押金用户统计
     */
	@TableField("deposit_loss_count")
	private Integer depositLossCount;
    /**
     * 月租统计数量
     */
	@TableField("month_rent_count")
	private Integer monthRentCount;
    /**
     * 净新增月租统计
     */
	@TableField("month_rent_net_new_count")
	private Integer monthRentNetNewCount;
    /**
     * 新增月租统计
     */
	@TableField("month_rent_new_count")
	private Integer monthRentNewCount;
    /**
     * 统计周期，1为天统计，2为周统计
     */
	@TableField("stat_cycle")
	private Integer statCycle;

	/**
	 * 有效租金总人数
	 */
	@TableField("month_rent_man_count")
	private Integer monthRentManCount;

    /**
     * 今日有效月卡总数，包含全部 status=2 and active_status>=0
     */
    @TableField("user_activation_card_total")
    private Integer userActivationCardTotal;
    /**
     * 今日有效付费月卡总数，只有自费和企业代缴的  status=2 and active_status>=0 and fee>1
     */
    @TableField("user_activation_card_pay_total")
    private Integer userActivationCardPayTotal;
    /**
     * 今日已激活的月卡总数（包含自费，企业，优惠券等等）  status=2 and active_status>0
     */
    @TableField("user_active_card_used_total")
    private Integer userActiveCardUsedTotal;
    /**
     * 今日已激活的付费月卡总数（包含自费，企业，优惠券等等）  status=2 and active_status>0 and fee>1
     */
    @TableField("user_active_card_used_pay_total")
    private Integer userActiveCardUsedPayTotal;
    /**
     * 昨日新增月卡总数，包含自费，优惠券，企业，包括已退款的等等    pay_time=昨天 and status>1
     */
    @TableField("day_timepack_card_purchase_total")
    private Integer dayTimepackCardPurchaseTotal;
    /**
     * 昨日新增付费购买月卡总数，包含自费，企业，包括已退款的等等    pay_time=昨天 and status>1 and fee>1
     */
    @TableField("day_timepack_card_purchase_pay_total")
    private Integer dayTimepackCardPurchasePayTotal;
    /**
     * 昨日退款月卡总数，包含自费，企业等等   refund_time=昨天 and status=7
     */
    @TableField("day_timepack_card_refund_total")
    private Integer dayTimepackCardRefundTotal;
    /**
     * 今日到期月卡总数，包含自费，优惠券，企业等等    valid_time=今天 and status=2
     */
    @TableField("day_timepack_card_expire_total")
    private Integer dayTimepackCardExpireTotal;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Date getCtime() {
		return ctime;
	}

	public void setCtime(Date ctime) {
		this.ctime = ctime;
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

	public Integer getDepositCount() {
		return depositCount;
	}

	public void setDepositCount(Integer depositCount) {
		this.depositCount = depositCount;
	}

	public Integer getDepositNetNewCount() {
		return depositNetNewCount;
	}

	public void setDepositNetNewCount(Integer depositNetNewCount) {
		this.depositNetNewCount = depositNetNewCount;
	}

	public Integer getDepositNewCount() {
		return depositNewCount;
	}

	public void setDepositNewCount(Integer depositNewCount) {
		this.depositNewCount = depositNewCount;
	}

	public Integer getDepositLossCount() {
		return depositLossCount;
	}

	public void setDepositLossCount(Integer depositLossCount) {
		this.depositLossCount = depositLossCount;
	}

	public Integer getMonthRentCount() {
		return monthRentCount;
	}

	public void setMonthRentCount(Integer monthRentCount) {
		this.monthRentCount = monthRentCount;
	}

	public Integer getMonthRentNetNewCount() {
		return monthRentNetNewCount;
	}

	public void setMonthRentNetNewCount(Integer monthRentNetNewCount) {
		this.monthRentNetNewCount = monthRentNetNewCount;
	}

	public Integer getMonthRentNewCount() {
		return monthRentNewCount;
	}

	public void setMonthRentNewCount(Integer monthRentNewCount) {
		this.monthRentNewCount = monthRentNewCount;
	}

	public Integer getStatCycle() {
		return statCycle;
	}

	public void setStatCycle(Integer statCycle) {
		this.statCycle = statCycle;
	}

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

	public Integer getMonthRentManCount() {
		return monthRentManCount;
	}

    public void setMonthRentManCount(Integer monthRentManCount) {
        this.monthRentManCount = monthRentManCount;
    }


    public Integer getUserActivationCardTotal() {
        return userActivationCardTotal;
    }

    public void setUserActivationCardTotal(Integer userActivationCardTotal) {
        this.userActivationCardTotal = userActivationCardTotal;
    }

    public Integer getUserActivationCardPayTotal() {
        return userActivationCardPayTotal;
    }

    public void setUserActivationCardPayTotal(Integer userActivationCardPayTotal) {
        this.userActivationCardPayTotal = userActivationCardPayTotal;
    }

    public Integer getUserActiveCardUsedTotal() {
        return userActiveCardUsedTotal;
    }

    public void setUserActiveCardUsedTotal(Integer userActiveCardUsedTotal) {
        this.userActiveCardUsedTotal = userActiveCardUsedTotal;
    }

    public Integer getUserActiveCardUsedPayTotal() {
        return userActiveCardUsedPayTotal;
    }

    public void setUserActiveCardUsedPayTotal(Integer userActiveCardUsedPayTotal) {
        this.userActiveCardUsedPayTotal = userActiveCardUsedPayTotal;
    }

    public Integer getDayTimepackCardPurchaseTotal() {
        return dayTimepackCardPurchaseTotal;
    }

    public void setDayTimepackCardPurchaseTotal(Integer dayTimepackCardPurchaseTotal) {
        this.dayTimepackCardPurchaseTotal = dayTimepackCardPurchaseTotal;
    }

    public Integer getDayTimepackCardPurchasePayTotal() {
        return dayTimepackCardPurchasePayTotal;
    }

    public void setDayTimepackCardPurchasePayTotal(Integer dayTimepackCardPurchasePayTotal) {
        this.dayTimepackCardPurchasePayTotal = dayTimepackCardPurchasePayTotal;
    }

    public Integer getDayTimepackCardRefundTotal() {
        return dayTimepackCardRefundTotal;
    }

    public void setDayTimepackCardRefundTotal(Integer dayTimepackCardRefundTotal) {
        this.dayTimepackCardRefundTotal = dayTimepackCardRefundTotal;
    }

    public Integer getDayTimepackCardExpireTotal() {
        return dayTimepackCardExpireTotal;
    }

    public void setDayTimepackCardExpireTotal(Integer dayTimepackCardExpireTotal) {
        this.dayTimepackCardExpireTotal = dayTimepackCardExpireTotal;
    }

}
