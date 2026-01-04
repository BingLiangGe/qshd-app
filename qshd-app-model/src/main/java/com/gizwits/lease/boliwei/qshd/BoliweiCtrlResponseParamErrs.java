package com.gizwits.lease.boliwei.qshd;

import lombok.Data;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.boliwei.qshd
 * @Author: Micheal.chen
 * @CreateTime: 2019-04-18 13:45
 * @Description: 用户借电池出来的时候是否会多吐出电池来
 */

@Data
public class BoliweiCtrlResponseParamErrs {
    private String sn;
    private Integer idx;
}
