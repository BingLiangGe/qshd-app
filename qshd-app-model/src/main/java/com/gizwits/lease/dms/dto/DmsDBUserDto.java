package com.gizwits.lease.dms.dto;

import lombok.Data;

/**
 * 运营助手后台用户dto
 */
@Data
public class DmsDBUserDto {
    private Integer id;
    private String mobile;
    private String userName;
    private Integer repairBattery;
    private Integer enterBattery;


}
