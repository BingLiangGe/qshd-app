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
 * 每日月卡数据统计
 * </p>
 *
 * @author fuzball
 * @since 2020-04-20
 */
@TableName("stat_user_day_timepack_card")
public class StatUserDayTimepackCard extends Model<StatUserDayTimepackCard> {

    private static final long serialVersionUID = 1L;

    /**
     * 每日23点59分50秒 统计 
     */
	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
    /**
     * 统计时间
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
     * 今日有效月卡总数，包含全部 status=2 and active_status=1
     */
	@TableField("user_activation_card_total")
	private Integer userActivationCardTotal;
    /**
     * 今日有效付费月卡总数，只有自费和企业代缴的  status=2 and active_status=1 and fee>1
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
     * 今日新增月卡总数，包含自费，优惠券，企业，包含今日购买又退款的等等    pay_time=今天 and status>1
     */
	@TableField("day_timepack_card_purchase_total")
	private Integer dayTimepackCardPurchaseTotal;
    /**
     * 今日新增付费购买月卡总数，包含自费，企业，包含今日购买又退款的等等    pay_time=今天 and status>1 and fee>1
     */
	@TableField("day_timepack_card_purchase_pay_total")
	private Integer dayTimepackCardPurchasePayTotal;
    /**
     * 今日退款月卡总数，包含自费，企业等等   refund_time=今天 and status=7
     */
	@TableField("day_timepack_card_refund_total")
	private Integer dayTimepackCardRefundTotal;
    /**
     * 今日丢失扣除月卡总数，包含自费，优惠券,企业等等  utime=今天 and status=9
     */
	@TableField("day_timepack_card_loss_total")
	private Integer dayTimepackCardLossTotal;
    /**
     * 明日到期月卡总数，包含自费，优惠券，企业等等    valid_time=明天 and status=2
     */
	@TableField("day_timepack_card_expire_total")
	private Integer dayTimepackCardExpireTotal;
    /**
     * 2日内到期月卡总数，包含自费，优惠券，企业等等
     */
	@TableField("day_timepack_card_expire_two_total")
	private Integer dayTimepackCardExpireTwoTotal;
    /**
     * 3日内到期月卡总数，包含自费，优惠券，企业等等
     */
	@TableField("day_timepack_card_expire_three_total")
	private Integer dayTimepackCardExpireThreeTotal;
    /**
     * 统计周期，1为天统计，2为周统计
     */
	@TableField("stat_cycle")
	private Integer statCycle;
    /**
     * 10天内退款月卡总数，包含自费，企业等等
     */
	@TableField("ten_timepack_card_refund_total")
	private Integer tenTimepackCardRefundTotal;
    /**
     * 30天内退款月卡总数，包含自费，企业等等
     */
	@TableField("thirty_timepack_card_refund_total")
	private Integer thirtyTimepackCardRefundTotal;
    /**
     * 60天内退款月卡总数，包含自费，企业等等
     */
	@TableField("sixty_timepack_card_refund_total")
	private Integer sixtyTimepackCardRefundTotal;
    /**
     * 90天内退款月卡总数，包含自费，企业等等
     */
	@TableField("ninety_timepack_card_refund_total")
	private Integer ninetyTimepackCardRefundTotal;
    /**
     * 180天内退款月卡总数，包含自费，企业等等
     */
	@TableField("half_timepack_card_refund_total")
	private Integer halfTimepackCardRefundTotal;
    /**
     * 今日净新增月卡总数
     */
	@TableField("day_timepack_card_purchase_additions_total")
	private Integer dayTimepackCardPurchaseAdditionsTotal;
    /**
     * 今日过期且续费用户数
     */
	@TableField("day_timepack_card_expire_renew_one_total")
	private Integer dayTimepackCardExpireRenewOneTotal;
    /**
     * 2日内过期且今日续费用户数
     */
	@TableField("day_timepack_card_expire_renew_two_total")
	private Integer dayTimepackCardExpireRenewTwoTotal;
    /**
     * 3日内过期且今日续费用户数
     */
	@TableField("day_timepack_card_expire_renew_three_total")
	private Integer dayTimepackCardExpireRenewThreeTotal;
    /**
     * 今日注册用户数(暂无法统计区分城市的数据，暂不统计)
     */
	@TableField("day_number_of_registered_user")
	private Integer dayNumberOfRegisteredUser;
    /**
     * 今日首次付费购买月卡用户数
     */
	@TableField("day_number_of_first_pay_user")
	private Integer dayNumberOfFirstPayUser;
    /**
     * 今日首次免费购买月卡用户数
     */
	@TableField("day_number_of_first_free_user")
	private String dayNumberOfFirstFreeUser;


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

	public Integer getDayTimepackCardLossTotal() {
		return dayTimepackCardLossTotal;
	}

	public void setDayTimepackCardLossTotal(Integer dayTimepackCardLossTotal) {
		this.dayTimepackCardLossTotal = dayTimepackCardLossTotal;
	}

	public Integer getDayTimepackCardExpireTotal() {
		return dayTimepackCardExpireTotal;
	}

