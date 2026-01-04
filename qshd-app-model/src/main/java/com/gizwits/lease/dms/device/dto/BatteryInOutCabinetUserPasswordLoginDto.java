package com.gizwits.lease.dms.device.dto;

import lombok.Data;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.dms.device.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-07-11 19:48
 * @Description: 运营人员使用密码登陆，操作电池记录
 */
@Data
public class BatteryInOutCabinetUserPasswordLoginDto {
    private String barSn;
    private Integer door_no;
    private String  cabinet_login_password;
    private Integer InOrOutType; //BatteryInOutCabinetResultDto.CTRLTYPE_OUT
}
