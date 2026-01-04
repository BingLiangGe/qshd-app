package com.gizwits.lease.user.dto;

import org.hibernate.validator.constraints.NotBlank;

import java.io.Serializable;

/**
 * Copyright (C), 2018-2019, 骑士换电
 * FileName: UserForMobileDto
 * Author:   fuzball
 * Date:     2019/10/11 14:33
 * Description: 用户获取验证码验证手机号格式
 * History:
 * <author>          <time>          <version>          <desc>
 * 作者姓名           修改时间        版本号          描述
 */
public class UserForMobileDto implements Serializable {
    /**
     *  手机号
     */
    @NotBlank
    private String mobile;

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }
}
