package com.gizwits.lease.pinorder.entity.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.pinorder.entity.dto
 * @Author: Micheal.chen
 * @CreateTime: 2018-12-11 13:58
 * @Description: ${Description}
 */
@Data
public class PinOrderQueryDto {
    private  String cabinetMac;
    @ApiModelProperty("pin码使用地点")
    private String cabinetName;
    private  String userNickName;
    private Integer userId;
    private  String orderNo;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    private Date beginTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    private Date endTime;

    private  Integer currentPage;
    private Integer pagesize;

    private  Integer begin;

    private  Integer end;

    private String inBarSn;
    private  String outBarSn;







}
