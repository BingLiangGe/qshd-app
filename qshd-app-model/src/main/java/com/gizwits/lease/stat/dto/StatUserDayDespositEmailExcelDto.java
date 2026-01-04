package com.gizwits.lease.stat.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 用户每日/周押金租金统计 数据导出
 */
@Data
public class StatUserDayDespositEmailExcelDto {
    /**
     * 添加时间
     */
    private Date ctime;


    /**
     * 有效月租用户总数  去重用户
     */
    private Integer monthRentManCount1;
    private Integer monthRentManCount2;
    private Integer monthRentManCount3;
    private Integer monthRentManCount4;

    private Integer monthRentManCountTatol;
    private Integer monthRentManCountChange;//变化数 由当日统计-昨日统计

    private Integer monthRentManCount1Change;
    private Integer monthRentManCount2Change;
    private Integer monthRentManCount3Change;
    private Integer monthRentManCount4Change;


    /**
     * 新月卡规则统计
     */

    private Integer userActiveCardUsedTotal1;//今日已激活的月卡总数（包含自费，企业，优惠券等等）  status=2 and active_status>0
    private Integer userActiveCardUsedTotal2;
    private Integer userActiveCardUsedTotal3;
    private Integer userActiveCardUsedTotal4;

    private Integer userActiveCardUsedTotalAll;//总数
    private Integer userActiveCardUsedPayTotalAll;//付费总数
    private Integer dayTimepackCardRefundTotalAll;//退款总数
    private Integer userActiveCardUsedTotalAllChange;//总数变化
    private Integer userActiveCardUsedPayTotalAllChange;//付费总数变化
    private Integer dayTimepackCardRefundTotalAllChange;//退款总数变化

    //总1日内到期数
    private Integer dayTimepackCardExpireTotalAll;//1日到期总数
    private Integer dayTimepackCardExpireTotalAll2;//2日到期总数
    private Integer dayTimepackCardExpireTotalAll3;//3日到期总数

    private Integer dayTimepackCardExpireRenewTotalAll;//1日续费总数
    private Integer dayTimepackCardExpireRenewTotalAll2;//2日续费总数
    private Integer dayTimepackCardExpireRenewTotalAll3;//3日续费总数

    //总1日内到期环比
    private Integer dayTimepackCardExpireTotalAllChange;//1日到期总数变化
    private Integer dayTimepackCardExpireTotalAllChange2;//2日到期总数变化
    private Integer dayTimepackCardExpireTotalAllChange3;//3日到期总数变化

    private Integer dayTimepackCardExpireTotalRenewAllChange;//1日续费总数变化
    private Integer dayTimepackCardExpireTotalRenewAllChange2;//1日续费总数变化
    private Integer dayTimepackCardExpireTotalRenewAllChange3;//1日续费总数变化


    private Integer userActiveCardUsedPayTotal1;//今日已激活的付费月卡总数（包含自费，企业，优惠券等等）  status=2 and active_status>0 and fee>1
    private Integer userActiveCardUsedPayTotal2;
    private Integer userActiveCardUsedPayTotal3;
    private Integer userActiveCardUsedPayTotal4;

    private Integer dayTimepackCardRefundTotal1;//今日退款月卡总数，包含自费，企业等等   refund_time=今天 and status=7
    private Integer dayTimepackCardRefundTotal2;
    private Integer dayTimepackCardRefundTotal3;
    private Integer dayTimepackCardRefundTotal4;

    private Integer dayTimepackCardExpireTotal1;//1日到期月卡总数，包含自费，优惠券，企业等等    valid_time=明天 and status=2
    private Integer dayTimepackCardExpireTotal2;
    private Integer dayTimepackCardExpireTotal3;
    private Integer dayTimepackCardExpireTotal4;

    private Integer dayTimepackCardExpire2Total1;//2日到期月卡总数，包含自费，优惠券，企业等等    valid_time=明天 and status=2
    private Integer dayTimepackCardExpire2Total2;
    private Integer dayTimepackCardExpire2Total3;
    private Integer dayTimepackCardExpire2Total4;

    private Integer dayTimepackCardExpire3Total1;//3日到期月卡总数，包含自费，优惠券，企业等等    valid_time=明天 and status=2
    private Integer dayTimepackCardExpire3Total2;
    private Integer dayTimepackCardExpire3Total3;
    private Integer dayTimepackCardExpire3Total4;

    private Integer dayTimepackCardExpireRenewTotal1;//1日过期续费月卡总数
    private Integer dayTimepackCardExpireRenewTotal2;
    private Integer dayTimepackCardExpireRenewTotal3;
    private Integer dayTimepackCardExpireRenewTotal4;

    private Integer dayTimepackCardExpireRenew2Total1;//2日过期续费月卡总数
    private Integer dayTimepackCardExpireRenew2Total2;
    private Integer dayTimepackCardExpireRenew2Total3;
    private Integer dayTimepackCardExpireRenew2Total4;

