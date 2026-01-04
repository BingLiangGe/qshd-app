package com.gizwits.lease.order.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.Date;

/**
 * 仓门订单列表Vo
 * Created by zsy on 2019/8/1.
 */
public class DoorOrderListDto {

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
    private Integer orderStatus;
    
    /** 租借柜门 */

    private Integer cabinetDoor;

    /** 操作或异常 */
    private String operationOrUnusual;

    /** 柜子和仓 例 柜子：仓 */
    private String cabinetAndDoor;

    /** 结果 */
    private String result;

    /** 柜子mac */
    private String cabinetMac;

    /** 柜子上报电池条码，归还操作插入条码 */
    private String cursn;

    /** 错误码 */
    private String errCode;

    /** 消息 */
    private String message;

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

    public Integer getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(Integer orderStatus) {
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

    public String getCabinetMac() {
        return cabinetMac;
    }

    public void setCabinetMac(String cabinetMac) {
        this.cabinetMac = cabinetMac;
    }

    public Integer getCabinetDoor() {
        return cabinetDoor;
    }

    public void setCabinetDoor(Integer cabinetDoor) {
        this.cabinetDoor = cabinetDoor;
    }

    public String getCursn() {
        return cursn;
    }

    public void setCursn(String cursn) {
        this.cursn = cursn;
    }

    public String getErrCode() {
        return errCode;
    }

    public void setErrCode(String errCode) {
        this.errCode = errCode;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Integer getResultType() {
        return resultType;
    }

    public void setResultType(Integer resultType) {
        this.resultType = resultType;
    }
}
