package com.gizwits.lease.device.cabinet2;

import com.gizwits.lease.device.cabinet2.ota.dto.DoorVersionInfo;
import lombok.Data;

import java.util.List;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.cabinet2
 * @Author: Micheal.chen
 * @CreateTime: 2019-02-25 15:32
 * @Description: 柜子心跳参数
 */
@Data
public class HeartData {
    //总电量，单位：kwh
    private double energy;
    //可借用数量
    private Integer borrow_avail;
    //可还数量
    private Integer remand_avail;
    //是否可换，0 or 1
    private Integer exchange_avail;
    //电池数
    private Integer bat_sum;
    //门数
    private Integer door_sum;
    // 充电柜状态：
    // err -> 故障,
    // disable -> 停用,
    // normal -> 正常
    private Integer status;

    private Integer door_coding_status; //0 未编码 1 编码  DoorCodingStatus.java

    private List<DoorVersionInfo> doorsVer;

    /**
     * 柜子端的信号强度
     */
    private Integer rssi;

}
