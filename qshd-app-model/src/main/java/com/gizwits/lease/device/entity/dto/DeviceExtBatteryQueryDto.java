package com.gizwits.lease.device.entity.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * @author yuqing
 * @date 2018-04-18
 */
public class DeviceExtBatteryQueryDto {

    @ApiModelProperty("搜索类型，barCode：电池条码；location：位置，坐标的格式是latitude,longitude；mac：MAC地址")
    private String search;

    @JsonIgnore
    private String longitude;

    @JsonIgnore
    private String latitude;

    @ApiModelProperty("搜索关键字")
    private String keyword;

    @ApiModelProperty("设备状态：2：离线，8：正常，6：故障，9：报警")
    private Integer status;

    @ApiModelProperty("在线状态：1：在线，2：离线")
    private Integer onlineStatus;

    private List<String> snos;

    @ApiModelProperty("设备激活状态：1：未激活，2：激活，3：丢失")
    private Integer activateStatus;

//    private String city;

    private Integer agentId;

    public Integer getOnlineStatus() {
        return onlineStatus;
    }

    public void setOnlineStatus(Integer onlineStatus) {
        this.onlineStatus = onlineStatus;
    }

    public String getLongitude() {
        return longitude;
    }

    public void setLongitude(String longitude) {
        this.longitude = longitude;
    }

    public String getLatitude() {
        return latitude;
    }

    public void setLatitude(String latitude) {
        this.latitude = latitude;
    }

    public String getSearch() {
        return search;
    }

    public void setSearch(String search) {
        this.search = search;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public List<String> getSnos() {
        return snos;
    }

    public void setSnos(List<String> snos) {
        this.snos = snos;
    }

    public Integer getActivateStatus() {
        return activateStatus;
    }

    public void setActivateStatus(Integer activateStatus) {
        this.activateStatus = activateStatus;
    }

//    public String getCity() {
//        return city;
//    }
//
//    public void setCity(String city) {
//        this.city = city;
//    }

    public Integer getAgentId() {
        return agentId;
    }

    public void setAgentId(Integer agentId) {
        this.agentId = agentId;
    }
}
