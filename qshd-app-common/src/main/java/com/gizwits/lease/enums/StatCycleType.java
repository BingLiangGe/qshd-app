package com.gizwits.lease.enums;

/**
 * Copyright (C), 2018-2019, 骑士换电
 * FileName: StatCycleType
 * Author:   fuzball
 * Date:     2019/3/4 14:53
 * Description: 每日推送数据 统计时间点类型
 * History:
 * <author>          <time>          <version>          <desc>
 * 作者姓名           修改时间        版本号          描述
 */
public enum StatCycleType {
    DAY(1, "日"),
    WEEK(2, "周"),
    MONTH(3, "月");
    Integer statCycle;
    String desc;

    StatCycleType(Integer statCycle, String desc) {
        this.statCycle = statCycle;
        this.desc = desc;
    }

    public Integer getStatCycle() {
        return statCycle;
    }

    public void setStatCycle(Integer statCycle) {
        this.statCycle = statCycle;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
}
