package com.gizwits.lease.pinorder.entity.dto;


import java.io.Serializable;

public class CabinetPinOrderDto implements Serializable  {


    /**
     * 6位随机pin码
     */
    private Integer pinkey;

    /**
     * 用户的id
     */
    private Integer userId;
    /**
     * 归还电池条码
     */
    private String inBarSn;
    /**
     * 借出电池条码
     */
    private String outBarSn;
    /**
     * 归还柜门
     */
    private Integer inIdx;
    /**
     * 借出的柜门
     */
    private Integer outIdx;


    /**
     * 归还订单状态
     */
    private Integer inOrderStatus;

    /**
     * 归还订单状态
     */
    private Integer outOrderStatus;

    private String inOrderNo;

    private String outOrderNo;




    public Integer getPinkey() {
        return pinkey;
    }

    public void setPinkey(Integer pinkey) {
        this.pinkey = pinkey;
    }



    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getInBarSn() {
        return inBarSn;
    }

    public void setInBarSn(String inBarSn) {
        this.inBarSn = inBarSn;
    }

    public String getOutBarSn() {
        return outBarSn;
    }

    public void setOutBarSn(String outBarSn) {
        this.outBarSn = outBarSn;
    }

    public Integer getInIdx() {
        return inIdx;
    }

    public void setInIdx(Integer inIdx) {
        this.inIdx = inIdx;
    }

    public Integer getOutIdx() {
        return outIdx;
    }

    public void setOutIdx(Integer outIdx) {
        this.outIdx = outIdx;
    }

    public void setInOrderStatus(Integer inOrderStatus) {
        this.inOrderStatus = inOrderStatus;
    }

    public void setOutOrderStatus(Integer outOrderStatus) {
        this.outOrderStatus = outOrderStatus;
    }

    public Integer getInOrderStatus() {
        return inOrderStatus;
    }

    public Integer getOutOrderStatus() {
        return outOrderStatus;
    }

    public void setInOrderNo(String inOrderNo) {
        this.inOrderNo = inOrderNo;
    }

    public void setOutOrderNo(String outOrderNo) {
        this.outOrderNo = outOrderNo;
    }

    public String getOutOrderNo() {
        return outOrderNo;
    }

    public String getInOrderNo() {
        return inOrderNo;
    }
}
