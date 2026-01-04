package com.gizwits.lease.device.cabinet2.ota.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.gizwits.boot.base.Constants;
import lombok.Data;

import java.util.Date;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.cabinet2.ota.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-03-26 10:27
 * @Description: ${Description}
 */
@Data
public class OtaRuleQueryDto {

    Integer packageId;
    String otaRuleSno;
    Integer otaRuleType; //0:区域1:按照柜子mac

    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    Date beginTime;

    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    Date endTime;
}
