package com.gizwits.lease.wallet.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.gizwits.boot.base.Constants;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 用户钱包使用记录
 * Created by yinhui on 2017/8/22.
 */
public class UserWalletUseRecordDto implements Serializable {
    /**
     * id
     */
    private Integer id;
    /**操作时间*/
    private Date time;
    /**操作金额*/
    private BigDecimal fee;
    /**操作方式*/
    private String operatorType;
    /**余额*/
    private BigDecimal balance;

    /**
     * 押金单号
     */
    private String tradeNo;

    /**
     * 操作时间
     */
    private Date ctime;

    /**
     * 用户id
     */
    private Integer userId;

    /**
     * 城市
     */
    private String city;

    /**
     * 状态
     */
    private String code;

    /**
     * 失败原因
     */
    private String remake;


    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    private Date startTime;

    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    private Date endTime;

    public Date getTime() {return time;}

    public void setTime(Date time) {this.time = time;}

    public BigDecimal getFee() {return fee;}

    public void setFee(BigDecimal fee) {this.fee = fee;}

    public String getOperatorType() {return operatorType;}

    public void setOperatorType(String operatorType) {this.operatorType = operatorType;}

    public BigDecimal getBalance() {return balance;}

    public void setBalance(BigDecimal balance) {this.balance = balance;}

    public String getTradeNo() {
        return tradeNo;
    }

    public void setTradeNo(String tradeNo) {
        this.tradeNo = tradeNo;
    }

    public Date getCtime() {
        return ctime;
    }

    public void setCtime(Date ctime) {
        this.ctime = ctime;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getRemake() {
        return remake;
    }

    public void setRemake(String remake) {
        this.remake = remake;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }
}
