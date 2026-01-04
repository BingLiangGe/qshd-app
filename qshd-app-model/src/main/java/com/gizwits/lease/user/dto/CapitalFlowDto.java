package com.gizwits.lease.user.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class CapitalFlowDto {

    private String str;

    private String name;

    private Integer feeType;

    private Integer type;


    private Integer num;

    private Double expenditure;

    private Double profit;

    private Double discount;

    private List<Integer> ids;

    private Integer userId;

    private String year;

    private String month;

    private Integer[] types;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    private Date beginTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    private Date endTime;

    private String city;
}
