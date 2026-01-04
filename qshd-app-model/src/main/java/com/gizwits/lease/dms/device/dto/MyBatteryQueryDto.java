package com.gizwits.lease.dms.device.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.gizwits.boot.base.Constants;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 查询dto
 */
public class MyBatteryQueryDto implements Serializable {

    public static final Integer REPAIR = 1;//补充电池
    public static final Integer RECEIVE = 2; //返修电池

    private Integer userId;

    /** 1 补充电池  2 返修电池 */
    private Integer batteryStatus;

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Integer getBatteryStatus() {
        return batteryStatus;
    }

    public void setBatteryStatus(Integer batteryStatus) {
        this.batteryStatus = batteryStatus;
    }
}
