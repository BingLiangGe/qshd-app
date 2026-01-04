package com.gizwits.lease.order.dto;

import com.baomidou.mybatisplus.annotations.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.gizwits.boot.base.Constants;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 订单操作记录
 */
public class OrderCommandDto{

    /** 操作时间 */
    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    private Date time;

    /** 操作或异常 */
    private String operationOrUnusual;

    /** 柜子和仓 例 柜子：仓 */
    private String cabinetAndDoor;

    /** 结果 */
    private String result;

    /** 结果类型 0 失败/异常操作 1 成功 */
    private Integer resultType;

    public Date getTime() {
        return time;
    }

    public void setTime(Date time) {
        this.time = time;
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
