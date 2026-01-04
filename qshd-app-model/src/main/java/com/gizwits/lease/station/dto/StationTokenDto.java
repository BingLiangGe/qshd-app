package com.gizwits.lease.station.dto;

import com.gizwits.boot.dto.JwtAuthenticationDto;
import org.omg.CORBA.INTERNAL;

/**
 * Description:
 * User: zsy
 * Date: 2018-06-11
 */
public class StationTokenDto {

    private JwtAuthenticationDto jwtAuthenticationDto;

    private String uid;

    //微信openid
    private String openid;

    //名称
    private String name;

    //站长登录类型 0 未审核  1 通过 2 拒绝  3 超过3天未登录 或 未登录过
    private Integer type;

    //图像地址
    private String url;

    /**
     * 我的电池总数
     */
    private Integer batteryCount;

    /**
     * 我的柜子总数
     */
    private Integer cabinetCount;

    public JwtAuthenticationDto getJwtAuthenticationDto() {
        return jwtAuthenticationDto;
    }

    public void setJwtAuthenticationDto(JwtAuthenticationDto jwtAuthenticationDto) {
        this.jwtAuthenticationDto = jwtAuthenticationDto;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getOpenid() {
        return openid;
    }

    public void setOpenid(String openid) {
        this.openid = openid;
    }

    public Integer getBatteryCount() {
        return batteryCount;
    }

    public void setBatteryCount(Integer batteryCount) {
        this.batteryCount = batteryCount;
    }

    public Integer getCabinetCount() {
        return cabinetCount;
    }

    public void setCabinetCount(Integer cabinetCount) {
        this.cabinetCount = cabinetCount;
    }
}

