package com.gizwits.lease.device.entity.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;

import java.util.Date;
import java.util.List;

/**
 * @author yuqing
 * @date 2018-04-18
 */
public class DeviceExtCabinetDoorQueryDto {

    @ApiModelProperty("充电站sno")
    private String sno;

    private String mac;

    private String name;

    private Integer begin;

    private Integer size;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    private Date beginTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    private Date endTime;

    private Integer doorEnable;
    /**充电状态**/
    private Integer chargeEnable;

    private List<String> ids;

    public String getSno() {
        return sno;
    }

    public void setSno(String sno) {
        this.sno = sno;
    }

    public void setMac(String mac) {
        this.mac = mac;
    }

    public String getMac() {
        return mac;
    }

    public void setBegin(Integer begin) {
        this.begin = begin;
    }

    public Integer getBegin() {
        return begin;
    }

    public void setSize(Integer size) {
        this.size = size;
    }

    public Integer getSize() {
        return size;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setBeginTime(Date beginTime) {
        this.beginTime = beginTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    public Date getBeginTime() {
        return beginTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setDoorEnable(Integer doorEnable) {
        this.doorEnable = doorEnable;
    }

    public Integer getDoorEnable() {
        return doorEnable;
    }

    public List<String> getIds() {
        return ids;
    }

    public void setIds(List<String> ids) {
        this.ids = ids;
    }

    public Integer getChargeEnable() {
        return chargeEnable;
    }

    public void setChargeEnable(Integer chargeEnable) {
        this.chargeEnable = chargeEnable;
    }
}
