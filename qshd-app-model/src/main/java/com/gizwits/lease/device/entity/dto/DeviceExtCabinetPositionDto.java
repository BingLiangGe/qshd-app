package com.gizwits.lease.device.entity.dto;

/**
 * @author yuqing
 * @date 2018-04-20
 */
public class DeviceExtCabinetPositionDto extends DeviceExtCabinetDto {

    private double distance;

    /**
     * 限制可以借电的距离    单位 米
     */
    private int LimitDistance;

    public double getDistance() {
        return distance;
    }

    public void setDistance(double distance) {
        this.distance = distance;
    }

    public int getLimitDistance() {
        return LimitDistance;
    }

    public void setLimitDistance(int limitDistance) {
        LimitDistance = limitDistance;
    }
}
