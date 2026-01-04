package com.gizwits.lease.device.cabinet2.ota.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.gizwits.boot.base.Constants;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.cabinet2.ota.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-03-19 18:36
 * @Description: ${Description}
 */
@Data
public class OtaRuleDto {

    private String otaRuleSno;
    private Integer otaRuleType;//0:代表区域,1:代表按照柜子mac升级所有柜子 2.灰度柜子mac 地址
    private Integer otaPackageId;
    private List<String> cabinetMacList;
    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    private Date beginTime;
    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    private Date endTime;
    private List<String> cityList;
    private Integer forceType;   // 是否强制升级 0  不强制(低升高) 1 强制（升级所有）


}
