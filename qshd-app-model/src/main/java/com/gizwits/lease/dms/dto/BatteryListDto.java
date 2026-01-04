package com.gizwits.lease.dms.dto;

import com.baomidou.mybatisplus.annotations.TableField;
import lombok.Data;
import java.util.Date;
import java.util.List;

/**
 * @BelongsProject: dms
 * @BelongsPackage: com.qshd.dms.model.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-01-16 17:49
 * @Description: ${Description}
 */
@Data
public class BatteryListDto {
    private String  barCode;
    private Integer userId;
    private String userName;
    private Integer status;
    private Integer onLineStatus;
    private Date ctime;
    private Date utime;
    private String statusDesc;

    private String cabinetMac;
    private String deviceName;
    private Integer id;
    private String remarkInfo;
    private String orderNo;
    private Integer cabinetDoor;
    private String mac;

    /**
     * 是否注销
     */
    private Boolean isCancellation;

    /**
     * 注销原因
     */
    private String reasons;


    /**
     * 首次入库时间
     */
    private Date initialTime;

    /**
     * 注销时间
     */
    private Date cancellationTime;

    private String batch;
    private Integer leaseholderId;
    private String leaseholderName;
    private Integer operatorId;
    private String operatorName;
    private String initiBatch;

    /**
     * 供应商名称
     */
    private String supplierName;

    /**
     * 供应商id
     */
    private Integer supplierId;

}
