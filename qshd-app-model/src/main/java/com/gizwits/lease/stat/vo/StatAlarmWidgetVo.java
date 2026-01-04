package com.gizwits.lease.stat.vo;

import io.swagger.models.auth.In;

/**
 * Created by GaGi on 2017/7/19.
 */
public class StatAlarmWidgetVo {
    private Integer warnCount;
    private Integer warnRecord;
    private Double alarmPercent;
    private Integer orderDayCount;
    private Integer numberOfOnlineStations;
    private Integer daySignCount;
    private Integer orderAllCount;
    private Integer generalSite;
    private Integer totalBattery;

    public StatAlarmWidgetVo(Integer warnCount, Integer warnRecord, Double alarmPercent) {
        this.warnCount = warnCount;
        this.warnRecord = warnRecord;
        this.alarmPercent = alarmPercent;
    }

    public Integer getWarnCount() {

        return warnCount;
    }

    public StatAlarmWidgetVo(){
        this.warnCount = 0;
        this.warnRecord = 0;
        this.alarmPercent = 0.0;
        this.orderDayCount = 0;
        this.numberOfOnlineStations=0;
        this.daySignCount=0;
        this.orderAllCount=0;
        this.generalSite=0;
        this.totalBattery=0;
    }

    public void setWarnCount(Integer warnCount) {
        this.warnCount = warnCount;
    }

    public Integer getWarnRecord() {
        return warnRecord;
    }

    public void setWarnRecord(Integer warnRecord) {
        this.warnRecord = warnRecord;
    }

    public Double getAlarmPercent() {
        return alarmPercent;
    }

    public void setAlarmPercent(Double alarmPercent) {
        this.alarmPercent = alarmPercent;
    }

    public Integer getOrderDayCount() {
        return orderDayCount;
    }

    public void setOrderDayCount(Integer orderDayCount) {
        this.orderDayCount = orderDayCount;
    }

    public Integer getNumberOfOnlineStations() {
        return numberOfOnlineStations;
    }

    public void setNumberOfOnlineStations(Integer numberOfOnlineStations) {
        this.numberOfOnlineStations = numberOfOnlineStations;
    }

    public Integer getDaySignCount() {
        return daySignCount;
    }

    public void setDaySignCount(Integer daySignCount) {
        this.daySignCount = daySignCount;
    }

    public Integer getOrderAllCount() {
        return orderAllCount;
    }

    public void setOrderAllCount(Integer orderAllCount) {
        this.orderAllCount = orderAllCount;
    }

    public Integer getGeneralSite() {
        return generalSite;
    }

    public void setGeneralSite(Integer generalSite) {
        this.generalSite = generalSite;
    }

    public Integer getTotalBattery() {
        return totalBattery;
    }

    public void setTotalBattery(Integer totalBattery) {
        this.totalBattery = totalBattery;
    }
}
