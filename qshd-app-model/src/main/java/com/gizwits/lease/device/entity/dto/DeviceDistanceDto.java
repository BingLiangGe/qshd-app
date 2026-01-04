package com.gizwits.lease.device.entity.dto;

/**
 * @author yuqing
 * @date 2018-04-20
 */
public class DeviceDistanceDto extends DeviceBaseDto {

    private Double distance;

    /**
     * 电池状态
     */
    private Integer status;

    /**
     * 对应电池状态总数
     */
    private  Integer countNum;

    public Double getDistance() {
        return distance;
    }

    public void setDistance(Double distance) {
        this.distance = distance;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getCountNum() {
        return countNum;
    }

    public void setCountNum(Integer countNum) {
        this.countNum = countNum;
    }
}
