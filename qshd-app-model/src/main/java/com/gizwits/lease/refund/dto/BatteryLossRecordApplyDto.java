package com.gizwits.lease.refund.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.lang.invoke.SerializedLambda;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class BatteryLossRecordApplyDto implements Serializable {
    //丢失操作ID，申请需传递该ID
    private Integer id;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 用户昵称
     */
    private String userName;
    /**
     * 用户联系方式
     */
    private String userMobile;

    /**
     * 扣除押金
     */
    private BigDecimal money;
    /**
     * 扣除的企业月租
     */
    private BigDecimal companyFee;
    /**
     * 扣除租金卡号的orderNo
     */
    //private String orderNos;
    /**
     * 找回可补偿剩余天数
     */
    private Integer remainderDay;
    /**
     * 找回可补偿天数明细
     */
    private String remainderDayInfo;
    /**
     * 单位，天，月，年
     */
    private String unit;
    /**
     * 找回可补偿的企业余额
     */
    private BigDecimal remainderCompanyMoney;
    /**
     * 扣除的押金订单号
     */
    //private String depositOrderNos;
    /**
     * 扣除的押金订单号
     */
    //private String depositComapanyOrderNos;
    /**
     * 丢失原因
     */
    private String lossRemake;
    /**
     * 申请退款原因
     */
    private String refundReason;
    /**
     * 扣除月租
     */
    private Double fee;

    /**
     * 是否是企业用户
     */
    private Integer isCompany;
    /**
     * 企业ID
     */
    private Integer companyId;
    /**
     * 企业名称
     */
    private String companyName;
    /**
     * 电池条码
     */
    private String barCode;

}
