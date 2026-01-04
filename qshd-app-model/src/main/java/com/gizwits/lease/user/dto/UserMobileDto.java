package com.gizwits.lease.user.dto;

/**
 * Created by GaGi on 2019/1/22.
 */
public class UserMobileDto {

    /** 手机号 */
    private String mobile ;
    /** 用户id */
    private Integer userId;

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }
}
