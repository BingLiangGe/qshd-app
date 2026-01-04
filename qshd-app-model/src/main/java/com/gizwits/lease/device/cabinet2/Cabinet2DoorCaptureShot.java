package com.gizwits.lease.device.cabinet2;

import lombok.Data;

import java.util.List;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.cabinet2
 * @Author: Micheal.chen
 * @CreateTime: 2019-07-16 12:43
 * @Description: 2.0 柜子的快照
 */
@Data
public class Cabinet2DoorCaptureShot {
    private Integer capture_shot_transformatioin_type; //1 整柜当前状态  2 单个仓门状态 3 其他待

    List<Door> doors;

    @Data
    public class Door{

        boolean if_cabinet_rental_battery;
        private Integer opt_battery_type;//1: 订单借出或者归还 2.运营操作借出或者归还 3.运营通过密码操作借出或者归还 4.其它的未知原因
        private String opt_order_no_or_password;
        private Integer bar_energy_left;//电池电量
        private Integer door_no; //仓门
        private String sn;//电池条码
        boolean if_has_battery;//是否有电池
        boolean if_door_open; //仓门是否打开

    }

}
