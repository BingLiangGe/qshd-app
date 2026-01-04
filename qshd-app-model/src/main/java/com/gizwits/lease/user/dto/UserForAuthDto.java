package com.gizwits.lease.user.dto;

import org.hibernate.validator.constraints.NotBlank;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * Copyright (C), 2018-2019, 骑士换电
 * FileName: UserForAuthDto
 * Author:   fuzball
 * Date:     2019/10/11 14:33
 * Description: 美团用户登录隐藏式校验
 * History:
 * <author>          <time>          <version>          <desc>
 * 作者姓名           修改时间        版本号          描述
 */
public class UserForAuthDto implements Serializable {
    /**
     *  手机号
     */
    @NotBlank
    private String mobile;
    @NotNull
    @NotEmpty
    private String mtDriverId;

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getMtDriverId() {
        return mtDriverId;
    }

    public void setMtDriverId(String mtDriverId) {
        this.mtDriverId = mtDriverId;
    }
}
