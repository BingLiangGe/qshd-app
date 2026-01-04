package com.gizwits.lease.coupon.dto;

import lombok.Data;


/**
 * 优惠券详情财务数据返回
 */
@Data
public class CouponRecord {

    /** 累计发放 */
    private Integer totalGrant;

    /** 累计使用 */
    private Integer totalUse;

    /** 本日发放 */
    private Integer todayGrent;

    /** 本日使用 */
    private Integer todayUse;

    /** 财务折算 */
    private String financialConversion;

    /** 本日财务折算 */
    private String todayFinancialConversion;

    /** 使用转化率 */
    private String conversionRate;

    /** 本日使用转化率 */
    private String todayConversionRate;

    public Integer getTotalGrant() {
        return totalGrant;
    }

    public void setTotalGrant(Integer totalGrant) {
        this.totalGrant = totalGrant;
    }

    public Integer getTotalUse() {
        return totalUse;
    }

    public void setTotalUse(Integer totalUse) {
        this.totalUse = totalUse;
    }

    public Integer getTodayGrent() {
        return todayGrent;
    }

    public void setTodayGrent(Integer todayGrent) {
        this.todayGrent = todayGrent;
    }

    public Integer getTodayUse() {
        return todayUse;
    }

    public void setTodayUse(Integer todayUse) {
        this.todayUse = todayUse;
    }

    public String getFinancialConversion() {
        return financialConversion;
    }

    public void setFinancialConversion(String financialConversion) {
        this.financialConversion = financialConversion;
    }

    public String getTodayFinancialConversion() {
        return todayFinancialConversion;
    }

    public void setTodayFinancialConversion(String todayFinancialConversion) {
        this.todayFinancialConversion = todayFinancialConversion;
    }

    public String getConversionRate() {
        return conversionRate;
    }

    public void setConversionRate(String conversionRate) {
        this.conversionRate = conversionRate;
    }

    public String getTodayConversionRate() {
        return todayConversionRate;
    }

    public void setTodayConversionRate(String todayConversionRate) {
        this.todayConversionRate = todayConversionRate;
    }
}
