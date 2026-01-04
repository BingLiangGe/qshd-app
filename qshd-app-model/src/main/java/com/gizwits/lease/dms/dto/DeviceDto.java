package com.gizwits.lease.dms.dto;

import lombok.Data;

import java.util.List;

@Data
public class DeviceDto {

    public static final Integer CTRLTYPE_IN=1;//进
    public static final Integer CTRLTYPE_OUT=2; //出
    private String sno;
    private String ctrlNumber;
    private Integer ctrlType;
    private String barCode;


    //操作人员
    private Integer userId;

    //仓门
    private Integer door;

    private Boolean falg;

    private String reason;

    /**
     * 批量仓门
     */
    private Integer[] doors;


    @Override
    public String toString() {
        return "DeviceDto{" +
                "sno='" + sno + '\'' +
                ", ctrlNumber='" + ctrlNumber + '\'' +
                ", ctrlType=" + ctrlType +
                ", barCode='" + barCode + '\'' +
                ", userId=" + userId +
                ", door=" + door +
                '}';
    }
}
