package com.gizwits.lease.dms.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class DoorDto {
    // 序号
    private Integer index;
    // 工作状态：
    // fault -> 故障,
    // normal -> 正常
    private String status;
    // 门锁状态:
    // open -> 门锁打开
    // close -> 门锁锁上
    private String d_locker;
    // 柜门内电池的sn
    // 若无电池，值为“null”
    private String sn;
    // 电池锁状态：
    // open -> 电池锁打开
    // close -> 电池锁锁上
    private String b_locker;
    // 电池电压, 单位：V
    private BigDecimal vol;
    // 电池容量, 单位：mAh
    private BigDecimal cap;
    // 电池剩余电量, 单位: %
    private BigDecimal energy_left;

    private Integer banstat;//禁用状态 0 = 启用 1 = 禁用

    //是否禁用
    private Boolean falg;

    //禁用原因
    private String reason;
}
