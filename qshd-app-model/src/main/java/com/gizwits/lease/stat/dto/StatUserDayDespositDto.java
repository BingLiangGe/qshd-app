package com.gizwits.lease.stat.dto;

/**
 * 用户每日/周押金租金统计
 */
public class StatUserDayDespositDto {
    private Integer num;
    private String city;

    public Integer getNum() {
        return num;
    }

    public void setNum(Integer num) {
        this.num = num;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }
}
