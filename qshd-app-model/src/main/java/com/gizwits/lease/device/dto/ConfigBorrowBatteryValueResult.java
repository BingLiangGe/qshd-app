package com.gizwits.lease.device.dto;

import lombok.Data;

import java.util.List;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-07-09 15:06
 * @Description: 柜子出电池电量阀值设置结果
 */
@Data
public class ConfigBorrowBatteryValueResult {

    List<BorrowBatteryValueDto> resultList;
}
