package com.gizwits.lease.stat.dto;

import java.util.Date;
import java.util.List;

/**
 * 在租用户实体
 */
public class RentUserCountDto {

    /** 市 */
   private String city;

   /** 在租用户 */
   private Integer userCount;

   /** 新增在租用户统计 */
   private Integer newUserCount;

    public Integer getNewUserCount() {
        return newUserCount;
    }

    public void setNewUserCount(Integer newUserCount) {
        this.newUserCount = newUserCount;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public Integer getUserCount() {
        return userCount;
    }

    public void setUserCount(Integer userCount) {
        this.userCount = userCount;
    }
}
