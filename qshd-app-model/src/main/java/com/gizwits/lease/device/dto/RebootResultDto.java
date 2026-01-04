package com.gizwits.lease.device.dto;

import lombok.Data;

import java.util.List;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-07-08 14:13
 * @Description: 设备重启记录结果
 */
@Data
public class RebootResultDto {

    List<RebootResult> cabinetList;
}
