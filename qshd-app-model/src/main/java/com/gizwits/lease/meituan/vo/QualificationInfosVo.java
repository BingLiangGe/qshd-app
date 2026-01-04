package com.gizwits.lease.meituan.vo;

/**
 * Copyright (C), 2018-2020, 骑士换电
 * FileName: QualificationInfosVo
 * Author:   fuzball
 * Date:     2020/1/10 14:27
 * Description:
 * History:
 * <author>          <time>          <version>          <desc>
 * 作者姓名           修改时间        版本号          描述
 */
public class QualificationInfosVo {
    /**
     * 是否免押
     * 1是 0否
     */
    private Integer freeDeposit = 0;

    /**
     * 押金缴纳状态
     * 1 已缴纳 0 未缴纳
     */
    private Integer depositStatus;

    /**
     * 月卡有效时间戳
     */
    private long rentExpires;
    /**
     * 当前激活月卡得有效期
     */
    private long curRentExpires;

    /**
     * 城市id
     */
    private Integer cityId;

    public Integer getFreeDeposit() {
        return freeDeposit;
    }

    public void setFreeDeposit(Integer freeDeposit) {
        this.freeDeposit = freeDeposit;
    }

    public Integer getDepositStatus() {
        return depositStatus;
    }

    public void setDepositStatus(Integer depositStatus) {
        this.depositStatus = depositStatus;
    }

    public long getRentExpires() {
        return rentExpires;
    }

    public void setRentExpires(long rentExpires) {
        this.rentExpires = rentExpires;
    }

    public Integer getCityId() {
        return cityId;
    }

    public void setCityId(Integer cityId) {
        this.cityId = cityId;
    }

    public long getCurRentExpires() {
        return curRentExpires;
    }

    public void setCurRentExpires(long curRentExpires) {
        this.curRentExpires = curRentExpires;
    }
}
