package com.gizwits.lease.fee.dto;

import java.math.BigDecimal;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.fee.dto
 * @Author: Micheal.chen
 * @CreateTime: 2018-10-20 16:23
 * @Description: ${Description}
 */
public class FeeStandardForAppDto {
    private String city;
    private String province;
    private BigDecimal deposit;
    private BigDecimal timePackageFee;
    /**
     * 1：未缴纳押金
     * 2：未缴纳月租
     * 3：押金和月卡都未缴纳
     */
    private int type ;

    public void setCity(String city) {
        this.city = city;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public void setDeposit(BigDecimal deposit) {
        this.deposit = deposit;
    }

    public void setTimePackageFee(BigDecimal timePackageFee) {
        this.timePackageFee = timePackageFee;
    }

    public String getCity() {
        return city;
    }

    public String getProvince() {
        return province;
    }

    public BigDecimal getDeposit() {
        return deposit;
    }

    public BigDecimal getTimePackageFee() {
        return timePackageFee;
    }

    public void setType(int type) {
        this.type = type;
    }

    public int getType() {
        return type;
    }

    @Override
    public String toString() {
        return "FeeStandardForAppDto{" +
                "city='" + city + '\'' +
                ", province='" + province + '\'' +
                ", deposit=" + deposit +
                ", timePackageFee=" + timePackageFee +
                ", type=" + type +
                '}';
    }
}
