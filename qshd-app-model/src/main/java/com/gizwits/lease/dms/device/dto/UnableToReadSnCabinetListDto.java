package com.gizwits.lease.dms.device.dto;

import lombok.Data;

import java.util.Date;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.dms.device.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-01-24 17:13
 * @Description: ${Description}
 */
@Data
public class UnableToReadSnCabinetListDto {

    private String barCode;
    private String cabinetName;
    private Integer cabinetDoor;
    private String cabinetProvince;
    private String cabinetCity;
    private String userName;
    private Date utime;

}
