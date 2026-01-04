package com.gizwits.lease.dms.device.dto;

import io.swagger.models.auth.In;
import lombok.Data;

import java.util.List;

/**
 * @BelongsProject: dms
 * @BelongsPackage: com.qshd.dms.model.device.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-01-11 15:52
 * @Description: ${Description}
 */
@Data
public class ScanBatteryDto {

    public static final Integer INWAREHOUSE_CTRLTYPE=1;//二次入库
    public static final Integer OUTWAREHOUSE_CTRLTYPE=2;//出库
    public static final Integer RETURNTOFACTORY_CTRLTYPE=3;//返厂
    public static final Integer FIRST_WAREHOUSING=4;//首次入库


    private Integer ctrlType;
    //入库code list
    private String[] braCodes;

    //计划id
    private Integer planId;

    //批次
    private String batch;

    private String barCode;

}
