package com.gizwits.lease.dms.device.dto;

import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.enums.FieldStrategy;
import com.baomidou.mybatisplus.enums.IdType;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class DmsBatchListDto {
    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 电池条码
     */
    private String barCode;

    /**
     * 记录类型
     * BatchListType
     */
    private Integer type;

    /**
     * 电池首次入库时间
     */
    private Date firstTime;

    /**
     * 出库类型
     * OutStockType
     */
    private Integer outType;

    /**
     * 出库类型
     */
    private String outTypeDesc;

    /**
     * 出库状态
     * OutStockStatus
     */
    private Integer outStatus;

    /**
     * 出库状态
     */
    private String outStatusDesc;

    /**
     * 出库接收方
     */
    @TableField(validate= FieldStrategy.IGNORED)
    private String receiver;

    /**
     * 是否成功
     * IsTrueEnum
     */
    private Integer status;

    private String statusDesc;



    /**
     * 批次
     */
    private String batch;

    /**
     * 流转批次
     */
    private String circulationBatch;

    /**
     * 出库接收方id
     */
    private Integer receiverId;

    /**
     * 所属仓库
     */
    private Integer depotId;

    /**
     * 确认时间
     */
    private Date utime;

    /**
     * 电池状态
     */
    private Integer batteryStatus;

    /**
     * 电池状态desc
     */
    private String batteryStatusDesc;


}
