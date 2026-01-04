package com.gizwits.lease.cabinet2warning.dto;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.cabinet2warning.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-05-23 18:06
 * @Description: ${Description}
 */
public class ChargingStatusAbnormalDto {
    private int door_no;
    private Double status;
    public void setDoor_no(int door_no) {
        this.door_no = door_no;
    }
    public int getDoor_no() {
        return door_no;
    }

    public void setStatus(Double status) {
        this.status = status;
    }
    public Double getStatus() {
        return status;
    }

}
