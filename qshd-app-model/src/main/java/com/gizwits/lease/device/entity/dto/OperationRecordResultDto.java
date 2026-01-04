package com.gizwits.lease.device.entity.dto;

import com.gizwits.lease.device.entity.OperationRecordLog;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
public class OperationRecordResultDto implements Serializable {

    /**
     * 主键,自增长
     */
    private Integer id;

    /**
     * 对应设备mac地址
     */
    private String mac;

    /**
     * 对应设备序列号
     */
    private String sno;

    private Integer sysUserId;

    private Date ctime;

    /**
     * 操作原因
     */
    private String reason;

    /**
     * 类型
     */
    private Integer type;

    /**
     * 门编号
     */
    private Integer serial;

    /**
     * 设备名称
     */
    private String name;

    /**
     *操作人名称
     */
    private String userName;

    /**
     *操作人名称
     */
    private String barCode;

    /**
     * DB用户id
     */
    private Integer userId;

    /**
     * DB用户名称
     */
    private String dmsUserName;

    /**
     * 操作前记录
     */
    private List<OperationRecordLog> beforeOperationRecordLog;

    /**
     * 操作后记录
     */
    private List<OperationRecordLog> afterOperationRecordLog;
}
