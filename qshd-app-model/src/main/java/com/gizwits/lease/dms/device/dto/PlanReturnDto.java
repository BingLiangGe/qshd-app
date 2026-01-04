package com.gizwits.lease.dms.device.dto;

import com.baomidou.mybatisplus.annotations.TableField;
import com.gizwits.lease.dms.device.entity.DmsPlanImg;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 采购计划查询返回Dto
 */
@Data
public class PlanReturnDto implements Serializable{

    /**
     * id
     */
    private Integer id;

    /**
     * 计划名称
     */
    private String planName;


    /**
     * 创建时间
     */
    private Date ctime;

    /**
     *供应商id
     */
    private Integer supplierId;

    /**
     * 供应商名称
     */
    private String supplierName;

    /**
     * 申请人id
     */
    private Integer userId;

    /**
     * 申请人名称
     */
    private String userName;

    /**
     * 产品id
     */
    private Integer productId;

    /**
     *产品名称
     */
    private String productName;

    /**
     * 申请数量
     */
    private Integer planNum;

    /**
     * 批准数量
     */
    private Integer approvalNum;

    /**
     * 进度数量
     */
    private Integer alreadyNum;

    /**
     * 审批状态
     * DmsPlanStatus 枚举
     */
    private Integer status;

    /**
     * 备注
     */
    private String remarks;

    /**
     * 审批人id
     */
    private Integer approverId;

    /**
     * 审批人名称
     */
    private String approverName;

    private Integer depotId;

    /**
     * 交货日期
     */
    private Date deliveryDate;

    private Date approverDate;

    /**
     * 简称
     * @return
     */
    private String abbreviation;

    /**
     * 产品单价
     */
    private Double price;

    /**
     * 总金额
     */
    private Double totalPrice;

    /**
     * 采购图片
     */
    private List<DmsPlanImg> imgList;

    /**
     * 寿命
     */
    private Integer life;

    /**
     * 类型
     * 1 供应商 2 租赁商
     */
    private Integer type;


}
