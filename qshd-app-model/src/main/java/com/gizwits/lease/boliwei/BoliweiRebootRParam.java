package com.gizwits.lease.boliwei;

import lombok.Data;

//TODO 上报重启
@Data
public class BoliweiRebootRParam {
    public static final String RESULT_SUCCESS = "success";
    public static final String RESULT_FAILURE = "failure";

    private Integer level;
    private String result;
    private String utc;
}
