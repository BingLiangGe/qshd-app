package com.gizwits.lease.device.entity.dto;

import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotNull;

/**
 * @author yuqing
 * @date 2018-04-20
 */
public class DevicePositionQueryDto {

    @ApiModelProperty("矩形区域，与radius不能同时为null")
    private DevicePositionQueryRectangleDto rectangle;

    @ApiModelProperty("圆形区域的半径，与rectangle不能同时为null，单位：千米")
    private Integer radius;

    @ApiModelProperty("设备类型，恒为1")
    private Integer type = 1;

    @ApiModelProperty("位置纬度")
    @NotNull
    private Double latitude;

    @ApiModelProperty("位置经度")
    @NotNull
    private Double longitude;

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public DevicePositionQueryRectangleDto getRectangle() {
        return rectangle;
    }

    public void setRectangle(DevicePositionQueryRectangleDto rectangle) {
        this.rectangle = rectangle;
    }

    public Integer getRadius() {
        return radius;
    }

    public void setRadius(Integer radius) {
        this.radius = radius;
    }
}
