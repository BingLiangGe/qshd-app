package com.gizwits.lease.user.dto;

import com.gizwits.boot.dto.JwtAuthenticationDto;
import com.gizwits.lease.dms.user.entity.DmsUser;
import com.gizwits.lease.dms.user.entity.DmsUserBindCabinet;

import java.util.List;

/**
 * Description:
 * User: yinhui
 * Date: 2018-02-28
 */
public class TokenDto {

    private JwtAuthenticationDto jwtAuthenticationDto;

    private String userToken;

    private String userMobile;

    private String userName;

    private String uid;

    private DmsUser dmsUser;

    List<DmsUserBindCabinet> list;

    //0  未登录 或者登录超过15天
    private Integer type;

    /**
     * 我的电池总数
     */
    private Integer batteryCount;

    /**
     * 我的柜子总数
     */
    private Integer cabinetCount;

    private Integer oldUserId;

    public JwtAuthenticationDto getJwtAuthenticationDto() {
        return jwtAuthenticationDto;
    }

    public void setJwtAuthenticationDto(JwtAuthenticationDto jwtAuthenticationDto) {
        this.jwtAuthenticationDto = jwtAuthenticationDto;
    }

    public String getUserToken() {
        return userToken;
    }

    public void setUserToken(String userToken) {
        this.userToken = userToken;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public DmsUser getDmsUser() {
        return dmsUser;
    }

    public void setDmsUser(DmsUser dmsUser) {
        this.dmsUser = dmsUser;
    }

    public List<DmsUserBindCabinet> getList() {
        return list;
    }

    public void setList(List<DmsUserBindCabinet> list) {
        this.list = list;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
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

    public String getUserMobile() {
        return userMobile;
    }

    public void setUserMobile(String userMobile) {
        this.userMobile = userMobile;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public Integer getOldUserId() {
        return oldUserId;
    }

    public void setOldUserId(Integer oldUserId) {
        this.oldUserId = oldUserId;
    }
}

