package com.gizwits.lease.device.dto;


import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.Date;

/**
 * <p>
 * 指令记录
 * </p>
 *
 * @author zhousy
 * @since
 */
public class DeviceCommandLogDto {

    /**
     * 订单号 关联可查出操作用户
     */
    private String orderNo;
    /**
     * 订单类型  一代柜对应一代，二代对应二代 CabinetAndrProtocolType
     */
    private String orderType;
    /**
     * 上报时间
     */
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date ctime;
    /**
     * 上报的柜子Mac地址
     */
    private String cabinetMac;
    /**
     * 上报的柜子单元仓编号
     */
    private Integer cabinetDoor;
    /**
     * 上报的电池条码
     */
    private String barCode;
    /**
     * 上报原始数据内容
     */
    private String dataInfo;

    /** 消息来源 0柜子，1服务端，2小程序端， 3"运营管理后台"， 4"运营助手"   详见 CabinetAndrProtocolFrom */
    private Integer from;

    /** 柜子类型 1 一代柜 2 2代柜 */
    private Integer cabinetType;

    /** 订单关联用户id */
    private Integer userId;

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public String getOrderType() {
        return orderType;
    }

    public void setOrderType(String orderType) {
        this.orderType = orderType;
    }

    public Date getCtime() {
        return ctime;
    }

    public void setCtime(Date ctime) {
        this.ctime = ctime;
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

    public String getBarCode() {
        return barCode;
    }

    public void setBarCode(String barCode) {
        this.barCode = barCode;
    }

    public String getDataInfo() {
        return dataInfo;
    }

    public void setDataInfo(String dataInfo) {
        this.dataInfo = dataInfo;
    }

    public Integer getFrom() {
        return from;
    }

    public void setFrom(Integer from) {
        this.from = from;
    }

    public Integer getCabinetType() {
        return cabinetType;
    }

    public void setCabinetType(Integer cabinetType) {
        this.cabinetType = cabinetType;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }
}
