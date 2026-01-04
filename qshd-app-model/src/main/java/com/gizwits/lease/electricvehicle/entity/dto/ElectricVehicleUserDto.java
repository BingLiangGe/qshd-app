package com.gizwits.lease.electricvehicle.entity.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.models.auth.In;
import lombok.Data;

import java.util.Date;

@Data
public class ElectricVehicleUserDto {
    private String mobile;
    private String frameNumber;

    private Integer id;
    private Integer electricVehicleId;
    private Integer userId;
    private Integer status;
    private Date ctime;
    private Date pointTime;
    private Integer pointStatus;
    private String affiliatedEnterprises;
    private String username;
    private String licensePlateNumber;
    private Date utime;
    private Integer enterpriseId;
    private String nickname;
    private Integer oldUserId;

    /**
     * 开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;

    //是否上个月查询
    private String isTrue;
}
