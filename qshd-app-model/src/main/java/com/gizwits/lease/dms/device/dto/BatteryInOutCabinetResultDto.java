package com.gizwits.lease.dms.device.dto;

import lombok.Data;

/**
 * @BelongsProject: dms
 * @BelongsPackage: com.qshd.dms.model.device.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-01-05 17:56
 * @Description: 运维人员从操作补仓或者从换电柜中取出电池的操作记录
 */
@Data
public class BatteryInOutCabinetResultDto {

    public static final Integer RESULT_OK =0;  //成功
    public static final Integer RESULT_FAILURE =1;//失败


    public static final Integer CTRLTYPE_IN=1;//进
    public static final Integer CTRLTYPE_OUT=2; //出


    private Integer result;
    private Integer ctrlType;
    private String cabinetMac;
    private String ctrlNum;
    private String barSn;// 电池sn
    private Integer Index; //仓门

    private Integer type; // 状态码

    @Override
    public String toString() {
        return "BatteryInOutCabinetResultDto{" +
                "result=" + result +
                ", ctrlType=" + ctrlType +
                ", cabinetMac='" + cabinetMac + '\'' +
                ", ctrlNum='" + ctrlNum + '\'' +
                ", barSn='" + barSn + '\'' +
                ", Index=" + Index +
                ", type=" + type +
                '}';
    }
}
