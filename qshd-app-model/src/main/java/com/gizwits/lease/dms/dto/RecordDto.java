package com.gizwits.lease.dms.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.gizwits.boot.base.Constants;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class RecordDto {

    private Integer id;
    private String barCode;
    private Integer lifeStatus;
    private String userName;
    private Date ctime;
    private String batch;
    private Integer depotId;

    List<Integer> status;

    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    private Date startTime;

    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    private Date endTime;

    private long begin;
    private long pageSize;

    private List<Integer> ids;

}
