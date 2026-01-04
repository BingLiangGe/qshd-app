package com.gizwits.lease.pinorder.entity.dto;

import lombok.Data;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.pinorder.entity.dto
 * @Author: Micheal.chen
 * @CreateTime: 2018-12-12 17:38
 * @Description: ${Description}
 */
@Data
public class PinKeyResultDto {

    public static final Integer remand_pinkey_ok =1;
    public static final Integer remand_pinkey_failure =2;
    public static final Integer borrow_pinkey_ok =3;
    public static final Integer borrow_pinkey_failure =4;

    private String cabinetMac;
    private Integer pinKey;
    private String barSn;// 电池sn
    private Integer Index; //仓门
    private Integer  result;
    private Integer type; // 状态码还或者借的状态码

}
