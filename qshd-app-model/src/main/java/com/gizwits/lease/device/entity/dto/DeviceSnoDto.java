package com.gizwits.lease.device.entity.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.gizwits.boot.annotation.Query;

import java.io.Serializable;

/**
 * Description:根据sno查询dto
 * User: yinhui
 * Date: 2018-01-22
 */
public class DeviceSnoDto implements Serializable{

    @Query(field = "sno")
    private String sno;

    @JsonIgnore
    @Query(field = "is_deleted")
    private Integer isDeleted =0;


    public String getSno() {
        return sno;
    }

    public void setSno(String sno) {
        this.sno = sno;
    }

    public Integer getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = 0;
    }

}
