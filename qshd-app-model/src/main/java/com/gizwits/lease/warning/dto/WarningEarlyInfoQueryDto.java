package com.gizwits.lease.warning.dto;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 预警信息记录
 * </p>
 *
 * @author fuzball
 * @since 2019-05-31
 */
@Data
public class WarningEarlyInfoQueryDto implements Serializable {
    /**
     * 预警名称
     */
    private String warningName;
    /**
     * 预警类型，内置：1.硬件故障、2.软件故障
     */
    private Integer warningType;
    /**
     * 消息处理状态  0 通知（未处理）  1 已接受(处理中)  2 处理完成
     */
    private Integer msgStatus;
    /**
     * 柜子Mac地址
     */
    private String cabinetMac;
    /**
     * 柜子名称
     */
    private String cabinetName;
    /**
     * 柜子单元仓
     */
    private String cabinetIdx;
    /**
     * 设备条码
     */
    private String sn;
    /**
     * 参数
     */
    private String parameter;
    /**
     * DMS站点负责人UID
     */
    private Integer dmsUserId;
    /**
     * 是否发送通知    0  未通知   1 已通知
     */
    private Integer isMsg;
    /***
     * 省份
     */
    private String province;
    /**
     * 城市
     */
    private String city;
    /**
     * 预警级别，内置：1.紧急、2.常规
     */
    private Integer level;
    /**
     * 开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date begin;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date end;
    @JsonIgnore
    /**分页大小*/
    private Integer pagesize;

    @JsonIgnore
    /**分页开始页*/
    private Integer start;
    /**
     * 字段
     */
    private String orderByField;

    /**
     * 是否顺序
     */
    private Integer isAsc;
}
