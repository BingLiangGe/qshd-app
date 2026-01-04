package com.gizwits.lease.device.battery.dto;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 电池疑似丢失记录列表
 * </p>
 *
 * @author fuzball
 * @since 2019-01-22
 */
@Data
public class BatteryDoubtLossListDto {
    /**
     * 订单扩展表-电池条码
     */
    private String orderExtBatteryBarCode;
    private String orderExtRentalTime;//订单扩展表-借出时间
    private String orderExtRentalCabinetSno;//订单扩展表-借出柜子设备的sno
    private String orderExtReturnTime;//订单扩展表-归还时间
    private String orderExtReturnCabinetSno;
    /**
     * 订单号
     */
    private String orderNo;
    /**
     * 统计时间
     */
    private Date ctime;
    /**
     * 更新操作时间
     */
    private Date utime;
    private String sno;//订单列表---设备sno
    /**
     * 设备Mac
     */
    private String cabinetMac;
    //private String mac;//订单列表---设备Mac

    /**
     * 设备名称
     */
    private String deviceSnoName;//设备列表---基于sno匹配查询的设备名称
    private String deviceMacName;//设备列表---基于Mac匹配查询的设备名称 用于区分设备被删除后，改变地址又重新导入
    /**
     * 订单用户涉及操作
     */
    private String orderCommad;

    private String serviceModeName;//订单列表--收费模型地区
    /**
     * 所属用户ID
     */
    private Integer userId;
    /**
     * 所属用户昵称
     */
    private String username;
    private Integer agentId;//订单列表---上级代理商id
    private Integer rentalCabinetIndex;//订单列表--新订单流程租借仓门编号
    private String rentalCabinetName;//订单列表---新订单流程租借地点名称
    private String rentalCabinetMac;//订单列表---新订单流程租借Mac地址
    private Date rentalTime;//订单列表---新订单流程租借时间
    private Date returnTime;//订单列表---新订单流程归还时间
    private Integer returnCabinetIndex;//订单列表---新订单流程归还仓门编号
    private String returnCabinetName;//订单列表---新订单流程归还地点名称
    private String returnCabinetMac;//订单列表---新订单流程归还Mac地址
    /**
     * 订单借出的电池条码
     */
    private String orderBaSn;
    private String orderBaSnReturn;//订单异常归还的电池条码，条码对不上的时候
    /**
     * 订单最终操作
     */
    private String orderRemark;
    private Integer launchAreaId;//订单列表---投放地点绑定ID
    private Integer orderStatus;//订单列表---订单状态
    /**
     * 所属企业ID
     */
    private Integer companyId;
    /**
     * 所属企业名称
     */
    private String companyName;
    /**
     * 企业代缴金额
     */
    private BigDecimal companyFee;
    private Date joinTime;//企业员工---员工加入时间
    private String lossOrderNo;//疑似丢失---疑似丢失订单号，匹配

    /**
     * 是否标识删除
     */
    private Integer lossIsDeleted;
    /**
     * 处理状态
     */
    private Integer lossStatus;

/*
    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public Date getCtime() {
        return ctime;
    }

    public void setCtime(Date ctime) {
        this.ctime = ctime;
    }

    public Date getUtime() {
        return utime;
    }

    public void setUtime(Date utime) {
        this.utime = utime;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Integer getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Integer companyId) {
        this.companyId = companyId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public BigDecimal getCompanyFee() {
        return companyFee;
    }

    public void setCompanyFee(BigDecimal companyFee) {
        this.companyFee = companyFee;
    }

    public String getOrderBaSn() {
        return orderBaSn;
    }

    public void setOrderBaSn(String orderBaSn) {
        this.orderBaSn = orderBaSn;
    }

    public String getOrderCommad() {
        return orderCommad;
    }

    public void setOrderCommad(String orderCommad) {
        this.orderCommad = orderCommad;
    }

    public String getOrderRemark() {
        return orderRemark;
    }

    public void setOrderRemark(String orderRemark) {
        this.orderRemark = orderRemark;
    }

    public String getCabinetMac() {
        return cabinetMac;
    }

    public void setCabinetMac(String cabinetMac) {
        this.cabinetMac = cabinetMac;
    }

    public String getCabinetName() {
        return cabinetName;
    }

    public void setCabinetName(String cabinetName) {
        this.cabinetName = cabinetName;
    }

    public Integer getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }*/

}
