package com.gizwits.lease.device.cabinet2.ota.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.gizwits.boot.base.Constants;
import lombok.Data;

import java.util.Date;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.cabinet2.ota.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-03-25 16:24
 * @Description: ${Description}
 */
@Data
public class OtaPackageQueryDto {
    Integer id;
    Integer type; //0.柜子apk  1.单元仓固件2.消防固件3.系统固件
    String name;//版本名称
    String version; //软件版本

    boolean isDetail;

    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    Date beginTime;

    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    Date endTime;
}
