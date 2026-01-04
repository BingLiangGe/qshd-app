package com.gizwits.lease.report.dto;

import lombok.Data;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.report.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-06-25 17:20
 * @Description: 线下密码操作柜子出电池和进电池记录
 */
@Data
public class OfflineOperationBatteryInfotDto {

    public static final Integer OfflineOperationBatteryInfotDtoOutType=0;//0 取出
    public static final Integer OfflineOperationBatteryInfotDtoInType=1; //1 放入
    private String password;
    private Integer inOrOutType; // 0 取出，1 放入
    private Integer inOrOutCode;  // 状态码
    private Integer doorNo; //仓门
    private String barSn;//电池条码
    private Integer bar_electricity;  //电量
}
