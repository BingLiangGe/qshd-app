package com.gizwits.lease.device.cabinet2;

import lombok.Data;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.cabinet2
 * @Author: Micheal.chen
 * @CreateTime: 2019-02-25 20:15
 * @Description: ${Description}
 */
@Data
public class OrderCtrlResultData {

    //订单号
    private String order_no;
    // 执行结果
    private Integer result; //0 成功，1失败
    // 执行过程类型
    private Integer order_result_type;
    // 执行过程相关的门编号
    private Integer door_no;
    // 执行过程相关的电池条码
    private String sn;

    //电池电量的百分比
    private Integer batSoc;

    //归还订单是否下发借指令
    boolean if_change_battery_process;


    @Override
    public String toString() {
        return "OrderCtrlResultData{" +
                "order_no='" + order_no + '\'' +
                ", result=" + result +
                ", order_result_type=" + order_result_type +
                ", door_no=" + door_no +
                ", sn='" + sn + '\'' +
                ", batSoc=" + batSoc +
                ", if_change_battery_process=" + if_change_battery_process +
                '}';
    }
}
