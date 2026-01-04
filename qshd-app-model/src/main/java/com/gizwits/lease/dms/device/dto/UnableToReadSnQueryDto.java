package com.gizwits.lease.dms.device.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.gizwits.boot.annotation.Query;
import com.gizwits.boot.base.Constants;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @BelongsProject: gizwits-dms
 * @BelongsPackage: com.gizwits.lease.dms.device.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-01-24 16:50
 * @Description: ${Description}
 */
@Data
public class UnableToReadSnQueryDto {
    private String bindCabinetUserName;
    private String bindCabinetName;
    private String bindCabinetProvince;
    private String bindCabinetCity;
    private String status ;
    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    private Date startTime;

    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    private Date endTime;

    private long begin;
    private long pageSize;

    @JsonIgnore
//    @Query(field = "cabinet_mac", operator = Query.Operator.in)
    private List<String> ids;

}
