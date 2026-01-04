package com.gizwits.lease.order.vo;

import java.math.BigDecimal;

public class LoseOrderVo {
    /**
     * 押金
     */
    private Double money;

    /**
     * 租金总额
     */
    private BigDecimal fee;

    public Double getMoney() {
        return money;
    }

    public void setMoney(Double money) {
        this.money = money;
    }

    public BigDecimal getFee() {
        return fee;
    }

    public void setFee(BigDecimal fee) {
        this.fee = fee;
    }
}
