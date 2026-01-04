package com.gizwits.lease.packages.dto;

import javax.validation.constraints.NotNull;

/**
 * Copyright (C), 2018-2019, 骑士换电
 * FileName: TimePackageCouponDto
 * Author:   fuzball
 * Date:     2019/11/5 9:32
 * Description: 双十一活动任务2，任务3传参
 * History:
 * <author>          <time>          <version>          <desc>
 * 作者姓名           修改时间        版本号          描述
 */
public class TimePackageCouponDto {

    @NotNull
    private String city;
    @NotNull
    private int type;

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }
}
