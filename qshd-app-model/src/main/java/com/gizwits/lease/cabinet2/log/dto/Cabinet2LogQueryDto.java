package com.gizwits.lease.cabinet2.log.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.gizwits.boot.base.Constants;
import com.gizwits.lease.cabinet2.log.entity.Cabinet2Log;
import lombok.Data;

import java.util.Date;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.cabinet2.log.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-04-03 16:42
 * @Description: ${Description}
 */
@Data
public class Cabinet2LogQueryDto {


    Integer log_type; //0心跳1订单2离线3在线4其它5.异常上报
    Integer log_from;  //0.柜子1.服务器
    private String context;

    String cabinet_mac;

    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    Date beginTime;

    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    Date endTime;

}
