package com.gizwits.lease.stat.dto;

import lombok.Data;

import java.util.Date;

/**
 * 用户每日/周押金租金统计 数据导出
 */
@Data
public class StatUserDayTimepackCardListDto {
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
     * 今日有效月卡总数，包含全部 status=2 and active_status=1
     */
    private Integer userActivationCardTotal;
    /**
     * 今日有效付费月卡总数，只有自费和企业代缴的  status=2 and active_status=1 and fee>1
     */
    private Integer userActivationCardPayTotal;
    /**
     * 今日已激活的月卡总数（包含自费，企业，优惠券等等）  status=2 and active_status>0
     */
    private Integer userActiveCardUsedTotal;
    /**
     * 今日已激活的付费月卡总数（包含自费，企业，优惠券等等）  status=2 and active_status>0 and fee>1
     */
    private Integer userActiveCardUsedPayTotal;

    /**
     * 今日新增月卡总数，包含自费，优惠券，企业，包含今日购买又退款的等等    pay_time=今天 and status>1
     */
    private Integer dayTimepackCardPurchaseTotal;

    /**
     * 今日新增付费购买月卡总数，包含自费，企业，包含今日购买又退款的等等    pay_time=今天 and status>1 and fee>1
     */
    private Integer dayTimepackCardPurchasePayTotal;

    /**
     * 今日退款月卡总数，包含自费，企业等等   refund_time=今天 and status=7
     */
    private Integer dayTimepackCardRefundTotal;
    /**
     * 今日丢失扣除月卡总数，包含自费，优惠券,企业等等  utime=今天 and status=9
     */
    private Integer dayTimepackCardLossTotal;

    /**
     * 明日到期月卡总数，包含自费，优惠券，企业等等    valid_time=明天 and status=2
     */
    private Integer dayTimepackCardExpireTotal;
    /**
     * 2日内到期月卡总数，包含自费，优惠券，企业等等
     */
    private Integer dayTimepackCardExpireTwoTotal;
    /**
     * 3日内到期月卡总数，包含自费，优惠券，企业等等
     */
    private Integer dayTimepackCardExpireThreeTotal;
    /**
     * 今日过期且续费用户数
     */
    private Integer dayTimepackCardExpireRenewOneTotal;
    /**
     * 2日内过期且今日续费用户数
     */
    private Integer dayTimepackCardExpireRenewTwoTotal;
    /**
     * 3日内过期且今日续费用户数
     */
    private Integer dayTimepackCardExpireRenewThreeTotal;


    /**
     * 统计周期，1为天统计，2为周统计
     */
    private Integer statCycle;

}
