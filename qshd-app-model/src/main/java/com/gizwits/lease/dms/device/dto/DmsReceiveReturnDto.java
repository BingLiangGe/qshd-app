package com.gizwits.lease.dms.device.dto;

import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.enums.IdType;
import com.gizwits.lease.dms.device.entity.DmsPlanImg;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
public class DmsReceiveReturnDto implements Serializable {
    /**
     * id
     */
    private Integer id;

    /**
     * 批次
     */
    private String batch;

    /**
     * 创建时间
     */
    private Date ctime;

    /**
     * 供应商id
     */
    private Integer supplierId;

    /**
     * 供应商名称
     */
    private String supplierName;

    /**
     * 计划入库数
     */
    private Integer planNum;

    /**
     * 实际入库数
     */
    private Integer atualNum;

    /**
     * 类型
     * 0 总仓入库 1 分仓入库 2总仓返厂 3 分仓返厂
     */
    private Integer type;

    /**
     *状态
     * 0待确认 1已确认
     */
    private Integer status;

    /**
     * 备注
     */
    private String remarks;

    /**
     * 用户id
     */
    private Integer userId;

    /**
     *用户名称
     */
    private String userName;

    /**
     * 入库确认时间
     */
    private Date statusDate;

    /**
     *确认人id
     */
    private Integer confirmId;

    /**
     * 确认人名称
     */
    private String confirmName;

    /**
     * 计划id
     */
    private Integer planId;

    /**
     * 计划名称
     */
    private String planName;

    /**
     * 库存数量
     */
    private Integer stockNum;

    /**
     * 已出库数量
     */
    private Integer outgoingNumber;

    /**
     * 仓库id
     */
    private Integer depotId;

    /**
     * 仓库名称
     */
    private String depotName;

    /**
     * 简称
     */
    private String abbreviation;

    /**
     * 图片集合
     */
    private List<DmsPlanImg> imgList;
}
