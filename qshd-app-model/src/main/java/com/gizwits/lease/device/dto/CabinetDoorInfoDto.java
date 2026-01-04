package com.gizwits.lease.device.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.gizwits.boot.base.Constants;
import lombok.Data;

import java.util.Date;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-06-26 14:06
 * @Description: 柜子中的仓门信息情况
 */
@Data
public class CabinetDoorInfoDto {
    private Integer doorNo;
    private String barSn;
    private double barElectricity; //电量
    private boolean existBar;   //是否存在电池
    private Integer doorStatus;///0 启用的状态，1 禁用的状态
    Integer battery_chip_realtime_highest_temperature; //电芯实时最高温度
    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    private Date utime;
    private  Boolean  door_if_open;//仓门是否打开
    String cabinetDoorStatusDesc;//仓门状态描述
}
