package com.gizwits.lease.device.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.gizwits.boot.base.Constants;
import lombok.Data;

import java.util.Date;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-03-26 15:07
 * @Description: ${Description}
 */
@Data
public class DeviceAndrCabinetQueryDto {
    String name;
    String mac;
    String city;
    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    Date beginTime;
    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    Date endTime;
    Integer onlineStatus;  //1 在线，2 离线
    private boolean isGroupByCity;
}
