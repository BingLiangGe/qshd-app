package com.gizwits.lease.stat.dto;


import java.util.Date;

public class StatHistoryDto {

    private Date ctime;
    private Integer depositCount;
    private Integer depositNewCount;
    private Integer depositLossCount;
    private Integer depositNetNewCount;
    private Integer monthRentCount;//总租金用户
    private Integer monthRentNewCount;//新增租金用户
    private Integer monthRentNetNewCount;//净新增租金用户

    private Integer thereIsNoRent;
    private Integer newDepositUsersToday;
    private Integer userRefundToday;
    private Integer rentIncreaseToday;
    private Integer pureNew;

    public StatHistoryDto(){
        this.depositCount = 0;
        this.depositNewCount = 0;
        this.depositLossCount = 0;
        this.depositNetNewCount = 0;
        this.monthRentCount = 0;
        this.monthRentNewCount = 0;
        this.monthRentNetNewCount = 0;
        this.thereIsNoRent= 0;
        this.newDepositUsersToday = 0;
        this.userRefundToday = 0;
        this.rentIncreaseToday = 0;
        this.pureNew = 0;
    }

    public Date getCtime() {
        return ctime;
    }

    public void setCtime(Date ctime) {
        this.ctime = ctime;
    }

    public Integer getDepositCount() {
        return depositCount;
    }

    public void setDepositCount(Integer depositCount) {
        this.depositCount = depositCount;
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

    public Integer getDepositNetNewCount() {
        return depositNetNewCount;
    }

    public void setDepositNetNewCount(Integer depositNetNewCount) {
        this.depositNetNewCount = depositNetNewCount;
    }

    public Integer getMonthRentCount() {
        return monthRentCount;
    }

    public void setMonthRentCount(Integer monthRentCount) {
        this.monthRentCount = monthRentCount;
    }

    public Integer getMonthRentNewCount() {
        return monthRentNewCount;
    }

    public void setMonthRentNewCount(Integer monthRentNewCount) {
        this.monthRentNewCount = monthRentNewCount;
    }

    public Integer getMonthRentNetNewCount() {
        return monthRentNetNewCount;
    }

    public void setMonthRentNetNewCount(Integer monthRentNetNewCount) {
        this.monthRentNetNewCount = monthRentNetNewCount;
    }

    public Integer getThereIsNoRent() {
        return thereIsNoRent;
    }

    public void setThereIsNoRent(Integer thereIsNoRent) {
        this.thereIsNoRent = thereIsNoRent;
    }

    public Integer getNewDepositUsersToday() {
        return newDepositUsersToday;
    }

    public void setNewDepositUsersToday(Integer newDepositUsersToday) {
        this.newDepositUsersToday = newDepositUsersToday;
    }

    public Integer getUserRefundToday() {
        return userRefundToday;
    }

    public void setUserRefundToday(Integer userRefundToday) {
        this.userRefundToday = userRefundToday;
    }

    public Integer getRentIncreaseToday() {
        return rentIncreaseToday;
    }

    public void setRentIncreaseToday(Integer rentIncreaseToday) {
        this.rentIncreaseToday = rentIncreaseToday;
    }

    public Integer getPureNew() {
        return pureNew;
    }

    public void setPureNew(Integer pureNew) {
        this.pureNew = pureNew;
    }
}
