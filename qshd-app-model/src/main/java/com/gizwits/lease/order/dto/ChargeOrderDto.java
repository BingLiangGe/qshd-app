package com.gizwits.lease.order.dto;
import com.fasterxml.jackson.annotation.JsonIgnore;
import org.hibernate.validator.constraints.NotEmpty;

import java.util.Objects;
import javax.validation.constraints.NotNull;

/**
 * Created by GaGi on 2017/7/31.
 */
public class ChargeOrderDto {

    @JsonIgnore
    private Double fee;


    /***
     * 充值金额id
     */
    private Integer rechargeId;
    /**
     * 项目id 1艾芙芮 2卡励
     */
    @JsonIgnore
    private Integer projectId;

    public Double getFee() {
        return fee;
    }

    public void setFee(Double fee) {
        this.fee = fee;
    }

    public Integer getRechargeId() {return rechargeId;}

    public Integer getProjectId() {
        return projectId;
    }

    public void setRechargeId(Integer rechargeId) {
        this.rechargeId = rechargeId;
    }

    public void setProjectId(Integer projectId) {this.projectId = projectId;}
}

