package com.gizwits.lease.packages.dto;

/**
 * @describe:
 * @Author: zhousy
 * @Date: 2020-05-13
 **/
public class OpenCityConfig {

    /** 城市 */
    private String city;

    /** 优惠券id */
    private Integer couponId;

    /** 优惠券名称 */
    private String couponName;

    /** 结束时间 */
    private String endTime;

    /** 月卡金额（单张） */
    private Double packagePrice;

    /** 优惠券金额 */
    private Double couponPrice;

    /** 月卡天数 */
    private Integer num;

    public Integer getCouponId() {
        return couponId;
    }

    public void setCouponId(Integer couponId) {
        this.couponId = couponId;
    }

    public String getCouponName() {
        return couponName;
    }

    public void setCouponName(String couponName) {
        this.couponName = couponName;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public Double getPackagePrice() {
        return packagePrice;
    }

    public void setPackagePrice(Double packagePrice) {
        this.packagePrice = packagePrice;
    }

    public Double getCouponPrice() {
        return couponPrice;
    }

    public void setCouponPrice(Double couponPrice) {
        this.couponPrice = couponPrice;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public Integer getNum() {
        return num;
    }

    public void setNum(Integer num) {
        this.num = num;
    }
}
