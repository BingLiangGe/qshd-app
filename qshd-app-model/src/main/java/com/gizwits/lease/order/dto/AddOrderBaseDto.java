package com.gizwits.lease.order.dto;

/**
 * 手动操作订单dto
 * Created by zsy on 2019/8/1.
 */
public class AddOrderBaseDto {

    /**
     * 出借电池条码
     */
    private String borrowBarSn;
    /**
     * 归还电池条码
     */
    private String returnBarSn;
    /**
     * 用户ID
     */
    private Integer userId;
    /**
     * 操作类型 0 借电  1 换电  2 还电
     */
    private Integer type;
    /**
     * 手动操作订单的城市
     */
    private String city;

    public String getBorrowBarSn() {
        return borrowBarSn;
    }

    public void setBorrowBarSn(String borrowBarSn) {
        this.borrowBarSn = borrowBarSn;
    }

    public String getReturnBarSn() {
        return returnBarSn;
    }

    public void setReturnBarSn(String returnBarSn) {
        this.returnBarSn = returnBarSn;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    @Override
    public String toString() {
        return "AddOrderBaseDto{" +
                "borrowBarSn='" + borrowBarSn + '\'' +
                ", returnBarSn='" + returnBarSn + '\'' +
                ", userId=" + userId +
                ", type=" + type +
                ", city='" + city + '\'' +
                '}';
    }
}
