package com.gizwits.lease.order.vo;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.Date;

/**
 * 仓门订单列表Vo
 * Created by zsy on 2019/8/1.
 */
public class DoorOrderListVo {

    /** 创建时间 */
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date ctime;

    /** 订单号 */
    private String orderNo;

    /** 用户id */
    private Integer userId;

    /** 用户昵称 */
    private String nickname;

    /** 订单类型 */
    private String orderType;

    /** 电池条码 */
    private String barSn;

    /** 订单状态 */
    private String orderStatus;


    /** 操作或异常 */
    private String operationOrUnusual;

    /** 柜子和仓 例 柜子：仓 */
    private String cabinetAndDoor;

    /** 结果 */
    private String result;

    /** 结果类型 0 失败/异常操作 1 成功 */
    private Integer resultType;

    public Date getCtime() {
        return ctime;
    }

    public void setCtime(Date ctime) {
        this.ctime = ctime;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getOrderType() {
        return orderType;
    }

    public void setOrderType(String orderType) {
        this.orderType = orderType;
    }

    public String getBarSn() {
        return barSn;
    }

    public void setBarSn(String barSn) {
        this.barSn = barSn;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }

    public String getOperationOrUnusual() {
        return operationOrUnusual;
    }

    public void setOperationOrUnusual(String operationOrUnusual) {
        this.operationOrUnusual = operationOrUnusual;
    }

    public String getCabinetAndDoor() {
        return cabinetAndDoor;
    }

    public void setCabinetAndDoor(String cabinetAndDoor) {
        this.cabinetAndDoor = cabinetAndDoor;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public Integer getResultType() {
        return resultType;
    }

    public void setResultType(Integer resultType) {
        this.resultType = resultType;
    }
}
