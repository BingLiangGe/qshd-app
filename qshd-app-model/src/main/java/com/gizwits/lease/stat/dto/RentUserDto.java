package com.gizwits.lease.stat.dto;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 在租用户实体
 */
public class RentUserDto {

    /** 已经部署地区的在租用户数 */
    private Map<String,Integer> map;

    /** 增长数 */
    private Integer newRentUser;

    /** 时间 */
    private String timeStr;

    /** 总数 */
    private Integer rentUserTotal;

    public Integer getRentUserTotal() {
        return rentUserTotal;
    }

    public void setRentUserTotal(Integer rentUserTotal) {
        this.rentUserTotal = rentUserTotal;
    }

    public String getTimeStr() {
        return timeStr;
    }

    public void setTimeStr(String timeStr) {
        this.timeStr = timeStr;
    }

    public Map<String, Integer> getMap() {
        return map;
    }

    public void setMap(Map<String, Integer> map) {
        this.map = map;
    }

    public Integer getNewRentUser() {
        return newRentUser;
    }

    public void setNewRentUser(Integer newRentUser) {
        this.newRentUser = newRentUser;
    }
}
