package com.gizwits.lease.stat.dto;

import java.util.Date;

/**
 * 用户每日/周押金租金统计 数据导出
 */

public class StatUserDayDespositListDto {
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
     * 押金总数 一般用户押金总数+累计企业押金数
     */
    private Integer depositCount;
    /**
     * 新增押金总数 一般用户新增押金总数+累计企业新增押金数
     */
    private Integer depositNewCount;
    /**
     * 流失押金总数  一般用户退回押金总数+企业用户退回押金总数
     */
    private Integer depositLossCount;
    /**
     * 净新增押金总数 一般用户新增押金+获取新增押金
     */
    private Integer depositNetNewCount;

    /**
     * 月租总数
     */
    private Integer monthRentCount;

    /**
     * 有效月租用户总数  去重用户
     */
    private Integer monthRentManCount;
    /**
     * 租金新增总数
     */
    private Integer monthRentNewCount;
    /**
     *  首次缴月租总数
     */
    private Integer monthRentNetNewCount;
    /**
     * 统计周期，1为天统计，2为周统计
     */
    private Integer statCycle;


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

    public Integer getMonthRentManCount() {
        return monthRentManCount;
    }

    public void setMonthRentManCount(Integer monthRentManCount) {
        this.monthRentManCount = monthRentManCount;
    }

}
