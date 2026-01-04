package com.gizwits.lease.device.cabinet2.ota.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.gizwits.boot.base.Constants;
import lombok.Data;

import java.util.Date;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.cabinet2.ota.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-07-25 14:36
 * @Description: 柜子升级历史记录
 */
@Data
public class CabinetOtaUpdateHistoryListDto {

    private String cabinet_sno;
    private String version;
    private String content;
    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    private Date ctime;

}
