package com.gizwits.lease.stat.vo;

import io.swagger.annotations.ApiModelProperty;

import java.math.BigDecimal;

/**
 * 代理商看板数据
 */
public class StatAgentWidgetVo {

    @ApiModelProperty("代理商本日订单数")
    private Integer todayOrderNumber;

    @ApiModelProperty("代理商本日收入")
    private double todayIncome;

    @ApiModelProperty("代理商本月订单数")
    private Integer monthOrderNumber;

    @ApiModelProperty("代理商本月收入")
    private Double monthIncome;

    @ApiModelProperty("代理商 在线站点数/总站点数")
    private String onLineCabinetNumber;

    @ApiModelProperty("本月服务人数")
    private Integer monthlyServiceNumber;

    @ApiModelProperty("本日交租用户")
    private Integer dailyRentalUser;

    @ApiModelProperty("本日退租用户")
    private Integer rentReleaseUsersToday;

    public StatAgentWidgetVo() {
    }

    public StatAgentWidgetVo(Integer todayOrderNumber, double todayIncome, Integer monthOrderNumber, Double monthIncome, String onLineCabinetNumber, Integer totalCabinetNumber, Integer monthlyServiceNumber, Integer dailyRentalUser, Integer rentReleaseUsersToday) {
        this.todayOrderNumber = todayOrderNumber;
        this.todayIncome = todayIncome;
        this.monthOrderNumber = monthOrderNumber;
        this.monthIncome = monthIncome;
        this.onLineCabinetNumber = onLineCabinetNumber;
        this.monthlyServiceNumber = monthlyServiceNumber;
        this.dailyRentalUser = dailyRentalUser;
        this.rentReleaseUsersToday = rentReleaseUsersToday;
    }

    public Integer getTodayOrderNumber() {
        return todayOrderNumber;
    }

    public void setTodayOrderNumber(Integer todayOrderNumber) {
        this.todayOrderNumber = todayOrderNumber;
    }

    public double getTodayIncome() {
        return todayIncome;
    }

    public void setTodayIncome(double todayIncome) {
        this.todayIncome = todayIncome;
    }

    public Integer getMonthOrderNumber() {
        return monthOrderNumber;
    }

    public void setMonthOrderNumber(Integer monthOrderNumber) {
        this.monthOrderNumber = monthOrderNumber;
    }

    public Double getMonthIncome() {
        return monthIncome;
    }

    public void setMonthIncome(Double monthIncome) {
        this.monthIncome = monthIncome;
    }

    public String getOnLineCabinetNumber() {
        return onLineCabinetNumber;
    }

    public void setOnLineCabinetNumber(String onLineCabinetNumber) {
        this.onLineCabinetNumber = onLineCabinetNumber;
    }

    public Integer getMonthlyServiceNumber() {
        return monthlyServiceNumber;
    }

    public void setMonthlyServiceNumber(Integer monthlyServiceNumber) {
        this.monthlyServiceNumber = monthlyServiceNumber;
    }

    public Integer getDailyRentalUser() {
        return dailyRentalUser;
    }

    public void setDailyRentalUser(Integer dailyRentalUser) {
        this.dailyRentalUser = dailyRentalUser;
    }

    public Integer getRentReleaseUsersToday() {
        return rentReleaseUsersToday;
    }

    public void setRentReleaseUsersToday(Integer rentReleaseUsersToday) {
        this.rentReleaseUsersToday = rentReleaseUsersToday;
    }
}
