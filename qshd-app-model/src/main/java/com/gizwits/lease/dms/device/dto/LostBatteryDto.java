package com.gizwits.lease.dms.device.dto;

import io.swagger.models.auth.In;
import lombok.Data;

import java.util.Date;

/**
 * 失联电池dto
 */
@Data
public class LostBatteryDto {

    private Date nowDate; //执行日期

    private String barCode; //条码

    private Date finalTime; //最后上报时间

    private String status;  //最后电池状态

    private Integer userId;    //用户Id

    private String moblie;  //用户电话

    private String userName;   //用户名称

    private String person;  //电池负责人

    private String remarks; //备注

    private String companyNmae; //企业名称

    private Integer personId;   //负责任id

    private String personMobile; //负责人电话
}
