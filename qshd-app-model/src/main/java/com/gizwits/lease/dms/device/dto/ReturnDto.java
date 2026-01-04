package com.gizwits.lease.dms.device.dto;

import com.baomidou.mybatisplus.annotations.TableField;
import com.gizwits.lease.dms.device.entity.DmsPlanImg;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class ReturnDto {
    private String[] braCodes;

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
     * 创建人
     */
    private String userName;

    /**
     * 数量
     */
    private Integer number;

    /**
     * 备注
     */
    private String remarks;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 仓库id
     */
    private Integer depotId;

    /**
     * 图片集合
     */
    private List<DmsPlanImg> imgList;

    /**
     * 类型
     */
    private Integer type;

    /**
     * 供应商id
     */
    private Integer supplierId;

    /**
     * 供应商名称
     */
    private String supplierName;

}
