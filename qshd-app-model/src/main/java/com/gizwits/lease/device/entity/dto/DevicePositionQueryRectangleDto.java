package com.gizwits.lease.device.entity.dto;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author yuqing
 * @date 2018-04-23
 */
public class DevicePositionQueryRectangleDto {
    @ApiModelProperty("地图画布左上角横坐标")
    private double x1;

    @ApiModelProperty("地图画布左上角纵坐标")
    private double y1;

    @ApiModelProperty("地图画布右下角横坐标")
    private double x2;

    @ApiModelProperty("地图画布右下角横坐标")
    private double y2;

    public double getX1() {
        return x1;
    }

    public void setX1(double x1) {
        this.x1 = x1;
    }

    public double getY1() {
        return y1;
    }

    public void setY1(double y1) {
        this.y1 = y1;
    }

    public double getX2() {
        return x2;
    }

    public void setX2(double x2) {
        this.x2 = x2;
    }

    public double getY2() {
        return y2;
    }

    public void setY2(double y2) {
        this.y2 = y2;
    }
}
