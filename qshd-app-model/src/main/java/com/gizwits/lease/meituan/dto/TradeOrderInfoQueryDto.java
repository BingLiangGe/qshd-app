package com.gizwits.lease.meituan.dto;

/**
 * @author jw
 * @date 2019/12/30 14:50
 * @description
 */
public class TradeOrderInfoQueryDto {
    /**
     * 1 押⾦ 2 租⾦
     */
    private Integer type;
    /**
     * 美团侧交易订单号 fromType 为2 时可为空
     */
    private String tradeNo;

    /**
     * 订单创建时间 时间戳
     */
    private long ctime;
    /**
     * 套餐名称
     */
    private String packageName;
    /**
     * 状态-1 未知 0 未激活 1 使⽤中 2 冻结
     */
    private Integer status;
    /**
     * 有效期
     */
    private Integer rentValue;
    /**
     * 有效期单位 1 天 2 ⽉ 3 年 4次
     */
    private Integer unit;
    /**
     * 套餐说明
     */
    private String packageDesc;
    /**
     * 价格 fromType 为2时 价格可以为-1 代表不提供
     */
    private double price;
    /**
     * 购买卡渠道类型 1美团 2供应商
     */
    private Integer fromType;
    /**
     * 是否可退 1可退 0不可退
     */
    private Integer refundable;
    /**
     * 城市id 美团侧城市id
     */
    private Integer cityId;
    /**
     * 城市名称
     */
    private String cityName;

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getTradeNo() {
        return tradeNo;
    }

    public void setTradeNo(String tradeNo) {
        this.tradeNo = tradeNo;
    }

    public String getPackageName() {
        return packageName;
    }

    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getRentValue() {
        return rentValue;
    }

    public void setRentValue(Integer rentValue) {
        this.rentValue = rentValue;
    }

    public Integer getUnit() {
        return unit;
    }

    public void setUnit(Integer unit) {
        this.unit = unit;
    }

    public String getPackageDesc() {
        return packageDesc;
    }

    public void setPackageDesc(String packageDesc) {
        this.packageDesc = packageDesc;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public Integer getFromType() {
        return fromType;
    }

    public void setFromType(Integer fromType) {
        this.fromType = fromType;
    }

    public Integer getRefundable() {
        return refundable;
    }

    public void setRefundable(Integer refundable) {
        this.refundable = refundable;
    }

    public Integer getCityId() {
        return cityId;
    }

    public void setCityId(Integer cityId) {
        this.cityId = cityId;
    }

    public String getCityName() {
        return cityName;
    }

    public void setCityName(String cityName) {
        this.cityName = cityName;
    }

    public long getCtime() {
        return ctime;
    }

    public void setCtime(long ctime) {
        this.ctime = ctime;
    }

    @Override
    public String toString() {
        return "TradeOrderInfoQueryDto{" +
                "type=" + type +
                ", tradeNo='" + tradeNo + '\'' +
                ", ctime=" + ctime +
                ", packageName='" + packageName + '\'' +
                ", status=" + status +
                ", rentValue=" + rentValue +
                ", unit=" + unit +
                ", packageDesc='" + packageDesc + '\'' +
                ", price=" + price +
                ", fromType=" + fromType +
                ", refundable=" + refundable +
                ", cityId=" + cityId +
                ", cityName='" + cityName + '\'' +
                '}';
    }
}
