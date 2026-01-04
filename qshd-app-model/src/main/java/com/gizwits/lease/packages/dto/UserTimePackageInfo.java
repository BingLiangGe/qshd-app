package com.gizwits.lease.packages.dto;

import lombok.Data;

import java.util.Date;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.packages.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-02-5 17:31
 * @Description: ${Description}
 */
@Data
public class UserTimePackageInfo {

 private int  timePackageCardStatus;
 private String timePackageCardStatusDesc;
    private Date packageValidTime;


}