	public void setDayTimepackCardExpireTotal(Integer dayTimepackCardExpireTotal) {
		this.dayTimepackCardExpireTotal = dayTimepackCardExpireTotal;
	}

	public Integer getDayTimepackCardExpireTwoTotal() {
		return dayTimepackCardExpireTwoTotal;
	}

	public void setDayTimepackCardExpireTwoTotal(Integer dayTimepackCardExpireTwoTotal) {
		this.dayTimepackCardExpireTwoTotal = dayTimepackCardExpireTwoTotal;
	}

	public Integer getDayTimepackCardExpireThreeTotal() {
		return dayTimepackCardExpireThreeTotal;
	}

	public void setDayTimepackCardExpireThreeTotal(Integer dayTimepackCardExpireThreeTotal) {
		this.dayTimepackCardExpireThreeTotal = dayTimepackCardExpireThreeTotal;
	}

	public Integer getStatCycle() {
		return statCycle;
	}

	public void setStatCycle(Integer statCycle) {
		this.statCycle = statCycle;
	}

	public Integer getTenTimepackCardRefundTotal() {
		return tenTimepackCardRefundTotal;
	}

	public void setTenTimepackCardRefundTotal(Integer tenTimepackCardRefundTotal) {
		this.tenTimepackCardRefundTotal = tenTimepackCardRefundTotal;
	}

	public Integer getThirtyTimepackCardRefundTotal() {
		return thirtyTimepackCardRefundTotal;
	}

	public void setThirtyTimepackCardRefundTotal(Integer thirtyTimepackCardRefundTotal) {
		this.thirtyTimepackCardRefundTotal = thirtyTimepackCardRefundTotal;
	}

	public Integer getSixtyTimepackCardRefundTotal() {
		return sixtyTimepackCardRefundTotal;
	}

	public void setSixtyTimepackCardRefundTotal(Integer sixtyTimepackCardRefundTotal) {
		this.sixtyTimepackCardRefundTotal = sixtyTimepackCardRefundTotal;
	}

	public Integer getNinetyTimepackCardRefundTotal() {
		return ninetyTimepackCardRefundTotal;
	}

	public void setNinetyTimepackCardRefundTotal(Integer ninetyTimepackCardRefundTotal) {
		this.ninetyTimepackCardRefundTotal = ninetyTimepackCardRefundTotal;
	}

	public Integer getHalfTimepackCardRefundTotal() {
		return halfTimepackCardRefundTotal;
	}

	public void setHalfTimepackCardRefundTotal(Integer halfTimepackCardRefundTotal) {
		this.halfTimepackCardRefundTotal = halfTimepackCardRefundTotal;
	}

	public Integer getDayTimepackCardPurchaseAdditionsTotal() {
		return dayTimepackCardPurchaseAdditionsTotal;
	}

	public void setDayTimepackCardPurchaseAdditionsTotal(Integer dayTimepackCardPurchaseAdditionsTotal) {
		this.dayTimepackCardPurchaseAdditionsTotal = dayTimepackCardPurchaseAdditionsTotal;
	}

	public Integer getDayTimepackCardExpireRenewOneTotal() {
		return dayTimepackCardExpireRenewOneTotal;
	}

	public void setDayTimepackCardExpireRenewOneTotal(Integer dayTimepackCardExpireRenewOneTotal) {
		this.dayTimepackCardExpireRenewOneTotal = dayTimepackCardExpireRenewOneTotal;
	}

	public Integer getDayTimepackCardExpireRenewTwoTotal() {
		return dayTimepackCardExpireRenewTwoTotal;
	}

	public void setDayTimepackCardExpireRenewTwoTotal(Integer dayTimepackCardExpireRenewTwoTotal) {
		this.dayTimepackCardExpireRenewTwoTotal = dayTimepackCardExpireRenewTwoTotal;
	}

	public Integer getDayTimepackCardExpireRenewThreeTotal() {
		return dayTimepackCardExpireRenewThreeTotal;
	}

	public void setDayTimepackCardExpireRenewThreeTotal(Integer dayTimepackCardExpireRenewThreeTotal) {
		this.dayTimepackCardExpireRenewThreeTotal = dayTimepackCardExpireRenewThreeTotal;
	}

	public Integer getDayNumberOfRegisteredUser() {
		return dayNumberOfRegisteredUser;
	}

	public void setDayNumberOfRegisteredUser(Integer dayNumberOfRegisteredUser) {
		this.dayNumberOfRegisteredUser = dayNumberOfRegisteredUser;
	}

	public Integer getDayNumberOfFirstPayUser() {
		return dayNumberOfFirstPayUser;
	}

	public void setDayNumberOfFirstPayUser(Integer dayNumberOfFirstPayUser) {
		this.dayNumberOfFirstPayUser = dayNumberOfFirstPayUser;
	}

	public String getDayNumberOfFirstFreeUser() {
		return dayNumberOfFirstFreeUser;
	}

	public void setDayNumberOfFirstFreeUser(String dayNumberOfFirstFreeUser) {
		this.dayNumberOfFirstFreeUser = dayNumberOfFirstFreeUser;
	}

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

}
