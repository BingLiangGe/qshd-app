package com.gizwits.lease.device.cabinet2;

import lombok.Data;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.cabinet2
 * @Author: Micheal.chen
 * @CreateTime: 2019-07-09 19:13
 * @Description: 运营助手操作开仓取出电池或者放入电池的操作
 */
@Data
public class OperationAssistantOpenDoorDto {

    private String ctrl_no;//操作编号
    private Integer door_no;//仓门号
    private Integer time_out_config;// 指令超时设置，默认是5秒
    private Integer ctrl_type;//操作类型   0 放入电池 1 取出电池



}
