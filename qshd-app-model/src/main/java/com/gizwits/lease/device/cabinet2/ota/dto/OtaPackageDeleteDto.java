package com.gizwits.lease.device.cabinet2.ota.dto;

import lombok.Data;

import java.util.List;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.cabinet2.ota.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-03-25 16:18
 * @Description: ${Description}
 */
@Data
public class OtaPackageDeleteDto {
    List<Integer> packageIdList;
}