    private Integer dayTimepackCardExpireRenew3Total1;//3日过期续费月卡总数
    private Integer dayTimepackCardExpireRenew3Total2;
    private Integer dayTimepackCardExpireRenew3Total3;
    private Integer dayTimepackCardExpireRenew3Total4;

    private BigDecimal dayTimepackCardExpireRenewRateTotal1;//1日续费率
    private BigDecimal dayTimepackCardExpireRenewRateTotal2;
    private BigDecimal dayTimepackCardExpireRenewRateTotal3;
    private BigDecimal dayTimepackCardExpireRenewRateTotal4;

    private BigDecimal dayTimepackCardExpireRenewRate2Total1;//2日续费率
    private BigDecimal dayTimepackCardExpireRenewRate2Total2;
    private BigDecimal dayTimepackCardExpireRenewRate2Total3;
    private BigDecimal dayTimepackCardExpireRenewRate2Total4;

    private BigDecimal dayTimepackCardExpireRenewRate3Total1;//3日续费率
    private BigDecimal dayTimepackCardExpireRenewRate3Total2;
    private BigDecimal dayTimepackCardExpireRenewRate3Total3;
    private BigDecimal dayTimepackCardExpireRenewRate3Total4;


    /**
     * 变化数
     */
    private Integer userActiveCardUsedTotal1Change;//今日已激活的月卡总数 变化数
    private Integer userActiveCardUsedTotal2Change;
    private Integer userActiveCardUsedTotal3Change;
    private Integer userActiveCardUsedTotal4Change;

    private Integer userActiveCardUsedPayTotal1Change;//今日已激活的付费月卡总数 变化数
    private Integer userActiveCardUsedPayTotal2Change;
    private Integer userActiveCardUsedPayTotal3Change;
    private Integer userActiveCardUsedPayTotal4Change;

    private Integer dayTimepackCardRefundTotal1Change;//今日退款月卡总数 变化数
    private Integer dayTimepackCardRefundTotal2Change;
    private Integer dayTimepackCardRefundTotal3Change;
    private Integer dayTimepackCardRefundTotal4Change;

    //深圳市1日到期环比
    private Integer dayTimepackCardExpireTotal1Change1;//1日到期月卡变化，包含自费，优惠券，企业等等    valid_time=明天 and status=2
    private Integer dayTimepackCardExpireTotal1Change2;//1日到期月卡变化，包含自费，优惠券，企业等等
    private Integer dayTimepackCardExpireTotal1Change3;//1日到期月卡变化，包含自费，优惠券，企业等等
    private Integer dayTimepackCardExpireTotal1Change4;//1日到期月卡变化，包含自费，优惠券，企业等等

    private Integer dayTimepackCardExpireTotal2Change1;//2日到期月卡变化，包含自费，优惠券，企业等等
    private Integer dayTimepackCardExpireTotal2Change2;//2日到期月卡变化，包含自费，优惠券，企业等等
    private Integer dayTimepackCardExpireTotal2Change3;//2日到期月卡变化，包含自费，优惠券，企业等等
    private Integer dayTimepackCardExpireTotal2Change4;//2日到期月卡变化，包含自费，优惠券，企业等等

    private Integer dayTimepackCardExpireTotal3Change1;//3日到期月卡变化，包含自费，优惠券，企业等等
    private Integer dayTimepackCardExpireTotal3Change2;//3日到期月卡变化，包含自费，优惠券，企业等等
    private Integer dayTimepackCardExpireTotal3Change3;//3日到期月卡变化，包含自费，优惠券，企业等等
    private Integer dayTimepackCardExpireTotal3Change4;//3日到期月卡变化，包含自费，优惠券，企业等等

    private Integer dayTimepackCardExpireRenewTotal1Change1;//1日续费变化
    private Integer dayTimepackCardExpireRenewTotal1Change2;//1日续费变化
    private Integer dayTimepackCardExpireRenewTotal1Change3;//1日续费变化
    private Integer dayTimepackCardExpireRenewTotal1Change4;//1日续费变化

    private Integer dayTimepackCardExpireRenewTotal2Change1;//2日续费变化
    private Integer dayTimepackCardExpireRenewTotal2Change2;//2日续费变化
    private Integer dayTimepackCardExpireRenewTotal2Change3;//2日续费变化
    private Integer dayTimepackCardExpireRenewTotal2Change4;//2日续费变化

    private Integer dayTimepackCardExpireRenewTotal3Change1;//3日续费变化
    private Integer dayTimepackCardExpireRenewTotal3Change2;//3日续费变化
    private Integer dayTimepackCardExpireRenewTotal3Change3;//3日续费变化
    private Integer dayTimepackCardExpireRenewTotal3Change4;//3日续费变化

}