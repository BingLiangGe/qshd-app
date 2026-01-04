package com.gizwits.lease.user.dto;


import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class CapitalFlowExportDto {

    /**
     * 主键,自增长
     */
    private Integer id;

    /**
     * 创建时间
     */
    private Date ctime;

    /**
     * 创建时间
     */
    private String ctimeDesc;

    /**
     * 用户id
     */
    private Integer userId;

    /**
     * 企业id
     */
    private Integer enterpriseId;

    /**
     * 站长id
     */
    private Integer stationUserId;

    /**
     * 名称
     */
    private String name;

    /**
     * CapitalFlowType
     * 操作类型
     */
    private Integer type;

    /**
     * 操作类型DESC
     */
    private String typeDesc;

    /**
     * 流动金额
     */
    private BigDecimal currentAmount;

    /**
     * 流动优惠
     */
    private BigDecimal mobilePeferences;

    /**
     * 账户余额
     */
    private BigDecimal accountBalance;

    /**
     * 优惠余额
     */
    private BigDecimal preferentialBalance;

    /**
     * 是否老用户
     */
    private Boolean oldUsers;

    /**
     * 操作状态
     */
    private Integer status;

    /**
     * 操作状态Desc
     */
    private String statusDesc;

    /**
     * city
     */
    private String city;
}
